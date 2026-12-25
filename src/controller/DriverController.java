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
import view.DriverDashboardPanel;
import view.DriverFrame;
import view.DriverTripDetailsPanel;
import view.ManageProfilePanel;
import view.ManifestPanel;
import view.MyTripsPanel;
import view.NotificationsPanel;
import view.SettingsPanel;

/** Controls the driver / helper window: sidebar navigation and which page is shown. */
public class DriverController {

    private final DriverFrame view;
    private final Runnable onLogout;

    private final TripResponder responder = new TripResponder();
    private final DriverDashboardPanel dashboardPanel = new DriverDashboardPanel();
    private final MyTripsPanel tripsPanel = new MyTripsPanel();
    private int currentTripId = 0;
    private final DriverTripDetailsPanel detailsPanel = new DriverTripDetailsPanel();
    private final ManifestPanel manifestPanel = new ManifestPanel();
    private final NotificationsPanel notificationsPanel = new NotificationsPanel();
    private final ManageProfilePanel profilePanel = new ManageProfilePanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();

    private final DriverDashboardController dashboardController;
    private final MyTripsController tripsController;
    private final DriverTripController detailsController;
    private final ManifestController manifestController;
    private final NotificationsController notificationsController;
    private final ProfileController profileController;
    private final SettingsController settingsController;

    public DriverController(DriverFrame view, Runnable onLogout) {
        this.view = view;
        this.onLogout = onLogout;
        view.getContentPanel().setLayout(new BorderLayout());

        dashboardController = new DriverDashboardController(dashboardPanel, this::showDetails, responder);
        tripsController = new MyTripsController(tripsPanel, this::showDetails);
        detailsController = new DriverTripController(detailsPanel, this::showTrips, this::showManifest, responder);
        manifestController = new ManifestController(manifestPanel, this::showDetailsAgain);
        notificationsController = new NotificationsController(notificationsPanel, this::showUnreadCount);
        profileController = new ProfileController(profilePanel, this::signOut, u -> refreshHeader());
        settingsController = new SettingsController(settingsPanel, u -> refreshHeader());

        view.getDashboardButton().addActionListener(e -> showDashboard());
        view.getMyTripsButton().addActionListener(e -> showTrips());
        view.getNotificationsButton().addActionListener(e -> showNotifications());
        view.getProfileButton().addActionListener(e -> showProfile());
        view.getSettingsButton().addActionListener(e -> showSettings());
        view.getLogoutButton().addActionListener(e -> logout());
    }

    public void open() {
        view.setSize(1280, 820);
        view.setLocationRelativeTo(null);
        UserData u = Session.getCurrentUser();
        if (u == null || !("DRIVER".equals(u.getRole()) || "HELPER".equals(u.getRole()))) {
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

    private void showTrips() {
        tripsController.load();
        setPage(tripsPanel, "My Trips");
    }

    private void showDetails(int tripId) {
        currentTripId = tripId;
        detailsController.load(tripId);
        setPage(detailsPanel, "Trip Details");
    }

    private void showDetailsAgain() {
        showDetails(currentTripId);
    }

    private void showManifest(int tripId) {
        currentTripId = tripId;
        manifestController.load(tripId);
        setPage(manifestPanel, "Passenger Manifest");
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
