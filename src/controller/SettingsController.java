package controller;

import dao.CodeDao;
import dao.EmailDao;
import dao.UserDao;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import model.UserData;
import model.PasswordUtil;
import model.Session;
import view.SettingsPanel;

/** Logic for the Settings page: change password, change email (with a code), notification choices. */
public class SettingsController {

    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final UserDao userDao = new UserDao();
    private final CodeDao codeDao = new CodeDao();
    private final SettingsPanel panel;
    private final Consumer<UserData> onChanged;

    public SettingsController(SettingsPanel panel, Consumer<UserData> onChanged) {
        this.panel = panel;
        this.onChanged = onChanged;
        panel.getUpdatePasswordButton().addActionListener(e -> updatePassword());
        panel.getSendCodeButton().addActionListener(e -> sendCode());
        panel.getConfirmEmailButton().addActionListener(e -> confirmEmail());
        panel.getSaveNotificationsButton().addActionListener(e -> saveNotifications());
    }

    public void load() {
        UserData cur = Session.getCurrentUser();
        if (cur == null) return;
        UserData u = userDao.findById(cur.getId());
        if (u == null) return;
        panel.getCurrentEmailLabel().setText("Current email: " + u.getEmail());
        panel.getBookingNotifyCheck().setSelected(u.isNotifyBooking());
        panel.getTripNotifyCheck().setSelected(u.isNotifyTrips());
        panel.getCurrentPasswordField().setText("");
        panel.getNewPasswordField().setText("");
        panel.getConfirmPasswordField().setText("");
        panel.getNewEmailField().setText("");
        panel.getEmailPasswordField().setText("");
        panel.getCodeField().setText("");
    }

    private void updatePassword() {
        UserData fresh = fresh();
        if (fresh == null) return;
        String old = new String(panel.getCurrentPasswordField().getPassword());
        String next = new String(panel.getNewPasswordField().getPassword());
        String again = new String(panel.getConfirmPasswordField().getPassword());
        if (old.isEmpty() || next.isEmpty() || again.isEmpty()) {
            warn("Fill in all three password fields.");
        } else if (!PasswordUtil.verify(old, fresh.getPasswordHash())) {
            warn("Current password is incorrect.");
        } else if (next.length() < 8) {
            warn("New password must be at least 8 characters.");
        } else if (!next.equals(again)) {
            warn("New passwords do not match.");
        } else if (userDao.updatePassword(fresh.getId(), PasswordUtil.hash(next))) {
            info("Your password was updated.");
            panel.getCurrentPasswordField().setText("");
            panel.getNewPasswordField().setText("");
            panel.getConfirmPasswordField().setText("");
        } else {
            warn("Could not update the password. Please try again.");
        }
    }

    private void sendCode() {
        UserData fresh = fresh();
        if (fresh == null) return;
        String email = panel.getNewEmailField().getText().trim().toLowerCase();
        String pw = new String(panel.getEmailPasswordField().getPassword());
        if (!email.matches(EMAIL_REGEX)) {
            warn("Enter a valid new email address.");
        } else if (email.equalsIgnoreCase(fresh.getEmail())) {
            warn("That is already your email address.");
        } else if (!PasswordUtil.verify(pw, fresh.getPasswordHash())) {
            warn("Current password is incorrect.");
        } else if (userDao.emailExists(email)) {
            warn("That email address is already registered.");
        } else {
            String code = codeDao.create(fresh.getId(), "EMAIL", email);
            if (code == null) {
                warn("Could not create a verification code. Please try again.");
                return;
            }
            String error = EmailDao.send(email, "Gati email verification code",
                    "Your Gati email verification code is " + code + ". It is valid for 15 minutes.");
            if (error == null) {
                info("A verification code was sent to " + email + ".");
            } else {
                info("Verification code for " + email + ":\n\n" + code + "\n\nIt is valid for 15 minutes.\n"
                        + "(Demo mode: " + error + ")");
            }
        }
    }

    private void confirmEmail() {
        UserData fresh = fresh();
        if (fresh == null) return;
        String code = panel.getCodeField().getText().trim();
        if (code.length() != 6) {
            warn("Enter the 6-digit verification code.");
            return;
        }
        String email = codeDao.consume(fresh.getId(), "EMAIL", code);
        if (email == null || email.isEmpty()) {
            warn("That code is wrong or has expired.");
        } else if (userDao.emailExists(email)) {
            warn("That email address is already registered.");
        } else if (userDao.updateEmail(fresh.getId(), email)) {
            Session.getCurrentUser().setEmail(email);
            info("Your email was changed to " + email + ".");
            onChanged.accept(Session.getCurrentUser());
            load();
        } else {
            warn("Could not change the email. Please try again.");
        }
    }

    private void saveNotifications() {
        UserData cur = Session.getCurrentUser();
        if (cur == null) return;
        if (userDao.updateNotifications(cur.getId(), panel.getBookingNotifyCheck().isSelected(),
                panel.getTripNotifyCheck().isSelected())) {
            info("Notification settings saved.");
        } else {
            warn("Could not save your settings.");
        }
    }

    private UserData fresh() {
        UserData cur = Session.getCurrentUser();
        UserData u = cur == null ? null : userDao.findById(cur.getId());
        if (u == null) warn("Could not reach the database.");
        return u;
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(panel, m, "Settings", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(panel, m, "Settings", JOptionPane.INFORMATION_MESSAGE);
    }
}
