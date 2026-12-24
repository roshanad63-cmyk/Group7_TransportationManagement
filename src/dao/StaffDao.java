package dao;

import database.MySqlConnection;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.StaffMember;

/**
 * Database access for the Manage Staff page.
 *
 * Staff are the rows of the existing {@code users} table whose {@code role} is
 * STAFF, so a staff member added here can log in through the normal login page.
 * Every query uses a PreparedStatement, and every write is limited to STAFF
 * rows so this class can never touch passengers or administrators.
 */
public class StaffDao {

    private static final String ROLE = "STAFF";
    private static final char LIKE_ESCAPE = '!';

    private final MySqlConnection mysql = new MySqlConnection();

    /**
     * Staff whose name or email contains {@code keyword} (blank = everyone) and
     * whose status equals {@code status} (null or blank = any status).
     */
    public List<StaffMember> search(String keyword, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, full_name, email, phone, status, created_at FROM users WHERE role = ?");
        List<Object> params = new ArrayList<>();
        params.add(ROLE);

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + escapeLike(keyword.trim()) + "%";
            sql.append(" AND (full_name LIKE ? ESCAPE '").append(LIKE_ESCAPE).append("'")
               .append(" OR email LIKE ? ESCAPE '").append(LIKE_ESCAPE).append("')");
            params.add(like);
            params.add(like);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY full_name, id");

        List<StaffMember> list = new ArrayList<>();
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StaffMember m = new StaffMember();
                    m.setId(rs.getInt("id"));
                    m.setFullName(rs.getString("full_name"));
                    m.setEmail(rs.getString("email"));
                    m.setPhone(rs.getString("phone"));
                    m.setStatus(rs.getString("status"));
                    Timestamp created = rs.getTimestamp("created_at");
                    m.setJoined(created == null ? null : created.toLocalDateTime().toLocalDate());
                    list.add(m);
                }
            }
        } finally {
            mysql.closeConnection(conn);
        }
        return list;
    }

    /** How many staff members exist in total (ignores search and filter). */
    public int countAll() throws SQLException {
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role = ?")) {
            ps.setString(1, ROLE);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /**
     * True when any account (staff or not, since login emails are unique across
     * the whole users table) already uses this email. Pass the staff member's own
     * id as {@code excludeId} when editing, or 0 when adding.
     */
    public boolean emailExists(String email, int excludeId) throws SQLException {
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) AND id <> ?")) {
            ps.setString(1, email);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /**
     * Adds a staff member. The password is stored hashed. The email is marked as
     * verified because an administrator created the account. Returns the new id.
     */
    public int insert(StaffMember m, String plainPassword) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, phone, role, status, email_verified) "
                + "VALUES (?,?,?,?,?,?,1)";
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, hashPassword(plainPassword));
            ps.setString(4, m.getPhone());
            ps.setString(5, ROLE);
            ps.setString(6, m.getStatus());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("The staff member could not be saved.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /** Updates name, email, phone and status. Returns false if the staff member no longer exists. */
    public boolean update(StaffMember m) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, status = ? WHERE id = ? AND role = ?";
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getStatus());
            ps.setInt(5, m.getId());
            ps.setString(6, ROLE);
            return ps.executeUpdate() > 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /**
     * Permanently deletes a staff member. Throws an SQLException (see
     * {@link #isInUse(SQLException)}) if other records such as trips still refer to them.
     */
    public boolean delete(int id) throws SQLException {
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ? AND role = ?")) {
            ps.setInt(1, id);
            ps.setString(2, ROLE);
            return ps.executeUpdate() > 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    public boolean setStatus(int id, String status) throws SQLException {
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET status = ? WHERE id = ? AND role = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.setString(3, ROLE);
            return ps.executeUpdate() > 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // ------------------------------------------------ Drivers and helpers

    private static final String CREW = "role IN ('DRIVER','HELPER')";

    /**
     * Drivers and helpers matching the search text and filters. A blank keyword
     * or a null role / availability means "no filter". The availability filter
     * is AVAILABLE, UNAVAILABLE or INACTIVE (an inactive account).
     */
    public List<StaffMember> searchCrew(String keyword, String role, String availability) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT id, full_name, email, phone, role, status, address, "
                + "licence_number, availability, created_at FROM users WHERE " + CREW);
        List<String> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + escapeLike(keyword.trim()) + "%";
            String[] columns = {"full_name", "email", "phone", "licence_number", "address"};
            sql.append(" AND (");
            for (int i = 0; i < columns.length; i++) {
                sql.append(i == 0 ? "" : " OR ").append(columns[i])
                   .append(" LIKE ? ESCAPE '").append(LIKE_ESCAPE).append("'");
                params.add(like);
            }
            sql.append(")");
        }
        if (role != null) {
            sql.append(" AND role = ?");
            params.add(role);
        }
        if (StaffMember.INACTIVE.equals(availability)) {
            sql.append(" AND status = 'INACTIVE'");
        } else if (availability != null) {
            sql.append(" AND status = 'ACTIVE' AND availability = ?");
            params.add(availability);
        }
        sql.append(" ORDER BY full_name, id");

        List<StaffMember> list = new ArrayList<>();
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StaffMember m = new StaffMember(rs.getString("full_name"), rs.getString("email"),
                            rs.getString("phone"), rs.getString("status"));
                    m.setId(rs.getInt("id"));
                    m.setRole(rs.getString("role"));
                    m.setAddress(rs.getString("address"));
                    m.setLicenceNumber(rs.getString("licence_number"));
                    m.setAvailability(rs.getString("availability"));
                    Timestamp created = rs.getTimestamp("created_at");
                    m.setJoined(created == null ? null : created.toLocalDateTime().toLocalDate());
                    list.add(m);
                }
            }
        } finally {
            mysql.closeConnection(conn);
        }
        return list;
    }

    public int countCrew() throws SQLException {
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE " + CREW);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    public int insertCrew(StaffMember m, String plainPassword) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, phone, role, status, address, licence_number, "
                + "availability, password_hash, email_verified) VALUES (?,?,?,?,?,?,?,?,?,1)";
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setCrewValues(ps, m);
            ps.setString(9, hashPassword(plainPassword));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /** Returns false if this driver or helper no longer exists. */
    public boolean updateCrew(StaffMember m) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, role = ?, status = ?, address = ?, "
                + "licence_number = ?, availability = ? WHERE id = ? AND " + CREW;
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            setCrewValues(ps, m);
            ps.setInt(9, m.getId());
            return ps.executeUpdate() > 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    public boolean deleteCrew(int id) throws SQLException {
        return changeCrew("DELETE FROM users WHERE id = ? AND " + CREW, id);
    }

    public boolean deactivateCrew(int id) throws SQLException {
        return changeCrew("UPDATE users SET status = 'INACTIVE' WHERE id = ? AND " + CREW, id);
    }

    private boolean changeCrew(String sql, int id) throws SQLException {
        Connection conn = open();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /** Fills parameters 1 to 8, shared by insertCrew and updateCrew. */
    private static void setCrewValues(PreparedStatement ps, StaffMember m) throws SQLException {
        String[] values = {m.getFullName(), m.getEmail(), m.getPhone(), m.getRole(), m.getStatus(),
            m.getAddress(), "DRIVER".equals(m.getRole()) ? m.getLicenceNumber() : null, m.getAvailability()};
        for (int i = 0; i < values.length; i++) {
            ps.setString(i + 1, values[i]);
        }
    }

    /** MySQL error 1062: a UNIQUE key (the email) was violated. */
    public static boolean isDuplicate(SQLException e) {
        return e.getErrorCode() == 1062;
    }

    /** MySQL errors 1451 / 1217: the row is still referenced by another table. */
    public static boolean isInUse(SQLException e) {
        return e.getErrorCode() == 1451 || e.getErrorCode() == 1217;
    }

    private Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database. "
                    + "Check that MySQL is running and that the 'gati' database exists.");
        }
        return conn;
    }

    private static String escapeLike(String s) {
        return s.replace("" + LIKE_ESCAPE, "" + LIKE_ESCAPE + LIKE_ESCAPE)
                .replace("%", LIKE_ESCAPE + "%")
                .replace("_", LIKE_ESCAPE + "_");
    }

    /**
     * Salted PBKDF2 hash in the same format the login page checks:
     * base64(salt):base64(hash). Kept here so this page does not depend on where
     * PasswordUtil lives in each branch; it can call PasswordUtil.hash instead.
     */
    private static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = f.generateSecret(new PBEKeySpec(password.toCharArray(), salt, 65536, 256)).getEncoded();
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (java.security.NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }
}
