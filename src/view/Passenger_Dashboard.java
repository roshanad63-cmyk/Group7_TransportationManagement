package view;

public class Passenger_Dashboard extends javax.swing.JFrame {
    public Passenger_Dashboard() {
        initComponents();
        btnDashboard.setIcon(ViewIcons.DASHBOARD);
        btnSearch.setIcon(smallIcon("search", 22));
        btnVehicles.setIcon(ViewIcons.VEHICLES);
        btnBookings.setIcon(smallIcon("ticket", 22));
        btnProfile.setIcon(ViewIcons.PROFILE);
        btnSettings.setIcon(ViewIcons.SETTINGS);
        btnLogout.setIcon(ViewIcons.LOGOUT);
        searchRoutes.setIcon(smallIcon("search", 16));
        bell.setIcon(ViewIcons.BELL);
        ViewIcons.configureMenu(sidebar, logo, btnDashboard);
        avatar.setText("");
        avatar.setOpaque(false);
        setUserProfile(userName.getText(), roleLabel.getText(), null);
        for (javax.swing.JButton link : new javax.swing.JButton[]{
            recentAll
        }) {
            link.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }
        setMinimumSize(new java.awt.Dimension(1140, 680));
        pack();
    }

    private javax.swing.Icon smallIcon(String name, int size) {
        var image = new javax.swing.ImageIcon(getClass().getResource("/images/" + name + "@2x.png"));
        return new javax.swing.ImageIcon(image.getImage().getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH));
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
        btnDashboard = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        btnVehicles = new javax.swing.JButton();
        btnBookings = new javax.swing.JButton();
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
        nextTag = new javax.swing.JLabel();
        confirmedTag = new javax.swing.JLabel();
        route = new javax.swing.JLabel();
        tripInfo = new javax.swing.JLabel();
        fare = new javax.swing.JLabel();
        viewBooking = new javax.swing.JButton();
        nextTrip = new javax.swing.JPanel();
        recentTitle = new javax.swing.JLabel();
        recentAll = new javax.swing.JButton();
        recentRow0Cell0 = new javax.swing.JLabel();
        recentRow0Cell1 = new javax.swing.JLabel();
        recentRow0Cell2 = new javax.swing.JLabel();
        recentRow0Cell3 = new javax.swing.JLabel();
        recentRow0 = new javax.swing.JPanel();
        recentRow0Line = new javax.swing.JLabel();
        recentRow1Cell0 = new javax.swing.JLabel();
        recentRow1Cell1 = new javax.swing.JLabel();
        recentRow1Cell2 = new javax.swing.JLabel();
        recentRow1Cell3 = new javax.swing.JLabel();
        recentRow1 = new javax.swing.JPanel();
        recentRow1Line = new javax.swing.JLabel();
        recentRow2Cell0 = new javax.swing.JLabel();
        recentRow2Cell1 = new javax.swing.JLabel();
        recentRow2Cell2 = new javax.swing.JLabel();
        recentRow2Cell3 = new javax.swing.JLabel();
        recentRow2 = new javax.swing.JPanel();
        recentRow2Line = new javax.swing.JLabel();
        recentRow3Cell0 = new javax.swing.JLabel();
        recentRow3Cell1 = new javax.swing.JLabel();
        recentRow3Cell2 = new javax.swing.JLabel();
        recentRow3Cell3 = new javax.swing.JLabel();
        recentRow3 = new javax.swing.JPanel();
        recentRow3Line = new javax.swing.JLabel();
        recent = new javax.swing.JPanel();
        quickTitle = new javax.swing.JLabel();
        quickLine = new javax.swing.JLabel();
        searchRoutes = new javax.swing.JButton();
        compareVehicles = new javax.swing.JButton();
        myBookings = new javax.swing.JButton();
        quickActions = new javax.swing.JPanel();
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

        btnSearch.setBackground(new java.awt.Color(0xffffff));
        btnSearch.setForeground(new java.awt.Color(0x191919));
        btnSearch.setFont(new java.awt.Font("Arial", 0, 18));
        btnSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/routes.png")));
        btnSearch.setText("    Search Routes");
        btnSearch.setHorizontalAlignment(2);
        btnSearch.setBorder(null);
        btnSearch.setBorderPainted(false);
        btnSearch.setOpaque(true);

        btnVehicles.setBackground(new java.awt.Color(0xffffff));
        btnVehicles.setForeground(new java.awt.Color(0x191919));
        btnVehicles.setFont(new java.awt.Font("Arial", 0, 18));
        btnVehicles.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/vehicles.png")));
        btnVehicles.setText("    Vehicles");
        btnVehicles.setHorizontalAlignment(2);
        btnVehicles.setBorder(null);
        btnVehicles.setBorderPainted(false);
        btnVehicles.setOpaque(true);

        btnBookings.setBackground(new java.awt.Color(0xffffff));
        btnBookings.setForeground(new java.awt.Color(0x191919));
        btnBookings.setFont(new java.awt.Font("Arial", 0, 18));
        btnBookings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/trips.png")));
        btnBookings.setText("    My Bookings");
        btnBookings.setHorizontalAlignment(2);
        btnBookings.setBorder(null);
        btnBookings.setBorderPainted(false);
        btnBookings.setOpaque(true);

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
                        .addComponent(btnSearch, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnVehicles, 0, 226, Short.MAX_VALUE)
                        .addComponent(btnBookings, 0, 226, Short.MAX_VALUE)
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
                    .addGap(12, 12, 12)
                    .addComponent(sidebarLine, 1, 1, 1)
                    .addGap(12, 12, 12)
                    .addComponent(menuLabel, 16, 16, 16)
                    .addGap(7, 7, 7)
                    .addComponent(btnDashboard, 42, 42, 42)
                    .addComponent(btnSearch, 42, 42, 42)
                    .addComponent(btnVehicles, 42, 42, 42)
                    .addComponent(btnBookings, 42, 42, 42)
                    .addComponent(btnProfile, 42, 42, 42)
                    .addGap(0, 290, Short.MAX_VALUE)
                    .addComponent(btnSettings, 42, 42, 42)
                    .addComponent(btnLogout, 42, 42, 42)
                    .addGap(20, 20, 20))
        );

        pageTitle.setForeground(new java.awt.Color(0x222222));
        pageTitle.setFont(new java.awt.Font("Arial", 1, 24));
        pageTitle.setText("Dashboard");

        bell.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/bell.png")));
        bell.setHorizontalAlignment(0);

        avatar.setBackground(new java.awt.Color(0xff85a9));
        avatar.setForeground(new java.awt.Color(0x222222));
        avatar.setFont(new java.awt.Font("Arial", 1, 17));
        avatar.setText("SG");
        avatar.setHorizontalAlignment(0);
        avatar.setOpaque(true);

        userName.setForeground(new java.awt.Color(0x222222));
        userName.setFont(new java.awt.Font("Arial", 1, 16));
        userName.setText("Sita Gurung");

        roleLabel.setForeground(new java.awt.Color(0x707070));
        roleLabel.setFont(new java.awt.Font("Arial", 0, 12));
        roleLabel.setText("Passenger");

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
        intro.setText("Welcome back, Sita. Here is what is coming up.");

        metric1Title.setForeground(new java.awt.Color(0x707070));
        metric1Title.setFont(new java.awt.Font("Arial", 0, 13));
        metric1Title.setText("Upcoming trips");

        metric1Value.setForeground(new java.awt.Color(0x222222));
        metric1Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric1Value.setText("2");

        metric1Hint.setForeground(new java.awt.Color(0x707070));
        metric1Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric1Hint.setText("Next: 3 Nov");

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
        metric2Title.setText("Pending requests");

        metric2Value.setForeground(new java.awt.Color(0x222222));
        metric2Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric2Value.setText("1");

        metric2Hint.setForeground(new java.awt.Color(0x707070));
        metric2Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric2Hint.setText("Waiting for staff");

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
        metric3Title.setText("Completed trips");

        metric3Value.setForeground(new java.awt.Color(0x222222));
        metric3Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric3Value.setText("8");

        metric3Hint.setForeground(new java.awt.Color(0x707070));
        metric3Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric3Hint.setText("Since Jan 2026");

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
        metric4Title.setText("Cancelled");

        metric4Value.setForeground(new java.awt.Color(0x222222));
        metric4Value.setFont(new java.awt.Font("Arial", 1, 29));
        metric4Value.setText("1");

        metric4Hint.setForeground(new java.awt.Color(0x707070));
        metric4Hint.setFont(new java.awt.Font("Arial", 0, 13));
        metric4Hint.setText("Seats released");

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

        nextTag.setBackground(new java.awt.Color(0xffe2ea));
        nextTag.setForeground(new java.awt.Color(0x222222));
        nextTag.setFont(new java.awt.Font("Arial", 1, 12));
        nextTag.setText("Next trip");
        nextTag.setHorizontalAlignment(0);
        nextTag.setOpaque(true);

        confirmedTag.setBackground(new java.awt.Color(0xdff4e5));
        confirmedTag.setForeground(new java.awt.Color(0x16843c));
        confirmedTag.setFont(new java.awt.Font("Arial", 1, 12));
        confirmedTag.setText("Confirmed");
        confirmedTag.setHorizontalAlignment(0);
        confirmedTag.setOpaque(true);

        route.setForeground(new java.awt.Color(0x222222));
        route.setFont(new java.awt.Font("Arial", 1, 21));
        route.setText("Kathmandu → Pokhara");

        tripInfo.setForeground(new java.awt.Color(0x222222));
        tripInfo.setFont(new java.awt.Font("Arial", 0, 14));
        tripInfo.setText("Tue, 3 Nov 2026 · 6:30 AM · Tourist Bus · Seat 5B");

        fare.setForeground(new java.awt.Color(0x222222));
        fare.setFont(new java.awt.Font("Arial", 1, 21));
        fare.setText("Rs 1,000");

        viewBooking.setBackground(new java.awt.Color(0xffffff));
        viewBooking.setForeground(new java.awt.Color(0x222222));
        viewBooking.setFont(new java.awt.Font("Arial", 1, 16));
        viewBooking.setText("View booking");
        viewBooking.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xb7b7b7), 1));
        viewBooking.setOpaque(true);

        nextTrip.setBackground(new java.awt.Color(0xffffff));
        nextTrip.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9), 2));
        javax.swing.GroupLayout nextTripLayout = new javax.swing.GroupLayout(nextTrip);
        nextTrip.setLayout(nextTripLayout);
        nextTripLayout.setHorizontalGroup(
            nextTripLayout.createParallelGroup()
                .addGroup(nextTripLayout.createSequentialGroup()
                    .addGap(20, 20, 20)
                    .addGroup(nextTripLayout.createParallelGroup()
                        .addGroup(nextTripLayout.createSequentialGroup()
                            .addComponent(nextTag, 68, 68, 68)
                            .addGap(10, 10, 10)
                            .addComponent(confirmedTag, 80, 80, 80))
                        .addComponent(route, 0, 390, Short.MAX_VALUE)
                        .addComponent(tripInfo, 0, 390, Short.MAX_VALUE))
                    .addGap(12, 12, 12)
                    .addGroup(nextTripLayout.createParallelGroup()
                        .addComponent(fare, 144, 144, 144)
                        .addComponent(viewBooking, 144, 144, 144))
                    .addGap(20, 20, 20))
        );
        nextTripLayout.setVerticalGroup(
            nextTripLayout.createParallelGroup()
                .addGroup(nextTripLayout.createSequentialGroup()
                    .addGap(18, 18, 18)
                    .addGroup(nextTripLayout.createParallelGroup()
                        .addComponent(nextTag, 21, 21, 21)
                        .addComponent(confirmedTag, 21, 21, 21))
                    .addGap(5, 5, 5)
                    .addComponent(route, 29, 29, 29)
                    .addGap(5, 5, 5)
                    .addComponent(tripInfo, 21, 21, 21)
                    .addGap(15, 15, 15))
                .addGroup(nextTripLayout.createSequentialGroup()
                    .addGap(17, 17, 17)
                    .addComponent(fare, 27, 27, 27)
                    .addGap(10, 10, 10)
                    .addComponent(viewBooking, 40, 40, 40))
        );

        recentTitle.setForeground(new java.awt.Color(0x222222));
        recentTitle.setFont(new java.awt.Font("Arial", 1, 16));
        recentTitle.setText("Recent bookings");

        recentAll.setForeground(new java.awt.Color(0x222222));
        recentAll.setFont(new java.awt.Font("Arial", 0, 14));
        recentAll.setText("<html><u>See all</u></html>");
        recentAll.setBorder(null);
        recentAll.setBorderPainted(false);
        recentAll.setContentAreaFilled(false);

        recentRow0Cell0.setForeground(new java.awt.Color(0x707070));
        recentRow0Cell0.setFont(new java.awt.Font("Arial", 1, 13));
        recentRow0Cell0.setText("Booking");

        recentRow0Cell1.setForeground(new java.awt.Color(0x707070));
        recentRow0Cell1.setFont(new java.awt.Font("Arial", 1, 13));
        recentRow0Cell1.setText("Route");

        recentRow0Cell2.setForeground(new java.awt.Color(0x707070));
        recentRow0Cell2.setFont(new java.awt.Font("Arial", 1, 13));
        recentRow0Cell2.setText("Date");

        recentRow0Cell3.setForeground(new java.awt.Color(0x707070));
        recentRow0Cell3.setFont(new java.awt.Font("Arial", 1, 13));
        recentRow0Cell3.setText("Status");

        recentRow0.setBackground(new java.awt.Color(0xfbf3f0));
        javax.swing.GroupLayout recentRow0Layout = new javax.swing.GroupLayout(recentRow0);
        recentRow0.setLayout(recentRow0Layout);
        recentRow0Layout.setHorizontalGroup(
            recentRow0Layout.createParallelGroup()
                .addGroup(recentRow0Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(recentRow0Cell0, 94, 94, 94)
                    .addComponent(recentRow0Cell1, 0, 221, Short.MAX_VALUE)
                    .addComponent(recentRow0Cell2, 95, 95, 95)
                    .addComponent(recentRow0Cell3, 89, 89, 89)
                    .addGap(12, 12, 12))
        );
        recentRow0Layout.setVerticalGroup(
            recentRow0Layout.createParallelGroup()
                .addComponent(recentRow0Cell0, 41, 41, 41)
                .addComponent(recentRow0Cell1, 41, 41, 41)
                .addComponent(recentRow0Cell2, 41, 41, 41)
                .addComponent(recentRow0Cell3, 41, 41, 41)
        );

        recentRow0Line.setBackground(new java.awt.Color(0xe8e0dd));
        recentRow0Line.setOpaque(true);

        recentRow1Cell0.setForeground(new java.awt.Color(0x222222));
        recentRow1Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        recentRow1Cell0.setText("GT-2041");

        recentRow1Cell1.setForeground(new java.awt.Color(0x222222));
        recentRow1Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        recentRow1Cell1.setText("Kathmandu → Pokhara");

        recentRow1Cell2.setForeground(new java.awt.Color(0x222222));
        recentRow1Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        recentRow1Cell2.setText("3 Nov");

        recentRow1Cell3.setBackground(new java.awt.Color(0xdff4e5));
        recentRow1Cell3.setForeground(new java.awt.Color(0x16843c));
        recentRow1Cell3.setFont(new java.awt.Font("Arial", 1, 12));
        recentRow1Cell3.setText("Confirmed");
        recentRow1Cell3.setHorizontalAlignment(0);
        recentRow1Cell3.setOpaque(true);

        recentRow1.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout recentRow1Layout = new javax.swing.GroupLayout(recentRow1);
        recentRow1.setLayout(recentRow1Layout);
        recentRow1Layout.setHorizontalGroup(
            recentRow1Layout.createParallelGroup()
                .addGroup(recentRow1Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(recentRow1Cell0, 94, 94, 94)
                    .addComponent(recentRow1Cell1, 0, 221, Short.MAX_VALUE)
                    .addComponent(recentRow1Cell2, 95, 95, 95)
                    .addComponent(recentRow1Cell3, 89, 89, 89)
                    .addGap(12, 12, 12))
        );
        recentRow1Layout.setVerticalGroup(
            recentRow1Layout.createParallelGroup()
                .addComponent(recentRow1Cell0, 49, 49, 49)
                .addComponent(recentRow1Cell1, 49, 49, 49)
                .addComponent(recentRow1Cell2, 49, 49, 49)
                .addGroup(recentRow1Layout.createSequentialGroup()
                    .addGap(14, 14, 14)
                    .addComponent(recentRow1Cell3, 21, 21, 21)
                    .addGap(14, 14, 14))
        );

        recentRow1Line.setBackground(new java.awt.Color(0xe8e0dd));
        recentRow1Line.setOpaque(true);

        recentRow2Cell0.setForeground(new java.awt.Color(0x222222));
        recentRow2Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        recentRow2Cell0.setText("GT-2038");

        recentRow2Cell1.setForeground(new java.awt.Color(0x222222));
        recentRow2Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        recentRow2Cell1.setText("Pokhara → Butwal");

        recentRow2Cell2.setForeground(new java.awt.Color(0x222222));
        recentRow2Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        recentRow2Cell2.setText("12 Nov");

        recentRow2Cell3.setBackground(new java.awt.Color(0xffefcb));
        recentRow2Cell3.setForeground(new java.awt.Color(0x945900));
        recentRow2Cell3.setFont(new java.awt.Font("Arial", 1, 12));
        recentRow2Cell3.setText("Pending");
        recentRow2Cell3.setHorizontalAlignment(0);
        recentRow2Cell3.setOpaque(true);

        recentRow2.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout recentRow2Layout = new javax.swing.GroupLayout(recentRow2);
        recentRow2.setLayout(recentRow2Layout);
        recentRow2Layout.setHorizontalGroup(
            recentRow2Layout.createParallelGroup()
                .addGroup(recentRow2Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(recentRow2Cell0, 94, 94, 94)
                    .addComponent(recentRow2Cell1, 0, 221, Short.MAX_VALUE)
                    .addComponent(recentRow2Cell2, 95, 95, 95)
                    .addComponent(recentRow2Cell3, 89, 89, 89)
                    .addGap(12, 12, 12))
        );
        recentRow2Layout.setVerticalGroup(
            recentRow2Layout.createParallelGroup()
                .addComponent(recentRow2Cell0, 49, 49, 49)
                .addComponent(recentRow2Cell1, 49, 49, 49)
                .addComponent(recentRow2Cell2, 49, 49, 49)
                .addGroup(recentRow2Layout.createSequentialGroup()
                    .addGap(14, 14, 14)
                    .addComponent(recentRow2Cell3, 21, 21, 21)
                    .addGap(14, 14, 14))
        );

        recentRow2Line.setBackground(new java.awt.Color(0xe8e0dd));
        recentRow2Line.setOpaque(true);

        recentRow3Cell0.setForeground(new java.awt.Color(0x222222));
        recentRow3Cell0.setFont(new java.awt.Font("Arial", 1, 14));
        recentRow3Cell0.setText("GT-1990");

        recentRow3Cell1.setForeground(new java.awt.Color(0x222222));
        recentRow3Cell1.setFont(new java.awt.Font("Arial", 0, 14));
        recentRow3Cell1.setText("Kathmandu → Chitwan");

        recentRow3Cell2.setForeground(new java.awt.Color(0x222222));
        recentRow3Cell2.setFont(new java.awt.Font("Arial", 0, 14));
        recentRow3Cell2.setText("20 Oct");

        recentRow3Cell3.setBackground(new java.awt.Color(0xeeeae9));
        recentRow3Cell3.setForeground(new java.awt.Color(0x5c5c5c));
        recentRow3Cell3.setFont(new java.awt.Font("Arial", 1, 12));
        recentRow3Cell3.setText("Completed");
        recentRow3Cell3.setHorizontalAlignment(0);
        recentRow3Cell3.setOpaque(true);

        recentRow3.setBackground(new java.awt.Color(0xffffff));
        javax.swing.GroupLayout recentRow3Layout = new javax.swing.GroupLayout(recentRow3);
        recentRow3.setLayout(recentRow3Layout);
        recentRow3Layout.setHorizontalGroup(
            recentRow3Layout.createParallelGroup()
                .addGroup(recentRow3Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(recentRow3Cell0, 94, 94, 94)
                    .addComponent(recentRow3Cell1, 0, 221, Short.MAX_VALUE)
                    .addComponent(recentRow3Cell2, 95, 95, 95)
                    .addComponent(recentRow3Cell3, 89, 89, 89)
                    .addGap(12, 12, 12))
        );
        recentRow3Layout.setVerticalGroup(
            recentRow3Layout.createParallelGroup()
                .addComponent(recentRow3Cell0, 49, 49, 49)
                .addComponent(recentRow3Cell1, 49, 49, 49)
                .addComponent(recentRow3Cell2, 49, 49, 49)
                .addGroup(recentRow3Layout.createSequentialGroup()
                    .addGap(14, 14, 14)
                    .addComponent(recentRow3Cell3, 21, 21, 21)
                    .addGap(14, 14, 14))
        );

        recentRow3Line.setBackground(new java.awt.Color(0xe8e0dd));
        recentRow3Line.setOpaque(true);

        recent.setBackground(new java.awt.Color(0xffffff));
        recent.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xe8e0dd), 1));
        javax.swing.GroupLayout recentLayout = new javax.swing.GroupLayout(recent);
        recent.setLayout(recentLayout);
        recentLayout.setHorizontalGroup(
            recentLayout.createParallelGroup()
                .addGroup(recentLayout.createSequentialGroup()
                    .addGap(20, 20, 20)
                    .addComponent(recentTitle, 0, 300, Short.MAX_VALUE)
                    .addComponent(recentAll, 72, 72, 72)
                    .addGap(15, 15, 15))
                .addComponent(recentRow0, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow1, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow2, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow3, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow0Line, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow1Line, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow2Line, 0, 592, Short.MAX_VALUE)
                .addComponent(recentRow3Line, 0, 592, Short.MAX_VALUE)
        );
        recentLayout.setVerticalGroup(
            recentLayout.createParallelGroup()
                .addGroup(recentLayout.createSequentialGroup()
                    .addGroup(recentLayout.createParallelGroup()
                        .addComponent(recentTitle, 42, 42, 42)
                        .addComponent(recentAll, 42, 42, 42))
                    .addComponent(recentRow0Line, 1, 1, 1)
                    .addComponent(recentRow0, 41, 41, 41)
                    .addComponent(recentRow1Line, 1, 1, 1)
                    .addComponent(recentRow1, 49, 49, 49)
                    .addComponent(recentRow2Line, 1, 1, 1)
                    .addComponent(recentRow2, 49, 49, 49)
                    .addComponent(recentRow3Line, 1, 1, 1)
                    .addComponent(recentRow3, 49, 49, 49))
        );

        quickTitle.setForeground(new java.awt.Color(0x222222));
        quickTitle.setFont(new java.awt.Font("Arial", 1, 16));
        quickTitle.setText("Quick actions");

        quickLine.setBackground(new java.awt.Color(0xe8e0dd));
        quickLine.setOpaque(true);

        searchRoutes.setBackground(new java.awt.Color(0xff85a9));
        searchRoutes.setForeground(new java.awt.Color(0x222222));
        searchRoutes.setFont(new java.awt.Font("Arial", 1, 16));
        searchRoutes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/icons/routes.png")));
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
                    .addGap(0, 173, Short.MAX_VALUE))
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
                        .addGroup(workspaceLayout.createSequentialGroup()
                            .addComponent(metric1, 0, 214, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(metric2, 0, 214, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(metric3, 0, 214, Short.MAX_VALUE)
                            .addGap(16, 16, 16)
                            .addComponent(metric4, 0, 214, Short.MAX_VALUE))
                        .addGroup(workspaceLayout.createSequentialGroup()
                            .addGroup(workspaceLayout.createParallelGroup()
                                .addComponent(nextTrip, 0, 594, Short.MAX_VALUE)
                                .addComponent(recent, 0, 594, Short.MAX_VALUE))
                            .addGap(20, 20, 20)
                            .addComponent(quickActions, 222, 290, Short.MAX_VALUE)))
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
                        .addGroup(workspaceLayout.createSequentialGroup()
                            .addComponent(nextTrip, 118, 118, 118)
                            .addGap(16, 16, 16)
                            .addComponent(recent, 236, 236, 236))
                        .addComponent(quickActions, 370, 370, 370))
                    .addGap(0, 92, Short.MAX_VALUE))
        );

        setDefaultCloseOperation(3);
        setTitle("Passenger Dashboard");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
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
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnVehicles;
    private javax.swing.JButton btnBookings;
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
    private javax.swing.JLabel nextTag;
    private javax.swing.JLabel confirmedTag;
    private javax.swing.JLabel route;
    private javax.swing.JLabel tripInfo;
    private javax.swing.JLabel fare;
    private javax.swing.JButton viewBooking;
    private javax.swing.JPanel nextTrip;
    private javax.swing.JLabel recentTitle;
    private javax.swing.JButton recentAll;
    private javax.swing.JLabel recentRow0Cell0;
    private javax.swing.JLabel recentRow0Cell1;
    private javax.swing.JLabel recentRow0Cell2;
    private javax.swing.JLabel recentRow0Cell3;
    private javax.swing.JPanel recentRow0;
    private javax.swing.JLabel recentRow0Line;
    private javax.swing.JLabel recentRow1Cell0;
    private javax.swing.JLabel recentRow1Cell1;
    private javax.swing.JLabel recentRow1Cell2;
    private javax.swing.JLabel recentRow1Cell3;
    private javax.swing.JPanel recentRow1;
    private javax.swing.JLabel recentRow1Line;
    private javax.swing.JLabel recentRow2Cell0;
    private javax.swing.JLabel recentRow2Cell1;
    private javax.swing.JLabel recentRow2Cell2;
    private javax.swing.JLabel recentRow2Cell3;
    private javax.swing.JPanel recentRow2;
    private javax.swing.JLabel recentRow2Line;
    private javax.swing.JLabel recentRow3Cell0;
    private javax.swing.JLabel recentRow3Cell1;
    private javax.swing.JLabel recentRow3Cell2;
    private javax.swing.JLabel recentRow3Cell3;
    private javax.swing.JPanel recentRow3;
    private javax.swing.JLabel recentRow3Line;
    private javax.swing.JPanel recent;
    private javax.swing.JLabel quickTitle;
    private javax.swing.JLabel quickLine;
    private javax.swing.JButton searchRoutes;
    private javax.swing.JButton compareVehicles;
    private javax.swing.JButton myBookings;
    private javax.swing.JPanel quickActions;
    private javax.swing.JPanel workspace;
    // End of variables declaration//GEN-END:variables
}
