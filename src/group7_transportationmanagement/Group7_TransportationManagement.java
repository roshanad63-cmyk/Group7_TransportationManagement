package group7_transportationmanagement;

import controller.ForgotPasswordController;
import controller.LoginController;
import controller.ResetPasswordController;
import controller.SignupController;
import controller.VerifyEmailController;
import controller.VisitorController;
import javax.swing.SwingUtilities;
import view.ForgotPasswordPanel;
import view.ResetPasswordPanel;
import controller.RoutesVisitorFrame;
import controller.SignUpPanel;
import view.VerifyEmailPanel;
import controller.login;

public class Group7_TransportationManagement {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Group7_TransportationManagement::showStart);
    }

    public static void showStart() {
        showVisitor();
    }

    public static void showVisitor() {
        new VisitorController(new RoutesVisitorFrame()).open();
    }

    public static void showLogin(boolean signUp) {
        login loginFrame = new login();
        SignUpPanel signUpPanel = new SignUpPanel();
        LoginController loginController = new LoginController(loginFrame, signUpPanel);
        SignupController signupController = new SignupController(signUpPanel, loginController);
        ResetPasswordController resetController = new ResetPasswordController(new ResetPasswordPanel(), loginController);
        ForgotPasswordController forgotController = new ForgotPasswordController(new ForgotPasswordPanel(), loginController,
                resetController);
        loginController.setOnForgot(() -> forgotController.show(loginController.getEmailText()));
        VerifyEmailController verifyController = new VerifyEmailController(new VerifyEmailPanel(), loginController);
        loginController.setOnUnverified(verifyController::start);
        signupController.setOnRegistered(verifyController::start);
        loginController.setOnBack(Group7_TransportationManagement::showVisitor);
        loginController.open();
        if (signUp) loginController.showSignUp();
    }
}
