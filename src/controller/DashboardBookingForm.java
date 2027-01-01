package controller;

import view.*;

public class DashboardBookingForm extends javax.swing.JPanel {
    public DashboardBookingForm() {
        initComponents();
    }

    public void setBooking(String code, String status, String passenger, String journey,
            String date, String bus, String seatNumber, int amount) {
        subtitle.setText(code + "   •   " + status);
        route.setText(journey);
        traveller.setText("   Passenger    " + passenger);
        departure.setText("   Departure    " + date);
        vehicle.setText("   Vehicle    " + bus);
        seat.setText("   Seat    " + seatNumber);
        fare.setText(String.format("   Fare    Rs %,d", amount));
        for (var field : new javax.swing.JLabel[]{route, traveller, vehicle, departure}) {
            field.setToolTipText(field.getText());
        }
    }

    public void view(java.awt.Window owner) {
        confirm.setVisible(false);
        reject.setVisible(false);
        cancel.setText("Close");
        DashboardDialog.open(owner, title.getText(), this, cancel);
    }

    public enum Decision { APPROVE, REJECT, CANCEL }

    public Decision review(java.awt.Window owner) {
        title.setText("Review booking");
        return switch (DashboardDialog.open(owner, title.getText(), this, cancel, confirm, reject)) {
            case 1 -> Decision.APPROVE;
            case 2 -> Decision.REJECT;
            default -> Decision.CANCEL;
        };
    }

    public boolean confirmDecision(java.awt.Window owner, boolean approve) {
        title.setText(approve ? "Approve booking?" : "Reject booking?");
        reject.setVisible(!approve);
        confirm.setVisible(approve);
        return DashboardDialog.open(owner, title.getText(), this, cancel, approve ? confirm : reject) == 1;
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardBookingForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        route = new javax.swing.JLabel();
        traveller = new javax.swing.JLabel();
        departure = new javax.swing.JLabel();
        vehicle = new javax.swing.JLabel();
        seat = new javax.swing.JLabel();
        fare = new javax.swing.JLabel();
        spacer = new javax.swing.JLabel();
        cancel = new javax.swing.JButton();
        reject = new javax.swing.JButton();
        confirm = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Booking details");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("GT-2041   •   Pending");

        route.setForeground(new java.awt.Color(0x222222));
        route.setFont(new java.awt.Font("Arial", 1, 18));
        route.setText("Kathmandu → Pokhara");

        traveller.setForeground(new java.awt.Color(0x222222));
        traveller.setFont(new java.awt.Font("Arial", 0, 14));
        traveller.setBackground(new java.awt.Color(0xfff7f5));
        traveller.setOpaque(true);
        traveller.setText("   Passenger    Sita Gurung");

        departure.setForeground(new java.awt.Color(0x222222));
        departure.setFont(new java.awt.Font("Arial", 0, 14));
        departure.setBackground(new java.awt.Color(0xfff7f5));
        departure.setOpaque(true);
        departure.setText("   Departure    3 Nov 2026, 6:30 AM");

        vehicle.setForeground(new java.awt.Color(0x222222));
        vehicle.setFont(new java.awt.Font("Arial", 0, 14));
        vehicle.setBackground(new java.awt.Color(0xfff7f5));
        vehicle.setOpaque(true);
        vehicle.setText("   Vehicle    Tourist Bus");

        seat.setForeground(new java.awt.Color(0x222222));
        seat.setFont(new java.awt.Font("Arial", 0, 14));
        seat.setBackground(new java.awt.Color(0xfff7f5));
        seat.setOpaque(true);
        seat.setText("   Seat    5B");

        fare.setForeground(new java.awt.Color(0x222222));
        fare.setFont(new java.awt.Font("Arial", 0, 14));
        fare.setBackground(new java.awt.Color(0xfff7f5));
        fare.setOpaque(true);
        fare.setText("   Fare    Rs 1,000");

        spacer.setText(" ");

        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setText("Cancel");
        cancel.setFocusPainted(false);
        cancel.setOpaque(true);

        reject.setBackground(new java.awt.Color(0xfff1f2));
        reject.setForeground(new java.awt.Color(0xa31437));
        reject.setFont(new java.awt.Font("Arial", 1, 14));
        reject.setText("Reject");
        reject.setFocusPainted(false);
        reject.setOpaque(true);

        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setText("Approve");
        confirm.setFocusPainted(false);
        confirm.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addComponent(accent, 0, 510, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, 0, 462, Short.MAX_VALUE)
                        .addComponent(subtitle, 0, 462, Short.MAX_VALUE)
                        .addComponent(route, 0, 462, Short.MAX_VALUE)
                        .addComponent(traveller, 0, 462, Short.MAX_VALUE)
                        .addComponent(departure, 0, 462, Short.MAX_VALUE)
                        .addComponent(vehicle, 0, 462, Short.MAX_VALUE)
                        .addComponent(seat, 0, 462, Short.MAX_VALUE)
                        .addComponent(fare, 0, 462, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 74, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(cancel, 100, 100, 100)
                            .addGap(12)
                            .addComponent(reject, 106, 106, 106)
                            .addGap(12)
                            .addComponent(confirm, 146, 146, 146)))
                    .addGap(24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addComponent(accent, 5, 5, 5)
                    .addGap(20)
                    .addComponent(title, 30, 30, 30)
                    .addGap(3)
                    .addComponent(subtitle, 22, 22, 22)
                    .addGap(18)
                    .addComponent(route, 32, 32, 32)
                    .addGap(2)
                    .addComponent(traveller, 36, 36, 36)
                    .addGap(2)
                    .addComponent(departure, 36, 36, 36)
                    .addGap(2)
                    .addComponent(vehicle, 36, 36, 36)
                    .addGap(2)
                    .addComponent(seat, 36, 36, 36)
                    .addGap(2)
                    .addComponent(fare, 36, 36, 36)
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(spacer, 1, 1, 1)
                        .addComponent(cancel, 40, 40, 40)
                        .addComponent(reject, 40, 40, 40)
                        .addComponent(confirm, 40, 40, 40))
                    .addGap(24))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel route;
    private javax.swing.JLabel traveller;
    private javax.swing.JLabel departure;
    private javax.swing.JLabel vehicle;
    private javax.swing.JLabel seat;
    private javax.swing.JLabel fare;
    private javax.swing.JLabel spacer;
    private javax.swing.JButton cancel;
    private javax.swing.JButton reject;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
