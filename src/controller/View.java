package controller;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.util.function.Supplier;
import javax.swing.*;

/** One window per standalone launch. Navigation retains the original panel and its state. */
public final class View extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JPanel home;
    private JPanel details;

    private View(JPanel home) {
        super();
        this.home = home;
        setLayout(cards);
        add(home, "home");
    }

    public static void launch(Supplier<? extends JPanel> createView) {
        EventQueue.invokeLater(() -> {
            System.getProperties().putIfAbsent("flatlaf.useNativeLibrary", "false");
            FlatLightLaf.setup();
            JPanel panel = createView.get();
            String title = panel.getName();
            if (title == null) title = panel.getClass().getSimpleName().replace('_', ' ');
            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.setContentPane(new View(panel));
            frame.pack();
            Dimension screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getSize();
            frame.setSize(Math.min(frame.getWidth(), screen.width), Math.min(frame.getHeight(), screen.height));
            frame.setMinimumSize(new Dimension(Math.min(frame.getWidth(), panel.getMinimumSize().width),
                    Math.min(frame.getHeight(), panel.getMinimumSize().height)));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public static Window owner(Component panel) {
        return SwingUtilities.getWindowAncestor(panel);
    }

    public static void push(JPanel source, JPanel page) {
        if (!(source.getParent() instanceof View host)) {
            throw new IllegalStateException("The screen must be opened using View.launch.");
        }
        if (host.details != null) host.remove(host.details);
        host.details = page;
        host.add(page, "details");
        host.cards.show(host, "details");
        page.requestFocusInWindow();
    }

    public static void back(JPanel page) {
        if (page.getParent() instanceof View host && host.details == page) {
            host.cards.show(host, "home");
            host.remove(page);
            host.details = null;
            host.revalidate();
            host.repaint();
            host.home.requestFocusInWindow();
        }
    }
}