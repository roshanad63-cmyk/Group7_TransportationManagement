package controller;

import dao.AdminDao;
import dao.StaffOpsDao;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import model.VehicleInfo;
import view.VehicleAvailabilityPanel;

/** Staff: change only the availability of vehicles. */
public class VehicleAvailabilityController {

    private static final String[] COLUMNS = {"Vehicle", "Plate", "Type", "Capacity", "Status", ""};

    private final AdminDao adminDao = new AdminDao();
    private final StaffOpsDao opsDao = new StaffOpsDao();
    private final VehicleAvailabilityPanel panel;
    private final AdminListSupport<VehicleInfo> support;

    public VehicleAvailabilityController(VehicleAvailabilityPanel panel) {
        this.panel = panel;
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                v -> new Object[]{v.name, v.plate, v.type, v.capacity + " seats", Fmt.status(v.status),
                    "AVAILABLE".equals(v.status) ? "Mark unavailable" : "Mark available"},
                this::matches, null, this::toggle, panel.getTypeCombo(), panel.getStatusCombo());
    }

    public void load() {
        List<VehicleInfo> all = adminDao.listVehicles();
        Set<String> types = new LinkedHashSet<>();
        for (VehicleInfo v : all) types.add(v.type);
        String keep = AdminListSupport.selected(panel.getTypeCombo());
        panel.getTypeCombo().removeAllItems();
        panel.getTypeCombo().addItem("All types");
        for (String t : types) panel.getTypeCombo().addItem(t);
        panel.getTypeCombo().setSelectedItem(types.contains(keep) ? keep : "All types");
        support.setItems(all);
    }

    private boolean matches(VehicleInfo v, String q) {
        String type = AdminListSupport.selected(panel.getTypeCombo());
        String status = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(v.name + " " + v.plate + " " + v.type).toLowerCase().contains(q)) return false;
        if (!type.isEmpty() && !type.equals("All types") && !type.equalsIgnoreCase(v.type)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(v.status);
    }

    private void toggle(VehicleInfo v) {
        boolean makeUnavailable = "AVAILABLE".equals(v.status);
        String next = makeUnavailable ? "UNAVAILABLE" : "AVAILABLE";
        String err = opsDao.setVehicleStatus(v.id, next);
        if (err != null) {
            JOptionPane.showMessageDialog(panel, err, "Vehicle availability", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(panel, v.name + " is now " + Fmt.status(next).toLowerCase() + ".",
                "Vehicle availability", JOptionPane.INFORMATION_MESSAGE);
        load();
    }
}
