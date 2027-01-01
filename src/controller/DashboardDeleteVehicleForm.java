package controller;

import javax.swing.*;
import view.*;

public class DashboardDeleteVehicleForm extends JPanel {
    public DashboardDeleteVehicleForm() {
        initComponents();
        vehicleName.setBorder(BorderFactory.createEmptyBorder(6, 14, 0, 14));
        plateNumber.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14));
    }

    public DashboardDeleteVehicleForm(String name, String plate) {
        this();
        vehicleName.setText(name);
        vehicleName.setToolTipText(name);
        plateNumber.setText("Plate number   " + plate);
    }

    public boolean confirm(java.awt.Window owner) {
        return DashboardDialog.open(owner, "Delete vehicle", this, cancel, delete) == 1;
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardDeleteVehicleForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new JLabel();
        title = new JLabel();
        vehicleName = new JLabel();
        plateNumber = new JLabel();
        warning = new JLabel();
        cancel = new JButton();
        delete = new JButton();
        spacer = new JLabel();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setFont(new java.awt.Font("Arial", 1, 22));
        title.setText("Delete this vehicle?");

        vehicleName.setBackground(new java.awt.Color(0xfff7f5));
        vehicleName.setFont(new java.awt.Font("Arial", 1, 16));
        vehicleName.setText("Tourist Bus 1");
        vehicleName.setOpaque(true);

        plateNumber.setBackground(new java.awt.Color(0xfff7f5));
        plateNumber.setFont(new java.awt.Font("Arial", 0, 14));
        plateNumber.setText("Plate number   BA 2 KHA 4521");
        plateNumber.setOpaque(true);

        warning.setForeground(new java.awt.Color(0x707070));
        warning.setFont(new java.awt.Font("Arial", 0, 13));
        warning.setText("This removes the vehicle from the list and cannot be undone.");

        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setFont(new java.awt.Font("Arial", 1, 15));
        cancel.setText("Cancel");

        delete.setBackground(new java.awt.Color(0xc12026));
        delete.setForeground(new java.awt.Color(0xffffff));
        delete.setFont(new java.awt.Font("Arial", 1, 15));
        delete.setText("Delete vehicle");

        spacer.setBackground(new java.awt.Color(0xffffff));
        spacer.setOpaque(true);

        GroupLayout layout = new GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addComponent(accent, 0, 484, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(vehicleName, 0, 436, Short.MAX_VALUE)
                        .addComponent(plateNumber, 0, 436, Short.MAX_VALUE)
                        .addComponent(warning, 0, 436, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 174, Short.MAX_VALUE)
                            .addComponent(cancel, 100, 100, 100)
                            .addGap(12)
                            .addComponent(delete, 150, 150, 150)))
                    .addGap(24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addComponent(accent, 4, 4, 4)
                    .addGap(20)
                    .addComponent(title, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(18)
                    .addComponent(vehicleName, 36, 36, 36)
                    .addComponent(plateNumber, 36, 36, 36)
                    .addGap(14)
                    .addComponent(warning, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(18)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(spacer, 1, 1, 1)
                        .addComponent(cancel, 40, 40, 40)
                        .addComponent(delete, 40, 40, 40))
                    .addGap(22))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel vehicleName;
    private javax.swing.JLabel plateNumber;
    private javax.swing.JLabel warning;
    private javax.swing.JButton cancel;
    private javax.swing.JButton delete;
    private javax.swing.JLabel spacer;
    // End of variables declaration//GEN-END:variables
}
