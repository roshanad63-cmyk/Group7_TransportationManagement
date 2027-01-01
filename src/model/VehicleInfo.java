package model;

public class VehicleInfo {

    public int id;
    public String name;
    public String plate;
    public String type;
    public int capacity;
    public String amenities;
    public String status;
    public double fareFactor = 1.0;
    /** Cheapest fare per seat over all active routes (base fare x fare factor), or null. */
    public Integer fareFrom;
}
