package model;

import java.time.LocalDate;
import java.time.LocalTime;

/** A scheduled trip together with its route and vehicle (one row of the search results). */
public class TripResult {

    public int tripId;
    public int routeId;
    public String origin;
    public String destination;
    public int distanceKm;
    public int durationMin;
    public LocalDate tripDate;
    public LocalTime departure;
    public String vehicleName;
    public String vehicleType;
    public String vehicleStatus;
    public int capacity;
    public int fare;
    public int seatsLeft;
    /** Intermediate stops (route_stops minus the first and last). */
    public int stopCount;
    public String via = "";
}
