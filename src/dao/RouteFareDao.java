package dao;

import database.MySqlConnection;
import java.sql.*;
import java.time.*;
import java.util.*;
import model.Session;
import model.RouteStopInfo;

public final class RouteFareDao {
    public static final ZoneId ZONE = ZoneId.of("Asia/Kathmandu");
    public enum Access { VISITOR, PASSENGER, STAFF, ADMIN;
        public boolean management() { return this == STAFF || this == ADMIN; }
    }
    public static Access access() {
        var user = Session.getCurrentUser();
        if (user == null) return Access.VISITOR;
        if (user.isLocked() || !"ACTIVE".equals(user.getStatus())) throw new SecurityException();
        return switch (user.getRole()) {
            case "USER", "PASSENGER" -> Access.PASSENGER;
            case "ADMIN" -> Access.ADMIN;
            case "STAFF" -> Access.STAFF;
            default -> throw new SecurityException();
        };
    }
    public record Fare(int trip,String type,LocalTime time,int total,int left,int price,boolean running) {
        public boolean available() { return running && left>0; }
    }
    public record Details(String name,int km,int minutes,boolean active,boolean recommended,
                          List<RouteStopInfo> stops,List<Fare> fares,int upcoming,Access role) {
        public OptionalInt lowest() { return fares.stream().filter(Fare::available).mapToInt(Fare::price).min(); }
        public boolean mapped() { return stops.size()>1 && stops.stream().allMatch(RouteStopInfo::mapped); }
    }
    public static Details load(int id, LocalDate day, boolean featured) throws SQLException {
        var role=access();
        try (Connection c=MySqlConnection.connect()) {
            c.setReadOnly(true);
            c.setAutoCommit(false);
            return read(c,id,day,featured,role,LocalDateTime.now(ZONE));
        }

    }

    public static String saveVehicleFare(int routeId, String vehicleType, int fare) {
        try (Connection c = MySqlConnection.connect()) {
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                s.execute("CREATE TABLE IF NOT EXISTS route_vehicle_fares "
                        + "(route_id INT NOT NULL, vehicle_type VARCHAR(50) NOT NULL, fare INT NOT NULL, "
                        + "PRIMARY KEY(route_id,vehicle_type))");
            }
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO route_vehicle_fares(route_id,vehicle_type,fare) VALUES(?,?,?) "
                    + "ON DUPLICATE KEY UPDATE fare=VALUES(fare)")) {
                p.setInt(1, routeId);
                p.setString(2, vehicleType);
                p.setInt(3, fare);
                p.executeUpdate();
            }
            c.commit();
            return null;
        } catch (SQLException e) {
            return "Could not save vehicle fare: " + e.getMessage();
        }
    }
    /** Include routes without departures in staff searches. Never expose them to public searches. */
    public static List<model.TripResult> inactive(String from,String to,LocalDate day) throws SQLException {
        if(!access().management()) return List.of();
        List<model.TripResult> routes=new ArrayList<>();
        String sql="SELECT id,origin,destination FROM routes WHERE status='INACTIVE' "
            +"AND LOCATE(LOWER(?),LOWER(origin))>0 AND LOCATE(LOWER(?),LOWER(destination))>0 ORDER BY origin,destination";
        try(var c=MySqlConnection.connect(); var p=c.prepareStatement(sql)) {
            p.setString(1,from.trim());
            p.setString(2,to.trim());
            try(var r=p.executeQuery()) {
                while(r.next()) {
                    var route=new model.TripResult();
                    route.routeId=r.getInt(1);
                    route.origin=r.getString(2);
                    route.destination=r.getString(3);
                    route.tripDate=day==null?LocalDate.now(ZONE):day;
                    routes.add(route);
                }
            }
        }
        return routes;
    }

    static boolean has(Connection c,String table,String column) throws SQLException {
        try (var p=c.prepareStatement("SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=? AND column_name=?")) {
            p.setString(1,table);
            p.setString(2,column);
            try (var r=p.executeQuery()) { return r.next(); }
        }
    }
    static Details read(Connection c,int id,LocalDate day,boolean featured,Access role,LocalDateTime now) throws SQLException {
        if (day==null || day.isBefore(now.toLocalDate())) throw new IllegalArgumentException("Choose today or a later date.");
        String name;
        int km,minutes,upcoming=-1;
        boolean active;
        try (var p=c.prepareStatement("SELECT origin,destination,distance_km,duration_min,status FROM routes WHERE id=? AND (status='ACTIVE' OR ?)")) {
            p.setInt(1,id);
            p.setBoolean(2,role.management());
            try (var r=p.executeQuery()) {
                if (!r.next()) throw new NoSuchElementException("Route not found");
                name=r.getString(1)+" → "+r.getString(2);
                km=r.getInt(3);
                minutes=r.getInt(4);
                active="ACTIVE".equalsIgnoreCase(r.getString(5));
            }
        }
        List<RouteStopInfo> stops=new ArrayList<>();
        String coords=has(c,"route_stops","lat") && has(c,"route_stops","lng") ? "lat,lng" : "NULL,NULL";
        try (var p=c.prepareStatement("SELECT seq,name,note,offset_min,"+coords+" FROM route_stops WHERE route_id=? ORDER BY seq")) {
            p.setInt(1,id);
            try (var r=p.executeQuery()) {
                while(r.next()) stops.add(new RouteStopInfo(r.getInt(1),r.getString(2),Objects.toString(r.getString(3),""),r.getInt(4),
                    r.getObject(5)==null?null:r.getDouble(5),r.getObject(6)==null?null:r.getDouble(6)));
            }
        }
        boolean explicit=has(c,"route_vehicle_fares","fare");
        String price=explicit?"f.fare":"ROUND(r.base_fare*v.fare_factor)";
        String join=explicit?" JOIN route_vehicle_fares f ON f.route_id=r.id AND f.vehicle_type=v.type ":" ";
        List<Fare> fares=new ArrayList<>();
        try (var p=c.prepareStatement("SELECT t.id,v.type,t.departure,v.capacity,v.status,"+price+
                ",(SELECT COUNT(*) FROM bookings b WHERE b.trip_id=t.id AND b.status IN ('PENDING','CONFIRMED'))"+
                " FROM trips t JOIN vehicles v ON v.id=t.vehicle_id JOIN routes r ON r.id=t.route_id"+join+
                "WHERE t.route_id=? AND t.trip_date=? AND t.status='SCHEDULED' AND TIMESTAMP(t.trip_date,t.departure)>=? ORDER BY t.departure,t.id")) {
            p.setInt(1,id);
            p.setObject(2,day);
            p.setObject(3,now);
            try (var r=p.executeQuery()) {
                while(r.next()) fares.add(new Fare(r.getInt(1),r.getString(2),r.getTime(3).toLocalTime(),
                    r.getInt(4),Math.max(0,r.getInt(4)-r.getInt(7)),r.getInt(6),
                    active && "AVAILABLE".equalsIgnoreCase(r.getString(5))));
            }
        }
        if(role.management()) {
            try(var p=c.prepareStatement("SELECT COUNT(*) FROM trips WHERE route_id=? AND status='SCHEDULED' AND TIMESTAMP(trip_date,departure)>=?")) {
                p.setInt(1,id);
                p.setObject(2,now);
                try(var r=p.executeQuery()) { r.next(); upcoming=r.getInt(1); }
            }
        }
        return new Details(name,km,minutes,active,featured,List.copyOf(stops),List.copyOf(fares),upcoming,role);
    }
}
