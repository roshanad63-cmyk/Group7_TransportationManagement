package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import model.AdminStats;
import model.ReportData;

/** Read-only numbers for the admin dashboard and the reports page. */
public class ReportDao {

    private final MySqlConnection mysql = new MySqlConnection();

    public AdminStats dashboard() {
        AdminStats s = new AdminStats();
        Connection c = mysql.openConnection();
        if (c == null) return s;
        try {
            s.passengers = count(c, "SELECT COUNT(*) FROM users WHERE role='USER' AND status='ACTIVE'");
            s.vehicles = count(c, "SELECT COUNT(*) FROM vehicles");
            s.vehiclesAvailable = count(c, "SELECT COUNT(*) FROM vehicles WHERE status='AVAILABLE'");
            s.activeRoutes = count(c, "SELECT COUNT(*) FROM routes WHERE status='ACTIVE'");
            String month = "YEAR(created_at) = YEAR(CURDATE()) AND MONTH(created_at) = MONTH(CURDATE())";
            s.bookingsMonth = count(c, "SELECT COUNT(*) FROM bookings WHERE " + month);
            s.confirmedMonth = count(c, "SELECT COUNT(*) FROM bookings WHERE status='CONFIRMED' AND " + month);
            s.staff = count(c, "SELECT COUNT(*) FROM users WHERE role='STAFF'");
            s.drivers = count(c, "SELECT COUNT(*) FROM users WHERE role='DRIVER'");
            s.helpers = count(c, "SELECT COUNT(*) FROM users WHERE role='HELPER'");
            String recent = "SELECT b.id, b.code, u.full_name, r.origin, r.destination, b.status FROM bookings b "
                    + "JOIN users u ON u.id = b.user_id JOIN trips t ON t.id = b.trip_id JOIN routes r ON r.id = t.route_id "
                    + "ORDER BY b.created_at DESC, b.id DESC LIMIT 5";
            try (PreparedStatement ps = c.prepareStatement(recent); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("code");
                    if (code == null || code.isEmpty()) code = String.format("GT-%04d", rs.getInt("id"));
                    String st = rs.getString("status");
                    s.recent.add(new String[]{code, rs.getString("full_name"),
                        rs.getString("origin") + " → " + rs.getString("destination"),
                        st.substring(0, 1) + st.substring(1).toLowerCase()});
                }
            }
        } catch (SQLException e) {
            System.out.println("dashboard error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return s;
    }

    /** Figures for bookings made during the last {@code days} days, including today. */
    public ReportData report(int days) {
        ReportData d = new ReportData();
        LocalDate today = LocalDate.now();
        Map<LocalDate, Integer> perDay = new HashMap<>();
        Connection c = mysql.openConnection();
        if (c != null) {
            String since = "created_at >= DATE_SUB(CURDATE(), INTERVAL " + (days - 1) + " DAY)";
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*), SUM(status='CONFIRMED'), SUM(status='CANCELLED'), "
                        + "COALESCE(SUM(CASE WHEN status='CONFIRMED' THEN fare END),0) FROM bookings WHERE " + since);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        d.bookings = rs.getInt(1);
                        d.confirmed = rs.getInt(2);
                        d.cancelled = rs.getInt(3);
                        d.fareValue = rs.getInt(4);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT DATE(created_at), COUNT(*) FROM bookings WHERE " + since + " GROUP BY DATE(created_at)");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) perDay.put(rs.getDate(1).toLocalDate(), rs.getInt(2));
                }
                String top = "SELECT r.origin, r.destination, COUNT(*) AS n FROM bookings b JOIN trips t ON t.id = b.trip_id "
                        + "JOIN routes r ON r.id = t.route_id WHERE b.status <> 'CANCELLED' AND b." + since
                        + " GROUP BY r.id, r.origin, r.destination ORDER BY n DESC LIMIT 5";
                try (PreparedStatement ps = c.prepareStatement(top); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        d.topRoutes.add(new Object[]{rs.getString(1) + " → " + rs.getString(2), rs.getInt(3)});
                    }
                }
            } catch (SQLException e) {
                System.out.println("report error: " + e.getMessage());
            } finally {
                mysql.closeConnection(c);
            }
        }
        for (int i = days - 1; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            d.days.add(day);
            d.perDay.add(perDay.getOrDefault(day, 0));
        }
        return d;
    }

    private int count(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
