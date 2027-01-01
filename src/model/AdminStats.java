package model;

import java.util.ArrayList;
import java.util.List;

/** Numbers shown on the admin dashboard. */
public class AdminStats {

    public int passengers;
    public int vehicles;
    public int vehiclesAvailable;
    public int activeRoutes;
    public int bookingsMonth;
    public int confirmedMonth;
    public int staff;
    public int drivers;
    public int helpers;
    /** Rows of: booking code, passenger, route, status. */
    public List<String[]> recent = new ArrayList<>();
}
