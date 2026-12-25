package controller;

import group7_transportationmanagement.Group7_TransportationManagement;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import model.Session;

/** Logout and Switch account, shared by every window's Log out button. */
public final class LogoutController {

    private static final int LOG_OUT = 0;
    private static final int SWITCH = 1;

    private LogoutController() {
    }

    /** Asks what to do; Log out returns to the start page, Switch account goes straight to the login form. */
    public static void ask(JFrame window) {
        Object[] options = {"Log out", "Switch account", "Cancel"};
        int choice = JOptionPane.showOptionDialog(window,
                "Do you want to log out, or sign in with a different account?", "Log out",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice != LOG_OUT && choice != SWITCH) {
            return;
        }
        Session.clear();
        window.dispose();
        if (choice == LOG_OUT) {
            Group7_TransportationManagement.showStart();
        } else {
            Group7_TransportationManagement.showLogin(false);
        }
    }
}
