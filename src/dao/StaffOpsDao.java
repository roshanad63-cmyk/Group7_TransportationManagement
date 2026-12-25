package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import model.BookingInfo;
import model.PassengerInfo;

/** Operations done by staff: booking requests, crew and vehicle assignment, availability. */
public class StaffOpsDao {

    private static final String NO_DB = "Could not reach the database.";
    private final MySqlConnection mysql = new MySqlConnection();


    public List<BookingInfo> listAllBookings() {
        List<BookingInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        String sql = "SELECT b.id, b.code, b.trip_id, b.seat, b.fare, b.status, b.note, b.created_at, u.full_name, u.phone, "
                + "t.trip_date, t.departure, t.status AS trip_status, r.origin, r.destination, v.name AS vehicle_name, v.plate "
                + "FROM bookings b JOIN users u ON u.id = b.user_id JOIN trips t ON t.id = b.trip_id "
                + "JOIN routes r ON r.id = t.route_id JOIN vehicles v ON v.id = t.vehicle_id "
                + "ORDER BY b.created_at DESC, b.id DESC";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BookingInfo b = new BookingInfo();
                b.id = rs.getInt("id");
                b.code = rs.getString("code");
                if (b.code == null || b.code.isEmpty()) b.code = String.format("GT-%04d", b.id);
                b.tripId = rs.getInt("trip_id");
                b.seat = rs.getString("seat");
                b.fare = rs.getInt("fare");
                b.status = rs.getString("status");
                b.note = rs.getString("note");
                java.sql.Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) b.createdAt = ts.toLocalDateTime();
                b.passenger = rs.getString("full_name");
                b.passengerPhone = rs.getString("phone");
                b.tripDate = rs.getDate("trip_date").toLocalDate();
                b.departure = rs.getTime("departure").toLocalTime();
                b.tripStatus = rs.getString("trip_status");
                b.origin = rs.getString("origin");
                b.destination = rs.getString("destination");
                b.vehicleName = rs.getString("vehicle_name");
                b.plate = rs.getString("plate");
                list.add(b);
            }
        } catch (SQLException e) {
            System.out.println("listAllBookings error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    /** Moves a PENDING booking to CONFIRMED or REJECTED and tells the passenger. Returns an error or null. */
    public String decideBooking(int bookingId, boolean approve) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            c.setAutoCommit(false);
            int userId, tripId;
            String code, seat, route;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT b.user_id, b.trip_id, b.code, b.seat, r.origin, r.destination FROM bookings b "
                    + "JOIN trips t ON t.id = b.trip_id JOIN routes r ON r.id = t.route_id "
                    + "WHERE b.id = ? AND b.status = 'PENDING' FOR UPDATE")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        c.rollback();
                        return "This request has already been handled.";
                    }
                    userId = rs.getInt(1);
                    tripId = rs.getInt(2);
                    code = rs.getString(3);
                    if (code == null || code.isEmpty()) code = String.format("GT-%04d", bookingId);
                    seat = rs.getString(4);
                    route = rs.getString(5) + " → " + rs.getString(6);
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE bookings SET status = ? WHERE id = ?")) {
                ps.setString(1, approve ? "CONFIRMED" : "REJECTED");
                ps.setInt(2, bookingId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO notifications (user_id, title, body, trip_id) VALUES (?,?,?,?)")) {
                ps.setInt(1, userId);
                ps.setString(2, approve ? "Booking confirmed" : "Booking rejected");
                ps.setString(3, code + ": seat " + seat + " on " + route
                        + (approve ? " is confirmed." : " was rejected and the seat has been released."));
                ps.setInt(4, tripId);
                ps.executeUpdate();
            }
            c.commit();
            return null;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("decideBooking error: " + e.getMessage());
            return "Could not update the booking: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }


    public String setVehicleStatus(int vehicleId, String status) {
        return run("UPDATE vehicles SET status = ? WHERE id = ?", status, vehicleId);
    }

    public String setAvailability(int userId, String availability) {
        return run("UPDATE users SET availability = ? WHERE id = ? AND role IN ('DRIVER','HELPER')", availability, userId);
    }


    public List<PassengerInfo> listPassengers() {
        List<PassengerInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        String sql = "SELECT u.id, u.full_name, u.email, u.phone, u.dob, u.status, u.created_at, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.user_id = u.id) AS n FROM users u WHERE u.role = 'USER' "
                + "ORDER BY u.full_name";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PassengerInfo p = new PassengerInfo();
                p.id = rs.getInt("id");
                p.fullName = rs.getString("full_name");
                p.email = rs.getString("email");
                p.phone = rs.getString("phone");
                java.sql.Date d = rs.getDate("dob");
                p.dob = d == null ? "" : d.toString();
                p.status = rs.getString("status");
                java.sql.Timestamp t = rs.getTimestamp("created_at");
                if (t != null) p.createdAt = t.toLocalDateTime().toLocalDate();
                p.bookings = rs.getInt("n");
                list.add(p);
            }
        } catch (SQLException e) {
            System.out.println("listPassengers error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }


    /**
     * Sets the vehicle, driver and helper of a trip (driverId or helperId 0 = nobody). Newly assigned people get a
     * notification and must accept; people who were removed are told. Returns an error or null.
     */
    public String assign(int tripId, int vehicleId, int driverId, int helperId, String routeText) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            c.setAutoCommit(false);
            LocalDate date;
            LocalTime time;
            int minutes, oldVehicle, oldDriver, oldHelper;
            String oldDriverResp, oldHelperResp, status;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT t.trip_date, t.departure, t.status, t.vehicle_id, t.driver_id, t.helper_id, t.driver_response, "
                    + "t.helper_response, r.duration_min FROM trips t JOIN routes r ON r.id = t.route_id WHERE t.id = ? FOR UPDATE")) {
                ps.setInt(1, tripId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { c.rollback(); return "This trip no longer exists."; }
                    date = rs.getDate(1).toLocalDate();
                    time = rs.getTime(2).toLocalTime();
                    status = rs.getString(3);
                    oldVehicle = rs.getInt(4);
                    oldDriver = rs.getInt(5);
                    oldHelper = rs.getInt(6);
                    oldDriverResp = rs.getString(7);
                    oldHelperResp = rs.getString(8);
                    minutes = rs.getInt(9);
                }
            }
            if (!"SCHEDULED".equals(status) || !java.time.LocalDateTime.of(date, time).isAfter(java.time.LocalDateTime.now())) {
                c.rollback();
                return "This trip has already started or finished, so it can no longer be changed.";
            }
            if (driverId != 0 && driverId == helperId) { c.rollback(); return "The driver and helper must be different people."; }

            if (vehicleId != oldVehicle) {
                String err = checkVehicle(c, tripId, vehicleId, oldVehicle);
                if (err != null) { c.rollback(); return err; }
            }
            String err = checkBusy(c, tripId, "t.vehicle_id = ?", vehicleId, date, time, minutes, "vehicle");
            if (err == null && driverId != 0 && driverId != oldDriver) err = checkPerson(c, driverId, "DRIVER");
            if (err == null && helperId != 0 && helperId != oldHelper) err = checkPerson(c, helperId, "HELPER");
            if (err == null && driverId != 0) err = checkBusyPerson(c, tripId, driverId, date, time, minutes, "driver");
            if (err == null && helperId != 0) err = checkBusyPerson(c, tripId, helperId, date, time, minutes, "helper");
            if (err != null) { c.rollback(); return err; }

            String driverResp = driverId == 0 ? "NONE" : driverId == oldDriver ? oldDriverResp : "PENDING";
            String helperResp = helperId == 0 ? "NONE" : helperId == oldHelper ? oldHelperResp : "PENDING";
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE trips SET vehicle_id = ?, driver_id = ?, helper_id = ?, driver_response = ?, helper_response = ? WHERE id = ?")) {
                ps.setInt(1, vehicleId);
                if (driverId == 0) ps.setNull(2, java.sql.Types.INTEGER); else ps.setInt(2, driverId);
                if (helperId == 0) ps.setNull(3, java.sql.Types.INTEGER); else ps.setInt(3, helperId);
                ps.setString(4, driverResp);
                ps.setString(5, helperResp);
                ps.setInt(6, tripId);
                ps.executeUpdate();
            }
            String when = date + " " + time;
            if (driverId != 0 && driverId != oldDriver) notify(c, driverId, tripId, "New trip assignment",
                    "You were assigned as driver for " + routeText + " on " + when + ". Please accept or reject it.");
            if (helperId != 0 && helperId != oldHelper) notify(c, helperId, tripId, "New trip assignment",
                    "You were assigned as helper for " + routeText + " on " + when + ". Please accept or reject it.");
            if (oldDriver != 0 && oldDriver != driverId) notify(c, oldDriver, tripId, "Assignment removed",
                    "You are no longer assigned to " + routeText + " on " + when + ".");
            if (oldHelper != 0 && oldHelper != helperId) notify(c, oldHelper, tripId, "Assignment removed",
                    "You are no longer assigned to " + routeText + " on " + when + ".");
            c.commit();
            return null;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("assign error: " + e.getMessage());
            return "Could not save the assignment: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

    /** Takes the driver and helper off a trip that has not started. */
    public String removeCrew(int tripId, String routeText) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            c.setAutoCommit(false);
            int driver, helper;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT driver_id, helper_id FROM trips WHERE id = ? AND status = 'SCHEDULED' "
                    + "AND TIMESTAMP(trip_date, departure) > NOW() FOR UPDATE")) {
                ps.setInt(1, tripId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { c.rollback(); return "This trip has already started, so the crew cannot be removed."; }
                    driver = rs.getInt(1);
                    helper = rs.getInt(2);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE trips SET driver_id = NULL, helper_id = NULL, driver_response = 'NONE', helper_response = 'NONE' WHERE id = ?")) {
                ps.setInt(1, tripId);
                ps.executeUpdate();
            }
            if (driver != 0) notify(c, driver, tripId, "Assignment removed", "You are no longer assigned to " + routeText + ".");
            if (helper != 0) notify(c, helper, tripId, "Assignment removed", "You are no longer assigned to " + routeText + ".");
            c.commit();
            return null;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("removeCrew error: " + e.getMessage());
            return "Could not remove the assignment: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

    private String checkVehicle(Connection c, int tripId, int newVehicle, int oldVehicle) throws SQLException {
        int newCap = 0, oldCap = 0;
        String status = "";
        try (PreparedStatement ps = c.prepareStatement("SELECT capacity, status FROM vehicles WHERE id = ?")) {
            ps.setInt(1, newVehicle);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "That vehicle no longer exists.";
                newCap = rs.getInt(1);
                status = rs.getString(2);
            }
        }
        if (!"AVAILABLE".equals(status)) return "That vehicle is marked unavailable.";
        try (PreparedStatement ps = c.prepareStatement("SELECT capacity FROM vehicles WHERE id = ?")) {
            ps.setInt(1, oldVehicle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) oldCap = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM bookings WHERE trip_id = ? AND status IN ('PENDING','CONFIRMED')")) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0 && newCap < oldCap) {
                    return "This trip has bookings, so it needs a vehicle with at least " + oldCap + " seats.";
                }
            }
        }
        return null;
    }

    private String checkPerson(Connection c, int userId, String role) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT role, status, availability FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "That person no longer exists.";
                if (!role.equals(rs.getString(1))) return "The selected " + role.toLowerCase() + " has a different role.";
                if (!"ACTIVE".equals(rs.getString(2)) || !"AVAILABLE".equals(rs.getString(3))) {
                    return "The selected " + role.toLowerCase() + " is not available.";
                }
            }
        }
        return null;
    }

    private String checkBusyPerson(Connection c, int tripId, int userId, LocalDate d, LocalTime t, int minutes, String what)
            throws SQLException {
        String sql = "SELECT t.departure, r.duration_min FROM trips t JOIN routes r ON r.id = t.route_id "
                + "WHERE (t.driver_id = ? OR t.helper_id = ?) AND t.trip_date = ? AND t.status = 'SCHEDULED' AND t.id <> ?";
        return overlap(c, sql, new Object[]{userId, userId, java.sql.Date.valueOf(d), tripId}, t, minutes, what);
    }

    private String checkBusy(Connection c, int tripId, String cond, int id, LocalDate d, LocalTime t, int minutes, String what)
            throws SQLException {
        String sql = "SELECT t.departure, r.duration_min FROM trips t JOIN routes r ON r.id = t.route_id WHERE " + cond
                + " AND t.trip_date = ? AND t.status = 'SCHEDULED' AND t.id <> ?";
        return overlap(c, sql, new Object[]{id, java.sql.Date.valueOf(d), tripId}, t, minutes, what);
    }

    private String overlap(Connection c, String sql, Object[] params, LocalTime t, int minutes, String what) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                int start = t.getHour() * 60 + t.getMinute();
                while (rs.next()) {
                    LocalTime o = rs.getTime(1).toLocalTime();
                    int os = o.getHour() * 60 + o.getMinute();
                    if (os < start + minutes && start < os + rs.getInt(2)) {
                        return "That " + what + " is already on another trip that overlaps this time.";
                    }
                }
            }
        }
        return null;
    }

    private void notify(Connection c, int userId, int tripId, String title, String body) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO notifications (user_id, title, body, trip_id) VALUES (?,?,?,?)")) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setString(3, body);
            ps.setInt(4, tripId);
            ps.executeUpdate();
        }
    }

    private String run(String sql, Object... params) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            System.out.println("staff op error: " + e.getMessage());
            return "Could not save: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }
}
