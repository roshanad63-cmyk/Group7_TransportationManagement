package view;

import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

/** Formats dashboard tables. */
final class DashboardTable {
    private DashboardTable() {}

    static void upcoming(JTable table) {
        style(table);
        table.setRowHeight(40);
        table.getColumnModel().getColumn(3).setCellRenderer(table.getDefaultRenderer(Object.class));
        var action = table.getColumnModel().getColumn(4);
        action.setPreferredWidth(156);
        action.setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t,v,s,false,r,c);
                setForeground(new Color(0xd71447));
                setText("".equals(v) ? "" : "<html><u>View passengers</u></html>");
                return this;
            }
        });
    }

    static void style(JTable table) {
        boolean trips = table.getColumnCount() == 6;
        table.setDefaultEditor(Object.class, null);
        table.setPreferredSize(null);
        table.setRowHeight(trips ? 43 : 48);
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
        int[] widths = trips ? new int[]{86, 220, 182, 184, 135, 84} : new int[]{125, 184, 175, 142};
        for (int i=0; i<widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t,value,selected,false,row,column);
                setBorder(BorderFactory.createEmptyBorder(0,12,0,4));
                setToolTipText(value == null ? null : value.toString());
                setFont(column == 0 ? t.getFont().deriveFont(Font.BOLD) : t.getFont());
                if (trips && column == 5 && value != null) setText("<html><font color='#d71447'><u>View</u></font></html>");
                return this;
            }
        });
        table.getColumnModel().getColumn(trips ? 4 : 3).setCellRenderer(new Status());
    }

    private static class Status extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JLabel badge = new JLabel();
        Status() {
            super(new FlowLayout(FlowLayout.LEFT, 10, 10));
            setOpaque(false);
            badge.setFont(new Font("Arial",Font.BOLD,12));
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(4,9,4,9));
            add(badge);
        }

        @Override public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int col) {
            setOpaque(selected);
            setBackground(table.getSelectionBackground());
            String status = value == null ? "" : value.toString().toUpperCase(Locale.ROOT);
            badge.setVisible(!status.isEmpty());
            if (status.isEmpty()) return this;
            badge.setText(status.charAt(0) + status.substring(1).toLowerCase(Locale.ROOT));
            int[] palette = switch(status) {
                case "CONFIRMED","ACCEPTED" -> new int[]{0xdff4e5,0x16843c};
                case "PENDING" -> new int[]{0xffefcd,0x935800};
                case "REJECTED","CANCELLED" -> new int[]{0xffdfe5,0xa31437};
                default -> new int[]{0xeeeaea,0x514443};
            };
            badge.setBackground(new Color(palette[0]));
            badge.setForeground(new Color(palette[1]));
            return this;
        }
    }
}
