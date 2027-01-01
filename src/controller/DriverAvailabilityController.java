package controller;

import dao.StaffDao;
import dao.StaffOpsDao;
import javax.swing.JOptionPane;
import model.StaffInfo;

/** Staff: change only the availability of drivers and helpers. */
public class DriverAvailabilityController {

    private static final String[] COLUMNS = {"Name", "Role", "Phone", "Availability", ""};

    private final StaffDao staffDao = new StaffDao();
    private final StaffOpsDao opsDao = new StaffOpsDao();
    private final DriverAvailabilityPanel panel;
    private final AdminListSupport<StaffInfo> support;

    public DriverAvailabilityController(DriverAvailabilityPanel panel) {
        this.panel = panel;
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                s -> new Object[]{s.fullName, Fmt.status(s.role), s.phone == null || s.phone.isEmpty() ? "-" : s.phone,
                    Fmt.status(s.availability), "AVAILABLE".equals(s.availability) ? "Mark unavailable" : "Mark available"},
                this::matches, null, this::toggle, panel.getStatusCombo());
    }

    public void load() {
        support.setItems(staffDao.list("DRIVER", "HELPER"));
    }

    private boolean matches(StaffInfo s, String q) {
        String avail = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !s.fullName.toLowerCase().contains(q)) return false;
        return avail.isEmpty() || avail.startsWith("Any") || avail.equalsIgnoreCase(s.availability);
    }

    private void toggle(StaffInfo s) {
        String next = "AVAILABLE".equals(s.availability) ? "UNAVAILABLE" : "AVAILABLE";
        String err = opsDao.setAvailability(s.id, next);
        if (err != null) {
            JOptionPane.showMessageDialog(panel, err, "Driver availability", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(panel, s.fullName + " is now " + Fmt.status(next).toLowerCase() + ".",
                "Driver availability", JOptionPane.INFORMATION_MESSAGE);
        load();
    }
}
