package controller;

import dao.StaffDao;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import model.StaffInfo;
import model.PasswordUtil;
import view.PersonFormPanel;

/**
 * The add / edit form shared by Manage Staff and Drivers and Helpers.
 * In staff mode the role, license and availability fields are hidden.
 */
public class PersonFormController {

    private final StaffDao dao = new StaffDao();
    private final PersonFormPanel form;
    private final boolean staffMode;
    private final String noun;
    private final Runnable showList;
    private final Consumer<String> showForm;
    private StaffInfo editing;

    public PersonFormController(PersonFormPanel form, boolean staffMode, Runnable showList, Consumer<String> showForm) {
        this.form = form;
        this.staffMode = staffMode;
        this.noun = staffMode ? "staff member" : "driver or helper";
        this.showList = showList;
        this.showForm = showForm;
        form.getCancelButton().addActionListener(e -> showList.run());
        form.getSaveButton().addActionListener(e -> save());
        form.getDeleteButton().addActionListener(e -> delete(editing));
        form.getRoleLabel().setVisible(!staffMode);
        form.getRoleCombo().setVisible(!staffMode);
        form.getLicenseLabel().setVisible(!staffMode);
        form.getLicenseField().setVisible(!staffMode);
        form.getAvailabilityLabel().setVisible(!staffMode);
        form.getAvailabilityCombo().setVisible(!staffMode);
    }

    public void open(StaffInfo s) {
        editing = s;
        boolean isNew = s == null;
        form.getSubtitleLabel().setText(isNew ? "Add a new " + noun + "." : "Edit " + s.fullName + ".");
        form.getSaveButton().setText(isNew ? "Save " + (staffMode ? "staff" : "account") : "Save changes");
        form.getPasswordNoteLabel().setText(isNew ? "At least 8 characters." : "Leave blank to keep the current password.");
        form.getRemoveLabel().setVisible(!isNew);
        form.getRemoveNoteLabel().setVisible(!isNew);
        form.getDeleteButton().setVisible(!isNew);
        form.getNameField().setText(isNew ? "" : s.fullName);
        form.getEmailField().setText(isNew ? "" : s.email);
        form.getPhoneField().setText(isNew || s.phone == null ? "" : s.phone);
        form.getRoleCombo().setSelectedItem(isNew ? "Driver" : AdminListSupport.cap(s.role));
        form.getLicenseField().setText(isNew || s.licenseNo == null ? "" : s.licenseNo);
        form.getAvailabilityCombo().setSelectedItem(isNew ? "Available" : AdminListSupport.cap(s.availability));
        form.getStatusCombo().setSelectedItem(isNew ? "Active" : AdminListSupport.cap(s.status));
        form.getPasswordField().setText("");
        showForm.accept((isNew ? "Add " : "Edit ") + (staffMode ? "Staff" : "Driver or Helper"));
    }

    private void save() {
        String name = form.getNameField().getText().trim();
        String email = form.getEmailField().getText().trim().toLowerCase();
        String pw = new String(form.getPasswordField().getPassword());
        boolean isNew = editing == null;
        String role = staffMode ? "STAFF" : AdminListSupport.selected(form.getRoleCombo()).toUpperCase();
        String license = staffMode ? "" : form.getLicenseField().getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            warn("Full name and email are required.");
            return;
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            warn("Enter a valid email address.");
            return;
        }
        if (role.equals("DRIVER") && license.isEmpty()) {
            warn("A driver needs a license number.");
            return;
        }
        if ((isNew || !pw.isEmpty()) && pw.length() < 8) {
            warn("Password must be at least 8 characters.");
            return;
        }
        StaffInfo s = new StaffInfo();
        s.id = isNew ? 0 : editing.id;
        s.fullName = name;
        s.email = email;
        s.phone = form.getPhoneField().getText().trim();
        s.role = role;
        s.licenseNo = license.isEmpty() ? null : license;
        s.availability = staffMode ? "AVAILABLE" : AdminListSupport.selected(form.getAvailabilityCombo()).toUpperCase();
        s.status = AdminListSupport.selected(form.getStatusCombo()).toUpperCase();
        String err = dao.save(s, pw.isEmpty() ? null : PasswordUtil.hash(pw));
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    public void delete(StaffInfo s) {
        if (s == null) return;
        int ok = JOptionPane.showConfirmDialog(form, "Delete " + s.fullName + "? This cannot be undone.",
                "Delete " + noun, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = dao.delete(s.id);
        if (err != null) {
            if (err.contains("cannot be deleted")) {
                int inactive = JOptionPane.showConfirmDialog(form,
                        "This account is linked to trips or bookings. Mark it Inactive instead?",
                        "Cannot delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (inactive == JOptionPane.YES_OPTION) {
                    String setError = dao.setInactive(s.id);
                    if (setError == null) {
                        JOptionPane.showMessageDialog(form, s.fullName + " was marked Inactive.",
                                "Account updated", JOptionPane.INFORMATION_MESSAGE);
                        showList.run();
                    } else {
                        warn(setError);
                    }
                }
                return;
            }
            warn(err);
            return;
        }
        showList.run();
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(form, m, "Accounts", JOptionPane.WARNING_MESSAGE);
    }
}
