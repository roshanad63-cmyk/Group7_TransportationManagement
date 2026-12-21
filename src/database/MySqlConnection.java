package database;

import java.awt.GraphicsEnvironment;
import java.awt.KeyboardFocusManager;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class MySqlConnection implements DatabaseConnection {
    private static volatile String password = System.getenv("GATI_DB_PASSWORD");
    private static volatile String user = System.getenv().getOrDefault("GATI_DB_USER", "root");
    private static final String PORT = System.getenv().getOrDefault("GATI_DB_PORT", "3306");

    private static void credentials() throws SQLException {
        if (password != null) return;
        if (GraphicsEnvironment.isHeadless()) {
            throw new SQLException("Set GATI_DB_USER and GATI_DB_PASSWORD for non-interactive use.");
        }
        Runnable prompt = () -> {
            if (password != null) return;
            JTextField login = new JTextField(user, 20);
            JPasswordField field = new JPasswordField(20);
            var owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
            int ok = JOptionPane.showConfirmDialog(owner, new Object[]{
                "MySQL on localhost:" + PORT + " / gati", "Username", login,
                "Password (kept only for this session)", field},
                "Connect to Gati", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok == JOptionPane.OK_OPTION) {
                user = login.getText().strip();
                char[] secret = field.getPassword();
                password = new String(secret);
                Arrays.fill(secret, '\0');
            }
            field.setText("");
        };
        try {
            if (SwingUtilities.isEventDispatchThread()) prompt.run();
            else SwingUtilities.invokeAndWait(prompt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Connection interrupted.", e);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new SQLException("Could not prompt for MySQL credentials.", e);
        }
        if (password == null) throw new SQLException("Connection cancelled.");
    }

    public static Connection connect() throws SQLException {
        if (!PORT.matches("[0-9]{1,5}") || Integer.parseInt(PORT) < 1 || Integer.parseInt(PORT) > 65535) {
            throw new SQLException("Invalid GATI_DB_PORT.");
        }
        credentials();
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost:" + PORT
                + "/gati?connectTimeout=4000&socketTimeout=12000", user, password);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1045) password = null;
            throw e;
        }
    }

    @Override public Connection openConnection() {
        try { return connect(); }
        catch (SQLException e) {
            System.err.println("Gati database connection failed: " + e.getMessage());
            return null;
        }
    }

    @Override public void closeConnection(Connection conn) {
        if (conn == null) return;
        try { conn.close(); }
        catch (SQLException e) { System.err.println("Closing MySQL failed: " + e.getMessage()); }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection conn = connect(); Statement s = conn.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM vehicles")) {
            r.next();
            System.out.println("Connected to " + conn.getCatalog() + ". Vehicles: " + r.getInt(1));
        }
    }
}
