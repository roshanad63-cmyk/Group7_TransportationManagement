package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Booking figures for a number of days ending today. */
public class ReportData {

    public int bookings;
    public int confirmed;
    public int cancelled;
    public int fareValue;
    public List<LocalDate> days = new ArrayList<>();
    public List<Integer> perDay = new ArrayList<>();
    /** Rows of: route, number of bookings. */
    public List<Object[]> topRoutes = new ArrayList<>();
}
