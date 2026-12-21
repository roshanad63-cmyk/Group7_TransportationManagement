package dao;

import database.MySqlConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.DriverTripDetails;
import model.UserData;
import util.Session;

/** Check session identity locally and verify current role and assignment in each query. */
public final class PassengerDao {
    private final UserData viewer;
    private final int viewerId;
    private final String role;

    public PassengerDao() throws SQLException {
        viewer = Session.getCurrentUser();
        viewerId = viewer == null ? 0 : viewer.getId();
        role = viewer == null ? null : viewer.getRole();
        if (!isCurrentViewer()) throw new SQLException("An active driver, helper, staff or administrator session is required.");
    }

    public boolean isCurrentViewer() {
        return viewer != null && viewer == Session.getCurrentUser() && viewerId > 0
                && viewerId == viewer.getId() && role != null && role.equals(viewer.getRole())
                && ("ADMIN".equals(role) || "STAFF".equals(role) || "DRIVER".equals(role) || "HELPER".equals(role))
                && "ACTIVE".equals(viewer.getStatus()) && !viewer.isLocked();
    }

    private Connection connect() throws SQLException {
        if (!isCurrentViewer()) throw new SQLException("Session ended.");
        return MySqlConnection.connect();
    }

    private void bindViewer(PreparedStatement statement) throws SQLException {
        statement.setInt(1, viewerId);
        statement.setString(2, role);
    }

    public record Trip(int id, String route, String departure) {
        @Override public String toString() { return "T-" + id + "   " + route + "   ·   " + departure; }
    }

    private static final String VISIBLE = """
            FROM trips t JOIN routes r ON r.id=t.route_id
            JOIN vehicles v ON v.id=t.vehicle_id LEFT JOIN users d ON d.id=t.driver_id
            JOIN users actor ON actor.id=? AND actor.role=? AND actor.status='ACTIVE' AND actor.locked=0
            WHERE (actor.role IN ('ADMIN','STAFF') OR
                   (actor.role='DRIVER' AND t.driver_id=actor.id AND t.driver_response<>'REJECTED') OR
                   (actor.role='HELPER' AND t.helper_id=actor.id AND t.helper_response<>'REJECTED'))
              AND t.status='SCHEDULED'
              AND TIMESTAMP(t.trip_date,t.departure)>NOW()
            """;
    private static final String JOURNEY = """
            SELECT t.id, CONCAT(r.origin,' → ',r.destination) AS route,
                   DATE_FORMAT(TIMESTAMP(t.trip_date,t.departure),'%e %b %Y, %l:%i %p') AS departure,
                   COALESCE(d.full_name,'Unassigned') AS driver_name, v.capacity, v.type AS vehicle_type,
                   CASE actor.role WHEN 'DRIVER' THEN t.driver_response='ACCEPTED'
                                   WHEN 'HELPER' THEN t.helper_response='ACCEPTED'
                                   ELSE TRUE END AS can_call
            """;

    public List<Trip> trips() throws SQLException {
        try (var c = connect();
             var p = c.prepareStatement(JOURNEY + VISIBLE + " ORDER BY t.trip_date,t.departure,t.id")) {
            bindViewer(p);
            var trips = new ArrayList<Trip>();
            try (var r = p.executeQuery()) {
                while (r.next()) trips.add(new Trip(r.getInt(1), r.getString(2), r.getString(3)));
            }
            return trips;
        }
    }

    public DriverTripDetails details(int tripId) throws SQLException {
        String sql = """
                SELECT trip.*, b.seat, u.full_name, CASE WHEN trip.can_call THEN u.phone END AS phone,
                       COALESCE(NULLIF(b.code,''),CONCAT('GT-',b.id)) AS booking, b.note FROM (
                """
                + JOURNEY + VISIBLE + """
                  AND t.id=?) trip
                LEFT JOIN bookings b ON b.trip_id=trip.id AND b.status='CONFIRMED'
                LEFT JOIN users u ON u.id=b.user_id
                ORDER BY CAST(REGEXP_SUBSTR(b.seat,'[0-9]+') AS UNSIGNED),b.seat,b.id
                """;
        try (var c = connect(); var p = c.prepareStatement(sql)) {
            bindViewer(p);
            p.setInt(3, tripId);
            try (var r = p.executeQuery()) {
                if (!r.next()) throw new java.sql.SQLInvalidAuthorizationSpecException("This trip is no longer available to you.");
                String route = r.getString(2), departure = r.getString(3), driver = r.getString(4);
                int capacity = r.getInt("capacity");
                String vehicle = r.getString("vehicle_type");
                boolean canCall = r.getBoolean("can_call");
                var passengers = new ArrayList<DriverTripDetails.Passenger>();
                do {
                    if (r.getString("seat") != null) passengers.add(new DriverTripDetails.Passenger(
                            r.getString("seat"), r.getString("full_name"), r.getString("phone"),
                            r.getString("booking"), r.getString("note")));
                } while (r.next());
                return new DriverTripDetails(tripId, route, departure, driver, capacity, vehicle, canCall, passengers);
            }
        }
    }
}
