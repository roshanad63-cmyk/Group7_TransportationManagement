package model;

import java.time.LocalDateTime;

/** One row of the Trip Assignment page: a trip and whoever is assigned to it. */
public class TripAssignment {

    public static final String UNASSIGNED = "Unassigned";
    public static final String NEEDS_DRIVER = "Needs driver";
    public static final String NEEDS_HELPER = "Needs helper";
    public static final String DECLINED = "Declined";
    public static final String AWAITING = "Awaiting reply";
    public static final String CONFIRMED = "Confirmed";
    public static final String DEPARTED = "Departed";

    public int tripId, routeId, vehicleId, driverId, helperId;
    public String origin, destination, tripStatus, driverResponse, helperResponse;
    public String vehicleName, plate, vehicleType, driverName, helperName;
    public int durationMin, capacity, booked;
    public LocalDateTime departure;
    /** True when the departure is still in the future (database clock). */
    public boolean upcoming;

    public String code() {
        return "T-" + tripId;
    }

    public String route() {
        return origin + " → " + destination;
    }

    public boolean editable() {
        return "SCHEDULED".equals(tripStatus) && upcoming;
    }

    public boolean driverDeclined() {
        return driverId != 0 && "REJECTED".equals(driverResponse);
    }

    public boolean helperDeclined() {
        return helperId != 0 && "REJECTED".equals(helperResponse);
    }

    public boolean hasCrew() {
        return driverId != 0 || helperId != 0;
    }

    /** True when the Assign Trip button can offer this trip. */
    public boolean needsCrew() {
        return editable() && (driverId == 0 || helperId == 0 || driverDeclined() || helperDeclined());
    }

    public String status() {
        if (!"SCHEDULED".equals(tripStatus)) {
            return tripStatus == null || tripStatus.isEmpty() ? "Unknown"
                    : tripStatus.charAt(0) + tripStatus.substring(1).toLowerCase();
        }
        if (!upcoming) {
            return DEPARTED;
        }
        if (driverDeclined() || helperDeclined()) {
            return DECLINED;
        }
        if (!hasCrew()) {
            return UNASSIGNED;
        }
        if (driverId == 0) {
            return NEEDS_DRIVER;
        }
        if (helperId == 0) {
            return NEEDS_HELPER;
        }
        return "ACCEPTED".equals(driverResponse) && "ACCEPTED".equals(helperResponse) ? CONFIRMED : AWAITING;
    }
}
