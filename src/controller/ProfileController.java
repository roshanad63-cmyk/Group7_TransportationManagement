package controller;

import dao.UserDao;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JFileChooser;
import javax.swing.ImageIcon;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import javax.swing.JPasswordField;
import model.UserData;
import model.PasswordUtil;
import model.Session;
import view.ManageProfilePanel;

/** Logic for the Manage Profile page. */
public class ProfileController {

    private static final DateTimeFormatter MEMBER_SINCE = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final UserDao userDao = new UserDao();
    private final ManageProfilePanel panel;
    private final Runnable onLogout;
    private final Consumer<UserData> onProfileChanged;
    private boolean editing = false;

    public ProfileController(ManageProfilePanel panel, Runnable onLogout, Consumer<UserData> onProfileChanged) {
        this.panel = panel;
        this.onLogout = onLogout;
        this.onProfileChanged = onProfileChanged;

        panel.getEmailField().setEditable(false);
        setEditing(false);

        panel.getEditProfileButton().addActionListener(e -> onEditOrSave());
        panel.getChangePasswordButton().addActionListener(e -> changePassword());
        panel.getNotificationButton().addActionListener(e -> notificationSettings());
        panel.getDeleteAccountButton().addActionListener(e -> deleteAccount());
        panel.getLogoutButton().addActionListener(e -> onLogout.run());
        panel.getAvatarLabel().setToolTipText("Click to change profile picture");
        panel.getAvatarLabel().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                changePicture();
            }
        });
    }

    /** Loads the logged-in user's data from the database into the page. */
    public void load() {
        UserData current = Session.getCurrentUser();
        if (current == null) {
            return;
        }
        UserData u = userDao.findById(current.getId());
        if (u == null) {
            JOptionPane.showMessageDialog(panel, "Could not load your profile.", "Profile", JOptionPane.ERROR_MESSAGE);
            return;
        }
        setEditing(false);
        display(u);
    }

    private void display(UserData u) {
        panel.getAvatarLabel().setText(u.getInitials());
        if (u.getProfilePicture() != null && u.getProfilePicture().length > 0) {
            try {
                BufferedImage image = ImageProcessing.read(u.getProfilePicture());
                BufferedImage scaled = ImageProcessing.scale(image, 60, 60);
                panel.getAvatarLabel().setIcon(new ImageIcon(scaled));
                panel.getAvatarLabel().setText("");
            } catch (IOException e) {
                panel.getAvatarLabel().setIcon(null);
                panel.getAvatarLabel().setText(u.getInitials());
            }
        } else {
            panel.getAvatarLabel().setIcon(null);
        }
        panel.getNameLabel().setText(u.getFullName());
        panel.getRoleLabel().setText(u.getRoleLabel());
        panel.getMemberSinceLabel().setText(u.getCreatedAt() == null ? ""
                : "Member since " + u.getCreatedAt().format(MEMBER_SINCE));
        panel.getFullNameField().setText(u.getFullName());
        panel.getPhoneField().setText(u.getPhone() == null ? "" : u.getPhone());
        panel.getEmailField().setText(u.getEmail());
    }

    private void setEditing(boolean editing) {
        this.editing = editing;
        panel.getFullNameField().setEditable(editing);
        panel.getPhoneField().setEditable(editing);
        panel.getEditProfileButton().setText(editing ? "Save" : "Edit Profile");
    }

    private void onEditOrSave() {
        if (!editing) {
            setEditing(true);
            return;
        }

        String name = panel.getFullNameField().getText().trim();
        String phone = panel.getPhoneField().getText().trim();
        if (name.isEmpty()) {
            error("Full name cannot be empty.");
            return;
        }

        if (!phone.isEmpty() && !phone.matches("^[+0-9 \\-]{7,30}$")) {
            error("Enter a valid phone number (digits, spaces, + and - only).");
            return;
        }

        UserData current = Session.getCurrentUser();
        if (userDao.updateProfile(current.getId(), name, phone.isEmpty() ? null : phone)) {
            current.setFullName(name);
            current.setPhone(phone.isEmpty() ? null : phone);
            load();
            onProfileChanged.accept(current);
            JOptionPane.showMessageDialog(panel, "Profile updated.", "Profile", JOptionPane.INFORMATION_MESSAGE);
        } else {
            error("Could not save your changes.");
        }
    }

    private void changePicture() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose profile picture");
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(panel) != JFileChooser.APPROVE_OPTION) return;
        try {
            byte[] picture = Files.readAllBytes(chooser.getSelectedFile().toPath());
            UserData current = Session.getCurrentUser();
            if (current == null || !userDao.updateProfilePicture(current.getId(), picture)) {
                error("Could not save the profile picture.");
                return;
            }
            current.setProfilePicture(picture);
            display(current);
            onProfileChanged.accept(current);
            JOptionPane.showMessageDialog(panel, "Profile picture updated.", "Profile",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            error("Could not read the selected image.");
        }
    }

    private void changePassword() {
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        Object[] form = {"Current password:", oldPass, "New password (min 8 characters):", newPass,
            "Confirm new password:", confirm};

        int choice = JOptionPane.showConfirmDialog(panel, form, "Change Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        UserData current = Session.getCurrentUser();
        UserData fresh = userDao.findById(current.getId());
        String oldText = new String(oldPass.getPassword());
        String newText = new String(newPass.getPassword());

        if (fresh == null || !PasswordUtil.verify(oldText, fresh.getPasswordHash())) {
            error("Current password is incorrect.");
            return;
        }
        if (newText.length() < 8) {
            error("New password must be at least 8 characters.");
            return;
        }
        if (!newText.equals(new String(confirm.getPassword()))) {
            error("New passwords do not match.");
            return;
        }

        if (userDao.updatePassword(current.getId(), PasswordUtil.hash(newText))) {
            JOptionPane.showMessageDialog(panel, "Password changed.", "Password", JOptionPane.INFORMATION_MESSAGE);
        } else {
            error("Could not change the password.");
        }
    }

    private void notificationSettings() {
        UserData current = Session.getCurrentUser();
        UserData fresh = userDao.findById(current.getId());
        if (fresh == null) {
            return;
        }
        JCheckBox booking = new JCheckBox("Booking updates", fresh.isNotifyBooking());
        JCheckBox trips = new JCheckBox("Trip alerts", fresh.isNotifyTrips());
        Object[] form = {"Choose which alerts you receive:", booking, trips};

        int choice = JOptionPane.showConfirmDialog(panel, form, "Notification Settings",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.OK_OPTION) {
            if (!userDao.updateNotifications(current.getId(), booking.isSelected(), trips.isSelected())) {
                error("Could not save notification settings.");
            }
        }
    }

    private void deleteAccount() {
        int choice = JOptionPane.showConfirmDialog(panel,
                "Are you sure you want to delete your account?\nYou will no longer be able to log in.",
                "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        if (userDao.deactivate(Session.getCurrentUser().getId())) {
            JOptionPane.showMessageDialog(panel, "Your account has been deleted.", "Delete Account",
                    JOptionPane.INFORMATION_MESSAGE);
            onLogout.run();
        } else {
            error("Could not delete the account.");
        }
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(panel, message, "Profile", JOptionPane.ERROR_MESSAGE);
    }
}
