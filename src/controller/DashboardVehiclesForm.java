package controller;

import view.*;

public class DashboardVehiclesForm extends javax.swing.JPanel {
    public DashboardVehiclesForm() {
        initComponents();
    }

    public void open(java.awt.Window owner, java.util.List<String> rows, Runnable onAdd,
            java.util.function.IntConsumer onDelete) {
        var model = new javax.swing.DefaultListModel<String>();
        var indices = new java.util.ArrayList<Integer>();
        items.setModel(model);
        items.addListSelectionListener(e -> delete.setEnabled(items.getSelectedIndex() >= 0));
        delete.setEnabled(false);
        Runnable filter = () -> {
            String term = search.getText().strip().toLowerCase(java.util.Locale.ROOT);
            items.clearSelection();
            indices.clear();
            model.clear();
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).toLowerCase(java.util.Locale.ROOT).contains(term)) {
                    model.addElement(rows.get(i));
                    indices.add(i);
                }
            }
            subtitle.setText(indices.isEmpty() ? "No matching vehicles. Add a vehicle or change the search."
                    : "Search by name or plate. Select a vehicle to delete it.");
        };
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
        });
        filter.run();
        int action = DashboardDialog.open(owner, "Vehicles", this, cancel, addVehicle, delete);
        if (action == 1) onAdd.run();
        if (action == 2 && items.getSelectedIndex() >= 0) onDelete.accept(indices.get(items.getSelectedIndex()));
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardVehiclesForm::new);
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
        delete = new javax.swing.JButton();
        addVehicle = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Vehicles");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("Search by name or plate. Select a vehicle to delete it.");

        items.setForeground(new java.awt.Color(0x222222));
        items.setFont(new java.awt.Font("Arial", 0, 14));
        items.setFixedCellHeight(38);
        items.setSelectionMode(0);
        items.setSelectionBackground(new java.awt.Color(0xffe2eb));
        items.setSelectionForeground(new java.awt.Color(0x222222));
        items.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Tourist Bus    BA 2 KHA 4521    Bus    40 seats    Available", "Valley Shuttle    BA 1 PA 2038    Van    12 seats    Available", "City Express    BA 1 PA 2041    Bus    28 seats    Unavailable"}));

        itemsScroll.setViewportView(items);

        spacer.setText(" ");

        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setText("Cancel");
        cancel.setFocusPainted(false);
        cancel.setOpaque(true);

        delete.setBackground(new java.awt.Color(0xffedf1));
        delete.setForeground(new java.awt.Color(0xa31437));
        delete.setFont(new java.awt.Font("Arial", 1, 14));
        delete.setText("Delete vehicle");
        delete.setFocusPainted(false);
        delete.setOpaque(true);

        addVehicle.setBackground(new java.awt.Color(0xff85a9));
        addVehicle.setForeground(new java.awt.Color(0x222222));
        addVehicle.setFont(new java.awt.Font("Arial", 1, 14));
        addVehicle.setText("Add Vehicle");
        addVehicle.setFocusPainted(false);
        addVehicle.setOpaque(true);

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
                            .addComponent(spacer, 0, 268, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(cancel, 100, 100, 100)
                            .addGap(12)
                            .addComponent(delete, 146, 146, 146)
                            .addGap(12)
                            .addComponent(addVehicle, 146, 146, 146)))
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
                        .addComponent(delete, 40, 40, 40)
                        .addComponent(addVehicle, 40, 40, 40))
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
    private javax.swing.JButton delete;
    private javax.swing.JButton addVehicle;
    // End of variables declaration//GEN-END:variables
}
