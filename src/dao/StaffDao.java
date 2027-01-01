package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.StaffInfo;
import model.StaffMember;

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

    public String setInactive(int id) {
        Connection c = mysql.openConnection();
        if (c == null) return NO_DB;
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET status='INACTIVE' WHERE id=? AND role IN ('STAFF','DRIVER','HELPER')")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1 ? null : "This account no longer exists.";
        } catch (SQLException e) {
            return "Could not mark the account inactive: " + e.getMessage();
        } finally {
            mysql.closeConnection(c);
        }
    }

        public List<StaffMember> search(String keyword, String status) {
            List<StaffMember> list = new ArrayList<>();
            Connection c = mysql.openConnection();
            if (c == null) return list;
            String sql = "SELECT id, full_name, email, phone, status, created_at FROM users WHERE role='STAFF' "
                    + "AND (?='' OR full_name LIKE ? OR email LIKE ?) "
                    + "AND (?='Any status' OR status=?) ORDER BY full_name";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                String q = keyword == null ? "" : keyword.trim().toLowerCase();
                String pattern = "%" + q + "%";
                ps.setString(1, q);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, status == null ? "Any status" : status);
                ps.setString(5, status == null ? "Any status" : status);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(readMember(rs, false));
                }
            } catch (SQLException e) {
                System.out.println("staff search error: " + e.getMessage());
            } finally {
                mysql.closeConnection(c);
            }
            return list;
        }

        public int countAll() {
            return count("SELECT COUNT(*) FROM users WHERE role='STAFF'");
        }

        public int insert(StaffMember m, String passwordHash) {
            Connection c = mysql.openConnection();
            if (c == null) return 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (full_name,email,password_hash,phone,role,status,email_verified) "
                    + "VALUES (?, ?, ?, ?, 'STAFF', ?, 1)", PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, m.getFullName());
                ps.setString(2, m.getEmail());
                ps.setString(3, passwordHash);
                ps.setString(4, m.getPhone());
                ps.setString(5, m.getStatus());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                System.out.println("staff insert error: " + e.getMessage());
                return 0;
            } finally {
                mysql.closeConnection(c);
            }
        }

        public boolean update(StaffMember m) {
            return run("UPDATE users SET full_name=?, email=?, phone=?, status=? WHERE id=? AND role='STAFF'",
                    m.getFullName(), m.getEmail(), m.getPhone(), m.getStatus(), m.getId());
        }

        public void setStatus(int id, String status) {
            run("UPDATE users SET status=? WHERE id=? AND role='STAFF'", status, id);
        }

        public boolean emailExists(String email, int ownId) {
            Connection c = mysql.openConnection();
            if (c == null) return false;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM users WHERE email=? AND id<>? LIMIT 1")) {
                ps.setString(1, email);
                ps.setInt(2, ownId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            } catch (SQLException e) {
                System.out.println("staff email exists error: " + e.getMessage());
                return false;
            } finally {
                mysql.closeConnection(c);
            }
        }

        public List<StaffMember> searchCrew(String keyword, String role, String availability) {
            List<StaffMember> list = new ArrayList<>();
            Connection c = mysql.openConnection();
            if (c == null) return list;
            String sql = "SELECT id, full_name, email, phone, role, license_no, availability, status, created_at "
                    + "FROM users WHERE role IN ('DRIVER','HELPER') "
                    + "AND (?='' OR full_name LIKE ? OR email LIKE ?) "
                    + "AND (?='All roles' OR role=?) "
                    + "AND (?='Any availability' OR availability=? OR (?='Inactive' AND status='INACTIVE')) ORDER BY full_name";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                String q = keyword == null ? "" : keyword.trim().toLowerCase();
                String pattern = "%" + q + "%";
                String r = role == null ? "All roles" : role.toUpperCase();
                String a = availability == null ? "Any availability" : availability.toUpperCase();
                ps.setString(1, q); ps.setString(2, pattern); ps.setString(3, pattern);
                ps.setString(4, r); ps.setString(5, r);
                ps.setString(6, a); ps.setString(7, a); ps.setString(8, a);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(readMember(rs, true));
                }
            } catch (SQLException e) {
                System.out.println("crew search error: " + e.getMessage());
            } finally {
                mysql.closeConnection(c);
            }
            return list;
        }

        public int countCrew() {
            return count("SELECT COUNT(*) FROM users WHERE role IN ('DRIVER','HELPER')");
        }

        public int insertCrew(StaffMember m, String passwordHash) {
            Connection c = mysql.openConnection();
            if (c == null) return 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (full_name,email,password_hash,phone,role,license_no,availability,status,email_verified) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)", PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, m.getFullName()); ps.setString(2, m.getEmail()); ps.setString(3, passwordHash);
                ps.setString(4, m.getPhone()); ps.setString(5, m.getRole()); ps.setString(6, m.getLicenceNumber());
                ps.setString(7, m.getAvailability()); ps.setString(8, m.getStatus());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                System.out.println("crew insert error: " + e.getMessage());
                return 0;
            } finally {
                mysql.closeConnection(c);
            }
        }

        public boolean updateCrew(StaffMember m) {
            return run("UPDATE users SET full_name=?, email=?, phone=?, role=?, license_no=?, availability=?, status=? "
                    + "WHERE id=? AND role IN ('DRIVER','HELPER')", m.getFullName(), m.getEmail(), m.getPhone(),
                    m.getRole(), m.getLicenceNumber(), m.getAvailability(), m.getStatus(), m.getId());
        }

        public boolean deleteCrew(int id) {
            Connection c = mysql.openConnection();
            if (c == null) return false;
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM users WHERE id=? AND role IN ('DRIVER','HELPER')")) {
                ps.setInt(1, id);
                return ps.executeUpdate() == 1;
            } catch (SQLException e) {
                System.out.println("crew delete error: " + e.getMessage());
                return false;
            } finally {
                mysql.closeConnection(c);
            }
        }

        public void deactivateCrew(int id) {
            run("UPDATE users SET status='INACTIVE' WHERE id=? AND role IN ('DRIVER','HELPER')", id);
        }

        public static boolean isInUse(Exception e) {
            return e instanceof SQLException sql && sql.getErrorCode() == 1451;
        }

        public static boolean isDuplicate(Exception e) {
            return e instanceof SQLException sql && sql.getErrorCode() == 1062;
        }

        private int count(String sql) {
            Connection c = mysql.openConnection();
            if (c == null) return 0;
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            } catch (SQLException e) {
                System.out.println("staff count error: " + e.getMessage());
                return 0;
            } finally {
                mysql.closeConnection(c);
            }
        }

        private boolean run(String sql, Object... values) {
            Connection c = mysql.openConnection();
            if (c == null) return false;
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
                return ps.executeUpdate() == 1;
            } catch (SQLException e) {
                System.out.println("staff update error: " + e.getMessage());
                return false;
            } finally {
                mysql.closeConnection(c);
            }
        }

        private StaffMember readMember(ResultSet rs, boolean crew) throws SQLException {
            StaffMember m = new StaffMember();
            m.setId(rs.getInt("id"));
            m.setFullName(rs.getString("full_name"));
            m.setEmail(rs.getString("email"));
            m.setPhone(rs.getString("phone"));
            m.setStatus(rs.getString("status"));
            java.sql.Timestamp t = rs.getTimestamp("created_at");
            if (t != null) m.setJoined(t.toLocalDateTime().toLocalDate());
            if (crew) {
                m.setRole(rs.getString("role"));
                m.setLicenceNumber(rs.getString("license_no"));
                m.setAvailability(rs.getString("availability"));
            }
            return m;
        }
}
