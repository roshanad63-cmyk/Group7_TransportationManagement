package controller;

import dao.DriverDao;
import dao.TripDao;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.DriverTripInfo;
import model.RouteStop;
import model.TripResult;
import model.UserData;
import model.Session;
import view.DriverTripDetailsPanel;

/** Driver / helper: route and fare details of one assigned trip, with accept / reject. */
public class DriverTripController {

    private final DriverDao dao = new DriverDao();
    private final TripDao tripDao = new TripDao();
    private final DriverTripDetailsPanel panel;
    private final TripResponder responder;
    private DriverTripInfo current;

    public DriverTripController(DriverTripDetailsPanel panel, Runnable onBack, IntConsumer onManifest, TripResponder responder) {
        this.panel = panel;
        this.responder = responder;
        panel.getBackButton().addActionListener(e -> onBack.run());
        panel.getManifestButton().addActionListener(e -> {
            if (current != null) onManifest.accept(current.tripId);
        });
        panel.getAcceptButton().addActionListener(e -> respond(true));
        panel.getRejectButton().addActionListener(e -> respond(false));
        panel.getStopsTable().setRowHeight(26);
    }

    public void load(int tripId) {
        UserData u = Session.getCurrentUser();
        current = u == null ? null : dao.find(tripId, u.getId());
        if (current == null) {
            JOptionPane.showMessageDialog(panel, "This trip is not assigned to you.", "Trip details",
                    JOptionPane.WARNING_MESSAGE);
            panel.getAcceptButton().setVisible(false);
            panel.getRejectButton().setVisible(false);
            panel.getManifestButton().setVisible(false);
            return;
        }
        DriverTripInfo t = current;
        TripResult info = tripDao.findById(tripId);
        panel.getSubtitleLabel().setText("Be ready before you start the trip.");
        panel.getRouteLabel().setText(t.route());
        panel.getStatusLabel().setText(t.statusText());
        panel.getDistanceValue().setText(info == null ? "-" : info.distanceKm + " km");
        panel.getDurationValue().setText(info == null ? "-" : info.durationMin / 60 + "h " + info.durationMin % 60 + "m");
        panel.getFareValue().setText(info == null ? "-" : Fmt.money(info.fare));
        panel.getRoleValue().setText(Fmt.status(t.myRole));
        panel.getDateValue().setText(t.date.format(Fmt.DATE));
        panel.getDepartureValue().setText(t.time.format(Fmt.TIME));
        panel.getVehicleValue().setText(t.vehicleName + " (" + t.plate + ")");
        panel.getPartnerValue().setText(t.partner == null ? "-" : t.partner);
        panel.getSeatsValue().setText(t.confirmed + " of " + t.capacity);
        panel.getAcceptButton().setVisible(t.canRespond());
        panel.getRejectButton().setVisible(t.canRespond());
        panel.getManifestButton().setVisible(!"REJECTED".equals(t.response));

        List<Object[]> rows = new ArrayList<>();
        if (info != null) {
            LocalDateTime start = LocalDateTime.of(t.date, t.time);
            for (RouteStop s : tripDao.findStops(info.routeId)) {
                rows.add(new Object[]{start.plusMinutes(s.offsetMin).toLocalTime().format(Fmt.TIME), s.name,
                    s.note == null || s.note.isEmpty() ? "-" : s.note});
            }
        }
        panel.getStopsTable().setModel(new DefaultTableModel(rows.toArray(new Object[0][]),
                new String[]{"Time", "Stop", "Note"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
    }

    private void respond(boolean accept) {
        if (current != null && responder.respond(panel, current, accept)) load(current.tripId);
    }
}
