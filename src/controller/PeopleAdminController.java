package controller;

import dao.StaffDao;
import java.util.function.Consumer;
import model.StaffInfo;
import view.PeopleAdminPanel;
import view.PersonFormPanel;

/** Admin: Drivers and Helpers list. */
public class PeopleAdminController {

    private static final String[] COLUMNS = {"Name", "Role", "License no.", "Phone", "Availability", "Status", "", ""};

    private final StaffDao dao = new StaffDao();
    private final PeopleAdminPanel panel;
    private final PersonFormController formController;
    private final AdminListSupport<StaffInfo> support;

    public PeopleAdminController(PeopleAdminPanel panel, PersonFormPanel form, Runnable showList, Consumer<String> showForm) {
        this.panel = panel;
        formController = new PersonFormController(form, false, showList, showForm);
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                s -> new Object[]{s.fullName, AdminListSupport.cap(s.role), blank(s.licenseNo), blank(s.phone),
                    AdminListSupport.cap(s.availability), AdminListSupport.cap(s.status), "Edit", "Delete"},
                this::matches, formController::open, formController::delete, panel.getRoleCombo(),
                panel.getAvailabilityCombo());
        panel.getAddButton().addActionListener(e -> formController.open(null));
    }

    public void load() {
        support.setItems(dao.list("DRIVER", "HELPER"));
    }

    public void openNew() {
        formController.open(null);
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private boolean matches(StaffInfo s, String q) {
        String role = AdminListSupport.selected(panel.getRoleCombo());
        String avail = AdminListSupport.selected(panel.getAvailabilityCombo());
        if (!q.isEmpty() && !(s.fullName + " " + s.email + " " + blank(s.licenseNo)).toLowerCase().contains(q)) return false;
        if (!role.isEmpty() && !role.startsWith("All") && !role.equalsIgnoreCase(s.role)) return false;
        return avail.isEmpty() || avail.startsWith("Any") || avail.equalsIgnoreCase(s.availability);
    }
}
