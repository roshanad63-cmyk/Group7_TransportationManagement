package controller;

import dao.ReportDao;
import javax.swing.table.DefaultTableModel;
import model.AdminStats;
import model.UserData;
import model.Session;
import view.AdminDashboardPanel;

/** Logic for the admin dashboard. */
public class AdminDashboardController {

    private final ReportDao dao = new ReportDao();
    private final AdminDashboardPanel panel;

    public AdminDashboardController(AdminDashboardPanel panel, Runnable addVehicle, Runnable addRoute, Runnable addUser,
            Runnable addStaff) {
        this.panel = panel;
        panel.getRecentTable().setRowHeight(28);
        panel.getAddVehicleButton().addActionListener(e -> addVehicle.run());
        panel.getAddRouteButton().addActionListener(e -> addRoute.run());
        panel.getAddUserButton().addActionListener(e -> addUser.run());
        panel.getAddStaffButton().addActionListener(e -> addStaff.run());
    }

    public void load() {
        UserData u = Session.getCurrentUser();
        panel.getSubtitleLabel().setText("System overview" + (u == null ? "." : " for " + u.getFullName() + "."));
        AdminStats s = dao.dashboard();
        panel.getPassengersValue().setText(String.valueOf(s.passengers));
        panel.getVehiclesValue().setText(String.valueOf(s.vehicles));
        panel.getVehiclesNote().setText(s.vehiclesAvailable + " available");
        panel.getRoutesValue().setText(String.valueOf(s.activeRoutes));
        panel.getBookingsValue().setText(String.valueOf(s.bookingsMonth));
        panel.getBookingsNote().setText(s.confirmedMonth + " confirmed");
        panel.getStaffLabel().setText("Staff: " + s.staff);
        panel.getDriversLabel().setText("Drivers: " + s.drivers);
        panel.getHelpersLabel().setText("Helpers: " + s.helpers);
        panel.getRecentTable().setModel(new DefaultTableModel(s.recent.toArray(new Object[0][]),
                new String[]{"Booking", "Passenger", "Route", "Status"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
    }
}
