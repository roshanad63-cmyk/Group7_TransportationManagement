package view;

import dao.TripAssignmentDao.Choices;
import dao.TripAssignmentDao.Option;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.TripAssignment;

/** Pop-up to assign or edit a trip. Loading and saving is done by the controller. */
public class TripAssignmentDialog extends JDialog {

    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 12);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final Color GRAY = new Color(102, 102, 102);
    private static final DateTimeFormatter WHEN
            = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH);

    private final JComboBox<String> tripBox = new JComboBox<>();
    private final JComboBox<Option> vehicleBox = new JComboBox<>();
    private final JComboBox<Option> driverBox = new JComboBox<>();
    private final JComboBox<Option> helperBox = new JComboBox<>();
    private final JLabel tripInfo = info();
    private final JLabel vehicleInfo = info();
    private final JLabel driverInfo = info();
    private final JLabel helperInfo = info();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton save;
    private final List<TripAssignment> trips;

    public TripAssignmentDialog(JFrame owner, String title, List<TripAssignment> trips) {
        super(owner, title, true);
        this.trips = trips;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        for (TripAssignment a : trips) {
            tripBox.addItem(a.code() + "  " + a.route() + "  (" + a.departure.format(WHEN) + ")");
        }

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        int row = 0;
        row = addRow(fields, row, "Trip", tripBox, tripInfo);
        row = addRow(fields, row, "Vehicle", vehicleBox, vehicleInfo);
        row = addRow(fields, row, "Driver", driverBox, driverInfo);
        addRow(fields, row, "Helper (optional)", helperBox, helperInfo);

        vehicleBox.addActionListener(e -> describe(vehicleBox, vehicleInfo));
        driverBox.addActionListener(e -> describe(driverBox, driverInfo));
        helperBox.addActionListener(e -> describe(helperBox, helperInfo));

        JButton cancel = CrewFormDialog.button("Cancel", false);
        cancel.addActionListener(e -> dispose());
        save = CrewFormDialog.button(title.startsWith("Edit") ? "Save Changes" : "Assign Trip", true);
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

    public JComboBox<String> getTripBox() {
        return tripBox;
    }

    public JButton getSaveButton() {
        return save;
    }

    public TripAssignment selectedTrip() {
        return trips.get(tripBox.getSelectedIndex());
    }

    /** 0 when nothing is chosen. */
    public int vehicleId() {
        return id(vehicleBox);
    }

    public int driverId() {
        return id(driverBox);
    }

    public int helperId() {
        return id(helperBox);
    }

    /** Empties the lists while the choices for a trip are being loaded. */
    public void showLoading() {
        TripAssignment a = selectedTrip();
        tripInfo.setText(a.departure.format(WHEN) + ", " + a.durationMin + " min, "
                + a.booked + " seat(s) booked");
        vehicleBox.removeAllItems();
        driverBox.removeAllItems();
        helperBox.removeAllItems();
        save.setEnabled(false);
        showError(null);
    }

    public void showChoices(Choices c) {
        TripAssignment a = selectedTrip();
        fill(vehicleBox, "Select a vehicle", c.vehicles(), a.vehicleId);
        fill(driverBox, "Select a driver", c.drivers(), a.driverDeclined() ? 0 : a.driverId);
        fill(helperBox, "No helper", c.helpers(), a.helperDeclined() ? 0 : a.helperId);
        save.setEnabled(true);
        if (c.vehicles().isEmpty()) {
            showError("No suitable vehicle is free at this time.");
        } else if (c.drivers().isEmpty()) {
            showError("No driver is free at this time.");
        } else if (a.driverId != 0 && !a.driverDeclined() && driverId() != a.driverId) {
            showError(a.driverName + " is no longer available. Choose another driver.");
        } else if (a.helperId != 0 && !a.helperDeclined() && helperId() != a.helperId) {
            showError(a.helperName + " is no longer available. Choose another helper or none.");
        }
    }

    public void showError(String message) {
        errorLabel.setText(message == null ? " " : "<html><body style='width:300px'>"
                + message.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>");
        pack();
    }

    private static void fill(JComboBox<Option> box, String none, List<Option> options, int selectedId) {
        box.removeAllItems();
        box.addItem(new Option(0, none, ""));
        for (Option o : options) {
            box.addItem(o);
            if (o.id() == selectedId) {
                box.setSelectedItem(o);
            }
        }
    }

    private static int id(JComboBox<Option> box) {
        Option o = (Option) box.getSelectedItem();
        return o == null ? 0 : o.id();
    }

    private static void describe(JComboBox<Option> box, JLabel label) {
        Option o = (Option) box.getSelectedItem();
        label.setText(o == null || o.info() == null || o.info().isEmpty() ? " " : o.info());
    }

    private static JLabel info() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("Arial", Font.PLAIN, 11));
        l.setForeground(GRAY);
        return l;
    }

    private static int addRow(JPanel p, int row, String text, Component field, JLabel info) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        field.setFont(FIELD_FONT);
        field.setPreferredSize(new Dimension(320, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 0, 0, 14);
        p.add(label, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 0, 0);
        p.add(field, c);
        c.gridy = row + 1;
        c.insets = new Insets(2, 0, 4, 0);
        p.add(info, c);
        return row + 2;
    }
}
