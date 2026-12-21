package view;

import javax.swing.*;
import model.DriverTripDetails;

public class PassengerDetailsPopup extends javax.swing.JPanel {
    public PassengerDetailsPopup() {
        initComponents();
    }

    static void showPassenger(java.awt.Window owner, DriverTripDetails trip, DriverTripDetails.Passenger p) {
        var popup = new PassengerDetailsPopup();
        popup.bind(trip, p);
        PassengerDialog.open(owner, "Passenger details", popup, popup.close);
    }

    void bind(DriverTripDetails trip, DriverTripDetails.Passenger p) {
        setValue(route, PassengerManifest.journey(trip));
        setValue(seat, "Seat " + p.seat());
        setValue(passenger, p.name());
        setValue(phone, PassengerManifest.display(p.phone()));
        setValue(booking, p.booking());
        notes.setText(PassengerManifest.display(p.note()));
        notes.setCaretPosition(0);
        notes.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
    }

    private static void setValue(JLabel field, String value) {
        field.putClientProperty("html.disable", true);
        field.setText(value);
        field.setToolTipText(value);
    }

    public static void main(String[] args) {
        PassengerDialog.preview(PassengerDetailsPopup::new);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(new java.awt.Color(0xffffff));
        accent = new javax.swing.JLabel();
        accent.setFont(new java.awt.Font("Arial", 0, 14));
        accent.setForeground(new java.awt.Color(0x222222));
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);
        accent.setHorizontalAlignment(0);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Passenger details");
        seat = new javax.swing.JLabel();
        seat.setFont(new java.awt.Font("Arial", 1, 16));
        seat.setForeground(new java.awt.Color(0x572037));
        seat.setBackground(new java.awt.Color(0xffdce7));
        seat.setText("Seat 1D");
        seat.setOpaque(true);
        seat.setHorizontalAlignment(0);
        route = new javax.swing.JLabel();
        route.setFont(new java.awt.Font("Arial", 0, 14));
        route.setForeground(new java.awt.Color(0x696969));
        route.setText("Kathmandu → Pokhara  ·  3 Nov 2026, 6:30 AM");
        divider = new javax.swing.JSeparator();
        passengerLabel = new javax.swing.JLabel();
        passengerLabel.setFont(new java.awt.Font("Arial", 1, 14));
        passengerLabel.setForeground(new java.awt.Color(0x696969));
        passengerLabel.setText("Passenger");
        passenger = new javax.swing.JLabel();
        passenger.setFont(new java.awt.Font("Arial", 1, 15));
        passenger.setForeground(new java.awt.Color(0x222222));
        passenger.setText("Dipak Karki");
        phoneLabel = new javax.swing.JLabel();
        phoneLabel.setFont(new java.awt.Font("Arial", 1, 14));
        phoneLabel.setForeground(new java.awt.Color(0x696969));
        phoneLabel.setText("Phone");
        phone = new javax.swing.JLabel();
        phone.setFont(new java.awt.Font("Arial", 0, 15));
        phone.setForeground(new java.awt.Color(0x222222));
        phone.setText("9860 245 777");
        bookingLabel = new javax.swing.JLabel();
        bookingLabel.setFont(new java.awt.Font("Arial", 1, 14));
        bookingLabel.setForeground(new java.awt.Color(0x696969));
        bookingLabel.setText("Booking");
        booking = new javax.swing.JLabel();
        booking.setFont(new java.awt.Font("Arial", 0, 15));
        booking.setForeground(new java.awt.Color(0x222222));
        booking.setText("GT-2044");
        notesLabel = new javax.swing.JLabel();
        notesLabel.setFont(new java.awt.Font("Arial", 1, 14));
        notesLabel.setForeground(new java.awt.Color(0x696969));
        notesLabel.setText("Notes");
        notesScroll = new javax.swing.JScrollPane();
        notes = new javax.swing.JTextArea();
        notes.setFont(new java.awt.Font("Arial", 0, 14));
        notes.setForeground(new java.awt.Color(0x222222));
        notes.setBackground(new java.awt.Color(0xfff7f5));
        notes.setText("Travelling with a child");
        notes.setEditable(false);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notesScroll.setViewportView(notes);
        status = new javax.swing.JLabel();
        status.setFont(new java.awt.Font("Arial", 1, 14));
        status.setForeground(new java.awt.Color(0x16843c));
        status.setText("Confirmed");
        close = new javax.swing.JButton();
        close.setFont(new java.awt.Font("Arial", 1, 14));
        close.setForeground(new java.awt.Color(0x222222));
        close.setBackground(new java.awt.Color(0xff85a9));
        close.setText("Close");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addComponent(accent, 0, 488, 32767))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(title, 0, 330, 32767)
                .addGap(10)
                .addComponent(seat, 100, 100, 100)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(route, 0, 440, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(divider, 0, 440, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(passengerLabel, 108, 108, 108)
                .addComponent(passenger, 0, 332, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(phoneLabel, 108, 108, 108)
                .addComponent(phone, 0, 332, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(bookingLabel, 108, 108, 108)
                .addComponent(booking, 0, 332, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(notesLabel, 0, 440, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(notesScroll, 0, 440, 32767)
                .addGap(24))
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(status, 0, 310, 32767)
                .addGap(10)
                .addComponent(close, 120, 120, 120)
                .addGap(24)));
        layout.setVerticalGroup(layout.createParallelGroup().addGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup()
                .addComponent(accent, 5, 5, 5))
            .addGap(18)
            .addGroup(layout.createParallelGroup()
                .addComponent(title, 40, 40, 40)
                .addComponent(seat, 40, 40, 40))
            .addGap(8)
            .addGroup(layout.createParallelGroup()
                .addComponent(route, 24, 24, 24))
            .addGap(16)
            .addGroup(layout.createParallelGroup()
                .addComponent(divider, 1, 1, 1))
            .addGap(14)
            .addGroup(layout.createParallelGroup()
                .addComponent(passengerLabel, 26, 26, 26)
                .addComponent(passenger, 26, 26, 26))
            .addGap(8)
            .addGroup(layout.createParallelGroup()
                .addComponent(phoneLabel, 26, 26, 26)
                .addComponent(phone, 26, 26, 26))
            .addGap(8)
            .addGroup(layout.createParallelGroup()
                .addComponent(bookingLabel, 26, 26, 26)
                .addComponent(booking, 26, 26, 26))
            .addGap(8)
            .addGroup(layout.createParallelGroup()
                .addComponent(notesLabel, 24, 24, 24))
            .addGap(6)
            .addGroup(layout.createParallelGroup()
                .addComponent(notesScroll, 0, 92, 32767))
            .addGap(18)
            .addGroup(layout.createParallelGroup()
                .addComponent(status, 38, 38, 38)
                .addComponent(close, 38, 38, 38))
            .addGap(24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel seat;
    private javax.swing.JLabel route;
    private javax.swing.JSeparator divider;
    private javax.swing.JLabel passengerLabel;
    private javax.swing.JLabel passenger;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JLabel phone;
    private javax.swing.JLabel bookingLabel;
    private javax.swing.JLabel booking;
    private javax.swing.JLabel notesLabel;
    private javax.swing.JScrollPane notesScroll;
    private javax.swing.JTextArea notes;
    private javax.swing.JLabel status;
    private javax.swing.JButton close;
    // End of variables declaration//GEN-END:variables
}
