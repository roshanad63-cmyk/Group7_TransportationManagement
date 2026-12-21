package model;

import java.util.Locale;

/** A saved vehicle has a database ID. New drafts use zero. */
public record DashboardVehicle(int id, String name, String plate, String type, int capacity,
                               String amenities, String status) {
    public DashboardVehicle {
        if (name.isBlank() || plate.isBlank()) throw new IllegalArgumentException("Enter a name and plate number.");
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be a positive whole number.");
        if (name.codePointCount(0, name.length()) > 80) throw new IllegalArgumentException("Name exceeds 80 characters.");
        if (plate.codePointCount(0, plate.length()) > 30) throw new IllegalArgumentException("Plate exceeds 30 characters.");
        if (amenities.codePointCount(0, amenities.length()) > 200) throw new IllegalArgumentException("Amenities exceed 200 characters.");
        status = status.toUpperCase(Locale.ROOT);
        if (!status.equals("AVAILABLE") && !status.equals("UNAVAILABLE")) throw new IllegalArgumentException("Select a vehicle status.");
    }

    public String summary() {
        return name + " • " + plate + " • " + type + " • " + capacity + " seats • "
                + status + (amenities.isBlank() ? "" : " • " + amenities);
    }
}
