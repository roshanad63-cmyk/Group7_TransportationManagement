package dao;

import dao.VehicleManagementDao.Vehicle;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Run File in NetBeans. MySQL discards the empty copy and its test rows on close. */
public final class VehicleManagementCheck {
    public static void main(String[] args) throws SQLException {
        VehicleManagementDao dao = new VehicleManagementDao();
        try (Connection c = MySqlConnection.connect(); Statement sql = c.createStatement()) {
            // LIKE needs distinct names. The second copy shadows vehicles in this session only.
            sql.execute("CREATE TEMPORARY TABLE vehicle_template LIKE vehicles");
            sql.execute("CREATE TEMPORARY TABLE vehicles LIKE vehicle_template");
            check(dao.load(c).isEmpty(), "Expected an empty temporary table");
            Vehicle draft = new Vehicle(0, "City Express", "TEST 01", "Bus", 32, "AC", "Available");
            Vehicle first = dao.save(c, draft);
            Vehicle second = dao.save(c, new Vehicle(0, "Valley", "TEST 02", "Van", 8, "", "Unavailable"));
            check(first.id() > 0 && dao.load(c).equals(List.of(second, first)), "Insert and newest first");
            try {
                dao.save(c, draft);
                throw new AssertionError("Duplicate plate was accepted");
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 1062) throw ex;
            }
            sql.executeUpdate("UPDATE vehicles SET fare_factor = 1.25 WHERE plate = 'TEST 01'");
            Vehicle edited = new Vehicle(first.id(), "Express", "TEST 03", "Car", 4, "WiFi", "Unavailable");
            dao.save(c, edited);
            check(dao.load(c).equals(List.of(second, edited)), "Update by ID");
            try (ResultSet rs = sql.executeQuery("SELECT fare_factor FROM vehicles ORDER BY id")) {
                check(rs.next() && rs.getDouble(1) == 1.25, "Preserved fare");
                check(rs.next() && rs.getDouble(1) == 1.0, "Default fare");
            }
            dao.delete(c, edited.id());
            check(dao.load(c).equals(List.of(second)), "Delete by ID");
        }
        System.out.println("Vehicle management checks passed.");
    }

    private static void check(boolean success, String message) {
        if (!success) throw new AssertionError(message);
    }
}
