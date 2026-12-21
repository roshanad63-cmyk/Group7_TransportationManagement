package model;

import java.util.*;

/** One assigned trip and its confirmed passengers. */
public record DriverTripDetails(int id, String route, String departure, String driver,
        int capacity, String vehicle, boolean canCall, List<Passenger> manifest) {
    public DriverTripDetails {
        manifest = List.copyOf(manifest);
    }

    public record Passenger(String seat, String name, String phone, String booking, String note) {
        public Passenger {
            seat = normalize(seat);
        }

        public boolean matches(String query) {
            String key = query.strip().toUpperCase(Locale.ROOT);
            return name.toUpperCase(Locale.ROOT).contains(key)
                    || booking.toUpperCase(Locale.ROOT).contains(key) || seat.contains(normalize(key));
        }
    }

    private static String normalize(String seat) {
        String label = seat.strip().toUpperCase(Locale.ROOT);
        return label.matches("[A-Z][0-9]+") ? label.substring(1) + label.charAt(0) : label;
    }

    public record Seat(String label, int row, int column, String position, Passenger passenger) {}

    /** Capacity excludes the driver. Cars have one front passenger and rear benches. */
    public Optional<List<Seat>> seats() {
        var bookings = new HashMap<String,Passenger>();
        for (var passenger : manifest) {
            if (bookings.put(passenger.seat(), passenger) != null) return Optional.empty();
        }
        String type = vehicle.toLowerCase(Locale.ROOT);
        boolean sedan = type.contains("sedan") || type.equals("car");
        boolean jeep = type.contains("jeep") || type.contains("suv");
        var seats = new ArrayList<Seat>();
        for (int row = 1; seats.size() < capacity; row++) {
            int width = sedan || jeep ? (row == 1 ? 1 : jeep && row > 2 ? 2 : 3) : 4;
            width = Math.min(width, capacity - seats.size());
            for (int i = 0; i < width; i++) {
                String label = Integer.toString(row) + (char) ('A' + i);
                String position = i == 0 || i == width - 1 ? "Window" : width == 4 ? "Aisle" : "Middle";
                int column = width == 4 && i >= 2 ? i + 1 : i;
                seats.add(new Seat(label, row, column, position, bookings.remove(label)));
            }
        }
        // Never mark a seat vacant if the vehicle uses an unfamiliar numbering scheme.
        return bookings.isEmpty() ? Optional.of(List.copyOf(seats)) : Optional.empty();
    }

    public Optional<List<String>> emptySeats() {
        return seats().map(layout -> layout.stream().filter(s -> s.passenger() == null).map(Seat::label).toList());
    }

    public static DriverTripDetails sample() {
        return sample(true);
    }

    public static DriverTripDetails sample(boolean accepted) {
        int id = 310;
        var passengers = new java.util.ArrayList<>(List.of(
                new Passenger("1C","Laxmi Magar","9812 300 411","GT-2045",""),
                new Passenger("1D","Dipak Karki","9860 245 777","GT-2044","Travelling with a child"),
                new Passenger("2A","Hari Rai","9803 441 908","GT-2042",""),
                new Passenger("3B","Rita Shrestha","9841 555 120","GT-2030","Heavy luggage")));
        passengers.addAll(List.of(
                new Passenger("4A","Suman Basnet","9818 772 601","GT-2047",""),
                new Passenger("5B","Sita Gurung","9812 345 678","GT-2041","Window seat"),
                new Passenger("6A","Mina Tamang","9856 777 321","GT-2043",""),
                new Passenger("7D","Bikash Pun","9801 100 202","GT-2050","Needs a stop at Mugling")));
        int capacity = 40;
        for (String seat : "4C 5A 5C 5D 6B 6C 7A 7B 8A 8C 9B 9C 10A 10B".split(" ")) {
            int i = passengers.size();
            passengers.add(new Passenger(seat, "Sample passenger " + (i + 1), "", "GT-" + (2100 + i), ""));
        }
        if (!accepted) passengers.replaceAll(p -> new Passenger(p.seat(), p.name(), null, p.booking(), p.note()));
        return new DriverTripDetails(id, "Kathmandu → Pokhara", "3 Nov 2026, 6:30 AM",
                "Binod KC", capacity, "Tourist Bus", accepted, passengers);
    }
}
