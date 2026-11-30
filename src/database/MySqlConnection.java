package database;

import java.sql.Connection;
import java.sql.*;

public class MySqlConnection implements DatabaseConnection
{
    @Override
    public Connection openConnection()
    {
        try
        {
            String database="local";
            String username="root";
            String password="YourNewPassword";
            Connection connection;
            connection=DriverManager.getConnection("jdbc:mysql://localhost:3306/"+database,username,password);
            if(connection==null)
            {
                System.out.println("Not connected");
            }
            else
            {
                System.out.println("Connection sucessful");
            }
            return connection;
        }
        catch(Exception e)
        {
            System.out.print(e);
        }
        return null;
    }
    public static void main(String[] args)
    {
        new MySqlConnection().openConnection();
    }
}