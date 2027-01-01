package dao;

import database.MySqlConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.UserData;
import model.DashboardVehicle;
import model.DriverTripDetails;
import model.DriverTripDetails.Stop;
import model.PasswordUtil;

/** Each refresh reads a consistent snapshot. Mutations recheck the actor and lock the trip. */
public final class DashboardDao implements DashboardData {
    public record Booking(int id, String code, String passenger, String route, String date,
            String departure, String vehicle, String seat, int fare, String status,
            boolean upcoming, boolean today, java.time.LocalDateTime starts) {
        @Override public String toString() {
            return code + " • " + passenger + " • " + route + " • " + departure + " • Seat " + seat
                    + " • Rs " + fare + " • " + status;
        }
    }
    public record Trip(int id, String route, String departure, String vehicle, String response,
            String helper, int seats, int capacity, boolean needsDriver) {
        @Override public String toString() { return "T-" + id + " • " + route + " • " + departure; }
    }
    public record Crew(int id, String name) {
        @Override public String toString() { return name + " (#" + id + ")"; }
    }
    public record Counts(int vehicles, int available, int crew, int free, int passengers, int joined,
            int staff, int drivers, int helpers, int activeRoutes, int inactiveRoutes,
            int monthly, int confirmed, int completed, int assignedThisWeek) {}
    public record Snapshot(UserData user, Counts counts, List<Booking> bookings, List<Trip> trips, List<Trip> upcoming) {}

    private final int id;
    private final String role;

    public DashboardDao(UserData user) {
        id = user.getId();
        role = user.getRole();
    }

    private interface Reader<T> { T read(ResultSet r) throws SQLException; }

    private static <T> List<T> query(Connection c, String sql, Reader<T> reader, Object... args) throws SQLException {
        try (var p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            try (var r = p.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (r.next()) rows.add(reader.read(r));
                return rows;
            }
        }
    }

    private static int number(Connection c, String sql, Object... args) throws SQLException {
        return query(c, sql, r -> r.getInt(1), args).stream().findFirst().orElse(0);
    }

    private static void update(Connection c, String sql, Object... args) throws SQLException {
        try (var p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            if (p.executeUpdate() != 1) throw new SQLException("This item changed. Refresh the dashboard.");
        }
    }

    private static UserData profile(ResultSet r) throws SQLException {
        UserData u = new UserData();
        u.setId(r.getInt("id"));
        u.setFullName(r.getString("full_name"));
        u.setEmail(r.getString("email"));
        u.setPhone(r.getString("phone"));
        u.setNotifyBooking(r.getBoolean("notify_booking"));
        u.setNotifyTrips(r.getBoolean("notify_trips"));
        u.setRole(r.getString("role"));
        u.setStatus("ACTIVE");
        return u;
    }

    private interface Work<T> { T run(Connection c, UserData actor) throws SQLException; }

    private <T> T transaction(String required, Work<T> work) throws SQLException {
        if (!required.equals(role)) throw new SQLException("Access denied.");
        try (var c = MySqlConnection.connect()) {
            // Asia/Kathmandu. Numeric offset works without MySQL timezone tables.
            try (var statement = c.createStatement()) { statement.execute("SET time_zone = '+05:45'"); }
            c.setAutoCommit(false);
            try {
                var users = query(c, """
                    SELECT id,full_name,email,role,phone,notify_booking,notify_trips FROM users
                    WHERE id=? AND role=? AND status='ACTIVE' AND locked=0 LOCK IN SHARE MODE
                    """, DashboardDao::profile, id, required);
                if (users.isEmpty()) throw new SQLException("Account unavailable. Sign in again.");
                T result = work.run(c, users.get(0));
                c.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private static final String FUTURE = "t.status='SCHEDULED' AND TIMESTAMP(t.trip_date,t.departure)>NOW()";
    private static final String OPEN_DRIVER = "(t.driver_id IS NULL OR t.driver_response='REJECTED')";
    private static final String OPEN_HELPER = "(t.helper_id IS NULL OR t.helper_response='REJECTED')";
    private static final String ELIGIBLE = "u.status='ACTIVE' AND u.locked=0 AND u.availability='AVAILABLE'";
    private static final String ON_TRIP = """
        ((t.driver_id=u.id AND t.driver_response<>'REJECTED') OR
         (t.helper_id=u.id AND t.helper_response<>'REJECTED'))
        """;

    @Override public List<String> list(Page page) throws SQLException {
        return transaction(role, (c, actor) -> {
            boolean admin = role.equals("ADMIN");
            boolean operations = admin || role.equals("STAFF");
            if (page == Page.NOTICES) {
                return query(c, "SELECT title,body FROM notifications WHERE user_id=? ORDER BY created_at DESC",
                        r -> r.getString(1) + " • " + r.getString(2), id);
            }
            if (!operations && !(role.equals("USER") && (page == Page.VEHICLES || page == Page.ROUTES)))
                throw new SQLException("Access denied.");
            if (!admin && (page == Page.STAFF || page == Page.TRIPS)) throw new SQLException("Access denied.");
            String sql = switch (page) {
                case VEHICLES -> """
                    SELECT CONCAT_WS(' • ',name,type,plate,CONCAT(capacity,' seats'),NULLIF(amenities,''),status)
                    FROM vehicles
                    """ + (operations ? "" : " WHERE status='AVAILABLE'") + " ORDER BY name";
                case ROUTES -> """
                    SELECT CONCAT(origin,' → ',destination,' • ',distance_km,' km • ',duration_min,' min • Rs ',base_fare,' • ',status)
                    FROM routes
                    """ + (admin ? "" : " WHERE status='ACTIVE'") + " ORDER BY origin,destination";
                case TRIPS -> """
                    SELECT CONCAT('T-',t.id,' • ',r.origin,' → ',r.destination,' • ',t.trip_date,' ',t.departure,' • ',t.status)
                    FROM trips t JOIN routes r ON r.id=t.route_id ORDER BY t.trip_date DESC,t.departure
                    """;
                case USERS, STAFF -> "SELECT CONCAT(full_name,' • ',status) FROM users WHERE role=? ORDER BY full_name";
                case CREW -> "SELECT CONCAT(u.full_name,' • ',u.role,' • ',CASE WHEN NOT (" + ELIGIBLE
                        + ") THEN 'UNAVAILABLE' WHEN EXISTS (SELECT 1 FROM trips t WHERE " + FUTURE
                        + " AND " + ON_TRIP + ") THEN 'ASSIGNED' ELSE 'AVAILABLE' END) FROM users u"
                        + " WHERE u.role IN ('DRIVER','HELPER') ORDER BY u.full_name";
                default -> throw new SQLException("Unknown section.");
            };
            if (page == Page.USERS || page == Page.STAFF)
                return query(c, sql, r -> r.getString(1), page == Page.USERS ? "USER" : "STAFF");
            return query(c, sql, r -> r.getString(1));
        });
    }

    @Override public List<DashboardVehicle> vehicles() throws SQLException {
        return transaction("ADMIN", (c, actor) -> query(c,
                "SELECT id,name,plate,type,capacity,amenities,status FROM vehicles ORDER BY id DESC",
                r -> new DashboardVehicle(r.getInt("id"), r.getString("name"), r.getString("plate"),
                        r.getString("type"), r.getInt("capacity"), r.getString("amenities"), r.getString("status"))));
    }

    @Override public void addVehicle(DashboardVehicle v) throws SQLException {
        transaction("ADMIN", (c, actor) -> {
            try {
                update(c, "INSERT INTO vehicles(name,plate,type,capacity,amenities,status) VALUES(?,?,?,?,?,?)",
                        v.name(), v.plate(), v.type(), v.capacity(), v.amenities(), v.status());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) throw new SQLException("That plate number is already registered.", ex);
                throw ex;
            }
            return null;
        });
    }

    @Override public void deleteVehicle(DashboardVehicle v) throws SQLException {
        transaction("ADMIN", (c, actor) -> {
            if (number(c, "SELECT id FROM vehicles WHERE id=? FOR UPDATE", v.id()) == 0)
                throw new SQLException("The vehicle is no longer available.");
            if (number(c, "SELECT COUNT(*) FROM trips WHERE vehicle_id=?", v.id()) > 0)
                throw new SQLException("This vehicle has linked trips and cannot be deleted.");
            update(c, """
                    DELETE FROM vehicles WHERE id=? AND name=? AND plate=? AND type=?
                    AND capacity=? AND amenities=? AND status=?
                    """, v.id(), v.name(), v.plate(), v.type(), v.capacity(), v.amenities(), v.status());
            return null;
        });
    }

    @Override public void save(Entry entry, String[] values, String password) throws SQLException {
        transaction(entry == Entry.PROFILE ? role : "ADMIN", (c, actor) -> {
            String error = entry.validate(values);
            if (error != null) throw new SQLException(error);
            switch (entry) {
                case PROFILE -> update(c, "UPDATE users SET full_name=?,phone=? WHERE id=?", values[0], values[1], id);
                case ROUTE -> update(c, "INSERT INTO routes(origin,destination,distance_km,duration_min,base_fare) VALUES(?,?,?,?,?)", (Object[]) values);
                case USER, STAFF, DRIVER, HELPER -> {
                    if (password == null || password.isBlank()) throw new SQLException("Enter an initial password.");
                    update(c, "INSERT INTO users(full_name,email,role,password_hash,phone) VALUES(?,?,?,?,?)",
                            values[0], values[1], entry.name(), PasswordUtil.hash(password),values[2]);
                }
            }
            return null;
        });
    }

    @Override public void preferences(boolean bookings, boolean trips) throws SQLException {
        transaction(role, (c, actor) -> {
            update(c, "UPDATE users SET notify_booking=?, notify_trips=? WHERE id=?", bookings, trips, id);
            return null;
        });
    }

    public Snapshot load() throws SQLException {
        return transaction(role, (c, actor) -> {
            boolean admin = role.equals("ADMIN"), staff = role.equals("STAFF"), driver = crewRole();
            if (!admin && !staff && !driver && !role.equals("USER")) throw new SQLException("Unsupported role.");
            int vehicles=0, available=0, crew=0, free=0, passengers=0, joined=0, staffCount=0, drivers=0,
                    helpers=0, active=0, inactive=0, monthly=0, confirmed=0, completed=0, assignedThisWeek=0;
            if (admin || staff) {
                vehicles = number(c, "SELECT COUNT(*) FROM vehicles");
                available = number(c, "SELECT COUNT(*) FROM vehicles WHERE status='AVAILABLE'");
            }
            if (staff) {
                String base = "SELECT COUNT(*) FROM users u WHERE u.role IN ('DRIVER','HELPER') AND u.status='ACTIVE'";
                crew = number(c, base);
                free = number(c, base + " AND " + ELIGIBLE + " AND NOT EXISTS (SELECT 1 FROM trips t WHERE "
                        + FUTURE + " AND " + ON_TRIP + ")");
            }
            if (admin) {
                passengers = number(c, "SELECT COUNT(*) FROM users WHERE role='USER'");
                joined = number(c, "SELECT COUNT(*) FROM users WHERE role='USER' AND created_at>=DATE_FORMAT(NOW(),'%Y-%m-01') AND created_at<=NOW()");
                staffCount = team(c, "STAFF");
                drivers = team(c, "DRIVER");
                helpers = team(c, "HELPER");
                active = number(c, "SELECT COUNT(*) FROM routes WHERE status='ACTIVE'");
                inactive = number(c, "SELECT COUNT(*) FROM routes WHERE status='INACTIVE'");
                String month = "SELECT COUNT(*) FROM bookings WHERE created_at>=DATE_FORMAT(NOW(),'%Y-%m-01') AND created_at<=NOW()";
                monthly = number(c, month);
                confirmed = number(c, month + " AND status='CONFIRMED'");
            }
            if (driver) {
                completed = number(c, "SELECT COUNT(*) FROM trips WHERE " + crewColumn() +
                        "_id=? AND status='COMPLETED' AND " + crewColumn() + "_response='ACCEPTED'", id);
                assignedThisWeek = number(c, """
                    SELECT COUNT(*) FROM trips WHERE %s_id=? AND status<>'CANCELLED'
                    AND %s_response<>'REJECTED' AND YEARWEEK(trip_date,3)=YEARWEEK(NOW(),3)
                    """.formatted(crewColumn(),crewColumn()), id);
            }
            var counts = new Counts(vehicles, available, crew, free, passengers, joined, staffCount, drivers,
                    helpers, active, inactive, monthly, confirmed, completed, assignedThisWeek);
            return new Snapshot(actor, counts, driver ? List.of() : bookings(c), driver || staff ? trips(c, false) : List.of(),
                    staff ? trips(c, true) : List.of());
        });
    }

    private int team(Connection c, String type) throws SQLException {
        return number(c, "SELECT COUNT(*) FROM users WHERE status='ACTIVE' AND role=?", type);
    }

    private List<Booking> bookings(Connection c) throws SQLException {
        String filter = switch (role) {
            case "ADMIN" -> "ORDER BY b.created_at DESC,b.id DESC LIMIT 10";
            case "STAFF" -> "WHERE b.status='PENDING' AND " + FUTURE + " ORDER BY b.created_at,b.id";
            case "USER" -> "WHERE b.user_id=? ORDER BY b.created_at DESC,b.id DESC";
            default -> throw new SQLException("Access denied.");
        };
        return query(c, """
            SELECT b.id,COALESCE(b.code,CONCAT('GT-',b.id)),u.full_name,CONCAT(r.origin,' → ',r.destination),
                DATE_FORMAT(t.trip_date,'%e %b'),DATE_FORMAT(TIMESTAMP(t.trip_date,t.departure),'%e %b %Y, %l:%i %p'),
                v.name,b.seat,b.fare,
                CASE WHEN t.status='CANCELLED' THEN 'CANCELLED'
                     WHEN t.status='COMPLETED' AND b.status='CONFIRMED' THEN 'COMPLETED' ELSE b.status END,
                t.status='SCHEDULED' AND TIMESTAMP(t.trip_date,t.departure)>NOW(),DATE(b.created_at)=CURDATE(),
                TIMESTAMP(t.trip_date,t.departure)
            FROM bookings b JOIN users u ON u.id=b.user_id JOIN trips t ON t.id=b.trip_id
            JOIN routes r ON r.id=t.route_id JOIN vehicles v ON v.id=t.vehicle_id
            """ + filter, r -> new Booking(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),
                r.getString(5),r.getString(6),r.getString(7),r.getString(8),r.getInt(9),r.getString(10),
                r.getBoolean(11),r.getBoolean(12),r.getObject(13,java.time.LocalDateTime.class)),
                role.equals("USER") ? new Object[]{id} : new Object[0]);
    }

    private boolean crewRole() { return role.equals("DRIVER") || role.equals("HELPER"); }

    private String crewAccess() throws SQLException {
        if (!crewRole()) throw new SQLException("Access denied.");
        return role;
    }

    private String crewColumn() { return role.equals("HELPER") ? "helper" : "driver"; }

    private String assigned() {
        return "t." + crewColumn() + "_id=? AND t." + crewColumn() + "_response<>'REJECTED'";
    }

    @Override public List<Trip> upcoming() throws SQLException {
        if (!role.equals("ADMIN") && !role.equals("STAFF")) throw new SQLException("Access denied.");
        return transaction(role, (c, actor) -> trips(c, true));
    }

    private List<Trip> trips(Connection c, boolean all) throws SQLException {
        boolean driver = crewRole();
        String filter = driver ? assigned()
                : all ? "TRUE" : "(" + OPEN_DRIVER + " OR " + OPEN_HELPER + ")";
        String sql = """
            SELECT t.id,CONCAT(r.origin,' → ',r.destination),
                DATE_FORMAT(TIMESTAMP(t.trip_date,t.departure),'%e %b %Y, %l:%i %p'),
                CONCAT(v.name,' (',v.plate,')'),t.{response}_response,COALESCE(h.full_name,'Unassigned'),
                (SELECT COUNT(*) FROM bookings b WHERE b.trip_id=t.id AND b.status='CONFIRMED'),
                v.capacity,
            """ + OPEN_DRIVER + """
             FROM trips t JOIN routes r ON t.route_id=r.id JOIN vehicles v ON v.id=t.vehicle_id
             LEFT JOIN users h ON h.id=t.{partner}_id AND t.{partner}_response<>'REJECTED' WHERE
            """ + FUTURE + " AND " + filter + " ORDER BY t.trip_date,t.departure,t.id";
        // For helpers, the crew contact is the driver.
        String partner = role.equals("HELPER") ? "driver" : "helper";
        sql = sql.replace("{response}", crewColumn()).replace("{partner}", partner);
        return query(c, sql,
            r -> new Trip(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),
                    r.getString(6),r.getInt(7),r.getInt(8),r.getBoolean(9)),
            driver ? new Object[]{id} : new Object[0]);
    }

    @Override public SeatMap seatMap(int bookingId) throws SQLException {
        return transaction("USER", (c, actor) -> {
            var maps = query(c, """
                SELECT v.capacity,b.seat,t.id FROM bookings b JOIN trips t ON t.id=b.trip_id
                JOIN vehicles v ON v.id=t.vehicle_id
                WHERE b.id=? AND b.user_id=? AND b.status='CONFIRMED' AND
                """ + FUTURE, r -> new SeatMap(r.getInt(1), r.getString(2), List.copyOf(query(c,
                    "SELECT seat FROM bookings WHERE trip_id=? AND status='CONFIRMED'",
                    row -> row.getString(1), r.getInt(3)))), bookingId, id);
            if (maps.isEmpty()) throw new SQLException("Booking unavailable.");
            return maps.get(0);
        });
    }

    @Override public Manifest passengers(int tripId) throws SQLException {
        boolean office = role.equals("ADMIN") || role.equals("STAFF");
        if (!office && !crewRole()) throw new SQLException("Access denied.");
        return transaction(role, (c, actor) -> {
            String condition = office ? "TRUE" : assigned();
            String visible = office ? "TRUE" : "t." + crewColumn() + "_response='ACCEPTED'";
            var rows = query(c, "SELECT v.capacity," + visible + " FROM trips t JOIN vehicles v ON v.id=t.vehicle_id "
                    + "WHERE t.id=? AND " + FUTURE + " AND " + condition + " LOCK IN SHARE MODE",
                    r -> new int[]{r.getInt(1),r.getInt(2)}, office ? new Object[]{tripId} : new Object[]{tripId,id});
            if (rows.isEmpty()) throw new SQLException("Trip unavailable or access denied.");
            boolean phones = rows.get(0)[1] == 1;
            var people = query(c, """
                SELECT b.seat,u.full_name,IF(?,u.phone,NULL),COALESCE(NULLIF(b.code,''),CONCAT('GT-',b.id)),b.note
                FROM bookings b JOIN users u ON b.user_id=u.id WHERE trip_id=? AND b.status='CONFIRMED'
                ORDER BY CAST(REGEXP_SUBSTR(b.seat,'[0-9]+') AS UNSIGNED),b.seat
                """, r -> new Passenger(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)),
                phones, tripId);
            return new Manifest(rows.get(0)[0],List.copyOf(people),phones);
        });
    }

    public void decide(int booking, boolean approve, String reason) throws SQLException {
        transaction("STAFF", (c, actor) -> {
            int trip = number(c, "SELECT trip_id FROM bookings WHERE id=?", booking);
            int capacity = number(c, "SELECT v.capacity FROM trips t JOIN vehicles v ON v.id=t.vehicle_id WHERE t.id=? AND "
                    + FUTURE + " FOR UPDATE", trip);
            if (capacity == 0) throw new SQLException("Trip unavailable.");
            if (approve) {
                var seats = query(c, """
                    SELECT b.seat=requested.seat FROM bookings b JOIN bookings requested ON requested.id=?
                    WHERE b.trip_id=? AND b.status='CONFIRMED' FOR UPDATE
                    """, r -> r.getBoolean(1), booking, trip);
                if (seats.size() >= capacity || seats.contains(true)) throw new SQLException("Seat or trip already full.");
            }
            update(c, "UPDATE bookings SET status=? WHERE id=? AND trip_id=? AND status='PENDING'",
                    approve ? "CONFIRMED" : "REJECTED", booking, trip);
            update(c, """
                INSERT INTO notifications(user_id,title,body,trip_id)
                SELECT user_id,?,CONCAT(COALESCE(code,CONCAT('GT-',id)),?),trip_id FROM bookings WHERE id=?
                """, approve ? "Booking approved" : "Booking rejected",
                    approve ? " confirmed." : " rejected. " + reason, booking);
            return null;
        });
    }

    @Override public DriverTripDetails details(int tripId) throws SQLException {
        return transaction(crewAccess(), (c, actor) -> {
            String filter = "t.id=? AND " + assigned() + " AND " + FUTURE;
            var rows = query(c, """
                    SELECT r.id,r.origin,r.destination,r.distance_km,r.duration_min,
                        ROUND(r.base_fare*v.fare_factor),t.departure,DATE_FORMAT(t.trip_date,'%e %b %Y'),
                        v.name,v.plate,v.capacity,COALESCE(h.full_name,'Unassigned'),IF(?='HELPER',t.helper_response,t.driver_response),
                        (SELECT COUNT(*) FROM bookings b WHERE b.trip_id=t.id AND b.status='CONFIRMED'),
                        COALESCE(d.full_name,'Unassigned')
                    FROM trips t LEFT JOIN users d ON d.id=t.driver_id AND t.driver_response<>'REJECTED' JOIN routes r ON r.id=t.route_id JOIN vehicles v ON v.id=t.vehicle_id
                    LEFT JOIN users h ON h.id=t.helper_id AND t.helper_response<>'REJECTED' WHERE
                    """ + filter, r -> {
                var departure = r.getTime(7).toLocalTime();
                var fmt = java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH);
                String origin = r.getString(2), destination = r.getString(3);
                int duration = r.getInt(5);
                var stops = query(c, "SELECT offset_min,name,note FROM route_stops WHERE route_id=? ORDER BY seq",
                        s -> new Stop(departure.plusMinutes(s.getInt(1)).format(fmt),s.getString(2),s.getString(3)), r.getInt(1));
                if (stops.isEmpty() || !stops.get(0).time().equals(departure.format(fmt)))
                    stops.add(0,new Stop(departure.format(fmt),origin,"Boarding point"));
                String arrival = departure.plusMinutes(duration).format(fmt);
                if (stops.size() == 1 || !stops.get(stops.size()-1).time().equals(arrival))
                    stops.add(new Stop(arrival,destination,"Final stop"));
                return new DriverTripDetails(tripId,origin+" → "+destination,r.getString(8),r.getString(9),
                        r.getString(10),r.getString(15),r.getString(12),r.getString(13),r.getInt(14),
                        r.getInt(11),r.getInt(4),duration,r.getInt(6),List.copyOf(stops));
            }, role, tripId, id);
            if (rows.isEmpty()) throw new SQLException("This trip is no longer assigned to you.");
            return rows.get(0);
        });
    }

    public void respond(int trip, boolean accept, String reason) throws SQLException {
        transaction(crewAccess(), (c, actor) -> {
            update(c, "UPDATE trips t SET " + crewColumn() + "_response=? WHERE id=? AND " +
                    crewColumn() + "_id=? AND " + crewColumn() + "_response='PENDING' AND "
                    + FUTURE, accept ? "ACCEPTED" : "REJECTED", trip, id);
            if (!accept) {
                try (var notice = c.prepareStatement("""
                    INSERT INTO notifications(user_id,title,body,trip_id)
                    SELECT id,'Trip needs reassignment',?,? FROM users WHERE role='STAFF' AND status='ACTIVE'
                    """)) {
                    notice.setString(1, "T-" + trip + " • " + role + " declined. " + reason);
                    notice.setInt(2, trip);
                    notice.executeUpdate();
                }
            }
            return null;
        });
    }

    // Compare route durations, allowing back-to-back assignments.
    private List<Crew> candidates(Connection c, Trip trip, boolean driver, int selected) throws SQLException {
        return query(c, """
            SELECT u.id,u.full_name FROM users u JOIN trips target ON target.id=?
            JOIN routes route ON route.id=target.route_id
            WHERE u.role=? AND (?=0 OR u.id=?) AND
            """ + ELIGIBLE + " AND NOT EXISTS (SELECT 1 FROM trips t JOIN routes r ON r.id=t.route_id WHERE "
                + ON_TRIP + """
                AND t.status='SCHEDULED' AND t.id<>target.id
                AND TIMESTAMP(t.trip_date,t.departure)<TIMESTAMP(target.trip_date,target.departure)+INTERVAL route.duration_min MINUTE
                AND TIMESTAMP(target.trip_date,target.departure)<TIMESTAMP(t.trip_date,t.departure)+INTERVAL r.duration_min MINUTE)
                ORDER BY u.full_name
                """, r -> new Crew(r.getInt(1),r.getString(2)), trip.id(),driver ? "DRIVER" : "HELPER",selected,selected);
    }

    public List<Crew> candidates(Trip trip) throws SQLException {
        return transaction("STAFF", (c, actor) -> candidates(c, trip, trip.needsDriver(), 0));
    }

    private Choices choices(Connection c, Trip trip) throws SQLException {
        var state = query(c, "SELECT t.vehicle_id," + OPEN_DRIVER + "," + OPEN_HELPER +
                " FROM trips t WHERE t.id=? AND " + FUTURE,
                r -> new int[]{r.getInt(1),r.getInt(2),r.getInt(3)},trip.id());
        if (state.isEmpty()) throw new SQLException("Trip unavailable.");
        var row = state.get(0);
        boolean driver = row[1]==1, helper = row[2]==1;
        if (!driver && !helper) throw new SQLException("Already assigned. Refresh the dashboard.");
        // Preserve the seating layout and fare for existing bookings.
        var vehicles = query(c, """
            SELECT v.id,CONCAT(v.name,' (',v.plate,')') FROM trips target
            JOIN routes route ON route.id=target.route_id JOIN vehicles original ON original.id=target.vehicle_id
            JOIN vehicles v ON v.status='AVAILABLE' AND v.type=original.type AND v.capacity=original.capacity
                AND v.fare_factor=original.fare_factor
            WHERE target.id=? AND NOT EXISTS (
                SELECT 1 FROM trips t JOIN routes r ON r.id=t.route_id
                WHERE t.vehicle_id=v.id AND t.status='SCHEDULED' AND t.id<>target.id
                AND TIMESTAMP(t.trip_date,t.departure)<TIMESTAMP(target.trip_date,target.departure)+INTERVAL route.duration_min MINUTE
                AND TIMESTAMP(target.trip_date,target.departure)<TIMESTAMP(t.trip_date,t.departure)+INTERVAL r.duration_min MINUTE)
            ORDER BY v.id=target.vehicle_id DESC,v.name
            """, r -> new Crew(r.getInt(1), r.getString(2)), trip.id());
        return new Choices(vehicles,driver ? candidates(c,trip,true,0) : List.of(),
                helper ? candidates(c,trip,false,0) : List.of(),driver,helper,row[0]);
    }

    @Override public Choices choices(Trip trip) throws SQLException {
        return transaction("STAFF",(c,actor) -> choices(c,trip));
    }

    private boolean allowed(List<Crew> choices, int selected) {
        return choices.stream().anyMatch(item -> item.id()==selected);
    }

    @Override public void assign(Trip trip, Assignment a) throws SQLException {
        transaction("STAFF", (c, actor) -> {
            // Serialize competing assignments before reading availability.
            query(c, "SELECT id FROM users WHERE id IN (?,?) ORDER BY id FOR UPDATE",r->r.getInt(1),a.driver(),a.helper());
            number(c, "SELECT id FROM vehicles WHERE id=? FOR UPDATE",a.vehicle());
            number(c, "SELECT id FROM trips WHERE id=? FOR UPDATE",trip.id());
            var options = choices(c,trip);
            if (!allowed(options.vehicles(),a.vehicle())
                    || (a.driver()==0 && a.helper()==0)
                    || (a.driver()!=0 && !allowed(options.drivers(),a.driver()))
                    || (a.helper()!=0 && !allowed(options.helpers(),a.helper())))
                throw new SQLException("Assignment unavailable. Refresh and retry.");
            update(c,"UPDATE trips SET vehicle_id=?" +
                    (a.driver()==0 ? "" : ",driver_id=?,driver_response='PENDING'") +
                    (a.helper()==0 ? "" : ",helper_id=?,helper_response='PENDING'") + " WHERE id=?",
                    java.util.stream.IntStream.of(a.vehicle(),a.driver(),a.helper(),trip.id())
                            .filter(value -> value!=0).boxed().toArray());
            return null;
        });
    }

    public void assign(Trip trip, int member) throws SQLException {
        int vehicle = choices(trip).vehicleId();
        assign(trip,new Assignment(vehicle,trip.needsDriver()?member:0,trip.needsDriver()?0:member));
    }
}
