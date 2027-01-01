package controller;

import dao.CodeDao;
import dao.UserDao;
import javax.swing.JOptionPane;
import model.UserData;
import view.ForgotPasswordPanel;

/** Logic for the Forgot Password page: asks for the email and creates a reset code. */
public class ForgotPasswordController {

    private final UserDao userDao = new UserDao();
    private final CodeDao codeDao = new CodeDao();
    private final ForgotPasswordPanel panel;
    private final LoginController nav;
    private final ResetPasswordController reset;

    public ForgotPasswordController(ForgotPasswordPanel panel, LoginController nav, ResetPasswordController reset) {
        this.panel = panel;
        this.nav = nav;
        this.reset = reset;
        panel.getSendButton().addActionListener(e -> send());
        panel.getBackButton().addActionListener(e -> nav.showLogin());
    }

    public void show(String emailHint) {
        panel.getEmailField().setText(emailHint == null ? "" : emailHint);
        nav.show(panel, panel.getSendButton());
    }

    private void send() {
        String email = panel.getEmailField().getText().trim();
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            JOptionPane.showMessageDialog(panel, "Enter a valid email address.", "Forgot password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UserData user = userDao.findByEmail(email);
        if (user != null) {
            String code = codeDao.create(user.getId(), "RESET", null);
            if (code == null) {
                JOptionPane.showMessageDialog(panel, "Could not create a code. Please check the database connection.",
                        "Forgot password", JOptionPane.WARNING_MESSAGE);
                return;
            }
            CodeNotice.deliver(panel, email, code, "Password reset code");
        } else {
            // Same wording as for a real account so the page does not reveal who has an account.
            JOptionPane.showMessageDialog(panel, "If an account exists for " + email + ", a reset code has been sent.",
                    "Forgot password", JOptionPane.INFORMATION_MESSAGE);
        }
        reset.start(email);
    }
}
