package controller;

import dao.AdminDao;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.RouteInfo;
import model.RouteStop;
import view.RouteFormPanel;
import view.RoutesAdminPanel;

/** Admin: Routes and Fares list plus the Add / Edit route form. */
public class RoutesAdminController {

    private static final String[] COLUMNS = {"Route", "Distance", "Duration", "Stops", "Fare (Rs)", "Status", "", ""};

    private final AdminDao dao = new AdminDao();
    private final RoutesAdminPanel list;
    private final RouteFormPanel form;
    private final Runnable showList;
    private final java.util.function.Consumer<String> showForm;
    private final AdminListSupport<RouteInfo> support;
    private RouteInfo editing;

    public RoutesAdminController(RoutesAdminPanel list, RouteFormPanel form, Runnable showList,
            java.util.function.Consumer<String> showForm) {
        this.list = list;
        this.form = form;
        this.showList = showList;
        this.showForm = showForm;

        support = new AdminListSupport<>(list.getListTable(), list.getSearchField(), list.getSummaryLabel(),
                list.getPageLabel(), list.getPrevButton(), list.getNextButton(), COLUMNS,
                r -> new Object[]{r.origin + " → " + r.destination, r.distanceKm + " km", duration(r.durationMin),
                    r.stopCount, r.baseFare, AdminListSupport.cap(r.status), "Edit",
                    "ACTIVE".equals(r.status) ? "Deactivate" : "Activate"},
                this::matches, this::openForm, this::toggle, list.getStatusCombo());

        list.getAddButton().addActionListener(e -> openForm(null));
        form.getCancelButton().addActionListener(e -> showList.run());
        form.getSaveButton().addActionListener(e -> save());
    }

    /** Opens the empty add form (used by the dashboard quick actions). */
    public void openNew() {
        openForm(null);
    }

    public void load() {
        support.setItems(dao.listRoutes());
    }

    private static String duration(int min) {
        return min >= 60 ? (min / 60) + "h " + (min % 60 == 0 ? "" : (min % 60) + "m") : min + "m";
    }

    private boolean matches(RouteInfo r, String q) {
        String status = AdminListSupport.selected(list.getStatusCombo());
        if (!q.isEmpty() && !(r.origin + " " + r.destination).toLowerCase().contains(q)) return false;
        return status.isEmpty() || status.startsWith("Any") || status.equalsIgnoreCase(r.status);
    }

    private void toggle(RouteInfo r) {
        boolean deactivate = "ACTIVE".equals(r.status);
        if (!deactivate) {
            Object[] options = {"Activate", "Delete permanently", "Cancel"};
            int choice = JOptionPane.showOptionDialog(list, "Activate this route or permanently delete it?",
                    "Route status", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice == 2 || choice < 0) return;
            if (choice == 1) {
                int confirm = JOptionPane.showConfirmDialog(list,
                        "Delete " + r.origin + " → " + r.destination + "? This cannot be undone.",
                        "Delete route", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) return;
                String err = dao.deleteRoute(r.id);
                if (err != null) warn(err);
                else load();
                return;
            }
        }
        int ok = JOptionPane.showConfirmDialog(list, (deactivate ? "Deactivate " : "Activate ") + r.origin + " → "
                + r.destination + "?", "Route status", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        String err = dao.setRouteStatus(r.id, deactivate ? "INACTIVE" : "ACTIVE");
        if (err != null) {
            warn(err);
            return;
        }
        load();
    }

    // ---------- form ----------

    private void openForm(RouteInfo summary) {
        RouteInfo r = summary == null ? null : dao.findRoute(summary.id);
        if (summary != null && r == null) {
            warn("Could not load this route.");
            return;
        }
        editing = r;
        boolean isNew = r == null;
        form.getSubtitleLabel().setText(isNew ? "Add a new route." : "Edit " + r.origin + " → " + r.destination + ".");
        form.getSaveButton().setText(isNew ? "Save route" : "Save changes");
        form.getOriginField().setText(isNew ? "" : r.origin);
        form.getDestinationField().setText(isNew ? "" : r.destination);
        form.getDistanceField().setText(isNew ? "" : String.valueOf(r.distanceKm));
        form.getDurationField().setText(isNew ? "" : String.valueOf(r.durationMin));
        form.getFareField().setText(isNew ? "" : String.valueOf(r.baseFare));
        form.getStatusCombo().setSelectedItem(isNew ? "Active" : AdminListSupport.cap(r.status));
        StringBuilder sb = new StringBuilder();
        if (!isNew) {
            for (RouteStop s : r.stops) {
                sb.append(s.name).append(", ").append(s.offsetMin);
                if (s.note != null && !s.note.isEmpty()) sb.append(", ").append(s.note);
                sb.append('\n');
            }
        }
        form.getStopsArea().setText(sb.toString());
        form.getStopsArea().setCaretPosition(0);
        showForm.accept(isNew ? "Add Route" : "Edit Route");
    }

    private void save() {
        String origin = form.getOriginField().getText().trim();
        String dest = form.getDestinationField().getText().trim();
        if (origin.isEmpty() || dest.isEmpty()) {
            warn("Both the starting point and the destination are required.");
            return;
        }
        int km = number(form.getDistanceField().getText());
        int min = number(form.getDurationField().getText());
        int fare = number(form.getFareField().getText());
        if (km <= 0 || min <= 0 || fare <= 0) {
            warn("Distance, duration and base fare must be whole numbers greater than 0.");
            return;
        }
        List<RouteStop> stops = new ArrayList<>();
        String bad = parseStops(form.getStopsArea().getText(), stops);
        if (bad != null) {
            warn(bad);
            return;
        }
        RouteInfo r = new RouteInfo();
        r.id = editing == null ? 0 : editing.id;
        r.origin = origin;
        r.destination = dest;
        r.distanceKm = km;
        r.durationMin = min;
        r.baseFare = fare;
        r.status = AdminListSupport.selected(form.getStatusCombo()).toUpperCase();
        r.stops = stops;
        String err = dao.saveRoute(r);
        if (err != null) {
            warn(err);
            return;
        }
        showList.run();
    }

    /** "Name, minutes, note" per line. Returns an error message, or null when fine. */
    private String parseStops(String text, List<RouteStop> out) {
        int seq = 1;
        for (String line : text.split("\\R")) {
            if (line.isBlank()) continue;
            String[] p = line.split(",", 3);
            RouteStop s = new RouteStop();
            s.seq = seq++;
            s.name = p[0].trim();
            s.offsetMin = 0;
            s.note = p.length > 2 ? p[2].trim() : "";
            if (p.length > 1) {
                try {
                    s.offsetMin = Integer.parseInt(p[1].trim());
                } catch (NumberFormatException e) {
                    return "Stop \"" + s.name + "\": minutes must be a whole number.";
                }
            }
            if (s.name.isEmpty()) return "Every stop needs a name.";
            out.add(s);
        }
        if (out.size() < 2) return "Add at least two stops: the boarding point and the final stop.";
        return null;
    }

    private static int number(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(form, m, "Routes", JOptionPane.WARNING_MESSAGE);
    }
}
