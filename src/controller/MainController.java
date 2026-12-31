package controller;

/** Launches the screens available on this feature branch. */
public final class MainController {
    private MainController() {}

    public static void open(String[] args) {
        var user = model.Session.getCurrentUser();
        String role = user == null ? (args.length == 0 ? "admin" : args[0]) : user.getRole();
        role = role.toLowerCase(java.util.Locale.ROOT);
        switch (role) {
            case "admin" -> view.Admin_Dashboard.main(args);
            case "driver", "helper" -> view.Driver_Dashboard.main(args);
            case "staff" -> view.Staff_Dashboard.main(args);
            case "passenger", "user" -> view.Passenger_Dashboard.main(args);
            default -> throw new IllegalArgumentException("Expected admin, driver, staff or passenger");
        }
    }
}
