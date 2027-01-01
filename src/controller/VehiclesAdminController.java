package controller;

import dao.AdminDao;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import model.VehicleInfo;
import view.VehicleFormPanel;
import view.VehiclesAdminPanel;

/** Admin: Manage Vehicles list plus the Add / Edit vehicle form. */
public class VehiclesAdminController {

    private static final String[] COLUMNS = {"Vehicle", "Plate", "Type", "Capacity", "Amenities", "Status", "", ""};

    private final AdminDao dao = new AdminDao();
    private final VehiclesAdminPanel list;
    private final VehicleFormPanel form;
    private final Runnable showList;
    private final java.util.function.Consumer<String> showForm;
    private final AdminListSupport<VehicleInfo> support;
    private VehicleInfo editing;

    public VehiclesAdminController(VehiclesAdminPanel list, VehicleFormPanel form, Runnable showList,
            java.util.function.Consumer<String> showForm) {
        this.list = list;
        this.form = form;
        this.showList = showList;
        this.showForm = showForm;

        support = new AdminListSupport<>(list.getListTable(), list.getSearchField(), list.getSummaryLabel(),
                list.getPageLabel(), list.getPrevButton(), list.getNextButton(), COLUMNS,
                v -> new Object[]{v.name, v.plate, v.type, v.capacity + " seats", v.amenities,
                    AdminListSupport.cap(v.status), "Edit", "Delete"},
                this::matches, this::openForm, this::delete, list.getTypeCombo(), list.getStatusCombo());

        list.getAddButton().addActionListener(e -> openForm(null));
        form.getCancelButton().addActionListener(e -> showList.run());
        form.getSaveButton().addActionListener(e -> save());
        form.getDeleteButton().addActionListener(e -> delete(editing));
    }

    /** Opens the empty add form (used by the dashboard quick actions). */
    public void openNew() {
        openForm(null);
    }

    public void load() {
        List<VehicleInfo> all = dao.listVehicles();
        // type filter options come from the data
        Set<String> types = new LinkedHashSet<>();
        for (VehicleInfo v : all) types.add(v.type);
        String keep = AdminListSupport.selected(list.getTypeCombo());
        list.getTypeCombo().removeAllItems();
        list.getTypeCombo().addItem("All types");
        for (String t : types) list.getTypeCombo().addItem(t);
        list.getTypeCombo().setSelectedItem(types.contains(keep) ? keep : "All types");
        support.setItems(all);
    }

    private boolean matches(VehicleInfo v, String q) {
        String type = AdminListSupport.selected(list.getTypeCombo());
        String status = AdminListSupport.selected(list.getStatusCombo());
        if (!q.isEmpty() && !(v.name + " " + v.plate + " " + v.type).toLowerCase().contains(q)) return false;
        if (!type.isEmpty() && !type.equals("All types") && !type.equalsIgnoreCase(v.type)) return false;
        return status.startsWith("Any") || status.isEmpty() || status.equalsIgnoreCase(v.status)
                || (status.equals("Available") && "AVAILABLE".equals(v.status));
    }

    // ---------- form ----------

    private void openForm(VehicleInfo v) {
        editing = v;
        boolean isNew = v == null;
        form.getSubtitleLabel().setText(isNew ? "Add a new vehicle." : "Edit " + v.name + ".");
        form.getSaveButton().setText(isNew ? "Save vehicle" : "Save changes");
        form.getRemoveLabel().setVisible(!isNew);
        form.getRemoveNoteLabel().setVisible(!isNew);
        form.getDeleteButton().setVisible(!isNew);
        form.getNameField().setText(isNew ? "" : v.name);
        form.getPlateField().setText(isNew ? "" : v.plate);
        form.getCapacityField().setText(isNew ? "" : String.valueOf(v.capacity));
        selectType(isNew ? "Bus" : v.type);
        form.getStatusCombo().setSelectedItem(isNew ? "Available" : AdminListSupport.cap(v.status));
        String a = isNew || v.amenities == null ? "" : v.amenities.toLowerCase();
        form.getAcCheck().setSelected(a.contains("ac") || a.contains("air"));
        form.getWifiCheck().setSelected(a.contains("wifi") || a.contains("wi-fi"));
        form.getChargingCheck().setSelected(a.contains("charg"));
        form.getLuggageCheck().setSelected(a.contains("luggage"));
        showForm.accept(isNew ? "Add Vehicle" : "Edit Vehicle");
    }

    private void selectType(String type) {
        javax.swing.JComboBox<String> c = form.getTypeCombo();
        for (int i = 0; i < c.getItemCount(); i++) {
            if (c.getItemAt(i).equalsIgnoreCase(type)) {
                c.setSelectedIndex(i);
                return;
            }
        }
        c.addItem(type);
        c.setSelectedItem(type);
    }

    private void save() {
        String name = form.getNameField().getText().trim();
        String plate = form.getPlateField().getText().trim();
        if (name.isEmpty() || plate.isEmpty()) {
            warn("Vehicle name and plate number are required.");
            return;
        }
        int capacity;
        try {
            capacity = Integer.parseInt(form.getCapacityField().getText().trim());
        } catch (NumberFormatException e) {
            capacity = 0;
        }
        if (capacity <= 0) {
            warn("Seating capacity must be a whole number greater than 0.");
            return;
        }
        List<String> am = new ArrayList<>();
        if (form.getAcCheck().isSelected()) am.add("AC");
        if (form.getWifiCheck().isSelected()) am.add("WiFi");
        if (form.getChargingCheck().isSelected()) am.add("Charging ports");
        if (form.getLuggageCheck().isSelected()) am.add("Luggage rack");

        String factorText = JOptionPane.showInputDialog(form,
                "Fare factor (1.0 means base fare; 1.5 means 50% above base):",
                editing == null ? "1.0" : String.valueOf(editing.fareFactor));
        if (factorText == null) return;
        double factor;
        try {
            factor = Double.parseDouble(factorText.trim());
        } catch (NumberFormatException e) {
            factor = 0;
        }
        if (factor <= 0 || factor > 10) {
            warn("Fare factor must be greater than 0 and at most 10.");
            return;
        }
        VehicleInfo v = new VehicleInfo();
        v.id = editing == null ? 0 : editing.id;
        v.name = name;
        v.plate = plate;
        v.type = String.valueOf(form.getTypeCombo().getSelectedItem());
        v.capacity = capacity;
        v.amenities = String.join(", ", am);
        v.status = AdminListSupport.selected(form.getStatusCombo()).toUpperCase();
        v.fareFactor = factor;
        String err = dao.saveVehicle(v);
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    private void delete(VehicleInfo v) {
        if (v == null) return;
        int ok = JOptionPane.showConfirmDialog(form, "Delete " + v.name + " (" + v.plate + ")? This cannot be undone.",
                "Delete vehicle", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = dao.deleteVehicle(v.id);
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(form, m, "Vehicles", JOptionPane.WARNING_MESSAGE);
    }
}
