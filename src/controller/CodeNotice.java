package controller;

import java.awt.Component;
import dao.EmailDao;
import javax.swing.JOptionPane;

/**
 * Sends a one-time code by email. If SMTP is not configured, shows the code in demo mode.
 */
public final class CodeNotice {

    private CodeNotice() {
    }

    public static void deliver(Component parent, String email, String code, String what) {
        String error = EmailDao.send(email, what, what + " for Gati:\n\n" + code
                + "\n\nThis code is valid for 15 minutes.");
        if (error == null) {
            JOptionPane.showMessageDialog(parent, "A " + what.toLowerCase()
                    + " was sent to " + email + ".", "Email sent", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(parent,
                what + " for " + email + ":\n\n" + code + "\n\nIt is valid for 15 minutes.\n"
                + "(Demo mode: " + error + ")",
                "Your code", JOptionPane.INFORMATION_MESSAGE);
    }
}
