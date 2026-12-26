package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import model.TripAdminInfo;

/** Trips and schedules, as managed by the administrator. */
public class TripAdminDao {

    private static final String NO_DB = "Could not reach the database.";
    private final MySqlConnection mysql = new MySqlConnection();

    public List<TripAdminInfo> list() {
        List<TripAdminInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        String sql = "SELECT t.id, t.route_id, r.origin, r.destination, t.vehicle_id, v.name AS vehicle_name, v.capacity, "
                + "t.trip_date, t.departure, t.driver_id, t.helper_id, t.driver_response, t.helper_response, d.full_name AS driver_name, h.full_name AS helper_name, t.status, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.trip_id = t.id AND b.status IN ('PENDING','CONFIRMED')) AS booked "
                + "FROM trips t JOIN routes r ON r.id = t.route_id JOIN vehicles v ON v.id = t.vehicle_id "
                + "LEFT JOIN users d ON d.id = t.driver_id LEFT JOIN users h ON h.id = t.helper_id "
                + "ORDER BY t.trip_date DESC, t.departure DESC";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TripAdminInfo t = new TripAdminInfo();
                t.id = rs.getInt("id");
                t.routeId = rs.getInt("route_id");
                t.routeText = rs.getString("origin") + " → " + rs.getString("destination");
                t.vehicleId = rs.getInt("vehicle_id");
                t.vehicleName = rs.getString("vehicle_name");
                t.capacity = rs.getInt("capacity");
                t.date = rs.getDate("trip_date").toLocalDate();
                t.time = rs.getTime("departure").toLocalTime();
                t.driverId = rs.getInt("driver_id");
                t.hasDriver = !rs.wasNull();
                t.helperId = rs.getInt("helper_id");
                t.driverResponse = rs.getString("driver_response");
                t.helperResponse = rs.getString("helper_response");
                t.driverName = rs.getString("driver_name");
                t.helperName = rs.getString("helper_name");
                t.status = rs.getString("status");
                t.booked = rs.getInt("booked");
                list.add(t);
            }
        } catch (SQLException e) {
            System.out.println("trip list error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    /** Minutes the route takes, or -1. */
    private int routeDuration(Connection c, int routeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT duration_min FROM routes WHERE id = ?")) {
            ps.setInt(1, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** True when the vehicle already runs another scheduled trip that overlaps this one. */
    private boolean vehicleBusy(Connection c, int tripId, int vehicleId, LocalDate date, LocalTime time, int minutes)
            throws SQLException {
        String sql = "SELECT t.departure, r.duration_min FROM trips t JOIN routes r ON r.id = t.route_id "
                + "WHERE t.vehicle_id = ? AND t.trip_date = ? AND t.status = 'SCHEDULED' AND t.id <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ps.setInt(3, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                int start = time.getHour() * 60 + time.getMinute();
                while (rs.next()) {
                    LocalTime o = rs.getTime(1).toLocalTime();
                    int os = o.getHour() * 60 + o.getMinute();
                    int oe = os + rs.getInt(2);
                    if (os < start + minutes && start < oe) return true;
                }
            }
        }
        return false;
    }

    private int bookedCount(Connection c, int tripId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM bookings WHERE trip_id = ? AND status IN ('PENDING','CONFIRMED')")) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Inserts (id 0) or updates a trip. Returns an error message or null. */
    public String save(TripAdminInfo t) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            int minutes = routeDuration(c, t.routeId);
            if (minutes < 0) return "That route no longer exists.";
            if (vehicleBusy(c, t.id, t.vehicleId, t.date, t.time, minutes)) {
                return "This vehicle already has a trip that overlaps that time.";
            }
            if (t.id == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO trips (route_id, trip_date, departure, vehicle_id, status) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, t.routeId);
                    ps.setDate(2, java.sql.Date.valueOf(t.date));
                    ps.setTime(3, java.sql.Time.valueOf(t.time));
                    ps.setInt(4, t.vehicleId);
                    ps.setString(5, t.status);
                    ps.executeUpdate();
                }
            } else {
                int old = oldRouteVehicle(c, t.id, t);
                if (old == 1 && bookedCount(c, t.id) > 0) {
                    return "This trip already has bookings, so its route and vehicle cannot be changed.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE trips SET route_id=?, trip_date=?, departure=?, vehicle_id=?, status=? WHERE id=?")) {
                    ps.setInt(1, t.routeId);
                    ps.setDate(2, java.sql.Date.valueOf(t.date));
                    ps.setTime(3, java.sql.Time.valueOf(t.time));
                    ps.setInt(4, t.vehicleId);
                    ps.setString(5, t.status);
                    ps.setInt(6, t.id);
                    ps.executeUpdate();
                }
            }
            return null;
        } catch (SQLException e) {
            System.out.println("trip save error: " + e.getMessage());
            return "Could not save: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

    /** Returns 1 when the route or vehicle differs from what is stored, else 0. */
    private int oldRouteVehicle(Connection c, int tripId, TripAdminInfo t) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT route_id, vehicle_id FROM trips WHERE id = ?")) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return 0;
                return rs.getInt(1) != t.routeId || rs.getInt(2) != t.vehicleId ? 1 : 0;
            }
        }
    }

    /**
     * Cancels a trip. Its pending and confirmed bookings are cancelled too and each passenger gets a notification.
     * Returns an error message or null.
     */
    public String cancelTrip(int tripId, String routeText) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            c.setAutoCommit(false);
            List<Integer> users = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT DISTINCT user_id FROM bookings WHERE trip_id = ? AND status IN ('PENDING','CONFIRMED')")) {
                ps.setInt(1, tripId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) users.add(rs.getInt(1));
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE bookings SET status='CANCELLED' WHERE trip_id = ? AND status IN ('PENDING','CONFIRMED')")) {
                ps.setInt(1, tripId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE trips SET status='CANCELLED' WHERE id = ? AND status='SCHEDULED'")) {
                ps.setInt(1, tripId);
                if (ps.executeUpdate() == 0) {
                    c.rollback();
                    return "Only scheduled trips can be cancelled.";
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO notifications (user_id, title, body, trip_id) VALUES (?,?,?,?)")) {
                for (int u : users) {
                    ps.setInt(1, u);
                    ps.setString(2, "Trip cancelled");
                    ps.setString(3, "Your trip " + routeText + " was cancelled. Your booking has been released.");
                    ps.setInt(4, tripId);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
            return null;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("cancel trip error: " + e.getMessage());
            return "Could not cancel the trip: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }
}
