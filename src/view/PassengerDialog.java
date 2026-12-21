package view;

import java.awt.Dialog;
import java.awt.Window;
import javax.swing.*;

/** Modal behavior shared by the passenger feature's GUI Builder panels. */
final class PassengerDialog {
    private PassengerDialog() {}

    // Closing the window or pressing Escape always cancels.
    static int open(Window owner, String title, JPanel content, JButton... actions) {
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
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }

    static void preview(java.util.function.Supplier<JPanel> create) {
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

