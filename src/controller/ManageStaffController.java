package controller;

import dao.StaffDao;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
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
import view.ManageDriversandHelpers;
import view.ManageStaff;
import view.StaffFormDialog;

/**
 * Makes the Manage Staff page work: loads staff from the database into the
 * table, and handles add, view, edit, delete, search, the status filter and the
 * sidebar. The page's design is not touched; this class only adds behaviour.
 */
public class ManageStaffController {

    private static final String SEARCH_HINT = "Search by name and email";
    private static final String ANY_STATUS = "Any status";
    private static final String[] COLUMNS = {"Name", "Email", "Phone", "Joined", "Status"};
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final Color GRAY = new Color(102, 102, 102);
    private static final Color ERROR = new Color(176, 0, 32);

    private final ManageStaff view;
    private final StaffDao dao = new StaffDao();

    private final JTable table;
    private final JTextField search;
    private final JComboBox<String> statusBox;
    private final JLabel summary;
    private final Timer searchTimer;

    /** The staff shown in the table, in row order. */
    private List<StaffMember> shown = new ArrayList<>();
    private boolean hintShowing = true;
    private boolean changingSearchText;
    private boolean changingStatus;

    public ManageStaffController(ManageStaff view) {
        this.view = view;
        this.table = view.getTable();
        this.search = view.getSearchField();
        this.statusBox = view.getStatusCombo();
        this.summary = view.getSummaryLabel();

        searchTimer = new Timer(300, e -> reload());
        searchTimer.setRepeats(false);

        setUpTable();
        setUpSearchAndFilter();
        setUpAddButton();
        setUpSidebar();
        reload();

        // Keep the search hint visible when the page opens: without this the
        // search box would take the first focus and clear its own hint.
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                table.requestFocusInWindow();
            }
        });
    }

    // ---------------------------------------------------------------- set-up

    private void setUpTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setToolTipText("Double-click a row to view it. Right-click a row to edit or delete it.");
        table.setModel(newModel(new ArrayList<>()));

        JPopupMenu menu = new JPopupMenu();
        JMenuItem viewItem = new JMenuItem("View details");
        JMenuItem editItem = new JMenuItem("Edit");
        JMenuItem deleteItem = new JMenuItem("Delete");
        viewItem.addActionListener(e -> viewSelected());
        editItem.addActionListener(e -> editSelected());
        deleteItem.addActionListener(e -> deleteSelected());
        menu.add(viewItem);
        menu.add(editItem);
        menu.addSeparator();
        menu.add(deleteItem);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                maybePopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybePopup(e);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1 && rowAt(e) >= 0) {
                    viewSelected();
                }
            }

            private void maybePopup(MouseEvent e) {
                if (!e.isPopupTrigger()) {
                    return;
                }
                int row = rowAt(e);
                if (row < 0) {
                    return;
                }
                table.setRowSelectionInterval(row, row);
                menu.show(table, e.getX(), e.getY());
            }

            private int rowAt(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    table.setRowSelectionInterval(row, row);
                }
                return row;
            }
        });
        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    deleteSelected();
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    viewSelected();
                    e.consume();
                }
            }
        });
    }

    private void setUpSearchAndFilter() {
        showHint();
        search.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (hintShowing) {
                    changingSearchText = true;
                    search.setText("");
                    search.setForeground(Color.BLACK);
                    hintShowing = false;
                    changingSearchText = false;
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
            public void insertUpdate(DocumentEvent e) {
                typed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                typed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                typed();
            }

            private void typed() {
                if (!changingSearchText) {
                    // Real text (typed or pasted) replaces the grey hint.
                    hintShowing = false;
                    search.setForeground(Color.BLACK);
                    searchTimer.restart();
                }
            }
        });
        // Enter searches straight away instead of waiting for the short typing delay.
        search.addActionListener(e -> {
            searchTimer.stop();
            reload();
        });

        statusBox.setModel(new DefaultComboBoxModel<>(
                new String[]{ANY_STATUS, "Active", "Inactive"}));
        statusBox.addActionListener(e -> {
            if (!changingStatus) {
                searchTimer.stop();
                reload();
            }
        });
    }

    private void setUpAddButton() {
        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openAdd();
            }
        };
        for (JLabel l : new JLabel[]{view.getAddStaffLabel()}) {
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(click);
        }
        view.getAddStaffPanel().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        view.getAddStaffPanel().addMouseListener(click);
    }

    /** Sidebar: Drivers &amp; Helpers opens its page, Logout asks first, the rest are not built yet. */
    private void setUpSidebar() {
        link("Dashboard", null);
        link("Vehicles", null);
        link("Users", null);
        link("Routes & Fares", null);
        link("Trips", null);
        link("Reports", null);
        link("Manage Profile", null);
        link("Settings", null);
        link("Drivers & Helpers", this::openDriversAndHelpers);
        link("Logout", this::logout);
    }

    private void link(String name, Runnable action) {
        Runnable run = action != null ? action : () -> JOptionPane.showMessageDialog(view,
                "The " + name + " page is not connected to this screen yet.",
                name, JOptionPane.INFORMATION_MESSAGE);
        for (JLabel l : view.getSidebarItem(name)) {
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    run.run();
                }
            });
        }
    }

    // ------------------------------------------------------------- load data

    /** Reads the search text and status filter and shows the matching staff. */
    public void reload() {
        reloadAndSelect(0);
    }

    private void reloadAndSelect(int selectId) {
        String keyword = currentKeyword();
        String status = currentStatus();
        try {
            List<StaffMember> found = dao.search(keyword, status);
            int total = dao.countAll();
            shown = found;
            table.setModel(newModel(found));
            updateSummary(found.size(), total, keyword, status);
            for (int i = 0; i < found.size(); i++) {
                if (found.get(i).getId() == selectId) {
                    table.setRowSelectionInterval(i, i);
                    table.scrollRectToVisible(table.getCellRect(i, 0, true));
                }
            }
        } catch (SQLException ex) {
            shown = new ArrayList<>();
            table.setModel(newModel(shown));
            summary.setForeground(ERROR);
            summary.setText("Could not load staff from the database.");
            JOptionPane.showMessageDialog(view, "Could not load staff.\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private DefaultTableModel newModel(List<StaffMember> list) {
        DefaultTableModel m = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (StaffMember s : list) {
            m.addRow(new Object[]{
                s.getFullName(), s.getEmail(), s.getPhone(),
                s.getJoined() == null ? "" : s.getJoined().format(DATE),
                s.getStatusLabel()});
        }
        return m;
    }

    private void updateSummary(int count, int total, String keyword, String status) {
        boolean filtering = !keyword.isEmpty() || status != null;
        if (count == 0 && total == 0) {
            summary.setForeground(GRAY);
            summary.setText("No staff members yet. Click + Add Staff to add one.");
        } else if (count == 0 && filtering) {
            summary.setForeground(ERROR);
            String what = keyword.isEmpty() ? "" : " matching \"" + keyword + "\"";
            String st = status == null ? "" : " with status " + StaffMember.statusLabel(status);
            summary.setText("No staff found" + what + st + ".");
        } else {
            summary.setForeground(GRAY);
            summary.setText("Showing " + count + " of " + total + " staff");
        }
    }

    private String currentKeyword() {
        return hintShowing ? "" : search.getText().trim();
    }

    /** The status to filter by (ACTIVE / INACTIVE), or null for "Any status". */
    private String currentStatus() {
        Object o = statusBox.getSelectedItem();
        if (o == null || ANY_STATUS.equals(o.toString())) {
            return null;
        }
        return o.toString().toUpperCase();
    }

    private void showHint() {
        changingSearchText = true;
        search.setText(SEARCH_HINT);
        search.setForeground(GRAY);
        hintShowing = true;
        changingSearchText = false;
    }

    private void clearFilters() {
        searchTimer.stop();
        showHint();
        changingStatus = true;
        statusBox.setSelectedIndex(0);
        changingStatus = false;
    }

    // --------------------------------------------------------------- actions

    private StaffMember selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            JOptionPane.showMessageDialog(view, "Please select a staff member in the table first.",
                    "No staff selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return shown.get(row);
    }

    private void openAdd() {
        final int[] newId = {0};
        StaffFormDialog dialog = new StaffFormDialog(view, StaffFormDialog.Mode.ADD, null, (entered, password) -> {
            String error = checkFields(entered, 0);
            if (error == null) {
                error = StaffValidator.validatePassword(password);
            }
            if (error != null) {
                return error;
            }
            try {
                newId[0] = dao.insert(entered, password);
                return null;
            } catch (SQLException ex) {
                return saveError(ex);
            }
        });
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            // Clear search and filter so the new staff member is not hidden by them.
            clearFilters();
            reloadAndSelect(newId[0]);
            JOptionPane.showMessageDialog(view, "Staff member added successfully.",
                    "Staff added", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewSelected() {
        StaffMember m = selected();
        if (m == null) {
            return;
        }
        StaffFormDialog dialog = new StaffFormDialog(view, StaffFormDialog.Mode.VIEW, m, (e, p) -> null);
        dialog.setVisible(true);
        if (dialog.isEditRequested()) {
            openEdit(m);
        }
    }

    private void editSelected() {
        StaffMember m = selected();
        if (m != null) {
            openEdit(m);
        }
    }

    private void openEdit(StaffMember member) {
        StaffFormDialog dialog = new StaffFormDialog(view, StaffFormDialog.Mode.EDIT, member, (entered, password) -> {
            String error = checkFields(entered, member.getId());
            if (error != null) {
                return error;
            }
            try {
                if (!dao.update(entered)) {
                    return "This staff member no longer exists. Close this window and refresh the list.";
                }
                return null;
            } catch (SQLException ex) {
                return saveError(ex);
            }
        });
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            reloadAndSelect(member.getId());
            JOptionPane.showMessageDialog(view, "Staff member updated successfully.",
                    "Staff updated", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteSelected() {
        StaffMember m = selected();
        if (m == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(view,
                "Delete " + m.getFullName() + " (" + m.getEmail() + ")?\nThis cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(m.getId())) {
                reload();
                JOptionPane.showMessageDialog(view, m.getFullName() + " was deleted.",
                        "Staff deleted", JOptionPane.INFORMATION_MESSAGE);
            } else {
                reload();
                JOptionPane.showMessageDialog(view, "This staff member was already removed.",
                        "Nothing to delete", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            if (StaffDao.isInUse(ex)) {
                offerInactive(m);
            } else {
                JOptionPane.showMessageDialog(view, "Could not delete the staff member.\n" + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** A staff member who is linked to trips or bookings cannot be removed; offer to deactivate instead. */
    private void offerInactive(StaffMember m) {
        int answer = JOptionPane.showConfirmDialog(view,
                m.getFullName() + " cannot be deleted because other records (for example trips or bookings) "
                + "still refer to them.\nMark them as Inactive instead?",
                "Cannot delete", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.setStatus(m.getId(), StaffMember.INACTIVE);
            reloadAndSelect(m.getId());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Could not update the status.\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDriversAndHelpers() {
        ManageDriversandHelpers next = new ManageDriversandHelpers();
        next.setLocation(view.getLocation());
        next.setVisible(true);
        view.dispose();
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(view, "Do you want to log out?", "Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            view.dispose();
        }
    }

    // ------------------------------------------------------------ validation

    /** Checks and cleans the entered fields in place. Returns an error message or null. */
    private String checkFields(StaffMember entered, int ownId) {
        String error = StaffValidator.validateName(entered.getFullName());
        if (error == null) {
            error = StaffValidator.validateEmail(entered.getEmail());
        }
        if (error == null) {
            error = StaffValidator.validatePhone(entered.getPhone());
        }
        if (error != null) {
            return error;
        }
        entered.setFullName(entered.getFullName().trim().replaceAll("\\s+", " "));
        entered.setEmail(StaffValidator.cleanEmail(entered.getEmail()));
        entered.setPhone(StaffValidator.cleanPhone(entered.getPhone()));
        try {
            if (dao.emailExists(entered.getEmail(), ownId)) {
                return "An account with this email already exists. Use a different email.";
            }
        } catch (SQLException ex) {
            return saveError(ex);
        }
        return null;
    }

    private String saveError(SQLException ex) {
        if (StaffDao.isDuplicate(ex)) {
            return "An account with this email already exists. Use a different email.";
        }
        return "Could not save to the database: " + ex.getMessage();
    }
}
