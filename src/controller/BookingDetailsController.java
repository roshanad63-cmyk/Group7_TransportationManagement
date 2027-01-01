package controller;

import dao.BookingDao;
import javax.swing.JOptionPane;
import model.BookingInfo;
import model.UserData;
import model.Session;
import view.BookingDetailsPanel;

/** Logic for the Booking Details page. */
public class BookingDetailsController {

    private final BookingDao bookingDao = new BookingDao();
    private final BookingDetailsPanel panel;
    private BookingInfo current;

    public BookingDetailsController(BookingDetailsPanel panel, Runnable onBack) {
        this.panel = panel;
        panel.getBackButton().addActionListener(e -> onBack.run());
        panel.getCancelButton().addActionListener(e -> cancel());
    }

    public void load(int bookingId) {
        UserData user = Session.getCurrentUser();
        current = user == null ? null : bookingDao.find(bookingId, user.getId());
        if (current == null) {
            JOptionPane.showMessageDialog(panel, "This booking could not be loaded.", "Booking details",
                    JOptionPane.ERROR_MESSAGE);
            panel.getCancelButton().setEnabled(false);
            return;
        }
        BookingInfo b = current;
        panel.getSubtitleLabel().setText("Booked on " + (b.createdAt == null ? "-" : b.createdAt.format(Fmt.DATE)) + ".");
        panel.getCodeLabel().setText("Booking " + b.code);
        panel.getStatusLabel().setText(Fmt.status(b.status));
        panel.getRouteValue().setText(b.route());
        panel.getDateValue().setText(b.tripDate.format(Fmt.DATE));
        panel.getDepartureValue().setText(b.departure.format(Fmt.TIME));
        panel.getVehicleValue().setText(b.vehicleName + " (" + b.plate + ")");
        panel.getSeatValue().setText(b.seat);
        panel.getFareValue().setText(Fmt.money(b.fare));
        panel.getBookedValue().setText(b.createdAt == null ? "-" : b.createdAt.format(Fmt.WHEN));
        panel.getNoteValue().setText(b.note == null || b.note.isEmpty() ? "-" : b.note);
        boolean can = b.isCancellable();
        panel.getCancelButton().setEnabled(can);
        panel.getChangeNote().setText(can ? "Cancelling releases your seat for other passengers."
                : "This booking can no longer be cancelled.");
    }

    private void cancel() {
        if (current == null || !current.isCancellable()) return;
        int ok = JOptionPane.showConfirmDialog(panel, "Cancel booking " + current.code + "? The seat will be released.",
                "Cancel booking", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        if (!bookingDao.cancel(current.id, Session.getCurrentUser().getId())) {
            JOptionPane.showMessageDialog(panel, "This booking could not be cancelled.", "Booking details",
                    JOptionPane.WARNING_MESSAGE);
        }
        load(current.id);
    }
}
