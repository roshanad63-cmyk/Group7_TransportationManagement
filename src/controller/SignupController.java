package controller;

import dao.UserDao;
import java.time.LocalDate;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import model.UserData;
import model.PasswordUtil;

public class SignupController {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final UserDao userDao = new UserDao();
    private final SignUpPanel panel;
    private final LoginController loginController;
    private java.util.function.Consumer<String> onRegistered;

    public SignupController(SignUpPanel panel, LoginController loginController) {
        this.panel = panel;
        this.loginController = loginController;

        panel.getRegisterButton().addActionListener(e -> register());
        panel.getBackButton().addActionListener(e -> loginController.showLogin());
        panel.getDobField().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    LocalDate selected = DatePickerHelper.choose(panel, LocalDate.now());
                    if (selected != null) panel.getDobField().setText(selected.toString());
                }
            }
        });
    }

    /** Called with the email after a successful sign up (opens the Verify Email page). */
    public void setOnRegistered(java.util.function.Consumer<String> onRegistered) {
        this.onRegistered = onRegistered;
    }

    private void register() {
        String name = panel.getFullNameField().getText().trim();
        String email = panel.getEmailField().getText().trim();
        String dobText = panel.getDobField().getText().trim();
        String phone = panel.getPhoneField().getText().trim();
        String password = new String(panel.getPasswordField().getPassword());
        String confirm = new String(panel.getConfirmPasswordField().getPassword());

        if (name.isEmpty() || email.isEmpty() || dobText.isEmpty() || password.isEmpty()) {
            error("Name, email, date of birth and password are required.");
            return;
        }
        if (!EMAIL.matcher(email).matches()) {
            error("Please enter a valid email address.");
            return;
        }
        if (password.length() < 8) {
            error("Password must be at least 8 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            error("Passwords do not match.");
            return;
        }

        String dob;
        try {
                LocalDate d = LocalDate.parse(dobText);
                if (d.isAfter(LocalDate.now())) {
                    error("Date of birth cannot be in the future.");
                    return;
                }
                dob = d.toString();
        } catch (DateTimeParseException ex) {
                error("Date of birth must be in the format yyyy-MM-dd.");
                return;
        }

        if (userDao.emailExists(email)) {
            error("An account with this email already exists.");
            return;
        }

        UserData user = new UserData(name, email, PasswordUtil.hash(password), dob, phone.isEmpty() ? null : phone);
        if (userDao.signUp(user)) {
            clearFields();
            loginController.setEmail(email);
            if (onRegistered != null) {
                onRegistered.accept(email);   // verification comes first
            } else {
                JOptionPane.showMessageDialog(panel, "Account created! You can now log in.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                loginController.showLogin();
            }
        } else {
            error("Could not create the account. Check the database connection.");
        }
    }

    private void clearFields() {
        panel.getFullNameField().setText("");
        panel.getEmailField().setText("");
        panel.getDobField().setText("");
        panel.getPhoneField().setText("");
        panel.getPasswordField().setText("");
        panel.getConfirmPasswordField().setText("");
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(panel, message, "Sign up", JOptionPane.ERROR_MESSAGE);
    }
}
