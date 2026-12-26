package controller;

import dao.StaffDao;
import java.util.function.Consumer;
import model.StaffInfo;
import view.PersonFormPanel;
import view.StaffAdminPanel;

/** Admin: Manage Staff list. */
public class StaffAdminController {

    private static final String[] COLUMNS = {"Name", "Email", "Phone", "Joined", "Status", "", ""};

    private final StaffDao dao = new StaffDao();
    private final StaffAdminPanel panel;
    private final PersonFormController formController;
    private final AdminListSupport<StaffInfo> support;

    public StaffAdminController(StaffAdminPanel panel, PersonFormPanel form, Runnable showList, Consumer<String> showForm) {
        this.panel = panel;
        formController = new PersonFormController(form, true, showList, showForm);
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                s -> new Object[]{s.fullName, s.email, blank(s.phone), s.createdAt == null ? "-" : s.createdAt.toString(),
                    AdminListSupport.cap(s.status), "Edit", "Delete"},
                this::matches, formController::open, formController::delete, panel.getStatusCombo());
        panel.getAddButton().addActionListener(e -> formController.open(null));
    }

    public void load() {
        support.setItems(dao.list("STAFF"));
    }

    public void openNew() {
        formController.open(null);
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private boolean matches(StaffInfo s, String q) {
        String status = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(s.fullName + " " + s.email).toLowerCase().contains(q)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(s.status);
    }
}
