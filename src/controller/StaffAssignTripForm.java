package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class StaffAssignTripForm extends javax.swing.JPanel {
    public StaffAssignTripForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(StaffAssignTripForm::new);
    }

    private void fill(JComboBox<String> box, java.util.List<Crew> rows, boolean open) {
        box.removeAllItems();
        for (var row : rows) box.addItem(row.toString());
        if (rows.isEmpty()) box.addItem(open ? "None available" : "Already assigned");
        box.setEnabled(open && !rows.isEmpty());
    }

    private int selected(JComboBox<String> box, java.util.List<Crew> rows) {
        return box.isEnabled() ? rows.get(box.getSelectedIndex()).id() : 0;
    }

    public Assignment assign(Window owner, Trip trip, Choices choices) {
        title.setText("Assign trip T-" + trip.id());
        DashboardDialog.value(subtitle, trip.route() + "  ·  " + trip.departure());
        fill(vehicle, choices.vehicles(), true);
        fill(driver, choices.drivers(), choices.driverOpen());
        fill(helper, choices.helpers(), choices.helperOpen());
        if (DashboardDialog.open(owner,title.getText(),this,cancel,confirm)!=1) return null;
        return new Assignment(selected(vehicle,choices.vehicles()), selected(driver,choices.drivers()),
                selected(helper,choices.helpers()));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Assign trip T-310");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Kathmandu → Pokhara · 3 Nov, 6:30 AM");
        vehicleLabel = new javax.swing.JLabel();
        vehicleLabel.setFont(new java.awt.Font("Arial", 1, 12));
        vehicleLabel.setForeground(new java.awt.Color(0x222222));
        vehicleLabel.setText("Vehicle");
        vehicle = new javax.swing.JComboBox<>();
        vehicle.setFont(new java.awt.Font("Arial", 0, 14));
        vehicle.setForeground(new java.awt.Color(0x222222));
        vehicle.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Select vehicle"}));
        driverLabel = new javax.swing.JLabel();
        driverLabel.setFont(new java.awt.Font("Arial", 1, 12));
        driverLabel.setForeground(new java.awt.Color(0x222222));
        driverLabel.setText("Driver");
        driver = new javax.swing.JComboBox<>();
        driver.setFont(new java.awt.Font("Arial", 0, 14));
        driver.setForeground(new java.awt.Color(0x222222));
        driver.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Select driver"}));
        helperLabel = new javax.swing.JLabel();
        helperLabel.setFont(new java.awt.Font("Arial", 1, 12));
        helperLabel.setForeground(new java.awt.Color(0x222222));
        helperLabel.setText("Helper");
        helper = new javax.swing.JComboBox<>();
        helper.setFont(new java.awt.Font("Arial", 0, 14));
        helper.setForeground(new java.awt.Color(0x222222));
        helper.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Select helper"}));
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Cancel");
        confirm = new javax.swing.JButton();
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setText("Assign trip");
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
                .addComponent(vehicleLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(vehicle, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(driverLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(driver, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(helperLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(helper, 374, 374, 374)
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
                    .addComponent(vehicleLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(vehicle, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(driverLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(driver, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(helperLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(helper, 36, 36, 36))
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
    private javax.swing.JLabel vehicleLabel;
    private javax.swing.JComboBox<String> vehicle;
    private javax.swing.JLabel driverLabel;
    private javax.swing.JComboBox<String> driver;
    private javax.swing.JLabel helperLabel;
    private javax.swing.JComboBox<String> helper;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
