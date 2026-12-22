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
import java.time.format.DateTimeFormatter;
import java.util.Locale;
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

/**
 * Pop-up used by the Manage Staff page to add, edit or view one staff member.
 * It only handles the fields; the real checking and saving is done by the
 * {@link Saver} that the controller passes in, so errors (for example a
 * duplicate email) can be shown here while the dialog stays open.
 */
public class StaffFormDialog extends JDialog {

    public enum Mode { ADD, EDIT, VIEW }

    /** Saves the entered data. Returns null on success, or the error message to show. */
    public interface Saver {
        String save(StaffMember entered, String password);
    }

    private static final Color PINK = new Color(255, 132, 161);
    private static final Color BACKGROUND = new Color(255, 247, 245);
    private static final Color BORDER = new Color(232, 220, 216);
    private static final Color GRAY = new Color(102, 102, 102);
    private static final Color ERROR = new Color(176, 0, 32);
    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 12);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 12);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final Mode mode;
    private final StaffMember original;
    private final Saver saver;

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField roleField = new JTextField("Staff");
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Active", "Inactive"});
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");

    private boolean saved;
    private boolean editRequested;

    public StaffFormDialog(JFrame owner, Mode mode, StaffMember member, Saver saver) {
        super(owner, true);
        this.mode = mode;
        this.original = member;
        this.saver = saver;

        setTitle(mode == Mode.ADD ? "Add Staff" : mode == Mode.EDIT ? "Edit Staff" : "Staff Details");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(20, 24, 16, 24)));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildFields(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        if (member != null) {
            nameField.setText(member.getFullName());
            emailField.setText(member.getEmail());
            phoneField.setText(member.getPhone());
            statusBox.setSelectedItem(member.getStatusLabel());
        }
        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setLocationRelativeTo(owner);
        if (mode != Mode.VIEW) {
            nameField.requestFocusInWindow();
        }
    }

    private Component buildHeader() {
        JLabel title = new JLabel(mode == Mode.ADD ? "Add Staff" : mode == Mode.EDIT ? "Edit Staff" : "Staff Details");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        JLabel sub = new JLabel(mode == Mode.ADD ? "Create a staff account that can log in."
                : mode == Mode.EDIT ? "Update this staff member's information."
                : "Information about this staff member.");
        sub.setForeground(GRAY);
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.add(title, BorderLayout.NORTH);
        p.add(sub, BorderLayout.CENTER);
        return p;
    }

    private Component buildFields() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        int row = 0;
        row = addRow(p, row, "Full name", nameField);
        row = addRow(p, row, "Email", emailField);
        row = addRow(p, row, "Phone number", phoneField);
        roleField.setEditable(false);
        roleField.setFocusable(false);
        row = addRow(p, row, "Role", roleField);
        row = addRow(p, row, "Status", statusBox);
        if (mode == Mode.ADD) {
            row = addRow(p, row, "Temporary password", passwordField);
        }
        if (mode == Mode.VIEW) {
            JTextField joined = new JTextField(original != null && original.getJoined() != null
                    ? original.getJoined().format(DATE) : "");
            joined.setEditable(false);
            joined.setFont(FIELD_FONT);
            row = addRow(p, row, "Joined", joined);
            for (JTextField f : new JTextField[]{nameField, emailField, phoneField}) {
                f.setEditable(false);
            }
            statusBox.setEnabled(false);
        }
        errorLabel.setForeground(ERROR);
        errorLabel.setFont(FIELD_FONT);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 0, 0, 0);
        p.add(errorLabel, c);
        return p;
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

    private Component buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        if (mode == Mode.VIEW) {
            JButton edit = button("Edit", true);
            edit.addActionListener(e -> {
                editRequested = true;
                dispose();
            });
            JButton close = button("Close", false);
            close.addActionListener(e -> dispose());
            p.add(close);
            p.add(edit);
            makeDefaultOnOpen(edit);
        } else {
            JButton cancel = button("Cancel", false);
            cancel.addActionListener(e -> dispose());
            JButton save = button(mode == Mode.ADD ? "Add Staff" : "Save Changes", true);
            save.addActionListener(e -> onSave());
            p.add(cancel);
            p.add(save);
            makeDefaultOnOpen(save);
        }
        return p;
    }

    /** Lets the Enter key press this button once the dialog is shown. */
    private void makeDefaultOnOpen(JButton defaultButton) {
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                getRootPane().setDefaultButton(defaultButton);
            }
        });
    }

    /** A flat button that matches the pink "+ Add Staff" button on the page. */
    private static JButton button(String text, boolean primary) {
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

    private void onSave() {
        StaffMember entered = new StaffMember(
                nameField.getText(), emailField.getText(), phoneField.getText(),
                String.valueOf(statusBox.getSelectedItem()).toUpperCase());
        if (original != null) {
            entered.setId(original.getId());
        }
        String error = saver.save(entered, new String(passwordField.getPassword()));
        if (error == null) {
            saved = true;
            dispose();
        } else {
            errorLabel.setText("<html>" + escape(error) + "</html>");
            pack();
            setSize(Math.max(getWidth(), 420), getHeight());
        }
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** True if the data was saved successfully before the dialog closed. */
    public boolean isSaved() {
        return saved;
    }

    /** True if the user pressed Edit in the read-only details view. */
    public boolean isEditRequested() {
        return editRequested;
    }
}
