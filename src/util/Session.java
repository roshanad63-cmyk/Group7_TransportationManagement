package util;

import model.UserData;

/** Holds the user who is currently logged in. */
public final class Session {

    private static UserData currentUser;

    private Session() {
    }

    public static UserData getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(UserData user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
