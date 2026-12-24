package controller;

import group7_transportationmanagement.Group7_TransportationManagement;
import model.UserData;
import model.Session;
import view.AdminFrame;
import view.DriverFrame;
import view.MainFrame;
import view.StaffFrame;

/** Remembers the signed-in user and opens the window that matches their role. */
public final class WindowRouter {

    private WindowRouter() {
    }

    public static void open(UserData user) {
        Session.setCurrentUser(user);
        String role = user.getRole();
        Runnable back = Group7_TransportationManagement::showStart;
        if ("ADMIN".equals(role)) {
            new AdminController(new AdminFrame(), back).open();
        } else if ("STAFF".equals(role)) {
            new StaffController(new StaffFrame(), back).open();
        } else if ("DRIVER".equals(role) || "HELPER".equals(role)) {
            new DriverController(new DriverFrame(), back).open();
        } else {
            new MainController(new MainFrame(), back).open();
        }
    }
}
