package model;

import java.util.List;

/** One assigned trip and its confirmed passengers. */
public record DriverTripDetails(int id, String route, String departure, String driver,
        int capacity, List<Passenger> manifest) {
    public DriverTripDetails {
        manifest = List.copyOf(manifest);
    }

    public record Passenger(String seat, String name, String phone, String booking, String note) {}

    private static String seatLabel(int index) {
        return Integer.toString(index / 4 + 1) + "ABCD".charAt(index % 4);
    }

    /** Only infer vacancies when all confirmed seats match the four-across layout. */
    public java.util.Optional<List<String>> emptySeats() {
        var seats = new java.util.LinkedHashSet<String>();
        for (int i = 0; i < capacity; i++) seats.add(seatLabel(i));
        for (var passenger : manifest) {
            String seat = passenger.seat().strip().toUpperCase(java.util.Locale.ROOT);
            if (seat.matches("[A-D][0-9]+")) seat = seat.substring(1) + seat.charAt(0);
            if (!seats.remove(seat)) return java.util.Optional.empty();
        }
        return java.util.Optional.of(List.copyOf(seats));
    }

    public static DriverTripDetails sample() {
        int id = 310;
        int count = 22;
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
        var used = new java.util.HashSet<String>();
        passengers.forEach(p -> used.add(p.seat()));
        for (int index = capacity - 1; passengers.size() < count; index--) {
            String seat = seatLabel(index);
            if (used.contains(seat)) continue;
            int i = passengers.size();
            passengers.add(new Passenger(seat,"Sample passenger " + (i+1),"","GT-" + (2100+i),""));
        }
        passengers.sort(java.util.Comparator.comparingInt((Passenger p) -> p.seat().length())
                .thenComparing(Passenger::seat));
        return new DriverTripDetails(id, "Kathmandu → Pokhara", "3 Nov 2026, 6:30 AM",
                "Binod KC", capacity, passengers);
    }
}
