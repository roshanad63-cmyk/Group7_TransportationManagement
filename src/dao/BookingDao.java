package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.BookingInfo;

/** Bookings made by passengers. */
public class BookingDao {

    private static final String SELECT = "SELECT b.id, b.code, b.trip_id, b.seat, b.fare, b.status, b.note, b.created_at, "
            + "t.trip_date, t.departure, t.status AS trip_status, r.origin, r.destination, v.name AS vehicle_name, v.plate "
            + "FROM bookings b JOIN trips t ON t.id = b.trip_id JOIN routes r ON r.id = t.route_id "
            + "JOIN vehicles v ON v.id = t.vehicle_id ";

    private final MySqlConnection mysql = new MySqlConnection();

    /** All bookings of a user, newest trip first. */
    public List<BookingInfo> listForUser(int userId) {
        List<BookingInfo> list = new ArrayList<>();
        Connection c = mysql.openConnection();
        if (c == null) return list;
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE b.user_id = ? ORDER BY t.trip_date DESC, t.departure DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.out.println("listForUser error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return list;
    }

    /** One booking, only if it belongs to this user. */
    public BookingInfo find(int bookingId, int userId) {
        Connection c = mysql.openConnection();
        if (c == null) return null;
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE b.id = ? AND b.user_id = ?")) {
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            System.out.println("find booking error: " + e.getMessage());
            return null;
        } finally {
            mysql.closeConnection(c);
        }
    }

    /** Seats that are already held on a trip (pending or confirmed). */
    public Set<String> takenSeats(int tripId) {
        Set<String> seats = new HashSet<>();
        Connection c = mysql.openConnection();
        if (c == null) return seats;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT seat FROM bookings WHERE trip_id = ? AND status IN ('PENDING','CONFIRMED')")) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) seats.add(rs.getString(1));
            }
        } catch (SQLException e) {
            System.out.println("takenSeats error: " + e.getMessage());
        } finally {
            mysql.closeConnection(c);
        }
        return seats;
    }

    /**
     * Creates a pending booking (and a notification for the passenger) in one transaction.
     * Returns the new booking id, or -1 when the seat was taken in the meantime or the database failed.
     */
    public int create(int userId, int tripId, String seat, int fare, String note, String routeText) {
        Connection c = mysql.openConnection();
        if (c == null) return -1;
        try {
            c.setAutoCommit(false);
            try (PreparedStatement lock = c.prepareStatement("SELECT id FROM trips WHERE id = ? FOR UPDATE")) {
                lock.setInt(1, tripId);
                try (ResultSet rs = lock.executeQuery()) {
                    if (!rs.next()) { c.rollback(); return -1; }
                }
            }
            try (PreparedStatement chk = c.prepareStatement(
                    "SELECT 1 FROM bookings WHERE trip_id = ? AND seat = ? AND status IN ('PENDING','CONFIRMED')")) {
                chk.setInt(1, tripId);
                chk.setString(2, seat);
                try (ResultSet rs = chk.executeQuery()) {
                    if (rs.next()) { c.rollback(); return -1; }
                }
            }
            int id;
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO bookings (user_id, trip_id, seat, fare, note) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ins.setInt(1, userId);
                ins.setInt(2, tripId);
                ins.setString(3, seat);
                ins.setInt(4, fare);
                ins.setString(5, note == null ? "" : note);
                ins.executeUpdate();
                try (ResultSet k = ins.getGeneratedKeys()) {
                    k.next();
                    id = k.getInt(1);
                }
            }
            String code = String.format("GT-%04d", id);
            try (PreparedStatement up = c.prepareStatement("UPDATE bookings SET code = ? WHERE id = ?")) {
                up.setString(1, code);
                up.setInt(2, id);
                up.executeUpdate();
            }
            try (PreparedStatement n = c.prepareStatement(
                    "INSERT INTO notifications (user_id, title, body, trip_id) VALUES (?,?,?,?)")) {
                n.setInt(1, userId);
                n.setString(2, "Booking request sent");
                n.setString(3, code + ": seat " + seat + " on " + routeText + " is waiting for confirmation.");
                n.setInt(4, tripId);
                n.executeUpdate();
            }
            c.commit();
            return id;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            System.out.println("create booking error: " + e.getMessage());
            return -1;
        } finally {
            mysql.closeConnection(c);
        }
    }

    /** Cancels a booking of this user, which frees the seat. Returns true when a row was changed. */
    public boolean cancel(int bookingId, int userId) {
        Connection c = mysql.openConnection();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE bookings SET status = 'CANCELLED' WHERE id = ? AND user_id = ? AND status IN ('PENDING','CONFIRMED')")) {
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("cancel error: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(c);
        }
    }

    private BookingInfo map(ResultSet rs) throws SQLException {
        BookingInfo b = new BookingInfo();
        b.id = rs.getInt("id");
        b.code = rs.getString("code");
        if (b.code == null || b.code.isEmpty()) b.code = String.format("GT-%04d", b.id);
        b.tripId = rs.getInt("trip_id");
        b.origin = rs.getString("origin");
        b.destination = rs.getString("destination");
        b.tripDate = rs.getDate("trip_date").toLocalDate();
        b.departure = rs.getTime("departure").toLocalTime();
        b.vehicleName = rs.getString("vehicle_name");
        b.plate = rs.getString("plate");
        b.seat = rs.getString("seat");
        b.fare = rs.getInt("fare");
        b.status = rs.getString("status");
        b.tripStatus = rs.getString("trip_status");
        b.note = rs.getString("note");
        java.sql.Timestamp t = rs.getTimestamp("created_at");
        if (t != null) b.createdAt = t.toLocalDateTime();
        return b;
    }
}
