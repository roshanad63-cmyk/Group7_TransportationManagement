package dao;

import database.MySqlConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.DriverTripDetails;
import model.UserData;
import util.Session;

/** Access to upcoming manifests is scoped to the authenticated driver. */
public final class PassengerDao {
    private final UserData driver;
    private final int driverId;

    public PassengerDao() throws SQLException {
        driver = Session.getCurrentUser();
        driverId = driver == null ? 0 : driver.getId();
        if (!isCurrentDriver()) throw new SQLException("An active driver session is required.");
    }

    public boolean isCurrentDriver() {
        return driver != null && driver == Session.getCurrentUser() && driverId > 0
                && driverId == driver.getId() && "DRIVER".equals(driver.getRole())
                && "ACTIVE".equals(driver.getStatus()) && !driver.isLocked();
    }

    private Connection connect() throws SQLException {
        if (!isCurrentDriver()) throw new SQLException("Driver session ended.");
        return MySqlConnection.connect();
    }

    public record Trip(int id, String route, String departure) {
        @Override public String toString() { return "T-" + id + "   " + route + "   ·   " + departure; }
    }

    private static final String ASSIGNED = """
            FROM trips t JOIN routes r ON r.id=t.route_id
            JOIN vehicles v ON v.id=t.vehicle_id JOIN users d ON d.id=t.driver_id
            WHERE d.id=? AND d.role='DRIVER' AND d.status='ACTIVE' AND d.locked=0
              AND t.driver_response<>'REJECTED' AND t.status='SCHEDULED'
              AND TIMESTAMP(t.trip_date,t.departure)>NOW()
            """;
    private static final String JOURNEY = """
            SELECT t.id, CONCAT(r.origin,' → ',r.destination) AS route,
                   DATE_FORMAT(TIMESTAMP(t.trip_date,t.departure),'%e %b %Y, %l:%i %p') AS departure,
                   d.full_name AS driver_name,v.capacity
            """;

    public List<Trip> trips() throws SQLException {
        try (var c = connect();
             var p = c.prepareStatement(JOURNEY + ASSIGNED + " ORDER BY t.trip_date,t.departure,t.id")) {
            p.setInt(1, driverId);
            var trips = new ArrayList<Trip>();
            try (var r = p.executeQuery()) {
                while (r.next()) trips.add(new Trip(r.getInt(1), r.getString(2), r.getString(3)));
            }
            return trips;
        }
    }

    public DriverTripDetails details(int tripId) throws SQLException {
        String sql = "SELECT trip.*,b.seat,u.full_name,u.phone,COALESCE(NULLIF(b.code,''),CONCAT('GT-',b.id)),b.note FROM ("
                + JOURNEY + ASSIGNED + """
                  AND t.id=?) trip
                LEFT JOIN bookings b ON b.trip_id=trip.id AND b.status='CONFIRMED'
                LEFT JOIN users u ON u.id=b.user_id
                ORDER BY CAST(REGEXP_SUBSTR(b.seat,'[0-9]+') AS UNSIGNED),b.seat,b.id
                """;
        try (var c = connect(); var p = c.prepareStatement(sql)) {
            p.setInt(1, driverId);
            p.setInt(2, tripId);
            try (var r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("This trip is no longer available to you.");
                String route = r.getString(2), departure = r.getString(3), driver = r.getString(4);
                int capacity = r.getInt(5);
                var passengers = new ArrayList<DriverTripDetails.Passenger>();
                do {
                    if (r.getString(6) != null) passengers.add(new DriverTripDetails.Passenger(
                            r.getString(6), r.getString(7), r.getString(8), r.getString(9), r.getString(10)));
                } while (r.next());
                return new DriverTripDetails(tripId, route, departure, driver, capacity, passengers);
            }
        }
    }
}
