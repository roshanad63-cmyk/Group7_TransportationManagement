package view;

import java.awt.Desktop;
import java.net.URI;
import javax.swing.*;
import model.DriverTripDetails;

public class PassengerDetailsPopup extends JPanel {
    public PassengerDetailsPopup() {
        initComponents();
        PassengerManifest.button(close, false);
        PassengerManifest.button(call, true);
        call.addActionListener(e -> dial());
    }

    static void showPassenger(java.awt.Window owner, DriverTripDetails trip, DriverTripDetails.Passenger p) {
        var popup = new PassengerDetailsPopup();
        popup.bind(trip, p);
        PassengerDialog.open(owner, popup, popup.close);
    }

    void bind(DriverTripDetails trip, DriverTripDetails.Passenger p) {
        var position = trip.seats().flatMap(seats -> seats.stream()
                .filter(s -> p.equals(s.passenger())).findFirst())
                .map(DriverTripDetails.Seat::position).orElse("Seat " + p.seat());
        setValue(seat, p.seat());
        setValue(passenger, p.name());
        setValue(side, position + "  ·  Booked");
        setValue(phone, trip.canCall() ? PassengerManifest.display(p.phone()) : "Hidden until accepted");
        setValue(booking, p.booking());
        setValue(tripId, "T-" + trip.id());
        setValue(notes, PassengerManifest.display(p.note()));
        // Keep short notes aligned with the other values. Longer notes must be readable without hovering.
        if (notes.getFontMetrics(notes.getFont()).stringWidth(notes.getText()) > 170
                || notes.getText().contains("\n")) {
            var text = new JTextArea(notes.getText());
            text.setEditable(false);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setFont(notes.getFont());
            text.setForeground(notes.getForeground());
            text.setCaretPosition(0);
            var scroll = new JScrollPane(text);
            scroll.setBorder(null);
            scroll.setPreferredSize(new java.awt.Dimension(292, 80));
            ((GroupLayout) getLayout()).replace(notes, scroll);
        }
        call.setEnabled(trip.canCall() && number().matches("[+]?[0-9]{6,15}"));
    }

    private String number() {
        return phone.getText().replaceAll("[ ()-]", "");
    }

    private void dial() {
        try {
            if (util.Session.getCurrentUser() == null) {
                call.setToolTipText("Calls are unavailable in the sample preview.");
                call.setText("Preview only");
                return;
            }
            Desktop.getDesktop().browse(URI.create("tel:" + number()));
        } catch (java.io.IOException | UnsupportedOperationException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, "No calling app available. Call " + phone.getText(),
                    "Call passenger", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void setValue(JLabel field, String value) {
        field.putClientProperty("html.disable", true);
        field.setText(value);
        field.setToolTipText(value);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            com.formdev.flatlaf.FlatLightLaf.setup();
            var trip = DriverTripDetails.sample();
            showPassenger(null, trip, trip.manifest().get(5));
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(new java.awt.Color(0xffffff));
        seat = new javax.swing.JLabel();
        seat.setFont(new java.awt.Font("Arial", 1, 17));
        seat.setForeground(new java.awt.Color(0x222222));
        seat.setBackground(new java.awt.Color(0xffe3eb));
        seat.setText("5B");
        seat.setOpaque(true);
        seat.setHorizontalAlignment(0);
        passenger = new javax.swing.JLabel();
        passenger.setFont(new java.awt.Font("Arial", 1, 22));
        passenger.setForeground(new java.awt.Color(0x222222));
        passenger.setText("Sita Gurung");
        side = new javax.swing.JLabel();
        side.setFont(new java.awt.Font("Arial", 0, 13));
        side.setForeground(new java.awt.Color(0x696969));
        side.setText("Aisle  ·  Booked");
        phoneLabel = new javax.swing.JLabel();
        phoneLabel.setFont(new java.awt.Font("Arial", 0, 14));
        phoneLabel.setForeground(new java.awt.Color(0x696969));
        phoneLabel.setText("Phone");
        phone = new javax.swing.JLabel();
        phone.setFont(new java.awt.Font("Arial", 1, 14));
        phone.setForeground(new java.awt.Color(0x222222));
        phone.setText("9812 345 678");
        phone.setHorizontalAlignment(4);
        bookingLabel = new javax.swing.JLabel();
        bookingLabel.setFont(new java.awt.Font("Arial", 0, 14));
        bookingLabel.setForeground(new java.awt.Color(0x696969));
        bookingLabel.setText("Booking ID");
        booking = new javax.swing.JLabel();
        booking.setFont(new java.awt.Font("Arial", 1, 14));
        booking.setForeground(new java.awt.Color(0x222222));
        booking.setText("GT-2041");
        booking.setHorizontalAlignment(4);
        tripIdLabel = new javax.swing.JLabel();
        tripIdLabel.setFont(new java.awt.Font("Arial", 0, 14));
        tripIdLabel.setForeground(new java.awt.Color(0x696969));
        tripIdLabel.setText("Trip");
        tripId = new javax.swing.JLabel();
        tripId.setFont(new java.awt.Font("Arial", 1, 14));
        tripId.setForeground(new java.awt.Color(0x222222));
        tripId.setText("T-310");
        tripId.setHorizontalAlignment(4);
        notesLabel = new javax.swing.JLabel();
        notesLabel.setFont(new java.awt.Font("Arial", 0, 14));
        notesLabel.setForeground(new java.awt.Color(0x696969));
        notesLabel.setText("Notes");
        notes = new javax.swing.JLabel();
        notes.setFont(new java.awt.Font("Arial", 1, 14));
        notes.setForeground(new java.awt.Color(0x222222));
        notes.setText("Window seat");
        notes.setHorizontalAlignment(4);
        close = new javax.swing.JButton();
        close.setFont(new java.awt.Font("Arial", 1, 14));
        close.setForeground(new java.awt.Color(0x222222));
        close.setBackground(new java.awt.Color(0xffffff));
        close.setText("Close");
        call = new javax.swing.JButton();
        call.setFont(new java.awt.Font("Arial", 1, 14));
        call.setForeground(new java.awt.Color(0x222222));
        call.setBackground(new java.awt.Color(0xff85a9));
        call.setText("Call passenger");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(seat, 48, 48, 48)
                .addGap(0, 324, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(passenger, 0, 372, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(side, 0, 372, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(phoneLabel, 80, 80, 80)
                .addComponent(phone, 0, 292, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(bookingLabel, 80, 80, 80)
                .addComponent(booking, 0, 292, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(tripIdLabel, 80, 80, 80)
                .addComponent(tripId, 0, 292, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(notesLabel, 80, 80, 80)
                .addComponent(notes, 0, 292, 32767)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(close, 0, 170, 32767)
                .addGap(10, 10, 10)
                .addComponent(call, 0, 192, 32767)
                .addGap(28, 28, 28)));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat, 48, 48, 48))
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup()
                    .addComponent(passenger, 28, 28, 28))
                .addGap(2, 2, 2)
                .addGroup(layout.createParallelGroup()
                    .addComponent(side, 18, 18, 18))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup()
                    .addComponent(phoneLabel, 32, 32, 32)
                    .addComponent(phone, 32, 32, 32))
                .addGroup(layout.createParallelGroup()
                    .addComponent(bookingLabel, 32, 32, 32)
                    .addComponent(booking, 32, 32, 32))
                .addGroup(layout.createParallelGroup()
                    .addComponent(tripIdLabel, 32, 32, 32)
                    .addComponent(tripId, 32, 32, 32))
                .addGroup(layout.createParallelGroup()
                    .addComponent(notesLabel, 32, 32, 32)
                    .addComponent(notes, 32, javax.swing.GroupLayout.DEFAULT_SIZE, 80))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(close, 40, 40, 40)
                    .addComponent(call, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel seat;
    private javax.swing.JLabel passenger;
    private javax.swing.JLabel side;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JLabel phone;
    private javax.swing.JLabel bookingLabel;
    private javax.swing.JLabel booking;
    private javax.swing.JLabel tripIdLabel;
    private javax.swing.JLabel tripId;
    private javax.swing.JLabel notesLabel;
    private javax.swing.JLabel notes;
    private javax.swing.JButton close;
    private javax.swing.JButton call;
    // End of variables declaration//GEN-END:variables
}
