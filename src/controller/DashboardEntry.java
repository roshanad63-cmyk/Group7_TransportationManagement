package controller;

import dao.DashboardData.Entry;
import view.*;
import javax.swing.*;

/** Shared save behavior for the three admin forms. */
public record DashboardEntry(JPanel panel, JLabel title, JLabel subtitle, JButton cancel,
        JButton confirm, JPasswordField password, JComboBox<String> role, JTextField... fields) {
    public void open(java.awt.Window owner, boolean preview, Runnable submit) {
        if (preview) subtitle.setText("Preview • Changes last for this window only.");
        var dialog = new JDialog(owner, title.getText(), java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(panel);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        cancel.addActionListener(e -> dialog.dispose());
        confirm.addActionListener(e -> submit.run());
        panel.registerKeyboardAction(e -> cancel.doClick(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        DashboardDialog.show(owner, dialog);
    }

    public Entry selected(Entry type) {
        return role == null ? type : Entry.valueOf(role.getSelectedItem().toString().toUpperCase(java.util.Locale.ROOT));
    }

    public String[] values() {
        return java.util.Arrays.stream(fields).map(f -> f.getText().strip()).toArray(String[]::new);
    }

    public String takePassword() {
        if (password == null) return "";
        char[] secret = password.getPassword();
        password.setText("");
        try { return new String(secret); }
        finally { java.util.Arrays.fill(secret, '\0'); }
    }

    public void saving(boolean busy) {
        confirm.setEnabled(!busy);
        cancel.setEnabled(!busy);
    }

    public void done() { View.owner(panel).dispose(); }
}
