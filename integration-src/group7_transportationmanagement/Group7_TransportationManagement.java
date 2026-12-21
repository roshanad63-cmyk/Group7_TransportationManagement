package group7_transportationmanagement;

import controller.LoginController;
import controller.SignupController;
import controller.VisitorController;
import javax.swing.SwingUtilities;
import view.RoutesVisitorFrame;
import view.SignUpPanel;
import view.login;

public class Group7_TransportationManagement {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Group7_TransportationManagement::showVisitor);
    }

    /** Opens the public Routes page (start page, and where logout returns to). */
    public static void showVisitor() {
        new VisitorController(new RoutesVisitorFrame()).open();
    }

    /** Opens the login window (or its sign up panel). Closing it returns to the Routes page. */
    public static void showLogin(boolean signUp) {
        login loginFrame = new login();
        SignUpPanel signUpPanel = new SignUpPanel();

        LoginController loginController = new LoginController(loginFrame, signUpPanel);
        new SignupController(signUpPanel, loginController);
        loginController.setOnBack(Group7_TransportationManagement::showVisitor);

        loginController.open();
        if (signUp) {
            loginController.showSignUp();
        }
    }
}
