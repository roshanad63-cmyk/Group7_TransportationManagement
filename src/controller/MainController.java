package controller;

import util.Session;
import view.PassengerManifest;
import view.Trip_Details;

/** Launch the passenger feature without introducing a second sign-in flow. */
public final class MainController {
    private MainController() {}

    public static void open(String[] args) {
        if (Session.getCurrentUser() == null) {
            Trip_Details.main(args);
        } else {
            PassengerManifest.main(args);
        }
    }
}
