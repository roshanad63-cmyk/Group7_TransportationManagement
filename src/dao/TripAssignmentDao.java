package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.TripAssignment;

/**
 * Database access for the Trip Assignment page. An assignment is stored on the
 * trip itself (trips.vehicle_id, driver_id, helper_id). The eligibility and
 * overlap rules are the same as in the staff dashboard's DashboardDao.
 */
public class TripAssignmentDao {

    /** A selectable vehicle, driver or helper. */
    public record Option(int id, String label, String info) {
        @Override
        public String toString() {
            return label;
        }
    }

    /** Everything that may be assigned to one trip. */
    public record Choices(List<Option> vehicles, List<Option> drivers, List<Option> helpers) {
    }

    /** True when two trips share any time. Back-to-back trips are allowed. */
    private static final String OVERLAPS
            = "t.status = 'SCHEDULED' AND t.id <> target.id "
            + "AND TIMESTAMP(t.trip_date, t.departure) < TIMESTAMP(target.trip_date, target.departure) "
            + "    + INTERVAL route.duration_min MINUTE "
            + "AND TIMESTAMP(target.trip_date, target.departure) < TIMESTAMP(t.trip_date, t.departure) "
            + "    + INTERVAL r.duration_min MINUTE";

    private final MySqlConnection mysql = new MySqlConnection();

    /** All trips: upcoming ones first (soonest on top), then the rest. */
    public List<TripAssignment> findAll() throws SQLException {
        String sql = "SELECT t.id, t.route_id, t.trip_date, t.departure, t.status, t.vehicle_id, "
                + "t.driver_id, t.helper_id, t.driver_response, t.helper_response, "
                + "r.origin, r.destination, r.duration_min, v.name, v.plate, v.type, v.capacity, "
                + "d.full_name AS driver_name, h.full_name AS helper_name, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.trip_id = t.id "
                + "    AND b.status IN ('PENDING','CONFIRMED')) AS booked, "
                + "(t.status = 'SCHEDULED' AND TIMESTAMP(t.trip_date, t.departure) > NOW()) AS upcoming "
                + "FROM trips t JOIN routes r ON r.id = t.route_id "
                + "LEFT JOIN vehicles v ON v.id = t.vehicle_id "
                + "LEFT JOIN users d ON d.id = t.driver_id "
                + "LEFT JOIN users h ON h.id = t.helper_id "
                + "ORDER BY upcoming DESC, t.trip_date, t.departure, t.id";
        List<TripAssignment> list = new ArrayList<>();
        try (Connection conn = open();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TripAssignment a = new TripAssignment();
                a.tripId = rs.getInt("id");
                a.routeId = rs.getInt("route_id");
                a.departure = rs.getDate("trip_date").toLocalDate()
                        .atTime(rs.getTime("departure").toLocalTime());
                a.tripStatus = rs.getString("status");
                a.vehicleId = rs.getInt("vehicle_id");
                a.driverId = rs.getInt("driver_id");
                a.helperId = rs.getInt("helper_id");
                a.driverResponse = rs.getString("driver_response");
                a.helperResponse = rs.getString("helper_response");
                a.origin = rs.getString("origin");
                a.destination = rs.getString("destination");
                a.durationMin = rs.getInt("duration_min");
                a.vehicleName = rs.getString("name");
                a.plate = rs.getString("plate");
                a.vehicleType = rs.getString("type");
                a.capacity = rs.getInt("capacity");
                a.driverName = rs.getString("driver_name");
                a.helperName = rs.getString("helper_name");
                a.booked = rs.getInt("booked");
                a.upcoming = rs.getBoolean("upcoming");
                list.add(a);
            }
        }
        return list;
    }

    public Choices findChoices(int tripId) throws SQLException {
        try (Connection conn = open()) {
            return choices(conn, tripId);
        }
    }

    /**
     * Saves vehicle, driver and helper (0 = no helper) for a trip in one
     * transaction, re-checking every rule after locking the rows.
     *
     * @param seen the row as the admin saw it, to detect changes made meanwhile
     */
    public void save(TripAssignment seen, int vehicleId, int driverId, int helperId) throws SQLException {
        if (vehicleId <= 0 || driverId <= 0 || helperId < 0) {
            throw new SQLException("Select a vehicle and a driver.");
        }
        try (Connection conn = open()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                // Same lock order as DashboardDao (users, vehicle, trip) so two admins queue up.
                lock(conn, "SELECT id FROM users WHERE id IN (?,?) ORDER BY id FOR UPDATE", driverId, helperId);
                lock(conn, "SELECT id FROM vehicles WHERE id = ? FOR UPDATE", vehicleId);
                checkUnchanged(conn, seen);
                Choices allowed = choices(conn, seen.tripId);
                require(allowed.vehicles(), vehicleId, "vehicle");
                require(allowed.drivers(), driverId, "driver");
                if (helperId != 0) {
                    require(allowed.helpers(), helperId, "helper");
                }
                // Someone who stays on the trip keeps their reply; anyone new must answer.
                String driverReply = driverId == seen.driverId && !seen.driverDeclined()
                        && seen.driverResponse != null ? seen.driverResponse : "PENDING";
                String helperReply = helperId != 0 && helperId == seen.helperId && !seen.helperDeclined()
                        && seen.helperResponse != null ? seen.helperResponse : "PENDING";
                update(conn, "UPDATE trips SET vehicle_id = ?, driver_id = ?, helper_id = ?, "
                        + "driver_response = ?, helper_response = ? WHERE id = ?",
                        vehicleId, driverId, helperId == 0 ? null : helperId,
                        driverReply, helperReply, seen.tripId);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Removes the driver and helper. The trip, its vehicle and its bookings stay. */
    public void cancel(TripAssignment seen) throws SQLException {
        try (Connection conn = open()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                checkUnchanged(conn, seen);
                update(conn, "UPDATE trips SET driver_id = NULL, helper_id = NULL, "
                        + "driver_response = 'PENDING', helper_response = 'PENDING' WHERE id = ?", seen.tripId);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Locks the trip and makes sure it is still upcoming and as the admin saw it. */
    private void checkUnchanged(Connection conn, TripAssignment seen) throws SQLException {
        String sql = "SELECT vehicle_id, driver_id, helper_id, "
                + "(status = 'SCHEDULED' AND TIMESTAMP(trip_date, departure) > NOW()) AS upcoming "
                + "FROM trips WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, seen.tripId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("upcoming")) {
                    throw new SQLException("This trip has departed, was cancelled or no longer exists.");
                }
                if (rs.getInt("vehicle_id") != seen.vehicleId || rs.getInt("driver_id") != seen.driverId
                        || rs.getInt("helper_id") != seen.helperId) {
                    throw new SQLException("This assignment was changed by someone else. Please try again.");
                }
            }
        }
    }

    private Choices choices(Connection conn, int tripId) throws SQLException {
        // A replacement vehicle keeps the same type, size and fare, so existing
        // bookings and prices stay valid.
        String vehicles = "SELECT v.id, CONCAT(v.name, ' (', v.plate, ')') AS label, "
                + "CONCAT(v.type, ', ', v.capacity, ' seats') AS info "
                + "FROM trips target JOIN routes route ON route.id = target.route_id "
                + "LEFT JOIN vehicles original ON original.id = target.vehicle_id "
                + "JOIN vehicles v ON v.status = 'AVAILABLE' AND (original.id IS NULL OR "
                + "    (v.type = original.type AND v.capacity = original.capacity "
                + "     AND v.fare_factor = original.fare_factor)) "
                + "WHERE target.id = ? AND v.capacity >= (SELECT COUNT(*) FROM bookings b "
                + "    WHERE b.trip_id = target.id AND b.status IN ('PENDING','CONFIRMED')) "
                + "AND NOT EXISTS (SELECT 1 FROM trips t JOIN routes r ON r.id = t.route_id "
                + "    WHERE t.vehicle_id = v.id AND " + OVERLAPS + ") "
                + "ORDER BY v.name";
        return new Choices(options(conn, vehicles, tripId),
                crew(conn, tripId, "DRIVER"), crew(conn, tripId, "HELPER"));
    }

    private List<Option> crew(Connection conn, int tripId, String role) throws SQLException {
        String sql = "SELECT u.id, u.full_name AS label, "
                + "CONCAT_WS(', ', NULLIF(u.phone, ''), CONCAT('licence ', NULLIF(u.licence_number, ''))) AS info "
                + "FROM users u JOIN trips target ON target.id = ? "
                + "JOIN routes route ON route.id = target.route_id "
                + "WHERE u.role = ? AND u.status = 'ACTIVE' AND u.locked = 0 AND u.availability = 'AVAILABLE' "
                + "AND NOT EXISTS (SELECT 1 FROM trips t JOIN routes r ON r.id = t.route_id WHERE "
                + "    ((t.driver_id = u.id AND COALESCE(t.driver_response, '') <> 'REJECTED') OR "
                + "     (t.helper_id = u.id AND COALESCE(t.helper_response, '') <> 'REJECTED')) "
                + "    AND " + OVERLAPS + ") "
                + "ORDER BY u.full_name, u.id";
        return options(conn, sql, tripId, role);
    }

    private static List<Option> options(Connection conn, String sql, Object... values) throws SQLException {
        List<Option> list = new ArrayList<>();
        try (PreparedStatement ps = prepare(conn, sql, values); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Option(rs.getInt("id"), rs.getString("label"), rs.getString("info")));
            }
        }
        return list;
    }

    private static void require(List<Option> allowed, int id, String what) throws SQLException {
        if (allowed.stream().noneMatch(o -> o.id() == id)) {
            throw new SQLException("That " + what + " is no longer available for this trip. "
                    + "It may be unavailable or booked on an overlapping trip.");
        }
    }

    private static PreparedStatement prepare(Connection conn, String sql, Object... values) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
        return ps;
    }

    private static void lock(Connection conn, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(conn, sql, values); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // Reading the rows is what locks them.
            }
        }
    }

    private static void update(Connection conn, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(conn, sql, values)) {
            ps.executeUpdate();
        }
    }

    private Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database. "
                    + "Check that MySQL is running and that the 'gati' database exists.");
        }
        try (Statement s = conn.createStatement()) {
            s.execute("SET time_zone = '+05:45'"); // Nepal time, as on the dashboard
        } catch (SQLException e) {
            mysql.closeConnection(conn);
            throw e;
        }
        return conn;
    }
}
