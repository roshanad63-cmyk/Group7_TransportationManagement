package controller;

import dao.AdminDao;
import dao.RouteFareDao;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.RouteInfo;
import model.VehicleInfo;
import view.VehicleFarePanel;

/** Basic route/type fare editor. */
public final class VehicleFareController {

    private final VehicleFarePanel panel;
    private final AdminDao adminDao = new AdminDao();
    private final List<Integer> routeIds = new ArrayList<>();

    public VehicleFareController(VehicleFarePanel panel) {
        this.panel = panel;
        panel.getSaveButton().addActionListener(e -> save());
    }

    public void load() {
        routeIds.clear();
        panel.getRouteCombo().removeAllItems();
        for (RouteInfo route : adminDao.listRoutes()) {
            routeIds.add(route.id);
            panel.getRouteCombo().addItem(route.origin + " → " + route.destination);
        }
        Set<String> types = new LinkedHashSet<>();
        for (VehicleInfo vehicle : adminDao.listVehicles()) {
            if (vehicle.type != null && !vehicle.type.isBlank()) types.add(vehicle.type);
        }
        panel.getTypeCombo().removeAllItems();
        for (String type : types) panel.getTypeCombo().addItem(type);
        panel.getStatusLabel().setText(routeIds.isEmpty() || types.isEmpty()
                ? "Add routes and vehicles first." : " ");
    }

    private void save() {
        int routeIndex = panel.getRouteCombo().getSelectedIndex();
        int typeIndex = panel.getTypeCombo().getSelectedIndex();
        if (routeIndex < 0 || typeIndex < 0) {
            panel.getStatusLabel().setText("Select a route and vehicle type.");
            return;
        }
        int fare;
        try {
            fare = Integer.parseInt(panel.getFareField().getText().trim());
        } catch (NumberFormatException e) {
            fare = 0;
        }
        if (fare <= 0) {
            panel.getStatusLabel().setText("Fare must be a whole number greater than 0.");
            return;
        }
        String error = RouteFareDao.saveVehicleFare(routeIds.get(routeIndex),
                String.valueOf(panel.getTypeCombo().getSelectedItem()), fare);
        panel.getStatusLabel().setText(error == null ? "Fare saved." : error);
    }
}
