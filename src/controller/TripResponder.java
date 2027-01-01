package controller;

import dao.DriverDao;
import java.awt.Component;
import javax.swing.JOptionPane;
import model.DriverTripInfo;
import model.UserData;
import model.Session;

/** Asks for confirmation and saves a driver / helper's accept or reject. Shared by the dashboard and trip details. */
public class TripResponder {

    private final DriverDao dao = new DriverDao();

    /** Returns true when the answer was saved. */
    public boolean respond(Component parent, DriverTripInfo trip, boolean accept) {
        UserData u = Session.getCurrentUser();
        if (u == null || trip == null) return false;
        String text = accept ? "Accept" : "Reject";
        int ok = JOptionPane.showConfirmDialog(parent, text + " the trip " + trip.route() + " on " + trip.date.format(Fmt.DATE)
                + " at " + trip.time.format(Fmt.TIME) + "?", text + " trip", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return false;
        String err = dao.respond(trip.tripId, u.getId(), u.getFullName(), accept);
        if (err != null) {
            JOptionPane.showMessageDialog(parent, err, "Trip", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        JOptionPane.showMessageDialog(parent, accept ? "Trip accepted. Staff can see your answer."
                : "Trip rejected. Staff will assign someone else.", "Trip", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }
}
