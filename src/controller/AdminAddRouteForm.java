package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class AdminAddRouteForm extends javax.swing.JPanel {
    public AdminAddRouteForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(AdminAddRouteForm::new);
    }

    public DashboardEntry entry(Entry type, boolean preview) {
        return new DashboardEntry(this, title, subtitle, cancel, confirm, null,
                null, origin, destination, distance, duration, fare);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Add route");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Enter the route and fare.");
        originLabel = new javax.swing.JLabel();
        originLabel.setFont(new java.awt.Font("Arial", 1, 12));
        originLabel.setForeground(new java.awt.Color(0x222222));
        originLabel.setText("From");
        origin = new javax.swing.JTextField();
        origin.setFont(new java.awt.Font("Arial", 0, 14));
        origin.setForeground(new java.awt.Color(0x222222));
        destinationLabel = new javax.swing.JLabel();
        destinationLabel.setFont(new java.awt.Font("Arial", 1, 12));
        destinationLabel.setForeground(new java.awt.Color(0x222222));
        destinationLabel.setText("To");
        destination = new javax.swing.JTextField();
        destination.setFont(new java.awt.Font("Arial", 0, 14));
        destination.setForeground(new java.awt.Color(0x222222));
        distanceLabel = new javax.swing.JLabel();
        distanceLabel.setFont(new java.awt.Font("Arial", 1, 12));
        distanceLabel.setForeground(new java.awt.Color(0x222222));
        distanceLabel.setText("Distance (km)");
        distance = new javax.swing.JTextField();
        distance.setFont(new java.awt.Font("Arial", 0, 14));
        distance.setForeground(new java.awt.Color(0x222222));
        durationLabel = new javax.swing.JLabel();
        durationLabel.setFont(new java.awt.Font("Arial", 1, 12));
        durationLabel.setForeground(new java.awt.Color(0x222222));
        durationLabel.setText("Duration (minutes)");
        duration = new javax.swing.JTextField();
        duration.setFont(new java.awt.Font("Arial", 0, 14));
        duration.setForeground(new java.awt.Color(0x222222));
        fareLabel = new javax.swing.JLabel();
        fareLabel.setFont(new java.awt.Font("Arial", 1, 12));
        fareLabel.setForeground(new java.awt.Color(0x222222));
        fareLabel.setText("Fare (Rs)");
        fare = new javax.swing.JTextField();
        fare.setFont(new java.awt.Font("Arial", 0, 14));
        fare.setForeground(new java.awt.Color(0x222222));
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Cancel");
        confirm = new javax.swing.JButton();
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setText("Add route");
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
                .addComponent(originLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(origin, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(destinationLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(destination, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(distanceLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(distance, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(durationLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(duration, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(fareLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(fare, 374, 374, 374)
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
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(originLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(origin, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(destinationLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(destination, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(distanceLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(distance, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(durationLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(duration, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(fareLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(fare, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40)
                    .addComponent(confirm, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel originLabel;
    private javax.swing.JTextField origin;
    private javax.swing.JLabel destinationLabel;
    private javax.swing.JTextField destination;
    private javax.swing.JLabel distanceLabel;
    private javax.swing.JTextField distance;
    private javax.swing.JLabel durationLabel;
    private javax.swing.JTextField duration;
    private javax.swing.JLabel fareLabel;
    private javax.swing.JTextField fare;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
