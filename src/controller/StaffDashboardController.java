package controller;

import dao.AdminDao;
import dao.StaffDao;
import dao.StaffOpsDao;
import dao.TripAdminDao;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.BookingInfo;
import model.StaffInfo;
import model.TripAdminInfo;
import model.UserData;
import model.VehicleInfo;
import model.Session;
import view.StaffDashboardPanel;

/** Logic for the staff dashboard. */
public class StaffDashboardController {

    private final StaffOpsDao opsDao = new StaffOpsDao();
    private final TripAdminDao tripDao = new TripAdminDao();
    private final AdminDao adminDao = new AdminDao();
    private final StaffDao staffDao = new StaffDao();
    private final StaffDashboardPanel panel;

    public StaffDashboardController(StaffDashboardPanel panel, Runnable onRequests, Runnable onAssignments) {
        this.panel = panel;
        panel.getViewRequestsButton().addActionListener(e -> onRequests.run());
        panel.getViewTripsButton().addActionListener(e -> onAssignments.run());
    }

    public void load() {
        UserData u = Session.getCurrentUser();
        panel.getSubtitleLabel().setText(u == null ? "Today at a glance." : "Today at a glance, " + u.getFullName().split("\\s+")[0] + ".");

        List<Object[]> requestRows = new ArrayList<>();
        int pending = 0;
        for (BookingInfo b : opsDao.listAllBookings()) {
            if (!"PENDING".equals(b.status)) continue;
            pending++;
            if (requestRows.size() < 5) requestRows.add(new Object[]{b.passenger, b.route(), b.seat});
        }
        panel.getPendingValue().setText(String.valueOf(pending));
        panel.getRequestsTable().setModel(model(requestRows, "Passenger", "Route", "Seat"));

        List<Object[]> tripRows = new ArrayList<>();
        int needing = 0;
        for (TripAdminInfo t : tripDao.list()) {
            if (!t.isUpcoming()) continue;
            String s = t.assignmentStatus();
            if (!s.equals("Unassigned") && !s.equals("Rejected")) continue;
            needing++;
            if (tripRows.size() < 5) {
                tripRows.add(new Object[]{t.routeText, t.date.format(Fmt.DATE) + ", " + t.time.format(Fmt.TIME),
                    s.equals("Rejected") ? "New crew" : "Driver"});
            }
        }
        panel.getAssignValue().setText(String.valueOf(needing));
        panel.getTripsTable().setModel(model(tripRows, "Route", "Date and time", "Needs"));

        int vehicles = 0, vehiclesOk = 0;
        for (VehicleInfo v : adminDao.listVehicles()) {
            vehicles++;
            if ("AVAILABLE".equals(v.status)) vehiclesOk++;
        }
        panel.getVehiclesValue().setText(String.valueOf(vehiclesOk));
        panel.getVehiclesNote().setText("of " + vehicles);
        int crew = 0, crewOk = 0;
        for (StaffInfo s : staffDao.list("DRIVER", "HELPER")) {
            crew++;
            if ("AVAILABLE".equals(s.availability) && "ACTIVE".equals(s.status)) crewOk++;
        }
        panel.getCrewValue().setText(String.valueOf(crewOk));
        panel.getCrewNote().setText("of " + crew);
    }

    private static DefaultTableModel model(List<Object[]> rows, String... cols) {
        return new DefaultTableModel(rows.toArray(new Object[0][]), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
}
