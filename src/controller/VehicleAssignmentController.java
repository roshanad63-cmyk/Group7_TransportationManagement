package controller;

import dao.TripAssignmentDao;
import dao.TripAssignmentDao.Choices;
import dao.TripAssignmentDao.Option;
import dao.VehicleAssignmentDao;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.TripAssignment;
import model.VehicleInfo;
import view.VehicleAssignment;

/** Makes the Vehicle Availability page work. */
public class VehicleAssignmentController {

    private static final String PLACEHOLDER = "Search by names";
    private static final int STATUS_COLUMN = 5;
    private static final DateTimeFormatter TRIP_TIME =
            DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH);

    private final VehicleAssignment view;
    private final VehicleAssignmentDao dao = new VehicleAssignmentDao();
    private final TripAssignmentDao trips = new TripAssignmentDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Vehicle", "Plate", "Type", "Capacity", "Assigned Trip", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private List<VehicleInfo> vehicles = new ArrayList<>();
    private List<TripAssignment> allTrips = new ArrayList<>();
    private final List<Row> shown = new ArrayList<>();
    private boolean filling;

    /** One table row: a vehicle and one upcoming trip it is assigned to (null = none). */
    private record Row(VehicleInfo vehicle, TripAssignment trip) {
    }

    public VehicleAssignmentController(VehicleAssignment view) {
        this.view = view;
        setUpTable();
        setUpFilters();
        setUpButtons();
        setUpSidebar();
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                view.getTable().requestFocusInWindow();
                reload();
            }
        });
        showRows();
    }

    private void setUpTable() {
        JTable table = view.getTable();
        table.setModel(model);
        table.setRowHeight(32);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {120, 100, 60, 60, 470, 80};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (row < 0 || !javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                if (table.convertColumnIndexToModel(column) == STATUS_COLUMN) {
                    changeStatus(shown.get(row).vehicle());
                } else if (e.getClickCount() == 2) {
                    editAssignment();
                }
            }
        });
        table.setToolTipText("Click a Status cell to change availability; double-click a row to edit");
    }

    private void setUpFilters() {
        view.getTypeCombo().setModel(new DefaultComboBoxModel<>(new String[]{"All types"}));
        view.getStatusCombo().setModel(new DefaultComboBoxModel<>(
                new String[]{"Any status", "Available", "Unavailable"}));
        view.getTypeCombo().addActionListener(e -> showRows());
        view.getStatusCombo().addActionListener(e -> showRows());

        view.getSearchField().addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (view.getSearchField().getText().equals(PLACEHOLDER)) {
                    view.getSearchField().setText("");
                    view.getSearchField().setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (view.getSearchField().getText().isBlank()) {
                    view.getSearchField().setForeground(new Color(102, 102, 102));
                    view.getSearchField().setText(PLACEHOLDER);
                }
            }
        });
        view.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { showRows(); }
            @Override
            public void removeUpdate(DocumentEvent e) { showRows(); }
            @Override
            public void changedUpdate(DocumentEvent e) { showRows(); }
        });
    }

    private void setUpButtons() {
        String[] names = {"Add", "Edit", "Delete", "Reset"};
        Runnable[] actions = {this::addAssignment, this::editAssignment,
            this::deleteAssignment, this::resetFilters};
        for (int i = 0; i < names.length; i++) {
            JButton button = new JButton(names[i]);
            Runnable action = actions[i];
            button.addActionListener(e -> action.run());
            view.addActionButton(button, 555 + i * 97);
        }
    }

    private void reload() {
        try {
            vehicles = dao.loadForAssignment();
            allTrips = trips.findAll();
            fillTypes();
            showRows();
        } catch (SQLException ex) {
            vehicles = new ArrayList<>();
            allTrips = new ArrayList<>();
            showRows();
            view.getAvailableLabel().setText("- Available");
            view.getUnavailableLabel().setText("- Unavailable");
            view.getSummaryLabel().setText("Could not load vehicles");
            error("Could not load vehicle assignments.\n" + ex.getMessage());
        }
    }

    /** Lists the types that exist in the database, keeping the current choice. */
    private void fillTypes() {
        Object selected = view.getTypeCombo().getSelectedItem();
        java.util.Set<String> types = new java.util.TreeSet<>();
        vehicles.forEach(v -> types.add(String.valueOf(v.type)));
        filling = true;
        view.getTypeCombo().removeAllItems();
        view.getTypeCombo().addItem("All types");
        types.forEach(view.getTypeCombo()::addItem);
        view.getTypeCombo().setSelectedItem(selected);
        filling = false;
    }

    private void showRows() {
        if (filling) {
            return;
        }
        String text = view.getSearchField().getText();
        String keyword = text.equals(PLACEHOLDER) ? "" : text.trim().toLowerCase(Locale.ROOT);
        Object type = view.getTypeCombo().getSelectedItem();
        Object status = view.getStatusCombo().getSelectedItem();

        shown.clear();
        model.setRowCount(0);
        int available = 0;
        java.util.Set<Integer> listed = new java.util.HashSet<>();
        for (VehicleInfo v : vehicles) {
            boolean free = isAvailable(v);
            if (free) {
                available++;
            }
            String statusLabel = free ? "Available" : "Unavailable";
            if ((!"All types".equals(type) && !String.valueOf(v.type).equals(type))
                    || (!"Any status".equals(status) && !statusLabel.equals(status))) {
                continue;
            }
            List<TripAssignment> mine = tripsOf(v);
            if (mine.isEmpty()) {
                mine.add(null);
            }
            for (TripAssignment t : mine) {
                String trip = t == null ? "None" : describe(t) + ", " + driverText(t);
                String searched = v.name + " " + v.plate + " " + v.type + " " + trip;
                if (!searched.toLowerCase(Locale.ROOT).contains(keyword)) {
                    continue;
                }
                shown.add(new Row(v, t));
                listed.add(v.id);
                model.addRow(new Object[]{v.name, v.plate, v.type, v.capacity, trip, statusLabel});
            }
        }
        view.getAvailableLabel().setText(available + " Available");
        view.getUnavailableLabel().setText((vehicles.size() - available) + " Unavailable");
        view.getSummaryLabel().setText("Showing " + listed.size() + " of " + vehicles.size() + " vehicles");
    }

    private List<TripAssignment> tripsOf(VehicleInfo v) {
        List<TripAssignment> list = new ArrayList<>();
        for (TripAssignment t : allTrips) {
            if (t.vehicleId == v.id && t.editable()) {
                list.add(t);
            }
        }
        return list;
    }

    private static String describe(TripAssignment t) {
        return t.code() + ", " + TRIP_TIME.format(t.departure) + ", " + t.route();
    }

    private static String driverText(TripAssignment t) {
        return t.driverId == 0 || t.driverDeclined() ? "no driver" : t.driverName;
    }

    private static boolean isAvailable(VehicleInfo v) {
        return "AVAILABLE".equalsIgnoreCase(v.status);
    }

    private void changeStatus(VehicleInfo v) {
        boolean makeUnavailable = isAvailable(v);
        String question = "Mark " + v.name + " (" + v.plate + ") as "
                + (makeUnavailable ? "Unavailable" : "Available") + "?";
        List<TripAssignment> mine = tripsOf(v);
        if (makeUnavailable && !mine.isEmpty()) {
            question += "\n\nIt is still assigned to " + mine.size() + " upcoming trip(s)."
                    + "\nThis does not remove it from any trip.";
        }
        if (JOptionPane.showConfirmDialog(view, question, "Change availability",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!dao.setStatus(v.id, makeUnavailable ? "UNAVAILABLE" : "AVAILABLE")) {
                error("This vehicle no longer exists.");
            }
            reload();
        } catch (SQLException ex) {
            error("Could not change the status.\n" + ex.getMessage());
        }
    }

    private void resetFilters() {
        view.getTypeCombo().setSelectedIndex(0);
        view.getStatusCombo().setSelectedIndex(0);
        view.getSearchField().setForeground(new Color(102, 102, 102));
        view.getSearchField().setText(PLACEHOLDER);
        view.getTable().requestFocusInWindow();
        reload();
    }

    private Row selectedRow() {
        int row = view.getTable().getSelectedRow();
        return row < 0 ? null : shown.get(view.getTable().convertRowIndexToModel(row));
    }

    private void addAssignment() {
        Row row = selectedRow();
        List<TripAssignment> open = new ArrayList<>();
        for (TripAssignment t : allTrips) {
            if (t.editable() && t.vehicleId == 0) {
                open.add(t);
            }
        }
        if (open.isEmpty()) {
            message("Every upcoming trip already has a vehicle. Use Edit to change one.");
            return;
        }
        openForm("Add vehicle assignment", open, row == null ? 0 : row.vehicle().id);
    }

    private void editAssignment() {
        Row row = selectedRow();
        if (row == null || row.trip() == null) {
            message("Select a row that has a trip. To assign a vehicle to a trip, use Add.");
            return;
        }
        openForm("Edit vehicle assignment", List.of(row.trip()), row.vehicle().id);
    }

    private void deleteAssignment() {
        Row row = selectedRow();
        if (row == null || row.trip() == null) {
            message("Select the assignment you want to delete.");
            return;
        }
        if (row.trip().booked > 0) {
            warn("This trip has " + row.trip().booked + " active booking(s), so it cannot be left "
                    + "without a vehicle.\nUse Edit to swap in another vehicle.");
            return;
        }
        if (JOptionPane.showConfirmDialog(view, "Remove " + row.vehicle().name + " from this trip?\n"
                + describe(row.trip()) + "\n\nThe trip and its crew are kept.", "Delete assignment",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean removed = dao.removeFromTrip(row.trip().tripId, row.vehicle().id);
            reload();
            if (removed) {
                message("Assignment deleted.");
            } else {
                error("Nothing was deleted: the trip has changed, departed or now has bookings.");
            }
        } catch (SQLException ex) {
            error("Could not delete the assignment.\n" + ex.getMessage());
        }
    }

    /**
     * The Add and Edit form. A trip is saved with a vehicle and a driver
     * together, the same rule as on Trip Assignment.
     */
    private void openForm(String title, List<TripAssignment> offered, int preferredVehicle) {
        JComboBox<String> trip = new JComboBox<>();
        JComboBox<Option> vehicle = new JComboBox<>();
        JComboBox<Option> driver = new JComboBox<>();

        trip.addActionListener(e -> {
            vehicle.removeAllItems();
            driver.removeAllItems();
            TripAssignment t = offered.get(trip.getSelectedIndex());
            try {
                Choices choices = trips.findChoices(t.tripId);
                choices.vehicles().forEach(vehicle::addItem);
                choices.drivers().forEach(driver::addItem);
                // Never preselect something the user did not pick or the trip does not have.
                vehicle.setSelectedIndex(-1);
                driver.setSelectedIndex(-1);
                select(vehicle, preferredVehicle);
                select(driver, t.driverDeclined() ? 0 : t.driverId);
            } catch (SQLException ex) {
                error("Could not load the choices.\n" + ex.getMessage());
            }
        });
        offered.forEach(t -> trip.addItem(describe(t)));
        trip.setEnabled(offered.size() > 1);

        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        Object[] fields = {"Trip", trip, "Vehicle", vehicle, "Driver", driver};
        for (Object field : fields) {
            form.add(field instanceof String label ? new JLabel(label) : (JComponent) field);
        }

        while (JOptionPane.showConfirmDialog(view, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            Option bus = (Option) vehicle.getSelectedItem();
            Option who = (Option) driver.getSelectedItem();
            if (bus == null || who == null) {
                warn("Choose a vehicle and a driver. An empty list means nothing is free for this trip.");
                continue;
            }
            TripAssignment t = offered.get(trip.getSelectedIndex());
            try {
                trips.save(t, bus.id(), who.id(), t.helperDeclined() ? 0 : t.helperId);
                reload();
                message("Assignment saved.");
                return;
            } catch (SQLException ex) {
                error("Could not save the assignment.\n" + ex.getMessage());
                reload();
                return;
            }
        }
    }

    private static void select(JComboBox<Option> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id() == id) {
                combo.setSelectedIndex(i);
            }
        }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(view, text);
    }

    private void warn(String text) {
        JOptionPane.showMessageDialog(view, text, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    private void setUpSidebar() {
        view.getNotificationLabel().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        view.getNotificationLabel().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                open("Notifications");
            }
        });
        for (String name : new String[]{"Dashboard", "Bookings", "Trip Assignment", "Vehicle Availability",
            "Driver Availability", "Users", "Reports", "Manage Profile", "Settings", "Logout"}) {
            MouseAdapter click = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    open(name);
                }
            };
            for (JComponent part : view.getSidebarItem(name)) {
                part.addMouseListener(click);
                part.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    private void open(String name) {
        switch (name) {
            case "Vehicle Availability" -> reload();
            case "Trip Assignment" -> show(new view.ManageTripAssignment());
            case "Driver Availability" -> show(new view.ManageDriverAssignment());
            case "Users" -> show(new view.ManageStaff());
            case "Logout" -> {
                if (JOptionPane.showConfirmDialog(view, "Do you want to log out?", "Logout",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    view.dispose();
                }
            }
            default -> JOptionPane.showMessageDialog(view, name + " is coming soon.");
        }
    }

    private void show(javax.swing.JFrame next) {
        next.setLocation(view.getLocation());
        next.setVisible(true);
        view.dispose();
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(view, message, "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
