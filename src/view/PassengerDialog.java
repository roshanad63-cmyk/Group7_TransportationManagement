package view;

import java.awt.*;
import javax.swing.*;

/** A centered passenger card on desktop, anchored to the bottom on narrow windows. */
final class PassengerDialog {
    private PassengerDialog() {}

    static void open(Window owner, JPanel content, JButton close) {
        JDialog dialog = new JDialog(owner, "Passenger details", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        close.addActionListener(e -> dialog.dispose());
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.getRootPane().setDefaultButton(close);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        if (!(owner instanceof RootPaneContainer frame)) {
            dialog.setVisible(true);
            return;
        }
        var previous = frame.getGlassPane();
        var shade = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 95));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        frame.setGlassPane(shade);
        shade.setVisible(true);
        owner.validate();
        try {
            Container area = frame.getContentPane();
            if (area.getWidth() < 740) {
                dialog.setSize(area.getWidth(), dialog.getHeight());
                Point point = area.getLocationOnScreen();
                dialog.setLocation(point.x, point.y + area.getHeight() - dialog.getHeight());
            }
            dialog.setVisible(true);
        } finally {
            frame.setGlassPane(previous);
        }
    }
}
