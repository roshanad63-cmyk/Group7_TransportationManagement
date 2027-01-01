package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class DriverAcceptTripForm extends javax.swing.JPanel {
    public DriverAcceptTripForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DriverAcceptTripForm::new);
    }

    public String prompt(Window owner, Trip item) {
        DashboardDialog.value(route, item.route());
        DashboardDialog.value(departure, item.departure());
        DashboardDialog.value(vehicle, item.vehicle());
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
        title.setText("Accept this trip?");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Confirm your trip assignment.");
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
        departureLabel.setText("Date");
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
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Cancel");
        confirm = new javax.swing.JButton();
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setText("Accept trip");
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
                    .addComponent(routeLabel, 31, 31, 31)
                    .addComponent(route, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(departureLabel, 31, 31, 31)
                    .addComponent(departure, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(vehicleLabel, 31, 31, 31)
                    .addComponent(vehicle, 31, 31, 31))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40)
                    .addComponent(confirm, 40, 40, 40))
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
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
