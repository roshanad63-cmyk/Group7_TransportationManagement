package controller;

import dao.VehicleDao;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.awt.Dialog;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import model.CompareItem;
import view.CompareVehiclesPanel;
import view.CompareBookPanel;

/** Logic for the Compare Vehicles page. */
public class CompareController {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);
    private static final String ARROW = " → ";

    private final VehicleDao vehicleDao = new VehicleDao();
    private final CompareVehiclesPanel panel;
    private final IntConsumer onBook;
    private List<CompareItem> currentItems = new ArrayList<>();

    public CompareController(CompareVehiclesPanel panel, Runnable onChangeSelection) {
        this(panel, onChangeSelection, tripId -> {});
    }

    public CompareController(CompareVehiclesPanel panel, Runnable onChangeSelection, IntConsumer onBook) {
        this.panel = panel;
        this.onBook = onBook;
        panel.getVehicleTable().setRowHeight(32);

        panel.getChangeSelectionButton().addActionListener(e -> onChangeSelection.run());
        panel.getBookVehicleButton().addActionListener(e -> book());
    }

    /** Compares the next upcoming trips (up to 3) on the next departing route. */
    public void loadDefault() {
        show(vehicleDao.findCompareItems(vehicleDao.findUpcomingTripIdsOnNextRoute(3)), 0);
    }

    /** Compares the given trips. */
    public void showTrips(List<Integer> tripIds) {
        show(vehicleDao.findCompareItems(tripIds), 0);
    }

    /** Compares the ticked vehicles using each vehicle's next upcoming trip. */
    public void loadForVehicles(List<Integer> vehicleIds) {
        List<Integer> tripIds = new ArrayList<>();
        int missing = 0;
        for (int id : vehicleIds) {
            Integer tripId = vehicleDao.findNextTripId(id);
            if (tripId == null) {
                missing++;
            } else {
                tripIds.add(tripId);
            }
        }
        show(vehicleDao.findCompareItems(tripIds), missing);
    }

    private void show(List<CompareItem> items, int missing) {
        currentItems = items;
        if (items.isEmpty()) {
            panel.getRouteLabel().setText("No upcoming trips to compare");
            panel.getBestValueLabel().setText(" ");
            panel.getVehicleTable().setModel(new DefaultTableModel(new Object[0][0], new String[]{"Compare"}));
            panel.getBookVehicleButton().setEnabled(false);
            return;
        }
        panel.getBookVehicleButton().setEnabled(true);

        CompareItem first = items.get(0);
        boolean sameRoute = items.stream().allMatch(
                c -> c.origin.equals(first.origin) && c.destination.equals(first.destination));
        String label = (sameRoute ? first.origin + ARROW + first.destination : "Different routes")
                + "  ·  " + items.size() + " vehicles selected";
        if (missing > 0) {
            label += "  ·  " + missing + " skipped (no upcoming trip)";
        }
        panel.getRouteLabel().setText(label);

        String[] columns = new String[items.size() + 1];
        columns[0] = "Compare";
        for (int i = 0; i < items.size(); i++) {
            columns[i + 1] = items.get(i).vehicleName;
        }

        List<String> names = new ArrayList<>();
        if (!sameRoute) {
            names.add("Route");
        }
        names.addAll(List.of("Type", "Seating capacity", "Fare per seat", "Seats left", "Date",
                "Departure", "Duration", "Amenities", "Status"));
        Object[][] rows = new Object[names.size()][columns.length];
        for (int r = 0; r < names.size(); r++) {
            rows[r][0] = names.get(r);
        }
        int off = sameRoute ? 0 : 1;
        for (int i = 0; i < items.size(); i++) {
            CompareItem c = items.get(i);
            int col = i + 1;
            if (!sameRoute) rows[0][col] = c.origin + ARROW + c.destination;
            rows[off][col] = c.type;
            rows[off + 1][col] = c.capacity;
            rows[off + 2][col] = String.format("Rs %,d", c.fare);
            rows[off + 3][col] = c.seatsLeft;
            rows[off + 4][col] = c.tripDate.format(DATE);
            rows[off + 5][col] = c.departure.format(TIME);
            rows[off + 6][col] = formatDuration(c.durationMin);
            rows[off + 7][col] = c.amenities == null || c.amenities.isEmpty() ? "-" : c.amenities;
            rows[off + 8][col] = capitalize(c.status);
        }

        panel.getVehicleTable().setModel(new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        panel.getBestValueLabel().setText(bestValueText(items));
    }

    private String bestValueText(List<CompareItem> items) {
        CompareItem cheapest = items.get(0);
        CompareItem roomiest = items.get(0);
        for (CompareItem c : items) {
            if (c.fare < cheapest.fare) cheapest = c;
            if (c.seatsLeft > roomiest.seatsLeft) roomiest = c;
        }

        String text = "Best value: " + cheapest.vehicleName + " has the lowest fare.";
        if (items.size() > 1) {
            text += " " + roomiest.vehicleName + " has the most seats left.";
        }
        return text;
    }

    private void book() {
        if (currentItems.isEmpty()) {
            info("No vehicle is available to book.");
            return;
        }
        if (currentItems.size() == 1) {
            onBook.accept(currentItems.get(0).tripId);
            return;
        }
        CompareBookPanel bookPanel = new CompareBookPanel();
        for (CompareItem item : currentItems) {
            bookPanel.getVehicleCombo().addItem(item.vehicleName + " - " + item.origin + " → " + item.destination);
        }
        JDialog dialog = new JDialog((Window) null, "Choose vehicle", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(bookPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        bookPanel.getConfirmButton().addActionListener(e -> {
            int index = bookPanel.getVehicleCombo().getSelectedIndex();
            if (index >= 0) {
                dialog.dispose();
                onBook.accept(currentItems.get(index).tripId);
            }
        });
        dialog.setVisible(true);
    }

    private static String formatDuration(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        List<String> parts = new ArrayList<>();
        if (h > 0) parts.add(h + "h");
        if (m > 0 || h == 0) parts.add(m + "m");
        return String.join(" ", parts);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(panel, message, "Vehicles", JOptionPane.INFORMATION_MESSAGE);
    }
}
