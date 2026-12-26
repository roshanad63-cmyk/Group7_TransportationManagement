package controller;

import dao.StaffDao;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.StaffMember;
import view.CrewFormDialog;
import view.ManageDriversandHelpers;
import view.ManageStaff;

/** Makes the Drivers and Helpers page work. */
public class ManageDriversHelpersController {

    private static final String SEARCH_HINT = "Search by name and email";
    private static final String[] COLUMNS = {"Name", "Email", "Phone", "Role", "Joined", "Status"};
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final Color GRAY = new Color(102, 102, 102);

    private final ManageDriversandHelpers view;
    private final StaffDao dao = new StaffDao();
    private final JTable table;
    private final JTextField search;
    private final Timer searchTimer = new Timer(300, e -> reload());

    /** The people shown in the table, in row order. */
    private List<StaffMember> shown = new ArrayList<>();
    private boolean hintShowing = true;
    private boolean resetting;

    public ManageDriversHelpersController(ManageDriversandHelpers view) {
        this.view = view;
        this.table = view.getTable();
        this.search = view.getSearchField();
        searchTimer.setRepeats(false);

        setUpSearchAndFilters();
        setUpActions();
        setUpSidebar();
        reload();

        // Without this the search box takes focus on opening and hides its hint.
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                table.requestFocusInWindow();
            }
        });
    }

    private void setUpSearchAndFilters() {
        view.getRoleCombo().setModel(new DefaultComboBoxModel<>(
                new String[]{"All roles", "Driver", "Helper"}));
        view.getAvailabilityCombo().setModel(new DefaultComboBoxModel<>(
                new String[]{"Any availability", "Available", "Unavailable", "Inactive"}));
        view.getRoleCombo().addActionListener(e -> filterChanged());
        view.getAvailabilityCombo().addActionListener(e -> filterChanged());

        showHint();
        search.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (hintShowing) {
                    resetting = true;
                    search.setText("");
                    search.setForeground(Color.BLACK);
                    hintShowing = false;
                    resetting = false;
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (search.getText().isEmpty()) {
                    showHint();
                }
            }
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { typed(); }

            @Override
            public void removeUpdate(DocumentEvent e) { typed(); }

            @Override
            public void changedUpdate(DocumentEvent e) { typed(); }

            private void typed() {
                if (!resetting) {
                    hintShowing = false;
                    searchTimer.restart();
                }
            }
        });
        search.addActionListener(e -> filterChanged());
    }

    private void setUpActions() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        for (JComponent c : view.getAddButton()) {
            onClick(c, this::add);
        }
        JButton edit = CrewFormDialog.button("Edit", true);
        JButton delete = CrewFormDialog.button("Delete", false);
        edit.addActionListener(e -> edit());
        delete.addActionListener(e -> delete());
        view.addRowButtons(edit, delete);

        JPopupMenu menu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Edit");
        JMenuItem deleteItem = new JMenuItem("Delete");
        editItem.addActionListener(e -> edit());
        deleteItem.addActionListener(e -> delete());
        menu.add(editItem);
        menu.add(deleteItem);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { popup(e); }

            @Override
            public void mouseReleased(MouseEvent e) { popup(e); }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1
                        && table.rowAtPoint(e.getPoint()) >= 0) {
                    edit();
                }
            }

            private void popup(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (e.isPopupTrigger() && row >= 0) {
                    table.setRowSelectionInterval(row, row);
                    menu.show(table, e.getX(), e.getY());
                }
            }
        });
    }

    private void setUpSidebar() {
        for (String name : new String[]{"Dashboard", "Vehicles", "Users", "Routes & Fares",
            "Trips", "Reports", "Manage Profile", "Settings"}) {
            link(name, () -> notConnected(name));
        }
        link("Staff", () -> {
            ManageStaff next = new ManageStaff();
            next.setLocation(view.getLocation());
            next.setVisible(true);
            view.dispose();
        });
        link("Drivers & Helpers", () -> {
            resetFilters();
            reload();
        });
        link("Logout", () -> {
            if (JOptionPane.showConfirmDialog(view, "Do you want to log out?", "Logout",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                view.dispose();
            }
        });
        onClick(view.getNotificationLabel(), () -> notConnected("Notifications"));
    }

    private void link(String name, Runnable action) {
        for (JComponent c : view.getSidebarItem(name)) {
            onClick(c, action);
        }
    }

    private void onClick(JComponent c, Runnable action) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1 && c.contains(e.getPoint())) {
                    action.run();
                }
            }
        });
    }

    private void notConnected(String name) {
        JOptionPane.showMessageDialog(view, "The " + name + " page is not connected to this screen yet.",
                name, JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------- load data

    private void filterChanged() {
        if (!resetting) {
            searchTimer.stop();
            reload();
        }
    }

    private void reload() {
        reload(0);
    }

    private void reload(int selectId) {
        String keyword = hintShowing ? "" : search.getText().trim();
        try {
            shown = dao.searchCrew(keyword, choice(view.getRoleCombo().getSelectedIndex(),
                    view.getRoleCombo().getSelectedItem()), choice(view.getAvailabilityCombo().getSelectedIndex(),
                    view.getAvailabilityCombo().getSelectedItem()));
            int total = dao.countCrew();
            showRows();
            view.getSummaryLabel().setText(total == 0 ? "No drivers or helpers yet. Click + Add to create one."
                    : shown.isEmpty() ? "No matching drivers or helpers."
                    : "Showing " + shown.size() + " of " + total + " people");
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i).getId() == selectId) {
                    table.setRowSelectionInterval(i, i);
                    table.scrollRectToVisible(table.getCellRect(i, 0, true));
                }
            }
        } catch (SQLException ex) {
            shown = new ArrayList<>();
            showRows();
            view.getSummaryLabel().setText("Could not load data from the database.");
            error("Could not load drivers and helpers.\n" + ex.getMessage());
        }
    }

    /** The first item of a filter means "no filter". */
    private static String choice(int index, Object item) {
        return index <= 0 ? null : item.toString().toUpperCase();
    }

    private void showRows() {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (StaffMember m : shown) {
            boolean inactive = StaffMember.INACTIVE.equals(m.getStatus());
            model.addRow(new Object[]{m.getFullName(), m.getEmail(), m.getPhone(),
                StaffMember.statusLabel(m.getRole()),
                m.getJoined() == null ? "" : m.getJoined().format(DATE),
                inactive ? "Inactive" : StaffMember.statusLabel(m.getAvailability())});
        }
        table.setModel(model);
    }

    private void showHint() {
        resetting = true;
        search.setText(SEARCH_HINT);
        search.setForeground(GRAY);
        hintShowing = true;
        resetting = false;
    }

    private void resetFilters() {
        searchTimer.stop();
        showHint();
        resetting = true;
        view.getRoleCombo().setSelectedIndex(0);
        view.getAvailabilityCombo().setSelectedIndex(0);
        resetting = false;
    }

    // --------------------------------------------------------------- actions

    private StaffMember selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            JOptionPane.showMessageDialog(view, "Please select a driver or helper in the table first.");
            return null;
        }
        return shown.get(row);
    }

    private void add() {
        int[] newId = {0};
        CrewFormDialog dialog = new CrewFormDialog(view, null, (entered, password) -> {
            String problem = check(entered);
            if (problem == null) {
                problem = StaffValidator.validatePassword(password);
            }
            if (problem != null) {
                return problem;
            }
            try {
                newId[0] = dao.insertCrew(entered, password);
                return null;
            } catch (SQLException ex) {
                return saveError(ex);
            }
        });
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            resetFilters();
            reload(newId[0]);
            JOptionPane.showMessageDialog(view, "Added successfully.");
        }
    }

    private void edit() {
        StaffMember member = selected();
        if (member == null) {
            return;
        }
        CrewFormDialog dialog = new CrewFormDialog(view, member, (entered, password) -> {
            String problem = check(entered);
            if (problem != null) {
                return problem;
            }
            try {
                return dao.updateCrew(entered) ? null : "This person no longer exists.";
            } catch (SQLException ex) {
                return saveError(ex);
            }
        });
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            reload(member.getId());
            JOptionPane.showMessageDialog(view, "Updated successfully.");
        }
    }

    private void delete() {
        StaffMember m = selected();
        if (m == null || JOptionPane.showConfirmDialog(view,
                "Delete " + m.getFullName() + " (" + m.getEmail() + ")?\nThis cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean deleted = dao.deleteCrew(m.getId());
            reload();
            JOptionPane.showMessageDialog(view, deleted ? m.getFullName() + " was deleted."
                    : "This person was already removed.");
        } catch (SQLException ex) {
            if (!StaffDao.isInUse(ex)) {
                error("Could not delete.\n" + ex.getMessage());
            } else if (JOptionPane.showConfirmDialog(view, m.getFullName()
                    + " is linked to other records (such as trips) and cannot be deleted.\nMark as Inactive instead?",
                    "Cannot delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    dao.deactivateCrew(m.getId());
                    reload(m.getId());
                } catch (SQLException e) {
                    error("Could not update.\n" + e.getMessage());
                }
            }
        }
    }

    /** Validates and cleans the entered values. Returns an error message or null. */
    private String check(StaffMember m) {
        boolean driver = "DRIVER".equals(m.getRole());
        String[] problems = {StaffValidator.validateName(m.getFullName()),
            StaffValidator.validateEmail(m.getEmail()),
            StaffValidator.validatePhone(m.getPhone()),
            StaffValidator.validateAddress(m.getAddress()),
            driver ? StaffValidator.validateLicence(m.getLicenceNumber()) : null};
        for (String problem : problems) {
            if (problem != null) {
                return problem;
            }
        }
        m.setFullName(m.getFullName().trim().replaceAll("\\s+", " "));
        m.setEmail(StaffValidator.cleanEmail(m.getEmail()));
        m.setPhone(StaffValidator.cleanPhone(m.getPhone()));
        m.setAddress(m.getAddress().trim());
        m.setLicenceNumber(driver ? m.getLicenceNumber().trim().toUpperCase() : null);
        try {
            return dao.emailExists(m.getEmail(), m.getId())
                    ? "An account with this email already exists." : null;
        } catch (SQLException ex) {
            return saveError(ex);
        }
    }

    private String saveError(SQLException ex) {
        return StaffDao.isDuplicate(ex) ? "An account with this email already exists."
                : "Could not save to the database: " + ex.getMessage();
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(view, message, "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
