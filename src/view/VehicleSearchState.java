package view;

public class VehicleSearchState extends javax.swing.JPanel {
    public VehicleSearchState() {
        initComponents();
    }

    void onClear(Runnable task) { clear.addActionListener(e->task.run()); }

    void display(String title, String detail, boolean showClear) {
        heading.setText(title);
        hint.setText(detail);
        clear.setVisible(showClear);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xffffff));
        heading = new javax.swing.JLabel();
        heading.setFont(new java.awt.Font("Arial", 1, 17));
        heading.setText("No matching vehicles");
        heading.setForeground(new java.awt.Color(0x232323));
        heading.setHorizontalAlignment(0);
        hint = new javax.swing.JLabel();
        hint.setFont(new java.awt.Font("Arial", 0, 13));
        hint.setText("Try another name or plate.");
        hint.setForeground(new java.awt.Color(0x696969));
        hint.setHorizontalAlignment(0);
        clear = new javax.swing.JButton();
        clear.setFont(new java.awt.Font("Arial", 1, 14));
        clear.setText("Clear search and filters");
        clear.setForeground(new java.awt.Color(0x232323));
        clear.setBackground(new java.awt.Color(0xff85a9));
        clear.setOpaque(true);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(heading,0,292,32767))
                .addGroup(layout.createSequentialGroup().addComponent(hint,0,292,32767))
                .addGroup(layout.createSequentialGroup().addComponent(clear,0,292,32767))).addGap(12));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup().addComponent(heading,26,26,26)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(hint,24,24,24)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(clear,36,36,36)).addGap(12));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel heading;
    private javax.swing.JLabel hint;
    private javax.swing.JButton clear;
    // End of variables declaration//GEN-END:variables
}
