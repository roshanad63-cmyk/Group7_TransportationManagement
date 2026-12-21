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
        USER("Add passenger", "Full name", "Email address"),
        STAFF("Add staff", "Full name", "Email address"),
        DRIVER("Add driver", "Full name", "Email address"),
        HELPER("Add helper", "Full name", "Email address"),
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

    Snapshot load() throws SQLException;
    model.DriverTripDetails details(int tripId) throws SQLException;
    List<DashboardVehicle> vehicles() throws SQLException;
    void addVehicle(DashboardVehicle vehicle) throws SQLException;
    void deleteVehicle(DashboardVehicle vehicle) throws SQLException;
    List<Crew> candidates(Trip trip) throws SQLException;
    void assign(Trip trip, int member) throws SQLException;
    void respond(int trip, boolean accept) throws SQLException;
    void decide(int booking, boolean approve) throws SQLException;
    List<String> list(Page page) throws SQLException;
    void save(Entry entry, String[] values, String password) throws SQLException;
    void preferences(boolean bookings, boolean trips) throws SQLException;
}
