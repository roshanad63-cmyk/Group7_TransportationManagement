package controller;

import view.PassengerManifest;

/** Launch the passenger feature without introducing a second sign-in flow. */
public final class MainController {
    private MainController() {}

    public static void open(String[] args) {
        PassengerManifest.main(args);
    }
}
