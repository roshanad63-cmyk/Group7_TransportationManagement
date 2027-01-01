package controller;

import dao.TripDao;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.function.BiConsumer;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.RouteStop;
import model.TripResult;

/** Logic for the Search Routes page (used by both the visitor window and the main window). */
public class SearchRoutesController {

    private static final DateTimeFormatter DATE_IN = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_OUT = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final String ARROW = " → ";
    private static final String DOT = "  ·  ";
    private static final int SLIDER_MAX = 22;
    private static final int DETAILS_COL = 5;

    private final TripDao tripDao = new TripDao();
    private final SearchRoutesPanel panel;
    /** Called with (tripId, isRecommended) when the user opens a trip's details. */
    private final BiConsumer<Integer, Boolean> onDetails;

    private TripResult recommended;
    private final List<TripResult> more = new ArrayList<>();

    public SearchRoutesController(SearchRoutesPanel panel, BiConsumer<Integer, Boolean> onDetails) {
        this.panel = panel;
        this.onDetails = onDetails;

        panel.getSearchButton().addActionListener(e -> search());
        panel.getClearAllButton().addActionListener(e -> clearFilters());
        panel.getViewMapButton().addActionListener(e -> info("The map view is not built yet."));
        panel.getViewDetailsButton().addActionListener(e -> {
            if (recommended != null) {
                onDetails.accept(recommended.tripId, true);
            }
        });

        // pressing Enter in any search box searches
        panel.getFromField().addActionListener(e -> search());
        panel.getToField().addActionListener(e -> search());
        panel.getDateField().addActionListener(e -> search());

        for (javax.swing.JCheckBox c : checks()) {
            c.addActionListener(e -> search());
        }
        panel.getTimeSlider().addChangeListener(e -> {
            updateTimeLabel();
            if (!panel.getTimeSlider().getValueIsAdjusting()) {
                search();
            }
        });

        panel.getResultsTable().setRowHeight(30);
        panel.getResultsTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = panel.getResultsTable().rowAtPoint(e.getPoint());
                int col = panel.getResultsTable().columnAtPoint(e.getPoint());
                if (row < 0 || row >= more.size()) {
                    return;
                }
                if ((col == DETAILS_COL && e.getClickCount() == 1) || e.getClickCount() == 2) {
                    onDetails.accept(more.get(row).tripId, false);
                }
            }
        });
        updateTimeLabel();
    }

    private javax.swing.JCheckBox[] checks() {
        return new javax.swing.JCheckBox[]{panel.getBusCheck(), panel.getCarCheck(), panel.getMicrobusCheck(),
            panel.getTouristCheck(), panel.getPriceUnder500Check(), panel.getPrice500to1000Check(),
            panel.getPrice1000to2000Check(), panel.getPriceOver2000Check()};
    }

    /** Shows the upcoming trips with the current form values. */
    public void load() {
        search();
    }

    // ---------------------------------------------------------------- searching

    private void search() {
        LocalDate date = null;
        String dateText = panel.getDateField().getText().trim();
        if (!dateText.isEmpty()) {
            try {
                date = LocalDate.parse(dateText, DATE_IN);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(panel, "Enter the date as mm/dd/yyyy, for example 12/24/2026.",
                        "Search Routes", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<TripResult> found = tripDao.search(panel.getFromField().getText(), panel.getToField().getText(), date);
        Map<Integer, TripResult> routes = new LinkedHashMap<>();
        for (TripResult t : found) {
            if (matchesFilters(t)) {
                TripResult existing = routes.get(t.routeId);
                if (existing == null || java.time.LocalDateTime.of(t.tripDate, t.departure)
                        .isBefore(java.time.LocalDateTime.of(existing.tripDate, existing.departure))) {
                    routes.put(t.routeId, t);
                }
            }
        }
        List<TripResult> shown = new ArrayList<>(routes.values());

        recommended = shown.stream().min(Comparator
                .comparingInt((TripResult t) -> t.durationMin)
                .thenComparingInt(t -> t.stopCount)
                .thenComparing(t -> t.tripDate)
                .thenComparing(t -> t.departure)).orElse(null);
        more.clear();
        for (TripResult t : shown) {
            if (t != recommended) {
                more.add(t);
            }
        }
        updateActiveFilters();
        show();
    }

    private boolean matchesFilters(TripResult t) {
        // vehicle type
        List<String> types = new ArrayList<>();
        if (panel.getBusCheck().isSelected()) types.add("bus");
        if (panel.getCarCheck().isSelected()) types.add("car");
        if (panel.getMicrobusCheck().isSelected()) types.add("microbus");
        if (panel.getTouristCheck().isSelected()) types.add("tourist coach");
        if (!types.isEmpty() && (t.vehicleType == null || !types.contains(t.vehicleType.trim().toLowerCase()))) {
            return false;
        }
        // price
        boolean anyPrice = panel.getPriceUnder500Check().isSelected() || panel.getPrice500to1000Check().isSelected()
                || panel.getPrice1000to2000Check().isSelected() || panel.getPriceOver2000Check().isSelected();
        if (anyPrice) {
            boolean ok = (panel.getPriceUnder500Check().isSelected() && t.fare < 500)
                    || (panel.getPrice500to1000Check().isSelected() && t.fare >= 500 && t.fare <= 1000)
                    || (panel.getPrice1000to2000Check().isSelected() && t.fare > 1000 && t.fare <= 2000)
                    || (panel.getPriceOver2000Check().isSelected() && t.fare > 2000);
            if (!ok) {
                return false;
            }
        }
        // departure time
        int hour = panel.getTimeSlider().getValue();
        return hour >= SLIDER_MAX || t.departure.isBefore(LocalTime.of(hour, 0));
    }

    private void clearFilters() {
        for (javax.swing.JCheckBox c : checks()) {
            c.setSelected(false);
        }
        panel.getTimeSlider().setValue(SLIDER_MAX);
        search();
    }

    private void updateTimeLabel() {
        int hour = panel.getTimeSlider().getValue();
        panel.getTimeInfoLabel().setText(hour >= SLIDER_MAX ? "Leaves any time"
                : "Leaves before " + LocalTime.of(hour, 0).format(TIME));
    }

    private void updateActiveFilters() {
        List<String> active = new ArrayList<>();
        for (javax.swing.JCheckBox c : checks()) {
            if (c.isSelected()) {
                active.add(c.getText());
            }
        }
        if (panel.getTimeSlider().getValue() < SLIDER_MAX) {
            active.add(panel.getTimeInfoLabel().getText());
        }
        panel.getActiveFiltersLabel().setText("Active filters: " + (active.isEmpty() ? "none" : String.join(", ", active)));
    }

    // ---------------------------------------------------------------- showing results

    private void show() {
        boolean has = recommended != null;
        panel.getRecommendedTagLabel().setVisible(has);
        panel.getReasonLabel().setVisible(has);
        panel.getViewDetailsButton().setEnabled(has);

        if (has) {
            TripResult r = recommended;
            panel.getReasonLabel().setText("Fastest route with the fewest stops: "
                    + formatDuration(r.durationMin) + ", " + r.stopCount + " stops.");
            panel.getRecRouteLabel().setText(r.origin + ARROW + r.destination);
            panel.getRecInfoLabel().setText(r.tripDate.format(DATE_OUT) + DOT + "Departs " + r.departure.format(TIME)
                    + DOT + formatDuration(r.durationMin) + DOT + r.stopCount + (r.stopCount == 1 ? " stop" : " stops")
                    + DOT + r.vehicleName);
            panel.getRecStopsLabel().setText(viaText(r.routeId));
            panel.getRecPriceLabel().setText(money(r.fare));
        } else {
            panel.getRecRouteLabel().setText("No trips found");
            panel.getRecInfoLabel().setText("Try other places, another date or fewer filters.");
            panel.getRecStopsLabel().setText(" ");
            panel.getRecPriceLabel().setText(" ");
        }

        panel.getMoreLabel().setText("More routes (" + more.size() + ")");
        Object[][] rows = new Object[more.size()][];
        for (int i = 0; i < more.size(); i++) {
            TripResult t = more.get(i);
            rows[i] = new Object[]{t.origin + ARROW + t.destination,
                t.tripDate.format(DATE_OUT) + ", " + t.departure.format(TIME), t.vehicleName,
                t.seatsLeft == 0 ? "Full" : t.seatsLeft + " left", money(t.fare), "Details"};
        }
        panel.getResultsTable().setModel(new DefaultTableModel(rows,
                new String[]{"Route", "Departure", "Vehicle", "Seats", "Price", "Details"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private String viaText(int routeId) {
        List<RouteStop> stops = tripDao.findStops(routeId);
        if (stops.size() <= 2) {
            return " ";
        }
        List<String> names = new ArrayList<>();
        for (int i = 1; i < stops.size() - 1; i++) {
            names.add(stops.get(i).name);
        }
        return "via " + String.join(" · ", names);
    }

    static String money(int amount) {
        return String.format("Rs %,d", amount);
    }

    static String formatDuration(int minutes) {
        int h = minutes / 60, m = minutes % 60;
        if (h == 0) return m + "m";
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(panel, message, "Search Routes", JOptionPane.INFORMATION_MESSAGE);
    }
}
