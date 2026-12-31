/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import controller.DashboardController;
import dao.DashboardData.Page;
import dao.DashboardDao.*;

/**
 *
 * @author Nishant
 */
public class Driver_Dashboard extends javax.swing.JPanel {
    

    /**
     * Creates new form Driver_Dashboard
     */
    public Driver_Dashboard() {
        initComponents();
        // NetBeans previews use PNGs. Use scalable artwork at runtime.
        BtnDashboard.setIcon(ViewIcons.DASHBOARD);
        BtnMyTrip.setIcon(ViewIcons.TRIPS);
        BtnNotifications.setIcon(ViewIcons.NOTIFICATIONS);
        BtnManageProfile.setIcon(ViewIcons.PROFILE);
        BtnLogOut.setIcon(ViewIcons.LOGOUT);
        BtnSetting.setIcon(ViewIcons.SETTINGS);
        jLabel28.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(jPanel2, Logo, BtnDashboard);
        setUserProfile(jLabel25.getText(), jLabel26.getText(), null);
        dashboard = new DashboardController(this, "DRIVER", this::display);
        DashboardTable.style(TripDetails);
        TripDetails.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                int row = TripDetails.rowAtPoint(event.getPoint());
                if (row >= 0 && row < trips.size() && TripDetails.columnAtPoint(event.getPoint()) == 5) {
                    TripDetails.setRowSelectionInterval(row, row);
                    openDetails(trips.get(row));
                }
            }
        });
        dashboard.bindBell(jLabel28);
        TripDetails.getSelectionModel().addListSelectionListener(e -> {
            int row = TripDetails.getSelectedRow();
            if (row >= 0 && row < trips.size()) showTrip(trips.get(row));
        });
        jButton1.addActionListener(e -> dashboard.respond(selected, true));
        jButton2.addActionListener(e -> dashboard.respond(selected, false));
        dashboard.link(passengerLink, () -> dashboard.passengers(selected));
        dashboard.link(jLabel15, () -> { if (selected != null) openDetails(selected); });
    }

    private void openDetails(Trip trip) {
        dashboard.details(trip.id(), data -> {
            int row = trips.indexOf(trip);
            if (row < 0) return;
            TripDetails.setRowSelectionInterval(row, row);
            new Trip_Details().openFor(this, data);
        });
    }

    void acceptTrip() { jButton1.doClick(); }
    void rejectTrip() { jButton2.doClick(); }
    void myTrips() {
        new My_Trip().openFor(this, TripDetails, jLabel25.getText(), row -> openDetails(trips.get(row)));
    }
    void notifications() { dashboard.browse(Page.NOTICES); }
    private final DashboardController dashboard;

    private java.util.List<Trip> trips = java.util.List.of();
    private Trip selected;

    private void display(Snapshot data) {
        setUserProfile(data.user().getFullName(), data.user().getRoleLabel(), null);
        trips = data.trips();
        long pending = trips.stream().filter(t -> t.response().equals("PENDING")).count();
        String first = data.user().getFullName().strip().split("\\s+")[0];
        int hour = java.time.LocalTime.now(java.time.ZoneId.of("Asia/Kathmandu")).getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
        jLabel4.setText(greeting + ", " + first + ". You have " + (pending == 1 ? "one trip" :
                pending == 0 ? "no trips" : pending + " trips") + " waiting for your reply.");
        jLabel5.setText("" + data.counts().assignedThisWeek());
        jLabel8.setText("" + pending);
        jLabel11.setText("" + data.counts().completed());
        var model = (javax.swing.table.DefaultTableModel) TripDetails.getModel();
        model.setRowCount(0);
        for (var t : trips) model.addRow(new Object[]{"T-" + t.id(), t.route(), t.departure(),
                t.vehicle().split(" \\(", 2)[0], t.response(), "View"});
        if (trips.isEmpty()) showTrip(null);
        else TripDetails.setRowSelectionInterval(0, 0);
    }

    private void showTrip(Trip t) {
        selected = t;
        jLabel13.setText(t == null || t == trips.get(0) ? "  Next Trip" : "  Selected trip");
        boolean accepted = t != null && t.response().equals("ACCEPTED");
        jLabel14.setText(t == null ? "" : accepted ? "Accepted" : t.response().equals("PENDING") ? "Awaiting reply" : "Assigned");
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setBackground(new java.awt.Color(accepted ? 0xdff4e5 : 0xffefcd));
        jLabel14.setForeground(new java.awt.Color(accepted ? 0x16843c : 0x935800));
        jLabel15.setText(t == null ? "No upcoming trips" : t.route());
        jLabel16.setText(t == null ? "" : t.departure() + " • " + t.vehicle());
        passengerLink.setVisible(t != null);
        jLabel17.setText(t == null ? "" : t.seats() + " of " + t.capacity() + " seats booked • " + ("Helper".equals(jLabel26.getText()) ? "Driver: " : "Helper: ") + t.helper());
        jButton1.setEnabled(t != null && t.response().equals("PENDING"));
        jButton2.setEnabled(jButton1.isEnabled());
    }

    public void setUserProfile(String displayName, String role, java.awt.image.BufferedImage photo) {
        ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel27, displayName, role, photo);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        passengerLink = new javax.swing.JLabel();
        passengerLink.setText("View passengers");
        passengerLink.setFont(new java.awt.Font("Arial", 0, 13));
        passengerLink.setForeground(new java.awt.Color(0xd71447));


        jPanel1 = new javax.swing.JPanel();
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
        jSeparator2 = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        AssignedTrip = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        AwatingResponse = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        TotalTripCompleted = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        UpComingTripDetails = new javax.swing.JPanel();
        UpComingTrip = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TripDetails = new javax.swing.JTable();
        Offer = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();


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

        BtnDashboard.setBackground(new java.awt.Color(255, 133, 169));
        BtnDashboard.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        BtnDashboard.setForeground(new java.awt.Color(25, 25, 25));
        BtnDashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/dashboard.png"))); // NOI18N
        BtnDashboard.setText("    Dashboard");
        BtnDashboard.setBorder(null);
        BtnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnDashboard.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnDashboard.addActionListener(this::BtnDashboardActionPerformed);

        BtnMyTrip.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnMyTrip.setForeground(new java.awt.Color(25, 25, 25));
        BtnMyTrip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png"))); // NOI18N
        BtnMyTrip.setText("    My Trips");
        BtnMyTrip.setBorder(null);
        BtnMyTrip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnMyTrip.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnMyTrip.addActionListener(this::BtnMyTripActionPerformed);

        BtnNotifications.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnNotifications.setForeground(new java.awt.Color(25, 25, 25));
        BtnNotifications.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/notifications.png"))); // NOI18N
        BtnNotifications.setText("    Notifications");
        BtnNotifications.setAutoscrolls(true);
        BtnNotifications.setBorder(null);
        BtnNotifications.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnNotifications.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnNotifications.addActionListener(this::BtnNotificationsActionPerformed);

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
        BtnLogOut.addActionListener(this::BtnLogOutActionPerformed);

        BtnSetting.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnSetting.setForeground(new java.awt.Color(25, 25, 25));
        BtnSetting.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/settings.png"))); // NOI18N
        BtnSetting.setText("    Settings");
        BtnSetting.setBorder(null);
        BtnSetting.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnSetting.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnSetting.addActionListener(this::BtnSettingActionPerformed);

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

        jLabel3.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        jLabel3.setText("Dashboard");

        jLabel4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(112, 112, 112));
        jLabel4.setText("Good morning, Binod. You have one trip waiting for your reply.");

        AssignedTrip.setBackground(new java.awt.Color(255, 255, 255));
        AssignedTrip.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221), 2));
        AssignedTrip.setPreferredSize(new java.awt.Dimension(277, 111));

        jLabel1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(112, 112, 112));
        jLabel1.setText("Assigned trips");

        jLabel5.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        jLabel5.setText("3");

        jLabel6.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(112, 112, 112));
        jLabel6.setText("This week");

        javax.swing.GroupLayout AssignedTripLayout = new javax.swing.GroupLayout(AssignedTrip);
        AssignedTrip.setLayout(AssignedTripLayout);
        AssignedTripLayout.setHorizontalGroup(
            AssignedTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AssignedTripLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(AssignedTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        AssignedTripLayout.setVerticalGroup(
            AssignedTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AssignedTripLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        AwatingResponse.setBackground(new java.awt.Color(255, 255, 255));
        AwatingResponse.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221), 2));
        AwatingResponse.setPreferredSize(new java.awt.Dimension(277, 111));

        jLabel7.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(112, 112, 112));
        jLabel7.setText("Awaiting your response");

        jLabel8.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        jLabel8.setText("1");

        jLabel9.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(112, 112, 112));
        jLabel9.setText("Reply before the trip");

        javax.swing.GroupLayout AwatingResponseLayout = new javax.swing.GroupLayout(AwatingResponse);
        AwatingResponse.setLayout(AwatingResponseLayout);
        AwatingResponseLayout.setHorizontalGroup(
            AwatingResponseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AwatingResponseLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(AwatingResponseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 225, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        AwatingResponseLayout.setVerticalGroup(
            AwatingResponseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AwatingResponseLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        TotalTripCompleted.setBackground(new java.awt.Color(255, 255, 255));
        TotalTripCompleted.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221), 2));
        TotalTripCompleted.setPreferredSize(new java.awt.Dimension(277, 111));

        jLabel10.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(112, 112, 112));
        jLabel10.setText("Trips completed");

        jLabel11.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        jLabel11.setText("24");

        jLabel12.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(112, 112, 112));
        jLabel12.setText("Since you joined");

        javax.swing.GroupLayout TotalTripCompletedLayout = new javax.swing.GroupLayout(TotalTripCompleted);
        TotalTripCompleted.setLayout(TotalTripCompletedLayout);
        TotalTripCompletedLayout.setHorizontalGroup(
            TotalTripCompletedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TotalTripCompletedLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(TotalTripCompletedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 233, Short.MAX_VALUE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        TotalTripCompletedLayout.setVerticalGroup(
            TotalTripCompletedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TotalTripCompletedLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        UpComingTripDetails.setBackground(new java.awt.Color(255, 255, 255));
        UpComingTripDetails.setPreferredSize(new java.awt.Dimension(904, 51));

        UpComingTrip.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        UpComingTrip.setText("Upcoming trips");
        UpComingTrip.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        TripDetails.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        TripDetails.setForeground(new java.awt.Color(112, 112, 112));
        TripDetails.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Trip", "Route", "Date", "Vehicle", "Status", ""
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
        jScrollPane2.setViewportView(TripDetails);
        if (TripDetails.getColumnModel().getColumnCount() > 0) {
            TripDetails.getColumnModel().getColumn(0).setHeaderValue("Trip");
            TripDetails.getColumnModel().getColumn(1).setHeaderValue("Route");
            TripDetails.getColumnModel().getColumn(2).setHeaderValue("Date");
            TripDetails.getColumnModel().getColumn(3).setHeaderValue("Vehicle");
            TripDetails.getColumnModel().getColumn(4).setHeaderValue("Status");
            TripDetails.getColumnModel().getColumn(5).setHeaderValue("");
        }

        javax.swing.GroupLayout UpComingTripDetailsLayout = new javax.swing.GroupLayout(UpComingTripDetails);
        UpComingTripDetails.setLayout(UpComingTripDetailsLayout);
        UpComingTripDetailsLayout.setHorizontalGroup(
            UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 901, Short.MAX_VALUE)
            .addComponent(UpComingTrip, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        UpComingTripDetailsLayout.setVerticalGroup(
            UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                .addComponent(UpComingTrip, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 199, Short.MAX_VALUE))
        );

        Offer.setBackground(new java.awt.Color(255, 255, 255));
        Offer.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 133, 169), 3));
        Offer.setPreferredSize(new java.awt.Dimension(893, 149));

        jLabel13.setBackground(new java.awt.Color(255, 247, 245));
        jLabel13.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel13.setText("  Next Trip");
        jLabel13.setOpaque(true);

        jLabel14.setBackground(new java.awt.Color(255, 240, 204));
        jLabel14.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(153, 94, 0));
        jLabel14.setText("    Awaiting reply");
        jLabel14.setOpaque(true);

        jLabel15.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        jLabel15.setText("Kathmandu → Pokhara");

        jLabel16.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel16.setText("Tue, 3 Nov 2026 • 6:30 AM • Tourist Bus (BA 2 KHA 4521)");

        jLabel17.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(112, 112, 112));
        jLabel17.setText("22 of 40 seats booked • You’re the driver, Anita is the helper.");

        jButton1.setBackground(new java.awt.Color(255, 133, 169));
        jButton1.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jButton1.setText("Accept trip");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jButton2.setForeground(new java.awt.Color(185, 28, 28));
        jButton2.setText("Reject");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        javax.swing.GroupLayout OfferLayout = new javax.swing.GroupLayout(Offer);
        Offer.setLayout(OfferLayout);
        OfferLayout.setHorizontalGroup(
            OfferLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(OfferLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(OfferLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, 470, Short.MAX_VALUE)
                    .addGroup(OfferLayout.createSequentialGroup()
                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                     .addGroup(OfferLayout.createSequentialGroup()
                        .addComponent(jLabel17, 0, 345, Short.MAX_VALUE)
                        .addComponent(passengerLink, 125, 125, 125)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 237, Short.MAX_VALUE)
                .addGroup(OfferLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19))
        );
        OfferLayout.setVerticalGroup(
            OfferLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, OfferLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, OfferLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(OfferLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(OfferLayout.createParallelGroup().addComponent(jLabel17).addComponent(passengerLink))
                .addGap(10, 10, 10))
        );

        jPanel5.setOpaque(false);

        jLabel25.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jLabel25.setText("Binod KC");

        jLabel26.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(112, 112, 112));
        jLabel26.setText("Driver");


        jLabel27.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bk.png"))); // NOI18N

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
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 985, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 665, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(AssignedTrip, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(35, 35, 35)
                                        .addComponent(AwatingResponse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(35, 35, 35)
                                        .addComponent(TotalTripCompleted, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addComponent(UpComingTripDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 901, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(Offer, javax.swing.GroupLayout.PREFERRED_SIZE, 901, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(53, 53, 53)))))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 3, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(AssignedTrip, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AwatingResponse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TotalTripCompleted, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(Offer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(UpComingTripDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 718, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

    }// </editor-fold>//GEN-END:initComponents

    private void BtnMyTripActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnMyTripActionPerformed
        // Sidebar navigation is disconnected.
    }//GEN-LAST:event_BtnMyTripActionPerformed

    private void BtnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDashboardActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnDashboardActionPerformed

    private void BtnLogOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnLogOutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnLogOutActionPerformed

    private void BtnNotificationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnNotificationsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnNotificationsActionPerformed

    private void BtnSettingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSettingActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnSettingActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        View.launch(Driver_Dashboard::new);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel AssignedTrip;
    private javax.swing.JPanel AwatingResponse;
    private javax.swing.JButton BtnDashboard;
    private javax.swing.JButton BtnLogOut;
    private javax.swing.JButton BtnManageProfile;
    private javax.swing.JButton BtnMyTrip;
    private javax.swing.JButton BtnNotifications;
    private javax.swing.JButton BtnSetting;
    private javax.swing.JLabel Logo;
    private javax.swing.JPanel Offer;
    private javax.swing.JPanel TotalTripCompleted;
    private javax.swing.JTable TripDetails;
    private javax.swing.JLabel UpComingTrip;
    private javax.swing.JPanel UpComingTripDetails;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel passengerLink;
    // End of variables declaration//GEN-END:variables
}
