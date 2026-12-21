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
        BtnDashboard.setIcon(ViewIcons.DASHBOARD);
        BtnMyTrip.setIcon(ViewIcons.TRIPS);
        BtnNotifications.setIcon(ViewIcons.NOTIFICATIONS);
        BtnManageProfile.setIcon(ViewIcons.PROFILE);
        BtnLogOut.setIcon(ViewIcons.LOGOUT);
        BtnSetting.setIcon(ViewIcons.SETTINGS);
        jLabel30.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(jPanel2, Logo, BtnMyTrip);
    }

    /** Show upcoming trips accessible to the current user. */
    public static void openForSession(Window owner) {
        try {
            var access = new PassengerDao();
            load(owner, access, access::trips, trips -> {
                if (trips.isEmpty()) {
                    JOptionPane.showMessageDialog(owner, "No upcoming trips available.");
                    return;
                }
                var selected = (PassengerDao.Trip) JOptionPane.showInputDialog(owner,
                        "Choose an upcoming trip", "Passenger Manifest", JOptionPane.PLAIN_MESSAGE,
                        null, trips.toArray(), trips.get(0));
                if (selected == null) return;
                load(owner, access, () -> access.details(selected.id()), trip -> {
                    if (owner instanceof Trip_Details details) {
                        details.showManifest(trip, false, false);
                    } else if (owner == null) {
                        openWindow(trip, false);
                    } else if (showTrip(owner, trip) == 0) {
                        openForSession(owner);
                    }
                });
            });
        } catch (java.sql.SQLException ex) {
            showError(owner, ex);
        }
    }

    private static <T> void load(Window owner, PassengerDao access,
                                 java.util.concurrent.Callable<T> query, java.util.function.Consumer<T> display) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return query.call(); }

            @Override protected void done() {
                if (!access.isCurrentViewer() || (owner != null && !owner.isDisplayable())) return;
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

    void attach(DriverTripDetails trip, String backLabel, Runnable back) {
        bind(trip);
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
        var viewer = Session.getCurrentUser();
        String name = viewer == null ? trip.driver() : viewer.getFullName();
        String role = viewer == null ? "Driver" : viewer.getRoleLabel();
        ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel29, name, role, null);
        if (viewer != null && !"DRIVER".equals(viewer.getRole())) BtnMyTrip.setText("Trips");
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
            else openForSession(null);
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(new java.awt.Color(0xfff7f5));
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 24));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Passenger Manifest");
        jPanel2 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        Logo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        BtnDashboard = new javax.swing.JButton();
        BtnMyTrip = new javax.swing.JButton();
        BtnNotifications = new javax.swing.JButton();
        BtnManageProfile = new javax.swing.JButton();
        BtnLogOut = new javax.swing.JButton();
        BtnSetting = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();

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

        BtnMyTrip.setBackground(new java.awt.Color(255, 133, 169));
        BtnMyTrip.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        BtnMyTrip.setForeground(new java.awt.Color(25, 25, 25));
        BtnMyTrip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png"))); // NOI18N
        BtnMyTrip.setText("    My Trip");
        BtnMyTrip.setBorder(null);
        BtnMyTrip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnMyTrip.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnNotifications.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnNotifications.setForeground(new java.awt.Color(25, 25, 25));
        BtnNotifications.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/notifications.png"))); // NOI18N
        BtnNotifications.setText("    Notifications");
        BtnNotifications.setBorder(null);
        BtnNotifications.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnNotifications.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnManageProfile.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnManageProfile.setForeground(new java.awt.Color(25, 25, 25));
        BtnManageProfile.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/profile.png"))); // NOI18N
        BtnManageProfile.setText("    Manage Profile");
        BtnManageProfile.setBorder(null);
        BtnManageProfile.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnManageProfile.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnLogOut.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnLogOut.setForeground(new java.awt.Color(25, 25, 25));
        BtnLogOut.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/logout.png"))); // NOI18N
        BtnLogOut.setText("    Log Out");
        BtnLogOut.setBorder(null);
        BtnLogOut.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnLogOut.setPreferredSize(new java.awt.Dimension(215, 42));

        BtnSetting.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnSetting.setForeground(new java.awt.Color(25, 25, 25));
        BtnSetting.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/settings.png"))); // NOI18N
        BtnSetting.setText("    Setting");
        BtnSetting.setBorder(null);
        BtnSetting.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnSetting.setPreferredSize(new java.awt.Dimension(215, 42));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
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
                            .addComponent(BtnLogOut, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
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
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(Logo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BtnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnMyTrip, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnNotifications, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnManageProfile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 331, Short.MAX_VALUE)
                .addComponent(BtnSetting, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(BtnLogOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        jPanel5.setOpaque(false);

        jLabel25.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jLabel25.setText("Binod Kc");

        jLabel26.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(112, 112, 112));
        jLabel26.setText("Driver");


        jLabel29.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bk.png"))); // NOI18N

        jLabel30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bell.png"))); // NOI18N

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel29)
                .addGap(0, 0, 0)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                    .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, 57, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel26)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jLabel30, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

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
        table.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {
            {"1C", "Laxmi Magar", "9812 300 411", "GT-2045", "—", "View"},
            {"1D", "Dipak Karki", "9860 245 777", "GT-2044", "Travelling with a child", "View"},
            {"2A", "Hari Rai", "9803 441 908", "GT-2042", "—", "View"},
            {"3B", "Rita Shrestha", "9841 555 120", "GT-2030", "Heavy luggage", "View"},
            {"4A", "Suman Basnet", "9818 772 601", "GT-2047", "—", "View"},
            {"5B", "Sita Gurung", "9812 345 678", "GT-2041", "Window seat", "View"},
            {"6A", "Mina Tamang", "9856 777 321", "GT-2043", "—", "View"},
            {"7D", "Bikash Pun", "9801 100 202", "GT-2050", "Needs a stop at Mugling", "View"}
        }, new String[]{"Seat", "Passenger", "Phone", "Booking", "Notes", "Action"}) {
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
        layout.setHorizontalGroup(layout.createSequentialGroup()
            .addComponent(jPanel2, 240, 240, 240)
            .addGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(28)
                .addComponent(title, 0, 640, 32767)
                .addComponent(jPanel5, 264, 264, 264)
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
                .addGap(28))));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addComponent(jPanel2, 0, 720, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
            .addGap(9)
            .addGroup(layout.createParallelGroup()
                .addComponent(title, 57, 57, 57)
                .addComponent(jPanel5, 57, 57, 57))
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
    private javax.swing.JPanel jPanel2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel Logo;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JButton BtnDashboard;
    private javax.swing.JButton BtnMyTrip;
    private javax.swing.JButton BtnNotifications;
    private javax.swing.JButton BtnManageProfile;
    private javax.swing.JButton BtnLogOut;
    private javax.swing.JButton BtnSetting;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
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
