package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.RouteStop;
import model.TripResult;

public class TripDao {

    private static final String BASE_SELECT = "SELECT t.id, t.route_id, t.trip_date, t.departure, "
            + "r.origin, r.destination, r.distance_km, r.duration_min, r.base_fare, "
            + "v.name, v.type, v.capacity, v.status AS vehicle_status, v.fare_factor, "
            + "(SELECT COUNT(*) FROM bookings b WHERE b.trip_id = t.id "
            + "    AND b.status IN ('PENDING','CONFIRMED')) AS booked, "
            + "(SELECT COUNT(*) FROM route_stops s WHERE s.route_id = r.id) AS stop_total, "
            + "(SELECT GROUP_CONCAT(s.name ORDER BY s.seq SEPARATOR ' · ') FROM route_stops s "
            + " WHERE s.route_id=r.id AND s.seq>(SELECT MIN(seq) FROM route_stops WHERE route_id=s.route_id) "
            + " AND s.seq<(SELECT MAX(seq) FROM route_stops WHERE route_id=s.route_id)) AS via "
            + "FROM trips t JOIN routes r ON r.id = t.route_id JOIN vehicles v ON v.id = t.vehicle_id ";

    private static final String UPCOMING = "TIMESTAMP(t.trip_date,t.departure) >= ?";

    private final MySqlConnection mysql = new MySqlConnection();

    /** Upcoming scheduled trips on active routes; from/to are partial, case-insensitive matches. */
    public List<TripResult> search(String from, String to, LocalDate date) {
        String where = "WHERE t.status = 'SCHEDULED' AND r.status = 'ACTIVE' "
                + "AND LOWER(r.origin) LIKE ? AND LOWER(r.destination) LIKE ? AND " + UPCOMING
                + (date != null ? " AND t.trip_date = ?" : "")
                + " ORDER BY t.trip_date, t.departure";
        List<Object> params = new ArrayList<>();
        params.add(like(from));
        params.add(like(to));
        params.add(java.time.LocalDateTime.now(RouteFareDao.ZONE));
        if (date != null) {
            params.add(java.sql.Date.valueOf(date));
        }
        return query(where, params);
    }

    public TripResult findById(int tripId) {
        List<TripResult> list = query("WHERE t.id = ?", List.of(tripId));
        return list.isEmpty() ? null : list.get(0);
    }

    /** All scheduled trips of a route on one date (used for the vehicle list on Route Details). */
    public List<TripResult> findByRouteAndDate(int routeId, LocalDate date) {
        return query("WHERE t.route_id = ? AND t.trip_date = ? AND t.status = 'SCHEDULED' "
                + "ORDER BY t.departure", List.of(routeId, java.sql.Date.valueOf(date)));
    }

    public List<RouteStop> findStops(int routeId) {
        List<RouteStop> stops = new ArrayList<>();
        Connection conn = mysql.openConnection();
        if (conn == null) {
            return stops;
        }
        String sql = "SELECT seq, name, offset_min, note FROM route_stops WHERE route_id = ? ORDER BY seq";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RouteStop s = new RouteStop();
                    s.seq = rs.getInt("seq");
                    s.name = rs.getString("name");
                    s.offsetMin = rs.getInt("offset_min");
                    s.note = rs.getString("note");
                    stops.add(s);
                }
            }
        } catch (SQLException e) {
            System.out.println("findStops error: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return stops;
    }

    private List<TripResult> query(String whereAndOrder, List<Object> params) {
        List<TripResult> list = new ArrayList<>();
        try (Connection conn=MySqlConnection.connect()) {
            String base=BASE_SELECT;
            if (RouteFareDao.has(conn,"route_vehicle_fares","fare")) {
                base=base.replace("r.base_fare", "f.fare AS base_fare").replace("v.fare_factor", "1 AS fare_factor")
                    + "JOIN route_vehicle_fares f ON f.route_id=r.id AND f.vehicle_type=v.type ";
            }
            try (PreparedStatement ps = conn.prepareStatement(base + whereAndOrder)) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        TripResult t = new TripResult();
                        t.tripId = rs.getInt("id");
                        t.routeId = rs.getInt("route_id");
                        t.tripDate = rs.getDate("trip_date").toLocalDate();
                        t.departure = rs.getTime("departure").toLocalTime();
                        t.origin = rs.getString("origin");
                        t.destination = rs.getString("destination");
                        t.distanceKm = rs.getInt("distance_km");
                        t.durationMin = rs.getInt("duration_min");
                        t.vehicleName = rs.getString("name");
                        t.vehicleType = rs.getString("type");
                        t.vehicleStatus = rs.getString("vehicle_status");
                        t.capacity = rs.getInt("capacity");
                        t.fare = (int) Math.round(rs.getInt("base_fare") * rs.getDouble("fare_factor"));
                        t.seatsLeft = Math.max(0, t.capacity - rs.getInt("booked"));
                        t.stopCount = Math.max(0, rs.getInt("stop_total") - 2);
                        t.via = java.util.Objects.toString(rs.getString("via"), "");
                        list.add(t);
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Trip query failed",e);
        }
        return list;
    }

    private static String like(String text) {
        String t = text == null ? "" : text.trim().toLowerCase()
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + t + "%";
    }
}
