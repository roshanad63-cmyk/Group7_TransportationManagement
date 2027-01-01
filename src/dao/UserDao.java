package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import model.UserData;

public class UserDao {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private final MySqlConnection mysql = new MySqlConnection();


    /** Inserts a new user. Returns true on success. */
    public boolean signUp(UserData user) {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return false;
        }
        String sql = "INSERT INTO users (full_name, email, password_hash, dob, phone) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            if (user.getDob() == null) {
                ps.setNull(4, java.sql.Types.DATE);
            } else {
                ps.setDate(4, java.sql.Date.valueOf(user.getDob()));
            }
            ps.setString(5, user.getPhone());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("signUp error: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    public boolean emailExists(String email) {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return false;
        }
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("emailExists error: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /** Returns the user with this email, or null if none (or on DB error). */
    public UserData findByEmail(String email) {
        return findOne("SELECT id, full_name, email, password_hash, dob, phone, role, status, locked, lock_until, email_verified, "
                + "failed_attempts, notify_booking, notify_trips, created_at, profile_picture FROM users WHERE email = ?", email);
    }

    /** Returns the user with this id, or null. */
    public UserData findById(int id) {
        return findOne("SELECT id, full_name, email, password_hash, dob, phone, role, status, locked, lock_until, email_verified, "
                + "failed_attempts, notify_booking, notify_trips, created_at, profile_picture FROM users WHERE id = ?", id);
    }

    private UserData findOne(String sql, Object param) {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return null;
        }
        ensureColumns(conn);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserData u = new UserData();
                u.setId(rs.getInt("id"));
                u.setFullName(rs.getString("full_name"));
                u.setEmail(rs.getString("email"));
                u.setPasswordHash(rs.getString("password_hash"));
                java.sql.Date dob = rs.getDate("dob");
                u.setDob(dob == null ? null : dob.toString());
                u.setPhone(rs.getString("phone"));
                u.setRole(rs.getString("role"));
                u.setStatus(rs.getString("status"));
                u.setLocked(rs.getBoolean("locked"));
                java.sql.Timestamp lockUntil = rs.getTimestamp("lock_until");
                u.setLockUntil(lockUntil == null ? null : lockUntil.toLocalDateTime());
                u.setEmailVerified(rs.getBoolean("email_verified"));
                u.setFailedAttempts(rs.getInt("failed_attempts"));
                u.setNotifyBooking(rs.getBoolean("notify_booking"));
                u.setNotifyTrips(rs.getBoolean("notify_trips"));
                java.sql.Timestamp created = rs.getTimestamp("created_at");
                u.setCreatedAt(created == null ? null : created.toLocalDateTime().toLocalDate());
                byte[] picture = rs.getBytes("profile_picture");
                u.setProfilePicture(picture);
                return u;
            }
        } catch (SQLException e) {
            System.out.println("findOne error: " + e.getMessage());
            return null;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    /** Increments failed_attempts and locks the account after MAX_FAILED_ATTEMPTS. */
    public void recordFailedAttempt(int userId) {
        // MySQL evaluates SET assignments left to right, so 'locked' sees the incremented value.
        exec("UPDATE users SET failed_attempts = failed_attempts + 1, "
                + "locked = IF(failed_attempts >= " + MAX_FAILED_ATTEMPTS + ", 1, 0), "
                + "lock_until = IF(failed_attempts >= " + MAX_FAILED_ATTEMPTS
                + ", NOW() + INTERVAL 15 MINUTE, NULL) WHERE id = ?", userId);
    }

    public void resetFailedAttempts(int userId) {
        exec("UPDATE users SET failed_attempts = 0, locked = 0, lock_until = NULL WHERE id = ?", userId);
    }


    public boolean updateProfile(int userId, String fullName, String phone) {
        return exec("UPDATE users SET full_name = ?, phone = ? WHERE id = ?", fullName, phone, userId);
    }

    public boolean updateProfilePicture(int userId, byte[] picture) {
        return exec("UPDATE users SET profile_picture = ? WHERE id = ?", picture, userId);
    }

    public boolean updateEmail(int userId, String email) {
        return exec("UPDATE users SET email = ? WHERE id = ?", email, userId);
    }

    /** Marks the email address as verified (after the code was entered correctly). */
    public boolean markVerified(int userId) {
        return exec("UPDATE users SET email_verified = 1 WHERE id = ?", userId);
    }

    /** Sets a new password and clears any lock from failed login attempts. */
    public boolean resetPassword(int userId, String newHash) {
        return exec("UPDATE users SET password_hash = ?, failed_attempts = 0, locked = 0, lock_until = NULL WHERE id = ?", newHash, userId);
    }

    public boolean updatePassword(int userId, String newHash) {
        return exec("UPDATE users SET password_hash = ? WHERE id = ?", newHash, userId);
    }

    public boolean updateNotifications(int userId, boolean booking, boolean trips) {
        return exec("UPDATE users SET notify_booking = ?, notify_trips = ? WHERE id = ?",
                booking ? 1 : 0, trips ? 1 : 0, userId);
    }

    /**
     * "Deletes" the account by marking it INACTIVE. A hard delete would fail (or
     * destroy history) because bookings and trips reference the user.
     */
    public boolean deactivate(int userId) {
        return exec("UPDATE users SET status = 'INACTIVE' WHERE id = ?", userId);
    }

    private boolean exec(String sql, Object... params) {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("update error: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }

    }

    private void ensureColumns(Connection conn) {
        try (Statement s = conn.createStatement()) {
            s.execute("ALTER TABLE users ADD COLUMN lock_until DATETIME NULL");
        } catch (SQLException e) {
            if (e.getErrorCode() != 1060) System.out.println("lock_until migration error: " + e.getMessage());
        }
        try (Statement s = conn.createStatement()) {
            s.execute("ALTER TABLE users ADD COLUMN profile_picture LONGBLOB NULL");
        } catch (SQLException e) {
            if (e.getErrorCode() != 1060) System.out.println("profile_picture migration error: " + e.getMessage());
        }
    }
}
