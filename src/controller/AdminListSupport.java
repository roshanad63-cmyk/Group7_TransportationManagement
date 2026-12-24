package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Shared behaviour for the admin list pages: search + filter, paging, and the
 * Edit / Delete links in the last two table columns.
 */
public class AdminListSupport<T> {

    public static final int PAGE_SIZE = 8;

    private final JTable table;
    private final JTextField search;
    private final JLabel summary;
    private final JLabel pageLabel;
    private final JButton prev;
    private final JButton next;
    private final String[] columns;
    private final Function<T, Object[]> toRow;
    private final java.util.function.BiPredicate<T, String> matcher;
    private final JComboBox<String>[] combos;

    private List<T> all = new ArrayList<>();
    private final List<T> filtered = new ArrayList<>();
    private final List<T> pageItems = new ArrayList<>();
    private int page = 0;
    private boolean loading = false;

    @SafeVarargs
    public AdminListSupport(JTable table, JTextField search, JLabel summary, JLabel pageLabel, JButton prev,
            JButton next, String[] columns, Function<T, Object[]> toRow,
            java.util.function.BiPredicate<T, String> matcher, Consumer<T> onEdit, Consumer<T> onAction,
            JComboBox<String>... combos) {
        this.table = table;
        this.search = search;
        this.summary = summary;
        this.pageLabel = pageLabel;
        this.prev = prev;
        this.next = next;
        this.columns = columns;
        this.toRow = toRow;
        this.matcher = matcher;
        this.combos = combos;

        table.setRowHeight(30);
        table.setAutoCreateRowSorter(false);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refilter(); }
            @Override public void removeUpdate(DocumentEvent e) { refilter(); }
            @Override public void changedUpdate(DocumentEvent e) { refilter(); }
        });
        for (JComboBox<String> c : combos) c.addActionListener(e -> refilter());
        prev.addActionListener(e -> { if (page > 0) { page--; render(); } });
        next.addActionListener(e -> { if (page < pageCount() - 1) { page++; render(); } });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || row >= pageItems.size()) return;
                if (col == columns.length - 2 && onEdit != null) onEdit.accept(pageItems.get(row));
                else if (col == columns.length - 1 && onAction != null) onAction.accept(pageItems.get(row));
            }
        });
    }

    public void setItems(List<T> items) {
        all = items;
        page = 0;
        refilter();
    }

    /** Filter text from the search box, or "" . Combo selections are read by the matcher through selected(). */
    private void refilter() {
        if (loading) return;
        String q = search.getText().trim().toLowerCase();
        filtered.clear();
        for (T t : all) if (matcher.test(t, q)) filtered.add(t);
        page = 0;
        render();
    }

    /** Re-draw the current page (after data was changed in place). */
    public void render() {
        int pages = pageCount();
        if (page >= pages) page = pages - 1;
        if (page < 0) page = 0;
        int from = page * PAGE_SIZE;
        int to = Math.min(filtered.size(), from + PAGE_SIZE);
        pageItems.clear();
        DefaultTableModel m = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = from; i < to; i++) {
            pageItems.add(filtered.get(i));
            m.addRow(toRow.apply(filtered.get(i)));
        }
        table.setModel(m);
        summary.setText(filtered.isEmpty() ? "No results"
                : "Showing " + (from + 1) + "-" + to + " of " + filtered.size());
        pageLabel.setText("Page " + (page + 1) + " of " + pages);
        prev.setEnabled(page > 0);
        next.setEnabled(page < pages - 1);
    }

    private int pageCount() {
        return Math.max(1, (filtered.size() + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    public void resetFilters() {
        loading = true;
        search.setText("");
        for (JComboBox<String> c : combos) if (c.getItemCount() > 0) c.setSelectedIndex(0);
        loading = false;
    }

    public static String selected(JComboBox<String> c) {
        Object o = c.getSelectedItem();
        return o == null ? "" : o.toString();
    }

    public static String cap(String s) {
        return s == null || s.isEmpty() ? "" : s.substring(0, 1) + s.substring(1).toLowerCase();
    }
}
