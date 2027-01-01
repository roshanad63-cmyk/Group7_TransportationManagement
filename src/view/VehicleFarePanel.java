package view;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Basic route/type fare editor for staff and admin. */
public final class VehicleFarePanel extends JPanel {

    // UI-REDESIGN: Replace this basic form with the final route/type fare UI.
    private final JComboBox<String> routeCombo = new JComboBox<>();
    private final JComboBox<String> typeCombo = new JComboBox<>();
    private final JTextField fareField = new JTextField();
    private final JButton saveButton = new JButton("Save fare");
    private final JLabel statusLabel = new JLabel(" ");

    public VehicleFarePanel() {
        setLayout(new GridLayout(5, 2, 8, 8));
        add(new JLabel("Route"));
        add(routeCombo);
        add(new JLabel("Vehicle type"));
        add(typeCombo);
        add(new JLabel("Fare per seat"));
        add(fareField);
        add(new JLabel(""));
        add(saveButton);
        add(new JLabel("Status"));
        add(statusLabel);
    }

    public JComboBox<String> getRouteCombo() {
        return routeCombo;
    }

    public JComboBox<String> getTypeCombo() {
        return typeCombo;
    }

    public JTextField getFareField() {
        return fareField;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }
}
