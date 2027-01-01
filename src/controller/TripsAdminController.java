package controller;

import dao.AdminDao;
import dao.TripAdminDao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import model.RouteInfo;
import model.TripAdminInfo;
import model.VehicleInfo;
import view.TripFormPanel;
import view.TripsAdminPanel;

/** Admin: Trips and Schedules list plus the schedule / edit trip form. */
public class TripsAdminController {

    private static final String[] COLUMNS = {"Route", "Date", "Time", "Vehicle", "Driver", "Helper", "Booked", "Status", "", ""};
    private static final DateTimeFormatter TIME_IN = DateTimeFormatter.ofPattern("H:mm");

    private final TripAdminDao dao = new TripAdminDao();
    private final AdminDao adminDao = new AdminDao();
    private final TripsAdminPanel list;
    private final TripFormPanel form;
    private final Runnable showList;
    private final Consumer<String> showForm;
    private final AdminListSupport<TripAdminInfo> support;
    private final List<RouteInfo> routeChoices = new ArrayList<>();
    private final List<VehicleInfo> vehicleChoices = new ArrayList<>();
    private TripAdminInfo editing;

    public TripsAdminController(TripsAdminPanel list, TripFormPanel form, Runnable showList, Consumer<String> showForm) {
        this.list = list;
        this.form = form;
        this.showList = showList;
        this.showForm = showForm;
        support = new AdminListSupport<>(list.getListTable(), list.getSearchField(), list.getSummaryLabel(),
                list.getPageLabel(), list.getPrevButton(), list.getNextButton(), COLUMNS,
                t -> new Object[]{t.routeText, t.date.format(Fmt.DATE), t.time.format(Fmt.TIME), t.vehicleName,
                    blank(t.driverName), blank(t.helperName), t.booked + " / " + t.capacity, t.displayStatus(),
                    "SCHEDULED".equals(t.status) ? "Edit" : "", "SCHEDULED".equals(t.status) ? "Cancel" : ""},
                this::matches, this::openForm, this::cancel, list.getStatusCombo());
        list.getAddButton().addActionListener(e -> openForm(null));
        form.getCancelButton().addActionListener(e -> showList.run());
        form.getSaveButton().addActionListener(e -> save());
    }

    public void load() {
        support.setItems(dao.list());
    }

    public void openNew() {
        openForm(null);
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private boolean matches(TripAdminInfo t, String q) {
        String status = AdminListSupport.selected(list.getStatusCombo());
        if (!q.isEmpty() && !(t.routeText + " " + t.vehicleName).toLowerCase().contains(q)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(t.displayStatus());
    }

    // ---------- form ----------

    private void openForm(TripAdminInfo t) {
        if (t != null && !"SCHEDULED".equals(t.status)) return;
        editing = t;
        boolean isNew = t == null;

        routeChoices.clear();
        for (RouteInfo r : adminDao.listRoutes()) {
            if ("ACTIVE".equals(r.status) || (!isNew && r.id == t.routeId)) routeChoices.add(r);
        }
        vehicleChoices.clear();
        for (VehicleInfo v : adminDao.listVehicles()) {
            if ("AVAILABLE".equals(v.status) || (!isNew && v.id == t.vehicleId)) vehicleChoices.add(v);
        }
        form.getRouteCombo().removeAllItems();
        for (RouteInfo r : routeChoices) form.getRouteCombo().addItem(r.origin + " → " + r.destination);
        form.getVehicleCombo().removeAllItems();
        for (VehicleInfo v : vehicleChoices) form.getVehicleCombo().addItem(v.name + " (" + v.plate + ", " + v.capacity + " seats)");

        form.getSubtitleLabel().setText(isNew ? "Schedule a new trip." : "Edit " + t.routeText + ".");
        form.getSaveButton().setText(isNew ? "Save trip" : "Save changes");
        if (isNew) {
            form.getDateField().setText("");
            form.getTimeField().setText("");
            form.getStatusCombo().setSelectedItem("Scheduled");
        } else {
            selectById(form.getRouteCombo(), routeChoices.stream().map(r -> r.id).toList(), t.routeId);
            selectById(form.getVehicleCombo(), vehicleChoices.stream().map(v -> v.id).toList(), t.vehicleId);
            form.getDateField().setText(t.date.toString());
            form.getTimeField().setText(t.time.format(DateTimeFormatter.ofPattern("HH:mm")));
            form.getStatusCombo().setSelectedItem("Scheduled");
        }
        showForm.accept(isNew ? "Schedule Trip" : "Edit Trip");
    }

    private static void selectById(javax.swing.JComboBox<String> combo, List<Integer> ids, int id) {
        int i = ids.indexOf(id);
        if (i >= 0) combo.setSelectedIndex(i);
    }

    private void save() {
        int r = form.getRouteCombo().getSelectedIndex();
        int v = form.getVehicleCombo().getSelectedIndex();
        if (r < 0 || v < 0) {
            warn("There must be an active route and an available vehicle to schedule a trip.");
            return;
        }
        LocalDate date;
        LocalTime time;
        try {
            date = LocalDate.parse(form.getDateField().getText().trim());
        } catch (DateTimeParseException e) {
            warn("Date must look like 2026-12-24.");
            return;
        }
        try {
            time = LocalTime.parse(form.getTimeField().getText().trim(), TIME_IN);
        } catch (DateTimeParseException e) {
            warn("Time must look like 06:30 (24-hour).");
            return;
        }
        if (editing == null && !LocalDateTime.of(date, time).isAfter(LocalDateTime.now())) {
            warn("A new trip must be scheduled in the future.");
            return;
        }
        TripAdminInfo t = new TripAdminInfo();
        t.id = editing == null ? 0 : editing.id;
        t.routeId = routeChoices.get(r).id;
        t.vehicleId = vehicleChoices.get(v).id;
        t.date = date;
        t.time = time;
        t.status = AdminListSupport.selected(form.getStatusCombo()).toUpperCase();
        String err = dao.save(t);
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    private void cancel(TripAdminInfo t) {
        if (!"SCHEDULED".equals(t.status)) return;
        String extra = t.booked > 0 ? "\n" + t.booked + " booked seat(s) will be released and the passengers notified." : "";
        int ok = JOptionPane.showConfirmDialog(list, "Cancel the trip " + t.routeText + " on " + t.date.format(Fmt.DATE)
                + " at " + t.time.format(Fmt.TIME) + "?" + extra, "Cancel trip", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = dao.cancelTrip(t.id, t.routeText);
        if (err != null) warn(err);
        load();
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(list, m, "Trips", JOptionPane.WARNING_MESSAGE);
    }
}
