package controller;

import dao.StaffOpsDao;
import javax.swing.JOptionPane;
import model.PassengerInfo;
import view.UsersViewPanel1;

/** Staff: read-only list of passenger accounts. */
public class UsersViewController {

    private static final String[] COLUMNS = {"Name", "Email", "Joined", "Bookings", "Status", ""};

    private final StaffOpsDao dao = new StaffOpsDao();
    private final UsersViewPanel1 panel;
    private final AdminListSupport<PassengerInfo> support;

    public UsersViewController(UsersViewPanel1 panel) {
        this.panel = panel;
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                p -> new Object[]{p.fullName, p.email, p.createdAt == null ? "-" : p.createdAt.format(Fmt.DATE), p.bookings,
                    Fmt.status(p.status), "View"},
                this::matches, null, this::show, panel.getStatusCombo());
    }

    public void load() {
        support.setItems(dao.listPassengers());
    }

    private boolean matches(PassengerInfo p, String q) {
        String f = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(p.fullName + " " + p.email).toLowerCase().contains(q)) return false;
        return f.isEmpty() || f.startsWith("Any") || f.equalsIgnoreCase(p.status);
    }

    private void show(PassengerInfo p) {
        String text = "Name: " + p.fullName + "\nEmail: " + p.email + "\nPhone: " + blank(p.phone)
                + "\nDate of birth: " + blank(p.dob) + "\nStatus: " + Fmt.status(p.status)
                + "\nJoined: " + (p.createdAt == null ? "-" : p.createdAt.format(Fmt.DATE)) + "\nBookings: " + p.bookings;
        JOptionPane.showMessageDialog(panel, text, "User profile (view only)", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }
}
