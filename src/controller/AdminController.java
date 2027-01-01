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
import view.AdminDashboardPanel;
import view.ManageProfilePanel;
import view.PeopleAdminPanel;
import view.PersonFormPanel;
import view.ReportsPanel;
import view.RouteFormPanel;
import view.RoutesAdminPanel;
import view.SettingsPanel;
import view.StaffAdminPanel;
import view.TripFormPanel;
import view.TripsAdminPanel;
import view.TripAssignmentPanel;
import view.VehicleFarePanel;
import view.UserFormPanel;
import view.UsersAdminPanel;
import view.VehicleFormPanel;
import view.VehiclesAdminPanel;

/** Controls the administrator window: sidebar navigation and which page is shown. */
public class AdminController {

    private final AdminFrame view;
    private final Runnable onLogout;

    private final VehiclesAdminPanel vehiclesPanel = new VehiclesAdminPanel();
    private final UsersAdminPanel usersPanel = new UsersAdminPanel();
    private final StaffAdminPanel staffPanel = new StaffAdminPanel();
    private final PeopleAdminPanel peoplePanel = new PeopleAdminPanel();
    private final RoutesAdminPanel routesPanel = new RoutesAdminPanel();
    private final TripsAdminPanel tripsPanel = new TripsAdminPanel();
    private final TripAssignmentPanel assignmentPanel = new TripAssignmentPanel();
    private final VehicleFarePanel vehicleFarePanel = new VehicleFarePanel();
    private final ReportsPanel reportsPanel = new ReportsPanel();
    private final ManageProfilePanel profilePanel = new ManageProfilePanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();
    private final AdminDashboardPanel dashboardPanel = new AdminDashboardPanel();

    private final VehiclesAdminController vehiclesController;
    private final UsersAdminController usersController;
    private final StaffAdminController staffController;
    private final PeopleAdminController peopleController;
    private final RoutesAdminController routesController;
    private final TripsAdminController tripsController;
    private final AdminAssignmentController assignmentController;
    private final VehicleFareController vehicleFareController;
    private final ReportsController reportsController;
    private final ProfileController profileController;
    private final SettingsController settingsController;
    private final AdminDashboardController dashboardController;

    public AdminController(AdminFrame view, Runnable onLogout) {
        this.view = view;
        this.onLogout = onLogout;
        view.getContentPanel().setLayout(new BorderLayout());

        VehicleFormPanel vehicleForm = new VehicleFormPanel();
        vehiclesController = new VehiclesAdminController(vehiclesPanel, vehicleForm, this::showVehicles,
                title -> setPage(vehicleForm, title));
        UserFormPanel userForm = new UserFormPanel();
        usersController = new UsersAdminController(usersPanel, userForm, this::showUsers,
                title -> setPage(userForm, title));
        PersonFormPanel staffForm = new PersonFormPanel();
        staffController = new StaffAdminController(staffPanel, staffForm, this::showStaff,
                title -> setPage(staffForm, title));
        PersonFormPanel peopleForm = new PersonFormPanel();
        peopleController = new PeopleAdminController(peoplePanel, peopleForm, this::showPeople,
                title -> setPage(peopleForm, title));
        RouteFormPanel routeForm = new RouteFormPanel();
        routesController = new RoutesAdminController(routesPanel, routeForm, this::showRoutes,
                title -> setPage(routeForm, title));
        TripFormPanel tripForm = new TripFormPanel();
        tripsController = new TripsAdminController(tripsPanel, tripForm, this::showSchedules,
                title -> setPage(tripForm, title));
        assignmentController = new AdminAssignmentController(assignmentPanel);
        vehicleFareController = new VehicleFareController(vehicleFarePanel);
        reportsController = new ReportsController(reportsPanel);
        profileController = new ProfileController(profilePanel, this::signOut, u -> refreshHeader());
        settingsController = new SettingsController(settingsPanel, u -> refreshHeader());
        dashboardController = new AdminDashboardController(dashboardPanel, vehiclesController::openNew, routesController::openNew, usersController::openNew, peopleController::openNew);

        view.getVehiclesButton().addActionListener(e -> showVehicles());
        view.getUsersButton().addActionListener(e -> showUsers());
        view.getStaffButton().addActionListener(e -> showStaff());
        view.getDriversButton().addActionListener(e -> showPeople());
        view.getRoutesButton().addActionListener(e -> showRoutes());
        view.getTripsButton().addActionListener(e -> showTrips());
        view.getReportsButton().addActionListener(e -> showReports());
        view.getProfileButton().addActionListener(e -> showProfile());
        view.getSettingsButton().addActionListener(e -> showSettings());
        view.getDashboardButton().addActionListener(e -> showDashboard());
        view.getLogoutButton().addActionListener(e -> logout());
        view.getVehicleFaresMenuItem().addActionListener(e -> showVehicleFares());
    }

    public void open() {
        view.setSize(1280, 820);
        view.setLocationRelativeTo(null);
        UserData u = Session.getCurrentUser();
        if (u == null || !("ADMIN".equals(u.getRole()))) {
            AccessDeniedPanel denied = new AccessDeniedPanel();
            denied.getActionButton().setText("Go to login");
            denied.getActionButton().addActionListener(e -> signOut());
            setPage(denied, "Access Denied");
            view.setVisible(true);
            return;
        }
        refreshHeader();
        showDashboard();
        view.setVisible(true);
    }

    private void showVehicles() {
        vehiclesController.load();
        setPage(vehiclesPanel, "Manage Vehicles");
    }

    private void showUsers() {
        usersController.load();
        setPage(usersPanel, "Manage Users");
    }

    private void showStaff() {
        staffController.load();
        setPage(staffPanel, "Manage Staff");
    }

    private void showPeople() {
        peopleController.load();
        setPage(peoplePanel, "Drivers and Helpers");
    }

    private void showRoutes() {
        routesController.load();
        setPage(routesPanel, "Routes and Fares");
    }

    private void showTrips() {
        Object[] options = {"Manage schedules", "View assignments", "Cancel"};
        int choice = JOptionPane.showOptionDialog(view, "Choose a trip page.", "Trips",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) showSchedules();
        else if (choice == 1) showAssignments();
    }

    private void showSchedules() {
        tripsController.load();
        setPage(tripsPanel, "Trips and Schedules");
    }

    private void showAssignments() {
        assignmentController.load();
        setPage(assignmentPanel, "Current Trip Assignments");
    }

    private void showVehicleFares() {
        vehicleFareController.load();
        setPage(vehicleFarePanel, "Vehicle fares");
    }

    private void showReports() {
        reportsController.load();
        setPage(reportsPanel, "Reports");
    }

    private void showProfile() {
        profileController.load();
        setPage(profilePanel, "Manage Profile");
    }

    private void showSettings() {
        settingsController.load();
        setPage(settingsPanel, "Settings");
    }

    private void showDashboard() {
        dashboardController.load();
        setPage(dashboardPanel, "Dashboard");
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
