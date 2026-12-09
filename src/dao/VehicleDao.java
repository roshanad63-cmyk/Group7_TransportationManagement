package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.CompareItem;
import model.VehicleInfo;

public class VehicleDao {

    private final MySqlConnection mysql = new MySqlConnection();

    /**
     * Ids of up to {@code limit} upcoming scheduled trips on the route of the
     * next departing trip. Used as the default selection for the compare page.
     */
    public List<Integer> findUpcomingTripIdsOnNextRoute(int limit) {
        List<Integer> ids = new ArrayList<>();
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return ids;
        }
        String sql = "SELECT t.id FROM trips t "
                + "WHERE t.status = 'SCHEDULED' AND t.trip_date >= CURDATE() "
                + "AND t.route_id = (SELECT t2.route_id FROM trips t2 "
                + "    WHERE t2.status = 'SCHEDULED' AND t2.trip_date >= CURDATE() "
                + "    ORDER BY t2.trip_date, t2.departure LIMIT 1) "
                + "ORDER BY t.trip_date, t.departure LIMIT ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println("findUpcomingTripIdsOnNextRoute error: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return ids;
    }

    public List<CompareItem> findCompareItems(List<Integer> tripIds) {
        List<CompareItem> items = new ArrayList<>();
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return items;
        }
        String sql = "SELECT t.id, t.trip_date, t.departure, "
                + "v.name, v.type, v.capacity, v.amenities, v.status AS vehicle_status, v.fare_factor, "
                + "r.origin, r.destination, r.duration_min, r.base_fare, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.trip_id = t.id "
                + "    AND b.status IN ('PENDING','CONFIRMED')) AS booked "
                + "FROM trips t JOIN vehicles v ON v.id = t.vehicle_id JOIN routes r ON r.id = t.route_id "
                + "WHERE t.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int tripId : tripIds) {
                ps.setInt(1, tripId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        CompareItem c = new CompareItem();
                        c.tripId = rs.getInt("id");
                        c.tripDate = rs.getDate("trip_date").toLocalDate();
                        c.departure = rs.getTime("departure").toLocalTime();
                        c.vehicleName = rs.getString("name");
                        c.type = rs.getString("type");
                        c.capacity = rs.getInt("capacity");
                        c.amenities = rs.getString("amenities");
                        c.status = rs.getString("vehicle_status");
                        c.origin = rs.getString("origin");
                        c.destination = rs.getString("destination");
                        c.durationMin = rs.getInt("duration_min");
                        c.fare = (int) Math.round(rs.getInt("base_fare") * rs.getDouble("fare_factor"));
                        c.seatsLeft = Math.max(0, c.capacity - rs.getInt("booked"));
                        items.add(c);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("findCompareItems error: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return items;
    }

    /** All vehicles with the cheapest fare per seat over active routes. */
    public List<VehicleInfo> findAllVehicles() {
        List<VehicleInfo> list = new ArrayList<>();
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return list;
        }
        String sql = "SELECT v.id, v.name, v.plate, v.type, v.capacity, v.amenities, v.status, v.fare_factor, "
                + "(SELECT MIN(base_fare) FROM routes WHERE status = 'ACTIVE') AS min_fare "
                + "FROM vehicles v ORDER BY v.fare_factor, v.name";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                VehicleInfo v = new VehicleInfo();
                v.id = rs.getInt("id");
                v.name = rs.getString("name");
                v.plate = rs.getString("plate");
                v.type = rs.getString("type");
                v.capacity = rs.getInt("capacity");
                v.amenities = rs.getString("amenities");
                v.status = rs.getString("status");
                int min = rs.getInt("min_fare");
                v.fareFrom = rs.wasNull() ? null : (int) Math.round(min * rs.getDouble("fare_factor"));
                list.add(v);
            }
        } catch (SQLException e) {
            System.out.println("findAllVehicles error: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return list;
    }

    /** Id of the vehicle's next upcoming scheduled trip, or null if it has none. */
    public Integer findNextTripId(int vehicleId) {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return null;
        }
        String sql = "SELECT id FROM trips WHERE vehicle_id = ? AND status = 'SCHEDULED' "
                + "AND (trip_date > CURDATE() OR (trip_date = CURDATE() AND departure >= CURTIME())) "
                + "ORDER BY trip_date, departure LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        } catch (SQLException e) {
            System.out.println("findNextTripId error: " + e.getMessage());
            return null;
        } finally {
            mysql.closeConnection(conn);
        }
    }
}
