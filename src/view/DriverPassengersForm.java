package view;

import dao.DashboardDao.Booking;
import dao.DashboardData.*;
import java.awt.*;
import javax.swing.*;

import javax.swing.table.DefaultTableModel;

/** Read-only dashboard pop-ups share the same typography, spacing and dismissal behavior. */
public class DriverPassengersForm extends JPanel {
    public DriverPassengersForm() {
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

    public void open(Window owner, int id, Manifest data) {
        var form = this;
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
            new DriverPassengerDetailsForm().open(View.owner(form), p, data.phonesVisible());
        };
        form.table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && form.table.rowAtPoint(e.getPoint()) >= 0) details.run();
            }
        });
        form.table.registerKeyboardAction(e -> details.run(), KeyStroke.getKeyStroke("ENTER"), WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        title.setText("Trip T-" + id + " passengers");
        subtitle.setText(n + " booked, " + (data.capacity()-n) + " empty" +
                (data.phonesVisible() ? "" : "  ·  Phones hidden until you accept"));
        DashboardDialog.open(owner,title.getText(),this,confirm);
    }

    private static String value(String text) { return text == null || text.isBlank() ? "—" : text; }

    public static void main(String[] args) {
        DashboardDialog.preview(DriverPassengersForm::new);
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
        subtitle.setText("22 booked, 18 empty  ·  Phones hidden until you accept");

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
