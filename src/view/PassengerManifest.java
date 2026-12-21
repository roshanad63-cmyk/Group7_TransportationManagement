package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import dao.PassengerDao;
import model.DriverTripDetails;
import util.Session;
import java.util.List;
import model.DriverTripDetails.Passenger;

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
        style(table);
        table.getAccessibleContext().setAccessibleName("Confirmed passengers");
        tableScroll.getVerticalScrollBar().setUnitIncrement(24);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1)
                    openRow(table.rowAtPoint(e.getPoint()));
            }
        });
        table.registerKeyboardAction(e -> openRow(table.getSelectedRow()), KeyStroke.getKeyStroke("ENTER"),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        search.putClientProperty("JTextField.placeholderText", search.getText());
        search.getAccessibleContext().setAccessibleName(search.getText());
        search.setText("");
        search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        listButton.addActionListener(e -> toggle(false));
        mapButton.addActionListener(e -> toggle(true));
        previous.addActionListener(e -> page(page - 1));
        next.addActionListener(e -> page(page + 1));
        for (var b : numbers()) b.addActionListener(e -> page(Integer.parseInt(b.getText()) - 1));
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setBorder(BorderFactory.createEmptyBorder());
        backButton.addActionListener(e -> leave());
        registerKeyboardAction(e -> leave(), KeyStroke.getKeyStroke("ESCAPE"), WHEN_IN_FOCUSED_WINDOW);
        toggle(false);
    }

    static final Color LINE = new Color(0xeadbd6);
    static final Color PINK = new Color(0xff85a9);
    private static final int SIZE = 8;
    private DriverTripDetails trip;
    private List<Passenger> matches = List.of();
    private int page;
    private boolean map, compact, paging;
    private Runnable back = () -> {};
    private PassengerDao access;
    private SwingWorker<?, ?> worker;

    static void button(JButton button, boolean active) {
        button.setBackground(active ? PINK : Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(active ? PINK : new Color(0xbdbdbd)));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void leave() {
        if (worker != null) worker.cancel(true);
        back.run();
    }

    /** Open a trip picker, or use the trip ID overload when a caller already has a selection. */
    public static void openForSession(Window owner) {
        openForSession(owner, null);
    }

    public static void openForSession(Window owner, Integer tripId) {
        var panel = new PassengerManifest();
        if (owner instanceof Trip_Details details) {
            details.showPanel(panel, false);
        } else {
            var window = new JDialog(owner, "Passenger Manifest", Dialog.ModalityType.MODELESS);
            window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            window.setContentPane(panel);
            panel.back = window::dispose;
            panel.backButton.setText(owner == null ? "‹ Close" : "‹ Back");
            window.pack();
            window.setLocationRelativeTo(owner);
            window.setVisible(true);
        }
        panel.start(tripId);
    }

    private void start(Integer tripId) {
        try {
            access = new PassengerDao();
        } catch (java.sql.SQLException ex) {
            denied();
            return;
        }
        var viewer = Session.getCurrentUser();
        ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel29, viewer.getFullName(), viewer.getRoleLabel(), null);
        if (!"DRIVER".equals(viewer.getRole()) && !"HELPER".equals(viewer.getRole())) BtnMyTrip.setText("Trips");
        if (tripId != null) {
            load(() -> access.details(tripId), this::bind, () -> start(tripId));
            return;
        }
        load(access::trips, trips -> {
            if (trips.isEmpty()) {
                showState("0", "No upcoming trips", "No trips available to you.", "Back", this::leave);
                return;
            }
            var choice = (PassengerDao.Trip) JOptionPane.showInputDialog(this,
                    "Choose an upcoming trip", "Passenger Manifest", JOptionPane.PLAIN_MESSAGE,
                    null, trips.toArray(), trips.get(0));
            if (choice == null) leave();
            else {
                if (getTopLevelAncestor() instanceof JDialog dialog) {
                    backButton.setText("‹ Trips");
                    back = () -> {
                        backButton.setText("‹ Close");
                        back = dialog::dispose;
                        search.setText("");
                        start(null);
                    };
                }
                start(choice.id());
            }
        }, () -> start(null));
    }

    private <T> void load(java.util.concurrent.Callable<T> query, java.util.function.Consumer<T> accept,
                          Runnable retry) {
        reset();
        var placeholders = new JPanel(new GridLayout(SIZE, 1, 0, 12));
        placeholders.setBackground(Color.WHITE);
        placeholders.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        for (int i = 0; i < SIZE; i++) {
            var bar = new JPanel();
            bar.setBackground(new Color(0xfaf3f0));
            placeholders.add(bar);
        }
        route.setText("Loading passengers…");
        content(placeholders, false);
        worker = new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return query.call(); }
            @Override protected void done() {
                if (isCancelled() || !isDisplayable()) return;
                if (!access.isCurrentViewer()) { denied(); return; }
                try {
                    accept.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    if (ex.getCause() instanceof java.sql.SQLInvalidAuthorizationSpecException) denied();
                    else {
                        route.setText("");
                        showState("!", "Couldn’t load passengers", "Check your connection and try again.", "Try again", retry);
                    }
                }
            }
        };
        worker.execute();
    }

    private void reset() {
        trip = null;
        matches = List.of();
        ((javax.swing.table.DefaultTableModel) table.getModel()).setRowCount(0);
        booked.setVisible(false);
        empty.setVisible(false);
        route.setText("");
        route.setToolTipText(null);
        search.setEnabled(false);
        listButton.setEnabled(false);
        mapButton.setEnabled(false);
    }

    private void denied() {
        reset();
        var viewer = Session.getCurrentUser();
        ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel29, viewer == null ? "Guest" : viewer.getFullName(),
                viewer == null ? "" : viewer.getRoleLabel(), null);
        showState("!", "Access Denied", "You don’t have access to this trip.", "Back", this::leave);
    }

    void onBack(Runnable action) { back = action; }

    void bind(DriverTripDetails details) {
        trip = details;
        if (access == null) ViewIcons.setUserProfile(jLabel25, jLabel26, jLabel29, trip.driver(), "Driver", null);
        updateRoute();
        route.setToolTipText(route.getText());
        booked.setText(trip.manifest().size() + " booked");
        booked.setVisible(true);
        var vacancies = trip.emptySeats();
        empty.setVisible(vacancies.isPresent());
        vacancies.ifPresent(list -> empty.setText(list.size() + " empty"));
        search.setEnabled(true);
        listButton.setEnabled(true);
        mapButton.setEnabled(true);
        filter();
    }

    static String display(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private void filter() {
        if (trip == null) return;
        String query = search.getText();
        matches = trip.manifest().stream().filter(p -> p.matches(query)).toList();
        page(0);
    }

    private void toggle(boolean showMap) {
        map = showMap;
        button(listButton, !map);
        button(mapButton, map);
        render();
    }

    private JButton[] numbers() { return new JButton[]{first, second, third}; }

    private void page(int index) {
        page = Math.max(0, Math.min(index, (matches.size() - 1) / SIZE));
        render();
    }

    private void render() {
        if (trip == null) return;
        if (access != null && !access.isCurrentViewer()) { denied(); return; }
        if (trip.manifest().isEmpty() && (!map || !search.getText().isBlank())) {
            showState("0", "No passengers yet", "No passengers have booked this trip.", "Back to trip", this::leave);
        } else if (matches.isEmpty() && !trip.manifest().isEmpty()) {
            showState("?", "No matches found", "No passenger matches your search.", "Clear search", () -> search.setText(""));
        } else if (map) {
            var seats = trip.seats();
            if (seats.isEmpty()) {
                showState("!", "Seat map unavailable", "Check the seat numbers in the list.", "List view", () -> toggle(false));
            } else {
                content(seatMap(seats.get()), false);
            }
        } else {
            int start = page * SIZE, end = Math.min(start + SIZE, matches.size());
            var rows = matches.subList(start, end);
            var model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (var p : rows) model.addRow(new Object[]{p.seat(), p.name(), trip.canCall() ? display(p.phone()) :
                    "Hidden until accepted", p.booking(), display(p.note()), "View"});
            int pages = (matches.size() + SIZE - 1) / SIZE;
            int offset = Math.max(0, Math.min(page - 1, pages - 3));
            int i = offset;
            for (var b : numbers()) {
                b.setVisible(i < pages);
                button(b, i == page);
                b.setText(Integer.toString(++i));
            }
            button(previous, false);
            button(next, false);
            previous.setVisible(page > 0);
            next.setVisible(page + 1 < pages);
            hint.setText((compact ? "" : "Showing ") + (start + 1) + "–" + end + " of " + matches.size()
                    + (compact ? "" : " passengers"));
            content(compact ? cards(rows) : table, true);
        }
    }

    private void openRow(int row) {
        if (row >= 0 && row < table.getRowCount()) open(matches.get(page * SIZE + table.convertRowIndexToModel(row)));
    }

    private void open(Passenger p) {
        if (access != null && !access.isCurrentViewer()) { denied(); return; }
        PassengerDetailsPopup.showPassenger(SwingUtilities.getWindowAncestor(this), trip, p);
    }

    private void content(JComponent view, boolean showPages) {
        paging = showPages;
        hint.setVisible(paging);
        if (!paging) {
            for (var b : numbers()) b.setVisible(false);
            previous.setVisible(false);
            next.setVisible(false);
        }
        tableScroll.setBorder(view == table ? BorderFactory.createLineBorder(LINE) : null);
        tableScroll.getViewport().setBackground(view == table ? Color.WHITE : getBackground());
        tableScroll.setViewportView(view);
        tableScroll.setColumnHeaderView(view == table ? table.getTableHeader() : null);
        tableScroll.getViewport().setViewPosition(new Point());
        revalidate();
        repaint();
    }

    private void showState(String symbol, String title, String message, String label, Runnable action) {
        var panel = new JPanel(new GridBagLayout());
        panel.setBackground(getBackground());
        panel.add(new ManifestState(symbol, title, message, label, action));
        content(panel, false);
    }

    private JPanel cards(List<Passenger> rows) {
        var cards = new JPanel(new GridLayout(0, 1, 0, 10));
        cards.setBackground(getBackground());
        for (var p : rows) {
            var card = new JPanel(new BorderLayout(8, 6));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
            var view = new JButton("<html><u>View</u></html>");
            view.setForeground(new Color(0xd71447));
            view.setFont(new Font("Arial", Font.BOLD, 14));
            view.setContentAreaFilled(false);
            view.setBorderPainted(false);
            view.addActionListener(e -> open(p));
            var name = new JLabel(p.seat() + "    " + p.name());
            name.setFont(new Font("Arial", Font.BOLD, 16));
            card.add(name, BorderLayout.CENTER);
            card.add(view, BorderLayout.EAST);
            var details = new JPanel(new GridLayout(2, 1, 0, 6));
            details.setOpaque(false);
            details.add(new JLabel(p.booking() + "    ·    " + (trip.canCall() ? display(p.phone()) : "Hidden until accepted")));
            var note = new JLabel("Notes    " + display(p.note()));
            note.setForeground(new Color(0x696969));
            details.add(note);
            card.add(details, BorderLayout.SOUTH);
            card.setPreferredSize(new Dimension(260, 116));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) open(p);
                }
            });
            cards.add(card);
        }
        return cards;
    }

    private JPanel seatMap(List<DriverTripDetails.Seat> seats) {
        var panel = new JPanel(new GridBagLayout());
        panel.setBackground(getBackground());
        var mapView = new ManifestSeatMap(trip, seats, matches, this::open);
        mapView.setPreferredSize(new Dimension(compact ? 270 : 346, mapView.getPreferredSize().height));
        var key = new JPanel(new GridLayout(compact ? 1 : 0, compact ? 2 : 1, 8, 12));
        key.setBackground(Color.WHITE);
        key.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        if (!compact) {
            var title = new JLabel("Seat key");
            title.setFont(new Font("Arial", Font.BOLD, 16));
            key.add(title);
        }
        for (boolean taken : new boolean[]{true, false}) {
            var item = new JPanel(new BorderLayout(12, 0));
            item.setOpaque(false);
            var swatch = new JPanel();
            swatch.setBackground(taken ? new Color(0xffe3eb) : Color.WHITE);
            swatch.setPreferredSize(new Dimension(36, 36));
            swatch.setBorder(BorderFactory.createLineBorder(taken ? PINK : Color.LIGHT_GRAY));
            item.add(swatch, BorderLayout.WEST);
            item.add(new JLabel(taken ? "Booked" : "Empty"));
            key.add(item);
        }
        if (!compact) {
            key.add(new JLabel("Tap a booked seat to see the passenger."));
            key.add(new JLabel("A dot marks a passenger note."));
            if (!trip.canCall()) key.add(new JLabel("Phone numbers are hidden until you accept."));
        }
        var c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0.50;
        c.weighty = 1;
        c.gridx = 0;
        c.gridy = compact ? 1 : 0;
        panel.add(mapView, c);
        c.gridx = compact ? 0 : 1;
        c.gridy = 0;
        c.weightx = 0.50;
        c.weighty = 0;
        c.insets = compact ? new Insets(0, 0, 10, 0) : new Insets(0, 18, 0, 0);
        panel.add(key, c);
        return panel;
    }

    private void updateRoute() {
        route.setText((compact ? "" : "|  ") + trip.route() + "  ·  " + trip.departure());
    }

    @Override public void doLayout() {
        int w = getWidth();
        boolean narrow = w < 740;
        jPanel2.setVisible(w >= 1000);
        jPanel5.setVisible(!narrow);
        if (narrow != compact) {
            compact = narrow;
            if (trip != null) updateRoute();
            title.setFont(new Font("Arial", Font.BOLD, compact ? 21 : 24));
            render();
        }
        if (!compact) {
            super.doLayout();
            if (!paging) tableScroll.setSize(tableScroll.getWidth(), Math.max(0, getHeight() - tableScroll.getY() - 16));
            return;
        }
        int width = w - 24;
        title.setBounds(12, 8, width, 32);
        line.setBounds(0, 48, w, 1);
        backButton.setBounds(10, 54, 100, 32);
        booked.setBounds(w - 182, 58, 84, 24);
        empty.setBounds(w - 92, 58, 80, 24);
        route.setBounds(12, 88, width, 24);
        search.setBounds(12, 120, width, 40);
        listButton.setBounds(12, 170, width / 2, 40);
        mapButton.setBounds(12 + width / 2, 170, width - width / 2, 40);
        int bottom = getHeight() - 50;
        tableScroll.setBounds(12, 220, width, Math.max(0, bottom - (paging ? 230 : 182)));
        hint.setBounds(12, bottom, width - 190, 38);
        int right = w - 12;
        for (var b : new JButton[]{next, third, second, first, previous}) {
            if (b.isVisible()) {
                b.setBounds(right - 36, bottom, 36, 38);
                right -= 38;
            }
        }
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
        header.setPreferredSize(new Dimension(0, 46));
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
        int[] widths = {80,190,170,125,251,88};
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

    private static void openPreview() {
        var window = new Trip_Details();
        window.showPreview(DriverTripDetails.sample());
        window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.getProperties().putIfAbsent("flatlaf.useNativeLibrary", "false");
            com.formdev.flatlaf.FlatLightLaf.setup();
            if (Session.getCurrentUser() == null) openPreview();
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
        jSeparator1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xeadbd6)));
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
                .addGap(10, 10, 10)
                .addComponent(Logo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jSeparator1, 1, 1, 1)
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
        jLabel25.setText("Binod KC");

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
        line.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xeadbd6)));
        route = new javax.swing.JLabel();
        route.setFont(new java.awt.Font("Arial", 0, 14));
        route.setForeground(new java.awt.Color(0x696969));
        route.setText("|  Kathmandu → Pokhara  ·  3 Nov 2026, 6:30 AM");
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
        tableScroll.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xeadbd6)));
        table = new javax.swing.JTable();
        table.setFont(new java.awt.Font("Arial", 0, 14));
        table.setForeground(new java.awt.Color(0x222222));
        table.setBackground(new java.awt.Color(0xffffff));
        table.setRowHeight(46);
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
        backButton = new javax.swing.JButton();
        backButton.setFont(new java.awt.Font("Arial", 0, 14));
        backButton.setForeground(new java.awt.Color(0x696969));
        backButton.setText("‹ Trip details");
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        search = new javax.swing.JTextField();
        search.setFont(new java.awt.Font("Arial", 0, 13));
        search.setForeground(new java.awt.Color(0x222222));
        search.setBackground(new java.awt.Color(0xffffff));
        search.setText("Search name, seat or booking ID");
        listButton = new javax.swing.JButton();
        listButton.setFont(new java.awt.Font("Arial", 1, 14));
        listButton.setForeground(new java.awt.Color(0x222222));
        listButton.setBackground(new java.awt.Color(0xff85a9));
        listButton.setText("List view");
        mapButton = new javax.swing.JButton();
        mapButton.setFont(new java.awt.Font("Arial", 1, 14));
        mapButton.setForeground(new java.awt.Color(0x222222));
        mapButton.setBackground(new java.awt.Color(0xffffff));
        mapButton.setText("Seat map");
        hint = new javax.swing.JLabel();
        hint.setFont(new java.awt.Font("Arial", 0, 13));
        hint.setForeground(new java.awt.Color(0x696969));
        hint.setText("Showing 1–8 of 22 passengers");
        previous = new javax.swing.JButton();
        previous.setFont(new java.awt.Font("Arial", 1, 14));
        previous.setForeground(new java.awt.Color(0x222222));
        previous.setBackground(new java.awt.Color(0xffffff));
        previous.setText("‹");
        first = new javax.swing.JButton();
        first.setFont(new java.awt.Font("Arial", 1, 14));
        first.setForeground(new java.awt.Color(0x222222));
        first.setBackground(new java.awt.Color(0xff85a9));
        first.setText("1");
        second = new javax.swing.JButton();
        second.setFont(new java.awt.Font("Arial", 1, 14));
        second.setForeground(new java.awt.Color(0x222222));
        second.setBackground(new java.awt.Color(0xffffff));
        second.setText("2");
        third = new javax.swing.JButton();
        third.setFont(new java.awt.Font("Arial", 1, 14));
        third.setForeground(new java.awt.Color(0x222222));
        third.setBackground(new java.awt.Color(0xffffff));
        third.setText("3");
        next = new javax.swing.JButton();
        next.setFont(new java.awt.Font("Arial", 1, 14));
        next.setForeground(new java.awt.Color(0x222222));
        next.setBackground(new java.awt.Color(0xffffff));
        next.setText("›");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, 240, 240, 240)
                .addGroup(layout.createParallelGroup()
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(title, 0, 640, 32767)
                        .addComponent(jPanel5, 264, 264, 264)
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(line, 0, 960, 32767))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(backButton, 94, 94, 94)
                        .addComponent(route, 0, 630, 32767)
                        .addGap(10, 10, 10)
                        .addComponent(booked, 84, 84, 84)
                        .addGap(10, 10, 10)
                        .addComponent(empty, 76, 76, 76)
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(search, 360, 360, 360)
                        .addGap(0, 318, 32767)
                        .addComponent(listButton, 113, 113, 113)
                        .addComponent(mapButton, 113, 113, 113)
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(tableScroll, 0, 904, 32767)
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(hint, 0, 714, 32767)
                        .addComponent(previous, 38, 38, 38)
                        .addComponent(first, 38, 38, 38)
                        .addComponent(second, 38, 38, 38)
                        .addComponent(third, 38, 38, 38)
                        .addComponent(next, 38, 38, 38)
                        .addGap(28, 28, 28)))));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addComponent(jPanel2, 0, 720, 32767)
            .addGroup(layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup()
                    .addComponent(title, 57, 57, 57)
                    .addComponent(jPanel5, 57, 57, 57))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup()
                    .addComponent(line, 1, 1, 1))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup()
                    .addComponent(backButton, 24, 24, 24)
                    .addComponent(route, 24, 24, 24)
                    .addComponent(booked, 24, 24, 24)
                    .addComponent(empty, 24, 24, 24))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup()
                    .addComponent(search, 40, 40, 40)
                    .addComponent(listButton, 40, 40, 40)
                    .addComponent(mapButton, 40, 40, 40))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup()
                    .addComponent(tableScroll, 0, 418, 32767))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup()
                    .addComponent(hint, 38, 38, 38)
                    .addComponent(previous, 38, 38, 38)
                    .addComponent(first, 38, 38, 38)
                    .addComponent(second, 38, 38, 38)
                    .addComponent(third, 38, 38, 38)
                    .addComponent(next, 38, 38, 38))
                .addGap(20, 20, 20)));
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
    private javax.swing.JButton backButton;
    private javax.swing.JTextField search;
    private javax.swing.JButton listButton;
    private javax.swing.JButton mapButton;
    private javax.swing.JLabel hint;
    private javax.swing.JButton previous;
    private javax.swing.JButton first;
    private javax.swing.JButton second;
    private javax.swing.JButton third;
    private javax.swing.JButton next;
    // End of variables declaration//GEN-END:variables
}
