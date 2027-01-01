package model;

public record RouteStopInfo(int seq, String name, String note, int minutes,
        Double lat, Double lng) {
    public boolean mapped() {
        return lat != null && lng != null && Math.abs(lat) <= 90 && Math.abs(lng) <= 180;
    }
}
