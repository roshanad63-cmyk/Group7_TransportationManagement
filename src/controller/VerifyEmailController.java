package controller;

import dao.CodeDao;
import dao.UserDao;
import javax.swing.JOptionPane;
import model.UserData;
import view.VerifyEmailPanel;

/** Logic for the Verify Email page: send a code, check it, mark the account verified. */
public class VerifyEmailController {

    private final UserDao userDao = new UserDao();
    private final CodeDao codeDao = new CodeDao();
    private final VerifyEmailPanel panel;
    private final LoginController nav;
    private String email;

    public VerifyEmailController(VerifyEmailPanel panel, LoginController nav) {
        this.panel = panel;
        this.nav = nav;
        panel.getVerifyButton().addActionListener(e -> verify());
        panel.getResendButton().addActionListener(e -> sendCode());
        panel.getBackButton().addActionListener(e -> nav.showLogin());
    }

    /** Sends a fresh code to this address and shows the page. */
    public void start(String email) {
        this.email = email;
        panel.getMessageLabel().setText("We sent a 6-digit code to " + email + ".");
        panel.getCodeField().setText("");
        nav.show(panel, panel.getVerifyButton());
        sendCode();
    }

    private void sendCode() {
        UserData user = userDao.findByEmail(email);
        if (user == null) {
            warn("Could not find that account.");
            return;
        }
        String code = codeDao.create(user.getId(), "VERIFY", null);
        if (code == null) {
            warn("Could not create a code. Please check the database connection.");
            return;
        }
        CodeNotice.deliver(panel, email, code, "Verification code");
    }

    private void verify() {
        String code = panel.getCodeField().getText().trim();
        if (!code.matches("\\d{6}")) {
            warn("Enter the 6-digit code.");
            return;
        }
        UserData user = userDao.findByEmail(email);
        if (user == null || codeDao.consume(user.getId(), "VERIFY", code) == null) {
            warn("That code is wrong or has expired.");
            return;
        }
        if (!userDao.markVerified(user.getId())) {
            warn("Could not verify the account. Please try again.");
            return;
        }
        JOptionPane.showMessageDialog(panel, "Your email is verified. You can log in now.", "Verified",
                JOptionPane.INFORMATION_MESSAGE);
        nav.setEmail(email);
        nav.showLogin();
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(panel, m, "Verify email", JOptionPane.WARNING_MESSAGE);
    }
}
