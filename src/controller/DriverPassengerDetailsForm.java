package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class DriverPassengerDetailsForm extends javax.swing.JPanel {
    public DriverPassengerDetailsForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DriverPassengerDetailsForm::new);
    }

    public void open(Window owner, Passenger p, boolean visible) {
        DashboardDialog.value(title, p.name());
        DashboardDialog.value(subtitle, "Seat " + p.seat());
        DashboardDialog.value(booking, p.code());
        DashboardDialog.value(phone, visible ? p.phone() : "Shown after you accept");
        DashboardDialog.value(notes, p.notes());
        DashboardDialog.open(owner, title.getText(), this, cancel);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Sita Gurung");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Seat 5B");
        bookingLabel = new javax.swing.JLabel();
        bookingLabel.setFont(new java.awt.Font("Arial", 0, 13));
        bookingLabel.setForeground(new java.awt.Color(0x696969));
        bookingLabel.setText("Booking ID");
        booking = new javax.swing.JLabel();
        booking.setFont(new java.awt.Font("Arial", 1, 13));
        booking.setForeground(new java.awt.Color(0x222222));
        booking.setText("GT-2041");
        booking.setHorizontalAlignment(4);
        phoneLabel = new javax.swing.JLabel();
        phoneLabel.setFont(new java.awt.Font("Arial", 0, 13));
        phoneLabel.setForeground(new java.awt.Color(0x696969));
        phoneLabel.setText("Phone");
        phone = new javax.swing.JLabel();
        phone.setFont(new java.awt.Font("Arial", 1, 13));
        phone.setForeground(new java.awt.Color(0x222222));
        phone.setText("Shown after you accept");
        phone.setHorizontalAlignment(4);
        notesLabel = new javax.swing.JLabel();
        notesLabel.setFont(new java.awt.Font("Arial", 0, 13));
        notesLabel.setForeground(new java.awt.Color(0x696969));
        notesLabel.setText("Notes");
        notes = new javax.swing.JLabel();
        notes.setFont(new java.awt.Font("Arial", 1, 13));
        notes.setForeground(new java.awt.Color(0x222222));
        notes.setText("Window seat");
        notes.setHorizontalAlignment(4);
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
                .addComponent(bookingLabel, 98, 98, 98)
                .addComponent(booking, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(phoneLabel, 98, 98, 98)
                .addComponent(phone, 276, 276, 276)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(notesLabel, 98, 98, 98)
                .addComponent(notes, 276, 276, 276)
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
                    .addComponent(bookingLabel, 31, 31, 31)
                    .addComponent(booking, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(phoneLabel, 31, 31, 31)
                    .addComponent(phone, 31, 31, 31))
                .addGroup(layout.createParallelGroup()
                    .addComponent(notesLabel, 31, 31, 31)
                    .addComponent(notes, 31, 31, 31))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel bookingLabel;
    private javax.swing.JLabel booking;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JLabel phone;
    private javax.swing.JLabel notesLabel;
    private javax.swing.JLabel notes;
    private javax.swing.JButton cancel;
    // End of variables declaration//GEN-END:variables
}
