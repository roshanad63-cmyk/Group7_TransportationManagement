package controller;

import dao.DriverAssignmentDao;
import dao.DriverAssignmentDao.Crew;
import dao.TripAssignmentDao;
import dao.TripAssignmentDao.Choices;
import dao.TripAssignmentDao.Option;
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
import view.ManageDriverAssignment;

/** Makes the Driver Availability page work. */
public class DriverAssignmentController {

    private static final String PLACEHOLDER = "Search by names";
    private static final int TRIP_COLUMN = 3;
    private static final int STATUS_COLUMN = 4;
    private static final DateTimeFormatter TRIP_TIME =
            DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH);

    private final ManageDriverAssignment view;
    private final DriverAssignmentDao dao = new DriverAssignmentDao();
    private final TripAssignmentDao trips = new TripAssignmentDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Name", "Role", "Phone", "Next Trip", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private List<Crew> everyone = new ArrayList<>();
    private List<TripAssignment> allTrips = new ArrayList<>();
    private final List<Row> shown = new ArrayList<>();

    /** One table row: a person and one upcoming trip they are on (null = none). */
    private record Row(Crew crew, TripAssignment trip) {
    }

    public DriverAssignmentController(ManageDriverAssignment view) {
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
        int[] widths = {140, 60, 90, 500, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (javax.swing.SwingUtilities.isLeftMouseButton(e) && row >= 0
                        && table.convertColumnIndexToModel(column) == STATUS_COLUMN) {
                    changeStatus(shown.get(row).crew());
                } else if (e.getClickCount() == 2 && row >= 0) {
                    editAssignment();
                }
            }
        });
        table.setToolTipText("Click a Status cell to change availability; double-click a row to edit");
    }

    private void setUpFilters() {
        view.getRoleCombo().setModel(new DefaultComboBoxModel<>(
                new String[]{"All roles", "Driver", "Helper"}));
        view.getStatusCombo().setModel(new DefaultComboBoxModel<>(
                new String[]{"Any status", "Available", "Unavailable"}));
        view.getRoleCombo().addActionListener(e -> showRows());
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

    private void reload() {
        try {
            everyone = dao.findAll();
            allTrips = trips.findAll();
            showRows();
        } catch (SQLException ex) {
            everyone = new ArrayList<>();
            allTrips = new ArrayList<>();
            showRows();
            view.getAvailableLabel().setText("- Available");
            view.getUnavailableLabel().setText("- Unavailable");
            view.getSummaryLabel().setText("Could not load people");
            error("Could not load drivers and helpers.\n" + ex.getMessage());
        }
    }

    /** Applies search and filters, then refreshes the table and the counts. */
    private void showRows() {
        String text = view.getSearchField().getText();
        String keyword = text.equals(PLACEHOLDER) ? "" : text.trim().toLowerCase(Locale.ROOT);
        String role = (String) view.getRoleCombo().getSelectedItem();
        String status = (String) view.getStatusCombo().getSelectedItem();

        shown.clear();
        model.setRowCount(0);
        int available = 0;
        java.util.Set<Integer> listed = new java.util.HashSet<>();
        for (Crew person : everyone) {
            boolean free = isAvailable(person);
            if (free) {
                available++;
            }
            String roleLabel = isDriver(person) ? "Driver" : "Helper";
            String statusLabel = free ? "Available" : "Unavailable";
            if ((!"All roles".equals(role) && !roleLabel.equals(role))
                    || (!"Any status".equals(status) && !statusLabel.equals(status))) {
                continue;
            }
            List<TripAssignment> mine = tripsOf(person);
            if (mine.isEmpty()) {
                mine.add(null);
            }
            for (TripAssignment t : mine) {
                String trip = t == null ? "None" : describe(t);
                if (!(person.name() + " " + trip).toLowerCase(Locale.ROOT).contains(keyword)) {
                    continue;
                }
                shown.add(new Row(person, t));
                listed.add(person.id());
                model.addRow(new Object[]{person.name(), roleLabel,
                    person.phone() == null ? "" : person.phone(), trip, statusLabel});
            }
        }
        view.getAvailableLabel().setText(available + " Available");
        view.getUnavailableLabel().setText((everyone.size() - available) + " Unavailable");
        view.getSummaryLabel().setText("Showing " + listed.size() + " of " + everyone.size() + " people");
    }

    /** Upcoming trips this person is on and has not rejected. */
    private List<TripAssignment> tripsOf(Crew person) {
        List<TripAssignment> list = new ArrayList<>();
        for (TripAssignment t : allTrips) {
            boolean on = isDriver(person)
                    ? t.driverId == person.id() && !t.driverDeclined()
                    : t.helperId == person.id() && !t.helperDeclined();
            if (on && t.editable()) {
                list.add(t);
            }
        }
        return list;
    }

    private static String describe(TripAssignment t) {
        String vehicle = t.vehicleId == 0 ? "no vehicle" : t.vehicleName + " (" + t.plate + ")";
        return t.code() + ", " + TRIP_TIME.format(t.departure) + ", " + t.route() + ", " + vehicle;
    }

    private static boolean isDriver(Crew person) {
        return "DRIVER".equalsIgnoreCase(person.role());
    }

    private static boolean isAvailable(Crew c) {
        return "AVAILABLE".equalsIgnoreCase(c.availability());
    }

    private void changeStatus(Crew c) {
        boolean makeUnavailable = isAvailable(c);
        String question = "Mark " + c.name() + " as " + (makeUnavailable ? "Unavailable" : "Available") + "?";
        List<TripAssignment> mine = tripsOf(c);
        if (makeUnavailable && !mine.isEmpty()) {
            question += "\n\nThey are still on " + mine.size() + " upcoming trip(s)."
                    + "\nThis does not remove them from any trip.";
        }
        if (JOptionPane.showConfirmDialog(view, question, "Change availability",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!dao.setAvailability(c.id(), makeUnavailable ? "UNAVAILABLE" : "AVAILABLE")) {
                error("This person is no longer an active driver or helper.");
            }
            reload();
        } catch (SQLException ex) {
            error("Could not change the status.\n" + ex.getMessage());
        }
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

    private void resetFilters() {
        view.getRoleCombo().setSelectedIndex(0);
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
        openForm(row == null ? null : row.crew(), null);
    }

    private void editAssignment() {
        Row row = selectedRow();
        if (row == null || row.trip() == null) {
            message("Select a row that has a trip. To give someone a trip, use Add.");
            return;
        }
        openForm(row.crew(), row.trip());
    }

    private void deleteAssignment() {
        Row row = selectedRow();
        if (row == null || row.trip() == null) {
            message("Select the assignment you want to delete.");
            return;
        }
        if (JOptionPane.showConfirmDialog(view, "Remove " + row.crew().name() + " from this trip?\n"
                + describe(row.trip()) + "\n\nThe trip and its bookings are kept.", "Delete assignment",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.removeFromTrip(row.trip().tripId, row.crew().id(), isDriver(row.crew()))) {
                reload();
                message("Assignment deleted.");
            } else {
                reload();
                error("Nothing was deleted: the trip has departed or the assignment has changed.");
            }
        } catch (SQLException ex) {
            error("Could not delete the assignment.\n" + ex.getMessage());
        }
    }

    /** True when this trip has a free place for a new driver or helper. */
    private static boolean canAdd(TripAssignment t, boolean driver) {
        if (!t.editable()) {
            return false;
        }
        if (driver) {
            return t.driverId == 0 || t.driverDeclined();
        }
        // A helper can only be saved on a trip that already has a driver.
        return t.driverId != 0 && !t.driverDeclined() && (t.helperId == 0 || t.helperDeclined());
    }

    /**
     * The Add form (editing == null) or the Edit form. It stays open until the
     * assignment is saved or the user cancels.
     */
    private void openForm(Crew person, TripAssignment editing) {
        JComboBox<String> role = new JComboBox<>(new String[]{"Driver", "Helper"});
        JComboBox<String> trip = new JComboBox<>();
        JComboBox<Option> crew = new JComboBox<>();
        JComboBox<Option> vehicle = new JComboBox<>();
        List<TripAssignment> offered = new ArrayList<>();
        if (person != null) {
            role.setSelectedItem(isDriver(person) ? "Driver" : "Helper");
        }
        role.setEnabled(editing == null);
        trip.setEnabled(editing == null);

        Runnable loadChoices = () -> {
            crew.removeAllItems();
            vehicle.removeAllItems();
            int index = trip.getSelectedIndex();
            if (index < 0) {
                return;
            }
            TripAssignment t = offered.get(index);
            try {
                Choices choices = trips.findChoices(t.tripId);
                boolean driver = role.getSelectedIndex() == 0;
                (driver ? choices.drivers() : choices.helpers()).forEach(crew::addItem);
                choices.vehicles().forEach(vehicle::addItem);
                select(crew, person == null ? 0 : person.id());
                select(vehicle, t.vehicleId);
            } catch (SQLException ex) {
                error("Could not load the choices.\n" + ex.getMessage());
            }
        };
        Runnable loadTrips = () -> {
            offered.clear();
            trip.removeAllItems();
            List<TripAssignment> found = new ArrayList<>();
            for (TripAssignment t : allTrips) {
                if (editing != null ? t.tripId == editing.tripId : canAdd(t, role.getSelectedIndex() == 0)) {
                    found.add(t);
                }
            }
            offered.addAll(found);
            // Filling an empty combo selects the first item, which loads its choices.
            found.forEach(t -> trip.addItem(describe(t)));
        };
        trip.addActionListener(e -> loadChoices.run());
        role.addActionListener(e -> loadTrips.run());
        loadTrips.run();

        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        Object[] fields = {"Role", role, "Trip", trip, "Driver / Helper", crew, "Vehicle", vehicle};
        for (Object field : fields) {
            form.add(field instanceof String text ? new JLabel(text) : (JComponent) field);
        }

        String title = editing == null ? "Add assignment" : "Edit assignment";
        while (JOptionPane.showConfirmDialog(view, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            int index = trip.getSelectedIndex();
            Option who = (Option) crew.getSelectedItem();
            Option bus = (Option) vehicle.getSelectedItem();
            if (index < 0 || who == null || bus == null) {
                error("Choose a trip, a person and a vehicle. An empty list means nothing is free for it.");
                continue;
            }
            TripAssignment t = offered.get(index);
            boolean driver = role.getSelectedIndex() == 0;
            try {
                if (driver) {
                    trips.save(t, bus.id(), who.id(), t.helperDeclined() ? 0 : t.helperId);
                } else {
                    trips.save(t, bus.id(), t.driverId, who.id());
                }
                reload();
                message("Assignment saved.");
                return;
            } catch (SQLException ex) {
                error("Could not save the assignment.\n" + ex.getMessage());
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
            case "Driver Availability" -> reload();
            case "Trip Assignment" -> show(new view.ManageTripAssignment());
            case "Vehicle Availability" -> show(new view.VehicleAssignment());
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
