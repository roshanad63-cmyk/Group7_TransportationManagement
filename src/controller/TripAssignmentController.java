package controller;

import dao.AdminDao;
import dao.StaffDao;
import dao.StaffOpsDao;
import dao.TripAdminDao;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import model.StaffInfo;
import model.TripAdminInfo;
import model.VehicleInfo;
import view.AssignTripPanel;
import view.TripAssignmentPanel;

/** Staff: Trip Assignment list plus the Assign Trip form. */
public class TripAssignmentController {

    private static final String[] COLUMNS = {"Route", "Date and time", "Vehicle", "Driver", "Helper", "Status", "", ""};

    private final TripAdminDao tripDao = new TripAdminDao();
    private final StaffOpsDao opsDao = new StaffOpsDao();
    private final AdminDao adminDao = new AdminDao();
    private final StaffDao staffDao = new StaffDao();
    private final TripAssignmentPanel list;
    private final AssignTripPanel form;
    private final Runnable showList;
    private final Consumer<String> showForm;
    private final AdminListSupport<TripAdminInfo> support;
    private final List<Integer> vehicleIds = new ArrayList<>();
    private final List<Integer> driverIds = new ArrayList<>();
    private final List<Integer> helperIds = new ArrayList<>();
    private TripAdminInfo editing;

    public TripAssignmentController(TripAssignmentPanel list, AssignTripPanel form, Runnable showList,
            Consumer<String> showForm) {
        this.list = list;
        this.form = form;
        this.showList = showList;
        this.showForm = showForm;
        support = new AdminListSupport<>(list.getListTable(), list.getSearchField(), list.getSummaryLabel(),
                list.getPageLabel(), list.getPrevButton(), list.getNextButton(), COLUMNS,
                t -> new Object[]{t.routeText, t.date.format(Fmt.DATE) + ", " + t.time.format(Fmt.TIME), t.vehicleName,
                    blank(t.driverName), blank(t.helperName), t.assignmentStatus(),
                    t.assignmentStatus().equals("Unassigned") ? "Assign" : "Edit",
                    t.hasDriver || t.helperId != 0 ? "Remove" : ""},
                this::matches, this::openForm, this::remove, list.getStatusCombo());
        form.getCancelButton().addActionListener(e -> showList.run());
        form.getSaveButton().addActionListener(e -> save());
    }

    public void load() {
        List<TripAdminInfo> upcoming = new ArrayList<>();
        for (TripAdminInfo t : tripDao.list()) if (t.isUpcoming()) upcoming.add(t);
        // soonest first
        upcoming.sort((a, b) -> java.time.LocalDateTime.of(a.date, a.time).compareTo(java.time.LocalDateTime.of(b.date, b.time)));
        support.setItems(upcoming);
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private boolean matches(TripAdminInfo t, String q) {
        String f = AdminListSupport.selected(list.getStatusCombo());
        if (!q.isEmpty() && !(t.routeText + " " + t.vehicleName + " " + blank(t.driverName) + " " + blank(t.helperName))
                .toLowerCase().contains(q)) return false;
        return f.isEmpty() || f.startsWith("Any") || f.equalsIgnoreCase(t.assignmentStatus());
    }

    // ---------- form ----------

    private void openForm(TripAdminInfo t) {
        editing = t;
        fill(form.getVehicleCombo(), vehicleIds, vehicleChoices(t), t.vehicleId, false);
        fill(form.getDriverCombo(), driverIds, crewChoices("DRIVER", t.driverId), t.driverId, false);
        fill(form.getHelperCombo(), helperIds, crewChoices("HELPER", t.helperId), t.helperId, true);
        form.getSubtitleLabel().setText("Choose the crew and vehicle for " + t.routeText + ".");
        form.getRouteValue().setText(t.routeText);
        form.getDateValue().setText(t.date.format(Fmt.DATE));
        form.getDepartureValue().setText(t.time.format(Fmt.TIME));
        form.getSeatsValue().setText(t.booked + " of " + t.capacity);
        form.getStatusValue().setText(t.assignmentStatus());
        showForm.accept("Assign Trip");
    }

    private List<Object[]> vehicleChoices(TripAdminInfo t) {
        List<Object[]> out = new ArrayList<>();
        for (VehicleInfo v : adminDao.listVehicles()) {
            if ("AVAILABLE".equals(v.status) || v.id == t.vehicleId) {
                out.add(new Object[]{v.id, v.name + " (" + v.plate + ", " + v.capacity + " seats)"});
            }
        }
        return out;
    }

    private List<Object[]> crewChoices(String role, int currentId) {
        List<Object[]> out = new ArrayList<>();
        for (StaffInfo s : staffDao.list(role)) {
            boolean free = "ACTIVE".equals(s.status) && "AVAILABLE".equals(s.availability);
            if (free || s.id == currentId) out.add(new Object[]{s.id, s.fullName});
        }
        return out;
    }

    private static void fill(JComboBox<String> combo, List<Integer> ids, List<Object[]> items, int selectedId, boolean withNone) {
        combo.removeAllItems();
        ids.clear();
        if (withNone) {
            combo.addItem("None");
            ids.add(0);
        }
        for (Object[] o : items) {
            ids.add((Integer) o[0]);
            combo.addItem((String) o[1]);
        }
        int i = ids.indexOf(selectedId);
        combo.setSelectedIndex(i >= 0 ? i : 0);
    }

    private void save() {
        int v = form.getVehicleCombo().getSelectedIndex();
        int d = form.getDriverCombo().getSelectedIndex();
        int h = form.getHelperCombo().getSelectedIndex();
        if (v < 0) {
            warn("There is no available vehicle to assign.");
            return;
        }
        if (d < 0) {
            warn("Pick a driver. There is no available driver right now if the list is empty.");
            return;
        }
        String err = opsDao.assign(editing.id, vehicleIds.get(v), driverIds.get(d), h < 0 ? 0 : helperIds.get(h),
                editing.routeText);
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    private void remove(TripAdminInfo t) {
        if (!(t.hasDriver || t.helperId != 0)) return;
        int ok = JOptionPane.showConfirmDialog(list, "Remove the driver and helper from " + t.routeText + "?\nThey will be notified.",
                "Remove assignment", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = opsDao.removeCrew(t.id, t.routeText);
        if (err != null) warn(err);
        load();
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(list, m, "Trip assignment", JOptionPane.WARNING_MESSAGE);
    }
}
