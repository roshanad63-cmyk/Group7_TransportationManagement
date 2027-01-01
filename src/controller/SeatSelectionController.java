package controller;

import dao.BookingDao;
import dao.TripDao;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;
import javax.swing.JOptionPane;
import javax.swing.JToggleButton;
import model.TripResult;
import model.UserData;
import model.Session;
import view.SeatSelectionPanel;

/** Logic for the Seat Selection page: shows the seat map and creates the booking. */
public class SeatSelectionController {

    private static final String LETTERS = "ABCD";

    private final TripDao tripDao = new TripDao();
    private final BookingDao bookingDao = new BookingDao();
    private final SeatSelectionPanel panel;
    private final IntConsumer onBooked;
    private final List<JToggleButton> seatButtons = new ArrayList<>();
    private TripResult trip;
    private String selectedSeat;

    /** @param onBooked called with the new booking id */
    public SeatSelectionController(SeatSelectionPanel panel, Runnable onBack, IntConsumer onBooked) {
        this.panel = panel;
        this.onBooked = onBooked;
        panel.getBackButton().addActionListener(e -> onBack.run());
        panel.getConfirmButton().addActionListener(e -> confirm());
    }

    public void load(int tripId) {
        trip = tripDao.findById(tripId);
        selectedSeat = null;
        panel.getNoteField().setText("");
        if (trip == null) {
            JOptionPane.showMessageDialog(panel, "This trip could not be loaded.", "Seat selection",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        panel.getVehicleLabel().setText(trip.vehicleName + " - " + trip.capacity + " seats");
        panel.getRouteValue().setText(trip.origin + " → " + trip.destination);
        panel.getDateValue().setText(trip.tripDate.format(Fmt.DATE) + ", " + trip.departure.format(Fmt.TIME));
        panel.getVehicleValue().setText(trip.vehicleName);
        buildSeatMap();
        refreshSummary();
    }

    private void buildSeatMap() {
        Set<String> taken = bookingDao.takenSeats(trip.tripId);
        javax.swing.JPanel grid = panel.getSeatGridPanel();
        grid.removeAll();
        seatButtons.clear();
        int rows = (trip.capacity + LETTERS.length() - 1) / LETTERS.length();
        grid.setLayout(new GridLayout(rows, LETTERS.length(), 6, 6));
        for (int i = 0; i < trip.capacity; i++) {
            String code = (i / LETTERS.length() + 1) + String.valueOf(LETTERS.charAt(i % LETTERS.length()));
            JToggleButton b = new JToggleButton(code);
            b.setFocusPainted(false);
            if (taken.contains(code)) {
                b.setEnabled(false);
                b.setBackground(Color.LIGHT_GRAY);
                b.setToolTipText("Already booked");
            } else {
                b.addActionListener(e -> choose(code, b));
            }
            seatButtons.add(b);
            grid.add(b);
        }
        grid.revalidate();
        grid.repaint();
    }

    private void choose(String code, JToggleButton clicked) {
        for (JToggleButton b : seatButtons) {
            if (b != clicked) b.setSelected(false);
        }
        selectedSeat = clicked.isSelected() ? code : null;
        refreshSummary();
    }

    private void refreshSummary() {
        panel.getSeatValue().setText(selectedSeat == null ? "None" : selectedSeat);
        panel.getTotalValue().setText(selectedSeat == null ? Fmt.money(0) : Fmt.money(trip.fare));
    }

    private void confirm() {
        UserData user = Session.getCurrentUser();
        if (trip == null || user == null) return;
        if (selectedSeat == null) {
            JOptionPane.showMessageDialog(panel, "Please select a seat first.", "Seat selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if ("UNAVAILABLE".equals(trip.vehicleStatus)) {
            JOptionPane.showMessageDialog(panel, "This vehicle is no longer available.", "Seat selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String note = panel.getNoteField().getText().trim();
        if (note.length() > 200) {
            JOptionPane.showMessageDialog(panel, "The note can be at most 200 characters.", "Seat selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = bookingDao.create(user.getId(), trip.tripId, selectedSeat, trip.fare, note,
                trip.origin + " → " + trip.destination);
        if (id < 0) {
            JOptionPane.showMessageDialog(panel, "Could not book seat " + selectedSeat
                    + ". It may have just been taken, so please pick another.", "Seat selection",
                    JOptionPane.WARNING_MESSAGE);
            load(trip.tripId);
            return;
        }
        onBooked.accept(id);
    }
}
