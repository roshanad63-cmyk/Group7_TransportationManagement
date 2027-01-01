package controller;

import dao.VehicleDao;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.VehicleInfo;
import view.VehiclesPanel;

/** Logic for the Vehicles page: browse, filter and tick vehicles to compare. */
public class VehiclesController {

    private final VehicleDao vehicleDao = new VehicleDao();
    private final VehiclesPanel panel;
    private final Consumer<List<Integer>> onCompare;

    private List<VehicleInfo> all = new ArrayList<>();
    private final List<VehicleInfo> shown = new ArrayList<>();
    private final Set<Integer> selected = new LinkedHashSet<>();
    private boolean loading = false;

    public VehiclesController(VehiclesPanel panel, Consumer<List<Integer>> onCompare) {
        this.panel = panel;
        this.onCompare = onCompare;

        panel.getVehiclesTable().setRowHeight(30);
        panel.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        panel.getTypeCombo().addActionListener(e -> applyFilters());
        panel.getStatusCombo().addActionListener(e -> applyFilters());
        panel.getCompareButton().addActionListener(e -> compare());
    }

    /** Reloads vehicles from the database (keeps ticked vehicles that still exist). */
    public void load() {
        boolean failed = false;
        try {
            all = vehicleDao.findAllVehicles();
        } catch (SQLException ex) {
            failed = true;
            all = new ArrayList<>();
            JOptionPane.showMessageDialog(panel,
                    "Could not load vehicles: " + ex.getMessage(),
                    "Vehicles", JOptionPane.ERROR_MESSAGE);
        }
        if (!failed && all.isEmpty()) {
            JOptionPane.showMessageDialog(panel,
                    "No vehicles found in the database.",
                    "Vehicles", JOptionPane.INFORMATION_MESSAGE);
        }
        Set<Integer> ids = new LinkedHashSet<>();
        for (VehicleInfo v : all) {
            ids.add(v.id);
        }
        selected.retainAll(ids);

        loading = true;
        Object current = panel.getTypeCombo().getSelectedItem();
        panel.getTypeCombo().removeAllItems();
        panel.getTypeCombo().addItem("All types");
        Set<String> types = new LinkedHashSet<>();
        for (VehicleInfo v : all) {
            if (v.type != null) {
                types.add(v.type);
            }
        }
        for (String t : types) {
            panel.getTypeCombo().addItem(t);
        }
        if (current != null) {
            panel.getTypeCombo().setSelectedItem(current);
        }
        loading = false;
        applyFilters();
    }

    /** Clears the ticked vehicles. */
    public void clearSelection() {
        selected.clear();
        applyFilters();
    }

    private void applyFilters() {
        if (loading) {
            return;
        }
        String text = panel.getSearchField().getText().trim().toLowerCase();
        String type = (String) panel.getTypeCombo().getSelectedItem();
        String status = (String) panel.getStatusCombo().getSelectedItem();

        shown.clear();
        for (VehicleInfo v : all) {
            String hay = (nz(v.name) + " " + nz(v.type) + " " + nz(v.amenities) + " " + nz(v.plate)).toLowerCase();
            if (!text.isEmpty() && !hay.contains(text)) continue;
            if (type != null && !type.equals("All types") && !type.equalsIgnoreCase(v.type)) continue;
            if ("Available".equals(status) && !"AVAILABLE".equals(v.status)) continue;
            if ("Unavailable".equals(status) && !"UNAVAILABLE".equals(v.status)) continue;
            shown.add(v);
        }

        Object[][] rows = new Object[shown.size()][];
        for (int i = 0; i < shown.size(); i++) {
            VehicleInfo v = shown.get(i);
            rows[i] = new Object[]{selected.contains(v.id), v.name, nz(v.type), v.capacity,
                nz(v.amenities).isEmpty() ? "-" : v.amenities,
                v.fareFrom == null ? "-" : Fmt.money(v.fareFrom),
                "AVAILABLE".equals(v.status) ? "Available" : "Unavailable"};
        }
        DefaultTableModel model = new DefaultTableModel(rows,
                new String[]{"Compare", "Vehicle", "Type", "Seats", "Amenities", "From", "Status"}) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };
        model.addTableModelListener(e -> {
            if (e.getColumn() == 0 && e.getFirstRow() >= 0 && e.getFirstRow() < shown.size()) {
                int id = shown.get(e.getFirstRow()).id;
                if ((Boolean) model.getValueAt(e.getFirstRow(), 0)) {
                    selected.add(id);
                } else {
                    selected.remove(id);
                }
                updateCompareButton();
            }
        });
        panel.getVehiclesTable().setModel(model);
        updateCompareButton();
    }

    private void updateCompareButton() {
        panel.getCompareButton().setText("Compare (" + selected.size() + ")");
    }

    private void compare() {
        if (selected.size() < 2) {
            JOptionPane.showMessageDialog(panel, "Tick two or more vehicles to compare.", "Vehicles",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        onCompare.accept(new ArrayList<>(selected));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
