package controller;

import dao.DriverDao;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.DriverTripInfo;
import model.UserData;
import model.Session;
import view.ManifestPanel;

/** Driver / helper: passenger and seat list of an assigned trip. Empty seats are shown as Empty. */
public class ManifestController {

    private static final String LETTERS = "ABCD";

    private final DriverDao dao = new DriverDao();
    private final ManifestPanel panel;

    public ManifestController(ManifestPanel panel, Runnable onBack) {
        this.panel = panel;
        panel.getBackButton().addActionListener(e -> onBack.run());
        panel.getListTable().setRowHeight(26);
    }

    public void load(int tripId) {
        UserData u = Session.getCurrentUser();
        List<String[]> booked = u == null ? null : dao.manifest(tripId, u.getId());
        DriverTripInfo trip = u == null ? null : dao.find(tripId, u.getId());
        if (booked == null || trip == null) {
            JOptionPane.showMessageDialog(panel, "You can only see passengers of trips assigned to you.", "Manifest",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        panel.getSubtitleLabel().setText(trip.route() + " · " + trip.date.format(Fmt.DATE) + ", " + trip.time.format(Fmt.TIME));
        Map<String, String[]> bySeat = new HashMap<>();
        for (String[] r : booked) bySeat.put(r[0], r);

        List<Object[]> rows = new ArrayList<>();
        int empty = 0;
        for (int i = 0; i < trip.capacity; i++) {
            String seat = (i / LETTERS.length() + 1) + String.valueOf(LETTERS.charAt(i % LETTERS.length()));
            String[] r = bySeat.remove(seat);
            if (r == null) {
                empty++;
                rows.add(new Object[]{seat, "Empty", "", "", ""});
            } else {
                rows.add(new Object[]{seat, r[1], r[2], r[3], r[4]});
            }
        }
        for (String[] r : bySeat.values()) rows.add(new Object[]{r[0], r[1], r[2], r[3], r[4]}); // unusual seat codes
        panel.getSummaryLabel().setText(booked.isEmpty()
                ? "No passengers have booked this trip yet. " + trip.capacity + " seats are empty."
                : booked.size() + " confirmed, " + empty + " empty");
        panel.getListTable().setModel(new DefaultTableModel(rows.toArray(new Object[0][]),
                new String[]{"Seat", "Passenger", "Phone", "Booking", "Note"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
    }
}
