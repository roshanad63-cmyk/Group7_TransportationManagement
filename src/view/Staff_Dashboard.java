package view;

import controller.DashboardController;
import dao.DashboardDao.*;

public class Staff_Dashboard extends javax.swing.JPanel {
    public Staff_Dashboard() {
        initComponents();
        btnDashboard.setIcon(ViewIcons.DASHBOARD);
        btnBookings.setIcon(ViewIcons.BOOKINGS);
        btnAssignment.setIcon(ViewIcons.ASSIGNMENT);
        btnVehicles.setIcon(ViewIcons.VEHICLES);
        btnDrivers.setIcon(ViewIcons.DRIVERS);
        btnUsers.setIcon(ViewIcons.USERS);
        btnReports.setIcon(ViewIcons.REPORTS);
        btnProfile.setIcon(ViewIcons.PROFILE);
        btnSettings.setIcon(ViewIcons.SETTINGS);
        btnLogout.setIcon(ViewIcons.LOGOUT);
        bell.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(sidebar, logo, btnDashboard);
        setUserProfile(userName.getText(), roleLabel.getText(), null);
        for (javax.swing.JButton link : new javax.swing.JButton[]{
            requestsAll, requestsRow1Cell2, requestsRow1Cell3, requestsRow2Cell2, requestsRow2Cell3, requestsRow3Cell2, requestsRow3Cell3, assignmentsAll, assignmentsRow1Cell3, assignmentsRow2Cell3, assignmentsRow3Cell3
        }) {
            link.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }
        setMinimumSize(new java.awt.Dimension(1140, 680));
        dashboard = new DashboardController(this, "STAFF", this::display);
        dashboard.bindBell(bell);
        DashboardTable.upcoming(upcomingTable);
        upcomingTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(event)) passengers(upcomingTable.rowAtPoint(event.getPoint()));
            }
        });
        upcomingTable.registerKeyboardAction(e -> passengers(upcomingTable.getSelectedRow()),
                javax.swing.KeyStroke.getKeyStroke("ENTER"), WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        requestsAll.addActionListener(e -> dashboard.review(pendingBookings));
        assignmentsAll.addActionListener(e -> dashboard.assign(dashboard.choose("Trips needing assignment", openTrips)));
        requestsRow1Cell2.addActionListener(e -> dashboard.decide(pendingBookings.get(0), true));
        requestsRow1Cell3.addActionListener(e -> dashboard.decide(pendingBookings.get(0), false));
        assignmentsRow1Cell3.addActionListener(e -> dashboard.assign(openTrips.get(0)));
        requestsRow2Cell2.addActionListener(e -> dashboard.decide(pendingBookings.get(1), true));
        requestsRow2Cell3.addActionListener(e -> dashboard.decide(pendingBookings.get(1), false));
        assignmentsRow2Cell3.addActionListener(e -> dashboard.assign(openTrips.get(1)));
        requestsRow3Cell2.addActionListener(e -> dashboard.decide(pendingBookings.get(2), true));
        requestsRow3Cell3.addActionListener(e -> dashboard.decide(pendingBookings.get(2), false));
        assignmentsRow3Cell3.addActionListener(e -> dashboard.assign(openTrips.get(2)));
    }

    private final DashboardController dashboard;

    private java.util.List<Booking> pendingBookings = java.util.List.of();
    private java.util.List<Trip> openTrips = java.util.List.of();

    private java.util.List<Trip> upcoming = java.util.List.of();

    private void passengers(int i) {
        if (i >= 0 && i < upcoming.size()) dashboard.passengers(upcoming.get(i));
    }

    private void display(Snapshot data) {
        upcoming = data.upcoming();
        var rows = (javax.swing.table.DefaultTableModel) upcomingTable.getModel();
        rows.setRowCount(0);
        if (upcoming.isEmpty()) rows.addRow(new Object[]{"No trips", "", "", "", ""});
        for (var t : upcoming) rows.addRow(new Object[]{"T-" + t.id(), t.route(), t.departure(),
                t.seats() + " / " + t.capacity(), "View passengers"});
        setUserProfile(data.user().getFullName(), "Staff", null);
        pendingBookings = data.bookings();
        openTrips = data.trips();
        var c = data.counts();
        metric1Value.setText("" + pendingBookings.size());
        metric1Hint.setText(pendingBookings.stream().filter(Booking::today).count() + " new today");
        metric2Value.setText("" + openTrips.size());
        metric2Hint.setText(openTrips.isEmpty() ? "All assigned" : "Next: " + openTrips.get(0).departure());
        metric3Value.setText(c.available() + " / " + c.vehicles());
        metric3Hint.setText((c.vehicles() - c.available()) + " unavailable");
        metric4Value.setText(c.free() + " / " + c.crew());
        metric4Hint.setText((c.crew() - c.free()) + " assigned or unavailable");
        javax.swing.JLabel[][] passengers = {
            {requestsRow1Cell0, requestsRow1Cell1},
            {requestsRow2Cell0, requestsRow2Cell1},
            {requestsRow3Cell0, requestsRow3Cell1}
        };
        javax.swing.JLabel[][] trips = {
            {assignmentsRow1Cell0, assignmentsRow1Cell1, assignmentsRow1Cell2},
            {assignmentsRow2Cell0, assignmentsRow2Cell1, assignmentsRow2Cell2},
            {assignmentsRow3Cell0, assignmentsRow3Cell1, assignmentsRow3Cell2}
        };
        javax.swing.JButton[][] actions = {
            {requestsRow1Cell2, requestsRow1Cell3, assignmentsRow1Cell3},
            {requestsRow2Cell2, requestsRow2Cell3, assignmentsRow2Cell3},
            {requestsRow3Cell2, requestsRow3Cell3, assignmentsRow3Cell3}
        };
        for (int i = 0; i < 3; i++) {
            Booking b = i < pendingBookings.size() ? pendingBookings.get(i) : null;
            Trip t = i < openTrips.size() ? openTrips.get(i) : null;
            passengers[i][0].setText(b == null ? (i == 0 ? "No requests" : "") : b.passenger());
            passengers[i][1].setText(b == null ? "" : b.route());
            trips[i][0].setText(t == null ? (i == 0 ? "None" : "") : "T-" + t.id());
            trips[i][1].setText(t == null ? "" : t.route());
            trips[i][2].setText(t == null ? "" : t.departure());
            actions[i][0].setEnabled(b != null);
            actions[i][1].setEnabled(b != null);
            actions[i][2].setEnabled(t != null);
            actions[i][2].setText(t == null ? "" : "<html><u>Assign</u></html>");
            actions[i][2].setToolTipText(t == null ? null : t.needsDriver() ? "Assign a driver" : "Assign a helper");
        }
    }

    public void setUserProfile(String displayName, String role, java.awt.image.BufferedImage photo) {
        ViewIcons.setUserProfile(userName, roleLabel, avatar, displayName, role, photo);
    }

    public static void main(String[] args) {
        View.launch(Staff_Dashboard::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        upcomingScroll = new javax.swing.JScrollPane();
        upcomingTable = new javax.swing.JTable();
        upcomingTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {{"T-310", "Kathmandu → Pokhara", "3 Nov, 6:30 AM", "22 / 40", "View passengers"}}, new String[] {"Trip", "Route", "Departure", "Seats booked", "Action"}) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        upcomingScroll.setViewportView(upcomingTable);

        btnDashboard = new javax.swing.JButton();
        btnBookings = new javax.swing.JButton();
        btnAssignment = new javax.swing.JButton();
        btnVehicles = new javax.swing.JButton();
        btnDrivers = new javax.swing.JButton();
        btnUsers = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnProfile = new javax.swing.JButton();
        btnSettings = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        logo = new javax.swing.JLabel();
        sidebarLine = new javax.swing.JLabel();
        menuLabel = new javax.swing.JLabel();
        sidebar = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        bell = new javax.swing.JLabel();
        avatar = new javax.swing.JLabel();
        userName = new javax.swing.JLabel();
        roleLabel = new javax.swing.JLabel();
        header = new javax.swing.JPanel();
        headerLine = new javax.swing.JLabel();
        intro = new javax.swing.JLabel();
        metric1Title = new javax.swing.JLabel();
        metric1Value = new javax.swing.JLabel();
        metric1Hint = new javax.swing.JLabel();
        metric1 = new javax.swing.JPanel();
        metric2Title = new javax.swing.JLabel();
        metric2Value = new javax.swing.JLabel();
        metric2Hint = new javax.swing.JLabel();
        metric2 = new javax.swing.JPanel();
        metric3Title = new javax.swing.JLabel();
        metric3Value = new javax.swing.JLabel();
        metric3Hint = new javax.swing.JLabel();
        metric3 = new javax.swing.JPanel();
        metric4Title = new javax.swing.JLabel();
        metric4Value = new javax.swing.JLabel();
        metric4Hint = new javax.swing.JLabel();
        metric4 = new javax.swing.JPanel();
        requestsTitle = new javax.swing.JLabel();
        requestsAll = new javax.swing.JButton();
        requestsRow0Cell0 = new javax.swing.JLabel();
        requestsRow0Cell1 = new javax.swing.JLabel();
        requestsRow0 = new javax.swing.JPanel();
        requestsRow0Line = new javax.swing.JLabel();
        requestsRow1Cell0 = new javax.swing.JLabel();
        requestsRow1Cell1 = new javax.swing.JLabel();
        requestsRow1Cell2 = new javax.swing.JButton();
        requestsRow1Cell3 = new javax.swing.JButton();
        requestsRow1 = new javax.swing.JPanel();
        requestsRow1Line = new javax.swing.JLabel();
        requestsRow2Cell0 = new javax.swing.JLabel();
        requestsRow2Cell1 = new javax.swing.JLabel();
        requestsRow2Cell2 = new javax.swing.JButton();
        requestsRow2Cell3 = new javax.swing.JButton();
        requestsRow2 = new javax.swing.JPanel();
        requestsRow2Line = new javax.swing.JLabel();
        requestsRow3Cell0 = new javax.swing.JLabel();
        requestsRow3Cell1 = new javax.swing.JLabel();
        requestsRow3Cell2 = new javax.swing.JButton();
        requestsRow3Cell3 = new javax.swing.JButton();
        requestsRow3 = new javax.swing.JPanel();
        requestsRow3Line = new javax.swing.JLabel();
        requests = new javax.swing.JPanel();
        assignmentsTitle = new javax.swing.JLabel();
        assignmentsAll = new javax.swing.JButton();
        assignmentsRow0Cell0 = new javax.swing.JLabel();
        assignmentsRow0Cell1 = new javax.swing.JLabel();
        assignmentsRow0Cell2 = new javax.swing.JLabel();
        assignmentsRow0 = new javax.swing.JPanel();
        assignmentsRow0Line = new javax.swing.JLabel();
        assignmentsRow1Cell0 = new javax.swing.JLabel();
        assignmentsRow1Cell1 = new javax.swing.JLabel();
        assignmentsRow1Cell2 = new javax.swing.JLabel();
        assignmentsRow1Cell3 = new javax.swing.JButton();
        assignmentsRow1 = new javax.swing.JPanel();
        assignmentsRow1Line = new javax.swing.JLabel();
        assignmentsRow2Cell0 = new javax.swing.JLabel();
        assignmentsRow2Cell1 = new javax.swing.JLabel();
        assignmentsRow2Cell2 = new javax.swing.JLabel();
        assignmentsRow2Cell3 = new javax.swing.JButton();
        assignmentsRow2 = new javax.swing.JPanel();
        assignmentsRow2Line = new javax.swing.JLabel();
        assignmentsRow3Cell0 = new javax.swing.JLabel();
        assignmentsRow3Cell1 = new javax.swing.JLabel();
        assignmentsRow3Cell2 = new javax.swing.JLabel();
        assignmentsRow3Cell3 = new javax.swing.JButton();
        assignmentsRow3 = new javax.swing.JPanel();
        assignmentsRow3Line = new javax.swing.JLabel();
        assignments = new javax.swing.JPanel();
        workspace = new javax.swing.JPanel();

        btnDashboard.setBackground(new java.awt.Color(0xff85a9));
        btnDashboard.setForeground(new java.awt.Color(0x191919));
        btnDashboard.setFont(new java.awt.Font("Arial", 1, 18));
        btnDashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/dashboard.png")));
        btnDashboard.setText("    Dashboard");
        btnDashboard.setHorizontalAlignment(2);
        btnDashboard.setBorder(null);
        btnDashboard.setBorderPainted(false);
        btnDashboard.setOpaque(true);

        btnBookings.setBackground(new java.awt.Color(0xffffff));
        btnBookings.setForeground(new java.awt.Color(0x191919));
        btnBookings.setFont(new java.awt.Font("Arial", 0, 18));
        btnBookings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png")));
        btnBookings.setText("    Bookings");
        btnBookings.setHorizontalAlignment(2);
        btnBookings.setBorder(null);
        btnBookings.setBorderPainted(false);
        btnBookings.setOpaque(true);

        btnAssignment.setBackground(new java.awt.Color(0xffffff));
        btnAssignment.setForeground(new java.awt.Color(0x191919));
        btnAssignment.setFont(new java.awt.Font("Arial", 0, 18));
        btnAssignment.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png")));
        btnAssignment.setText("    Trip Assignment");
        btnAssignment.setHorizontalAlignment(2);
        btnAssignment.setBorder(null);
        btnAssignment.setBorderPainted(false);
        btnAssignment.setOpaque(true);

        btnVehicles.setBackground(new java.awt.Color(0xffffff));
        btnVehicles.setForeground(new java.awt.Color(0x191919));
        btnVehicles.setFont(new java.awt.Font("Arial", 0, 18));
        btnVehicles.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/vehicles.png")));
        btnVehicles.setText("    Vehicle Availability");
        btnVehicles.setHorizontalAlignment(2);
        btnVehicles.setBorder(null);
        btnVehicles.setBorderPainted(false);
        btnVehicles.setOpaque(true);

        btnDrivers.setBackground(new java.awt.Color(0xffffff));
        btnDrivers.setForeground(new java.awt.Color(0x191919));
        btnDrivers.setFont(new java.awt.Font("Arial", 0, 18));
        btnDrivers.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/drivers.png")));
        btnDrivers.setText("    Driver Availability");
        btnDrivers.setHorizontalAlignment(2);
        btnDrivers.setBorder(null);
        btnDrivers.setBorderPainted(false);
        btnDrivers.setOpaque(true);

        btnUsers.setBackground(new java.awt.Color(0xffffff));
        btnUsers.setForeground(new java.awt.Color(0x191919));
        btnUsers.setFont(new java.awt.Font("Arial", 0, 18));
        btnUsers.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/users.png")));
        btnUsers.setText("    Users");
        btnUsers.setHorizontalAlignment(2);
        btnUsers.setBorder(null);
        btnUsers.setBorderPainted(false);
        btnUsers.setOpaque(true);

        btnReports.setBackground(new java.awt.Color(0xffffff));
        btnReports.setForeground(new java.awt.Color(0x191919));
        btnReports.setFont(new java.awt.Font("Arial", 0, 18));
        btnReports.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/reports.png")));
        btnReports.setText("    Reports");
        btnReports.setHorizontalAlignment(2);
        btnReports.setBorder(null);
        btnReports.setBorderPainted(false);
        btnReports.setOpaque(true);

        btnProfile.setBackground(new java.awt.Color(0xffffff));
        btnProfile.setForeground(new java.awt.Color(0x191919));
        btnProfile.setFont(new java.awt.Font("Arial", 0, 18));
        btnProfile.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/profile.png")));
        btnProfile.setText("    Manage Profile");
        btnProfile.setHorizontalAlignment(2);
        btnProfile.setBorder(null);
        btnProfile.setBorderPainted(false);
        btnProfile.setOpaque(true);

        btnSettings.setBackground(new java.awt.Color(0xffffff));
        btnSettings.setForeground(new java.awt.Color(0x191919));
        btnSettings.setFont(new java.awt.Font("Arial", 0, 18));
        btnSettings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/settings.png")));
        btnSettings.setText("    Settings");
        btnSettings.setHorizontalAlignment(2);
        btnSettings.setBorder(null);
        btnSettings.setBorderPainted(false);
        btnSettings.setOpaque(true);

        btnLogout.setBackground(new java.awt.Color(0xffffff));
        btnLogout.setForeground(new java.awt.Color(0xc12026));
        btnLogout.setFont(new java.awt.Font("Arial", 0, 18));
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/logout.png")));
        btnLogout.setText("    Log out");
        btnLogout.setHorizontalAlignment(2);
        btnLogout.setBorder(null);
        btnLogout.setBorderPainted(false);
        btnLogout.setOpaque(true);

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/gati logo.png")));
        logo.setHorizontalAlignment(0);

        sidebarLine.setBackground(new java.awt.Color(0xe8e0dd));
        sidebarLine.setOpaque(true);

        menuLabel.setForeground(new java.awt.Color(0x777777));
        menuLabel.setFont(new java.awt.Font("Arial", 0, 12));
        menuLabel.setText("MENU");

        sidebar.setBackground(new java.awt.Color(0xffffff));
        sidebar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout sidebarLayout = new javax.swing.GroupLayout(sidebar);
        sidebar.setLayout(sidebarLayout);
        sidebarLayout.setHorizontalGroup(
            sidebarLayout.createParallelGroup()
                .addComponent(logo, 0, 238, Short.MAX_VALUE)
                .addComponent(sidebarLine, 0, 238, Short.MAX_VALUE)
                .addGroup(sidebarLayout.createSequentialGroup()
                    .addGap(6, 6, 6)
                    .addGroup(sidebarLayout.createParallelGroup()
                        .addComponent(menuLabel, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnDashboard, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnBookings, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnAssignment, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnVehicles, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnDrivers, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnUsers, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnReports, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnProfile, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnSettings, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnLogout, 0, 226, Short.MAX_VALUE))
                    .addGap(6, 6, 6))
        );
        sidebarLayout.setVerticalGroup(
            sidebarLayout.createParallelGroup()
                .addGroup(sidebarLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(logo, 54, 54, 54)
                    .addGap(11, 11, 11)
                    .addComponent(sidebarLine, 1, 1, 1)
                    .addGap(13, 13, 13)
                    .addComponent(menuLabel, 16, 16, 16)
                    .addGap(7, 7, 7)
                    .addComponent(btnDashboard, 42, 42, 42)
                    .addComponent(btnBookings, 42, 42, 42)
                    .addComponent(btnAssignment, 42, 42, 42)
                    .addComponent(btnVehicles, 42, 42, 42)
                    .addComponent(btnDrivers, 42, 42, 42)
                    .addComponent(btnUsers, 42, 42, 42)
                    .addComponent(btnReports, 42, 42, 42)
                    .addComponent(btnProfile, 42, 42, 42)
                    .addGap(0, 164, Short.MAX_VALUE)
                    .addComponent(btnSettings, 42, 42, 42)
                    .addComponent(btnLogout, 42, 42, 42)
                    .addGap(20, 20, 20))
        );

        pageTitle.setForeground(new java.awt.Color(0x222222));
        pageTitle.setFont(new java.awt.Font("Arial", 1, 24));
        pageTitle.setText("Dashboard");

        bell.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bell.png")));
        bell.setHorizontalAlignment(0);

        avatar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        avatar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/rt.png"))); // NOI18N

        userName.setForeground(new java.awt.Color(0x222222));
        userName.setFont(new java.awt.Font("Arial", 1, 16));
        userName.setText("Ramesh Thapa");

        roleLabel.setForeground(new java.awt.Color(0x707070));
        roleLabel.setFont(new java.awt.Font("Arial", 0, 12));
        roleLabel.setText("Staff");

        header.setBackground(new java.awt.Color(0xfff7f5));
        javax.swing.GroupLayout headerLayout = new javax.swing.GroupLayout(header);
        header.setLayout(headerLayout);
        headerLayout.setHorizontalGroup(
            headerLayout.createParallelGroup()
                .addGroup(headerLayout.createSequentialGroup()
                    .addGap(30, 30, 30)
                    .addComponent(pageTitle, 0, 650, Short.MAX_VALUE)
                    .addComponent(bell, 20, 20, 20)
                    .addComponent(avatar, 68, 68, 68)
                    .addGroup(headerLayout.createParallelGroup()
                        .addComponent(userName, 165, 165, 165)
                        .addComponent(roleLabel, 165, 165, 165))
                    .addGap(25, 25, 25))
        );
        headerLayout.setVerticalGroup(
            headerLayout.createParallelGroup()
                .addComponent(pageTitle, 78, 78, 78)
                .addComponent(bell, 78, 78, 78)
                .addGroup(headerLayout.createSequentialGroup()
                    .addGap(15, 15, 15)
                    .addComponent(avatar, 48, 48, 48))
                .addGroup(headerLayout.createSequentialGroup()
                    .addGap(19, 19, 19)
                    .addComponent(userName, 21, 21, 21)
                    .addComponent(roleLabel, 18, 18, 18))
        );

        headerLine.setBackground(new java.awt.Color(0xe8e0dd));
        headerLine.setOpaque(true);

        intro.setForeground(new java.awt.Color(0x707070));
        intro.setFont(new java.awt.Font("Arial", 0, 13));
        intro.setText("Today at a glance.");

        metric1Title.setForeground(new java.awt.Color(0x707070));
        metric1Title.setFont(new java.awt.Font("Arial", 0, 13));
        metric1Title.setText("Pending booking requests");

        metric1Value.setForeground(new java.awt.Color(0x222222));
        metric1Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric1Value.setText("6");

        metric1Hint.setForeground(new java.awt.Color(0x707070));
        metric1Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric1Hint.setText("2 new today");

        metric1.setBackground(new java.awt.Color(0xffffff));
        metric1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout metric1Layout = new javax.swing.GroupLayout(metric1);
        metric1.setLayout(metric1Layout);
        metric1Layout.setHorizontalGroup(
            metric1Layout.createParallelGroup()
                .addGroup(metric1Layout.createSequentialGroup()
                    .addGap(17, 17, 17)
                    .addGroup(metric1Layout.createParallelGroup()
                        .addComponent(metric1Title, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric1Value, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric1Hint, 0, 178, Short.MAX_VALUE))
                    .addGap(15, 15, 15))
        );
        metric1Layout.setVerticalGroup(
            metric1Layout.createParallelGroup()
                .addGroup(metric1Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(metric1Title, 20, 20, 20)
                    .addComponent(metric1Value, 38, 38, 38)
                    .addComponent(metric1Hint, 19, 19, 19)
                    .addGap(0, 14, Short.MAX_VALUE))
        );

        metric2Title.setForeground(new java.awt.Color(0x707070));
        metric2Title.setFont(new java.awt.Font("Arial", 0, 13));
        metric2Title.setText("Trips needing assignment");

        metric2Value.setForeground(new java.awt.Color(0x222222));
        metric2Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric2Value.setText("4");

        metric2Hint.setForeground(new java.awt.Color(0x707070));
        metric2Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric2Hint.setText("Next: 3 Nov");

        metric2.setBackground(new java.awt.Color(0xffffff));
        metric2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout metric2Layout = new javax.swing.GroupLayout(metric2);
        metric2.setLayout(metric2Layout);
        metric2Layout.setHorizontalGroup(
            metric2Layout.createParallelGroup()
                .addGroup(metric2Layout.createSequentialGroup()
                    .addGap(17, 17, 17)
                    .addGroup(metric2Layout.createParallelGroup()
                        .addComponent(metric2Title, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric2Value, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric2Hint, 0, 178, Short.MAX_VALUE))
                    .addGap(15, 15, 15))
        );
        metric2Layout.setVerticalGroup(
            metric2Layout.createParallelGroup()
                .addGroup(metric2Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(metric2Title, 20, 20, 20)
                    .addComponent(metric2Value, 38, 38, 38)
                    .addComponent(metric2Hint, 19, 19, 19)
                    .addGap(0, 14, Short.MAX_VALUE))
        );

        metric3Title.setForeground(new java.awt.Color(0x707070));
        metric3Title.setFont(new java.awt.Font("Arial", 0, 13));
        metric3Title.setText("Vehicles available");

        metric3Value.setForeground(new java.awt.Color(0x222222));
        metric3Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric3Value.setText("9 / 12");

        metric3Hint.setForeground(new java.awt.Color(0x707070));
        metric3Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric3Hint.setText("3 unavailable");

        metric3.setBackground(new java.awt.Color(0xffffff));
        metric3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout metric3Layout = new javax.swing.GroupLayout(metric3);
        metric3.setLayout(metric3Layout);
        metric3Layout.setHorizontalGroup(
            metric3Layout.createParallelGroup()
                .addGroup(metric3Layout.createSequentialGroup()
                    .addGap(17, 17, 17)
                    .addGroup(metric3Layout.createParallelGroup()
                        .addComponent(metric3Title, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric3Value, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric3Hint, 0, 178, Short.MAX_VALUE))
                    .addGap(15, 15, 15))
        );
        metric3Layout.setVerticalGroup(
            metric3Layout.createParallelGroup()
                .addGroup(metric3Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(metric3Title, 20, 20, 20)
                    .addComponent(metric3Value, 38, 38, 38)
                    .addComponent(metric3Hint, 19, 19, 19)
                    .addGap(0, 14, Short.MAX_VALUE))
        );

        metric4Title.setForeground(new java.awt.Color(0x707070));
        metric4Title.setFont(new java.awt.Font("Arial", 0, 13));
        metric4Title.setText("Drivers and helpers free");

        metric4Value.setForeground(new java.awt.Color(0x222222));
        metric4Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric4Value.setText("7 / 10");

        metric4Hint.setForeground(new java.awt.Color(0x707070));
        metric4Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric4Hint.setText("3 on trips");

        metric4.setBackground(new java.awt.Color(0xffffff));
        metric4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout metric4Layout = new javax.swing.GroupLayout(metric4);
        metric4.setLayout(metric4Layout);
        metric4Layout.setHorizontalGroup(
            metric4Layout.createParallelGroup()
                .addGroup(metric4Layout.createSequentialGroup()
                    .addGap(17, 17, 17)
                    .addGroup(metric4Layout.createParallelGroup()
                        .addComponent(metric4Title, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric4Value, 0, 178, Short.MAX_VALUE)
                        .addComponent(metric4Hint, 0, 178, Short.MAX_VALUE))
                    .addGap(15, 15, 15))
        );
        metric4Layout.setVerticalGroup(
            metric4Layout.createParallelGroup()
                .addGroup(metric4Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(metric4Title, 20, 20, 20)
                    .addComponent(metric4Value, 38, 38, 38)
                    .addComponent(metric4Hint, 19, 19, 19)
                    .addGap(0, 14, Short.MAX_VALUE))
        );

        requestsTitle.setForeground(new java.awt.Color(0x222222));
        requestsTitle.setFont(new java.awt.Font("Arial", 1, 16));
        requestsTitle.setText("Booking requests");

        requestsAll.setForeground(new java.awt.Color(0x222222));
        requestsAll.setFont(new java.awt.Font("Arial", 0, 14));
        requestsAll.setText("<html><u>View all</u></html>");
        requestsAll.setBorder(null);
        requestsAll.setBorderPainted(false);
        requestsAll.setContentAreaFilled(false);

        requestsRow0Cell0.setForeground(new java.awt.Color(0x707070));
        requestsRow0Cell0.setFont(new java.awt.Font("Arial", 1, 13));
        requestsRow0Cell0.setText("Passenger");

        requestsRow0Cell1.setForeground(new java.awt.Color(0x707070));
        requestsRow0Cell1.setFont(new java.awt.Font("Arial", 1, 13));
        requestsRow0Cell1.setText("Route");

        requestsRow0.setBackground(new java.awt.Color(0xfbf3f0));
        javax.swing.GroupLayout requestsRow0Layout = new javax.swing.GroupLayout(requestsRow0);
        requestsRow0.setLayout(requestsRow0Layout);
        requestsRow0Layout.setHorizontalGroup(
            requestsRow0Layout.createParallelGroup()
                .addGroup(requestsRow0Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(requestsRow0Cell0, 133, 133, 133)
                    .addComponent(requestsRow0Cell1, 0, 108, Short.MAX_VALUE)
                    .addGap(136, 136, 136))
        );
        requestsRow0Layout.setVerticalGroup(
            requestsRow0Layout.createParallelGroup()
                .addComponent(requestsRow0Cell0, 41, 41, 41)
                .addComponent(requestsRow0Cell1, 41, 41, 41)
        );

        requestsRow0Line.setBackground(new java.awt.Color(0xe8e0dd));
        requestsRow0Line.setOpaque(true);

        requestsRow1Cell0.setForeground(new java.awt.Color(0x222222));
        requestsRow1Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        requestsRow1Cell0.setText("Sita Gurung");

        requestsRow1Cell1.setForeground(new java.awt.Color(0x222222));
        requestsRow1Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow1Cell1.setText("KTM → PKR");

        requestsRow1Cell2.setForeground(new java.awt.Color(0xd01352));
        requestsRow1Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow1Cell2.setText("<html><u>Approve</u></html>");
        requestsRow1Cell2.setBorder(null);
        requestsRow1Cell2.setBorderPainted(false);
        requestsRow1Cell2.setContentAreaFilled(false);

        requestsRow1Cell3.setForeground(new java.awt.Color(0xf00000));
        requestsRow1Cell3.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow1Cell3.setText("<html><u>Reject</u></html>");
        requestsRow1Cell3.setBorder(null);
        requestsRow1Cell3.setBorderPainted(false);
        requestsRow1Cell3.setContentAreaFilled(false);

        requestsRow1.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout requestsRow1Layout = new javax.swing.GroupLayout(requestsRow1);
        requestsRow1.setLayout(requestsRow1Layout);
        requestsRow1Layout.setHorizontalGroup(
            requestsRow1Layout.createParallelGroup()
                .addGroup(requestsRow1Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(requestsRow1Cell0, 133, 133, 133)
                    .addComponent(requestsRow1Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(requestsRow1Cell2, 64, 64, 64)
                    .addComponent(requestsRow1Cell3, 60, 60, 60)
                    .addGap(12, 12, 12))
        );
        requestsRow1Layout.setVerticalGroup(
            requestsRow1Layout.createParallelGroup()
                .addComponent(requestsRow1Cell0, 49, 49, 49)
                .addComponent(requestsRow1Cell1, 49, 49, 49)
                .addComponent(requestsRow1Cell2, 49, 49, 49)
                .addComponent(requestsRow1Cell3, 49, 49, 49)
        );

        requestsRow1Line.setBackground(new java.awt.Color(0xe8e0dd));
        requestsRow1Line.setOpaque(true);

        requestsRow2Cell0.setForeground(new java.awt.Color(0x222222));
        requestsRow2Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        requestsRow2Cell0.setText("Hari Rai");

        requestsRow2Cell1.setForeground(new java.awt.Color(0x222222));
        requestsRow2Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow2Cell1.setText("PKR → BTL");

        requestsRow2Cell2.setForeground(new java.awt.Color(0xd01352));
        requestsRow2Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow2Cell2.setText("<html><u>Approve</u></html>");
        requestsRow2Cell2.setBorder(null);
        requestsRow2Cell2.setBorderPainted(false);
        requestsRow2Cell2.setContentAreaFilled(false);

        requestsRow2Cell3.setForeground(new java.awt.Color(0xf00000));
        requestsRow2Cell3.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow2Cell3.setText("<html><u>Reject</u></html>");
        requestsRow2Cell3.setBorder(null);
        requestsRow2Cell3.setBorderPainted(false);
        requestsRow2Cell3.setContentAreaFilled(false);

        requestsRow2.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout requestsRow2Layout = new javax.swing.GroupLayout(requestsRow2);
        requestsRow2.setLayout(requestsRow2Layout);
        requestsRow2Layout.setHorizontalGroup(
            requestsRow2Layout.createParallelGroup()
                .addGroup(requestsRow2Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(requestsRow2Cell0, 133, 133, 133)
                    .addComponent(requestsRow2Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(requestsRow2Cell2, 64, 64, 64)
                    .addComponent(requestsRow2Cell3, 60, 60, 60)
                    .addGap(12, 12, 12))
        );
        requestsRow2Layout.setVerticalGroup(
            requestsRow2Layout.createParallelGroup()
                .addComponent(requestsRow2Cell0, 49, 49, 49)
                .addComponent(requestsRow2Cell1, 49, 49, 49)
                .addComponent(requestsRow2Cell2, 49, 49, 49)
                .addComponent(requestsRow2Cell3, 49, 49, 49)
        );

        requestsRow2Line.setBackground(new java.awt.Color(0xe8e0dd));
        requestsRow2Line.setOpaque(true);

        requestsRow3Cell0.setForeground(new java.awt.Color(0x222222));
        requestsRow3Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        requestsRow3Cell0.setText("Mina Tamang");

        requestsRow3Cell1.setForeground(new java.awt.Color(0x222222));
        requestsRow3Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow3Cell1.setText("KTM → CTW");

        requestsRow3Cell2.setForeground(new java.awt.Color(0xd01352));
        requestsRow3Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow3Cell2.setText("<html><u>Approve</u></html>");
        requestsRow3Cell2.setBorder(null);
        requestsRow3Cell2.setBorderPainted(false);
        requestsRow3Cell2.setContentAreaFilled(false);

        requestsRow3Cell3.setForeground(new java.awt.Color(0xf00000));
        requestsRow3Cell3.setFont(new java.awt.Font("Arial", 0, 14));
        requestsRow3Cell3.setText("<html><u>Reject</u></html>");
        requestsRow3Cell3.setBorder(null);
        requestsRow3Cell3.setBorderPainted(false);
        requestsRow3Cell3.setContentAreaFilled(false);

        requestsRow3.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout requestsRow3Layout = new javax.swing.GroupLayout(requestsRow3);
        requestsRow3.setLayout(requestsRow3Layout);
        requestsRow3Layout.setHorizontalGroup(
            requestsRow3Layout.createParallelGroup()
                .addGroup(requestsRow3Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(requestsRow3Cell0, 133, 133, 133)
                    .addComponent(requestsRow3Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(requestsRow3Cell2, 64, 64, 64)
                    .addComponent(requestsRow3Cell3, 60, 60, 60)
                    .addGap(12, 12, 12))
        );
        requestsRow3Layout.setVerticalGroup(
            requestsRow3Layout.createParallelGroup()
                .addComponent(requestsRow3Cell0, 49, 49, 49)
                .addComponent(requestsRow3Cell1, 49, 49, 49)
                .addComponent(requestsRow3Cell2, 49, 49, 49)
                .addComponent(requestsRow3Cell3, 49, 49, 49)
        );

        requestsRow3Line.setBackground(new java.awt.Color(0xe8e0dd));
        requestsRow3Line.setOpaque(true);

        requests.setBackground(new java.awt.Color(0xffffff));
        requests.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout requestsLayout = new javax.swing.GroupLayout(requests);
        requests.setLayout(requestsLayout);
        requestsLayout.setHorizontalGroup(
            requestsLayout.createParallelGroup()
                .addGroup(requestsLayout.createSequentialGroup()
                    .addGap(20, 20, 20)
                    .addComponent(requestsTitle, 0, 300, Short.MAX_VALUE)
                    .addComponent(requestsAll, 72, 72, 72)
                    .addGap(15, 15, 15))
                .addComponent(requestsRow0, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow1, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow2, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow3, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow0Line, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow1Line, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow2Line, 0, 442, Short.MAX_VALUE)
                .addComponent(requestsRow3Line, 0, 442, Short.MAX_VALUE)
        );
        requestsLayout.setVerticalGroup(
            requestsLayout.createParallelGroup()
                .addGroup(requestsLayout.createSequentialGroup()
                    .addGroup(requestsLayout.createParallelGroup()
                        .addComponent(requestsTitle, 42, 42, 42)
                        .addComponent(requestsAll, 42, 42, 42))
                    .addComponent(requestsRow0Line, 1, 1, 1)
                    .addComponent(requestsRow0, 41, 41, 41)
                    .addComponent(requestsRow1Line, 1, 1, 1)
                    .addComponent(requestsRow1, 49, 49, 49)
                    .addComponent(requestsRow2Line, 1, 1, 1)
                    .addComponent(requestsRow2, 49, 49, 49)
                    .addComponent(requestsRow3Line, 1, 1, 1)
                    .addComponent(requestsRow3, 49, 49, 49))
        );

        assignmentsTitle.setForeground(new java.awt.Color(0x222222));
        assignmentsTitle.setFont(new java.awt.Font("Arial", 1, 16));
        assignmentsTitle.setText("Trips needing assignment");

        assignmentsAll.setForeground(new java.awt.Color(0x222222));
        assignmentsAll.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsAll.setText("<html><u>View all</u></html>");
        assignmentsAll.setBorder(null);
        assignmentsAll.setBorderPainted(false);
        assignmentsAll.setContentAreaFilled(false);

        assignmentsRow0Cell0.setForeground(new java.awt.Color(0x707070));
        assignmentsRow0Cell0.setFont(new java.awt.Font("Arial", 1, 13));
        assignmentsRow0Cell0.setText("Trip");

        assignmentsRow0Cell1.setForeground(new java.awt.Color(0x707070));
        assignmentsRow0Cell1.setFont(new java.awt.Font("Arial", 1, 13));
        assignmentsRow0Cell1.setText("Route");

        assignmentsRow0Cell2.setForeground(new java.awt.Color(0x707070));
        assignmentsRow0Cell2.setFont(new java.awt.Font("Arial", 1, 13));
        assignmentsRow0Cell2.setText("Date and time");

        assignmentsRow0.setBackground(new java.awt.Color(0xfbf3f0));
        javax.swing.GroupLayout assignmentsRow0Layout = new javax.swing.GroupLayout(assignmentsRow0);
        assignmentsRow0.setLayout(assignmentsRow0Layout);
        assignmentsRow0Layout.setHorizontalGroup(
            assignmentsRow0Layout.createParallelGroup()
                .addGroup(assignmentsRow0Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(assignmentsRow0Cell0, 70, 70, 70)
                    .addComponent(assignmentsRow0Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(assignmentsRow0Cell2, 151, 151, 151)
                    .addGap(76, 76, 76))
        );
        assignmentsRow0Layout.setVerticalGroup(
            assignmentsRow0Layout.createParallelGroup()
                .addComponent(assignmentsRow0Cell0, 41, 41, 41)
                .addComponent(assignmentsRow0Cell1, 41, 41, 41)
                .addComponent(assignmentsRow0Cell2, 41, 41, 41)
        );

        assignmentsRow0Line.setBackground(new java.awt.Color(0xe8e0dd));
        assignmentsRow0Line.setOpaque(true);

        assignmentsRow1Cell0.setForeground(new java.awt.Color(0x222222));
        assignmentsRow1Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        assignmentsRow1Cell0.setText("T-310");

        assignmentsRow1Cell1.setForeground(new java.awt.Color(0x222222));
        assignmentsRow1Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow1Cell1.setText("KTM → PKR");

        assignmentsRow1Cell2.setForeground(new java.awt.Color(0x222222));
        assignmentsRow1Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow1Cell2.setText("3 Nov, 6:30 AM");

        assignmentsRow1Cell3.setForeground(new java.awt.Color(0xd01352));
        assignmentsRow1Cell3.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow1Cell3.setText("<html><u>Assign</u></html>");
        assignmentsRow1Cell3.setBorder(null);
        assignmentsRow1Cell3.setBorderPainted(false);
        assignmentsRow1Cell3.setContentAreaFilled(false);

        assignmentsRow1.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout assignmentsRow1Layout = new javax.swing.GroupLayout(assignmentsRow1);
        assignmentsRow1.setLayout(assignmentsRow1Layout);
        assignmentsRow1Layout.setHorizontalGroup(
            assignmentsRow1Layout.createParallelGroup()
                .addGroup(assignmentsRow1Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(assignmentsRow1Cell0, 70, 70, 70)
                    .addComponent(assignmentsRow1Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(assignmentsRow1Cell2, 151, 151, 151)
                    .addComponent(assignmentsRow1Cell3, 64, 64, 64)
                    .addGap(12, 12, 12))
        );
        assignmentsRow1Layout.setVerticalGroup(
            assignmentsRow1Layout.createParallelGroup()
                .addComponent(assignmentsRow1Cell0, 49, 49, 49)
                .addComponent(assignmentsRow1Cell1, 49, 49, 49)
                .addComponent(assignmentsRow1Cell2, 49, 49, 49)
                .addComponent(assignmentsRow1Cell3, 49, 49, 49)
        );

        assignmentsRow1Line.setBackground(new java.awt.Color(0xe8e0dd));
        assignmentsRow1Line.setOpaque(true);

        assignmentsRow2Cell0.setForeground(new java.awt.Color(0x222222));
        assignmentsRow2Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        assignmentsRow2Cell0.setText("T-311");

        assignmentsRow2Cell1.setForeground(new java.awt.Color(0x222222));
        assignmentsRow2Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow2Cell1.setText("KTM → CTW");

        assignmentsRow2Cell2.setForeground(new java.awt.Color(0x222222));
        assignmentsRow2Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow2Cell2.setText("4 Nov, 7:00 AM");

        assignmentsRow2Cell3.setForeground(new java.awt.Color(0xd01352));
        assignmentsRow2Cell3.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow2Cell3.setText("<html><u>Assign</u></html>");
        assignmentsRow2Cell3.setBorder(null);
        assignmentsRow2Cell3.setBorderPainted(false);
        assignmentsRow2Cell3.setContentAreaFilled(false);

        assignmentsRow2.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout assignmentsRow2Layout = new javax.swing.GroupLayout(assignmentsRow2);
        assignmentsRow2.setLayout(assignmentsRow2Layout);
        assignmentsRow2Layout.setHorizontalGroup(
            assignmentsRow2Layout.createParallelGroup()
                .addGroup(assignmentsRow2Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(assignmentsRow2Cell0, 70, 70, 70)
                    .addComponent(assignmentsRow2Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(assignmentsRow2Cell2, 151, 151, 151)
                    .addComponent(assignmentsRow2Cell3, 64, 64, 64)
                    .addGap(12, 12, 12))
        );
        assignmentsRow2Layout.setVerticalGroup(
            assignmentsRow2Layout.createParallelGroup()
                .addComponent(assignmentsRow2Cell0, 49, 49, 49)
                .addComponent(assignmentsRow2Cell1, 49, 49, 49)
                .addComponent(assignmentsRow2Cell2, 49, 49, 49)
                .addComponent(assignmentsRow2Cell3, 49, 49, 49)
        );

        assignmentsRow2Line.setBackground(new java.awt.Color(0xe8e0dd));
        assignmentsRow2Line.setOpaque(true);

        assignmentsRow3Cell0.setForeground(new java.awt.Color(0x222222));
        assignmentsRow3Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        assignmentsRow3Cell0.setText("T-312");

        assignmentsRow3Cell1.setForeground(new java.awt.Color(0x222222));
        assignmentsRow3Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow3Cell1.setText("PKR → BTL");

        assignmentsRow3Cell2.setForeground(new java.awt.Color(0x222222));
        assignmentsRow3Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow3Cell2.setText("5 Nov, 8:00 AM");

        assignmentsRow3Cell3.setForeground(new java.awt.Color(0xd01352));
        assignmentsRow3Cell3.setFont(new java.awt.Font("Arial", 0, 14));
        assignmentsRow3Cell3.setText("<html><u>Assign</u></html>");
        assignmentsRow3Cell3.setBorder(null);
        assignmentsRow3Cell3.setBorderPainted(false);
        assignmentsRow3Cell3.setContentAreaFilled(false);

        assignmentsRow3.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout assignmentsRow3Layout = new javax.swing.GroupLayout(assignmentsRow3);
        assignmentsRow3.setLayout(assignmentsRow3Layout);
        assignmentsRow3Layout.setHorizontalGroup(
            assignmentsRow3Layout.createParallelGroup()
                .addGroup(assignmentsRow3Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(assignmentsRow3Cell0, 70, 70, 70)
                    .addComponent(assignmentsRow3Cell1, 0, 108, Short.MAX_VALUE)
                    .addComponent(assignmentsRow3Cell2, 151, 151, 151)
                    .addComponent(assignmentsRow3Cell3, 64, 64, 64)
                    .addGap(12, 12, 12))
        );
        assignmentsRow3Layout.setVerticalGroup(
            assignmentsRow3Layout.createParallelGroup()
                .addComponent(assignmentsRow3Cell0, 49, 49, 49)
                .addComponent(assignmentsRow3Cell1, 49, 49, 49)
                .addComponent(assignmentsRow3Cell2, 49, 49, 49)
                .addComponent(assignmentsRow3Cell3, 49, 49, 49)
        );

        assignmentsRow3Line.setBackground(new java.awt.Color(0xe8e0dd));
        assignmentsRow3Line.setOpaque(true);

        assignments.setBackground(new java.awt.Color(0xffffff));
        assignments.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout assignmentsLayout = new javax.swing.GroupLayout(assignments);
        assignments.setLayout(assignmentsLayout);
        assignmentsLayout.setHorizontalGroup(
            assignmentsLayout.createParallelGroup()
                .addGroup(assignmentsLayout.createSequentialGroup()
                    .addGap(20, 20, 20)
                    .addComponent(assignmentsTitle, 0, 300, Short.MAX_VALUE)
                    .addComponent(assignmentsAll, 72, 72, 72)
                    .addGap(15, 15, 15))
                .addComponent(assignmentsRow0, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow1, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow2, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow3, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow0Line, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow1Line, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow2Line, 0, 442, Short.MAX_VALUE)
                .addComponent(assignmentsRow3Line, 0, 442, Short.MAX_VALUE)
        );
        assignmentsLayout.setVerticalGroup(
            assignmentsLayout.createParallelGroup()
                .addGroup(assignmentsLayout.createSequentialGroup()
                    .addGroup(assignmentsLayout.createParallelGroup()
                        .addComponent(assignmentsTitle, 42, 42, 42)
                        .addComponent(assignmentsAll, 42, 42, 42))
                    .addComponent(assignmentsRow0Line, 1, 1, 1)
                    .addComponent(assignmentsRow0, 41, 41, 41)
                    .addComponent(assignmentsRow1Line, 1, 1, 1)
                    .addComponent(assignmentsRow1, 49, 49, 49)
                    .addComponent(assignmentsRow2Line, 1, 1, 1)
                    .addComponent(assignmentsRow2, 49, 49, 49)
                    .addComponent(assignmentsRow3Line, 1, 1, 1)
                    .addComponent(assignmentsRow3, 49, 49, 49))
        );

        workspace.setBackground(new java.awt.Color(0xfff7f5));
        javax.swing.GroupLayout workspaceLayout = new javax.swing.GroupLayout(workspace);
        workspace.setLayout(workspaceLayout);
        workspaceLayout.setHorizontalGroup(
            workspaceLayout.createParallelGroup()
                .addComponent(header, 0, 960, Short.MAX_VALUE)
                .addComponent(headerLine, 0, 960, Short.MAX_VALUE)
                .addGroup(workspaceLayout.createSequentialGroup()
                    .addGap(28, 28, 28)
                    .addGroup(workspaceLayout.createParallelGroup()
                        .addComponent(intro, 0, 904, Short.MAX_VALUE)
                        .addComponent(upcomingScroll, 0, 904, Short.MAX_VALUE)
                        .addGroup(workspaceLayout.createSequentialGroup()
                            .addComponent(metric1, 0, 214, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(metric2, 0, 214, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(metric3, 0, 214, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(metric4, 0, 214, Short.MAX_VALUE))
                        .addGroup(workspaceLayout.createSequentialGroup()
                            .addComponent(requests, 0, 444, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(assignments, 0, 444, Short.MAX_VALUE)))
                    .addGap(28, 28, 28))
        );
        workspaceLayout.setVerticalGroup(
            workspaceLayout.createParallelGroup()
                .addGroup(workspaceLayout.createSequentialGroup()
                    .addComponent(header, 78, 78, 78)
                    .addComponent(headerLine, 1, 1, 1)
                    .addGap(16, 16, 16)
                    .addComponent(intro, 20, 20, 20)
                    .addGap(16, 16, 16)
                    .addGroup(workspaceLayout.createParallelGroup()
                        .addComponent(metric1, 111, 111, 111)
                        .addComponent(metric2, 111, 111, 111)
                        .addComponent(metric3, 111, 111, 111)
                        .addComponent(metric4, 111, 111, 111))
                    .addGap(16, 16, 16)
                    .addGroup(workspaceLayout.createParallelGroup()
                        .addComponent(requests, 236, 236, 236)
                        .addComponent(assignments, 236, 236, 236))
                    .addGap(16)
                    .addComponent(upcomingScroll, 100, 190, Short.MAX_VALUE)
                    .addGap(20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addComponent(sidebar, 240, 240, 240)
                    .addComponent(workspace, 0, 960, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addComponent(sidebar, 0, 720, Short.MAX_VALUE)
                .addComponent(workspace, 0, 720, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnBookings;
    private javax.swing.JButton btnAssignment;
    private javax.swing.JButton btnVehicles;
    private javax.swing.JButton btnDrivers;
    private javax.swing.JButton btnUsers;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnProfile;
    private javax.swing.JButton btnSettings;
    private javax.swing.JButton btnLogout;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel sidebarLine;
    private javax.swing.JLabel menuLabel;
    private javax.swing.JPanel sidebar;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JLabel bell;
    private javax.swing.JLabel avatar;
    private javax.swing.JLabel userName;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JPanel header;
    private javax.swing.JLabel headerLine;
    private javax.swing.JLabel intro;
    private javax.swing.JLabel metric1Title;
    private javax.swing.JLabel metric1Value;
    private javax.swing.JLabel metric1Hint;
    private javax.swing.JPanel metric1;
    private javax.swing.JLabel metric2Title;
    private javax.swing.JLabel metric2Value;
    private javax.swing.JLabel metric2Hint;
    private javax.swing.JPanel metric2;
    private javax.swing.JLabel metric3Title;
    private javax.swing.JLabel metric3Value;
    private javax.swing.JLabel metric3Hint;
    private javax.swing.JPanel metric3;
    private javax.swing.JLabel metric4Title;
    private javax.swing.JLabel metric4Value;
    private javax.swing.JLabel metric4Hint;
    private javax.swing.JPanel metric4;
    private javax.swing.JLabel requestsTitle;
    private javax.swing.JButton requestsAll;
    private javax.swing.JLabel requestsRow0Cell0;
    private javax.swing.JLabel requestsRow0Cell1;
    private javax.swing.JPanel requestsRow0;
    private javax.swing.JLabel requestsRow0Line;
    private javax.swing.JLabel requestsRow1Cell0;
    private javax.swing.JLabel requestsRow1Cell1;
    private javax.swing.JButton requestsRow1Cell2;
    private javax.swing.JButton requestsRow1Cell3;
    private javax.swing.JPanel requestsRow1;
    private javax.swing.JLabel requestsRow1Line;
    private javax.swing.JLabel requestsRow2Cell0;
    private javax.swing.JLabel requestsRow2Cell1;
    private javax.swing.JButton requestsRow2Cell2;
    private javax.swing.JButton requestsRow2Cell3;
    private javax.swing.JPanel requestsRow2;
    private javax.swing.JLabel requestsRow2Line;
    private javax.swing.JLabel requestsRow3Cell0;
    private javax.swing.JLabel requestsRow3Cell1;
    private javax.swing.JButton requestsRow3Cell2;
    private javax.swing.JButton requestsRow3Cell3;
    private javax.swing.JPanel requestsRow3;
    private javax.swing.JLabel requestsRow3Line;
    private javax.swing.JPanel requests;
    private javax.swing.JLabel assignmentsTitle;
    private javax.swing.JButton assignmentsAll;
    private javax.swing.JLabel assignmentsRow0Cell0;
    private javax.swing.JLabel assignmentsRow0Cell1;
    private javax.swing.JLabel assignmentsRow0Cell2;
    private javax.swing.JPanel assignmentsRow0;
    private javax.swing.JLabel assignmentsRow0Line;
    private javax.swing.JLabel assignmentsRow1Cell0;
    private javax.swing.JLabel assignmentsRow1Cell1;
    private javax.swing.JLabel assignmentsRow1Cell2;
    private javax.swing.JButton assignmentsRow1Cell3;
    private javax.swing.JPanel assignmentsRow1;
    private javax.swing.JLabel assignmentsRow1Line;
    private javax.swing.JLabel assignmentsRow2Cell0;
    private javax.swing.JLabel assignmentsRow2Cell1;
    private javax.swing.JLabel assignmentsRow2Cell2;
    private javax.swing.JButton assignmentsRow2Cell3;
    private javax.swing.JPanel assignmentsRow2;
    private javax.swing.JLabel assignmentsRow2Line;
    private javax.swing.JLabel assignmentsRow3Cell0;
    private javax.swing.JLabel assignmentsRow3Cell1;
    private javax.swing.JLabel assignmentsRow3Cell2;
    private javax.swing.JButton assignmentsRow3Cell3;
    private javax.swing.JPanel assignmentsRow3;
    private javax.swing.JLabel assignmentsRow3Line;
    private javax.swing.JPanel assignments;
    private javax.swing.JPanel workspace;
    private javax.swing.JTable upcomingTable;
    private javax.swing.JScrollPane upcomingScroll;
    // End of variables declaration//GEN-END:variables
}
