package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class StaffApproveBookingForm extends javax.swing.JPanel {
    public StaffApproveBookingForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(StaffApproveBookingForm::new);
    }

    public String prompt(Window owner, Booking item) {
        DashboardDialog.value(route, item.route());
        DashboardDialog.value(passenger, item.passenger());
        DashboardDialog.value(seat, item.seat());
        if (DashboardDialog.open(owner, title.getText(), this, cancel, confirm) != 1) return null;
        return "";
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Approve this booking?");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("The passenger will be notified.");
        passengerLabel = new javax.swing.JLabel();
        passengerLabel.setFont(new java.awt.Font("Arial", 0, 13));
        passengerLabel.setForeground(new java.awt.Color(0x696969));
        passengerLabel.setText("Passenger");
        passenger = new javax.swing.JLabel();
        passenger.setFont(new java.awt.Font("Arial", 1, 13));
        passenger.setForeground(new java.awt.Color(0x222222));
        passenger.setText("Sita Gurung");
        passenger.setHorizontalAlignment(4);
        routeLabel = new javax.swing.JLabel();
        routeLabel.setFont(new java.awt.Font("Arial", 0, 13));
        routeLabel.setForeground(new java.awt.Color(0x696969));
        routeLabel.setText("Route");
        route = new javax.swing.JLabel();
        route.setFont(new java.awt.Font("Arial", 1, 13));
        route.setForeground(new java.awt.Color(0x222222));
        route.setText("Kathmandu → Pokhara");
        route.setHorizontalAlignment(4);
        seatLabel = new javax.swing.JLabel();
        seatLabel.setFont(new java.awt.Font("Arial", 0, 13));
        seatLabel.setForeground(new java.awt.Color(0x696969));
        seatLabel.setText("Seat");
        seat = new javax.swing.JLabel();
        seat.setFont(new java.awt.Font("Arial", 1, 13));
        seat.setForeground(new java.awt.Color(0x222222));
        seat.setText("5B");
        seat.setHorizontalAlignment(4);
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Cancel");
        confirm = new javax.swing.JButton();
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setText("Approve booking");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(title, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(subtitle, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(passengerLabel, 98, 98, 98)
                .addComponent(passenger, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(routeLabel, 98, 98, 98)
                .addComponent(route, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(seatLabel, 98, 98, 98)
                .addComponent(seat, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(96, 96, 96)
                .addComponent(cancel, 104, 104, 104)
                .addGap(10, 10, 10)
                .addComponent(confirm, 164, 164, 164)
                .addGap(28, 28, 28)));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup()
                    .addComponent(title, 28, 28, 28))
                .addGap(3, 3, 3)
                .addGroup(layout.createParallelGroup()
                    .addComponent(subtitle, 20, 20, 20))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup()
                    .addComponent(passengerLabel, 31, 31, 31)
                    .addComponent(passenger, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(routeLabel, 31, 31, 31)
                    .addComponent(route, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(seatLabel, 31, 31, 31)
                    .addComponent(seat, 31, 31, 31))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40)
                    .addComponent(confirm, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel passengerLabel;
    private javax.swing.JLabel passenger;
    private javax.swing.JLabel routeLabel;
    private javax.swing.JLabel route;
    private javax.swing.JLabel seatLabel;
    private javax.swing.JLabel seat;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
