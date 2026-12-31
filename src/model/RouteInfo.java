package model;

import java.util.ArrayList;
import java.util.List;

public class RouteInfo {

    public int id;
    public String origin;
    public String destination;
    public int distanceKm;
    public int durationMin;
    public int baseFare;
    public String status;
    public int stopCount;
    public List<RouteStop> stops = new ArrayList<>();
}
