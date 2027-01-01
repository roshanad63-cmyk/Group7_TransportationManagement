package controller;

import dao.BookingDao;
import java.util.function.IntConsumer;
import javax.swing.JOptionPane;
import model.BookingInfo;
import model.UserData;
import model.Session;
import view.MyBookingsPanel;

/** Logic for My Bookings: list, search, filter, view and cancel. */
public class MyBookingsController {

    private static final String[] COLUMNS = {"Booking", "Route", "Date", "Seat", "Fare (Rs)", "Status", "", ""};

    private final BookingDao bookingDao = new BookingDao();
    private final MyBookingsPanel panel;
    private final AdminListSupport<BookingInfo> support;

    public MyBookingsController(MyBookingsPanel panel, IntConsumer onView) {
        this.panel = panel;
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                b -> new Object[]{b.code, b.route(), b.tripDate.format(Fmt.DATE) + ", " + b.departure.format(Fmt.TIME),
                    b.seat, b.fare, Fmt.status(b.status), "View", b.isCancellable() ? "Cancel" : "Unavailable"},
                this::matches, b -> onView.accept(b.id), this::cancel, panel.getStatusCombo());
    }

    public void load() {
        UserData user = Session.getCurrentUser();
        if (user == null) return;
        java.util.List<BookingInfo> bookings = bookingDao.listForUser(user.getId());
        support.setItems(bookings);
        if (bookings.isEmpty()) {
            panel.getSummaryLabel().setText("No bookings yet.");
        } else if (bookings.stream().noneMatch(BookingInfo::isCancellable)) {
            panel.getSummaryLabel().setText("No active bookings to cancel.");
        }
    }

    private boolean matches(BookingInfo b, String q) {
        String status = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(b.code + " " + b.route()).toLowerCase().contains(q)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(b.status);
    }

    private void cancel(BookingInfo b) {
        if (!b.isCancellable()) return;
        int ok = JOptionPane.showConfirmDialog(panel, "Cancel booking " + b.code + " (" + b.route() + ", seat " + b.seat
                + ")? The seat will be released.", "Cancel booking", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        UserData user = Session.getCurrentUser();
        if (!bookingDao.cancel(b.id, user.getId())) {
            JOptionPane.showMessageDialog(panel, "This booking could not be cancelled.", "My Bookings",
                    JOptionPane.WARNING_MESSAGE);
        }
        load();
    }
}
