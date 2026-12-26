package model;

import java.time.LocalDate;
import java.time.LocalTime;

/** One scheduled trip as the administrator sees it. */
public class TripAdminInfo {

    public int id;
    public int routeId;
    public String routeText;
    public int vehicleId;
    public String vehicleName;
    public int capacity;
    public LocalDate date;
    public LocalTime time;
    public String driverName;
    public String helperName;
    public boolean hasDriver;
    public int driverId;
    public int helperId;
    public String driverResponse;   // NONE, PENDING, ACCEPTED, REJECTED
    public String helperResponse;
    public LocalDate dateOnly() { return date; }
    public int booked;
    public String status;   // SCHEDULED, COMPLETED, CANCELLED

    /** Status as shown in the list: a scheduled trip without a driver is "Unassigned". */
    public String displayStatus() {
        if ("SCHEDULED".equals(status) && !hasDriver) return "Unassigned";
        return status.substring(0, 1) + status.substring(1).toLowerCase();
    }

    /** Crew status for the Trip Assignment page. */
    public String assignmentStatus() {
        if (!hasDriver && helperId == 0) return "Unassigned";
        if ("REJECTED".equals(driverResponse) || "REJECTED".equals(helperResponse)) return "Rejected";
        if ("PENDING".equals(driverResponse) || "PENDING".equals(helperResponse)) return "Awaiting response";
        if (!hasDriver) return "Unassigned";
        return "Accepted";
    }

    /** True while the trip is scheduled and has not left yet. */
    public boolean isUpcoming() {
        return "SCHEDULED".equals(status)
                && java.time.LocalDateTime.of(date, time).isAfter(java.time.LocalDateTime.now());
    }
}
