package controller;

import dao.TripDao;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.RouteStop;
import model.TripResult;
import view.RouteDetailsPanel;

/** Logic for the Route Details page. */
public class RouteDetailsController {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private final TripDao tripDao = new TripDao();
    private final RouteDetailsPanel panel;
    private final List<TripResult> vehicleTrips = new ArrayList<>();
    private final java.util.function.IntConsumer onSelectSeats;

    public RouteDetailsController(RouteDetailsPanel panel, Runnable onBack,
            java.util.function.IntConsumer onSelectSeats) {
        this.panel = panel;
        this.onSelectSeats = onSelectSeats;
        panel.getBackButton().addActionListener(e -> onBack.run());
        panel.getViewMapButton().addActionListener(e -> info("The map view is not built yet."));
        panel.getSelectSeatsButton().addActionListener(e -> selectSeats());
        panel.getStopsTable().setRowHeight(28);
        panel.getVehiclesTable().setRowHeight(28);
        panel.getVehiclesTable().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    /** Id of the trip currently chosen in the vehicle list, or -1. */
    public int getSelectedTripId() {
        int row = panel.getVehiclesTable().getSelectedRow();
        return row < 0 || row >= vehicleTrips.size() ? -1 : vehicleTrips.get(row).tripId;
    }

    public void load(int tripId, boolean recommended) {
        TripResult trip = tripDao.findById(tripId);
        if (trip == null) {
            JOptionPane.showMessageDialog(panel, "This trip could not be loaded.", "Route Details",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        vehicleTrips.clear();
        vehicleTrips.addAll(tripDao.findByRouteAndDate(trip.routeId, trip.tripDate));
        if (vehicleTrips.stream().noneMatch(t -> t.tripId == trip.tripId)) {
            vehicleTrips.add(trip);
        }

        int cheapest = vehicleTrips.stream().mapToInt(t -> t.fare).min().orElse(trip.fare);
        panel.getRouteLabel().setText(trip.origin + " → " + trip.destination);
        panel.getRecommendedTagLabel().setVisible(recommended);
        panel.getDistanceValue().setText(trip.distanceKm + " km");
        panel.getDurationValue().setText(SearchRoutesController.formatDuration(trip.durationMin));
        panel.getDepartureValue().setText(trip.departure.format(TIME));
        panel.getFareValue().setText(SearchRoutesController.money(cheapest));

        fillStops(trip);
        fillVehicles(trip);
    }

    private void fillStops(TripResult trip) {
        List<RouteStop> stops = tripDao.findStops(trip.routeId);
        List<Object[]> rows = new ArrayList<>();
        if (stops.isEmpty()) {
            rows.add(new Object[]{trip.departure.format(TIME), trip.origin, "Boarding point"});
            rows.add(new Object[]{trip.departure.plusMinutes(trip.durationMin).format(TIME), trip.destination,
                "Final stop"});
        } else {
            for (int i = 0; i < stops.size(); i++) {
                RouteStop s = stops.get(i);
                int offset = s.offsetMin;
                boolean last = i == stops.size() - 1;
                if (last && offset == 0 && i > 0) {
                    offset = trip.durationMin;   // final stop without an offset: arrival time
                }
                LocalTime time = trip.departure.plusMinutes(offset);
                String note = s.note == null ? "" : s.note;
                if (note.isEmpty() && i == 0) note = "Boarding point";
                if (note.isEmpty() && last) note = "Final stop";
                rows.add(new Object[]{time.format(TIME), s.name, note});
            }
        }
        panel.getStopsTable().setModel(readOnly(rows.toArray(new Object[0][]), new String[]{"Time", "Stop", "Note"}));
    }

    private void fillVehicles(TripResult selected) {
        Object[][] rows = new Object[vehicleTrips.size()][];
        int selectedRow = 0;
        for (int i = 0; i < vehicleTrips.size(); i++) {
            TripResult t = vehicleTrips.get(i);
            rows[i] = new Object[]{t.vehicleName, t.departure.format(TIME),
                t.seatsLeft == 0 ? "none" : t.seatsLeft, SearchRoutesController.money(t.fare), status(t)};
            if (t.tripId == selected.tripId) {
                selectedRow = i;
            }
        }
        panel.getVehiclesTable().setModel(readOnly(rows,
                new String[]{"Vehicle", "Departure", "Seats left", "Fare", "Status"}));
        panel.getVehiclesTable().setRowSelectionInterval(selectedRow, selectedRow);
    }

    private static String status(TripResult t) {
        if ("UNAVAILABLE".equals(t.vehicleStatus)) return "Unavailable";
        return t.seatsLeft == 0 ? "Full" : "Available";
    }

    private void selectSeats() {
        int row = panel.getVehiclesTable().getSelectedRow();
        if (row < 0 || row >= vehicleTrips.size()) {
            info("Pick a vehicle first.");
            return;
        }
        String s = status(vehicleTrips.get(row));
        if (!s.equals("Available")) {
            info("This vehicle is " + s.toLowerCase() + ". Please pick another one.");
            return;
        }
        onSelectSeats.accept(getSelectedTripId());
    }

    private static DefaultTableModel readOnly(Object[][] rows, String[] cols) {
        return new DefaultTableModel(rows, cols) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(panel, message, "Route Details", JOptionPane.INFORMATION_MESSAGE);
    }
}
