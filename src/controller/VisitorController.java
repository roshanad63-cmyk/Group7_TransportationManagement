package controller;

import group7_transportationmanagement.Group7_TransportationManagement;
import view.RoutesVisitorFrame;
import view.SearchRoutesPanel;

/** The public start page: visitors can search routes, but must log in to see details or book. */
public class VisitorController {

    private final RoutesVisitorFrame view;
    private final SearchRoutesController search;

    public VisitorController(RoutesVisitorFrame view) {
        this.view = view;
        SearchRoutesPanel panel = view.getSearchRoutesPanel();
        panel.getSubtitleLabel().setText("Search, filter and compare trips. Log in only when you are ready to book.");

        search = new SearchRoutesController(panel, (tripId, recommended) -> askToLogin());
        view.getLoginButton().addActionListener(e -> openLogin(false));
        view.getSignUpButton().addActionListener(e -> openLogin(true));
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
        Group7_TransportationManagement.showLogin(signUp);
        view.dispose();
    }
}
