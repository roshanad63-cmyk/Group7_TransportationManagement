package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Locale;
import javax.swing.*;

/** Shared artwork drawn in logical pixels so the monitor scale applies only once. */
public enum ViewIcons implements Icon {
    DASHBOARD, VEHICLES, USERS, DRIVERS, ROUTES, TRIPS, REPORTS,
    BOOKINGS, ASSIGNMENT, SEARCH, SEARCH_SMALL(16),
    PROFILE, SETTINGS, LOGOUT, NOTIFICATIONS, BELL(16), ADD(16), ADD_VEHICLE(20);

    private final int size;

    ViewIcons() { this(24); }
    ViewIcons(int size) { this.size = size; }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }

    @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(c != null && c.getFont() != null && c.getFont().isBold()
                ? new Color(30, 30, 30) : new Color(104, 104, 104));
        switch (this) {
            case DASHBOARD -> {
                for (int left : new int[]{2, 14})
                    for (int top : new int[]{2, 14})
                        g.drawRoundRect(left, top, 8, 8, 3, 3);
            }
            case BOOKINGS -> {
                var ticket = new java.awt.geom.Path2D.Double();
                ticket.moveTo(2, 5);
                ticket.lineTo(22, 5);
                ticket.lineTo(22, 10);
                ticket.curveTo(19, 10, 19, 14, 22, 14);
                ticket.lineTo(22, 19);
                ticket.lineTo(2, 19);
                ticket.lineTo(2, 14);
                ticket.curveTo(5, 14, 5, 10, 2, 10);
                ticket.closePath();
                g.draw(ticket);
                g.drawLine(9, 6, 9, 8);
                g.drawLine(9, 12, 9, 12);
                g.drawLine(9, 16, 9, 18);
            }
            case ASSIGNMENT -> {
                g.drawRoundRect(8, 2, 8, 4, 2, 2);
                g.drawPolyline(new int[]{8, 4, 4, 20, 20, 16},
                        new int[]{4, 4, 22, 22, 4, 4}, 6);
                for (int row = 10; row <= 18; row += 4) {
                    g.fillOval(7, row - 1, 2, 2);
                    g.drawLine(12, row, 16, row);
                }
            }
            case SEARCH, SEARCH_SMALL -> {
                g.drawOval(3, 3, 14, 14);
                g.drawLine(15, 15, 21, 21);
            }
            case VEHICLES -> {
                g.drawRoundRect(4, 2, 16, 18, 6, 6);
                g.drawLine(4, 6, 20, 6);
                g.drawLine(4, 13, 20, 13);
                g.drawLine(12, 6, 12, 13);
                for (int side : new int[]{7, 17}) {
                    g.fillOval(side - 1, 15, 2, 2);
                    g.drawLine(side, 20, side, 22);
                }
            }
            case PROFILE, USERS -> {
                int center = this == PROFILE ? 12 : 9;
                g.drawOval(center - 4, 2, 8, 8);
                g.drawArc(center - 7, 13, 14, 16, 0, 180);
                if (this == USERS) {
                    g.drawArc(12, 2, 8, 8, -65, 130);
                    g.drawArc(9, 13, 13, 16, 0, 65);
                }
            }
            case DRIVERS -> {
                g.drawOval(2, 2, 20, 20);
                g.drawOval(10, 10, 4, 4);
                g.drawLine(3, 9, 10, 11);
                g.drawLine(21, 9, 14, 11);
                g.drawLine(12, 14, 12, 22);
            }
            case ROUTES -> {
                var pin = new java.awt.geom.Path2D.Double();
                pin.moveTo(12, 22);
                pin.curveTo(9, 19, 4, 14, 4, 10);
                pin.curveTo(4, -1, 20, -1, 20, 10);
                pin.curveTo(20, 14, 15, 19, 12, 22);
                g.draw(pin);
                g.drawOval(9, 7, 6, 6);
            }
            case TRIPS -> {
                g.drawRoundRect(3, 4, 18, 18, 4, 4);
                g.drawLine(3, 10, 21, 10);
                g.drawLine(8, 2, 8, 6);
                g.drawLine(16, 2, 16, 6);
            }
            case REPORTS -> {
                g.drawLine(3, 3, 3, 21);
                g.drawLine(3, 21, 22, 21);
                g.drawLine(8, 16, 8, 10);
                g.drawLine(13, 16, 13, 4);
                g.drawLine(18, 16, 18, 8);
            }
            case SETTINGS -> {
                g.drawOval(7, 7, 10, 10);
                for (int i = 0; i < 8; i++) {
                    g.drawLine(12, 1, 12, 3);
                    g.rotate(Math.PI / 4, 12, 12);
                }
            }
            case LOGOUT -> {
                g.drawPolyline(new int[]{10,3,3,10}, new int[]{3,3,21,21}, 4);
                g.setColor(new Color(198, 39, 42));
                g.drawLine(10, 12, 21, 12);
                g.drawPolyline(new int[]{16,21,16}, new int[]{7,12,17}, 3);
            }
            case BELL, NOTIFICATIONS -> {
                g.drawArc(5, 3, 14, 14, 0, 180);
                g.drawPolyline(new int[]{5,5,3,21,19,19}, new int[]{10,14,18,18,14,10}, 6);
                g.drawArc(10, 18, 4, 4, 200, 140);
            }
            case ADD -> {
                g.setColor(Color.BLACK);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g.fill(new java.awt.geom.Rectangle2D.Double(1.5, 10.5, 21, 3));
                g.fill(new java.awt.geom.Rectangle2D.Double(10.5, 1.5, 3, 21));
            }
            case ADD_VEHICLE -> {
                g.setColor(Color.BLACK);
                g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(2, 12, 22, 12);
                g.drawLine(12, 2, 12, 22);
            }
        }
        g.dispose();
    }


    public static void configureMenu(JPanel menu, JLabel logo, JButton active) {
        for (Component item : menu.getComponents()) {
            if (item instanceof JButton button) {
                button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
                button.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 6));
                button.setBackground(button == active ? new Color(255, 133, 169) : Color.WHITE);
                button.setOpaque(true);
                button.setText(button.getText().strip());
                button.setIconTextGap(14);
            }
        }
        configureLogo(logo);
    }

    public static void configureLogo(JLabel logo) {
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        java.net.URL resource = ViewIcons.class.getResource("/view/gati-hd.png");
        if (resource == null) return; // Keep the original form icon as a fallback.
        ImageIcon source = new ImageIcon(resource);
        if (source.getIconWidth() <= 0) return;
        // Let Java2D scale the original directly to the monitor's pixel density.
        logo.setIcon(new Icon() {
            public int getIconWidth() { return 129; }
            public int getIconHeight() { return 54; }
            public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
                Graphics2D draw = (Graphics2D) g.create();
                draw.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                draw.drawImage(source.getImage(), x, y, getIconWidth(), getIconHeight(), c);
                draw.dispose();
            }
        });
    }

    /** Call on the Swing event thread when the signed-in user or their photo changes. */
    public static void setUserProfile(JLabel nameLabel, JLabel roleLabel, JLabel avatar,
                               String displayName, String role, BufferedImage photo) {
        String name = displayName == null || displayName.isBlank() ? "Guest" : displayName.strip();
        String title = role == null ? "" : role.strip();
        nameLabel.setText(name);
        nameLabel.setToolTipText(name);
        roleLabel.setText(title);
        roleLabel.setToolTipText(title);
        avatar.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        avatar.setIcon(new Avatar(name, photo));
        avatar.getAccessibleContext().setAccessibleName(name);
    }

    private static class Avatar implements Icon {
        private static final int SIZE = 48;
        private final String initials;
        private final BufferedImage photo;

        Avatar(String name, BufferedImage photo) {
            this.photo = photo;
            String[] parts = name.split("\\s+");
            String first = Character.toString(parts[0].codePointAt(0));
            String last = parts.length > 1 ? Character.toString(parts[parts.length - 1].codePointAt(0)) : "";
            initials = (first + last).toUpperCase(Locale.ROOT);
        }

        public int getIconWidth() { return SIZE; }
        public int getIconHeight() { return SIZE; }

        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D draw = (Graphics2D) g.create();
            draw.translate(x, y);
            draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (photo != null) {
                double scale = (double) SIZE / Math.min(photo.getWidth(), photo.getHeight());
                double width = photo.getWidth() * scale;
                double height = photo.getHeight() * scale;
                draw.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                draw.setPaint(new java.awt.TexturePaint(photo, new java.awt.geom.Rectangle2D.Double(
                        (SIZE - width) / 2, (SIZE - height) / 2, width, height)));
            } else {
                draw.setColor(new Color(255, 133, 169));
            }
            draw.fillOval(0, 0, SIZE, SIZE);
            if (photo == null) {
                draw.setColor(Color.DARK_GRAY);
                draw.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 18));
                var metrics = draw.getFontMetrics();
                draw.drawString(initials, (SIZE - metrics.stringWidth(initials)) / 2,
                        (SIZE - metrics.getHeight()) / 2 + metrics.getAscent());
            }
            draw.dispose();
        }
    }
}
