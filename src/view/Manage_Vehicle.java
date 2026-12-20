/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import dao.VehicleManagementDao;
import dao.VehicleManagementDao.Vehicle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Nishant
 */
public class Manage_Vehicle extends javax.swing.JFrame {

    private final VehicleManagementDao database = new VehicleManagementDao();
    private boolean connected;

    // Keep the event dispatch thread available while MySQL performs a request.
    private <T> T request(java.awt.Window owner, java.util.concurrent.Callable<T> task) {
        JDialog wait = new JDialog(owner, "Gati", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        wait.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JLabel message = new JLabel("Working with MySQL...");
        message.setBorder(BorderFactory.createEmptyBorder(18, 32, 18, 32));
        wait.add(message);
        wait.pack();
        wait.setLocationRelativeTo(owner);
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            protected T doInBackground() throws Exception { return task.call(); }
            protected void done() { wait.dispose(); }
        };
        worker.execute();
        wait.setVisible(true);
        try {
            return worker.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.ExecutionException ex) {
            Throwable cause = ex.getCause();
            String detail = cause.getMessage();
            if (cause instanceof SQLException sql) {
                detail = switch (sql.getErrorCode()) {
                    case 1045 -> "MySQL rejected the username or password.";
                    case 1049, 1146 -> "Check that the gati database and vehicles table exist on this MySQL server.";
                    case 1062 -> "That plate number is already registered.";
                    case 1451 -> "This vehicle has trips. Mark it Unavailable instead.";
                    case 1406 -> "One of the fields exceeds the database length limit.";
                    default -> sql.getSQLState() != null && sql.getSQLState().startsWith("08")
                        ? "Cannot reach MySQL. Check the server and port, then try again." : detail;
                };
            }
            JOptionPane.showMessageDialog(owner, detail, "Gati database", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private void loadVehicles() {
        List<Vehicle> loaded = request(this, database::load);
        connected = loaded != null;
        jButton1.setEnabled(true);
        jButton1.setIcon(connected ? ViewIcons.ADD_VEHICLE : null);
        jButton1.setText(connected ? "Add Vehicle" : "Reconnect");
        jTextField1.setEnabled(connected);
        jComboBox1.setEnabled(connected);
        jComboBox2.setEnabled(connected);
        vehicles.clear();
        if (connected) {
            vehicles.addAll(loaded);
            // Preserve existing database types even when they aren't in the form's preset list.
            DefaultComboBoxModel<String> types = (DefaultComboBoxModel<String>) jComboBox1.getModel();
            for (Vehicle vehicle : loaded) {
                if (types.getIndexOf(vehicle.type()) < 0) types.addElement(vehicle.type());
            }
        }
        showPage(0);
    }

    private static final int PAGE_SIZE = 7;
    private final List<Vehicle> vehicles = new ArrayList<>();
    private JButton[] pageButtons;
    private int page;

    private final SlidingViewport rows = new SlidingViewport();

    private void styleControls() {
        for (JButton button : new JButton[] {jButton1, jButton2, jButton3, jButton4, jButton5, jButton6}) {
            button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            button.setOpaque(true);
            if (button != jButton1) button.setBackground(Color.WHITE);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(194, 194, 194)),
                    BorderFactory.createEmptyBorder(2, 6, 2, 6)));
            button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }
        jButton2.setToolTipText("Previous page");
        jButton6.setToolTipText("Next page");
        var outline = BorderFactory.createLineBorder(new Color(194, 194, 194));
        jScrollPane2.setBorder(outline);
        jScrollPane2.setViewportBorder(null);
        jTextField1.setBorder(BorderFactory.createCompoundBorder(outline,
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));
        TripDetails.setFont(jTextField1.getFont());
        TripDetails.setSelectionBackground(new Color(255, 220, 231));
        TripDetails.setSelectionForeground(Color.BLACK);
        jScrollPane2.setViewport(rows);
        rows.setView(TripDetails);
        rows.setBackground(Color.WHITE);
        configureTable();
    }

    private static final Color LINE = new Color(235, 222, 218);
    private static final Color INK = new Color(35, 35, 35);
    private static final Color RED = new Color(193, 32, 38);
    private static final String SUMMARY = "Add, update and remove vehicles.";

    // Keep the form's vertical groups and component hierarchy. Allow the filter row
    // to shrink below its 664 px design width without pushing the pager off screen.
    private void configureWidths() {
        GroupLayout layout = (GroupLayout) jPanel1.getLayout();
        int fixed = GroupLayout.PREFERRED_SIZE;
        int expand = Short.MAX_VALUE;
        var pager = layout.createSequentialGroup().addComponent(jLabel1, 0, 229, expand);
        for (JButton button : new JButton[]{jButton2, jButton3, jButton4, jButton5, jButton6}) {
            pager.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(button, fixed, fixed, fixed);
        }
        var main = layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3, 110, 275, expand)
                        .addComponent(jPanel5, fixed, fixed, fixed))
                .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4, 0, 665, expand)
                        .addComponent(jButton1, fixed, fixed, fixed))
                .addGroup(layout.createSequentialGroup()
                        .addComponent(jTextField1, 150, 330, 330).addGap(15)
                        .addComponent(jComboBox1, 110, 152, 152).addGap(15)
                        .addComponent(jComboBox2, 132, 152, 152))
                .addComponent(UpComingTripDetails, 0, 905, expand)
                .addGroup(pager);
        layout.setHorizontalGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, fixed, fixed, fixed)
                .addGroup(layout.createParallelGroup()
                        .addComponent(jSeparator2)
                        .addGroup(layout.createSequentialGroup().addGap(30).addGroup(main).addGap(23))));
    }

    private void configureTable() {
        UpComingTripDetails.removeAll();
        UpComingTripDetails.setLayout(new BorderLayout());
        UpComingTripDetails.add(jScrollPane2);
        jScrollPane2.setBorder(BorderFactory.createLineBorder(LINE));
        jComboBox1.addItem("SUV");
        jComboBox2.setModel(new DefaultComboBoxModel<>(new String[]{
            "Any status", "Available", "Unavailable"}));
        for (JComponent input : new JComponent[]{jTextField1, jComboBox1, jComboBox2}) {
            input.setFont(jLabel4.getFont().deriveFont(15f));
            input.setBackground(Color.WHITE);
        }
        jLabel4.setFont(jLabel4.getFont().deriveFont(13f));
        jLabel1.setFont(jLabel4.getFont());
        jButton1.setFont(jLabel3.getFont().deriveFont(16f));
        BtnManageProfile1.setText("Routes & Fares");
        BtnSetting.setText("Settings");
        BtnLogOut.setForeground(RED);
        TripDetails.setModel(new DefaultTableModel(new String[]{
                "Vehicle", "Plate", "Type", "Capacity", "Amenities", "Status", "", ""}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return col >= 6; }
        });
        TripDetails.setFont(jLabel4.getFont().deriveFont(14f));
        TripDetails.setForeground(INK);
        TripDetails.setGridColor(LINE);
        TripDetails.setShowHorizontalLines(true);
        TripDetails.setIntercellSpacing(new Dimension(0, 1));
        TripDetails.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var header = TripDetails.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        JLabel heading = new JLabel();
        heading.setOpaque(true);
        heading.setFont(jLabel3.getFont().deriveFont(13f));
        heading.setBackground(new Color(251, 243, 240));
        heading.setForeground(jLabel4.getForeground());
        heading.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        header.setDefaultRenderer((table, value, selected, focus, row, col) -> {
            heading.setText(value.toString());
            return heading;
        });
        int[] widths = {144, 155, 82, 90, 150, 125, 46, 68};
        int[] minimum = {98, 115, 65, 80, 90, 112, 44, 62};
        for (int i = 0; i < widths.length; i++) {
            var column = TripDetails.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
            column.setMinWidth(minimum[i]);
            if (i >= 6) {
                RowAction action = new RowAction(i == 6);
                column.setCellRenderer(action);
                column.setCellEditor(action);
            }
        }
        TripDetails.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, col);
                setFont(table.getFont().deriveFont(col == 0 ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 4));
                setToolTipText(value.toString());
                return this;
            }
        });
        JPanel statusCell = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        JLabel badge = new JLabel();
        badge.setFont(jLabel3.getFont().deriveFont(12f));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
        statusCell.add(badge);
        TripDetails.getColumnModel().getColumn(5).setCellRenderer((t, value, selected, focus, row, col) -> {
            boolean available = "Available".equals(value);
            badge.setText(value.toString());
            badge.setBackground(available ? new Color(222, 244, 228) : new Color(253, 225, 225));
            badge.setForeground(available ? new Color(19, 123, 55) : RED);
            statusCell.setBackground(selected ? t.getSelectionBackground() : Color.WHITE);
            statusCell.setBorder(BorderFactory.createEmptyBorder(
                    Math.max(0, (t.getRowHeight() - badge.getPreferredSize().height) / 2), 0, 0, 0));
            return statusCell;
        });
        rows.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                TripDetails.setRowHeight(Math.max(36, Math.min(50, rows.getHeight() / PAGE_SIZE)));
                resizeColumns();
            }
        });
        TripDetails.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                boolean link = TripDetails.columnAtPoint(e.getPoint()) >= 6 && TripDetails.rowAtPoint(e.getPoint()) >= 0;
                TripDetails.setCursor(java.awt.Cursor.getPredefinedCursor(link
                        ? java.awt.Cursor.HAND_CURSOR : java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
    }

    // Carry the vehicle with each action so filtered pages always target the correct record.
    private class RowAction extends AbstractCellEditor implements javax.swing.table.TableCellRenderer,
            javax.swing.table.TableCellEditor {
        private final JButton button;
        private Vehicle target;
        RowAction(boolean edit) {
            button = new JButton(edit ? "Edit" : "Delete");
            button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setOpaque(true);
            button.setFont(TripDetails.getFont().deriveFont(java.util.Map.of(
                    java.awt.font.TextAttribute.UNDERLINE, java.awt.font.TextAttribute.UNDERLINE_ON)));
            button.setForeground(edit ? new Color(190, 30, 90) : RED);
            button.addActionListener(e -> {
                Vehicle vehicle = target;
                fireEditingCanceled();
                if (edit) openVehicleForm(vehicle);
                else deleteVehicle(vehicle);
            });
        }
        public Object getCellEditorValue() { return target; }
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int col) {
            button.setBackground(selected ? table.getSelectionBackground() : Color.WHITE);
            return button;
        }
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value,
                boolean selected, int row, int col) {
            target = (Vehicle) value;
            return button;
        }
    }

    private void deleteVehicle(Vehicle vehicle) {
        JDialog dialog = new JDialog(this, "Delete vehicle", true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        DeleteVehicleForm form = new DeleteVehicleForm(vehicle.name(), vehicle.plate());
        JButton cancel = form.cancelButton();
        JButton delete = form.deleteButton();
        styleAction(cancel);
        styleAction(delete);
        cancel.addActionListener(e -> dialog.dispose());
        delete.addActionListener(e -> {
            dialog.dispose();
            if (request(this, () -> { database.delete(vehicle.id()); return true; }) == null) return;
            vehicles.remove(vehicle);
            showList();
        });
        dialog.setContentPane(form);
        dialog.getRootPane().setDefaultButton(cancel);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }


    private void showList() {
        setListVisible(true);
        UpComingTripDetails.add(jScrollPane2);
        showPage(page);
    }

    private void setListVisible(boolean visible) {
        if (TripDetails.isEditing()) TripDetails.getCellEditor().cancelCellEditing();
        rows.stopSlide();
        UpComingTripDetails.removeAll();
        jLabel3.setText(visible ? "Vehicles" : "Edit Vehicle");
        jLabel4.setText(SUMMARY);
        for (JComponent control : new JComponent[] {jTextField1, jComboBox1, jComboBox2, jButton1,
                jLabel1, jButton2, jButton3, jButton4, jButton5, jButton6}) {
            control.setVisible(visible);
        }
        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private void resizeColumns() {
        boolean narrow = rows.getWidth() < 680 && TripDetails.getRowCount() > 0;
        int mode = narrow ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS;
        if (TripDetails.getAutoResizeMode() != mode) {
            TripDetails.setAutoResizeMode(mode);
            jScrollPane2.revalidate();
        }
    }

    private void navigate(int target) {
        if (target == page) return;
        int direction = Integer.compare(target, page);
        BufferedImage previous = rows.snapshot();
        showPage(target);
        rows.slide(previous, direction);
    }

    // Move only the table body. The header and paging controls stay stationary.
    private static class SlidingViewport extends JViewport {
        private BufferedImage previous;
        private long start;
        private int direction;
        private double progress;
        private final Timer timer = new Timer(15, e -> {
            double elapsed = (System.nanoTime() - start) / 240_000_000.0;
            progress = 1 - Math.pow(1 - elapsed, 3);
            if (elapsed >= 1) stopSlide();
            repaint();
        });

        BufferedImage snapshot() {
            if (getWidth() <= 0 || getHeight() <= 0) return null;
            BufferedImage image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics g = image.createGraphics();
            paint(g);
            g.dispose();
            return image;
        }

        void slide(BufferedImage image, int sign) {
            if (image == null) return;
            previous = image;
            direction = sign;
            progress = 0;
            start = System.nanoTime();
            timer.restart();
            repaint();
        }

        void stopSlide() {
            timer.stop();
            previous = null;
            repaint();
        }

        @Override protected void paintChildren(Graphics g) {
            if (previous == null) {
                super.paintChildren(g);
                return;
            }
            int offset = direction * (int) Math.round(getWidth() * progress);
            g.drawImage(previous, -offset, 0, getWidth(), getHeight(), null);
            Graphics incoming = g.create(direction * getWidth() - offset, 0, getWidth(), getHeight());
            super.paintChildren(incoming);
            incoming.dispose();
        }
    }


    public void setUserProfile(String displayName, String role, java.awt.image.BufferedImage photo) {
        ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel27, displayName, role, photo);
    }

    // Default display profile for Run File until login is connected.
    public Manage_Vehicle() {
        this("Prakash Adhakari", "Administrator", null);
    }

    public Manage_Vehicle(String displayName, String role, BufferedImage photo) {
        initComponents();
        // NetBeans previews use PNGs. Use scalable artwork at runtime.
        BtnDashboard.setIcon(ViewIcons.DASHBOARD);
        BtnMyTrip.setIcon(ViewIcons.VEHICLES);
        BtnNotifications.setIcon(ViewIcons.USERS);
        BtnManageProfile.setIcon(ViewIcons.DRIVERS);
        BtnLogOut.setIcon(ViewIcons.LOGOUT);
        BtnSetting.setIcon(ViewIcons.SETTINGS);
        BtnManageProfile1.setIcon(ViewIcons.ROUTES);
        BtnManageProfile2.setIcon(ViewIcons.TRIPS);
        BtnManageProfile3.setIcon(ViewIcons.REPORTS);
        BtnManageProfile4.setIcon(ViewIcons.PROFILE);
        BtnManageProfile5.setIcon(ViewIcons.PROFILE);
        jButton1.setIcon(ViewIcons.ADD_VEHICLE);
        jLabel28.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(jPanel2, Logo, BtnMyTrip);
        setUserProfile(displayName, role, photo);
        styleControls();
        setTitle("Manage Vehicles");
        setMinimumSize(new Dimension(820, 520));
        java.awt.Rectangle screen = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), screen.width), Math.min(getHeight(), screen.height));
        setLocationRelativeTo(null);
        TripDetails.setRowHeight(48);
        TripDetails.setFillsViewportHeight(true);
        TripDetails.getTableHeader().setReorderingAllowed(false);
        fitButton(jButton1, 165, 40);
        fitButton(jButton2, 32, 32);
        fitButton(jButton6, 32, 32);
        configureWidths();
        configureSearchFeedback();
        String hint = jLabel4.getText();
        jLabel4.setText(SUMMARY);
        jTextField1.getAccessibleContext().setAccessibleName(hint);
        jTextField1.setToolTipText(hint + ". Press Esc to clear search and filters.");
        jTextField1.setForeground(jLabel3.getForeground());
        addPlaceholder(jTextField1, hint);
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { showPage(0); }
            public void removeUpdate(DocumentEvent e) { showPage(0); }
            public void changedUpdate(DocumentEvent e) { showPage(0); }
        });
        jComboBox1.addActionListener(e -> showPage(0));
        jComboBox2.addActionListener(e -> showPage(0));
        pageButtons = new JButton[] {jButton3, jButton4, jButton5};
        for (JButton button : pageButtons) {
            button.addActionListener(e -> navigate(Integer.parseInt(button.getText()) - 1));
        }
        jButton6.addActionListener(e -> navigate(page + 1));
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { loadVehicles(); }
        });
        jButton1.setEnabled(false);
        showPage(0);
    }

    // Include the look and feel's padding, icon and font metrics at the current scale.
    private static void fitButton(JButton button, int minWidth, int minHeight) {
        Dimension natural = button.getUI().getPreferredSize(button);
        button.setPreferredSize(new Dimension(Math.max(minWidth, natural.width + 6),
                Math.max(minHeight, natural.height)));
    }

    private final JPanel emptyState = new JPanel(new java.awt.GridBagLayout());
    private final JLabel emptyTitle = new JLabel("", SwingConstants.CENTER);
    private final JLabel emptyHint = new JLabel("", SwingConstants.CENTER);
    private final JButton clearSearch = new JButton("Clear search and filters");

    private void configureSearchFeedback() {
        emptyState.setBackground(Color.WHITE);
        JPanel message = new JPanel(new BorderLayout(0, 10));
        message.setOpaque(false);
        emptyTitle.setFont(jLabel3.getFont().deriveFont(17f));
        emptyHint.setFont(jLabel4.getFont().deriveFont(13f));
        emptyHint.setForeground(jLabel4.getForeground());
        clearSearch.setPreferredSize(new Dimension(270, 34));
        clearSearch.setBackground(jButton1.getBackground());
        clearSearch.setFont(jButton1.getFont().deriveFont(13f));
        clearSearch.addActionListener(e -> resetSearch());
        message.add(emptyTitle, BorderLayout.NORTH);
        message.add(emptyHint, BorderLayout.CENTER);
        message.add(clearSearch, BorderLayout.SOUTH);
        emptyState.add(message);
        TripDetails.setLayout(new BorderLayout());
        TripDetails.add(emptyState, BorderLayout.CENTER);
        jTextField1.registerKeyboardAction(e -> resetSearch(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_FOCUSED);
    }

    private void resetSearch() {
        jTextField1.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        showPage(0);
        jTextField1.requestFocusInWindow();
    }

    private void updateSearchFeedback(int count) {
        emptyState.setVisible(count == 0);
        if (!connected) {
            boolean loading = !jButton1.isEnabled();
            emptyTitle.setText(loading ? "Loading vehicles…" : "Database unavailable");
            emptyHint.setText(loading ? "" : "Click Reconnect to retry.");
            clearSearch.setVisible(false);
            return;
        }
        if (count == 0) {
            boolean noVehicles = vehicles.isEmpty();
            emptyTitle.setText(noVehicles ? "No vehicles added yet" : "No matching vehicles");
            emptyHint.setText(noVehicles ? "Click Add Vehicle to begin."
                    : "Try another name or plate.");
            clearSearch.setVisible(!noVehicles || !jTextField1.getText().isEmpty()
                    || jComboBox1.getSelectedIndex() != 0 || jComboBox2.getSelectedIndex() != 0);
        }
    }


    private void showPage(int requested) {
        rows.stopSlide();
        if (TripDetails.isEditing()) TripDetails.getCellEditor().cancelCellEditing();
        String query = jTextField1.getText().strip().toLowerCase(Locale.ROOT);
        List<Vehicle> matches = vehicles.stream()
                .filter(v -> v.name().toLowerCase(Locale.ROOT).contains(query)
                          || v.plate().toLowerCase(Locale.ROOT).contains(query))
                .filter(v -> jComboBox1.getSelectedIndex() == 0 || v.type().equals(jComboBox1.getSelectedItem()))
                .filter(v -> jComboBox2.getSelectedIndex() == 0 || v.status().equals(jComboBox2.getSelectedItem()))
                .toList();

        int count = matches.size();
        updateSearchFeedback(count);

        int pages = Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(requested, pages - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, count);
        DefaultTableModel model = (DefaultTableModel) TripDetails.getModel();
        model.setRowCount(0);
        for (Vehicle v : matches.subList(start, end)) {
            model.addRow(new Object[] {v.name(), v.plate(), v.type(), v.capacity(), v.amenities(), v.status(), v, v});
        }
        resizeColumns();
        jLabel1.setText(count == 0 ? "0 vehicles" : "Showing " + (start + 1) + "-" + end
                + " of " + count + (count == 1 ? " vehicle" : " vehicles"));
        jButton2.setEnabled(page > 0);
        jButton6.setEnabled(page + 1 < pages);
        int first = Math.max(0, Math.min(page - 1, pages - pageButtons.length));
        for (int i = 0; i < pageButtons.length; i++) {
            JButton button = pageButtons[i];
            int index = first + i;
            button.setText(String.valueOf(index + 1));
            fitButton(button, 32, 32);
            button.setEnabled(index < pages);
            button.setBackground(index == page ? jButton1.getBackground() : jButton2.getBackground());
        }
        jScrollPane2.getViewport().setViewPosition(new java.awt.Point());
    }

    // Use the same choices as the filters, skipping "All types" and "Any status".
    private ComboBoxModel<String> choices(JComboBox<String> filter) {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (int i = 1; i < filter.getItemCount(); i++) {
            model.addElement(filter.getItemAt(i));
        }
        return model;
    }

    // A separate label keeps the hint out of searches and saved vehicle data.
    private void addPlaceholder(JTextField field, String hint) {
        JLabel placeholder = new JLabel(hint);
        placeholder.setFont(field.getFont());
        placeholder.setForeground(jLabel4.getForeground());
        field.setLayout(new BorderLayout());
        field.add(placeholder, BorderLayout.CENTER);
        Runnable refresh = () -> placeholder.setVisible(
                !field.isFocusOwner() && field.getDocument().getLength() == 0);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { refresh.run(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { refresh.run(); }
        });
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh.run(); }
            public void removeUpdate(DocumentEvent e) { refresh.run(); }
            public void changedUpdate(DocumentEvent e) { refresh.run(); }
        });
        refresh.run();
    }

    private JPanel card(String title, JComponent body) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(LINE));
        JLabel heading = new JLabel(title);
        heading.setFont(jLabel3.getFont().deriveFont(17f));
        heading.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private void displayEditor(Vehicle vehicle, JPanel details) {
        setListVisible(false);
        jLabel4.setText("Editing " + vehicle.name());
        JButton delete = new JButton("Delete vehicle");
        delete.setFont(jButton1.getFont());
        delete.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        delete.setOpaque(true);
        delete.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        delete.setForeground(RED);
        delete.setBackground(Color.WHITE);
        delete.setPreferredSize(new Dimension(200, 40));
        delete.addActionListener(e -> deleteVehicle(vehicle));
        JTextArea note = new JTextArea("Deleting a vehicle is permanent. Reassign any scheduled trips first.");
        note.setFont(jLabel4.getFont());
        note.setForeground(jLabel4.getForeground());
        note.setEditable(false);
        note.setFocusable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setRows(3);
        note.setColumns(20);
        JPanel warning = new JPanel(new BorderLayout(0, 10));
        warning.setBackground(Color.WHITE);
        warning.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        warning.add(note, BorderLayout.CENTER);
        warning.add(delete, BorderLayout.SOUTH);
        JPanel removal = new JPanel(new BorderLayout());
        removal.setBackground(Color.WHITE);
        removal.add(warning, BorderLayout.NORTH);
        JPanel left = details;
        left.setBorder(BorderFactory.createLineBorder(LINE));
        JPanel right = card("Remove vehicle", removal);
        // Size both cards from the viewport so a narrow editor scrolls vertically only.
        JPanel canvas = new JPanel(null) {
            private int availableWidth() {
                return getParent() == null ? 0 : getParent().getWidth();
            }

            @Override public Dimension getPreferredSize() {
                int h = left.getPreferredSize().height;
                if (availableWidth() < 810) h += 14 + right.getPreferredSize().height;
                return new Dimension(0, h);
            }

            @Override public void doLayout() {
                int width = getWidth();
                int height = left.getPreferredSize().height;
                if (width < 810) {
                    left.setBounds(0, 0, width, height);
                    right.setBounds(0, height + 14, width, right.getPreferredSize().height);
                } else {
                    int split = (int) ((width - 18) * 0.64);
                    left.setBounds(0, 0, split, height);
                    right.setBounds(split + 18, 0, width - split - 18, height);
                }
            }
        };
        canvas.add(left);
        canvas.add(right);
        canvas.setBackground(jPanel1.getBackground());
        JScrollPane scroll = new JScrollPane(canvas);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        UpComingTripDetails.add(scroll);
        UpComingTripDetails.revalidate();
        // Populating text fields can scroll a short viewport down to a later field.
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(new java.awt.Point()));
    }

    private final Icon checkIcon = new Icon() {
        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 20; }
        public void paintIcon(java.awt.Component c, Graphics graphics, int x, int y) {
            var g = (java.awt.Graphics2D) graphics.create();
            g.translate(x, y);
            if (((JCheckBox) c).isSelected()) {
                g.setColor(jButton1.getBackground());
                g.fillRect(0, 0, 20, 20);
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(INK);
                g.setStroke(new java.awt.BasicStroke(2));
                g.drawPolyline(new int[]{4, 9, 16}, new int[]{10, 15, 5}, 3);
            } else {
                g.setColor(Color.LIGHT_GRAY);
                g.drawRect(0, 0, 19, 19);
            }
            g.dispose();
        }
    };

    private void styleAction(JButton button) {
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setOpaque(true);
        Color color = button.getBackground();
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE.equals(color) ? Color.LIGHT_GRAY : color));
    }

    private void styleEditor(AddVehicleForm.Fields editor) {
        for (JCheckBox check : new JCheckBox[]{editor.ac(), editor.wifi(), editor.charging(), editor.rack()}) {
            check.setOpaque(false);
            check.setIcon(checkIcon);
            check.setSelectedIcon(checkIcon);
        }
        for (JTextField field : new JTextField[]{editor.name(), editor.plate(),
                editor.capacity(), editor.extras()}) {
            field.setBorder(jTextField1.getBorder());
        }
        addPlaceholder(editor.name(), "e.g. City Express");
        addPlaceholder(editor.plate(), "e.g. BA 1 PA 1234");
        addPlaceholder(editor.capacity(), "e.g. 32");
        addPlaceholder(editor.extras(), "e.g. 4x4");
        styleAction(editor.cancel());
        styleAction(editor.save());
    }

    private void openVehicleForm(Vehicle original) {
        boolean editing = original != null;
        AddVehicleForm.Fields form;
        if (editing) {
            form = new EditVehicleForm().fields();
        } else {
            form = new AddVehicleForm().fields();
        }
        form.type().setModel(choices(jComboBox1));
        form.status().setModel(choices(jComboBox2));
        if (editing) {
            form.load(original);
        }
        styleEditor(form);
        JDialog dialog = editing ? null : new JDialog(this, "Add Vehicle", true);
        form.cancel().addActionListener(e -> {
            if (editing) showList();
            else dialog.dispose();
        });
        form.save().addActionListener(e -> {
            String vehicleName = form.name().getText().strip();
            String number = form.plate().getText().strip();
            if (vehicleName.isEmpty() || number.isEmpty()) {
                form.error().setText("Enter a vehicle name and plate number.");
                (vehicleName.isEmpty() ? form.name() : form.plate()).requestFocusInWindow();
                return;
            }
            int seats;
            try {
                seats = Integer.parseInt(form.capacity().getText().strip());
                if (seats < 1) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                form.error().setText("Capacity must be a positive whole number.");
                form.capacity().requestFocusInWindow();
                return;
            }
            if (vehicles.stream().anyMatch(v -> v != original && v.plate().equalsIgnoreCase(number))) {
                form.error().setText("That plate number is already in the table.");
                form.plate().requestFocusInWindow();
                return;
            }
            String features = form.amenities();
            if (vehicleName.codePointCount(0, vehicleName.length()) > 80) {
                form.error().setText("Vehicle names can have up to 80 characters.");
                form.name().requestFocusInWindow();
                return;
            }
            if (number.codePointCount(0, number.length()) > 30) {
                form.error().setText("Plate numbers can have up to 30 characters.");
                form.plate().requestFocusInWindow();
                return;
            }
            if (features.codePointCount(0, features.length()) > 200) {
                form.error().setText("Amenities can have up to 200 characters.");
                form.extras().requestFocusInWindow();
                return;
            }
            Vehicle draft = new Vehicle(editing ? original.id() : 0, vehicleName, number,
                    form.type().getSelectedItem().toString(), seats, features, form.status().getSelectedItem().toString());
            Vehicle saved = request(editing ? this : dialog, () -> database.save(draft));
            if (saved == null) return;
            if (editing) {
                vehicles.set(vehicles.indexOf(original), saved);
                showList();
            } else {
                dialog.dispose();
                vehicles.add(0, saved);
                resetSearch();
                TripDetails.setRowSelectionInterval(0, 0);
            }
        });
        if (editing) {
            displayEditor(original, form.panel());
            SwingUtilities.invokeLater(form.name()::requestFocusInWindow);
            return;
        }
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(form.panel());
        dialog.getRootPane().setDefaultButton(form.save());
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        Logo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        BtnDashboard = new javax.swing.JButton();
        BtnMyTrip = new javax.swing.JButton();
        BtnNotifications = new javax.swing.JButton();
        BtnManageProfile = new javax.swing.JButton();
        BtnLogOut = new javax.swing.JButton();
        BtnSetting = new javax.swing.JButton();
        BtnManageProfile1 = new javax.swing.JButton();
        BtnManageProfile2 = new javax.swing.JButton();
        BtnManageProfile3 = new javax.swing.JButton();
        BtnManageProfile4 = new javax.swing.JButton();
        BtnManageProfile5 = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        UpComingTripDetails = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TripDetails = new javax.swing.JTable();
        jTextField1 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(1200, 720));

        jPanel1.setBackground(new java.awt.Color(255, 247, 245));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));
        jPanel1.setPreferredSize(new java.awt.Dimension(1200, 720));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));
        jPanel2.setPreferredSize(new java.awt.Dimension(240, 720));

        Logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/gati logo.png"))); // NOI18N
        Logo.setPreferredSize(new java.awt.Dimension(240, 76));

        jLabel2.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(119, 119, 119));
        jLabel2.setText("MENU");

        BtnDashboard.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnDashboard.setForeground(new java.awt.Color(25, 25, 25));
        BtnDashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/dashboard.png"))); // NOI18N
        BtnDashboard.setText("    Dashboard");
        BtnDashboard.setBorder(null);
        BtnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnDashboard.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnDashboard.addActionListener(this::BtnDashboardActionPerformed);

        BtnMyTrip.setBackground(new java.awt.Color(255, 133, 169));
        BtnMyTrip.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        BtnMyTrip.setForeground(new java.awt.Color(25, 25, 25));
        BtnMyTrip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/vehicles.png"))); // NOI18N
        BtnMyTrip.setText("    Vehicles");
        BtnMyTrip.setBorder(null);
        BtnMyTrip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnMyTrip.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnMyTrip.addActionListener(this::BtnMyTripActionPerformed);

        BtnNotifications.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnNotifications.setForeground(new java.awt.Color(25, 25, 25));
        BtnNotifications.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/users.png"))); // NOI18N
        BtnNotifications.setText("    Users");
        BtnNotifications.setBorder(null);
        BtnNotifications.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnNotifications.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnNotifications.addActionListener(this::BtnNotificationsActionPerformed);

        BtnManageProfile.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/drivers.png"))); // NOI18N
        BtnManageProfile.setText("    Drivers & Helpers");
        BtnManageProfile.setBorder(null);
        BtnManageProfile.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnManageProfile.addActionListener(this::BtnManageProfileActionPerformed);

        BtnLogOut.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnLogOut.setForeground(new java.awt.Color(25, 25, 25));
        BtnLogOut.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/logout.png"))); // NOI18N
        BtnLogOut.setText("    Log Out");
        BtnLogOut.setBorder(null);
        BtnLogOut.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnLogOut.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnLogOut.addActionListener(this::BtnLogOutActionPerformed);

        BtnSetting.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnSetting.setForeground(new java.awt.Color(25, 25, 25));
        BtnSetting.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/settings.png"))); // NOI18N
        BtnSetting.setText("    Setting");
        BtnSetting.setBorder(null);
        BtnSetting.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnSetting.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnManageProfile1.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile1.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/routes.png"))); // NOI18N
        BtnManageProfile1.setText("    Routes & Fairs");
        BtnManageProfile1.setBorder(null);
        BtnManageProfile1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile1.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnManageProfile2.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile2.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png"))); // NOI18N
        BtnManageProfile2.setText("    Trips");
        BtnManageProfile2.setBorder(null);
        BtnManageProfile2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile2.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnManageProfile3.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile3.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/reports.png"))); // NOI18N
        BtnManageProfile3.setText("    Reports");
        BtnManageProfile3.setBorder(null);
        BtnManageProfile3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile3.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnManageProfile4.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile4.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/profile.png"))); // NOI18N
        BtnManageProfile4.setText("    Manage Profile");
        BtnManageProfile4.setBorder(null);
        BtnManageProfile4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile4.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnManageProfile5.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile5.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/staff.png"))); // NOI18N
        BtnManageProfile5.setText("    Staff");
        BtnManageProfile5.setBorder(null);
        BtnManageProfile5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile5.setPreferredSize(new java.awt.Dimension(215, 42));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(BtnManageProfile, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                            .addComponent(BtnNotifications, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(BtnDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(BtnMyTrip, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(BtnSetting, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(BtnLogOut, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(BtnManageProfile1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                            .addComponent(BtnManageProfile2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                            .addComponent(BtnManageProfile3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                            .addComponent(BtnManageProfile4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                            .addComponent(BtnManageProfile5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(54, 54, 54)
                                .addComponent(Logo, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addComponent(jSeparator1)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(Logo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BtnDashboard, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnMyTrip, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnNotifications, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile5, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile1, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile2, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile3, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile4, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 121, Short.MAX_VALUE)
                .addComponent(BtnSetting, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnLogOut, 26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        jLabel3.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        jLabel3.setText("Vehicles");

        jLabel4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(112, 112, 112));
        jLabel4.setText("Search by name or plate");

        UpComingTripDetails.setBackground(new java.awt.Color(255, 255, 255));
        UpComingTripDetails.setPreferredSize(new java.awt.Dimension(584, 420));

        TripDetails.setForeground(new java.awt.Color(112, 112, 112));
        TripDetails.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Vehicle", "Plate", "Type", "Capacity", "Amenities", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        TripDetails.setGridColor(new java.awt.Color(232, 224, 221));
        TripDetails.setShowGrid(false);
        jScrollPane2.setViewportView(TripDetails);

        javax.swing.GroupLayout UpComingTripDetailsLayout = new javax.swing.GroupLayout(UpComingTripDetails);
        UpComingTripDetails.setLayout(UpComingTripDetailsLayout);
        UpComingTripDetailsLayout.setHorizontalGroup(
            UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 905, Short.MAX_VALUE)
        );
        UpComingTripDetailsLayout.setVerticalGroup(
            UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 413, Short.MAX_VALUE)
        );

        jTextField1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jTextField1.setForeground(new java.awt.Color(112, 112, 112));
        jTextField1.setPreferredSize(new java.awt.Dimension(240, 42));
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jComboBox1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All types", "Bus", "Minibus", "Car", "Van" }));
        jComboBox1.setPreferredSize(new java.awt.Dimension(170, 42));

        jComboBox2.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Any status", "Active", "Inactive", "Maintenance" }));
        jComboBox2.setPreferredSize(new java.awt.Dimension(170, 42));

        jButton1.setBackground(new java.awt.Color(255, 133, 169));
        jButton1.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/add_vehicle.png"))); // NOI18N
        jButton1.setText("Add Vehicle");
        jButton1.setIconTextGap(8);
        jButton1.setPreferredSize(new java.awt.Dimension(165, 40));
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(112, 112, 112));
        jLabel1.setText("0 vehicles");

        jButton2.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton2.setText("<");
        jButton2.setPreferredSize(new java.awt.Dimension(32, 32));
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setBackground(new java.awt.Color(255, 133, 169));
        jButton3.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton3.setText("1");
        jButton3.setPreferredSize(new java.awt.Dimension(32, 32));

        jButton4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton4.setText("2");
        jButton4.setPreferredSize(new java.awt.Dimension(32, 32));

        jButton5.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton5.setText("3");
        jButton5.setPreferredSize(new java.awt.Dimension(32, 32));

        jButton6.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton6.setText(">");
        jButton6.setPreferredSize(new java.awt.Dimension(32, 32));

        jPanel5.setOpaque(false);

        jLabel25.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jLabel25.setText("Prakash Adhakari");

        jLabel26.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(112, 112, 112));
        jLabel26.setText("Administrator");

        jLabel27.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/pa.png"))); // NOI18N

        jLabel28.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bell.png"))); // NOI18N

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel27)
                .addGap(0, 0, 0)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                    .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel27, javax.swing.GroupLayout.DEFAULT_SIZE, 57, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel26)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jLabel28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(15, 15, 15)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(15, 15, 15)
                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel4, 160, 665, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(UpComingTripDetails, 0, 905, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jLabel3, 110, 275, 275)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(23, 23, 23))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(240, 240, 240)
                .addComponent(jSeparator2, 0, 959, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(UpComingTripDetails, 60, 458, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 718, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnMyTripActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnMyTripActionPerformed
        if (jTextField1.isVisible()) loadVehicles();
        else showList();
    }//GEN-LAST:event_BtnMyTripActionPerformed

    private void BtnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDashboardActionPerformed
        // Dashboard navigation is currently disconnected.
    }//GEN-LAST:event_BtnDashboardActionPerformed

    private void BtnLogOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnLogOutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnLogOutActionPerformed

    private void BtnNotificationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnNotificationsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnNotificationsActionPerformed

    private void BtnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnManageProfileActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnManageProfileActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        showPage(0);
        if (TripDetails.getRowCount() > 0) {
            TripDetails.setRowSelectionInterval(0, 0);
        } else {
            jTextField1.selectAll();
        }
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        navigate(page - 1);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        if (connected) openVehicleForm(null);
        else loadVehicles();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        View.launch(Manage_Vehicle::new);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnDashboard;
    private javax.swing.JButton BtnLogOut;
    private javax.swing.JButton BtnManageProfile;
    private javax.swing.JButton BtnManageProfile1;
    private javax.swing.JButton BtnManageProfile2;
    private javax.swing.JButton BtnManageProfile3;
    private javax.swing.JButton BtnManageProfile4;
    private javax.swing.JButton BtnManageProfile5;
    private javax.swing.JButton BtnMyTrip;
    private javax.swing.JButton BtnNotifications;
    private javax.swing.JButton BtnSetting;
    private javax.swing.JLabel Logo;
    private javax.swing.JTable TripDetails;
    private javax.swing.JPanel UpComingTripDetails;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
