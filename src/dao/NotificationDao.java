package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.NotificationInfo;

public class NotificationDao {

    private final MySqlConnection mysql = new MySqlConnection();

    public List<NotificationInfo> list(int userId) {
        List<NotificationInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, title, body, trip_id, is_read, created_at FROM notifications WHERE user_id = ? "
                + "ORDER BY created_at DESC, id DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NotificationInfo n = new NotificationInfo();
                    n.id = rs.getInt("id");
                    n.title = rs.getString("title");
                    n.body = rs.getString("body");
                    int trip = rs.getInt("trip_id");
                    n.tripId = rs.wasNull() ? null : trip;
                    n.read = rs.getBoolean("is_read");
                    java.sql.Timestamp t = rs.getTimestamp("created_at");
                    if (t != null) n.createdAt = t.toLocalDateTime();
                    list.add(n);
                }
            }
        } catch (SQLException e) {
            System.out.println("notifications error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    public boolean markRead(int id, int userId) {
        return run("UPDATE notifications SET is_read = 1 WHERE id = ? AND user_id = ?", id, userId);
    }

    public boolean markAllRead(int userId) {
        return run("UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0", userId);
    }

    private boolean run(String sql, Object... params) {
        Connection c = mysql.openConnection();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("notification update error: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(c);
        }
    }
}
