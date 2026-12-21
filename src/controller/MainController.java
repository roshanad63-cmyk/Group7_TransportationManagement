package controller;

/** Launches the screens available on this feature branch. */
public final class MainController {
    private MainController() {}

    public static void open(String[] args) {
        view.Manage_Vehicle.main(args);
    }
}
