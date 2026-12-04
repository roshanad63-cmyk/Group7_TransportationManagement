package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlConnection implements DatabaseConnection
{
    @Override
    public Connection openConnection()
    {
        String database = "college_db";
        String username = "root";
        String password = "1234";

        try
        {
            Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/" + database, username, password);
            System.out.println("Connection successful");
            return connection;
        }
        catch (SQLException e)
        {
            System.out.println("Not connected: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args)
    {
        Connection connection = new MySqlConnection().openConnection();
    }
}