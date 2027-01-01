package controller;

import dao.BookingDao;
import model.BookingInfo;
import model.UserData;
import model.Session;
import view.BookingConfirmationPanel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Logic for the "Booking request sent" page. */
public class BookingConfirmationController {

    private final BookingDao bookingDao = new BookingDao();
    private final BookingConfirmationPanel panel;

    public BookingConfirmationController(BookingConfirmationPanel panel, Runnable onViewBookings, Runnable onSearchMore) {
        this.panel = panel;
        panel.getViewBookingsButton().addActionListener(e -> onViewBookings.run());
        panel.getSearchMoreButton().addActionListener(e -> onSearchMore.run());
        panel.getCodeValue().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) QRCodeDialog.show(panel, panel.getCodeValue().getText());
            }
        });
    }

    public void load(int bookingId) {
        UserData user = Session.getCurrentUser();
        BookingInfo b = user == null ? null : bookingDao.find(bookingId, user.getId());
        if (b == null) return;
        panel.getCodeValue().setText(b.code);
        panel.getRouteValue().setText(b.route());
        panel.getDateValue().setText(b.tripDate.format(Fmt.DATE) + ", " + b.departure.format(Fmt.TIME));
        panel.getVehicleValue().setText(b.vehicleName);
        panel.getSeatValue().setText(b.seat);
        panel.getFareValue().setText(Fmt.money(b.fare));
        panel.getStatusValue().setText(Fmt.status(b.status));
    }
}
