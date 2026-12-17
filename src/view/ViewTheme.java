package view;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.EventQueue;
import java.util.function.Supplier;
import javax.swing.JFrame;

/** Apply the same light theme before constructing any form launched with Run File. */
final class ViewTheme {
    private ViewTheme() {}

    static void launch(Supplier<? extends JFrame> createView) {
        EventQueue.invokeLater(() -> {
            // These forms use Swing controls and do not require native window decorations.
            System.getProperties().putIfAbsent("flatlaf.useNativeLibrary", "false");
            FlatLightLaf.setup();
            JFrame frame = createView.get();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
