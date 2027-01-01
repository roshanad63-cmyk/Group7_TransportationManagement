package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Basic vehicle selection UI for booking from the compare page. */
public final class CompareBookPanel extends JPanel {

    // UI-REDESIGN: Replace this basic panel with the final compare-booking design.
    private final JComboBox<String> vehicleCombo = new JComboBox<>();
    private final JButton confirmButton = new JButton("Continue to seat selection");

    public CompareBookPanel() {
        setLayout(new BorderLayout(10, 10));
        JPanel fields = new JPanel(new GridLayout(2, 1, 8, 8));
        fields.add(new JLabel("Choose a compared vehicle"));
        fields.add(vehicleCombo);
        add(fields, BorderLayout.CENTER);
        add(confirmButton, BorderLayout.SOUTH);
    }

    public JComboBox<String> getVehicleCombo() {
        return vehicleCombo;
    }

    public JButton getConfirmButton() {
        return confirmButton;
    }
}
