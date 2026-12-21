package view;

import dao.DashboardDao.Booking;
import dao.DashboardData.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Read-only dashboard pop-ups share the same typography, spacing and dismissal behavior. */
public class DashboardInfoForm extends JPanel {
    public DashboardInfoForm() {
        initComponents();
        table.setFont(new Font("Arial",Font.PLAIN,13));
        table.setDefaultEditor(Object.class, null);
        table.setShowGrid(false);
        table.setRowHeight(31);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 31));
        table.setSelectionBackground(new Color(0xffe3eb));
        table.setSelectionForeground(Color.BLACK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        messageScroll.getViewport().setBackground(Color.WHITE);
        messageScroll.setBorder(null);
        confirm.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        title.putClientProperty("html.disable", true);
        subtitle.putClientProperty("html.disable", true);
    }

    private void open(Window owner, String heading, String hint, int width, int height) {
        title.setText(heading);
        title.setToolTipText(heading);
        subtitle.setText(hint);
        subtitle.setToolTipText(hint);
        setPreferredSize(new Dimension(width, height));
        DashboardDialog.open(owner, heading, this, confirm);
    }

    public static void passengers(Window owner, int id, Manifest data) {
        var form = new DashboardInfoForm();
        var model = (DefaultTableModel) form.table.getModel();
        model.setRowCount(0);
        for (var p : data.people()) model.addRow(new Object[]{p.seat(), p.name(),
                data.phonesVisible() ? value(p.phone()) : "Hidden", p.code()});
        int n = data.people().size();
        if (n == 0) form.messageScroll.setViewportView(new JLabel("No passengers have booked this trip.", 0));
        form.table.getColumnModel().getColumn(0).setPreferredWidth(46);
        form.table.getColumnModel().getColumn(1).setPreferredWidth(156);
        form.table.getColumnModel().getColumn(2).setPreferredWidth(140);
        form.table.getColumnModel().getColumn(3).setPreferredWidth(98);
        form.table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Runnable details = () -> {
            int row = form.table.getSelectedRow();
            if (row < 0) return;
            var p = data.people().get(row);
            info(View.owner(form), p.name(), "Seat " + p.seat(), new String[][]{
                {"Booking ID", p.code()}, {"Phone", data.phonesVisible() ? value(p.phone()) : "Shown after you accept"},
                {"Notes", value(p.notes())}});
        };
        form.table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && form.table.rowAtPoint(e.getPoint()) >= 0) details.run();
            }
        });
        form.table.registerKeyboardAction(e -> details.run(), KeyStroke.getKeyStroke("ENTER"), WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        form.open(owner, "Trip T-" + id + " passengers", n + " booked, " + (data.capacity()-n)
                + " empty" + (data.phonesVisible() ? "" : "  ·  Phones hidden until you accept"), 552, 416);
    }

    private static String value(String text) { return text == null || text.isBlank() ? "—" : text; }

    public static void booking(Window owner, Booking b) {
        info(owner, "Booking " + b.code(), b.status(), new String[][]{
            {"Route", b.route()}, {"Departure", b.departure()}, {"Vehicle", b.vehicle()},
            {"Seat", b.seat()}, {"Fare", String.format("Rs %,d", b.fare())}});
    }

    private static void info(Window owner, String heading, String hint, String[][] rows) {
        var form = summary(rows);
        form.open(owner, heading, hint, 436, 196 + 31 * rows.length);
    }

    private static DashboardInfoForm summary(String[][] rows) {
        var form = new DashboardInfoForm();
        form.table.setTableHeader(null);
        form.table.setModel(new DefaultTableModel(rows, new String[]{"Label", "Value"}));
        form.table.getColumnModel().getColumn(0).setPreferredWidth(82);
        form.table.getColumnModel().getColumn(1).setPreferredWidth(292);
        form.table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                putClientProperty("html.disable", true);
                super.getTableCellRendererComponent(t,v,false,false,r,c);
                setHorizontalAlignment(c==0 ? LEFT : RIGHT);
                setToolTipText(String.valueOf(v));
                setFont(t.getFont().deriveFont(c==0 ? Font.PLAIN : Font.BOLD));
                setForeground(c==0 ? Color.GRAY : Color.BLACK);
                return this;
            }
        });
        return form;
    }

    /** null means cancelled. An empty reason is valid. */
    public static String decision(Window owner, String action, String hint, String[][] rows) {
        var form = summary(rows);
        boolean rejecting = action.startsWith("Reject");
        form.title.setText(action + "?");
        form.subtitle.setText(hint);
        form.accent.setVisible(false);
        var reason = new JTextField();
        if (rejecting) {
            var content = new JPanel(new BorderLayout(0,8));
            content.setBackground(Color.WHITE);
            content.add(form.table);
            var box = new JPanel(new BorderLayout(0,4));
            box.setBackground(Color.WHITE);
            box.add(new JLabel("Reason"),BorderLayout.NORTH);
            reason.putClientProperty("JTextField.placeholderText", "Write a short reason");
            reason.setPreferredSize(new Dimension(0,36));
            box.add(reason);
            content.add(box,BorderLayout.SOUTH);
            form.messageScroll.setViewportView(content);
        }
        var buttons = new JPanel(new BorderLayout(12,0));
        buttons.setBackground(Color.WHITE);
        var cancel = new JButton("Cancel");
        cancel.setBackground(Color.WHITE);
        cancel.setPreferredSize(new Dimension(104,40));
        var submit = new JButton(action);
        submit.setFont(new Font("Arial", Font.BOLD, 14));
        cancel.setFont(submit.getFont());
        submit.setForeground(rejecting ? new Color(0xbe1919) : Color.BLACK);
        submit.setBackground(rejecting ? Color.WHITE : new Color(0xff85a9));
        submit.setPreferredSize(new Dimension(164,40));
        buttons.add(cancel,BorderLayout.WEST);
        buttons.add(submit,BorderLayout.EAST);
        var footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.add(buttons,BorderLayout.EAST);
        ((GroupLayout)form.getLayout()).replace(form.confirm,footer);
        form.spacer.setVisible(false);
        form.setPreferredSize(new Dimension(436,190 + rows.length*31 + (rejecting ? 70 : 0)));
        if (DashboardDialog.open(owner,action,form,cancel,submit)!=1) return null;
        return reason.getText().strip();
    }

    private static String seatLabel(String seat) {
        String s = seat.strip().toUpperCase(java.util.Locale.ROOT);
        return s.matches("[A-Z][0-9]+") ? s.substring(1) + s.charAt(0) : s;
    }

    public static void seat(Window owner, Booking b, SeatMap map) {
        var form = new DashboardInfoForm();
        var grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        var c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.gridx = 2;
        c.gridy = 0;
        grid.add(Box.createHorizontalStrut(32), c);
        String mine = seatLabel(map.ownSeat());
        var occupied = map.occupied().stream().map(DashboardInfoForm::seatLabel).toList();
        boolean numeric = mine.matches("[0-9]+");
        var labels = new java.util.ArrayList<String>();
        for (int i=0; i<map.capacity(); i++)
            labels.add(numeric ? Integer.toString(i+1) : Integer.toString(i/4+1) + "ABCD".charAt(i%4));
        if (!labels.containsAll(occupied)) {
            DashboardMessageForm.showMessage(owner, "Your seat is " + mine + ". This vehicle uses a different seating layout.");
            return;
        }
        for (int i=0; i<labels.size(); i++) {
            String seat = labels.get(i);
            var cell = new JLabel(seat, SwingConstants.CENTER);
            cell.setPreferredSize(new Dimension(36, 36));
            cell.setMinimumSize(cell.getPreferredSize());
            cell.setOpaque(true);
            cell.setFont(new Font("Arial", Font.BOLD, 12));
            cell.setBorder(BorderFactory.createLineBorder(mine.equals(seat) ? new Color(0xe14275) : new Color(0xe6dfdd)));
            cell.setBackground(mine.equals(seat) ? new Color(0xff85a9) : occupied.contains(seat) ? new Color(0xe6dfdd) : Color.WHITE);
            c.gridx = i%4 + (i%4>=2 ? 1 : 0);
            c.gridy = i/4;
            grid.add(cell, c);
        }
        var body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(Color.WHITE);
        body.add(new JLabel("Front", 0), BorderLayout.NORTH);
        body.add(grid);
        body.add(new JLabel("Pink is your seat. Grey seats are booked.", 0), BorderLayout.SOUTH);
        form.messageScroll.setViewportView(body);
        form.open(owner, "Your seat · " + mine, b.route() + " · " + b.departure(), 392,
                Math.min(650, 240 + 40*((map.capacity()+3)/4)));
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardInfoForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        messageScroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        spacer = new javax.swing.JLabel();
        confirm = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(java.awt.Color.WHITE);
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Trip T-310 passengers");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("22 booked, 18 empty");

        table.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {{"1C", "Laxmi Magar", "Hidden", "GT-2045"}, {"1D", "Dipak Karki", "Hidden", "GT-2044"}, {"5B", "Sita Gurung", "Hidden", "GT-2041"}}, new String[] {"Seat", "Passenger", "Phone", "Booking"}) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        messageScroll.setViewportView(table);
        spacer.setText(" ");

        confirm.setBackground(java.awt.Color.WHITE);
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setText("Close");
        confirm.setFocusPainted(false);
        confirm.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addComponent(accent, 0, 552, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, 0, 504, Short.MAX_VALUE)
                        .addComponent(subtitle, 0, 504, Short.MAX_VALUE)
                        .addComponent(messageScroll, 0, 504, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 346, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(confirm, 104, 146, Short.MAX_VALUE)))
                    .addGap(24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addComponent(accent, 5, 5, 5)
                    .addGap(20)
                    .addComponent(title, 30, 30, 30)
                    .addGap(3)
                    .addComponent(subtitle, 22, 22, 22)
                    .addGap(16)
                    .addComponent(messageScroll, 0, 220, Short.MAX_VALUE)
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(spacer, 1, 1, 1)
                        .addComponent(confirm, 40, 40, 40))
                    .addGap(24))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JScrollPane messageScroll;
    private javax.swing.JTable table;
    private javax.swing.JLabel spacer;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
