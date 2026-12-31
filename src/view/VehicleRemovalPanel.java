package view;

public class VehicleRemovalPanel extends javax.swing.JPanel {
    public VehicleRemovalPanel() {
        initComponents();
    }

    VehicleRemovalPanel(Runnable onRemove) {
        this();
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xebdeda)));
        remove.addActionListener(e->onRemove.run());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xffffff));
        heading = new javax.swing.JLabel();
        heading.setFont(new java.awt.Font("Arial", 1, 17));
        heading.setText("Remove vehicle");
        heading.setForeground(new java.awt.Color(0x232323));
        warning = new javax.swing.JLabel();
        warning.setFont(new java.awt.Font("Arial", 0, 14));
        warning.setText("<html>Deleting a vehicle is permanent. Reassign any scheduled trips first.</html>");
        warning.setForeground(new java.awt.Color(0x696969));
        remove = new javax.swing.JButton();
        remove.setFont(new java.awt.Font("Arial", 1, 15));
        remove.setText("Delete vehicle");
        remove.setForeground(new java.awt.Color(0xc12026));
        remove.setBackground(new java.awt.Color(0xffffff));
        remove.setOpaque(true);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(16)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(heading,0,260,32767))
                .addGroup(layout.createSequentialGroup().addComponent(warning,0,260,32767))
                .addGroup(layout.createSequentialGroup().addComponent(remove,0,260,32767))).addGap(16));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(16)
            .addGroup(layout.createParallelGroup().addComponent(heading,36,36,36)).addGap(10)
            .addGroup(layout.createParallelGroup().addComponent(warning,68,68,68)).addGap(10)
            .addGroup(layout.createParallelGroup().addComponent(remove,40,40,40)).addGap(16));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel heading;
    private javax.swing.JLabel warning;
    private javax.swing.JButton remove;
    // End of variables declaration//GEN-END:variables
}
