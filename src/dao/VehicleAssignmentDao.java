package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.VehicleInfo;

/** Database access for the Vehicle Availability page. Errors are thrown to the caller. */
public class VehicleAssignmentDao {

    private final MySqlConnection mysql = new MySqlConnection();

    public List<VehicleInfo> loadForAssignment() throws SQLException {
        String sql = "SELECT id, name, plate, type, capacity, status FROM vehicles ORDER BY name, id";
        List<VehicleInfo> list = new ArrayList<>();
        try (Connection conn = openOrThrow();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                VehicleInfo v = new VehicleInfo();
                v.id = rs.getInt("id");
                v.name = rs.getString("name");
                v.plate = rs.getString("plate");
                v.type = rs.getString("type");
                v.capacity = rs.getInt("capacity");
                v.status = rs.getString("status");
                list.add(v);
            }
        }
        return list;
    }

    public boolean setStatus(int vehicleId, String status) throws SQLException {
        try (Connection conn = openOrThrow();
                PreparedStatement ps = conn.prepareStatement("UPDATE vehicles SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Takes the vehicle off an upcoming trip that has no active bookings. The
     * trip and its crew stay. Returns false if nothing was changed.
     */
    public boolean removeFromTrip(int tripId, int vehicleId) throws SQLException {
        String sql = "UPDATE trips SET vehicle_id = NULL WHERE id = ? AND vehicle_id = ? "
                + "AND status = 'SCHEDULED' AND TIMESTAMP(trip_date, departure) > NOW() "
                + "AND NOT EXISTS (SELECT 1 FROM bookings b WHERE b.trip_id = trips.id "
                + "    AND b.status IN ('PENDING','CONFIRMED'))";
        try (Connection conn = openOrThrow()) {
            try (java.sql.Statement s = conn.createStatement()) {
                s.execute("SET time_zone = '+05:45'"); // Nepal time, as on Trip Assignment
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, tripId);
                ps.setInt(2, vehicleId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    private Connection openOrThrow() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database. "
                    + "Check that MySQL is running and that the 'gati' database exists.");
        }
        return conn;
    }
}
