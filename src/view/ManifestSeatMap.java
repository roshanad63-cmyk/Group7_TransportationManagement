package view;

import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import model.DriverTripDetails;
import model.DriverTripDetails.Passenger;

/** The form shows the bus preview. The vehicle capacity determines the live rows. */
public class ManifestSeatMap extends JPanel {
    public ManifestSeatMap() {
        initComponents();
        setBorder(BorderFactory.createLineBorder(PassengerManifest.LINE));
    }

    ManifestSeatMap(DriverTripDetails trip, List<DriverTripDetails.Seat> seats,
                    List<Passenger> matches, Consumer<Passenger> open) {
        this();
        heading.setText(trip.vehicle() + "  ·  " + trip.capacity() + " seats");
        grid.removeAll();
        grid.setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(478, 92 + 42 * seats.stream().mapToInt(DriverTripDetails.Seat::row).max().orElse(0)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 3, 2, 3);
        for (var seat : seats) {
            var p = seat.passenger();
            boolean note = p != null && p.note() != null && !p.note().isBlank();
            var button = new JButton(seat.label()) {
                @Override protected void paintComponent(Graphics graphics) {
                    super.paintComponent(graphics);
                    if (note) {
                        graphics.setColor(new Color(0xb71546));
                        graphics.fillOval(getWidth() - 9, 4, 5, 5);
                    }
                }
            };
            button.setPreferredSize(new Dimension(40, 38));
            button.setMinimumSize(button.getPreferredSize());
            // 1A and 1C are the editable empty and booked style samples.
            JLabel sample = p == null ? seat1A : seat1C;
            button.setFont(sample.getFont());
            button.setForeground(sample.getForeground());
            button.setMargin(new Insets(0, 0, 0, 0));
            button.setBackground(sample.getBackground());
            button.setBorder(sample.getBorder());
            boolean active = p != null && matches.contains(p);
            button.setFocusable(active);
            button.setToolTipText(seat.label() + (p == null ? ", empty" : note ? ", booked with notes" : ", booked"));
            if (active) {
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                button.addActionListener(e -> open.accept(p));
            } else {
                button.setEnabled(false);
                button.putClientProperty("FlatLaf.style", "disabledBackground: " +
                        (p == null ? "#ffffff; disabledText: #222222" : "#ffe3eb; disabledText: #ae8490"));
            }
            c.gridx = seat.column();
            c.gridy = seat.row();
            grid.add(button, c);
        }
        if (seats.stream().anyMatch(s -> s.column() == 4)) {
            c.gridx = 2;
            c.gridy = 1;
            grid.add(Box.createHorizontalStrut(28), c);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(new java.awt.Color(0xffffff));
        heading = new javax.swing.JLabel();
        heading.setFont(new java.awt.Font("Arial", 1, 16));
        heading.setForeground(new java.awt.Color(0x222222));
        heading.setText("Tourist Bus  ·  40 seats");
        front = new javax.swing.JLabel();
        front.setFont(new java.awt.Font("Arial", 0, 12));
        front.setForeground(new java.awt.Color(0x696969));
        front.setText("Front");
        driver = new javax.swing.JLabel();
        driver.setFont(new java.awt.Font("Arial", 0, 12));
        driver.setForeground(new java.awt.Color(0x696969));
        driver.setText("Driver");
        driver.setHorizontalAlignment(4);

        grid = new javax.swing.JPanel();
        grid.setBackground(java.awt.Color.WHITE);
        grid.setLayout(new java.awt.GridLayout(10, 5, 6, 4));
        seat1A = new javax.swing.JLabel("1A", 0);
        seat1A.setFont(new java.awt.Font("Arial", 1, 12));
        seat1A.setBackground(new java.awt.Color(0xffffff));
        seat1A.setOpaque(true);
        seat1A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat1A);
        seat1B = new javax.swing.JLabel("1B", 0);
        seat1B.setFont(new java.awt.Font("Arial", 1, 12));
        seat1B.setBackground(new java.awt.Color(0xffffff));
        seat1B.setOpaque(true);
        seat1B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat1B);
        seat1_ = new javax.swing.JLabel("", 0);
        seat1_.setFont(new java.awt.Font("Arial", 1, 12));
        seat1_.setBackground(new java.awt.Color(0xffffff));
        seat1_.setOpaque(true);
        grid.add(seat1_);
        seat1C = new javax.swing.JLabel("1C", 0);
        seat1C.setFont(new java.awt.Font("Arial", 1, 12));
        seat1C.setBackground(new java.awt.Color(0xffe3eb));
        seat1C.setOpaque(true);
        seat1C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat1C);
        seat1D = new javax.swing.JLabel("1D", 0);
        seat1D.setFont(new java.awt.Font("Arial", 1, 12));
        seat1D.setBackground(new java.awt.Color(0xffe3eb));
        seat1D.setOpaque(true);
        seat1D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat1D);
        seat2A = new javax.swing.JLabel("2A", 0);
        seat2A.setFont(new java.awt.Font("Arial", 1, 12));
        seat2A.setBackground(new java.awt.Color(0xffe3eb));
        seat2A.setOpaque(true);
        seat2A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat2A);
        seat2B = new javax.swing.JLabel("2B", 0);
        seat2B.setFont(new java.awt.Font("Arial", 1, 12));
        seat2B.setBackground(new java.awt.Color(0xffffff));
        seat2B.setOpaque(true);
        seat2B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat2B);
        seat2_ = new javax.swing.JLabel("", 0);
        seat2_.setFont(new java.awt.Font("Arial", 1, 12));
        seat2_.setBackground(new java.awt.Color(0xffffff));
        seat2_.setOpaque(true);
        grid.add(seat2_);
        seat2C = new javax.swing.JLabel("2C", 0);
        seat2C.setFont(new java.awt.Font("Arial", 1, 12));
        seat2C.setBackground(new java.awt.Color(0xffffff));
        seat2C.setOpaque(true);
        seat2C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat2C);
        seat2D = new javax.swing.JLabel("2D", 0);
        seat2D.setFont(new java.awt.Font("Arial", 1, 12));
        seat2D.setBackground(new java.awt.Color(0xffffff));
        seat2D.setOpaque(true);
        seat2D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat2D);
        seat3A = new javax.swing.JLabel("3A", 0);
        seat3A.setFont(new java.awt.Font("Arial", 1, 12));
        seat3A.setBackground(new java.awt.Color(0xffffff));
        seat3A.setOpaque(true);
        seat3A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat3A);
        seat3B = new javax.swing.JLabel("3B", 0);
        seat3B.setFont(new java.awt.Font("Arial", 1, 12));
        seat3B.setBackground(new java.awt.Color(0xffe3eb));
        seat3B.setOpaque(true);
        seat3B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat3B);
        seat3_ = new javax.swing.JLabel("", 0);
        seat3_.setFont(new java.awt.Font("Arial", 1, 12));
        seat3_.setBackground(new java.awt.Color(0xffffff));
        seat3_.setOpaque(true);
        grid.add(seat3_);
        seat3C = new javax.swing.JLabel("3C", 0);
        seat3C.setFont(new java.awt.Font("Arial", 1, 12));
        seat3C.setBackground(new java.awt.Color(0xffffff));
        seat3C.setOpaque(true);
        seat3C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat3C);
        seat3D = new javax.swing.JLabel("3D", 0);
        seat3D.setFont(new java.awt.Font("Arial", 1, 12));
        seat3D.setBackground(new java.awt.Color(0xffffff));
        seat3D.setOpaque(true);
        seat3D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat3D);
        seat4A = new javax.swing.JLabel("4A", 0);
        seat4A.setFont(new java.awt.Font("Arial", 1, 12));
        seat4A.setBackground(new java.awt.Color(0xffe3eb));
        seat4A.setOpaque(true);
        seat4A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat4A);
        seat4B = new javax.swing.JLabel("4B", 0);
        seat4B.setFont(new java.awt.Font("Arial", 1, 12));
        seat4B.setBackground(new java.awt.Color(0xffffff));
        seat4B.setOpaque(true);
        seat4B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat4B);
        seat4_ = new javax.swing.JLabel("", 0);
        seat4_.setFont(new java.awt.Font("Arial", 1, 12));
        seat4_.setBackground(new java.awt.Color(0xffffff));
        seat4_.setOpaque(true);
        grid.add(seat4_);
        seat4C = new javax.swing.JLabel("4C", 0);
        seat4C.setFont(new java.awt.Font("Arial", 1, 12));
        seat4C.setBackground(new java.awt.Color(0xffe3eb));
        seat4C.setOpaque(true);
        seat4C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat4C);
        seat4D = new javax.swing.JLabel("4D", 0);
        seat4D.setFont(new java.awt.Font("Arial", 1, 12));
        seat4D.setBackground(new java.awt.Color(0xffffff));
        seat4D.setOpaque(true);
        seat4D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat4D);
        seat5A = new javax.swing.JLabel("5A", 0);
        seat5A.setFont(new java.awt.Font("Arial", 1, 12));
        seat5A.setBackground(new java.awt.Color(0xffe3eb));
        seat5A.setOpaque(true);
        seat5A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat5A);
        seat5B = new javax.swing.JLabel("5B", 0);
        seat5B.setFont(new java.awt.Font("Arial", 1, 12));
        seat5B.setBackground(new java.awt.Color(0xffe3eb));
        seat5B.setOpaque(true);
        seat5B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat5B);
        seat5_ = new javax.swing.JLabel("", 0);
        seat5_.setFont(new java.awt.Font("Arial", 1, 12));
        seat5_.setBackground(new java.awt.Color(0xffffff));
        seat5_.setOpaque(true);
        grid.add(seat5_);
        seat5C = new javax.swing.JLabel("5C", 0);
        seat5C.setFont(new java.awt.Font("Arial", 1, 12));
        seat5C.setBackground(new java.awt.Color(0xffe3eb));
        seat5C.setOpaque(true);
        seat5C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat5C);
        seat5D = new javax.swing.JLabel("5D", 0);
        seat5D.setFont(new java.awt.Font("Arial", 1, 12));
        seat5D.setBackground(new java.awt.Color(0xffe3eb));
        seat5D.setOpaque(true);
        seat5D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat5D);
        seat6A = new javax.swing.JLabel("6A", 0);
        seat6A.setFont(new java.awt.Font("Arial", 1, 12));
        seat6A.setBackground(new java.awt.Color(0xffe3eb));
        seat6A.setOpaque(true);
        seat6A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat6A);
        seat6B = new javax.swing.JLabel("6B", 0);
        seat6B.setFont(new java.awt.Font("Arial", 1, 12));
        seat6B.setBackground(new java.awt.Color(0xffe3eb));
        seat6B.setOpaque(true);
        seat6B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat6B);
        seat6_ = new javax.swing.JLabel("", 0);
        seat6_.setFont(new java.awt.Font("Arial", 1, 12));
        seat6_.setBackground(new java.awt.Color(0xffffff));
        seat6_.setOpaque(true);
        grid.add(seat6_);
        seat6C = new javax.swing.JLabel("6C", 0);
        seat6C.setFont(new java.awt.Font("Arial", 1, 12));
        seat6C.setBackground(new java.awt.Color(0xffe3eb));
        seat6C.setOpaque(true);
        seat6C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat6C);
        seat6D = new javax.swing.JLabel("6D", 0);
        seat6D.setFont(new java.awt.Font("Arial", 1, 12));
        seat6D.setBackground(new java.awt.Color(0xffffff));
        seat6D.setOpaque(true);
        seat6D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat6D);
        seat7A = new javax.swing.JLabel("7A", 0);
        seat7A.setFont(new java.awt.Font("Arial", 1, 12));
        seat7A.setBackground(new java.awt.Color(0xffe3eb));
        seat7A.setOpaque(true);
        seat7A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat7A);
        seat7B = new javax.swing.JLabel("7B", 0);
        seat7B.setFont(new java.awt.Font("Arial", 1, 12));
        seat7B.setBackground(new java.awt.Color(0xffe3eb));
        seat7B.setOpaque(true);
        seat7B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat7B);
        seat7_ = new javax.swing.JLabel("", 0);
        seat7_.setFont(new java.awt.Font("Arial", 1, 12));
        seat7_.setBackground(new java.awt.Color(0xffffff));
        seat7_.setOpaque(true);
        grid.add(seat7_);
        seat7C = new javax.swing.JLabel("7C", 0);
        seat7C.setFont(new java.awt.Font("Arial", 1, 12));
        seat7C.setBackground(new java.awt.Color(0xffffff));
        seat7C.setOpaque(true);
        seat7C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat7C);
        seat7D = new javax.swing.JLabel("7D", 0);
        seat7D.setFont(new java.awt.Font("Arial", 1, 12));
        seat7D.setBackground(new java.awt.Color(0xffe3eb));
        seat7D.setOpaque(true);
        seat7D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat7D);
        seat8A = new javax.swing.JLabel("8A", 0);
        seat8A.setFont(new java.awt.Font("Arial", 1, 12));
        seat8A.setBackground(new java.awt.Color(0xffe3eb));
        seat8A.setOpaque(true);
        seat8A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat8A);
        seat8B = new javax.swing.JLabel("8B", 0);
        seat8B.setFont(new java.awt.Font("Arial", 1, 12));
        seat8B.setBackground(new java.awt.Color(0xffffff));
        seat8B.setOpaque(true);
        seat8B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat8B);
        seat8_ = new javax.swing.JLabel("", 0);
        seat8_.setFont(new java.awt.Font("Arial", 1, 12));
        seat8_.setBackground(new java.awt.Color(0xffffff));
        seat8_.setOpaque(true);
        grid.add(seat8_);
        seat8C = new javax.swing.JLabel("8C", 0);
        seat8C.setFont(new java.awt.Font("Arial", 1, 12));
        seat8C.setBackground(new java.awt.Color(0xffe3eb));
        seat8C.setOpaque(true);
        seat8C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat8C);
        seat8D = new javax.swing.JLabel("8D", 0);
        seat8D.setFont(new java.awt.Font("Arial", 1, 12));
        seat8D.setBackground(new java.awt.Color(0xffffff));
        seat8D.setOpaque(true);
        seat8D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat8D);
        seat9A = new javax.swing.JLabel("9A", 0);
        seat9A.setFont(new java.awt.Font("Arial", 1, 12));
        seat9A.setBackground(new java.awt.Color(0xffffff));
        seat9A.setOpaque(true);
        seat9A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat9A);
        seat9B = new javax.swing.JLabel("9B", 0);
        seat9B.setFont(new java.awt.Font("Arial", 1, 12));
        seat9B.setBackground(new java.awt.Color(0xffe3eb));
        seat9B.setOpaque(true);
        seat9B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat9B);
        seat9_ = new javax.swing.JLabel("", 0);
        seat9_.setFont(new java.awt.Font("Arial", 1, 12));
        seat9_.setBackground(new java.awt.Color(0xffffff));
        seat9_.setOpaque(true);
        grid.add(seat9_);
        seat9C = new javax.swing.JLabel("9C", 0);
        seat9C.setFont(new java.awt.Font("Arial", 1, 12));
        seat9C.setBackground(new java.awt.Color(0xffe3eb));
        seat9C.setOpaque(true);
        seat9C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat9C);
        seat9D = new javax.swing.JLabel("9D", 0);
        seat9D.setFont(new java.awt.Font("Arial", 1, 12));
        seat9D.setBackground(new java.awt.Color(0xffffff));
        seat9D.setOpaque(true);
        seat9D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat9D);
        seat10A = new javax.swing.JLabel("10A", 0);
        seat10A.setFont(new java.awt.Font("Arial", 1, 12));
        seat10A.setBackground(new java.awt.Color(0xffe3eb));
        seat10A.setOpaque(true);
        seat10A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat10A);
        seat10B = new javax.swing.JLabel("10B", 0);
        seat10B.setFont(new java.awt.Font("Arial", 1, 12));
        seat10B.setBackground(new java.awt.Color(0xffe3eb));
        seat10B.setOpaque(true);
        seat10B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9)));
        grid.add(seat10B);
        seat10_ = new javax.swing.JLabel("", 0);
        seat10_.setFont(new java.awt.Font("Arial", 1, 12));
        seat10_.setBackground(new java.awt.Color(0xffffff));
        seat10_.setOpaque(true);
        grid.add(seat10_);
        seat10C = new javax.swing.JLabel("10C", 0);
        seat10C.setFont(new java.awt.Font("Arial", 1, 12));
        seat10C.setBackground(new java.awt.Color(0xffffff));
        seat10C.setOpaque(true);
        seat10C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat10C);
        seat10D = new javax.swing.JLabel("10D", 0);
        seat10D.setFont(new java.awt.Font("Arial", 1, 12));
        seat10D.setBackground(new java.awt.Color(0xffffff));
        seat10D.setOpaque(true);
        seat10D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xcccccc)));
        grid.add(seat10D);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(heading, 0, 440, 32767)
                .addGap(18, 18, 18))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 130, 32767)
                .addComponent(front, 108, 108, 108)
                .addComponent(driver, 108, 108, 108)
                .addGap(0, 130, 32767))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 120, 32767)
                .addComponent(grid, 236, 236, 236)
                .addGap(0, 120, 32767)));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup()
                    .addComponent(heading, 24, 24, 24))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup()
                    .addComponent(front, 20, 20, 20)
                    .addComponent(driver, 20, 20, 20))
                .addGap(2, 2, 2)
                .addGroup(layout.createParallelGroup()
                    .addComponent(grid, 0, 420, 32767))
                .addGap(16, 16, 16)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel heading;
    private javax.swing.JLabel front;
    private javax.swing.JLabel driver;
    private javax.swing.JPanel grid;
    private javax.swing.JLabel seat1A;
    private javax.swing.JLabel seat1B;
    private javax.swing.JLabel seat1_;
    private javax.swing.JLabel seat1C;
    private javax.swing.JLabel seat1D;
    private javax.swing.JLabel seat2A;
    private javax.swing.JLabel seat2B;
    private javax.swing.JLabel seat2_;
    private javax.swing.JLabel seat2C;
    private javax.swing.JLabel seat2D;
    private javax.swing.JLabel seat3A;
    private javax.swing.JLabel seat3B;
    private javax.swing.JLabel seat3_;
    private javax.swing.JLabel seat3C;
    private javax.swing.JLabel seat3D;
    private javax.swing.JLabel seat4A;
    private javax.swing.JLabel seat4B;
    private javax.swing.JLabel seat4_;
    private javax.swing.JLabel seat4C;
    private javax.swing.JLabel seat4D;
    private javax.swing.JLabel seat5A;
    private javax.swing.JLabel seat5B;
    private javax.swing.JLabel seat5_;
    private javax.swing.JLabel seat5C;
    private javax.swing.JLabel seat5D;
    private javax.swing.JLabel seat6A;
    private javax.swing.JLabel seat6B;
    private javax.swing.JLabel seat6_;
    private javax.swing.JLabel seat6C;
    private javax.swing.JLabel seat6D;
    private javax.swing.JLabel seat7A;
    private javax.swing.JLabel seat7B;
    private javax.swing.JLabel seat7_;
    private javax.swing.JLabel seat7C;
    private javax.swing.JLabel seat7D;
    private javax.swing.JLabel seat8A;
    private javax.swing.JLabel seat8B;
    private javax.swing.JLabel seat8_;
    private javax.swing.JLabel seat8C;
    private javax.swing.JLabel seat8D;
    private javax.swing.JLabel seat9A;
    private javax.swing.JLabel seat9B;
    private javax.swing.JLabel seat9_;
    private javax.swing.JLabel seat9C;
    private javax.swing.JLabel seat9D;
    private javax.swing.JLabel seat10A;
    private javax.swing.JLabel seat10B;
    private javax.swing.JLabel seat10_;
    private javax.swing.JLabel seat10C;
    private javax.swing.JLabel seat10D;
    // End of variables declaration//GEN-END:variables
}
