package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class MySqlConnection implements DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/gati";
    private static final String USER = "root";
    private static final String PASSWORD = "12345678";

    @Override
    public Connection openConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (Exception e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}
