package dao;

import database.MySqlConnection;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** One-time 6-digit codes (email verification, password reset, email change). */
public class CodeDao {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final MySqlConnection mysql = new MySqlConnection();

    /** Creates a code valid for 15 minutes and returns it, or null on a database error. */
    public String create(int userId, String purpose, String payload) {
        Connection c = mysql.openConnection();
        if (c == null) return null;
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        try {
            try (PreparedStatement old = c.prepareStatement(
                    "UPDATE codes SET used = 1 WHERE user_id = ? AND purpose = ? AND used = 0")) {
                old.setInt(1, userId);
                old.setString(2, purpose);
                old.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO codes (user_id, purpose, code, payload, expires_at) "
                    + "VALUES (?,?,?,?, DATE_ADD(NOW(), INTERVAL 15 MINUTE))")) {
                ps.setInt(1, userId);
                ps.setString(2, purpose);
                ps.setString(3, code);
                ps.setString(4, payload);
                ps.executeUpdate();
            }
            return code;
        } catch (SQLException e) {
            System.out.println("code create error: " + e.getMessage());
            return null;
        } finally {
            mysql.closeConnection(c);
        }
    }

    /** Checks and consumes a code. Returns its payload ("" if none), or null when wrong/expired/used. */
    public String consume(int userId, String purpose, String code) {
        Connection c = mysql.openConnection();
        if (c == null) return null;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, payload FROM codes WHERE user_id = ? AND purpose = ? AND code = ? AND used = 0 "
                + "AND expires_at > NOW() ORDER BY id DESC LIMIT 1")) {
            ps.setInt(1, userId);
            ps.setString(2, purpose);
            ps.setString(3, code);
            int id;
            String payload;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                id = rs.getInt(1);
                payload = rs.getString(2);
            }
            try (PreparedStatement use = c.prepareStatement("UPDATE codes SET used = 1 WHERE id = ?")) {
                use.setInt(1, id);
                use.executeUpdate();
            }
            return payload == null ? "" : payload;
        } catch (SQLException e) {
            System.out.println("code consume error: " + e.getMessage());
            return null;
        } finally {
            mysql.closeConnection(c);
        }
    }
}
