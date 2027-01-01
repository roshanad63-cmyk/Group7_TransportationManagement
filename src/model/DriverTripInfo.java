package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** A trip as seen by the driver or helper it is assigned to. */
public class DriverTripInfo {

    public int tripId;
    public String origin;
    public String destination;
    public LocalDate date;
    public LocalTime time;
    public String vehicleName;
    public String plate;
    public String myRole;       // DRIVER or HELPER
    public String response;     // PENDING, ACCEPTED, REJECTED (NONE never appears here)
    public String tripStatus;   // SCHEDULED, COMPLETED, CANCELLED
    public String partner;      // the other crew member, may be null
    public int confirmed;
    public int capacity;

    public String route() {
        return origin + " → " + destination;
    }

    public boolean isUpcoming() {
        return "SCHEDULED".equals(tripStatus) && LocalDateTime.of(date, time).isAfter(LocalDateTime.now());
    }

    /** Status shown to the crew member. */
    public String statusText() {
        if ("COMPLETED".equals(tripStatus)) return "Completed";
        if ("CANCELLED".equals(tripStatus)) return "Cancelled";
        if ("PENDING".equals(response)) return "Awaiting response";
        if ("REJECTED".equals(response)) return "Rejected";
        return "Accepted";
    }

    /** True while the person can still accept or reject. */
    public boolean canRespond() {
        return isUpcoming() && "PENDING".equals(response);
    }
}
