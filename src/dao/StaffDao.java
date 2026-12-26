package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.StaffInfo;

/** Staff, driver and helper accounts (everything except passengers and admins). */
public class StaffDao {

    private static final String NO_DB = "Could not reach the database.";
    private final MySqlConnection mysql = new MySqlConnection();

    public List<StaffInfo> list(String... roles) {
        List<StaffInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        String marks = String.join(",", java.util.Collections.nCopies(roles.length, "?"));
        String sql = "SELECT id, full_name, email, phone, role, license_no, availability, status, created_at "
                + "FROM users WHERE role IN (" + marks + ") ORDER BY full_name";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < roles.length; i++) ps.setString(i + 1, roles[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StaffInfo s = new StaffInfo();
                    s.id = rs.getInt("id");
                    s.fullName = rs.getString("full_name");
                    s.email = rs.getString("email");
                    s.phone = rs.getString("phone");
                    s.role = rs.getString("role");
                    s.licenseNo = rs.getString("license_no");
                    s.availability = rs.getString("availability");
                    s.status = rs.getString("status");
                    java.sql.Timestamp t = rs.getTimestamp("created_at");
                    if (t != null) s.createdAt = t.toLocalDateTime().toLocalDate();
                    list.add(s);
                }
            }
        } catch (SQLException e) {
            System.out.println("staff list error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    /** Inserts (id 0) or updates. The hash is required for a new account and optional otherwise. Returns an error or null. */
    public String save(StaffInfo s, String passwordHash) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try {
            if (s.id == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users (full_name, email, password_hash, phone, role, license_no, availability, status, email_verified) "
                        + "VALUES (?,?,?,?,?,?,?,?,1)")) {
                    ps.setString(1, s.fullName);
                    ps.setString(2, s.email);
                    ps.setString(3, passwordHash);
                    ps.setString(4, s.phone);
                    ps.setString(5, s.role);
                    ps.setString(6, s.licenseNo);
                    ps.setString(7, s.availability);
                    ps.setString(8, s.status);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE users SET full_name=?, email=?, phone=?, role=?, license_no=?, availability=?, status=? "
                        + "WHERE id=? AND role IN ('STAFF','DRIVER','HELPER')")) {
                    ps.setString(1, s.fullName);
                    ps.setString(2, s.email);
                    ps.setString(3, s.phone);
                    ps.setString(4, s.role);
                    ps.setString(5, s.licenseNo);
                    ps.setString(6, s.availability);
                    ps.setString(7, s.status);
                    ps.setInt(8, s.id);
                    ps.executeUpdate();
                }
                if (passwordHash != null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE users SET password_hash=?, failed_attempts=0, locked=0 WHERE id=?")) {
                        ps.setString(1, passwordHash);
                        ps.setInt(2, s.id);
                        ps.executeUpdate();
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "That email address is already registered.";
            System.out.println("staff save error: " + e.getMessage());
            return "Could not save: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

    public String delete(int id) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM users WHERE id=? AND role IN ('STAFF','DRIVER','HELPER')")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                return "This account is linked to trips or bookings and cannot be deleted. Set it to Inactive instead.";
            }
            System.out.println("staff delete error: " + e.getMessage());
            return "Could not delete: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }
}
