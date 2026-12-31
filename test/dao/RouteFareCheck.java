package dao;

import java.sql.*;
import java.time.*;
import java.util.*;
import static dao.RouteFareDao.*;

public class RouteFareCheck {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        // Dedicated disposable test database only. Never use the application connection.
        try (Connection c=DriverManager.getConnection("jdbc:mysql://127.0.0.1:43991/route_fixture","root",System.getenv("ROUTE_FIXTURE_PASSWORD"));
             Statement s=c.createStatement()) {
            s.execute("CREATE TABLE routes(id int,origin text,destination text,distance_km int,duration_min int,status text,base_fare int)");
            s.execute("CREATE TABLE trips(id int,route_id int,vehicle_id int,trip_date date,departure time,status text)");
            s.execute("CREATE TABLE bookings(trip_id int,status text)");
            s.execute("CREATE TABLE vehicles(id int,type text,capacity int,status text,fare_factor double)");
            s.execute("CREATE TABLE route_stops(route_id int,seq int,name text,note text,offset_min int)");
            s.execute("INSERT INTO routes VALUES(1,'KTM','PKR',200,390,'ACTIVE',1000),(2,'A','B',20,30,'INACTIVE',100)");
            s.execute("INSERT INTO route_stops VALUES(1,2,'B',NULL,390),(1,1,'A','Board',0)");
            s.execute("INSERT INTO vehicles VALUES(1,'Car',1,'AVAILABLE',0.5),(2,'Bus',20,'AVAILABLE',1)");
            s.execute("INSERT INTO trips VALUES(1,1,1,'2030-01-01','08:00','SCHEDULED'),(2,1,2,'2030-01-01','09:00','SCHEDULED')");
            s.execute("INSERT INTO bookings VALUES(1,'CONFIRMED'),(2,'PENDING'),(2,'CANCELLED')");
            var day=LocalDate.of(2030,1,1);
            var now=day.atStartOfDay();
            for(var role:Access.values()) {
                var d=read(c,1,day,true,role,now);
                check(d.lowest().orElseThrow()==1000 && !d.fares().get(0).available() && d.fares().get(1).left()==19);
                check(d.stops().get(0).seq()==1 && !d.mapped());
                check(d.upcoming()==(role.management()?2:-1));
                try { check(!read(c,2,day,false,role,now).active() && role.management()); }
                catch(NoSuchElementException e) { check(!role.management()); }
            }
            check(read(c,1,day.plusDays(1),false,Access.VISITOR,now).lowest().isEmpty());
            try {read(c,1,day.minusDays(1),false,Access.VISITOR,now); throw new AssertionError();}
            catch(IllegalArgumentException expected) {}
            s.execute("ALTER TABLE route_stops ADD lat DOUBLE DEFAULT 27, ADD lng DOUBLE DEFAULT 85");
            s.execute("CREATE TABLE route_vehicle_fares(route_id int,vehicle_type text,fare int)");
            s.execute("INSERT INTO route_vehicle_fares VALUES(1,'Bus',1250)");
            var d=read(c,1,day,false,Access.PASSENGER,now);
            check(d.mapped() && d.lowest().orElseThrow()==1250);
            System.out.println("Route fare checks passed");
        }
    }
}
