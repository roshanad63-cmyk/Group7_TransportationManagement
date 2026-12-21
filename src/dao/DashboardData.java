package dao;

import dao.DashboardDao.*;
import model.DashboardVehicle;
import java.sql.SQLException;
import java.util.List;

/** Operations shared by the session-backed dashboards and standalone samples. */
public interface DashboardData {
    enum Page {
        VEHICLES("Vehicles"), ROUTES("Routes and fares"), TRIPS("Trips"), USERS("Passengers"),
        STAFF("Staff"), CREW("Drivers and helpers"), NOTICES("Notifications");
        public final String title;
        Page(String title) { this.title = title; }
    }

    enum Entry {
        ROUTE("Add route", "Origin", "Destination", "Distance (km)", "Duration (minutes)", "Base fare (Rs)"),
        USER("Add passenger", "Full name", "Email address", "Phone"),
        STAFF("Add staff", "Full name", "Email address", "Phone"),
        DRIVER("Add driver", "Full name", "Email address", "Phone"),
        HELPER("Add helper", "Full name", "Email address", "Phone"),
        PROFILE("Manage profile", "Full name", "Phone (optional)");

        public final String title;
        public final String[] fields;
        Entry(String title, String... fields) { this.title = title; this.fields = fields; }
        public boolean account() { return this == USER || this == STAFF || this == DRIVER || this == HELPER; }

        public String validate(String[] values) {
            for (int i = 0; i < fields.length; i++) {
                if (values[i].isBlank() && !(this == PROFILE && i == 1)) return "Enter " + fields[i] + ".";
                if (this == ROUTE && i >= 2) {
                    try {
                        if (Integer.parseInt(values[i]) <= 0) return fields[i] + " must be positive.";
                    } catch (NumberFormatException ex) {
                        return "Enter a whole number for " + fields[i] + ".";
                    }
                }
            }
            if (account() && !values[1].matches("[^@\\s]+@[^@\\s]+")) return "Enter a valid email address.";
            if (this == ROUTE && values[0].equalsIgnoreCase(values[1])) return "Choose different cities.";
            return null;
        }
    }

    record Passenger(String seat, String name, String phone, String code, String notes) {}
    record Manifest(int capacity, List<Passenger> people, boolean phonesVisible) {}
    record SeatMap(int capacity, String ownSeat, List<String> occupied) {}

    Manifest passengers(int tripId) throws SQLException;
    SeatMap seatMap(int bookingId) throws SQLException;
    List<Trip> upcoming() throws SQLException;
    Snapshot load() throws SQLException;
    model.DriverTripDetails details(int tripId) throws SQLException;
    List<DashboardVehicle> vehicles() throws SQLException;
    void addVehicle(DashboardVehicle vehicle) throws SQLException;
    void deleteVehicle(DashboardVehicle vehicle) throws SQLException;
    record Choices(List<Crew> vehicles, List<Crew> drivers, List<Crew> helpers,
                   boolean driverOpen, boolean helperOpen, int vehicleId) {}
    record Assignment(int vehicle, int driver, int helper) {}
    Choices choices(Trip trip) throws SQLException;
    void assign(Trip trip, Assignment selection) throws SQLException;
    List<Crew> candidates(Trip trip) throws SQLException;
    void assign(Trip trip, int member) throws SQLException;
    default void respond(int trip, boolean accept) throws SQLException { respond(trip,accept,""); }
    void respond(int trip, boolean accept, String reason) throws SQLException;
    default void decide(int booking, boolean approve) throws SQLException { decide(booking,approve,""); }
    void decide(int booking, boolean approve, String reason) throws SQLException;
    List<String> list(Page page) throws SQLException;
    void save(Entry entry, String[] values, String password) throws SQLException;
    void preferences(boolean bookings, boolean trips) throws SQLException;
}
