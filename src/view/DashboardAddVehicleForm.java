package view;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import model.DashboardVehicle;

public class DashboardAddVehicleForm extends JPanel {
    private DashboardVehicle result;

    public DashboardAddVehicleForm() {
        initComponents();
        nameLabel.setLabelFor(name);
        plateLabel.setLabelFor(plate);
        typeLabel.setLabelFor(type);
        capacityLabel.setLabelFor(capacity);
        statusLabel.setLabelFor(status);
        extrasLabel.setLabelFor(extras);
        title.setIcon(ViewIcons.ADD_VEHICLE);
    }

    public DashboardVehicle prompt(java.awt.Window owner, List<DashboardVehicle> vehicles) {
        var dialog = new JDialog(owner, "Add Vehicle", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(this);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getRootPane().setDefaultButton(save);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            String number = plate.getText().strip();
            if (vehicles.stream().anyMatch(v -> v.plate().equalsIgnoreCase(number))) {
                error.setText("That plate number is already registered.");
                plate.requestFocusInWindow();
                return;
            }
            try {
                result = new DashboardVehicle(0, name.getText().strip(), number, (String)type.getSelectedItem(),
                        Integer.parseInt(capacity.getText().strip()), amenities(), (String)status.getSelectedItem());
                dialog.dispose();
            } catch (NumberFormatException ex) {
                error.setText("Capacity must be a positive whole number.");
                capacity.requestFocusInWindow();
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result;
    }

    private String amenities() {
        List<String> values = new ArrayList<>();
        if (ac.isSelected()) values.add("AC");
        if (wifi.isSelected()) values.add("WiFi");
        if (charging.isSelected()) values.add("Charging");
        if (rack.isSelected()) values.add("Luggage rack");
        if (!extras.getText().isBlank()) values.add(extras.getText().strip());
        return String.join(", ", values);
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardAddVehicleForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        title = new JLabel();
        nameLabel = new JLabel();
        name = new JTextField();
        plateLabel = new JLabel();
        plate = new JTextField();
        typeLabel = new JLabel();
        type = new JComboBox<>();
        capacityLabel = new JLabel();
        capacity = new JTextField();
        statusLabel = new JLabel();
        status = new JComboBox<>();
        extrasLabel = new JLabel();
        extras = new JTextField();
        amenitiesLabel = new JLabel();
        ac = new JCheckBox();
        wifi = new JCheckBox();
        charging = new JCheckBox();
        rack = new JCheckBox();
        error = new JLabel();
        cancel = new JButton();
        save = new JButton();

        setBackground(java.awt.Color.WHITE);
        title.setFont(new java.awt.Font("Arial", 1, 24));
        title.setIcon(new ImageIcon(getClass().getResource("/view/icons/add_vehicle.png")));
        title.setText("Add Vehicle");

        nameLabel.setFont(new java.awt.Font("Arial", 1, 14));
        nameLabel.setText("Vehicle name");

        name.setFont(new java.awt.Font("Arial", 0, 15));

        plateLabel.setFont(new java.awt.Font("Arial", 1, 14));
        plateLabel.setText("Plate number");

        plate.setFont(new java.awt.Font("Arial", 0, 15));

        typeLabel.setFont(new java.awt.Font("Arial", 1, 14));
        typeLabel.setText("Type");

        type.setFont(new java.awt.Font("Arial", 0, 15));
        type.setModel(new DefaultComboBoxModel<>(new String[]{"Bus", "Minibus", "Car", "Van", "SUV"}));

        capacityLabel.setFont(new java.awt.Font("Arial", 1, 14));
        capacityLabel.setText("Seating capacity");

        capacity.setFont(new java.awt.Font("Arial", 0, 15));

        statusLabel.setFont(new java.awt.Font("Arial", 1, 14));
        statusLabel.setText("Status");

        status.setFont(new java.awt.Font("Arial", 0, 15));
        status.setModel(new DefaultComboBoxModel<>(new String[]{"Available", "Unavailable"}));

        extrasLabel.setFont(new java.awt.Font("Arial", 1, 14));
        extrasLabel.setText("Other amenities (optional)");

        extras.setFont(new java.awt.Font("Arial", 0, 15));

        amenitiesLabel.setFont(new java.awt.Font("Arial", 1, 14));
        amenitiesLabel.setText("Amenities");

        ac.setFont(new java.awt.Font("Arial", 0, 13));
        ac.setText("Air conditioning");

        wifi.setFont(new java.awt.Font("Arial", 0, 13));
        wifi.setText("WiFi");

        charging.setFont(new java.awt.Font("Arial", 0, 13));
        charging.setText("Charging ports");

        rack.setFont(new java.awt.Font("Arial", 0, 13));
        rack.setText("Luggage rack");

        error.setForeground(new java.awt.Color(0xc12026));
        error.setFont(new java.awt.Font("Arial", 0, 13));
        error.setText(" ");

        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setFont(new java.awt.Font("Arial", 1, 16));
        cancel.setText("Cancel");

        save.setBackground(new java.awt.Color(0xff85a9));
        save.setFont(new java.awt.Font("Arial", 1, 16));
        save.setText("Add Vehicle");

        GroupLayout layout = new GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addGap(18)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup()
                                .addComponent(nameLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(name, 160, 212, Short.MAX_VALUE)
                                .addComponent(typeLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(type, 160, 212, Short.MAX_VALUE)
                                .addComponent(statusLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(status, 160, 212, Short.MAX_VALUE)
                                .addComponent(amenitiesLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(ac, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(charging, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                            .addGap(18)
                            .addGroup(layout.createParallelGroup()
                                .addComponent(plateLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(plate, 160, 212, Short.MAX_VALUE)
                                .addComponent(capacityLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(capacity, 160, 212, Short.MAX_VALUE)
                                .addComponent(extrasLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(extras, 160, 212, Short.MAX_VALUE)
                                .addComponent(wifi, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addComponent(rack, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                        .addComponent(error, 0, 0, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addGap(6)
                            .addComponent(cancel, 100, 100, 100)
                            .addGap(6)
                            .addComponent(save, 150, 150, 150)))
                    .addGap(18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(title, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(nameLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(plateLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGap(5)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(name, 42, 42, 42)
                        .addComponent(plate, 42, 42, 42))
                    .addGap(12)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(typeLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(capacityLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGap(5)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(type, 42, 42, 42)
                        .addComponent(capacity, 42, 42, 42))
                    .addGap(12)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(statusLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(extrasLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGap(5)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(status, 42, 42, 42)
                        .addComponent(extras, 42, 42, 42))
                    .addGap(14)
                    .addComponent(amenitiesLabel, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addGap(4)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(ac, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(wifi, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGap(2)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(charging, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(rack, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                    .addGap(10)
                    .addComponent(error, 18, 18, 18)
                    .addGap(4)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(cancel, 40, 40, 40)
                        .addComponent(save, 40, 40, 40))
                    .addGap(16))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTextField name;
    private javax.swing.JLabel plateLabel;
    private javax.swing.JTextField plate;
    private javax.swing.JLabel typeLabel;
    private javax.swing.JComboBox<String> type;
    private javax.swing.JLabel capacityLabel;
    private javax.swing.JTextField capacity;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JComboBox<String> status;
    private javax.swing.JLabel extrasLabel;
    private javax.swing.JTextField extras;
    private javax.swing.JLabel amenitiesLabel;
    private javax.swing.JCheckBox ac;
    private javax.swing.JCheckBox wifi;
    private javax.swing.JCheckBox charging;
    private javax.swing.JCheckBox rack;
    private javax.swing.JLabel error;
    private javax.swing.JButton cancel;
    private javax.swing.JButton save;
    // End of variables declaration//GEN-END:variables
}
