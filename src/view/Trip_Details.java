/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

/**
 *
 * @author Nishant
 */
public class Trip_Details extends javax.swing.JPanel {
    

    /**
     * Creates new form Driver_Dashboard
     */
    public Trip_Details() {
        initComponents();
        // NetBeans previews use PNGs. Use scalable artwork at runtime.
        BtnDashboard.setIcon(ViewIcons.DASHBOARD);
        BtnMyTrip.setIcon(ViewIcons.TRIPS);
        BtnNotifications.setIcon(ViewIcons.NOTIFICATIONS);
        BtnManageProfile.setIcon(ViewIcons.PROFILE);
        BtnLogOut.setIcon(ViewIcons.LOGOUT);
        BtnSetting.setIcon(ViewIcons.SETTINGS);
        jButton1.setIcon(ViewIcons.DASHBOARD);
        jButton1.addActionListener(e -> View.back(this));
        jLabel30.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(jPanel2, Logo, BtnMyTrip);
        setUserProfile(jLabel25.getText(), jLabel26.getText(), null);
    }

    /** Bind the existing GUI Builder controls to the trip chosen on the driver dashboard. */
    public void openFor(Driver_Dashboard dashboard, model.DriverTripDetails trip) {
        var viewer = model.Session.getCurrentUser();
        setUserProfile(viewer == null ? trip.driver() : viewer.getFullName(), viewer == null ? "Driver" : viewer.getRoleLabel(), null);
        jLabel4.setText("Trip  T-" + trip.id());
        jLabel1.setText(trip.route());
        jLabel1.setToolTipText(trip.route());
        jLabel9.setText("Passengers");
        jLabel11.setText(trip.distance() + " km");
        jLabel12.setText(trip.minutes() / 60 + "h " + trip.minutes() % 60 + "m");
        jLabel13.setText(String.format("Rs %,d", trip.fare()));
        jLabel14.setText(trip.booked() + " of " + trip.capacity());
        jLabel22.setText(trip.date());
        jLabel23.setText(trip.vehicle());
        jLabel24.setText(trip.plate());
        jLabel27.setText(trip.driver());
        jLabel28.setText(trip.helper());
        for (var field : new javax.swing.JLabel[]{jLabel22,jLabel23,jLabel24,jLabel27,jLabel28})
            field.setToolTipText(field.getText());
        boolean pending = "PENDING".equals(trip.response());
        jLabel10.setText(pending ? "Awaiting reply" : "ACCEPTED".equals(trip.response()) ? "Accepted" : "Assigned");
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        if ("ACCEPTED".equals(trip.response())) {
            jLabel10.setBackground(new java.awt.Color(0xdff4e5));
            jLabel10.setForeground(new java.awt.Color(0x16843c));
        }
        showStops(trip.stops());
        jButton2.setEnabled(pending);
        jButton3.setEnabled(pending);
        jButton2.addActionListener(e -> back(dashboard, dashboard::rejectTrip));
        jButton3.addActionListener(e -> back(dashboard, dashboard::acceptTrip));
        jLabel30.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        jLabel30.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { back(dashboard, dashboard::notifications); }
        });
        registerKeyboardAction(e -> View.back(this), javax.swing.KeyStroke.getKeyStroke("ESCAPE"),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        View.push(dashboard, this);
    }

    private void back(Driver_Dashboard dashboard, Runnable action) {
        View.back(this);
        java.awt.EventQueue.invokeLater(action);
    }

    private void showStops(java.util.List<model.DriverTripDetails.Stop> stops) {
        // Repeat the designer's first row and keep the same spacing for longer routes.
        var rows = new javax.swing.JPanel(null);
        rows.setBackground(stopsPanel.getBackground());
        int step = time1.getY() - time0.getY();
        for (int i=0; i<stops.size(); i++) {
            var stop = stops.get(i);
            int offset = i * step;
            copyLabel(rows, time0, stop.time(), offset);
            copyLabel(rows, marker0, i == 0 || i == stops.size()-1 ? "●" : "○", offset);
            copyLabel(rows, stop0, stop.place(), offset);
            copyLabel(rows, note0, stop.note(), offset);
            if (i < stops.size()-1) {
                var line = new javax.swing.JPanel();
                line.setBackground(link0.getBackground());
                line.setBounds(link0.getX(),link0.getY()+offset,link0.getWidth(),link0.getHeight());
                rows.add(line);
            }
        }
        rows.setPreferredSize(new java.awt.Dimension(460,step*stops.size()));
        var scroll = new javax.swing.JScrollPane(rows);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(rows.getBackground());
        scroll.getVerticalScrollBar().setUnitIncrement(step);
        stopsPanel.removeAll();
        stopsPanel.setLayout(new java.awt.BorderLayout());
        stopsPanel.add(scroll);
    }

    private static void copyLabel(javax.swing.JPanel panel, javax.swing.JLabel sample, String text, int offset) {
        var label = new javax.swing.JLabel(text, sample.getHorizontalAlignment());
        label.setFont(sample.getFont());
        label.setForeground(sample.getForeground());
        label.setBounds(sample.getX(),sample.getY()+offset,sample.getWidth(),sample.getHeight());
        label.setToolTipText(text);
        panel.add(label);
    }

    public void setUserProfile(String displayName, String role, java.awt.image.BufferedImage photo) {
        ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel29, displayName, role, photo);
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
        UpComingTripDetails = new javax.swing.JPanel();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel1 = new javax.swing.JLabel();
        jSeparator6 = new javax.swing.JSeparator();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        stopsPanel = new javax.swing.JPanel();
        marker0 = new javax.swing.JLabel();
        link0 = new javax.swing.JPanel();
        marker1 = new javax.swing.JLabel();
        link1 = new javax.swing.JPanel();
        marker2 = new javax.swing.JLabel();
        link2 = new javax.swing.JPanel();
        marker3 = new javax.swing.JLabel();
        link3 = new javax.swing.JPanel();
        marker4 = new javax.swing.JLabel();
        time0 = new javax.swing.JLabel();
        stop0 = new javax.swing.JLabel();
        note0 = new javax.swing.JLabel();
        time1 = new javax.swing.JLabel();
        stop1 = new javax.swing.JLabel();
        note1 = new javax.swing.JLabel();
        time2 = new javax.swing.JLabel();
        stop2 = new javax.swing.JLabel();
        time3 = new javax.swing.JLabel();
        stop3 = new javax.swing.JLabel();
        time4 = new javax.swing.JLabel();
        stop4 = new javax.swing.JLabel();
        note4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jSeparator4 = new javax.swing.JSeparator();
        jLabel5 = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();


        jPanel1.setBackground(new java.awt.Color(255, 247, 245));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));
        jPanel1.setForeground(new java.awt.Color(112, 112, 112));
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
        BtnMyTrip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png"))); // NOI18N
        BtnMyTrip.setText("    My Trip");
        BtnMyTrip.setBorder(null);
        BtnMyTrip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BtnMyTrip.setPreferredSize(new java.awt.Dimension(215, 42));
        BtnMyTrip.addActionListener(this::BtnMyTripActionPerformed);

        BtnNotifications.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnNotifications.setForeground(new java.awt.Color(25, 25, 25));
        BtnNotifications.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/notifications.png"))); // NOI18N
        BtnNotifications.setText("    Notifications");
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
        jLabel3.setText("Trip Details");

        jLabel4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(112, 112, 112));
        jLabel4.setText("Trip  T-31");

        UpComingTripDetails.setBackground(new java.awt.Color(255, 255, 255));
        UpComingTripDetails.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));
        UpComingTripDetails.setPreferredSize(new java.awt.Dimension(605, 416));

        jLabel1.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jLabel1.setText("Kathmandu   →  Pokhara");

        jLabel6.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel6.setText("Distance");

        jLabel7.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel7.setText("Travel Time");

        jLabel8.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel8.setText("Fare");

        jLabel9.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel9.setText("Passangers");

        jLabel10.setBackground(new java.awt.Color(255, 240, 204));
        jLabel10.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(153, 94, 0));
        jLabel10.setText("   Awating Reply");
        jLabel10.setOpaque(true);

        jLabel11.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        jLabel11.setText("200 KM");

        jLabel12.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        jLabel12.setText("6h 30m");

        jLabel13.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        jLabel13.setText("Rs.1000");

        jLabel14.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        jLabel14.setText("20 of 40");

        jLabel15.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jLabel15.setText("Stops");

        stopsPanel.setBackground(new java.awt.Color(255, 255, 255));
        stopsPanel.setLayout(null);

        marker0.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        marker0.setForeground(new java.awt.Color(255, 137, 172));
        marker0.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        marker0.setText("●");
        stopsPanel.add(marker0);
        marker0.setBounds(93, 9, 20, 24);

        link0.setBackground(new java.awt.Color(255, 137, 172));
        link0.setLayout(null);
        stopsPanel.add(link0);
        link0.setBounds(102, 27, 2, 42);

        marker1.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        marker1.setForeground(new java.awt.Color(255, 137, 172));
        marker1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        marker1.setText("○");
        stopsPanel.add(marker1);
        marker1.setBounds(93, 63, 20, 24);

        link1.setBackground(new java.awt.Color(255, 137, 172));
        link1.setLayout(null);
        stopsPanel.add(link1);
        link1.setBounds(102, 81, 2, 42);

        marker2.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        marker2.setForeground(new java.awt.Color(255, 137, 172));
        marker2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        marker2.setText("○");
        stopsPanel.add(marker2);
        marker2.setBounds(93, 117, 20, 24);

        link2.setBackground(new java.awt.Color(255, 137, 172));
        link2.setLayout(null);
        stopsPanel.add(link2);
        link2.setBounds(102, 135, 2, 42);

        marker3.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        marker3.setForeground(new java.awt.Color(255, 137, 172));
        marker3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        marker3.setText("○");
        stopsPanel.add(marker3);
        marker3.setBounds(93, 171, 20, 24);

        link3.setBackground(new java.awt.Color(255, 137, 172));
        link3.setLayout(null);
        stopsPanel.add(link3);
        link3.setBounds(102, 189, 2, 42);

        marker4.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        marker4.setForeground(new java.awt.Color(255, 137, 172));
        marker4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        marker4.setText("●");
        stopsPanel.add(marker4);
        marker4.setBounds(93, 225, 20, 24);

        time0.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        time0.setForeground(new java.awt.Color(34, 34, 34));
        time0.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        time0.setText("6:30 AM");
        stopsPanel.add(time0);
        time0.setBounds(7, 11, 85, 20);

        stop0.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        stop0.setForeground(new java.awt.Color(34, 34, 34));
        stop0.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        stop0.setText("Kathmandu (Kalanki)");
        stopsPanel.add(stop0);
        stop0.setBounds(125, 11, 340, 20);

        note0.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        note0.setForeground(new java.awt.Color(109, 107, 105));
        note0.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        note0.setText("Boarding point");
        stopsPanel.add(note0);
        note0.setBounds(125, 27, 370, 16);

        time1.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        time1.setForeground(new java.awt.Color(34, 34, 34));
        time1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        time1.setText("9:00 AM");
        stopsPanel.add(time1);
        time1.setBounds(7, 65, 85, 20);

        stop1.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        stop1.setForeground(new java.awt.Color(34, 34, 34));
        stop1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        stop1.setText("Mugling");
        stopsPanel.add(stop1);
        stop1.setBounds(125, 65, 340, 20);

        note1.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        note1.setForeground(new java.awt.Color(109, 107, 105));
        note1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        note1.setText("15 min break");
        stopsPanel.add(note1);
        note1.setBounds(125, 81, 370, 16);

        time2.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        time2.setForeground(new java.awt.Color(34, 34, 34));
        time2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        time2.setText("10:15 AM");
        stopsPanel.add(time2);
        time2.setBounds(7, 119, 85, 20);

        stop2.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        stop2.setForeground(new java.awt.Color(34, 34, 34));
        stop2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        stop2.setText("Damauli");
        stopsPanel.add(stop2);
        stop2.setBounds(125, 119, 340, 20);

        time3.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        time3.setForeground(new java.awt.Color(34, 34, 34));
        time3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        time3.setText("11:00 AM");
        stopsPanel.add(time3);
        time3.setBounds(7, 173, 85, 20);

        stop3.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        stop3.setForeground(new java.awt.Color(34, 34, 34));
        stop3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        stop3.setText("Dumre");
        stopsPanel.add(stop3);
        stop3.setBounds(125, 173, 340, 20);

        time4.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        time4.setForeground(new java.awt.Color(34, 34, 34));
        time4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        time4.setText("1:00 PM");
        stopsPanel.add(time4);
        time4.setBounds(7, 227, 85, 20);

        stop4.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        stop4.setForeground(new java.awt.Color(34, 34, 34));
        stop4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        stop4.setText("Pokhara (Prithvi Chowk)");
        stopsPanel.add(stop4);
        stop4.setBounds(125, 227, 340, 20);

        note4.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        note4.setForeground(new java.awt.Color(109, 107, 105));
        note4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        note4.setText("Final stop");
        stopsPanel.add(note4);
        note4.setBounds(125, 243, 370, 16);

        javax.swing.GroupLayout UpComingTripDetailsLayout = new javax.swing.GroupLayout(UpComingTripDetails);
        UpComingTripDetails.setLayout(UpComingTripDetailsLayout);
        UpComingTripDetailsLayout.setHorizontalGroup(
            UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator3)
            .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                        .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 115, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(34, 34, 34))
                            .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                                .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap())))
                    .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                        .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator6)
                            .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 51, Short.MAX_VALUE)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap())
                    .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(stopsPanel, 0, 513, Short.MAX_VALUE)))
        );
        UpComingTripDetailsLayout.setVerticalGroup(
            UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(UpComingTripDetailsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(4, 4, 4)))
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(UpComingTripDetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel12)
                        .addComponent(jLabel13)
                        .addComponent(jLabel14))
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(stopsPanel, 260, 276, Short.MAX_VALUE)
                .addGap(11, 11, 11))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));
        jPanel3.setPreferredSize(new java.awt.Dimension(305, 303));

        jLabel5.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jLabel5.setText("Your Assignment");

        jButton2.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jButton2.setForeground(new java.awt.Color(185, 28, 28));
        jButton2.setText("Reject");
        jButton2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));
        jButton2.setPreferredSize(new java.awt.Dimension(68, 29));

        jButton3.setBackground(new java.awt.Color(255, 133, 169));
        jButton3.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jButton3.setText("Accept");
        jButton3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        jLabel16.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(112, 112, 112));
        jLabel16.setText("Date");

        jLabel17.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(112, 112, 112));
        jLabel17.setText("Vehicle");

        jLabel18.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(112, 112, 112));
        jLabel18.setText("Plate");

        jLabel19.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(112, 112, 112));
        jLabel19.setText("Driver");

        jLabel20.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(112, 112, 112));
        jLabel20.setText("Helper");

        jLabel22.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel22.setText("3 Nov 2026");

        jLabel23.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel23.setText("Tourist Bus");

        jLabel24.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel24.setText("BA 2 KHA 4521");

        jLabel27.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel27.setText("Binod Kc");

        jLabel28.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel28.setText("Anita");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator4)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jSeparator5)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, 293, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, 79, Short.MAX_VALUE)
                                    .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel22, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel23, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel24, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel27, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel28, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(jLabel22))
                .addGap(12, 12, 12)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(jLabel23))
                .addGap(12, 12, 12)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(jLabel24))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jLabel27))
                .addGap(10, 10, 10)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(jLabel28))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jButton1.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/dashboard.png"))); // NOI18N
        jButton1.setText("Back to dashboard");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 985, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(UpComingTripDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 521, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(37, 37, 37)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 339, Short.MAX_VALUE)
                                            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(58, 58, 58))))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(UpComingTripDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 426, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(172, Short.MAX_VALUE))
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
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

    }// </editor-fold>//GEN-END:initComponents

    private void BtnLogOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnLogOutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnLogOutActionPerformed

    private void BtnNotificationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnNotificationsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnNotificationsActionPerformed

    private void BtnMyTripActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnMyTripActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnMyTripActionPerformed

    private void BtnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDashboardActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnDashboardActionPerformed

    private void BtnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnManageProfileActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnManageProfileActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        View.launch(Trip_Details::new);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnDashboard;
    private javax.swing.JButton BtnLogOut;
    private javax.swing.JButton BtnManageProfile;
    private javax.swing.JButton BtnMyTrip;
    private javax.swing.JButton BtnNotifications;
    private javax.swing.JButton BtnSetting;
    private javax.swing.JLabel Logo;
    private javax.swing.JPanel UpComingTripDetails;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JPanel link0;
    private javax.swing.JPanel link1;
    private javax.swing.JPanel link2;
    private javax.swing.JPanel link3;
    private javax.swing.JLabel marker0;
    private javax.swing.JLabel marker1;
    private javax.swing.JLabel marker2;
    private javax.swing.JLabel marker3;
    private javax.swing.JLabel marker4;
    private javax.swing.JLabel note0;
    private javax.swing.JLabel note1;
    private javax.swing.JLabel note4;
    private javax.swing.JLabel stop0;
    private javax.swing.JLabel stop1;
    private javax.swing.JLabel stop2;
    private javax.swing.JLabel stop3;
    private javax.swing.JLabel stop4;
    private javax.swing.JPanel stopsPanel;
    private javax.swing.JLabel time0;
    private javax.swing.JLabel time1;
    private javax.swing.JLabel time2;
    private javax.swing.JLabel time3;
    private javax.swing.JLabel time4;
    // End of variables declaration//GEN-END:variables
}
