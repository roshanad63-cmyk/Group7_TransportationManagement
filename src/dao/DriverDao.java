package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.DriverTripInfo;

/** Trips of one driver or helper: list, accept / reject, passenger manifest. */
public class DriverDao {

    private static final String NO_DB = "Could not reach the database.";
    private final MySqlConnection mysql = new MySqlConnection();

    /** Trips assigned to this person, soonest first. Only rows that really have them as driver or helper. */
    public List<DriverTripInfo> listFor(int userId) {
        List<DriverTripInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        String sql = "SELECT t.id, r.origin, r.destination, t.trip_date, t.departure, t.status, v.name, v.plate, v.capacity, "
                + "CASE WHEN t.driver_id = ? THEN 'DRIVER' ELSE 'HELPER' END AS my_role, "
                + "CASE WHEN t.driver_id = ? THEN t.driver_response ELSE t.helper_response END AS my_response, "
                + "CASE WHEN t.driver_id = ? THEN h.full_name ELSE d.full_name END AS partner, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.trip_id = t.id AND b.status = 'CONFIRMED') AS confirmed "
                + "FROM trips t JOIN routes r ON r.id = t.route_id JOIN vehicles v ON v.id = t.vehicle_id "
                + "LEFT JOIN users d ON d.id = t.driver_id LEFT JOIN users h ON h.id = t.helper_id "
                + "WHERE (t.driver_id = ? OR t.helper_id = ?) AND t.status = 'SCHEDULED' "
                + "AND TIMESTAMP(t.trip_date,t.departure) > NOW() ORDER BY t.trip_date, t.departure";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) ps.setInt(i, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DriverTripInfo t = new DriverTripInfo();
                    t.tripId = rs.getInt(1);
                    t.origin = rs.getString(2);
                    t.destination = rs.getString(3);
                    t.date = rs.getDate(4).toLocalDate();
                    t.time = rs.getTime(5).toLocalTime();
                    t.tripStatus = rs.getString(6);
                    t.vehicleName = rs.getString(7);
                    t.plate = rs.getString(8);
                    t.capacity = rs.getInt(9);
                    t.myRole = rs.getString("my_role");
                    t.response = rs.getString("my_response");
                    t.partner = rs.getString("partner");
                    t.confirmed = rs.getInt("confirmed");
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            System.out.println("driver trips error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    public DriverTripInfo find(int tripId, int userId) {
        for (DriverTripInfo t : listFor(userId)) if (t.tripId == tripId) return t;
        return null;
    }

    /** Accepts or rejects. A rejection also notifies all staff. Returns an error or null. */
    public String respond(int tripId, int userId, String personName, boolean accept) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            c.setAutoCommit(false);
            String value = accept ? "ACCEPTED" : "REJECTED";
            int changed = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE trips SET driver_response = ? WHERE id = ? AND driver_id = ? AND driver_response = 'PENDING' "
                    + "AND status = 'SCHEDULED'")) {
                ps.setString(1, value);
                ps.setInt(2, tripId);
                ps.setInt(3, userId);
                changed += ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE trips SET helper_response = ? WHERE id = ? AND helper_id = ? AND helper_response = 'PENDING' "
                    + "AND status = 'SCHEDULED'")) {
                ps.setString(1, value);
                ps.setInt(2, tripId);
                ps.setInt(3, userId);
                changed += ps.executeUpdate();
            }
            if (changed == 0) {
                c.rollback();
                return "This trip is no longer waiting for your response.";
            }
            if (!accept) {
                String route = "";
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT r.origin, r.destination, t.trip_date, t.departure FROM trips t JOIN routes r ON r.id = t.route_id WHERE t.id = ?")) {
                    ps.setInt(1, tripId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) route = rs.getString(1) + " → " + rs.getString(2) + " on " + rs.getDate(3) + " " + rs.getTime(4);
                    }
                }
                try (PreparedStatement sel = c.prepareStatement("SELECT id FROM users WHERE role = 'STAFF' AND status = 'ACTIVE'");
                     ResultSet rs = sel.executeQuery();
                     PreparedStatement ins = c.prepareStatement(
                             "INSERT INTO notifications (user_id, title, body, trip_id) VALUES (?,?,?,?)")) {
                    while (rs.next()) {
                        ins.setInt(1, rs.getInt(1));
                        ins.setString(2, "Trip rejected");
                        ins.setString(3, personName + " rejected " + route + ". Please assign someone else.");
                        ins.setInt(4, tripId);
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
            c.commit();
            return null;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("respond error: " + e.getMessage());
            return "Could not save your response: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

    /**
     * Confirmed passengers of a trip, but only when the trip is assigned to this person.
     * Each row: seat, passenger, phone, booking code, note. Returns null when the trip is not theirs.
     */
    public List<String[]> manifest(int tripId, int userId) {
        if (find(tripId, userId) == null) return null;
        List<String[]> rows = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return rows;
        String sql = "SELECT b.seat, u.full_name, u.phone, b.code, b.id, b.note FROM bookings b JOIN users u ON u.id = b.user_id "
                + "WHERE b.trip_id = ? AND b.status = 'CONFIRMED'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString(4);
                    if (code == null || code.isEmpty()) code = String.format("GT-%04d", rs.getInt(5));
                    String phone = rs.getString(3);
                    String note = rs.getString(6);
                    rows.add(new String[]{rs.getString(1), rs.getString(2), phone == null ? "-" : phone, code,
                        note == null || note.isEmpty() ? "-" : note});
                }
            }
        } catch (SQLException e) {
            System.out.println("manifest error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return rows;
    }
}
