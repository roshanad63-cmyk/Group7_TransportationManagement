package controller;

import dao.DashboardDao;
import dao.DashboardDao.*;
import dao.DashboardData;
import dao.DashboardData.Entry;
import dao.DashboardData.Page;
import dao.DashboardPreview;
import view.DashboardEntryForm;
import java.awt.event.HierarchyEvent;
import java.awt.Window;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import model.UserData;
import model.DashboardVehicle;
import view.DashboardAddVehicleForm;
import view.DashboardDeleteVehicleForm;
import view.DashboardVehiclesForm;
import util.Session;
import view.DashboardBookingForm;
import view.DashboardMessageForm;
import view.DashboardSelectionForm;

/** Standalone windows use local samples. Only a matching session loads live data. */
public final class DashboardController {
    private final JPanel panel;
    private Window frame;
    private final Consumer<Snapshot> render;
    private final DashboardData dao;
    private Snapshot current;
    private final UserData user;
    private boolean busy;

    public DashboardController(JPanel panel, String role, Consumer<Snapshot> render) {
        this.panel = panel;
        this.render = data -> {
            current = data;
            render.accept(data);
        };
        user = Session.getCurrentUser();
        dao = user == null ? new DashboardPreview(role)
                : (role.equals(user.getRole()) || role.equals("DRIVER") && "HELPER".equals(user.getRole())) ? new DashboardDao(user) : null;
        if (user == null) {
            panel.setName("Gati • " + (role.equals("USER") ? "Passenger" : role) + " dashboard (preview)");
        }
        panel.registerKeyboardAction(e -> refresh(), KeyStroke.getKeyStroke("F5"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        panel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0 || !panel.isShowing() || frame != null) return;
            frame = SwingUtilities.getWindowAncestor(panel);
            if (frame == null) return;
            if (dao == null) {
                message("Please open the dashboard for your signed-in role.");
                frame.dispose();
            } else {
                if (user != null) {
                    // Hide the design-time sample data until the first live snapshot arrives.
                    panel.setVisible(false);
                }
                refresh();
            }
        });
    }

    private <T> void run(Callable<T> task, Consumer<T> success) {
        run(task, success, this::refresh);
    }

    private <T> void run(Callable<T> task, Consumer<T> success, Runnable failure) {
        if (dao == null || busy || frame == null || !frame.isDisplayable()) return;
        if (user == null) {
            T value;
            try { value = task.call(); }
            catch (Exception ex) { message(ex.getMessage()); return; }
            success.accept(value);
            return;
        }
        if (Session.getCurrentUser() != user) {
            frame.dispose();
            return;
        }
        busy = true;
        frame.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                busy = false;
                frame.setCursor(java.awt.Cursor.getDefaultCursor());
                if (!frame.isDisplayable()) return;
                if (Session.getCurrentUser() != user) {
                    frame.dispose();
                    return;
                }
                try {
                    success.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    frame.dispose();
                } catch (ExecutionException ex) {
                    message(ex.getCause().getMessage());
                    failure.run();
                }
            }
        }.execute();
    }

    private void status(String text, boolean retry) {
        if (!(frame instanceof RootPaneContainer host)) return;
        var glass = new JPanel(new java.awt.GridBagLayout());
        glass.setBackground(new java.awt.Color(0xfff7f5));
        var box = new JPanel(new java.awt.GridLayout(0, 1, 0, 16));
        box.setOpaque(false);
        var label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        box.add(label);
        if (retry) {
            var button = new JButton("Try again");
            button.setBackground(new java.awt.Color(0xff85a9));
            button.addActionListener(e -> refresh());
            box.add(button);
        }
        glass.add(box);
        host.setGlassPane(glass);
        glass.setVisible(true);
    }

    public void passengers(Trip trip) {
        if (trip != null) run(() -> dao.passengers(trip.id()),
                data -> {
                    String role = current.user().getRole();
                    if ("DRIVER".equals(role) || "HELPER".equals(role))
                        new view.DriverPassengersForm().open(frame, trip.id(), data);
                    else new view.StaffPassengersForm().open(frame, trip.id(), data);
                });
    }

    public void pickTrip() {
        run(dao::upcoming, trips -> passengers(choose("View passengers • Choose a trip", trips)));
    }

    public void showSeat(Booking booking) {
        if (booking != null) run(() -> dao.seatMap(booking.id()),
                data -> new view.PassengerSeatMapForm().open(frame, booking, data));
    }

    public void refresh() {
        if (dao == null) return;
        if (busy || frame == null) return;
        if (user != null) status("Loading dashboard…", false);
        run(dao::load, data -> {
            if (user != null && frame instanceof RootPaneContainer host) host.getGlassPane().setVisible(false);
            render.accept(data);
            if (current != null && !panel.isVisible()) panel.setVisible(true);
            panel.revalidate();
            panel.repaint();
        }, () -> {
            status("Couldn’t load dashboard", true);
        });
    }

    public void message(String text) {
        DashboardMessageForm.showMessage(frame, text);
    }

    public void link(JLabel label, Runnable action) {
        label.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { action.run(); }
        });
    }

    // Optional sidebar bindings. Dashboards currently only connect the header bell.
    public void bindMenu(JButton refresh, JButton logout, JButton profile, JButton settings) {
        refresh.addActionListener(e -> refresh());
        logout.addActionListener(e -> {
            if (user != null && dao != null && Session.getCurrentUser() == user) Session.clear();
            frame.dispose();
        });
        profile.addActionListener(e -> edit(Entry.PROFILE));
        settings.addActionListener(e -> {
            var account = current.user();
            boolean bookings = account.isNotifyBooking(), trips = account.isNotifyTrips();
            var options = List.of("Booking notifications • " + (bookings ? "On" : "Off"),
                    "Trip notifications • " + (trips ? "On" : "Off"));
            var selected = choose("Settings • Select a preference to toggle", options);
            if (selected == null) return;
            boolean first = selected.equals(options.get(0));
            run(() -> {
                dao.preferences(first ? !bookings : bookings, first ? trips : !trips);
                return dao.load();
            }, data -> {
                render.accept(data);
                message("Notification preferences updated.");
            });
        });
    }

    public void bindBell(JLabel bell) {
        link(bell, () -> browse(Page.NOTICES));
    }

    public void browse(Page page) {
        run(() -> dao.list(page), rows -> {
            String selected = choose(page.title, rows);
            if (selected != null) message(selected.replace(" • ", "\n"));
        });
    }

    public void vehicles() {
        run(dao::vehicles, fleet -> new DashboardVehiclesForm().open(frame,
                fleet.stream().map(DashboardVehicle::summary).toList(),
                () -> addVehicle(fleet, true), index -> deleteVehicle(fleet.get(index))));
    }

    public void addVehicle() {
        run(dao::vehicles, fleet -> addVehicle(fleet, false));
    }

    private void addVehicle(List<DashboardVehicle> fleet, boolean fromList) {
        var draft = new DashboardAddVehicleForm().prompt(frame, fleet);
        if (draft == null) {
            if (fromList) SwingUtilities.invokeLater(this::vehicles);
            return;
        }
        run(() -> {
            dao.addVehicle(draft);
            return dao.load();
        }, data -> {
            render.accept(data);
            if (fromList) SwingUtilities.invokeLater(this::vehicles);
            else message(draft.name() + " (" + draft.plate() + ") added" + (user == null ? " in this preview." : "."));
        });
    }

    private void deleteVehicle(DashboardVehicle vehicle) {
        if (!new DashboardDeleteVehicleForm(vehicle.name(), vehicle.plate()).confirm(frame)) {
            SwingUtilities.invokeLater(this::vehicles);
            return;
        }
        run(() -> {
            dao.deleteVehicle(vehicle);
            return dao.load();
        }, data -> {
            render.accept(data);
            SwingUtilities.invokeLater(this::vehicles);
        });
    }

    public void compare() {
        run(() -> dao.list(Page.VEHICLES), rows -> {
            if (rows.size() < 2) {
                message("At least two vehicles are needed to compare.");
                return;
            }
            var first = choose("Choose the first vehicle", rows);
            if (first == null) return;
            var second = choose("Choose another vehicle", rows.stream().filter(v -> !v.equals(first)).toList());
            if (second != null) message(first + "\n\n" + second);
        });
    }

    public void reports() {
        if (busy || current == null) return;
        var c = current.counts();
        String summary = "Vehicles available: " + c.available() + " / " + c.vehicles();
        if ("ADMIN".equals(current.user().getRole())) {
            summary += "\nPassengers: " + c.passengers() + "\nActive routes: " + c.activeRoutes()
                    + "\nMonthly bookings: " + c.monthly() + "\nConfirmed: " + c.confirmed()
                    + "\nStaff: " + c.staff() + "    Drivers: " + c.drivers() + "    Helpers: " + c.helpers();
        } else {
            summary += "\nPending requests: " + current.bookings().size()
                    + "\nTrips needing assignment: " + current.trips().size() + "\nCrew free: " + c.free();
        }
        message(summary);
    }

    public void addTeamMember() {
        var type = choose("Select a role", List.of(Entry.STAFF, Entry.DRIVER, Entry.HELPER));
        if (type != null) edit(type);
    }

    public void edit(Entry type) {
        if (busy || current == null) return;
        if (type != Entry.PROFILE) {
            var entry = switch (type) {
                case ROUTE -> new view.AdminAddRouteForm().entry(type, user == null);
                case USER -> new view.AdminAddUserForm().entry(type, user == null);
                default -> new view.AdminAddTeamMemberForm().entry(type, user == null);
            };
            entry.open(frame, user == null, () -> save(entry.selected(type), entry.values(), entry.takePassword(),
                    entry::saving, entry::done));
            return;
        }
        var account = current.user();
        var form = new DashboardEntryForm();
        form.edit(panel, type.title, type.fields, new String[]{account.getFullName(), account.getPhone()},
                false, user == null, () -> save(type, form.values(), "", form::saving, form::done));
    }

    private void save(Entry type, String[] values, String password, Consumer<Boolean> saving, Runnable done) {
        String error = type.validate(values);
        if (error == null && user != null && type.account() && password.isBlank()) error = "Enter an initial password.";
        if (error != null) { message(error); return; }
        saving.accept(true);
        run(() -> {
            dao.save(type, values, password);
            return dao.load();
        }, data -> {
            done.run();
            render.accept(data);
        }, () -> saving.accept(false));
    }

    public void openBooking(int row) {
        if (busy) return;
        if (current != null && row >= 0 && row < current.bookings().size()) viewBooking(current.bookings().get(row));
    }

    public <T> T choose(String title, List<T> items) {
        if (items.isEmpty()) {
            message("No items available.");
            return null;
        }
        return DashboardSelectionForm.choose(frame, title, items);
    }

    private DashboardBookingForm bookingForm(Booking b) {
        var form = new DashboardBookingForm();
        form.setBooking(b.code(), b.status(), b.passenger(), b.route(), b.departure(), b.vehicle(), b.seat(), b.fare());
        return form;
    }

    public void viewBooking(Booking b) {
        new view.PassengerViewBookingForm().open(frame, b);
    }

    public void decide(Booking b, boolean approve) {
        if (busy) return;
        String reason = approve ? new view.StaffApproveBookingForm().prompt(frame, b)
                : new view.StaffRejectBookingForm().prompt(frame, b);
        if (reason == null) return;
        if (reason.length()>200) { message("Use at most 200 characters."); return; }
        run(() -> { dao.decide(b.id(), approve, reason); return dao.load(); }, render);
    }

    public void review(List<Booking> items) {
        var item = choose("Booking requests", items);
        if (item == null) return;
        switch (bookingForm(item).review(frame)) {
            case APPROVE -> decide(item, true);
            case REJECT -> decide(item, false);
            case CANCEL -> { }
        }
    }

    public void assign(Trip trip) {
        if (busy || trip == null) return;
        run(() -> dao.choices(trip), people -> {
            if (people.vehicles().isEmpty()) { message("No compatible vehicle available."); return; }
            if (people.drivers().isEmpty() && people.helpers().isEmpty()) { message("No crew available for this trip."); return; }
            var selection = new view.StaffAssignTripForm().assign(frame, trip, people);
            if (selection != null) run(() -> { dao.assign(trip, selection); return dao.load(); }, render);
        });
    }

    public void details(int tripId, Consumer<model.DriverTripDetails> show) {
        run(() -> dao.details(tripId), show);
    }

    public void respond(Trip trip, boolean accept) {
        if (busy) return;
        if (trip == null) return;
        String reason = accept ? new view.DriverAcceptTripForm().prompt(frame, trip)
                : new view.DriverRejectTripForm().prompt(frame, trip);
        if (reason == null) return;
        if (reason.length()>200) { message("Use at most 200 characters."); return; }
        run(() -> { dao.respond(trip.id(), accept, reason); return dao.load(); }, render);
    }
}
