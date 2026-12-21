package dao;

import database.MySqlConnection;
import model.UserData;
import java.sql.SQLException;

/** Run only against a disposable dashboard-test-* schema on port 43872. */
public class DashboardCheck {
 interface Attempt { void run() throws SQLException; }
 static void denied(Attempt action)throws SQLException {
   try { action.run(); throw new AssertionError("Unexpected success"); }
   catch(SQLException expected) { if(expected.getSQLState()!=null) throw expected; }
 }
 static void check(boolean value){if(!value)throw new AssertionError();}
 static UserData user(int id,String role){
   var u=new UserData();u.setId(id);u.setRole(role);return u;
 }
 public static void main(String[] args)throws Exception{
    Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
    check("43872".equals(System.getenv("GATI_DB_PORT")));
    try(var c=MySqlConnection.connect();var s=c.createStatement()){
        try(var r=s.executeQuery("SELECT @@datadir,@@port")){
           check(r.next() && r.getInt(2)==43872 && r.getString(1).contains("dashboard-test-"));
        }
        int id=0;
        for(String role:new String[]{"ADMIN","STAFF","USER","DRIVER","HELPER","USER"}){
           id++;
           s.execute("INSERT INTO users(id,full_name,email,role,password_hash) VALUES("+id+",'Sample "+id+"','"+id+"@test','"+role+"','unused')");
        }
        for(int i=1;i<=5;i++){
           var empty=new DashboardDao(user(i,new String[]{"","ADMIN","STAFF","USER","DRIVER","HELPER"}[i])).load();
           check(empty.bookings().isEmpty() && empty.trips().isEmpty());
        }
        s.execute("UPDATE users SET phone='9812345678' WHERE id=3");
        s.execute("INSERT INTO routes(id,origin,destination,distance_km,duration_min,base_fare) VALUES(1,'KTM','PKR',100,180,500)");
        s.execute("INSERT INTO vehicles(id,name,plate,type,capacity) VALUES(1,'Bus','ABC','Bus',3)");
        s.execute("INSERT INTO trips(id,route_id,trip_date,departure,vehicle_id) VALUES(1,1,DATE_ADD(CURDATE(),INTERVAL 1 DAY),'09:00',1)");
        s.execute("INSERT INTO bookings(id,user_id,trip_id,seat,fare) VALUES(1,3,1,'A1',500),(2,6,1,'A1',500)");
    }
    var admin=new DashboardDao(user(1,"ADMIN"));var staff=new DashboardDao(user(2,"STAFF"));
    var passenger=new DashboardDao(user(3,"USER"));var driver=new DashboardDao(user(4,"DRIVER"));
    check(admin.load().counts().passengers()==2 && passenger.load().bookings().size()==1);
    check(staff.load().bookings().size()==2);
    try{new DashboardDao(user(3,"ADMIN")).load();throw new AssertionError();}catch(SQLException e){check(e.getMessage().contains("Account unavailable"));}
    var helper=new DashboardDao(user(5,"HELPER"));
    denied(()->driver.passengers(1));
    denied(()->helper.passengers(1));
    denied(()->passenger.passengers(1));
    denied(()->passenger.decide(1,true));
    denied(()->admin.respond(1,true));
    check(admin.passengers(1).people().isEmpty());
    staff.decide(1,true);
    denied(()->staff.decide(1,true));
    denied(()->staff.decide(1,false));
    check(passenger.seatMap(1).occupied().size()==1);
    denied(()->new DashboardDao(user(6,"USER")).seatMap(1));
    check(admin.passengers(1).phonesVisible() && staff.passengers(1).phonesVisible());
    try{staff.decide(2,true);throw new AssertionError();}catch(SQLException e){check(e.getMessage().contains("Seat"));}
    staff.decide(2,false);
    denied(()->staff.decide(2,false));
    var trip=staff.load().trips().get(0);
    check(staff.candidates(trip).size()==1);
    staff.assign(trip,new DashboardData.Assignment(1,4,5));
    denied(()->staff.assign(trip,new DashboardData.Assignment(1,4,5)));
    check(driver.details(1).booked()==1);
    check(driver.passengers(1).people().get(0).phone()==null);
    check(helper.passengers(1).people().get(0).phone()==null);
    check(helper.details(1).driver().equals("Sample 4"));
    helper.respond(1,true);
    denied(()->helper.respond(1,false));
    check(helper.load().trips().get(0).response().equals("ACCEPTED"));
    check(helper.passengers(1).people().get(0).phone().equals("9812345678"));
    check(driver.passengers(1).people().get(0).phone()==null);
    check(staff.upcoming().size()==1 && staff.load().trips().isEmpty());
    driver.respond(1,false);
    denied(()->driver.respond(1,false));
    denied(()->driver.passengers(1));
    staff.assign(staff.load().trips().get(0),4);
    driver.respond(1,true);
    denied(()->driver.respond(1,true));
    check(driver.load().trips().get(0).response().equals("ACCEPTED"));
    check(passenger.load().bookings().get(0).status().equals("CONFIRMED"));
    var van=new model.DashboardVehicle(0,"Van","B","Van",5,"AC, WiFi","Available");
    try{passenger.addVehicle(van);throw new AssertionError();}catch(SQLException e){check(e.getMessage().contains("Access denied"));}
    admin.addVehicle(van);
    check(admin.load().counts().vehicles()==2);
    System.out.println("Roles, bookings, assignment, trip details, responses, vehicle checks OK");
 }
}
