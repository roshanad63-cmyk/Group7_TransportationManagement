package dao;

import dao.DashboardDao.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import model.UserData;
import model.DashboardVehicle;

/** Sample data belongs to one window and is never written to MySQL or Session. */
public final class DashboardPreview implements DashboardData {
    private final UserData profile = new UserData();
    private final List<Booking> bookings = new ArrayList<>();
    private final List<Trip> trips = new ArrayList<>();
    private final List<DashboardVehicle> fleet = new ArrayList<>();
    private int nextVehicleId = 1;
    private final EnumMap<Page, List<String>> pages = new EnumMap<>(Page.class);
    private final List<Crew> drivers = new ArrayList<>(List.of(new Crew(1,"Binod KC"), new Crew(2,"Hari Rai"),
            new Crew(3,"Manoj Thapa"), new Crew(4,"Raj Shah")));
    private final List<Crew> helpers = new ArrayList<>(List.of(new Crew(5,"Anita Rana"),new Crew(6,"Rita Gurung"),
            new Crew(7,"Suman Kc"),new Crew(8,"Kiran Rai")));
    private final List<Trip> scheduled = new ArrayList<>();
    private int addedDrivers, addedHelpers, assigned;

    public DashboardPreview(String role) {
        profile.setRole(role);
        profile.setFullName(switch (role) {
            case "ADMIN" -> "Prakash Adhikari";
            case "STAFF" -> "Ramesh Thapa";
            case "DRIVER" -> "Binod KC";
            default -> "Sita Gurung";
        });
        preferences(true,true);
        for (Page page : Page.values()) pages.put(page,new ArrayList<>());
        fleet.add(new DashboardVehicle(nextVehicleId++, "Tourist Bus", "BA 2 KHA 4521", "Bus", 40, "WiFi, AC", "Available"));
        fleet.add(new DashboardVehicle(nextVehicleId++, "Valley Shuttle", "BA 1 PA 2038", "Van", 12, "AC", "Available"));
        fleet.add(new DashboardVehicle(nextVehicleId++, "City Express", "BA 1 PA 2041", "Bus", 28, "", "Unavailable"));
        for (String name : List.of("Lakeside", "Sunrise", "Everest", "Annapurna", "Himalayan",
                "Koshi", "Gandaki", "Lumbini", "Trishuli")) {
            int id = nextVehicleId++;
            fleet.add(new DashboardVehicle(id, name + " Express", "BA 3 KHA " + (3100 + id), "Bus",
                    32, "Charging", id > 10 ? "Unavailable" : "Available"));
        }
        pages.get(Page.ROUTES).addAll(List.of("Kathmandu → Pokhara • 200 km • 360 min • Rs 1,000",
                "Kathmandu → Chitwan • 150 km • 300 min • Rs 850","Pokhara → Butwal • 160 km • 300 min • Rs 750"));
        pages.get(Page.USERS).addAll(List.of("Sita Gurung","Hari Rai","Mina Tamang"));
        pages.get(Page.STAFF).add("Ramesh Thapa");
        pages.get(Page.NOTICES).add("Preview mode • Changes last until you close this window.");
        boolean staff = role.equals("STAFF");
        boolean driver = role.equals("DRIVER");
        if (role.equals("ADMIN")) {
            booking(2046,"Suman Basnet","PKR → KTM",6,"2B",1000,"PENDING");
            booking(2045,"Laxmi Magar","KTM → PKR",5,"8A",1000,"PENDING");
            booking(2041,"Sita Gurung","KTM → PKR",3,"5B",1000,"CONFIRMED");
            booking(2038,"Hari Rai","PKR → BTL",12,"3A",750,"CONFIRMED");
            pages.get(Page.USERS).addAll(List.of("Suman Basnet","Laxmi Magar"));
        } else if (!driver) {
            booking(2041,"Sita Gurung",staff ? "KTM → PKR" : "Kathmandu → Pokhara",3,"5B",1000,staff ? "PENDING" : "CONFIRMED");
            booking(2038,staff ? "Hari Rai" : "Sita Gurung",staff ? "PKR → BTL" : "Pokhara → Butwal",12,"3A",750,"PENDING");
            booking(1990,staff ? "Mina Tamang" : "Sita Gurung",staff ? "KTM → CTW" : "Kathmandu → Chitwan",
                    staff ? 5 : 20,"1C",850,staff ? "PENDING" : "COMPLETED");
        }
        String[] routes = staff ? new String[]{"KTM → PKR","KTM → CTW","PKR → BTL"}
                : new String[]{"Kathmandu → Pokhara","Kathmandu → Chitwan","Pokhara → Butwal"};
        String[] times = {"3 Nov, 6:30 AM","4 Nov, 7:00 AM","5 Nov, 8:00 AM"};
        if (driver) {
            trips.add(new Trip(310,routes[0],"3 Nov, 6:30 AM","Tourist Bus (BA 2 KHA 4521)","PENDING","Anita Rai",22,40,false));
            trips.add(new Trip(309,routes[2],"3 Nov, 8:00 AM","Microbus","ACCEPTED","Suman KC",9,14,false));
            trips.add(new Trip(315,routes[1],"7 Nov, 7:00 AM","Hiace Van","ACCEPTED","Rita Gurung",6,12,false));
        } else {
            for (int i=0; i<routes.length; i++) {
                trips.add(new Trip(310+i,routes[i],times[i],"Tourist Bus (BA 2 KHA 4521)",
                        "PENDING","Unassigned",22-i,40,true));
            }
        }
        scheduled.addAll(trips);
        trips.forEach(t -> pages.get(Page.TRIPS).add(t.toString()));
    }

    private void booking(int id,String passenger,String route,int day,String seat,int fare,String status) {
        boolean upcoming = !status.equals("COMPLETED");
        String date = day + (upcoming ? " Nov" : " Oct");
        bookings.add(new Booking(id,"GT-"+id,passenger,route,date,date+" 2026, 6:30 AM","Tourist Bus",
                seat,fare,status,upcoming,id!=1990,LocalDateTime.of(2026,upcoming ? 11 : 10,day,6,30)));
    }

    @Override public List<DashboardVehicle> vehicles() { return List.copyOf(fleet); }

    @Override public void addVehicle(DashboardVehicle v) {
        if (fleet.stream().anyMatch(other -> other.plate().equalsIgnoreCase(v.plate())))
            throw new IllegalArgumentException("That plate number is already registered.");
        fleet.add(0, new DashboardVehicle(nextVehicleId++, v.name(), v.plate(), v.type(),
                v.capacity(), v.amenities(), v.status()));
        notice("Added " + v.name() + " • " + v.plate());
    }

    @Override public void deleteVehicle(DashboardVehicle v) {
        if (v.id() == 1) throw new IllegalArgumentException("This vehicle has linked trips and cannot be deleted.");
        if (!fleet.remove(v)) throw new IllegalArgumentException("The vehicle has already changed.");
        notice("Deleted " + v.name() + " • " + v.plate());
    }

    @Override public Snapshot load() {
        int available = (int)fleet.stream().filter(v -> v.status().equals("AVAILABLE")).count();
        if ("ADMIN".equals(profile.getRole())) {
            // Overview totals cover the whole month. The preview directories show example rows.
            int passengersAdded = pages.get(Page.USERS).size() - 5;
            var totals = new Counts(fleet.size(), available, 20 + addedDrivers + addedHelpers,
                    8 + addedDrivers + addedHelpers, 126 + passengersAdded, 8 + passengersAdded,
                    7 + pages.get(Page.STAFF).size(), 14 + addedDrivers, 6 + addedHelpers,
                    11 + pages.get(Page.ROUTES).size(), 2, 214, 178, 0, 0);
            return new Snapshot(profile, totals, List.copyOf(bookings), List.of(), List.of());
        }
        var counts = new Counts(fleet.size(),available,
                drivers.size()+helpers.size()+assigned,drivers.size()+helpers.size(),pages.get(Page.USERS).size(),
                2,pages.get(Page.STAFF).size(),4+addedDrivers,4+addedHelpers,pages.get(Page.ROUTES).size(),0,
                bookings.size(),(int)bookings.stream().filter(b -> b.status().equals("CONFIRMED")).count(),24,trips.size());
        return new Snapshot(profile,counts,List.copyOf(bookings),List.copyOf(trips),
                "STAFF".equals(profile.getRole()) ? upcoming() : List.of());
    }

    private static final List<String> SEATS = List.of(
        "1C","1D","2A","3B","4A","5B","6A","7D","4C","5A","5C","5D","6B","6C","7A","7B","8A","8C","9B","9C","10A","10B");

    @Override public SeatMap seatMap(int id) {
        var b = bookings.stream().filter(item -> item.id()==id && item.status().equals("CONFIRMED")).findFirst().orElseThrow();
        return new SeatMap(40,b.seat(),SEATS);
    }

    @Override public List<Trip> upcoming() { return List.copyOf(scheduled); }

    @Override public Manifest passengers(int id) {
        boolean driver = profile.getRole().equals("DRIVER");
        var trip = (driver ? trips : scheduled).stream().filter(t -> t.id()==id).findFirst().orElseThrow();
        boolean phones = !driver || trip.response().equals("ACCEPTED");
        String[] names = {"Laxmi Magar","Dipak Karki","Hari Rai","Rita Shrestha","Suman Basnet","Sita Gurung"};
        int[] codes = {2045,2044,2042,2030,2047,2041};
        var people = new ArrayList<Passenger>();
        for (int i=0;i<trip.seats();i++) {
            String seat = trip.capacity()==40 ? SEATS.get(i) : (i/4+1) + "" + "ABCD".charAt(i%4);
            people.add(new Passenger(seat,i<names.length ? names[i] : "Passenger " + (i+1),
                phones ? "9812 345 " + (673+i) : null,"GT-" + (i<codes.length ? codes[i] : 2100+i),
                i==1 ? "Travelling with a child" : i==5 ? "Window seat" : ""));
        }
        return new Manifest(trip.capacity(), people, phones);
    }

    @Override public void decide(int id, boolean approve, String reason) {
        if (!bookings.removeIf(b -> b.id() == id && "PENDING".equals(b.status())))
            throw new IllegalStateException("Already handled.");
        notice("GT-" + id + (approve ? " approved" : " rejected"));
    }

    private void notice(String text) { pages.get(Page.NOTICES).add(0,text); }

    @Override public List<Crew> candidates(Trip t) { return List.copyOf(t.needsDriver() ? drivers : helpers); }

    @Override public Choices choices(Trip t) {
        return new Choices(List.of(new Crew(1,t.vehicle())),t.needsDriver()?List.copyOf(drivers):List.of(),
                List.copyOf(helpers),t.needsDriver(),true,1);
    }

    @Override public void assign(Trip t, Assignment a) {
        if (a.driver()!=0) assign(t,a.driver());
        if (a.helper()!=0) assign(trips.stream().filter(row -> row.id()==t.id()).findFirst().orElseThrow(),a.helper());
    }

    @Override public void assign(Trip t, int id) {
        var pool = t.needsDriver() ? drivers : helpers;
        var person = pool.stream().filter(p -> p.id()==id).findFirst().orElseThrow();
        pool.remove(person);
        assigned++;
        pages.get(Page.CREW).add(person.name()+" • Assigned to T-"+t.id());
        notice(person.name()+" assigned to T-"+t.id());
        if (t.needsDriver()) {
            trips.set(trips.indexOf(t),new Trip(t.id(),t.route(),t.departure(),t.vehicle(),"PENDING",
                    t.helper(),t.seats(),t.capacity(),false));
        } else trips.remove(t);
    }

    @Override public model.DriverTripDetails details(int tripId) {
        var trip = trips.stream().filter(t -> t.id() == tripId).findFirst().orElseThrow();
        return model.DriverTripDetails.sample(trip.id(), profile.getFullName(), trip.response());
    }

    @Override public void respond(int id, boolean accept, String reason) {
        if (trips.stream().noneMatch(t -> t.id()==id && "PENDING".equals(t.response())))
            throw new IllegalStateException("Already handled.");
        if (!accept) trips.removeIf(t -> t.id()==id);
        else trips.replaceAll(t -> t.id()!=id ? t : new Trip(id,t.route(),t.departure(),t.vehicle(),
                "ACCEPTED",t.helper(),t.seats(),t.capacity(),false));
        notice("T-"+id+(accept ? " accepted" : " rejected"));
    }

    @Override public List<String> list(Page page) {
        if (page == Page.VEHICLES) return fleet.stream()
                .filter(v -> !"USER".equals(profile.getRole()) || v.status().equals("AVAILABLE"))
                .map(DashboardVehicle::summary).toList();
        var rows = new ArrayList<>(pages.get(page));
        if (page == Page.CREW) {
            drivers.forEach(c -> rows.add(c.name()+" • Driver • Available"));
            helpers.forEach(c -> rows.add(c.name()+" • Helper • Available"));
        }
        return rows;
    }

    @Override public void preferences(boolean bookings, boolean trips) {
        profile.setNotifyBooking(bookings);
        profile.setNotifyTrips(trips);
    }

    @Override public void save(Entry entry, String[] v, String unused) {
        switch (entry) {
            case PROFILE -> { profile.setFullName(v[0]); profile.setPhone(v[1]); }
            case ROUTE -> pages.get(Page.ROUTES).add(v[0]+" → "+v[1]+" • "+v[2]+" km • "+v[3]+" min • Rs "+v[4]);
            case USER -> pages.get(Page.USERS).add(v[0]);
            case STAFF -> pages.get(Page.STAFF).add(v[0]);
            case DRIVER -> drivers.add(new Crew(100+(++addedDrivers),v[0]));
            case HELPER -> helpers.add(new Crew(200+(++addedHelpers),v[0]));
        }
        notice(entry.title+" • "+v[0]);
    }
}
