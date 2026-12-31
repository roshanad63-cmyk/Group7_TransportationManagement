package model;

import java.util.List;

/** Read-only data for one trip, including the timeline and booking count. */
public record DriverTripDetails(int id, String route, String date, String vehicle, String plate,
        String driver, String helper, String response, int booked, int capacity,
        int distance, int minutes, int fare, List<Stop> stops) {
    public record Stop(String time, String place, String note) {}
    public static DriverTripDetails sample(int id, String driver, String response) {
        boolean butwal = id == 309, chitwan = id == 315;
        List<Stop> stops = butwal ? List.of(
                new Stop("8:00 AM","Pokhara","Boarding point"),
                new Stop("11:00 AM","Tansen","15 min break"),
                new Stop("1:00 PM","Butwal","Final stop"))
            : chitwan ? List.of(
                new Stop("7:00 AM","Kathmandu","Boarding point"),
                new Stop("9:30 AM","Mugling","15 min break"),
                new Stop("12:00 PM","Chitwan","Final stop"))
            : List.of(new Stop("6:30 AM","Kathmandu (Kalanki)","Boarding point"),
                new Stop("9:00 AM","Mugling","15 min break"),new Stop("10:15 AM","Damauli",""),
                new Stop("11:00 AM","Dumre",""),new Stop("1:00 PM","Pokhara (Prithvi Chowk)","Final stop"));
        int count = butwal ? 9 : chitwan ? 6 : 22;
        int capacity = butwal ? 14 : chitwan ? 12 : 40;
        return new DriverTripDetails(id, butwal ? "Pokhara → Butwal" : chitwan ? "Kathmandu → Chitwan" : "Kathmandu → Pokhara",
                chitwan ? "7 Nov 2026" : "3 Nov 2026", butwal ? "Microbus" : chitwan ? "Hiace Van" : "Tourist Bus",
                butwal ? "BA 1 PA 2038" : chitwan ? "BA 1 PA 2041" : "BA 2 KHA 4521",
                driver, butwal ? "Suman KC" : chitwan ? "Rita Gurung" : "Anita Rai", response,
                count, capacity, butwal ? 160 : chitwan ? 150 : 200,
                butwal || chitwan ? 300 : 390, butwal ? 750 : chitwan ? 850 : 1000, stops);
    }
}
