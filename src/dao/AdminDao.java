package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.RouteInfo;
import model.RouteStop;
import model.UserData;
import model.VehicleInfo;

/**
 * Admin-side data access: vehicles, passenger accounts and routes.
 * save/delete methods return null on success or an error message to show the admin.
 */
public class AdminDao {

    private final MySqlConnection mysql = new MySqlConnection();

    private static final String NO_DB = "Could not reach the database.";


    public List<VehicleInfo> listVehicles() {
        List<VehicleInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, name, plate, type, capacity, amenities, status, fare_factor FROM vehicles ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(vehicle(rs));
        } catch (SQLException e) {
            System.out.println("listVehicles error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    public VehicleInfo findVehicle(int id) {
        for (VehicleInfo v : listVehicles()) if (v.id == id) return v;
        return null;
    }

    private VehicleInfo vehicle(ResultSet rs) throws SQLException {
        VehicleInfo v = new VehicleInfo();
        v.id = rs.getInt("id");
        v.name = rs.getString("name");
        v.plate = rs.getString("plate");
        v.type = rs.getString("type");
        v.capacity = rs.getInt("capacity");
        v.amenities = rs.getString("amenities");
        v.status = rs.getString("status");
        v.fareFactor = rs.getDouble("fare_factor");
        return v;
    }

    public String saveVehicle(VehicleInfo v) {
        String sql = v.id == 0
                ? "INSERT INTO vehicles (name, plate, type, capacity, amenities, status, fare_factor) VALUES (?,?,?,?,?,?,?)"
                : "UPDATE vehicles SET name=?, plate=?, type=?, capacity=?, amenities=?, status=?, fare_factor=? WHERE id=?";
        String dup = "A vehicle with that plate number already exists.";
        if (v.id == 0) {
            return write(sql, dup, null, v.name, v.plate, v.type, v.capacity, v.amenities, v.status, v.fareFactor);
        }
        return write(sql, dup, null, v.name, v.plate, v.type, v.capacity, v.amenities, v.status, v.fareFactor, v.id);
    }

    public String deleteVehicle(int id) {
        return write("DELETE FROM vehicles WHERE id=?",
                null, "This vehicle has trips scheduled or past. Mark it Unavailable instead.", id);
    }

    public String deleteRoute(int id) {
        return write("DELETE FROM routes WHERE id=?",
                null, "This route has trips or bookings and cannot be deleted. Deactivate it instead.", id);
    }


    /** Passenger accounts only (role USER). */
    public List<UserData> listPassengers() {
        List<UserData> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, full_name, email, dob, phone, status, created_at FROM users WHERE role='USER' ORDER BY full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UserData u = new UserData();
                u.setId(rs.getInt("id"));
                u.setFullName(rs.getString("full_name"));
                u.setEmail(rs.getString("email"));
                java.sql.Date d = rs.getDate("dob");
                u.setDob(d == null ? "" : d.toString());
                u.setPhone(rs.getString("phone"));
                u.setStatus(rs.getString("status"));
                java.sql.Timestamp t = rs.getTimestamp("created_at");
                if (t != null) u.setCreatedAt(t.toLocalDateTime().toLocalDate());
                list.add(u);
            }
        } catch (SQLException e) {
            System.out.println("listPassengers error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    public String saveUser(UserData u, String passwordHash) {
        java.sql.Date dob = u.getDob() == null || u.getDob().isEmpty() ? null : java.sql.Date.valueOf(u.getDob());
        String dup = "That email address is already registered.";
        if (u.getId() == 0) {
            return write("INSERT INTO users (full_name, email, password_hash, dob, phone, status, email_verified) VALUES (?,?,?,?,?,?,1)",
                    dup, null, u.getFullName(), u.getEmail(), passwordHash, dob, u.getPhone(), u.getStatus());
        }
        String err = write("UPDATE users SET full_name=?, email=?, dob=?, phone=?, status=? WHERE id=? AND role='USER'",
                dup, null, u.getFullName(), u.getEmail(), dob, u.getPhone(), u.getStatus(), u.getId());
        if (err == null && passwordHash != null) {
            err = write("UPDATE users SET password_hash=?, failed_attempts=0, locked=0 WHERE id=?",
                    null, null, passwordHash, u.getId());
        }
        return err;
    }

    public String deleteUser(int id) {
        return write("DELETE FROM users WHERE id=? AND role='USER'", null,
                "This user has bookings and cannot be deleted. Set the account to Inactive instead.", id);
    }


    public List<RouteInfo> listRoutes() {
        List<RouteInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        String sql = "SELECT r.id, r.origin, r.destination, r.distance_km, r.duration_min, r.base_fare, r.status, "
                + "(SELECT COUNT(*) FROM route_stops s WHERE s.route_id = r.id) AS stop_total "
                + "FROM routes r ORDER BY r.origin, r.destination";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RouteInfo r = new RouteInfo();
                r.id = rs.getInt("id");
                r.origin = rs.getString("origin");
                r.destination = rs.getString("destination");
                r.distanceKm = rs.getInt("distance_km");
                r.durationMin = rs.getInt("duration_min");
                r.baseFare = rs.getInt("base_fare");
                r.status = rs.getString("status");
                r.stopCount = Math.max(0, rs.getInt("stop_total") - 2);
                list.add(r);
            }
        } catch (SQLException e) {
            System.out.println("listRoutes error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    public RouteInfo findRoute(int id) {
        for (RouteInfo r : listRoutes()) {
            if (r.id == id) {
                r.stops = new TripDao().findStops(id);
                return r;
            }
        }
        return null;
    }

    /** Saves the route and replaces its stops in one transaction. */
    public String saveRoute(RouteInfo r) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            c.setAutoCommit(false);
            int id = r.id;
            if (id == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO routes (origin, destination, distance_km, duration_min, base_fare, status) VALUES (?,?,?,?,?,?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    fillRoute(ps, r);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        id = k.getInt(1);
                    }
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE routes SET origin=?, destination=?, distance_km=?, duration_min=?, base_fare=?, status=? WHERE id=?")) {
                    fillRoute(ps, r);
                    ps.setInt(7, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM route_stops WHERE route_id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO route_stops (route_id, seq, name, offset_min, note) VALUES (?,?,?,?,?)")) {
                for (RouteStop s : r.stops) {
                    ps.setInt(1, id);
                    ps.setInt(2, s.seq);
                    ps.setString(3, s.name);
                    ps.setInt(4, s.offsetMin);
                    ps.setString(5, s.note == null ? "" : s.note);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
            return null;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("saveRoute error: " + e.getMessage());
            return "Could not save the route: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

    private void fillRoute(PreparedStatement ps, RouteInfo r) throws SQLException {
        ps.setString(1, r.origin);
        ps.setString(2, r.destination);
        ps.setInt(3, r.distanceKm);
        ps.setInt(4, r.durationMin);
        ps.setInt(5, r.baseFare);
        ps.setString(6, r.status);
    }

    public String setRouteStatus(int id, String status) {
        return write("UPDATE routes SET status=? WHERE id=?", null, null, status, id);
    }


    /** Runs one INSERT/UPDATE/DELETE with positional parameters. */
    private String write(String sql, String duplicateMsg, String inUseMsg, Object... params) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            for (Object p : params) {
                if (p instanceof java.sql.Date d) ps.setDate(i++, d);
                else if (p == null) ps.setNull(i++, java.sql.Types.NULL);
                else ps.setObject(i++, p);
            }
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 && duplicateMsg != null) return duplicateMsg;
            if (e.getErrorCode() == 1451 && inUseMsg != null) return inUseMsg;
            System.out.println("write error: " + e.getMessage());
            return "Could not save: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }
}
