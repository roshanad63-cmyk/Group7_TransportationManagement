package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class PassengerViewBookingForm extends javax.swing.JPanel {
    public PassengerViewBookingForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(PassengerViewBookingForm::new);
    }

    public void open(Window owner, Booking b) {
        DashboardDialog.value(title, "Booking " + b.code());
        DashboardDialog.value(subtitle, b.status());
        DashboardDialog.value(route, b.route());
        DashboardDialog.value(departure, b.departure());
        DashboardDialog.value(vehicle, b.vehicle());
        DashboardDialog.value(seat, b.seat());
        DashboardDialog.value(fare, String.format("Rs %,d", b.fare()));
        DashboardDialog.open(owner, title.getText(), this, cancel);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Booking GT-2041");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Confirmed");
        routeLabel = new javax.swing.JLabel();
        routeLabel.setFont(new java.awt.Font("Arial", 0, 13));
        routeLabel.setForeground(new java.awt.Color(0x696969));
        routeLabel.setText("Route");
        route = new javax.swing.JLabel();
        route.setFont(new java.awt.Font("Arial", 1, 13));
        route.setForeground(new java.awt.Color(0x222222));
        route.setText("Kathmandu → Pokhara");
        route.setHorizontalAlignment(4);
        departureLabel = new javax.swing.JLabel();
        departureLabel.setFont(new java.awt.Font("Arial", 0, 13));
        departureLabel.setForeground(new java.awt.Color(0x696969));
        departureLabel.setText("Departure");
        departure = new javax.swing.JLabel();
        departure.setFont(new java.awt.Font("Arial", 1, 13));
        departure.setForeground(new java.awt.Color(0x222222));
        departure.setText("3 Nov, 6:30 AM");
        departure.setHorizontalAlignment(4);
        vehicleLabel = new javax.swing.JLabel();
        vehicleLabel.setFont(new java.awt.Font("Arial", 0, 13));
        vehicleLabel.setForeground(new java.awt.Color(0x696969));
        vehicleLabel.setText("Vehicle");
        vehicle = new javax.swing.JLabel();
        vehicle.setFont(new java.awt.Font("Arial", 1, 13));
        vehicle.setForeground(new java.awt.Color(0x222222));
        vehicle.setText("Tourist Bus");
        vehicle.setHorizontalAlignment(4);
        seatLabel = new javax.swing.JLabel();
        seatLabel.setFont(new java.awt.Font("Arial", 0, 13));
        seatLabel.setForeground(new java.awt.Color(0x696969));
        seatLabel.setText("Seat");
        seat = new javax.swing.JLabel();
        seat.setFont(new java.awt.Font("Arial", 1, 13));
        seat.setForeground(new java.awt.Color(0x222222));
        seat.setText("5B");
        seat.setHorizontalAlignment(4);
        fareLabel = new javax.swing.JLabel();
        fareLabel.setFont(new java.awt.Font("Arial", 0, 13));
        fareLabel.setForeground(new java.awt.Color(0x696969));
        fareLabel.setText("Fare");
        fare = new javax.swing.JLabel();
        fare.setFont(new java.awt.Font("Arial", 1, 13));
        fare.setForeground(new java.awt.Color(0x222222));
        fare.setText("Rs 1,000");
        fare.setHorizontalAlignment(4);
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Close");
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
                .addComponent(routeLabel, 98, 98, 98)
                .addComponent(route, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(departureLabel, 98, 98, 98)
                .addComponent(departure, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(vehicleLabel, 98, 98, 98)
                .addComponent(vehicle, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(seatLabel, 98, 98, 98)
                .addComponent(seat, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(fareLabel, 98, 98, 98)
                .addComponent(fare, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(270, 270, 270)
                .addComponent(cancel, 104, 104, 104)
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
                    .addComponent(routeLabel, 31, 31, 31)
                    .addComponent(route, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(departureLabel, 31, 31, 31)
                    .addComponent(departure, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(vehicleLabel, 31, 31, 31)
                    .addComponent(vehicle, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(seatLabel, 31, 31, 31)
                    .addComponent(seat, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(fareLabel, 31, 31, 31)
                    .addComponent(fare, 31, 31, 31))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel routeLabel;
    private javax.swing.JLabel route;
    private javax.swing.JLabel departureLabel;
    private javax.swing.JLabel departure;
    private javax.swing.JLabel vehicleLabel;
    private javax.swing.JLabel vehicle;
    private javax.swing.JLabel seatLabel;
    private javax.swing.JLabel seat;
    private javax.swing.JLabel fareLabel;
    private javax.swing.JLabel fare;
    private javax.swing.JButton cancel;
    // End of variables declaration//GEN-END:variables
}
