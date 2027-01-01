package controller;

import dao.DriverDao;
import java.util.function.IntConsumer;
import model.DriverTripInfo;
import model.UserData;
import model.Session;
import view.MyTripsPanel;

/** Driver / helper: list of assigned trips with a status filter. */
public class MyTripsController {

    private static final String[] COLUMNS = {"Route", "Date", "Time", "Vehicle", "Your role", "Status", ""};

    private final DriverDao dao = new DriverDao();
    private final MyTripsPanel panel;
    private final AdminListSupport<DriverTripInfo> support;

    public MyTripsController(MyTripsPanel panel, IntConsumer onView) {
        this.panel = panel;
        support = new AdminListSupport<>(panel.getListTable(), panel.getSearchField(), panel.getSummaryLabel(),
                panel.getPageLabel(), panel.getPrevButton(), panel.getNextButton(), COLUMNS,
                t -> new Object[]{t.route(), t.date.format(Fmt.DATE), t.time.format(Fmt.TIME), t.vehicleName,
                    Fmt.status(t.myRole), t.statusText(), "View"},
                this::matches, null, t -> onView.accept(t.tripId), panel.getStatusCombo());
    }

    public void load() {
        UserData u = Session.getCurrentUser();
        if (u != null) support.setItems(dao.listFor(u.getId()));
    }

    private boolean matches(DriverTripInfo t, String q) {
        String f = AdminListSupport.selected(panel.getStatusCombo());
        if (!q.isEmpty() && !(t.route() + " " + t.vehicleName).toLowerCase().contains(q)) return false;
        return f.isEmpty() || f.startsWith("Any") || f.equalsIgnoreCase(t.statusText());
    }
}
