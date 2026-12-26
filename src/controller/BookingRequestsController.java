package controller;

import dao.StaffOpsDao;
import javax.swing.JOptionPane;
import model.BookingInfo;
import view.BookingRequestsPanel;

/** Staff: approve or reject passenger seat requests. */
public class BookingRequestsController {

    private static final String[] COLUMNS = {"Booking", "Passenger", "Route", "Departure", "Seat", "Fare (Rs)", "Status", "", ""};

    private final StaffOpsDao dao = new StaffOpsDao();
    private final BookingRequestsPanel panel;
    private final AdminListSupport<BookingInfo> support;

    public BookingRequestsController(BookingRequestsPanel panel) {
        this.panel = panel;
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                b -> new Object[]{b.code, b.passenger, b.route(),
                    b.tripDate.format(Fmt.DATE) + ", " + b.departure.format(Fmt.TIME), b.seat, b.fare, statusText(b.status),
                    "PENDING".equals(b.status) ? "Approve" : "", "PENDING".equals(b.status) ? "Reject" : ""},
                this::matches, b -> decide(b, true), b -> decide(b, false), panel.getStatusCombo());
    }

    public void load() {
        support.setItems(dao.listAllBookings());
    }

    private static String statusText(String s) {
        return "CONFIRMED".equals(s) ? "Approved" : Fmt.status(s);
    }

    private boolean matches(BookingInfo b, String q) {
        String f = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(b.code + " " + b.passenger + " " + b.route()).toLowerCase().contains(q)) return false;
        return f.isEmpty() || f.equals("All") || f.equalsIgnoreCase(statusText(b.status));
    }

    private void decide(BookingInfo b, boolean approve) {
        if (!"PENDING".equals(b.status)) return;
        String verb = approve ? "Approve" : "Reject";
        int ok = JOptionPane.showConfirmDialog(panel, verb + " " + b.code + " for " + b.passenger + " (seat " + b.seat + ", "
                + b.route() + ")?" + (approve ? "" : "\nThe seat will be released."), verb + " booking",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = dao.decideBooking(b.id, approve);
        if (err != null) {
            JOptionPane.showMessageDialog(panel, err, "Booking requests", JOptionPane.WARNING_MESSAGE);
        }
        load();
    }
}
