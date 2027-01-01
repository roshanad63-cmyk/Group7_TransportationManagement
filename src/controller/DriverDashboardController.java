package controller;

import dao.DriverDao;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.table.DefaultTableModel;
import model.DriverTripInfo;
import model.UserData;
import model.Session;
import view.DriverDashboardPanel;

/** Logic for the driver / helper dashboard. */
public class DriverDashboardController {

    private final DriverDao dao = new DriverDao();
    private final DriverDashboardPanel panel;
    private final TripResponder responder;
    private final List<DriverTripInfo> shown = new ArrayList<>();
    private DriverTripInfo next;

    public DriverDashboardController(DriverDashboardPanel panel, IntConsumer onView, TripResponder responder) {
        this.panel = panel;
        this.responder = responder;
        panel.getUpcomingTable().setRowHeight(28);
        panel.getViewButton().addActionListener(e -> {
            if (next != null) onView.accept(next.tripId);
        });
        panel.getAcceptButton().addActionListener(e -> respond(true));
        panel.getRejectButton().addActionListener(e -> respond(false));
        panel.getUpcomingTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = panel.getUpcomingTable().rowAtPoint(e.getPoint());
                int col = panel.getUpcomingTable().columnAtPoint(e.getPoint());
                if (row >= 0 && row < shown.size() && col == 4) onView.accept(shown.get(row).tripId);
            }
        });
    }

    public void load() {
        UserData u = Session.getCurrentUser();
        if (u == null) return;
        panel.getSubtitleLabel().setText("Hello " + u.getFullName().split("\\s+")[0] + ". Here are your trips.");
        int assigned = 0, awaiting = 0, completed = 0;
        next = null;
        shown.clear();
        for (DriverTripInfo t : dao.listFor(u.getId())) {
            if ("COMPLETED".equals(t.tripStatus)) completed++;
            if (!t.isUpcoming() || "REJECTED".equals(t.response)) continue;
            assigned++;
            if (t.canRespond()) awaiting++;
            if (next == null) next = t;   // list is soonest first
            shown.add(t);
        }
        panel.getAssignedValue().setText(String.valueOf(assigned));
        panel.getAwaitingValue().setText(String.valueOf(awaiting));
        panel.getCompletedValue().setText(String.valueOf(completed));

        if (next == null) {
            panel.getNextRouteLabel().setText("No upcoming trips");
            panel.getNextInfoLabel().setText("New assignments will show up here.");
            panel.getNextNoteLabel().setText(" ");
        } else {
            panel.getNextRouteLabel().setText(next.route());
            panel.getNextInfoLabel().setText(next.date.format(Fmt.DATE) + "  ·  " + next.time.format(Fmt.TIME) + "  ·  "
                    + next.vehicleName + " (" + next.plate + ")");
            panel.getNextNoteLabel().setText("You are the " + next.myRole.toLowerCase() + ". " + next.statusText() + ".");
        }
        boolean has = next != null;
        panel.getViewButton().setVisible(has);
        panel.getAcceptButton().setVisible(has && next.canRespond());
        panel.getRejectButton().setVisible(has && next.canRespond());

        List<Object[]> rows = new ArrayList<>();
        for (DriverTripInfo t : shown) {
            rows.add(new Object[]{t.route(), t.date.format(Fmt.DATE) + ", " + t.time.format(Fmt.TIME), t.vehicleName,
                t.statusText(), "View"});
        }
        panel.getUpcomingTable().setModel(new DefaultTableModel(rows.toArray(new Object[0][]),
                new String[]{"Route", "Date and time", "Vehicle", "Status", ""}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
    }

    private void respond(boolean accept) {
        if (next != null && responder.respond(panel, next, accept)) load();
    }
}
