package controller;

import java.awt.Dialog;
import java.awt.Window;
import javax.swing.*;
import view.*;

/** Modal behavior shared by the dashboard's GUI Builder panels. */
public final class DashboardDialog {
    private DashboardDialog() {}

    public static void value(JLabel label, String text) {
        label.putClientProperty("html.disable", true);
        label.setText(text == null || text.isBlank() ? "—" : text);
        label.setToolTipText(label.getText());
        if (label.getHorizontalAlignment() == SwingConstants.RIGHT)
            label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
    }

    // Closing the window or pressing Escape always cancels.
    public static int open(Window owner, String title, JPanel content, JButton... actions) {
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        int[] result = {-1};
        for (int i = 0; i < actions.length; i++) {
            int choice = i;
            actions[i].addActionListener(event -> {
                result[0] = choice;
                dialog.dispose();
            });
        }
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        if (actions.length > 0) dialog.getRootPane().setDefaultButton(actions[0]);
        show(owner, dialog);
        return result[0];
    }

    public static void show(Window owner, JDialog dialog) {
        dialog.setUndecorated(true);
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(owner);
        if (!(owner instanceof RootPaneContainer root)) {
            dialog.setVisible(true);
            return;
        }
        var previous = root.getGlassPane();
        boolean visible = previous.isVisible();
        var shade = new JComponent() {
            @Override protected void paintComponent(java.awt.Graphics g) {
                g.setColor(new java.awt.Color(0,0,0,95));
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        root.setGlassPane(shade);
        shade.setVisible(true);
        try { dialog.setVisible(true); }
        finally {
            root.setGlassPane(previous);
            previous.setVisible(visible);
        }
    }

    public static void preview(java.util.function.Supplier<JPanel> create) {
        SwingUtilities.invokeLater(() -> {
            System.getProperties().putIfAbsent("flatlaf.useNativeLibrary", "false");
            com.formdev.flatlaf.FlatLightLaf.setup();
            JPanel panel = create.get();
            for (var child : panel.getComponents()) {
                if (child instanceof JButton button) {
                    button.addActionListener(e -> SwingUtilities.getWindowAncestor(panel).dispose());
                }
            }
            open(null, "Gati", panel);
        });
    }
}
