package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import dao.PassengerDao;
import model.DriverTripDetails;
import util.Session;

public class PassengerManifest extends javax.swing.JPanel {
    public PassengerManifest() {
        initComponents();
    }

    /** Launch from a signed-in driver's window. Only assigned trips are offered. */
    public static void openForDriver(Window owner) {
        try {
            var driver = new PassengerDao();
            load(owner, driver, driver::trips, trips -> {
                if (trips.isEmpty()) {
                    JOptionPane.showMessageDialog(owner, "No upcoming trips assigned.");
                    return;
                }
                var selected = (PassengerDao.Trip) JOptionPane.showInputDialog(owner,
                        "Choose an assigned trip", "Passenger Manifest", JOptionPane.PLAIN_MESSAGE,
                        null, trips.toArray(), trips.get(0));
                if (selected == null) return;
                load(owner, driver, () -> driver.details(selected.id()), trip -> {
                    if (owner instanceof Trip_Details details) {
                        details.showManifest(trip, false, false);
                    } else if (owner == null) {
                        openWindow(trip, false);
                    } else if (showTrip(owner, trip) == 0) {
                        openForDriver(owner);
                    }
                });
            });
        } catch (java.sql.SQLException ex) {
            showError(owner, ex);
        }
    }

    private static <T> void load(Window owner, PassengerDao driver,
                                 java.util.concurrent.Callable<T> query, java.util.function.Consumer<T> display) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return query.call(); }

            @Override protected void done() {
                if (!driver.isCurrentDriver() || (owner != null && !owner.isDisplayable())) return;
                try {
                    display.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    showError(owner, ex.getCause());
                }
            }
        }.execute();
    }

    private static void showError(Window owner, Throwable cause) {
        JOptionPane.showMessageDialog(owner, cause.getMessage(), "Passenger Manifest", JOptionPane.ERROR_MESSAGE);
    }

    private static int showTrip(Window owner, DriverTripDetails trip) {
        var page = new PassengerManifest();
        page.bind(trip);
        return PassengerDialog.open(owner, "Passenger Manifest", page, page.backButton);
    }

    void attach(DriverTripDetails trip, JPanel profile, String backLabel, Runnable back) {
        bind(trip);
        ((GroupLayout)getLayout()).replace(profileSlot, profile);
        backButton.setText(backLabel);
        backButton.addActionListener(e -> back.run());
        registerKeyboardAction(e -> back.run(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    static String journey(DriverTripDetails trip) {
        return trip.route() + "  ·  " + trip.departure();
    }

    static String display(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private void bind(DriverTripDetails trip) {
        profileSlot.setText(trip.driver() + "   •   Driver");
        route.setText(journey(trip));
        route.setToolTipText(route.getText());
        booked.setText(trip.manifest().size() + " booked");
        var vacancies = trip.emptySeats();
        empty.setVisible(vacancies.isPresent());
        vacancies.ifPresent(list -> empty.setText(list.size() + " empty"));
        seats.setText(vacancies.map(list -> list.isEmpty() ? "All seats booked"
                : "Empty seats:  " + String.join(", ",list)).orElse("Check seat assignments. Empty seats could not be determined."));
        seats.setCaretPosition(0);
        seats.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));

        var model = (javax.swing.table.DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (var p : trip.manifest()) {
            model.addRow(new Object[]{p.seat(),p.name(),display(p.phone()),p.booking(),display(p.note()),"View"});
        }
        style(table);
        table.setRowHeight(50);
        var border = new java.awt.Color(0xeadbd6);
        table.setGridColor(border);
        table.getAccessibleContext().setAccessibleName("Confirmed passengers");
        tableScroll.setBorder(BorderFactory.createLineBorder(border));
        seatsScroll.setBorder(BorderFactory.createLineBorder(border));
        tableScroll.getViewport().setBackground(java.awt.Color.WHITE);
        if (model.getRowCount() == 0) {
            hint.setText("No confirmed passengers.");
            tableScroll.setViewportView(new JLabel(hint.getText(), SwingConstants.CENTER));
            tableScroll.setColumnHeaderView(table.getTableHeader());
            return;
        }
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1)
                    openPassenger(trip, table.rowAtPoint(e.getPoint()));
            }
        });
        table.registerKeyboardAction(e -> openPassenger(trip, table.getSelectedRow()),
                KeyStroke.getKeyStroke("ENTER"), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    private void openPassenger(DriverTripDetails trip, int row) {
        if (row < 0) return;
        var passenger = trip.manifest().get(table.convertRowIndexToModel(row));
        PassengerDetailsPopup.showPassenger(SwingUtilities.getWindowAncestor(this), trip, passenger);
    }

    private static void style(JTable table) {
        table.setDefaultEditor(Object.class, null);
        table.setPreferredSize(null);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setForeground(new Color(0x222222));
        table.setSelectionBackground(new Color(0xfff1f5));
        table.setSelectionForeground(table.getForeground());
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        var header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        var heading = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                setText(String.valueOf(value));
                setFont(header.getFont());
                return this;
            }
        };
        heading.setBackground(new Color(0xfaf3f0));
        heading.setForeground(new Color(0x696969));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setDefaultRenderer(heading);
        int[] widths = {72,192,154,122,276,88};
        for (int i=0; i<widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        var action = table.getColumnModel().getColumn(5);
        action.setMinWidth(76);
        action.setMaxWidth(100);
        action.setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(new Color(0xd71447));
                setText("<html><u>View</u></html>");
                return this;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t,value,selected,false,row,column);
                setBorder(BorderFactory.createEmptyBorder(0,12,0,4));
                setToolTipText(value == null ? null : value.toString());
                setFont(column == 0 ? t.getFont().deriveFont(Font.BOLD) : t.getFont());
                return this;
            }
        });
    }

    private static void openWindow(DriverTripDetails trip, boolean preview) {
        var window = new Trip_Details();
        window.showManifest(trip, true, preview);
        window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.getProperties().putIfAbsent("flatlaf.useNativeLibrary", "false");
            com.formdev.flatlaf.FlatLightLaf.setup();
            if (Session.getCurrentUser() == null) openWindow(DriverTripDetails.sample(), true);
            else openForDriver(null);
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(new java.awt.Color(0xfff7f5));
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 24));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Passenger Manifest");
        profileSlot = new javax.swing.JLabel();
        profileSlot.setFont(new java.awt.Font("Arial", 1, 16));
        profileSlot.setForeground(new java.awt.Color(0x222222));
        profileSlot.setText("Binod KC   •   Driver");
        line = new javax.swing.JSeparator();
        route = new javax.swing.JLabel();
        route.setFont(new java.awt.Font("Arial", 0, 14));
        route.setForeground(new java.awt.Color(0x696969));
        route.setText("Kathmandu → Pokhara  ·  3 Nov 2026, 6:30 AM");
        booked = new javax.swing.JLabel();
        booked.setFont(new java.awt.Font("Arial", 1, 13));
        booked.setForeground(new java.awt.Color(0x16843c));
        booked.setBackground(new java.awt.Color(0xdff4e5));
        booked.setText("22 booked");
        booked.setOpaque(true);
        booked.setHorizontalAlignment(0);
        empty = new javax.swing.JLabel();
        empty.setFont(new java.awt.Font("Arial", 1, 13));
        empty.setForeground(new java.awt.Color(0x696969));
        empty.setBackground(new java.awt.Color(0xefeae8));
        empty.setText("18 empty");
        empty.setOpaque(true);
        empty.setHorizontalAlignment(0);
        tableScroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        table.setFont(new java.awt.Font("Arial", 0, 14));
        table.setForeground(new java.awt.Color(0x222222));
        table.setBackground(new java.awt.Color(0xffffff));
        table.setRowHeight(50);
        table.setModel(new javax.swing.table.DefaultTableModel(new Object[]{ "Seat", "Passenger", "Phone", "Booking", "Notes", "Action" }, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        tableScroll.setViewportView(table);
        hint = new javax.swing.JLabel();
        hint.setFont(new java.awt.Font("Arial", 0, 13));
        hint.setForeground(new java.awt.Color(0x696969));
        hint.setText("Click View or select a passenger and press Enter for details.");
        seatsScroll = new javax.swing.JScrollPane();
        seats = new javax.swing.JTextArea();
        seats.setFont(new java.awt.Font("Arial", 0, 14));
        seats.setForeground(new java.awt.Color(0x696969));
        seats.setBackground(new java.awt.Color(0xefeae8));
        seats.setText("Empty seats:  1A, 1B, 2B, 2C, 2D, 3A, 3C, 3D");
        seats.setEditable(false);
        seats.setLineWrap(true);
        seats.setWrapStyleWord(true);
        seatsScroll.setViewportView(seats);
        backButton = new javax.swing.JButton();
        backButton.setFont(new java.awt.Font("Arial", 0, 14));
        backButton.setForeground(new java.awt.Color(0x222222));
        backButton.setBackground(new java.awt.Color(0xffffff));
        backButton.setText("Choose trip");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(28)
                .addComponent(title, 0, 640, 32767)
                .addComponent(profileSlot, 264, 264, 264)
                .addGap(28))
            .addGroup(layout.createSequentialGroup()
                .addComponent(line, 0, 960, 32767))
            .addGroup(layout.createSequentialGroup()
                .addGap(28)
                .addComponent(route, 0, 694, 32767)
                .addGap(10)
                .addComponent(booked, 96, 96, 96)
                .addGap(10)
                .addComponent(empty, 94, 94, 94)
                .addGap(28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28)
                .addComponent(tableScroll, 0, 904, 32767)
                .addGap(28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28)
                .addComponent(hint, 0, 904, 32767)
                .addGap(28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28)
                .addComponent(seatsScroll, 0, 764, 32767)
                .addGap(10)
                .addComponent(backButton, 130, 130, 130)
                .addGap(28)));
        layout.setVerticalGroup(layout.createParallelGroup().addGroup(layout.createSequentialGroup()
            .addGap(9)
            .addGroup(layout.createParallelGroup()
                .addComponent(title, 57, 57, 57)
                .addComponent(profileSlot, 57, 57, 57))
            .addGap(9)
            .addGroup(layout.createParallelGroup()
                .addComponent(line, 1, 1, 1))
            .addGap(18)
            .addGroup(layout.createParallelGroup()
                .addComponent(route, 24, 24, 24)
                .addComponent(booked, 24, 24, 24)
                .addComponent(empty, 24, 24, 24))
            .addGap(14)
            .addGroup(layout.createParallelGroup()
                .addComponent(tableScroll, 0, 462, 32767))
            .addGap(7)
            .addGroup(layout.createParallelGroup()
                .addComponent(hint, 20, 20, 20))
            .addGap(7)
            .addGroup(layout.createParallelGroup()
                .addComponent(seatsScroll, 48, 48, 48)
                .addComponent(backButton, 48, 48, 48))
            .addGap(18)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel profileSlot;
    private javax.swing.JSeparator line;
    private javax.swing.JLabel route;
    private javax.swing.JLabel booked;
    private javax.swing.JLabel empty;
    private javax.swing.JScrollPane tableScroll;
    private javax.swing.JTable table;
    private javax.swing.JLabel hint;
    private javax.swing.JScrollPane seatsScroll;
    private javax.swing.JTextArea seats;
    private javax.swing.JButton backButton;
    // End of variables declaration//GEN-END:variables
}
