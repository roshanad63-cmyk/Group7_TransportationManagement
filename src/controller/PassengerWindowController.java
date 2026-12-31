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
import view.BookingConfirmationPanel;
import view.BookingDetailsPanel;
import view.CompareVehiclesPanel;
import view.DashboardPanel;
import view.MainFrame;
import view.ManageProfilePanel;
import view.MyBookingsPanel;
import view.NotificationsPanel;
import view.RouteDetailsPanel;
import view.SearchRoutesPanel;
import view.SeatSelectionPanel;
import view.SettingsPanel;
import view.VehiclesPanel;

/** Controls the passenger window: sidebar navigation and which page is shown. */
public class PassengerWindowController {

    private final MainFrame view;
    private final Runnable onLogout;

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final SearchRoutesPanel searchPanel = new SearchRoutesPanel();
    private final RouteDetailsPanel detailsPanel = new RouteDetailsPanel();
    private final SeatSelectionPanel seatPanel = new SeatSelectionPanel();
    private final BookingConfirmationPanel confirmationPanel = new BookingConfirmationPanel();
    private final MyBookingsPanel bookingsPanel = new MyBookingsPanel();
    private final BookingDetailsPanel bookingDetailsPanel = new BookingDetailsPanel();
    private final VehiclesPanel vehiclesPanel = new VehiclesPanel();
    private final CompareVehiclesPanel comparePanel = new CompareVehiclesPanel();
    private final NotificationsPanel notificationsPanel = new NotificationsPanel();
    private final ManageProfilePanel profilePanel = new ManageProfilePanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();

    private final DashboardController dashboardController;
    private final SearchRoutesController searchController;
    private final RouteDetailsController detailsController;
    private final SeatSelectionController seatController;
    private final BookingConfirmationController confirmationController;
    private final MyBookingsController bookingsController;
    private final BookingDetailsController bookingDetailsController;
    private final VehiclesController vehiclesController;
    private final CompareController compareController;
    private final NotificationsController notificationsController;
    private final ProfileController profileController;
    private final SettingsController settingsController;

    public PassengerWindowController(MainFrame view, Runnable onLogout) {
        this.view = view;
        this.onLogout = onLogout;
        view.getContentPanel().setLayout(new BorderLayout());

        dashboardController = new DashboardController(dashboardPanel, this::showSearch, this::showVehicles, this::showBookings, this::showBookingDetails);
        searchController = new SearchRoutesController(searchPanel, this::showDetails);
        detailsController = new RouteDetailsController(detailsPanel, this::showSearch, this::showSeats);
        seatController = new SeatSelectionController(seatPanel, this::showSearch, this::showConfirmation);
        confirmationController = new BookingConfirmationController(confirmationPanel, this::showBookings, this::showSearch);
        bookingsController = new MyBookingsController(bookingsPanel, this::showBookingDetails);
        bookingDetailsController = new BookingDetailsController(bookingDetailsPanel, this::showBookings);
        vehiclesController = new VehiclesController(vehiclesPanel, this::showCompare);
        compareController = new CompareController(comparePanel, this::showVehicles);
        notificationsController = new NotificationsController(notificationsPanel, this::showUnreadCount);
        profileController = new ProfileController(profilePanel, this::signOut, u -> refreshHeader());
        settingsController = new SettingsController(settingsPanel, u -> refreshHeader());

        view.getDashboardButton().addActionListener(e -> showDashboard());
        view.getSearchRoutesButton().addActionListener(e -> showSearch());
        view.getBookingsButton().addActionListener(e -> showBookings());
        view.getVehiclesButton().addActionListener(e -> showVehicles());
        view.getNotificationsButton().addActionListener(e -> showNotifications());
        view.getProfileButton().addActionListener(e -> showProfile());
        view.getSettingsButton().addActionListener(e -> showSettings());
        view.getLogoutButton().addActionListener(e -> logout());
    }

    public void open() {
        view.setSize(1280, 820);
        view.setLocationRelativeTo(null);
        if (Session.getCurrentUser() == null) {
            AccessDeniedPanel denied = new AccessDeniedPanel();
            denied.getMessageLabel().setText("Please log in to see this page.");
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

    private void showSearch() {
        searchController.load();
        setPage(searchPanel, "Search Routes");
    }

    private void showDetails(int tripId, boolean recommended) {
        detailsController.load(tripId, recommended);
        setPage(detailsPanel, "Route Details");
    }

    private void showSeats(int tripId) {
        seatController.load(tripId);
        setPage(seatPanel, "Select Seat");
    }

    private void showConfirmation(int bookingId) {
        confirmationController.load(bookingId);
        notificationsController.refreshCount();
        setPage(confirmationPanel, "Booking Confirmation");
    }

    private void showBookings() {
        bookingsController.load();
        setPage(bookingsPanel, "My Bookings");
    }

    private void showBookingDetails(int bookingId) {
        bookingDetailsController.load(bookingId);
        setPage(bookingDetailsPanel, "Booking Details");
    }

    private void showVehicles() {
        vehiclesController.load();
        setPage(vehiclesPanel, "Vehicles");
    }

    private void showCompare(List<Integer> vehicleIds) {
        compareController.loadForVehicles(vehicleIds);
        setPage(comparePanel, "Compare Vehicles");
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
