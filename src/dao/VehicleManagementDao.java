package dao;

import database.MySqlConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class VehicleManagementDao {
    public record Vehicle(int id, String name, String plate, String type,
                          int capacity, String amenities, String status) {}

    public List<Vehicle> load() throws SQLException {
        try (Connection c = MySqlConnection.connect()) {
            return load(c);
        }
    }

    // Connection overloads let a caller share a transaction or a session-local table.
    List<Vehicle> load(Connection c) throws SQLException {
        List<Vehicle> result = new ArrayList<>();
        try (PreparedStatement p = c.prepareStatement(
                "SELECT id,name,plate,type,capacity,amenities,status FROM vehicles ORDER BY id DESC");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                result.add(new Vehicle(r.getInt(1), r.getString(2), r.getString(3), r.getString(4),
                    r.getInt(5), r.getString(6), switch (r.getString(7)) {
                        case "AVAILABLE" -> "Available";
                        case "UNAVAILABLE" -> "Unavailable";
                        default -> throw new SQLException("Unexpected status in vehicles.");
                    }));
            }
        }
        return result;
    }

    public Vehicle save(Vehicle v) throws SQLException {
        try (Connection c = MySqlConnection.connect()) {
            return save(c, v);
        }
    }

    Vehicle save(Connection c, Vehicle v) throws SQLException {
        boolean add = v.id() == 0;
        String sql = add
            ? "INSERT INTO vehicles(name,plate,type,capacity,amenities,status) VALUES(?,?,?,?,?,?)"
            : "UPDATE vehicles SET name=?,plate=?,type=?,capacity=?,amenities=?,status=? WHERE id=?";
        try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, v.name());
            p.setString(2, v.plate());
            p.setString(3, v.type());
            p.setInt(4, v.capacity());
            p.setString(5, v.amenities());
            p.setString(6, v.status().toUpperCase(Locale.ROOT));
            if (!add) p.setInt(7, v.id());
            if (p.executeUpdate() != 1) throw new SQLException("Vehicle changed. Reopen the screen to refresh.");
            if (!add) return v;
            try (ResultSet keys = p.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Missing vehicle ID. Refresh the list.");
                return new Vehicle(keys.getInt(1), v.name(), v.plate(), v.type(),
                                   v.capacity(), v.amenities(), v.status());
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = MySqlConnection.connect()) {
            delete(c, id);
        }
    }

    void delete(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("DELETE FROM vehicles WHERE id=?")) {
            p.setInt(1, id);
            if (p.executeUpdate() != 1) throw new SQLException("Vehicle no longer exists. Refresh the list.");
        }
    }
}
