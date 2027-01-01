package controller;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Date, time and money formats shared by the passenger pages. */
final class Fmt {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH);

    private Fmt() {
    }

    static String money(int amount) {
        return String.format("Rs %,d", amount);
    }

    static String status(String s) {
        return AdminListSupport.cap(s);
    }
}
