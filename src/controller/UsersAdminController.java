package controller;

import dao.AdminDao;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import model.UserData;
import model.PasswordUtil;
import view.UserFormPanel;
import view.UsersAdminPanel;

/** Admin: Manage Users (passenger accounts) list plus the Add / Edit user form. */
public class UsersAdminController {

    private static final String[] COLUMNS = {"Name", "Email", "Date of birth", "Joined", "Status", "", ""};

    private final AdminDao dao = new AdminDao();
    private final UserFormPanel form;
    private final Runnable showList;
    private final java.util.function.Consumer<String> showForm;
    private final AdminListSupport<UserData> support;
    private final UsersAdminPanel list;
    private UserData editing;

    public UsersAdminController(UsersAdminPanel list, UserFormPanel form, Runnable showList,
            java.util.function.Consumer<String> showForm) {
        this.list = list;
        this.form = form;
        this.showList = showList;
        this.showForm = showForm;

        support = new AdminListSupport<>(list.getListTable(), list.getSearchField(), list.getSummaryLabel(),
                list.getPageLabel(), list.getPrevButton(), list.getNextButton(), COLUMNS,
                u -> new Object[]{u.getFullName(), u.getEmail(), blank(u.getDob()),
                    u.getCreatedAt() == null ? "-" : u.getCreatedAt().toString(),
                    AdminListSupport.cap(u.getStatus()), "Edit", "Delete"},
                this::matches, this::openForm, this::delete, list.getStatusCombo());

        list.getAddButton().addActionListener(e -> openForm(null));
        form.getCancelButton().addActionListener(e -> showList.run());
        form.getSaveButton().addActionListener(e -> save());
        form.getDeleteButton().addActionListener(e -> delete(editing));
    }

    /** Opens the empty add form (used by the dashboard quick actions). */
    public void openNew() {
        openForm(null);
    }

    public void load() {
        support.setItems(dao.listPassengers());
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private boolean matches(UserData u, String q) {
        String status = AdminListSupport.selected(list.getStatusCombo());
        if (!q.isEmpty() && !(u.getFullName() + " " + u.getEmail()).toLowerCase().contains(q)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(u.getStatus());
    }

    private void openForm(UserData u) {
        editing = u;
        boolean isNew = u == null;
        form.getSubtitleLabel().setText(isNew ? "Add a new user." : "Edit " + u.getFullName() + ".");
        form.getSaveButton().setText(isNew ? "Save user" : "Save changes");
        form.getPasswordNoteLabel().setText(isNew ? "At least 8 characters." : "Leave blank to keep the current password.");
        form.getRemoveLabel().setVisible(!isNew);
        form.getRemoveNoteLabel().setVisible(!isNew);
        form.getDeleteButton().setVisible(!isNew);
        form.getNameField().setText(isNew ? "" : u.getFullName());
        form.getEmailField().setText(isNew ? "" : u.getEmail());
        form.getPhoneField().setText(isNew || u.getPhone() == null ? "" : u.getPhone());
        form.getDobField().setText(isNew || u.getDob() == null ? "" : u.getDob());
        form.getStatusCombo().setSelectedItem(isNew ? "Active" : AdminListSupport.cap(u.getStatus()));
        form.getPasswordField().setText("");
        showForm.accept(isNew ? "Add User" : "Edit User");
    }

    private void save() {
        String name = form.getNameField().getText().trim();
        String email = form.getEmailField().getText().trim().toLowerCase();
        String phone = form.getPhoneField().getText().trim();
        String dob = form.getDobField().getText().trim();
        String pw = new String(form.getPasswordField().getPassword());
        boolean isNew = editing == null;

        if (name.isEmpty() || email.isEmpty()) {
            warn("Full name and email are required.");
            return;
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            warn("Enter a valid email address.");
            return;
        }
        if (!dob.isEmpty()) {
            try {
                LocalDate.parse(dob);
            } catch (DateTimeParseException e) {
                warn("Date of birth must look like 2001-04-23.");
                return;
            }
        }
        if ((isNew || !pw.isEmpty()) && pw.length() < 8) {
            warn("Password must be at least 8 characters.");
            return;
        }
        UserData u = new UserData();
        u.setId(isNew ? 0 : editing.getId());
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setDob(dob);
        u.setStatus(AdminListSupport.selected(form.getStatusCombo()).toUpperCase());
        String err = dao.saveUser(u, pw.isEmpty() ? null : PasswordUtil.hash(pw));
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    private void delete(UserData u) {
        if (u == null) return;
        int ok = JOptionPane.showConfirmDialog(form, "Delete " + u.getFullName() + "? This cannot be undone.",
                "Delete user", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = dao.deleteUser(u.getId());
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(form, m, "Users", JOptionPane.WARNING_MESSAGE);
    }
}
