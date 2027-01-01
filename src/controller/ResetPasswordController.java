package controller;

import dao.CodeDao;
import dao.UserDao;
import javax.swing.JOptionPane;
import model.UserData;
import model.PasswordUtil;
import view.ResetPasswordPanel;

/** Logic for the Reset Password page: check the code, save the new password, unlock the account. */
public class ResetPasswordController {

    private final UserDao userDao = new UserDao();
    private final CodeDao codeDao = new CodeDao();
    private final ResetPasswordPanel panel;
    private final LoginController nav;
    private String email;

    public ResetPasswordController(ResetPasswordPanel panel, LoginController nav) {
        this.panel = panel;
        this.nav = nav;
        panel.getResetButton().addActionListener(e -> reset());
        panel.getResendButton().addActionListener(e -> resend());
        panel.getBackButton().addActionListener(e -> nav.showLogin());
    }

    /** Shows the page for this address (the code was already sent by the Forgot Password page). */
    public void start(String email) {
        this.email = email;
        panel.getMessageLabel().setText("Enter the 6-digit code sent to " + email + " and choose a new password.");
        panel.getCodeField().setText("");
        panel.getNewPasswordField().setText("");
        panel.getConfirmPasswordField().setText("");
        nav.show(panel, panel.getResetButton());
    }

    private void resend() {
        UserData user = userDao.findByEmail(email);
        if (user != null) {
            String code = codeDao.create(user.getId(), "RESET", null);
            if (code != null) {
                CodeNotice.deliver(panel, email, code, "Password reset code");
                return;
            }
        }
        JOptionPane.showMessageDialog(panel, "If an account exists for " + email + ", a new code has been sent.",
                "Reset password", JOptionPane.INFORMATION_MESSAGE);
    }

    private void reset() {
        String code = panel.getCodeField().getText().trim();
        String next = new String(panel.getNewPasswordField().getPassword());
        String again = new String(panel.getConfirmPasswordField().getPassword());
        if (!code.matches("\\d{6}")) {
            warn("Enter the 6-digit code.");
        } else if (next.length() < 8) {
            warn("Password must be at least 8 characters.");
        } else if (!next.equals(again)) {
            warn("Passwords do not match.");
        } else {
            UserData user = userDao.findByEmail(email);
            if (user == null || codeDao.consume(user.getId(), "RESET", code) == null) {
                warn("That code is wrong or has expired.");
            } else if (userDao.resetPassword(user.getId(), PasswordUtil.hash(next))) {
                JOptionPane.showMessageDialog(panel, "Your password was changed. You can log in now.", "Reset password",
                        JOptionPane.INFORMATION_MESSAGE);
                nav.setEmail(email);
                nav.showLogin();
            } else {
                warn("Could not change the password. Please try again.");
            }
        }
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(panel, m, "Reset password", JOptionPane.WARNING_MESSAGE);
    }
}
