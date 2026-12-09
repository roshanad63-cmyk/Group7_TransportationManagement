package controller;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.UserData;
import util.Session;
import view.CompareVehiclesPanel;
import view.MainFrame;
import view.ManageProfilePanel;
import view.RouteDetailsPanel;
import view.SearchRoutesPanel;
import view.VehiclesPanel;

/** Controls the main window (after login): sidebar navigation and which page is shown. */
public class MainController {

    private final MainFrame view;
    private final Runnable onLogout;

    private final SearchRoutesPanel searchPanel = new SearchRoutesPanel();
    private final RouteDetailsPanel detailsPanel = new RouteDetailsPanel();
    private final VehiclesPanel vehiclesPanel = new VehiclesPanel();
    private final CompareVehiclesPanel comparePanel = new CompareVehiclesPanel();
    private final ManageProfilePanel profilePanel = new ManageProfilePanel();

    private final SearchRoutesController searchController;
    private final RouteDetailsController detailsController;
    private final VehiclesController vehiclesController;
    private final CompareController compareController;
    private final ProfileController profileController;

    public MainController(MainFrame view, Runnable onLogout) {
        this.view = view;
        this.onLogout = onLogout;

        view.getContentPanel().setLayout(new BorderLayout());

        searchController = new SearchRoutesController(searchPanel, this::showDetails);
        detailsController = new RouteDetailsController(detailsPanel, this::showSearch);
        vehiclesController = new VehiclesController(vehiclesPanel, this::showCompare);
        compareController = new CompareController(comparePanel, this::showVehicles);
        profileController = new ProfileController(profilePanel, this::logout, u -> refreshHeader());

        view.getSearchRoutesButton().addActionListener(e -> showSearch());
        view.getVehiclesButton().addActionListener(e -> showVehicles());
        view.getProfileButton().addActionListener(e -> showProfile());
        view.getLogoutButton().addActionListener(e -> logout());

        // Pages that are not built yet
        view.getDashboardButton().addActionListener(e -> comingSoon("Dashboard"));
        view.getBookingsButton().addActionListener(e -> comingSoon("My Bookings"));
        view.getSettingsButton().addActionListener(e -> comingSoon("Settings"));
    }

    public void open() {
        refreshHeader();
        showSearch();
        view.setSize(1280, 820);
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    private void showSearch() {
        searchController.load();
        setPage(searchPanel, "Search Routes");
    }

    private void showDetails(int tripId, boolean recommended) {
        detailsController.load(tripId, recommended);
        setPage(detailsPanel, "Route Details");
    }

    private void showVehicles() {
        vehiclesController.load();
        setPage(vehiclesPanel, "Vehicles");
    }

    private void showCompare(List<Integer> vehicleIds) {
        compareController.loadForVehicles(vehicleIds);
        setPage(comparePanel, "Compare Vehicles");
    }

    private void showProfile() {
        profileController.load();
        setPage(profilePanel, "Manage Profile");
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

    private void comingSoon(String page) {
        JOptionPane.showMessageDialog(view, page + " page is not built yet.", page, JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        Session.clear();
        onLogout.run();   // back to the public Routes page
        view.dispose();
    }
}
