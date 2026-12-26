package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** A booking together with its trip, route and vehicle details. */
public class BookingInfo {

    public int id;
    public String code;
    public int tripId;
    public String origin;
    public String destination;
    public LocalDate tripDate;
    public LocalTime departure;
    public String vehicleName;
    public String plate;
    public String seat;
    public int fare;
    public String status;       // PENDING, CONFIRMED, REJECTED, CANCELLED
    public String tripStatus;   // SCHEDULED, COMPLETED, CANCELLED
    public String note;
    public String passenger;
    public String passengerPhone;
    public LocalDateTime createdAt;

    public String route() {
        return origin + " → " + destination;
    }

    /** True when the trip is still ahead of us. */
    public boolean isUpcoming() {
        if (!"SCHEDULED".equals(tripStatus) || tripDate == null || departure == null) {
            return false;
        }
        return LocalDateTime.of(tripDate, departure).isAfter(LocalDateTime.now());
    }

    /** A booking can be cancelled while it is pending or confirmed and the trip has not left. */
    public boolean isCancellable() {
        return ("PENDING".equals(status) || "CONFIRMED".equals(status)) && isUpcoming();
    }
}
