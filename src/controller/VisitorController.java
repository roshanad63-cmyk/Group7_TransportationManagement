package controller;

import group7_transportationmanagement.Group7_TransportationManagement;
import view.RouteDetailsPanel;
import view.VehiclesPanel;
import view.CompareVehiclesPanel;
import javax.swing.JDialog;
import javax.swing.WindowConstants;
import java.awt.Dialog;
import java.awt.Window;

/** The public start page: visitors can search routes, but must log in to see details or book. */
public class VisitorController {

    private final RoutesVisitorFrame view;
    private final SearchRoutesController search;
    private final RouteDetailsPanel detailsPanel = new RouteDetailsPanel();
    private final RouteDetailsController detailsController;
    private final VehiclesPanel vehiclesPanel = new VehiclesPanel();
    private final CompareVehiclesPanel comparePanel = new CompareVehiclesPanel();
    private final VehiclesController vehiclesController;
    private final CompareController compareController;
    private JDialog detailsDialog;
    private JDialog vehiclesDialog;
    private JDialog compareDialog;

    public VisitorController(RoutesVisitorFrame view) {
        this.view = view;
        SearchRoutesPanel panel = view.getSearchRoutesPanel();
        panel.getSubtitleLabel().setText("Search, filter and compare trips. Log in only when you are ready to book.");

        search = new SearchRoutesController(panel, this::showDetails);
        detailsController = new RouteDetailsController(detailsPanel, this::closeDetails, tripId -> askToLogin());
        vehiclesController = new VehiclesController(vehiclesPanel, this::showCompare);
        compareController = new CompareController(comparePanel, this::showVehicles, tripId -> askToLogin());
        view.getLoginButton().addActionListener(e -> openLogin(false));
        view.getSignUpButton().addActionListener(e -> openLogin(true));
        view.getBrowseVehiclesItem().addActionListener(e -> showVehicles());
    }

    public void open() {
        search.load();
        view.setSize(1280, 820);
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    private void askToLogin() {
        int choice = LoginPrompt.show(view);
        if (choice != LoginPrompt.NOT_NOW) {
            openLogin(choice == LoginPrompt.SIGN_UP);
        }
    }

    private void openLogin(boolean signUp) {
        closeDialogs();
        Group7_TransportationManagement.showLogin(signUp);
        view.dispose();
    }

    private void showDetails(int tripId, boolean recommended) {
        detailsController.load(tripId, recommended);
        detailsDialog = dialog("Route Details", detailsPanel);
        detailsDialog.setVisible(true);
    }

    private void closeDetails() {
        if (detailsDialog != null) detailsDialog.dispose();
    }

    private void showVehicles() {
        vehiclesController.load();
        vehiclesDialog = dialog("Vehicles", vehiclesPanel);
        vehiclesDialog.setVisible(true);
    }

    private void showCompare(java.util.List<Integer> vehicleIds) {
        compareController.loadForVehicles(vehicleIds);
        compareDialog = dialog("Compare Vehicles", comparePanel);
        compareDialog.setVisible(true);
    }

    private JDialog dialog(String title, java.awt.Container content) {
        Window owner = view;
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.MODELESS);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    private void closeDialogs() {
        if (detailsDialog != null) detailsDialog.dispose();
        if (vehiclesDialog != null) vehiclesDialog.dispose();
        if (compareDialog != null) compareDialog.dispose();
    }
}
