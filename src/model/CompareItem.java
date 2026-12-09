package model;

import java.time.LocalDate;
import java.time.LocalTime;

/** One column of the Compare Vehicles table (a scheduled trip + its vehicle). */
public class CompareItem {

    public int tripId;
    public String origin;
    public String destination;
    public LocalDate tripDate;
    public LocalTime departure;
    public int durationMin;
    public String vehicleName;
    public String type;
    public int capacity;
    public int fare;
    public int seatsLeft;
    public String amenities;
    public String status;
}
