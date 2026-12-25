package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Database access for the Driver Availability page. */
public class DriverAssignmentDao {

    /** One active driver or helper. */
    public record Crew(int id, String name, String role, String phone, String availability) {
    }

    private final MySqlConnection mysql = new MySqlConnection();

    public List<Crew> findAll() throws SQLException {
        String sql = "SELECT id, full_name, role, phone, availability FROM users "
                + "WHERE role IN ('DRIVER','HELPER') AND status = 'ACTIVE' ORDER BY full_name, id";
        List<Crew> list = new ArrayList<>();
        try (Connection conn = open();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Crew(rs.getInt("id"), rs.getString("full_name"), rs.getString("role"),
                        rs.getString("phone"), rs.getString("availability")));
            }
        }
        return list;
    }

    /**
     * Takes one driver or helper off an upcoming trip. The trip, its vehicle,
     * its bookings and the other crew member stay. Returns false if the
     * assignment changed or the trip is no longer upcoming.
     */
    public boolean removeFromTrip(int tripId, int userId, boolean driver) throws SQLException {
        String who = driver ? "driver" : "helper"; // fixed column names, never user input
        String sql = "UPDATE trips SET " + who + "_id = NULL, " + who + "_response = 'PENDING' "
                + "WHERE id = ? AND " + who + "_id = ? AND status = 'SCHEDULED' "
                + "AND TIMESTAMP(trip_date, departure) > NOW()";
        try (Connection conn = open()) {
            try (java.sql.Statement s = conn.createStatement()) {
                s.execute("SET time_zone = '+05:45'"); // Nepal time, as on Trip Assignment
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, tripId);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    /** Returns false if the person is no longer an active driver or helper. */
    public boolean setAvailability(int id, String availability) throws SQLException {
        String sql = "UPDATE users SET availability = ? "
                + "WHERE id = ? AND role IN ('DRIVER','HELPER') AND status = 'ACTIVE'";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, availability);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database. "
                    + "Check that MySQL is running and that the 'gati' database exists.");
        }
        return conn;
    }
}
