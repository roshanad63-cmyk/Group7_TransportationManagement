package controller;

import dao.TripAssignmentDao;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import model.TripAssignment;
import view.TripAssignmentPanel;

/** Admin read-only view of all upcoming trip assignments and responses. */
public final class AdminAssignmentController {

    private static final String[] COLUMNS = {"Route", "Date and time", "Vehicle", "Driver", "Helper", "Status"};
    private final TripAssignmentDao dao = new TripAssignmentDao();
    private final TripAssignmentPanel panel;
    private final AdminListSupport<TripAssignment> support;

    public AdminAssignmentController(TripAssignmentPanel panel) {
        this.panel = panel;
        panel.getStatusCombo().setModel(new DefaultComboBoxModel<>(new String[]{
            "Any status", "Unassigned", "Needs driver", "Needs helper", "Declined",
            "Awaiting reply", "Confirmed", "Departed"}));
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                t -> new Object[]{t.route(), t.departure.format(Fmt.DATE) + ", " + t.departure.format(Fmt.TIME),
                    t.vehicleName == null ? "-" : t.vehicleName, blank(t.driverName), blank(t.helperName), t.status()},
                this::matches, null, null, panel.getStatusCombo());
    }

    public void load() {
        try {
            List<TripAssignment> current = new ArrayList<>();
            for (TripAssignment t : dao.findAll()) if (t.upcoming) current.add(t);
            support.setItems(current);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(panel, "Could not load assignments.", "Trip assignments",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean matches(TripAssignment t, String q) {
        String status = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(t.route() + " " + blank(t.vehicleName) + " " + blank(t.driverName)
                + " " + blank(t.helperName)).toLowerCase().contains(q)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(t.status());
    }

    private static String blank(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }
}
