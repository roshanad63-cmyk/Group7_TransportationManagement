package controller;

import dao.UserDao;
import group7_transportationmanagement.Group7_TransportationManagement;
import java.awt.Container;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import model.UserData;
import model.PasswordUtil;
import model.Session;

/**
 * Handles the login form and also switches the login frame between the login
 * screen and the sign up panel.
 */
public class LoginController {

    private final UserDao userDao = new UserDao();
    private final login view;
    private final SignUpPanel signUpPanel;
    private final Container loginContent;
    private Runnable onForgot = () -> { };
    private Consumer<String> onUnverified = email -> { };

    public LoginController(login view, SignUpPanel signUpPanel) {
        this.view = view;
        this.signUpPanel = signUpPanel;
        this.loginContent = view.getContentPane();

        view.getLoginButton().addActionListener(e -> attemptLogin());
        view.getSignUpLinkButton().addActionListener(e -> showSignUp());
        view.getForgotPasswordButton().addActionListener(e -> onForgot.run());
    }

    /** When the login window is closed, call onBack (e.g. to return to the public Routes page). */
    public void setOnBack(Runnable onBack) {
        view.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onBack.run();
            }
        });
    }

    /** What to do when "Forgot password?" is clicked. */
    public void setOnForgot(Runnable onForgot) {
        this.onForgot = onForgot;
    }

    /** What to do (with the email) when a passenger logs in before verifying their email. */
    public void setOnUnverified(Consumer<String> onUnverified) {
        this.onUnverified = onUnverified;
    }


    public void open() {
        UserData signedIn = model.Session.getCurrentUser();
        if (signedIn != null) {
            WindowRouter.open(signedIn);
            view.dispose();
            return;
        }
        showLogin();
        view.setVisible(true);
    }

    // ---- navigation (login frame <-> sign up panel) ----
    public void showLogin() {
        switchTo(loginContent, view.getLoginButton());
    }

    public void showSignUp() {
        switchTo(signUpPanel, signUpPanel.getRegisterButton());
    }

    public void setEmail(String email) {
        view.getEmailField().setText(email);
    }

    /** Shows any panel inside the login window (used by the verify and reset pages). */
    public void show(Container content, JButton defaultButton) {
        switchTo(content, defaultButton);
    }

    public String getEmailText() {
        return view.getEmailField().getText().trim();
    }

    private void switchTo(Container content, JButton defaultButton) {
        view.setContentPane(content);
        view.getRootPane().setDefaultButton(defaultButton);
        view.pack();
        view.setLocationRelativeTo(null);
        view.revalidate();
        view.repaint();
    }

    // ---- login ----
    private void attemptLogin() {
        String email = view.getEmailField().getText().trim();
        String password = new String(view.getPasswordField().getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            error("Please enter your email and password.");
            return;
        }

        UserData user = userDao.findByEmail(email);
        if (user == null) {
            error("Invalid email or password.");
            return;
        }
        if (user.isLocked() && user.getLockUntil() != null
                && user.getLockUntil().isAfter(java.time.LocalDateTime.now())) {
            error("This account is locked after too many failed attempts. Use \"Forgot password?\" to reset your password.");
            return;
        }
        if (user.isLocked() && user.getLockUntil() != null) {
            userDao.resetFailedAttempts(user.getId());
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            error("This account is " + user.getStatus().toLowerCase() + ".");
            return;
        }

        if (PasswordUtil.verify(password, user.getPasswordHash())) {
            if ("USER".equals(user.getRole()) && !user.isEmailVerified()) {
                view.getPasswordField().setText("");
                int ok = JOptionPane.showConfirmDialog(view, "Please verify your email address before logging in.\n"
                        + "Send a verification code to " + user.getEmail() + " now?", "Email not verified",
                        JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (ok == JOptionPane.YES_OPTION) {
                    onUnverified.accept(user.getEmail());
                }
                return;
            }
            userDao.resetFailedAttempts(user.getId());
            view.getPasswordField().setText("");
            openMainWindow(user);
        } else {
            userDao.recordFailedAttempt(user.getId());
            view.getPasswordField().setText("");
            error("Invalid email or password.");
        }
    }

    private void openMainWindow(UserData user) {
        WindowRouter.open(user);
        view.dispose();
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(view, message, "Gati", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(view, message, "Login failed", JOptionPane.ERROR_MESSAGE);
    }
}
