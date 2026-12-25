package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.BiFunction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import model.StaffMember;

/** Pop-up to add or edit a driver or helper. Checking and saving is done by the controller. */
public class CrewFormDialog extends JDialog {

    private static final Color PINK = new Color(255, 132, 161);
    private static final Color BORDER = new Color(232, 220, 216);
    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 12);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 12);

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Driver", "Helper"});
    private final JTextField licenceField = new JTextField();
    private final JComboBox<String> availabilityBox = new JComboBox<>(new String[]{"Available", "Unavailable"});
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Active", "Inactive"});
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");
    private boolean saved;

    /**
     * @param member the person being edited, or null to add a new one
     * @param saver  saves the data and returns null, or returns an error message
     */
    public CrewFormDialog(JFrame owner, StaffMember member, BiFunction<StaffMember, String, String> saver) {
        super(owner, member == null ? "Add Driver or Helper" : "Edit Driver or Helper", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        int row = 0;
        row = addRow(fields, row, "Full name", nameField);
        row = addRow(fields, row, "Email", emailField);
        row = addRow(fields, row, "Phone number", phoneField);
        row = addRow(fields, row, "Address", addressField);
        row = addRow(fields, row, "Staff type", roleBox);
        row = addRow(fields, row, "Licence number", licenceField);
        row = addRow(fields, row, "Availability", availabilityBox);
        row = addRow(fields, row, "Account status", statusBox);
        if (member == null) {
            row = addRow(fields, row, "Temporary password", passwordField);
        }
        // Only drivers have a licence.
        roleBox.addActionListener(e -> licenceField.setEnabled(roleBox.getSelectedIndex() == 0));

        if (member != null) {
            nameField.setText(member.getFullName());
            emailField.setText(member.getEmail());
            phoneField.setText(member.getPhone());
            addressField.setText(member.getAddress());
            licenceField.setText(member.getLicenceNumber());
            roleBox.setSelectedItem(StaffMember.statusLabel(member.getRole()));
            availabilityBox.setSelectedItem(StaffMember.statusLabel(member.getAvailability()));
            statusBox.setSelectedItem(member.getStatusLabel());
        }

        JButton cancel = button("Cancel", false);
        cancel.addActionListener(e -> dispose());
        JButton save = button(member == null ? "Add" : "Save Changes", true);
        save.addActionListener(e -> {
            StaffMember entered = new StaffMember(nameField.getText(), emailField.getText(),
                    phoneField.getText(), selected(statusBox));
            entered.setAddress(addressField.getText());
            entered.setRole(selected(roleBox));
            entered.setLicenceNumber(licenceField.getText());
            entered.setAvailability(selected(availabilityBox));
            if (member != null) {
                entered.setId(member.getId());
            }
            String error = saver.apply(entered, new String(passwordField.getPassword()));
            if (error == null) {
                saved = true;
                dispose();
            } else {
                errorLabel.setText("<html><body style='width:260px'>"
                        + error.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>");
                pack();
            }
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.add(cancel);
        footer.add(save);

        errorLabel.setForeground(new Color(176, 0, 32));
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(errorLabel, BorderLayout.NORTH);
        bottom.add(footer, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(new Color(255, 247, 245));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        root.add(fields, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(owner);
    }

    private static String selected(JComboBox<String> box) {
        return String.valueOf(box.getSelectedItem()).toUpperCase();
    }

    public boolean isSaved() {
        return saved;
    }

    private int addRow(JPanel p, int row, String label, Component field) {
        JLabel l = new JLabel(label);
        l.setFont(LABEL_FONT);
        field.setFont(FIELD_FONT);
        field.setPreferredSize(new Dimension(250, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 0, 5, 14);
        p.add(l, c);
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        p.add(field, c);
        return row + 1;
    }

    /** A flat button that matches the pink "+ Add Staff" button on the page. */
    public static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBackground(primary ? PINK : Color.WHITE);
        b.setForeground(Color.BLACK);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? PINK : BORDER),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }
}
