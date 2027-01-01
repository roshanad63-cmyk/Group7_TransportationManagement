package controller;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Session;
import model.UserData;
import view.AccessDeniedPanel;
import view.AssignTripPanel;
import view.BookingRequestsPanel;
import view.ManageProfilePanel;
import view.NotificationsPanel;
import view.ReportsPanel;
import view.SettingsPanel;
import view.StaffDashboardPanel;
import view.TripAssignmentPanel;
import view.VehicleAvailabilityPanel;
import view.RoutesAdminPanel;
import view.RouteFormPanel;
import view.VehicleFarePanel;

/** Controls the staff window: sidebar navigation and which page is shown. */
public class StaffController {

    private final StaffFrame view;
    private final Runnable onLogout;

    private final StaffDashboardPanel dashboardPanel = new StaffDashboardPanel();
    private final BookingRequestsPanel requestsPanel = new BookingRequestsPanel();
    private final TripAssignmentPanel assignmentsPanel = new TripAssignmentPanel();
    private final AssignTripPanel assignForm = new AssignTripPanel();
    private final VehicleAvailabilityPanel vehiclesPanel = new VehicleAvailabilityPanel();
    private final DriverAvailabilityPanel driversPanel = new DriverAvailabilityPanel();
    private final UsersViewPanel usersPanel = new UsersViewPanel();
    private final ReportsPanel reportsPanel = new ReportsPanel();
    private final NotificationsPanel notificationsPanel = new NotificationsPanel();
    private final ManageProfilePanel profilePanel = new ManageProfilePanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();
    private final RoutesAdminPanel routesPanel = new RoutesAdminPanel();
    private final VehicleFarePanel vehicleFarePanel = new VehicleFarePanel();

    private final StaffDashboardController dashboardController;
    private final BookingRequestsController requestsController;
    private final TripAssignmentController assignmentsController;
    private final VehicleAvailabilityController vehiclesController;
    private final DriverAvailabilityController driversController;
    private final UsersViewController usersController;
    private final ReportsController reportsController;
    private final NotificationsController notificationsController;
    private final ProfileController profileController;
    private final SettingsController settingsController;
    private final RoutesAdminController routesController;
    private final VehicleFareController vehicleFareController;

    public StaffController(StaffFrame view, Runnable onLogout) {
        this.view = view;
        this.onLogout = onLogout;
        view.getContentPanel().setLayout(new BorderLayout());

        dashboardController = new StaffDashboardController(dashboardPanel, this::showRequests, this::showAssignments);
        requestsController = new BookingRequestsController(requestsPanel);
        assignmentsController = new TripAssignmentController(assignmentsPanel, assignForm, this::showAssignments,
                title -> setPage(assignForm, title));
        vehiclesController = new VehicleAvailabilityController(vehiclesPanel);
        driversController = new DriverAvailabilityController(driversPanel);
        usersController = new UsersViewController(usersPanel);
        reportsController = new ReportsController(reportsPanel);
        notificationsController = new NotificationsController(notificationsPanel, this::showUnreadCount);
        profileController = new ProfileController(profilePanel, this::signOut, u -> refreshHeader());
        settingsController = new SettingsController(settingsPanel, u -> refreshHeader());
        RouteFormPanel routeForm = new RouteFormPanel();
        routesController = new RoutesAdminController(routesPanel, routeForm, this::showRoutes,
                title -> setPage(routeForm, title));
        vehicleFareController = new VehicleFareController(vehicleFarePanel);

        view.getDashboardButton().addActionListener(e -> showDashboard());
        view.getBookingsButton().addActionListener(e -> showRequests());
        view.getAssignmentsButton().addActionListener(e -> showAssignments());
        view.getVehicleAvailButton().addActionListener(e -> showVehicles());
        view.getDriverAvailButton().addActionListener(e -> showDrivers());
        view.getUsersButton().addActionListener(e -> showUsers());
        view.getReportsButton().addActionListener(e -> showReports());
        view.getNotificationsButton().addActionListener(e -> showNotifications());
        view.getProfileButton().addActionListener(e -> showProfile());
        view.getSettingsButton().addActionListener(e -> showSettings());
        view.getLogoutButton().addActionListener(e -> logout());
        view.getRoutesMenuItem().addActionListener(e -> showRoutes());
        view.getVehicleFaresMenuItem().addActionListener(e -> showVehicleFares());
    }

    public void open() {
        view.setSize(1280, 820);
        view.setLocationRelativeTo(null);
        UserData u = Session.getCurrentUser();
        if (u == null || !("STAFF".equals(u.getRole()))) {
            AccessDeniedPanel denied = new AccessDeniedPanel();
            denied.getActionButton().setText("Go to login");
            denied.getActionButton().addActionListener(e -> signOut());
            setPage(denied, "Access Denied");
            view.setVisible(true);
            return;
        }
        refreshHeader();
        notificationsController.refreshCount();
        showDashboard();
        view.setVisible(true);
    }

    private void showDashboard() {
        dashboardController.load();
        setPage(dashboardPanel, "Dashboard");
    }

    private void showRequests() {
        requestsController.load();
        setPage(requestsPanel, "Booking Requests");
    }

    private void showAssignments() {
        assignmentsController.load();
        setPage(assignmentsPanel, "Trip Assignment");
    }

    private void showVehicles() {
        vehiclesController.load();
        setPage(vehiclesPanel, "Vehicle Availability");
    }

    private void showDrivers() {
        driversController.load();
        driversPanel.setVisible(true);
    }

    private void showUsers() {
        usersController.load();
        usersPanel.setVisible(true);
    }

    private void showReports() {
        reportsController.load();
        setPage(reportsPanel, "Reports");
    }

    private void showNotifications() {
        notificationsController.load();
        setPage(notificationsPanel, "Notifications");
    }

    private void showUnreadCount(int unread) {
        view.getNotificationsButton().setText(unread > 0 ? "Notifications (" + unread + ")" : "Notifications");
    }

    private void showProfile() {
        profileController.load();
        setPage(profilePanel, "Manage Profile");
    }

    private void showSettings() {
        settingsController.load();
        setPage(settingsPanel, "Settings");
    }

    private void showRoutes() {
        routesController.load();
        setPage(routesPanel, "Routes and Fares");
    }

    private void showVehicleFares() {
        vehicleFareController.load();
        setPage(vehicleFarePanel, "Vehicle fares");
    }

    /** Placeholder shown for pages that are built by a later feature branch. */
    private void comingSoon(String title) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(new JLabel(title + " is coming soon."));
        setPage(p, title);
    }

    private void setPage(JPanel page, String title) {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        view.getContentPanel().removeAll();
        view.getContentPanel().add(scroll, BorderLayout.CENTER);
        view.getTitleLabel().setText(title);
        view.getContentPanel().revalidate();
        view.getContentPanel().repaint();
    }

    private void refreshHeader() {
        UserData u = Session.getCurrentUser();
        if (u != null) {
            view.getUserLabel().setText(u.getFullName() + " (" + u.getRoleLabel() + ")");
        }
    }

    /** The Log out button (log out, or switch to another account). */
    private void logout() {
        LogoutController.ask(view);
    }

    /** Leaves immediately, without asking (used after the account has been deleted). */
    private void signOut() {
        Session.clear();
        onLogout.run();
        view.dispose();
    }
}
