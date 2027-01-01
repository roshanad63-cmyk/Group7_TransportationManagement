package controller;

import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/** Basic QR dialog for booking codes. */
public final class QRCodeDialog {

    private QRCodeDialog() {
    }

    public static void show(Component parent, String code) {
        if (code == null || code.isBlank()) return;
        BufferedImage qr = QRCodeUtil.generate(code, 220);
        JLabel image = new JLabel(new ImageIcon(qr));
        JLabel text = new JLabel("Booking code: " + code);
        JButton close = new JButton("Close");
        JPanel content = new JPanel(new java.awt.BorderLayout(8, 8));
        content.add(image, java.awt.BorderLayout.CENTER);
        content.add(text, java.awt.BorderLayout.NORTH);
        content.add(close, java.awt.BorderLayout.SOUTH);
        JDialog dialog = new JDialog((Window) JOptionPane.getFrameForComponent(parent),
                "Booking QR code", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        close.addActionListener(e -> dialog.dispose());
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
