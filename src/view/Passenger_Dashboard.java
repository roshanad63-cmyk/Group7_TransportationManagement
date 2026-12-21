package view;

import controller.DashboardController;
import dao.DashboardDao.*;

public class Passenger_Dashboard extends javax.swing.JPanel {
    public Passenger_Dashboard() {
        initComponents();
        btnDashboard.setIcon(ViewIcons.DASHBOARD);
        searchRoutes.setIcon(ViewIcons.SEARCH_SMALL);
        btnSearch.setIcon(ViewIcons.SEARCH);
        btnVehicles.setIcon(ViewIcons.VEHICLES);
        btnBookings.setIcon(ViewIcons.BOOKINGS);
        btnProfile.setIcon(ViewIcons.PROFILE);
        btnSettings.setIcon(ViewIcons.SETTINGS);
        btnLogout.setIcon(ViewIcons.LOGOUT);
        bell.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(sidebar, logo, btnDashboard);
        setUserProfile(userName.getText(), roleLabel.getText(), null);
        recentAll.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        setMinimumSize(new java.awt.Dimension(1140, 680));
        dashboard = new DashboardController(this, "USER", this::display);
        dashboard.bindBell(bell);
        javax.swing.JLabel[][] rows = {
            {recentRow1Cell0, recentRow1Cell1, recentRow1Cell2, recentRow1Cell3},
            {recentRow2Cell0, recentRow2Cell1, recentRow2Cell2, recentRow2Cell3},
            {recentRow3Cell0, recentRow3Cell1, recentRow3Cell2, recentRow3Cell3}
        };
        for (int i = 0; i < rows.length; i++) {
            int row = i;
            for (var cell : rows[i]) dashboard.link(cell, () -> dashboard.openBooking(row));
        }
        viewBooking.addActionListener(e -> { if (next != null) dashboard.viewBooking(next); });
        searchRoutes.addActionListener(e -> dashboard.browse(dao.DashboardData.Page.ROUTES));
        compareVehicles.addActionListener(e -> dashboard.compare());
        myBookings.addActionListener(e -> recentAll.doClick());
        mySeat.addActionListener(e -> dashboard.showSeat(next));
        recentAll.addActionListener(e -> {
            var booking = dashboard.choose("My bookings", bookings);
            if (booking != null) dashboard.viewBooking(booking);
        });
    }

    private final DashboardController dashboard;

    private java.util.List<Booking> bookings = java.util.List.of();
    private Booking next;

    private long count(String status) {
        return bookings.stream().filter(b -> status.equals(b.status())).count();
    }

    private void display(Snapshot data) {
        setUserProfile(data.user().getFullName(), "Passenger", null);
        bookings = data.bookings();
        var upcoming = bookings.stream().filter(b -> b.upcoming() && b.status().equals("CONFIRMED"))
                .sorted(java.util.Comparator.comparing(Booking::starts)).toList();
        next = upcoming.isEmpty() ? null : upcoming.get(0);
        metric1Value.setText("" + upcoming.size());
        metric1Hint.setText(next == null ? "No upcoming trips" : "Next: " + next.date());
        metric2Value.setText("" + bookings.stream().filter(b -> b.upcoming() && b.status().equals("PENDING")).count());
        metric3Value.setText("" + count("COMPLETED"));
        metric3Hint.setText("All time");
        metric4Value.setText("" + count("CANCELLED"));
        route.setText(next == null ? "No confirmed trip" : next.route());
        tripInfo.setText(next == null ? "" : next.departure() + " • " + next.vehicle() + " • Seat " + next.seat());
        fare.setText(next == null ? "" : String.format("Rs %,d", next.fare()));
        confirmedTag.setVisible(next != null);
        mySeat.setEnabled(next != null);
        viewBooking.setEnabled(next != null);
        javax.swing.JLabel[][] rows = {
            {recentRow1Cell0, recentRow1Cell1, recentRow1Cell2, recentRow1Cell3},
            {recentRow2Cell0, recentRow2Cell1, recentRow2Cell2, recentRow2Cell3},
            {recentRow3Cell0, recentRow3Cell1, recentRow3Cell2, recentRow3Cell3}
        };
        for (int i = 0; i < rows.length; i++) {
            var row = rows[i];
            Booking b = i < bookings.size() ? bookings.get(i) : null;
            row[0].setText(b == null ? (i == 0 ? "No bookings" : "") : b.code());
            row[1].setText(b == null ? "" : b.route());
            row[2].setText(b == null ? "" : b.date());
            String status = b == null ? "" : b.status();
            row[3].setText(status.isEmpty() ? "" : status.charAt(0) + status.substring(1).toLowerCase(java.util.Locale.ROOT));
            row[3].setOpaque(b != null);
            row[3].setBackground(new java.awt.Color(switch (status) {
                case "CONFIRMED" -> 0xdff4e5;
                case "PENDING" -> 0xffefcd;
                case "CANCELLED", "REJECTED" -> 0xffdfe5;
                default -> 0xeeeaea;
            }));
            row[3].setForeground(new java.awt.Color(status.equals("CONFIRMED") ? 0x16843c : 0x514443));
        }
    }

    public void setUserProfile(String displayName, String role, java.awt.image.BufferedImage photo) {
        ViewIcons.setUserProfile(userName, roleLabel, avatar, displayName, role, photo);
        String firstName = userName.getText().split("\\s+")[0];
        intro.setText("Welcome back, " + firstName + ". Here is what is coming up.");
    }

    public static void main(String[] args) {
        View.launch(Passenger_Dashboard::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        mySeat = new javax.swing.JButton();
        mySeat.setBackground(new java.awt.Color(0xffffff));
        mySeat.setForeground(new java.awt.Color(0x222222));
        mySeat.setFont(new java.awt.Font("Arial", 1, 16));
        mySeat.setText("View my seat");
        mySeat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xb7b7b7), 1));
        mySeat.setOpaque(true);




        sidebar = new javax.swing.JPanel();
        logo = new javax.swing.JLabel();
        sidebarLine = new javax.swing.JLabel();
        menuLabel = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        btnVehicles = new javax.swing.JButton();
        btnBookings = new javax.swing.JButton();
        btnProfile = new javax.swing.JButton();
        btnSettings = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        workspace = new javax.swing.JPanel();
        header = new javax.swing.JPanel();
        pageTitle = new javax.swing.JLabel();
        bell = new javax.swing.JLabel();
        avatar = new javax.swing.JLabel();
        userName = new javax.swing.JLabel();
        roleLabel = new javax.swing.JLabel();
        headerLine = new javax.swing.JLabel();
        intro = new javax.swing.JLabel();
        metric1 = new javax.swing.JPanel();
        metric1Title = new javax.swing.JLabel();
        metric1Value = new javax.swing.JLabel();
        metric1Hint = new javax.swing.JLabel();
        metric2 = new javax.swing.JPanel();
        metric2Title = new javax.swing.JLabel();
        metric2Value = new javax.swing.JLabel();
        metric2Hint = new javax.swing.JLabel();
        metric3 = new javax.swing.JPanel();
        metric3Title = new javax.swing.JLabel();
        metric3Value = new javax.swing.JLabel();
        metric3Hint = new javax.swing.JLabel();
        metric4 = new javax.swing.JPanel();
        metric4Title = new javax.swing.JLabel();
        metric4Value = new javax.swing.JLabel();
        metric4Hint = new javax.swing.JLabel();
        nextTrip = new javax.swing.JPanel();
        nextTag = new javax.swing.JLabel();
        confirmedTag = new javax.swing.JLabel();
        route = new javax.swing.JLabel();
        tripInfo = new javax.swing.JLabel();
        fare = new javax.swing.JLabel();
        viewBooking = new javax.swing.JButton();
        quickTitle = new javax.swing.JLabel();
        quickLine = new javax.swing.JLabel();
        searchRoutes = new javax.swing.JButton();
        compareVehicles = new javax.swing.JButton();
        myBookings = new javax.swing.JButton();
        quickActions = new javax.swing.JPanel();
        recent = new javax.swing.JPanel();
        recentTitle = new javax.swing.JLabel();
        recentAll = new javax.swing.JButton();
        recentRow0 = new javax.swing.JPanel();
        recentRow0Cell0 = new javax.swing.JLabel();
        recentRow0Cell1 = new javax.swing.JLabel();
        recentRow0Cell2 = new javax.swing.JLabel();
        recentRow0Cell3 = new javax.swing.JLabel();
        recentRow1 = new javax.swing.JPanel();
        recentRow1Cell0 = new javax.swing.JLabel();
        recentRow1Cell1 = new javax.swing.JLabel();
        recentRow1Cell2 = new javax.swing.JLabel();
        recentRow1Cell3 = new javax.swing.JLabel();
        recentRow2 = new javax.swing.JPanel();
        recentRow2Cell0 = new javax.swing.JLabel();
        recentRow2Cell1 = new javax.swing.JLabel();
        recentRow2Cell2 = new javax.swing.JLabel();
        recentRow2Cell3 = new javax.swing.JLabel();
        recentRow3 = new javax.swing.JPanel();
        recentRow3Cell0 = new javax.swing.JLabel();
        recentRow3Cell1 = new javax.swing.JLabel();
        recentRow3Cell2 = new javax.swing.JLabel();
        recentRow3Cell3 = new javax.swing.JLabel();
        recentRow0Line = new javax.swing.JLabel();
        recentRow1Line = new javax.swing.JLabel();
        recentRow2Line = new javax.swing.JLabel();
        recentRow3Line = new javax.swing.JLabel();


        sidebar.setBackground(new java.awt.Color(255, 255, 255));
        sidebar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/gati logo.png"))); // NOI18N
        logo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        sidebarLine.setBackground(new java.awt.Color(232, 224, 221));
        sidebarLine.setOpaque(true);

        menuLabel.setForeground(new java.awt.Color(119, 119, 119));
        menuLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        menuLabel.setText("MENU");

        btnDashboard.setBackground(new java.awt.Color(255, 133, 169));
        btnDashboard.setForeground(new java.awt.Color(25, 25, 25));
        btnDashboard.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        btnDashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/dashboard.png"))); // NOI18N
        btnDashboard.setText("    Dashboard");
        btnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDashboard.setBorder(null);
        btnDashboard.setBorderPainted(false);
        btnDashboard.setOpaque(true);

        btnSearch.setForeground(new java.awt.Color(25, 25, 25));
        btnSearch.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        btnSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/routes.png"))); // NOI18N
        btnSearch.setText("    Search Routes");
        btnSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSearch.setBorder(null);
        btnSearch.setBorderPainted(false);
        btnSearch.setOpaque(true);

        btnVehicles.setForeground(new java.awt.Color(25, 25, 25));
        btnVehicles.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        btnVehicles.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/vehicles.png"))); // NOI18N
        btnVehicles.setText("    Vehicles");
        btnVehicles.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnVehicles.setBorder(null);
        btnVehicles.setBorderPainted(false);
        btnVehicles.setOpaque(true);

        btnBookings.setForeground(new java.awt.Color(25, 25, 25));
        btnBookings.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        btnBookings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png"))); // NOI18N
        btnBookings.setText("    My Bookings");
        btnBookings.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnBookings.setBorder(null);
        btnBookings.setBorderPainted(false);
        btnBookings.setOpaque(true);

        btnProfile.setForeground(new java.awt.Color(25, 25, 25));
        btnProfile.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        btnProfile.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/profile.png"))); // NOI18N
        btnProfile.setText("    Manage Profile");
        btnProfile.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnProfile.setBorder(null);
        btnProfile.setBorderPainted(false);
        btnProfile.setOpaque(true);

        btnSettings.setForeground(new java.awt.Color(25, 25, 25));
        btnSettings.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        btnSettings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/settings.png"))); // NOI18N
        btnSettings.setText("    Settings");
        btnSettings.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSettings.setBorder(null);
        btnSettings.setBorderPainted(false);
        btnSettings.setOpaque(true);

        btnLogout.setForeground(new java.awt.Color(193, 32, 38));
        btnLogout.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/logout.png"))); // NOI18N
        btnLogout.setText("    Log out");
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLogout.setBorder(null);
        btnLogout.setBorderPainted(false);
        btnLogout.setOpaque(true);

        javax.swing.GroupLayout sidebarLayout = new javax.swing.GroupLayout(sidebar);
        sidebar.setLayout(sidebarLayout);
        sidebarLayout.setHorizontalGroup(
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(logo, 0, 238, Short.MAX_VALUE)
            .addComponent(sidebarLine, 0, 238, Short.MAX_VALUE)
            .addGroup(sidebarLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(menuLabel, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnDashboard, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnSearch, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnVehicles, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnBookings, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnProfile, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnSettings, 0, 226, Short.MAX_VALUE)
                    .addComponent(btnLogout, 0, 226, Short.MAX_VALUE))
                .addGap(6, 6, 6))
        );
        sidebarLayout.setVerticalGroup(
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(logo, 54, 54, 54)
                .addGap(11, 11, 11)
                .addComponent(sidebarLine, 1, 1, 1)
                .addGap(13, 13, 13)
                .addComponent(menuLabel, 16, 16, 16)
                .addGap(7, 7, 7)
                .addComponent(btnDashboard, 42, 42, 42)
                .addGap(0, 0, 0)
                .addComponent(btnSearch, 42, 42, 42)
                .addGap(0, 0, 0)
                .addComponent(btnVehicles, 42, 42, 42)
                .addGap(0, 0, 0)
                .addComponent(btnBookings, 42, 42, 42)
                .addGap(0, 0, 0)
                .addComponent(btnProfile, 42, 42, 42)
                .addGap(0, 296, Short.MAX_VALUE)
                .addComponent(btnSettings, 42, 42, 42)
                .addGap(0, 0, 0)
                .addComponent(btnLogout, 42, 42, 42)
                .addGap(20, 20, 20))
        );

        quickTitle.setForeground(new java.awt.Color(0x222222));
        quickTitle.setFont(new java.awt.Font("Arial", 1, 16));
        quickTitle.setText("Quick actions");

        quickLine.setBackground(new java.awt.Color(0xe8e0dd));
        quickLine.setOpaque(true);

        searchRoutes.setBackground(new java.awt.Color(0xff85a9));
        searchRoutes.setForeground(new java.awt.Color(0x222222));
        searchRoutes.setFont(new java.awt.Font("Arial", 1, 16));
        searchRoutes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/quick-search.png")));
        searchRoutes.setText("Search routes");
        searchRoutes.setBorder(null);
        searchRoutes.setBorderPainted(false);
        searchRoutes.setOpaque(true);

        compareVehicles.setBackground(new java.awt.Color(0xffffff));
        compareVehicles.setForeground(new java.awt.Color(0x222222));
        compareVehicles.setFont(new java.awt.Font("Arial", 1, 16));
        compareVehicles.setText("Compare vehicles");
        compareVehicles.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xb7b7b7), 1));
        compareVehicles.setOpaque(true);

        myBookings.setBackground(new java.awt.Color(0xffffff));
        myBookings.setForeground(new java.awt.Color(0x222222));
        myBookings.setFont(new java.awt.Font("Arial", 1, 16));
        myBookings.setText("My bookings");
        myBookings.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xb7b7b7), 1));
        myBookings.setOpaque(true);

        quickActions.setBackground(new java.awt.Color(0xffffff));
        quickActions.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout quickActionsLayout = new javax.swing.GroupLayout(quickActions);
        quickActions.setLayout(quickActionsLayout);
        quickActionsLayout.setHorizontalGroup(
            quickActionsLayout.createParallelGroup()
                .addComponent(quickLine, 0, 288, Short.MAX_VALUE)
                .addGroup(quickActionsLayout.createSequentialGroup()
                    .addGap(19, 19, 19)
                    .addGroup(quickActionsLayout.createParallelGroup()
                        .addComponent(quickTitle, 0, 250, Short.MAX_VALUE)
                        .addComponent(searchRoutes, 0, 250, Short.MAX_VALUE)
                        .addComponent(compareVehicles, 0, 250, Short.MAX_VALUE)
                        .addComponent(mySeat, 0, 250, Short.MAX_VALUE)
                        .addComponent(myBookings, 0, 250, Short.MAX_VALUE))
                    .addGap(19, 19, 19))
        );
        quickActionsLayout.setVerticalGroup(
            quickActionsLayout.createParallelGroup()
                .addGroup(quickActionsLayout.createSequentialGroup()
                    .addComponent(quickTitle, 40, 40, 40)
                    .addComponent(quickLine, 1, 1, 1)
                    .addGap(14, 14, 14)
                    .addComponent(searchRoutes, 40, 40, 40)
                    .addGap(10, 10, 10)
                    .addComponent(compareVehicles, 40, 40, 40)
                    .addGap(10, 10, 10)
                    .addComponent(myBookings, 40, 40, 40)
                    .addGap(10, 10, 10)
                    .addComponent(mySeat, 40, 40, 40)
                    .addGap(0, 123, Short.MAX_VALUE))
        );

        workspace.setBackground(new java.awt.Color(255, 247, 245));

        header.setBackground(new java.awt.Color(255, 247, 245));

        pageTitle.setForeground(new java.awt.Color(34, 34, 34));
        pageTitle.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        pageTitle.setText("Dashboard");

        bell.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bell.png"))); // NOI18N
        bell.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        avatar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        avatar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/sg.png"))); // NOI18N

        userName.setForeground(new java.awt.Color(34, 34, 34));
        userName.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        userName.setText("Sita Gurung");

        roleLabel.setForeground(new java.awt.Color(112, 112, 112));
        roleLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        roleLabel.setText("Passenger");

        javax.swing.GroupLayout headerLayout = new javax.swing.GroupLayout(header);
        header.setLayout(headerLayout);
        headerLayout.setHorizontalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(pageTitle, 0, 650, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(bell, 20, 20, 20)
                .addGap(0, 0, 0)
                .addComponent(avatar, 68, 68, 68)
                .addGroup(headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(userName, 165, 165, 165)
                    .addComponent(roleLabel, 165, 165, 165))
                .addGap(25, 25, 25))
        );
        headerLayout.setVerticalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pageTitle, 78, 78, 78)
            .addComponent(bell, 78, 78, 78)
            .addGroup(headerLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(avatar, 48, 48, 48))
            .addGroup(headerLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(userName, 21, 21, 21)
                .addGap(0, 0, 0)
                .addComponent(roleLabel, 18, 18, 18))
        );

        headerLine.setBackground(new java.awt.Color(232, 224, 221));
        headerLine.setOpaque(true);

        intro.setForeground(new java.awt.Color(112, 112, 112));
        intro.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        intro.setText("Welcome back, Sita. Here is what is coming up.");

        metric1.setBackground(new java.awt.Color(255, 255, 255));
        metric1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        metric1Title.setForeground(new java.awt.Color(112, 112, 112));
        metric1Title.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric1Title.setText("Upcoming trips");

        metric1Value.setForeground(new java.awt.Color(34, 34, 34));
        metric1Value.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        metric1Value.setText("2");

        metric1Hint.setForeground(new java.awt.Color(112, 112, 112));
        metric1Hint.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric1Hint.setText("Next: 3 Nov");

        javax.swing.GroupLayout metric1Layout = new javax.swing.GroupLayout(metric1);
        metric1.setLayout(metric1Layout);
        metric1Layout.setHorizontalGroup(
            metric1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(metric1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(metric1Title, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric1Value, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric1Hint, 0, 178, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        metric1Layout.setVerticalGroup(
            metric1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(metric1Title, 20, 20, 20)
                .addGap(0, 0, 0)
                .addComponent(metric1Value, 38, 38, 38)
                .addGap(0, 0, 0)
                .addComponent(metric1Hint, 19, 19, 19)
                .addGap(0, 14, Short.MAX_VALUE))
        );

        metric2.setBackground(new java.awt.Color(255, 255, 255));
        metric2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        metric2Title.setForeground(new java.awt.Color(112, 112, 112));
        metric2Title.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric2Title.setText("Pending requests");

        metric2Value.setForeground(new java.awt.Color(34, 34, 34));
        metric2Value.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        metric2Value.setText("1");

        metric2Hint.setForeground(new java.awt.Color(112, 112, 112));
        metric2Hint.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric2Hint.setText("Waiting for staff");

        javax.swing.GroupLayout metric2Layout = new javax.swing.GroupLayout(metric2);
        metric2.setLayout(metric2Layout);
        metric2Layout.setHorizontalGroup(
            metric2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(metric2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(metric2Title, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric2Value, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric2Hint, 0, 178, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        metric2Layout.setVerticalGroup(
            metric2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(metric2Title, 20, 20, 20)
                .addGap(0, 0, 0)
                .addComponent(metric2Value, 38, 38, 38)
                .addGap(0, 0, 0)
                .addComponent(metric2Hint, 19, 19, 19)
                .addGap(0, 14, Short.MAX_VALUE))
        );

        metric3.setBackground(new java.awt.Color(255, 255, 255));
        metric3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        metric3Title.setForeground(new java.awt.Color(112, 112, 112));
        metric3Title.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric3Title.setText("Completed trips");

        metric3Value.setForeground(new java.awt.Color(34, 34, 34));
        metric3Value.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        metric3Value.setText("8");

        metric3Hint.setForeground(new java.awt.Color(112, 112, 112));
        metric3Hint.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric3Hint.setText("Since Jan 2026");

        javax.swing.GroupLayout metric3Layout = new javax.swing.GroupLayout(metric3);
        metric3.setLayout(metric3Layout);
        metric3Layout.setHorizontalGroup(
            metric3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(metric3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(metric3Title, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric3Value, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric3Hint, 0, 178, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        metric3Layout.setVerticalGroup(
            metric3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric3Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(metric3Title, 20, 20, 20)
                .addGap(0, 0, 0)
                .addComponent(metric3Value, 38, 38, 38)
                .addGap(0, 0, 0)
                .addComponent(metric3Hint, 19, 19, 19)
                .addGap(0, 14, Short.MAX_VALUE))
        );

        metric4.setBackground(new java.awt.Color(255, 255, 255));
        metric4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        metric4Title.setForeground(new java.awt.Color(112, 112, 112));
        metric4Title.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric4Title.setText("Cancelled");

        metric4Value.setForeground(new java.awt.Color(34, 34, 34));
        metric4Value.setFont(new java.awt.Font("Arial", 1, 29)); // NOI18N
        metric4Value.setText("1");

        metric4Hint.setForeground(new java.awt.Color(112, 112, 112));
        metric4Hint.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        metric4Hint.setText("Seats released");

        javax.swing.GroupLayout metric4Layout = new javax.swing.GroupLayout(metric4);
        metric4.setLayout(metric4Layout);
        metric4Layout.setHorizontalGroup(
            metric4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(metric4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(metric4Title, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric4Value, 0, 178, Short.MAX_VALUE)
                    .addComponent(metric4Hint, 0, 178, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        metric4Layout.setVerticalGroup(
            metric4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(metric4Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(metric4Title, 20, 20, 20)
                .addGap(0, 0, 0)
                .addComponent(metric4Value, 38, 38, 38)
                .addGap(0, 0, 0)
                .addComponent(metric4Hint, 19, 19, 19)
                .addGap(0, 14, Short.MAX_VALUE))
        );

        nextTrip.setBackground(new java.awt.Color(255, 255, 255));
        nextTrip.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 133, 169), 3));

        nextTag.setBackground(new java.awt.Color(255, 226, 234));
        nextTag.setForeground(new java.awt.Color(34, 34, 34));
        nextTag.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        nextTag.setText("Next trip");
        nextTag.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        nextTag.setOpaque(true);

        confirmedTag.setBackground(new java.awt.Color(223, 244, 229));
        confirmedTag.setForeground(new java.awt.Color(22, 132, 60));
        confirmedTag.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        confirmedTag.setText("Confirmed");
        confirmedTag.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        confirmedTag.setOpaque(true);

        route.setForeground(new java.awt.Color(34, 34, 34));
        route.setFont(new java.awt.Font("Arial", 1, 21)); // NOI18N
        route.setText("Kathmandu → Pokhara");

        tripInfo.setForeground(new java.awt.Color(34, 34, 34));
        tripInfo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        tripInfo.setText("Tue, 3 Nov 2026 · 6:30 AM · Tourist Bus · Seat 5B");

        fare.setForeground(new java.awt.Color(34, 34, 34));
        fare.setFont(new java.awt.Font("Arial", 1, 21)); // NOI18N
        fare.setText("Rs 1,000");

        viewBooking.setForeground(new java.awt.Color(34, 34, 34));
        viewBooking.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        viewBooking.setText("View booking");
        viewBooking.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(183, 183, 183)));
        viewBooking.setOpaque(true);

        javax.swing.GroupLayout nextTripLayout = new javax.swing.GroupLayout(nextTrip);
        nextTrip.setLayout(nextTripLayout);
        nextTripLayout.setHorizontalGroup(
            nextTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nextTripLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(nextTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(nextTripLayout.createSequentialGroup()
                        .addComponent(nextTag, 68, 68, 68)
                        .addGap(10, 10, 10)
                        .addComponent(confirmedTag, 80, 80, 80))
                    .addComponent(route, 0, 392, Short.MAX_VALUE)
                    .addComponent(tripInfo, 0, 392, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(nextTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fare, 144, 144, 144)
                    .addComponent(viewBooking, 144, 144, 144))
                .addGap(20, 20, 20))
        );
        nextTripLayout.setVerticalGroup(
            nextTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nextTripLayout.createSequentialGroup()
                .addGroup(nextTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(nextTripLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(nextTripLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nextTag, 21, 21, 21)
                            .addComponent(confirmedTag, 21, 21, 21))
                        .addGap(5, 5, 5)
                        .addComponent(route, 29, 29, 29)
                        .addGap(5, 5, 5)
                        .addComponent(tripInfo, 21, 21, 21))
                    .addGroup(nextTripLayout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(fare, 27, 27, 27)
                        .addGap(10, 10, 10)
                        .addComponent(viewBooking, 40, 40, 40)))
                .addGap(15, 15, 15))
        );

        recent.setBackground(new java.awt.Color(255, 255, 255));
        recent.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(232, 224, 221)));

        recentTitle.setForeground(new java.awt.Color(34, 34, 34));
        recentTitle.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        recentTitle.setText("Recent bookings");

        recentAll.setForeground(new java.awt.Color(34, 34, 34));
        recentAll.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentAll.setText("<html><u>See all</u></html>");
        recentAll.setBorder(null);
        recentAll.setBorderPainted(false);
        recentAll.setContentAreaFilled(false);

        recentRow0.setBackground(new java.awt.Color(251, 243, 240));

        recentRow0Cell0.setForeground(new java.awt.Color(112, 112, 112));
        recentRow0Cell0.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        recentRow0Cell0.setText("Booking");

        recentRow0Cell1.setForeground(new java.awt.Color(112, 112, 112));
        recentRow0Cell1.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        recentRow0Cell1.setText("Route");

        recentRow0Cell2.setForeground(new java.awt.Color(112, 112, 112));
        recentRow0Cell2.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        recentRow0Cell2.setText("Date");

        recentRow0Cell3.setForeground(new java.awt.Color(112, 112, 112));
        recentRow0Cell3.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        recentRow0Cell3.setText("Status");

        javax.swing.GroupLayout recentRow0Layout = new javax.swing.GroupLayout(recentRow0);
        recentRow0.setLayout(recentRow0Layout);
        recentRow0Layout.setHorizontalGroup(
            recentRow0Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(recentRow0Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(recentRow0Cell0, 94, 94, 94)
                .addGap(0, 0, 0)
                .addComponent(recentRow0Cell1, 0, 221, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(recentRow0Cell2, 95, 95, 95)
                .addGap(0, 0, 0)
                .addComponent(recentRow0Cell3, 89, 89, 89)
                .addGap(12, 12, 12))
        );
        recentRow0Layout.setVerticalGroup(
            recentRow0Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(recentRow0Cell0, 41, 41, 41)
            .addComponent(recentRow0Cell1, 41, 41, 41)
            .addComponent(recentRow0Cell2, 41, 41, 41)
            .addComponent(recentRow0Cell3, 41, 41, 41)
        );

        recentRow1.setBackground(new java.awt.Color(255, 255, 255));

        recentRow1Cell0.setForeground(new java.awt.Color(34, 34, 34));
        recentRow1Cell0.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        recentRow1Cell0.setText("GT-2041");

        recentRow1Cell1.setForeground(new java.awt.Color(34, 34, 34));
        recentRow1Cell1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentRow1Cell1.setText("Kathmandu → Pokhara");

        recentRow1Cell2.setForeground(new java.awt.Color(34, 34, 34));
        recentRow1Cell2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentRow1Cell2.setText("3 Nov");

        recentRow1Cell3.setBackground(new java.awt.Color(223, 244, 229));
        recentRow1Cell3.setForeground(new java.awt.Color(22, 132, 60));
        recentRow1Cell3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        recentRow1Cell3.setText("Confirmed");
        recentRow1Cell3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        recentRow1Cell3.setOpaque(true);

        javax.swing.GroupLayout recentRow1Layout = new javax.swing.GroupLayout(recentRow1);
        recentRow1.setLayout(recentRow1Layout);
        recentRow1Layout.setHorizontalGroup(
            recentRow1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(recentRow1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(recentRow1Cell0, 94, 94, 94)
                .addGap(0, 0, 0)
                .addComponent(recentRow1Cell1, 0, 221, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(recentRow1Cell2, 95, 95, 95)
                .addGap(0, 0, 0)
                .addComponent(recentRow1Cell3, 89, 89, 89)
                .addGap(12, 12, 12))
        );
        recentRow1Layout.setVerticalGroup(
            recentRow1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(recentRow1Cell0, 49, 49, 49)
            .addComponent(recentRow1Cell1, 49, 49, 49)
            .addComponent(recentRow1Cell2, 49, 49, 49)
            .addGroup(recentRow1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(recentRow1Cell3, 21, 21, 21))
        );

        recentRow2.setBackground(new java.awt.Color(255, 255, 255));

        recentRow2Cell0.setForeground(new java.awt.Color(34, 34, 34));
        recentRow2Cell0.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        recentRow2Cell0.setText("GT-2038");

        recentRow2Cell1.setForeground(new java.awt.Color(34, 34, 34));
        recentRow2Cell1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentRow2Cell1.setText("Pokhara → Butwal");

        recentRow2Cell2.setForeground(new java.awt.Color(34, 34, 34));
        recentRow2Cell2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentRow2Cell2.setText("12 Nov");

        recentRow2Cell3.setBackground(new java.awt.Color(255, 239, 203));
        recentRow2Cell3.setForeground(new java.awt.Color(148, 89, 0));
        recentRow2Cell3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        recentRow2Cell3.setText("Pending");
        recentRow2Cell3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        recentRow2Cell3.setOpaque(true);

        javax.swing.GroupLayout recentRow2Layout = new javax.swing.GroupLayout(recentRow2);
        recentRow2.setLayout(recentRow2Layout);
        recentRow2Layout.setHorizontalGroup(
            recentRow2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(recentRow2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(recentRow2Cell0, 94, 94, 94)
                .addGap(0, 0, 0)
                .addComponent(recentRow2Cell1, 0, 221, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(recentRow2Cell2, 95, 95, 95)
                .addGap(0, 0, 0)
                .addComponent(recentRow2Cell3, 89, 89, 89)
                .addGap(12, 12, 12))
        );
        recentRow2Layout.setVerticalGroup(
            recentRow2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(recentRow2Cell0, 49, 49, 49)
            .addComponent(recentRow2Cell1, 49, 49, 49)
            .addComponent(recentRow2Cell2, 49, 49, 49)
            .addGroup(recentRow2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(recentRow2Cell3, 21, 21, 21))
        );

        recentRow3.setBackground(new java.awt.Color(255, 255, 255));

        recentRow3Cell0.setForeground(new java.awt.Color(34, 34, 34));
        recentRow3Cell0.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        recentRow3Cell0.setText("GT-1990");

        recentRow3Cell1.setForeground(new java.awt.Color(34, 34, 34));
        recentRow3Cell1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentRow3Cell1.setText("Kathmandu → Chitwan");

        recentRow3Cell2.setForeground(new java.awt.Color(34, 34, 34));
        recentRow3Cell2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        recentRow3Cell2.setText("20 Oct");

        recentRow3Cell3.setBackground(new java.awt.Color(238, 234, 233));
        recentRow3Cell3.setForeground(new java.awt.Color(92, 92, 92));
        recentRow3Cell3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        recentRow3Cell3.setText("Completed");
        recentRow3Cell3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        recentRow3Cell3.setOpaque(true);

        javax.swing.GroupLayout recentRow3Layout = new javax.swing.GroupLayout(recentRow3);
        recentRow3.setLayout(recentRow3Layout);
        recentRow3Layout.setHorizontalGroup(
            recentRow3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(recentRow3Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(recentRow3Cell0, 94, 94, 94)
                .addGap(0, 0, 0)
                .addComponent(recentRow3Cell1, 0, 221, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(recentRow3Cell2, 95, 95, 95)
                .addGap(0, 0, 0)
                .addComponent(recentRow3Cell3, 89, 89, 89)
                .addGap(12, 12, 12))
        );
        recentRow3Layout.setVerticalGroup(
            recentRow3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(recentRow3Cell0, 49, 49, 49)
            .addComponent(recentRow3Cell1, 49, 49, 49)
            .addComponent(recentRow3Cell2, 49, 49, 49)
            .addGroup(recentRow3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(recentRow3Cell3, 21, 21, 21))
        );

        recentRow0Line.setBackground(new java.awt.Color(232, 224, 221));
        recentRow0Line.setOpaque(true);

        recentRow1Line.setBackground(new java.awt.Color(232, 224, 221));
        recentRow1Line.setOpaque(true);

        recentRow2Line.setBackground(new java.awt.Color(232, 224, 221));
        recentRow2Line.setOpaque(true);

        recentRow3Line.setBackground(new java.awt.Color(232, 224, 221));
        recentRow3Line.setOpaque(true);

        javax.swing.GroupLayout recentLayout = new javax.swing.GroupLayout(recent);
        recent.setLayout(recentLayout);
        recentLayout.setHorizontalGroup(
            recentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(recentLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(recentTitle, 0, 300, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(recentAll, 72, 72, 72)
                .addGap(15, 15, 15))
            .addComponent(recentRow0, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(recentRow1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(recentRow2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(recentRow3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(recentRow0Line, 0, 592, Short.MAX_VALUE)
            .addComponent(recentRow1Line, 0, 592, Short.MAX_VALUE)
            .addComponent(recentRow2Line, 0, 592, Short.MAX_VALUE)
            .addComponent(recentRow3Line, 0, 592, Short.MAX_VALUE)
        );
        recentLayout.setVerticalGroup(
            recentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(recentLayout.createSequentialGroup()
                .addGroup(recentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(recentTitle, 42, 42, 42)
                    .addComponent(recentAll, 42, 42, 42))
                .addComponent(recentRow0Line, 1, 1, 1)
                .addGap(0, 0, 0)
                .addComponent(recentRow0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(recentRow1Line, 1, 1, 1)
                .addGap(0, 0, 0)
                .addComponent(recentRow1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(recentRow2Line, 1, 1, 1)
                .addGap(0, 0, 0)
                .addComponent(recentRow2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(recentRow3Line, 1, 1, 1)
                .addGap(0, 0, 0)
                .addComponent(recentRow3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout workspaceLayout = new javax.swing.GroupLayout(workspace);
        workspace.setLayout(workspaceLayout);
        workspaceLayout.setHorizontalGroup(
            workspaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(header, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(headerLine, 0, 960, Short.MAX_VALUE)
            .addGroup(workspaceLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(workspaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(intro, 0, 904, Short.MAX_VALUE)
                    .addGroup(workspaceLayout.createSequentialGroup()
                        .addComponent(metric1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(metric2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(metric3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(metric4, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(workspaceLayout.createSequentialGroup()
                        .addGroup(workspaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nextTrip, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(recent, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(20, 20, 20)
                        .addComponent(quickActions, 222, 290, Short.MAX_VALUE)))
                .addGap(28, 28, 28))
        );
        workspaceLayout.setVerticalGroup(
            workspaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(workspaceLayout.createSequentialGroup()
                .addComponent(header, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(headerLine, 1, 1, 1)
                .addGap(16, 16, 16)
                .addComponent(intro, 20, 20, 20)
                .addGap(16, 16, 16)
                .addGroup(workspaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(metric1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(metric2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(metric3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(metric4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(workspaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(workspaceLayout.createSequentialGroup()
                        .addComponent(nextTrip, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(recent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(quickActions, 370, 370, 370))
                .addGap(0, 98, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(workspace, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sidebar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(workspace, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel quickTitle;
    private javax.swing.JLabel quickLine;
    private javax.swing.JButton searchRoutes;
    private javax.swing.JButton compareVehicles;
    private javax.swing.JButton myBookings;
    private javax.swing.JPanel quickActions;
    private javax.swing.JLabel avatar;
    private javax.swing.JLabel bell;
    private javax.swing.JButton btnBookings;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnProfile;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnSettings;
    private javax.swing.JButton btnVehicles;
    private javax.swing.JLabel confirmedTag;
    private javax.swing.JLabel fare;
    private javax.swing.JPanel header;
    private javax.swing.JLabel headerLine;
    private javax.swing.JLabel intro;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel menuLabel;
    private javax.swing.JPanel metric1;
    private javax.swing.JLabel metric1Hint;
    private javax.swing.JLabel metric1Title;
    private javax.swing.JLabel metric1Value;
    private javax.swing.JPanel metric2;
    private javax.swing.JLabel metric2Hint;
    private javax.swing.JLabel metric2Title;
    private javax.swing.JLabel metric2Value;
    private javax.swing.JPanel metric3;
    private javax.swing.JLabel metric3Hint;
    private javax.swing.JLabel metric3Title;
    private javax.swing.JLabel metric3Value;
    private javax.swing.JPanel metric4;
    private javax.swing.JLabel metric4Hint;
    private javax.swing.JLabel metric4Title;
    private javax.swing.JLabel metric4Value;
    private javax.swing.JLabel nextTag;
    private javax.swing.JPanel nextTrip;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JPanel recent;
    private javax.swing.JButton recentAll;
    private javax.swing.JPanel recentRow0;
    private javax.swing.JLabel recentRow0Cell0;
    private javax.swing.JLabel recentRow0Cell1;
    private javax.swing.JLabel recentRow0Cell2;
    private javax.swing.JLabel recentRow0Cell3;
    private javax.swing.JLabel recentRow0Line;
    private javax.swing.JPanel recentRow1;
    private javax.swing.JLabel recentRow1Cell0;
    private javax.swing.JLabel recentRow1Cell1;
    private javax.swing.JLabel recentRow1Cell2;
    private javax.swing.JLabel recentRow1Cell3;
    private javax.swing.JLabel recentRow1Line;
    private javax.swing.JPanel recentRow2;
    private javax.swing.JLabel recentRow2Cell0;
    private javax.swing.JLabel recentRow2Cell1;
    private javax.swing.JLabel recentRow2Cell2;
    private javax.swing.JLabel recentRow2Cell3;
    private javax.swing.JLabel recentRow2Line;
    private javax.swing.JPanel recentRow3;
    private javax.swing.JLabel recentRow3Cell0;
    private javax.swing.JLabel recentRow3Cell1;
    private javax.swing.JLabel recentRow3Cell2;
    private javax.swing.JLabel recentRow3Cell3;
    private javax.swing.JLabel recentRow3Line;
    private javax.swing.JLabel recentTitle;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JLabel route;
    private javax.swing.JPanel sidebar;
    private javax.swing.JLabel sidebarLine;
    private javax.swing.JLabel tripInfo;
    private javax.swing.JLabel userName;
    private javax.swing.JButton viewBooking;
    private javax.swing.JPanel workspace;
    private javax.swing.JButton mySeat;
    // End of variables declaration//GEN-END:variables
}
