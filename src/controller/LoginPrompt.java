package controller;

import java.awt.Component;
import javax.swing.JOptionPane;

/** The "Login required" dialog shown to visitors who try to book. */
public final class LoginPrompt {

    public static final int LOG_IN = 0;
    public static final int SIGN_UP = 1;
    public static final int NOT_NOW = 2;

    private LoginPrompt() {
    }

    /** Returns LOG_IN, SIGN_UP or NOT_NOW. */
    public static int show(Component parent) {
        String[] options = {"Log in", "Sign up", "Not now"};
        int choice = JOptionPane.showOptionDialog(parent,
                "Log in to book\nYou can browse routes and vehicles freely. Log in or sign up to book a seat.",
                "Login required", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        return choice == LOG_IN || choice == SIGN_UP ? choice : NOT_NOW;
    }
}
