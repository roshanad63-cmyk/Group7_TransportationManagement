package controller;

import view.*;

public class DashboardSelectionForm extends javax.swing.JPanel {
    public DashboardSelectionForm() {
        initComponents();
    }

    public static <T> T choose(java.awt.Window owner, String heading, java.util.List<T> choices) {
        if (choices.isEmpty()) return null;
        var form = new DashboardSelectionForm();
        form.title.setText(heading);
        form.title.setToolTipText(heading);
        form.subtitle.setText("Search or select an item to continue.");
        var model = new javax.swing.DefaultListModel<String>();
        var filtered = new java.util.ArrayList<T>();
        form.items.setModel(model);
        Runnable filter = () -> {
            String term = form.search.getText().strip().toLowerCase(java.util.Locale.ROOT);
            model.clear();
            filtered.clear();
            for (var item : choices) {
                if (item.toString().toLowerCase(java.util.Locale.ROOT).contains(term)) {
                    model.addElement(item.toString());
                    filtered.add(item);
                }
            }
            form.confirm.setEnabled(!filtered.isEmpty());
            if (!filtered.isEmpty()) form.items.setSelectedIndex(0);
            form.subtitle.setText(filtered.isEmpty() ? "No matching items." : "Search or select an item to continue.");
        };
        form.search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
        });
        filter.run();
        int result = DashboardDialog.open(owner, heading, form, form.confirm, form.cancel);
        int index = form.items.getSelectedIndex();
        return result == 0 && index >= 0 ? filtered.get(index) : null;
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardSelectionForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        itemsScroll = new javax.swing.JScrollPane();
        search = new javax.swing.JTextField();
        items = new javax.swing.JList<String>();
        spacer = new javax.swing.JLabel();
        cancel = new javax.swing.JButton();
        confirm = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Upcoming trips");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("Select a trip to see its details.");

        items.setForeground(new java.awt.Color(0x222222));
        items.setFont(new java.awt.Font("Arial", 0, 14));
        items.setFixedCellHeight(38);
        items.setSelectionMode(0);
        items.setSelectionBackground(new java.awt.Color(0xffe2eb));
        items.setSelectionForeground(new java.awt.Color(0x222222));
        items.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"T-310    Kathmandu → Pokhara    3 Nov, 6:30 AM", "T-311    Kathmandu → Chitwan    4 Nov, 7:00 AM", "T-312    Pokhara → Butwal    5 Nov, 8:00 AM"}));

        itemsScroll.setViewportView(items);

        spacer.setText(" ");

        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setText("Cancel");
        cancel.setFocusPainted(false);
        cancel.setOpaque(true);

        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setText("Continue");
        confirm.setFocusPainted(false);
        confirm.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addComponent(accent, 0, 744, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, 0, 696, Short.MAX_VALUE)
                        .addComponent(subtitle, 0, 696, Short.MAX_VALUE)
                        .addComponent(search, 0, 696, Short.MAX_VALUE)
                        .addComponent(itemsScroll, 0, 696, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 426, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(cancel, 100, 100, 100)
                            .addGap(12)
                            .addComponent(confirm, 146, 146, 146)))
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
                    .addGap(10)
                    .addComponent(search, 36, 36, 36)
                    .addGap(18)
                    .addComponent(itemsScroll, 0, 218, Short.MAX_VALUE)
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(spacer, 1, 1, 1)
                        .addComponent(cancel, 40, 40, 40)
                        .addComponent(confirm, 40, 40, 40))
                    .addGap(24))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JTextField search;
    private javax.swing.JScrollPane itemsScroll;
    private javax.swing.JList<String> items;
    private javax.swing.JLabel spacer;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
