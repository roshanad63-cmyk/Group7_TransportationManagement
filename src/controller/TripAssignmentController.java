package controller;

import dao.StaffDao;
import dao.TripAssignmentDao;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.StaffMember;
import model.TripAssignment;
import view.CrewFormDialog;
import view.ManageDriversandHelpers;
import view.ManageTripAssignment;
import view.TripAssignmentDialog;
import view.VehicleAssignment;

/** Controls the Trip Assignment page. */
public class TripAssignmentController {

    private static final String[] COLUMNS
            = {"Trip", "Route", "Date and Time", "Vehicle", "Driver", "Helper", "Status"};
    private static final String HINT = "Search trips";
    private static final Color GRAY = new Color(102, 102, 102);
    private static final DateTimeFormatter WHEN
            = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH);

    private final ManageTripAssignment view;
    private final TripAssignmentDao dao;

    private final JButton assignButton = CrewFormDialog.button("Assign Trip", true);
    private final JButton editButton = CrewFormDialog.button("Edit Assignment", false);
    private final JButton cancelButton = CrewFormDialog.button("Cancel Assignment", false);
    private final JComboBox<String> driverFilter = new JComboBox<>();
    private final JComboBox<String> vehicleFilter = new JComboBox<>();

    /** Filter label to id, for the route, driver and vehicle lists. */
    private final Map<String, Integer> routes = new LinkedHashMap<>();
    private final Map<String, Integer> drivers = new LinkedHashMap<>();
    private final Map<String, Integer> vehicles = new LinkedHashMap<>();

    private List<TripAssignment> all = new ArrayList<>();
    private List<TripAssignment> shown = new ArrayList<>();
    private boolean updatingFilters;
    private boolean busy;

    public TripAssignmentController(ManageTripAssignment view) {
        this(view, new TripAssignmentDao());
    }

    public TripAssignmentController(ManageTripAssignment view, TripAssignmentDao dao) {
        this.view = view;
        this.dao = dao;
        setUpTable();
        setUpSearchAndFilters();
        setUpButtons();
        setUpSidebar();
        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                assignButton.requestFocusInWindow(); // keeps the search hint visible
                reload(0);
            }
        });
    }

    // ------------------------------------------------------------- set up

    private void setUpTable() {
        JTable table = view.getTable();
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        showRows(0);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (e.getClickCount() == 2 && row >= 0 && row == table.getSelectedRow() && !busy) {
                    TripAssignment a = shown.get(row);
                    if (a.editable()) {
                        openDialog(a.hasCrew() ? "Edit Assignment" : "Assign Trip", List.of(a), a.tripId);
                    }
                }
            }
        });
    }

    private void setUpSearchAndFilters() {
        JTextField search = view.getSearchField();
        search.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (hintShowing()) {
                    search.setForeground(Color.BLACK);
                    search.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (search.getText().isEmpty()) {
                    search.setForeground(GRAY);
                    search.setText(HINT);
                }
            }
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filter(); }

            @Override
            public void removeUpdate(DocumentEvent e) { filter(); }

            @Override
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        JComponent parent = (JComponent) view.getRouteCombo().getParent();
        parent.add(driverFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(616, 154, 156, 42));
        parent.add(vehicleFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(779, 154, 156, 42));
        fillFilters();
        for (JComboBox<String> box : List.of(view.getRouteCombo(), view.getStatusCombo(),
                driverFilter, vehicleFilter)) {
            box.addActionListener(e -> filter());
        }
    }

    private void setUpButtons() {
        JComponent parent = (JComponent) view.getRouteCombo().getParent();
        parent.add(assignButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(465, 646, 130, 34));
        parent.add(editButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(605, 646, 155, 34));
        parent.add(cancelButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 646, 165, 34));
        assignButton.addActionListener(e -> assign());
        editButton.addActionListener(e -> edit());
        cancelButton.addActionListener(e -> cancelAssignment());
        for (JComponent c : view.getAddCrewButton()) {
            onClick(c, this::addCrew);
        }
        updateButtons();
    }

    private void setUpSidebar() {
        for (String name : new String[]{"Dashboard", "Bookings", "Users", "Reports",
            "Manage Profile", "Settings"}) {
            link(name, () -> notConnected(name));
        }
        link("Trip Assignment", () -> reload(selectedId()));
        link("Vehicle Availability", () -> open(new VehicleAssignment()));
        link("Drivers & Helpers", () -> open(new ManageDriversandHelpers()));
        link("Logout", () -> {
            if (JOptionPane.showConfirmDialog(view, "Do you want to log out?", "Logout",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                view.dispose();
            }
        });
        onClick(view.getNotificationLabel(), () -> notConnected("Notifications"));
    }

    private void link(String name, Runnable action) {
        for (JComponent c : view.getSidebarItem(name)) {
            onClick(c, action);
        }
    }

    private void onClick(JComponent c, Runnable action) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1 && c.contains(e.getPoint()) && !busy) {
                    action.run();
                }
            }
        });
    }

    /** Shows another page and comes back here, refreshed, when it is closed. */
    private void open(JFrame next) {
        next.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        next.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                view.setVisible(true);
                reload(selectedId());
            }
        });
        next.setLocation(view.getLocation());
        next.setVisible(true);
        view.setVisible(false);
    }

    private void notConnected(String name) {
        JOptionPane.showMessageDialog(view, "The " + name + " page is not connected to this screen yet.",
                name, JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------- data

    private void reload(int selectId) {
        run(dao::findAll, list -> {
            all = list;
            fillFilters();
            showRows(selectId);
        }, error -> {
            all = new ArrayList<>();
            fillFilters();
            showRows(0);
            view.getSummaryLabel().setText("Trips could not be loaded. Click Trip Assignment to retry.");
            showError(error);
        });
    }

    private void fillFilters() {
        updatingFilters = true;
        fill(view.getRouteCombo(), "All routes", routes, a -> a.routeId, TripAssignment::route);
        fill(driverFilter, "All drivers", drivers, a -> a.driverId, a -> a.driverName);
        fill(vehicleFilter, "All vehicles", vehicles, a -> a.vehicleId,
                a -> a.vehicleName + " (" + a.plate + ")");

        List<String> statuses = new ArrayList<>(List.of("Any status", TripAssignment.UNASSIGNED,
                TripAssignment.NEEDS_DRIVER, TripAssignment.NEEDS_HELPER, TripAssignment.DECLINED,
                TripAssignment.AWAITING, TripAssignment.CONFIRMED, TripAssignment.DEPARTED));
        for (TripAssignment a : all) {
            if (!statuses.contains(a.status())) {
                statuses.add(a.status());
            }
        }
        select(view.getStatusCombo(), statuses);
        updatingFilters = false;
    }

    private void fill(JComboBox<String> box, String everything, Map<String, Integer> ids,
            ToIntFunction<TripAssignment> id, java.util.function.Function<TripAssignment, String> label) {
        Map<String, Integer> found = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (TripAssignment a : all) {
            int key = id.applyAsInt(a);
            if (key != 0 && !found.containsValue(key)) {
                String text = label.apply(a);
                found.put(found.containsKey(text) ? text + " #" + key : text, key);
            }
        }
        ids.clear();
        ids.putAll(found);
        List<String> items = new ArrayList<>(List.of(everything));
        items.addAll(ids.keySet());
        select(box, items);
    }

    /** Replaces the items and keeps the current choice if it is still there. */
    private static void select(JComboBox<String> box, List<String> items) {
        Object before = box.getSelectedItem();
        box.setModel(new DefaultComboBoxModel<>(items.toArray(String[]::new)));
        if (items.contains(before)) {
            box.setSelectedItem(before);
        }
    }

    private boolean hintShowing() {
        JTextField search = view.getSearchField();
        return GRAY.equals(search.getForeground()) && HINT.equals(search.getText());
    }

    private void filter() {
        if (!updatingFilters) {
            showRows(selectedId());
        }
    }

    private Predicate<TripAssignment> matcher() {
        String text = hintShowing() ? "" : view.getSearchField().getText().trim().toLowerCase(Locale.ROOT);
        Integer route = routes.get((String) view.getRouteCombo().getSelectedItem());
        Integer driver = drivers.get((String) driverFilter.getSelectedItem());
        Integer vehicle = vehicles.get((String) vehicleFilter.getSelectedItem());
        String status = view.getStatusCombo().getSelectedIndex() > 0
                ? (String) view.getStatusCombo().getSelectedItem() : null;
        // "T-12" or "12" means exactly trip 12, not every row that contains 12.
        boolean tripCode = text.matches("t-?\\d+|\\d{1,3}");
        return a -> (route == null || a.routeId == route)
                && (driver == null || a.driverId == driver)
                && (vehicle == null || a.vehicleId == vehicle)
                && (status == null || status.equals(a.status()))
                && (text.isEmpty()
                || (tripCode ? String.valueOf(a.tripId).equals(text.replaceAll("\\D", ""))
                        : String.join("\n", a.code(), a.route(), a.origin + " to " + a.destination,
                                nullToEmpty(a.vehicleName), nullToEmpty(a.plate),
                                nullToEmpty(a.driverName), nullToEmpty(a.helperName),
                                a.status(), a.departure.format(WHEN))
                                .toLowerCase(Locale.ROOT).contains(text)));
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private void showRows(int selectId) {
        shown = all.stream().filter(matcher()).toList();
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (TripAssignment a : shown) {
            model.addRow(new Object[]{a.code(), a.route(), a.departure.format(WHEN),
                a.vehicleId == 0 ? "—" : a.vehicleName + " (" + a.plate + ")",
                person(a.driverName, a.driverDeclined()), person(a.helperName, a.helperDeclined()),
                a.status()});
        }
        JTable table = view.getTable();
        table.setModel(model);
        int[] widths = {45, 140, 140, 180, 140, 140, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).tripId == selectId) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
            }
        }
        view.getSummaryLabel().setText(all.isEmpty() ? "No trips found."
                : shown.isEmpty() ? "No trips match your search or filters."
                : "Showing " + shown.size() + " of " + all.size() + " trips");
        updateButtons();
    }

    private static String person(String name, boolean declined) {
        return name == null ? "—" : declined ? name + " (declined)" : name;
    }

    private TripAssignment selected() {
        int row = view.getTable().getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private int selectedId() {
        TripAssignment a = selected();
        return a == null ? 0 : a.tripId;
    }

    private void updateButtons() {
        TripAssignment a = selected();
        assignButton.setEnabled(!busy);
        editButton.setEnabled(!busy);
        cancelButton.setEnabled(!busy);
        editButton.setToolTipText(a == null ? "Select a trip first" : null);
        cancelButton.setToolTipText(a == null ? "Select a trip first" : null);
    }

    // ------------------------------------------------------------- actions

    private void assign() {
        List<TripAssignment> open = all.stream().filter(TripAssignment::needsCrew).toList();
        TripAssignment a = selected();
        if (open.isEmpty()) {
            info("There are no upcoming trips waiting for a driver or helper.");
        } else if (a != null && !a.needsCrew()) {
            info(a.editable() ? a.code() + " is already assigned. Use Edit Assignment to change it."
                    : a.code() + " has departed or is not scheduled, so it cannot be assigned.");
        } else {
            openDialog("Assign Trip", open, a == null ? 0 : a.tripId);
        }
    }

    /** The selected trip if it has an assignment that may still be changed. */
    private TripAssignment selectedAssignment() {
        TripAssignment a = selected();
        if (a == null) {
            info("Select a trip in the table first.");
        } else if (!a.editable()) {
            info(a.code() + " has departed or is not scheduled, so it cannot be changed.");
        } else if (!a.hasCrew()) {
            info(a.code() + " has no driver or helper yet. Use Assign Trip.");
        } else {
            return a;
        }
        return null;
    }

    private void edit() {
        TripAssignment a = selectedAssignment();
        if (a != null) {
            openDialog("Edit Assignment", List.of(a), a.tripId);
        }
    }

    private void cancelAssignment() {
        TripAssignment a = selectedAssignment();
        if (a == null || JOptionPane.showConfirmDialog(view,
                "Remove the driver and helper from " + a.code() + " (" + a.route() + ", "
                + a.departure.format(WHEN) + ")?\nThe trip, its vehicle and its bookings are kept.",
                "Cancel assignment", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.YES_OPTION) {
            return;
        }
        run(() -> {
            dao.cancel(a);
            return null;
        }, done -> {
            info("The assignment for " + a.code() + " was cancelled.");
            reload(a.tripId);
        }, error -> {
            showError(error);
            reload(a.tripId);
        });
    }

    private void openDialog(String title, List<TripAssignment> trips, int tripId) {
        TripAssignmentDialog dialog = new TripAssignmentDialog(view, title, trips);
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).tripId == tripId) {
                dialog.getTripBox().setSelectedIndex(i);
            }
        }
        dialog.getTripBox().addActionListener(e -> loadChoices(dialog));
        dialog.getSaveButton().addActionListener(e -> save(dialog));
        loadChoices(dialog);
        dialog.setVisible(true); // returns when the dialog is closed
    }

    private void loadChoices(TripAssignmentDialog dialog) {
        TripAssignment trip = dialog.selectedTrip();
        dialog.showLoading();
        background(() -> dao.findChoices(trip.tripId), choices -> {
            if (dialog.selectedTrip() == trip) { // ignore a slow reply for another trip
                dialog.showChoices(choices);
            }
        }, dialog::showError);
    }

    private void save(TripAssignmentDialog dialog) {
        TripAssignment trip = dialog.selectedTrip();
        int vehicle = dialog.vehicleId();
        int driver = dialog.driverId();
        int helper = dialog.helperId();
        if (vehicle == 0 || driver == 0) {
            dialog.showError(vehicle == 0 ? "Select a vehicle." : "Select a driver.");
            return;
        }
        if (vehicle == trip.vehicleId && driver == trip.driverId && helper == trip.helperId
                && !trip.driverDeclined() && !trip.helperDeclined()) {
            dialog.showError("Nothing has been changed.");
            return;
        }
        dialog.getSaveButton().setEnabled(false);
        dialog.getTripBox().setEnabled(false);
        background(() -> {
            dao.save(trip, vehicle, driver, helper);
            return null;
        }, done -> {
            dialog.dispose();
            info("Assignment for " + trip.code() + " saved.");
            reload(trip.tripId);
        }, error -> {
            dialog.getSaveButton().setEnabled(true);
            dialog.getTripBox().setEnabled(true);
            dialog.showError(error);
            reload(trip.tripId);
        });
    }

    // ------------------------------------------------ add driver or helper

    private void addCrew() {
        StaffDao staff = new StaffDao();
        CrewFormDialog dialog = new CrewFormDialog(view, null, (m, password) -> {
            boolean driver = "DRIVER".equals(m.getRole());
            for (String problem : new String[]{StaffValidator.validateName(m.getFullName()),
                StaffValidator.validateEmail(m.getEmail()),
                StaffValidator.validatePhone(m.getPhone()),
                StaffValidator.validateAddress(m.getAddress()),
                driver ? StaffValidator.validateLicence(m.getLicenceNumber()) : null,
                StaffValidator.validatePassword(password)}) {
                if (problem != null) {
                    return problem;
                }
            }
            clean(m, driver);
            try {
                if (staff.emailExists(m.getEmail(), 0)) {
                    return "An account with this email already exists.";
                }
                staff.insertCrew(m, password);
                return null;
            } catch (SQLException ex) {
                return StaffDao.isDuplicate(ex) ? "An account with this email already exists."
                        : "Could not save to the database: " + ex.getMessage();
            }
        });
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            info("Added successfully.");
        }
    }

    private static void clean(StaffMember m, boolean driver) {
        m.setFullName(m.getFullName().trim().replaceAll("\\s+", " "));
        m.setEmail(StaffValidator.cleanEmail(m.getEmail()));
        m.setPhone(StaffValidator.cleanPhone(m.getPhone()));
        m.setAddress(m.getAddress().trim());
        m.setLicenceNumber(driver ? m.getLicenceNumber().trim().toUpperCase() : null);
    }

    // ------------------------------------------------------------- helpers

    /** A page-level database task: buttons stay off until it finishes. */
    private <T> void run(Callable<T> task, Consumer<T> success, Consumer<String> failure) {
        setBusy(true);
        background(task, result -> {
            setBusy(false);
            success.accept(result);
        }, error -> {
            setBusy(false);
            failure.accept(error);
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        view.setCursor(Cursor.getPredefinedCursor(value ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        updateButtons();
    }

    /** Runs database work off the screen thread so the window never freezes. */
    private static <T> void background(Callable<T> task, Consumer<T> success, Consumer<String> failure) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                T result;
                try {
                    result = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (ExecutionException e) {
                    e.getCause().printStackTrace();
                    failure.accept(e.getCause().getMessage());
                    return;
                }
                success.accept(result);
            }
        }.execute();
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(view, message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
