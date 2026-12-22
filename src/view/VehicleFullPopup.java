package view;

public class VehicleFullPopup extends javax.swing.JPanel {
    public VehicleFullPopup() { initComponents(); }
    public RoutePopup.Controls controls() { return new RoutePopup.Controls(this,title,subtitle,preview,close,action); }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel("Sedan Car is full");
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        subtitle = new javax.swing.JLabel("No seats are left on this trip. Try another vehicle or time.");
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        preview = new javax.swing.JLabel("");
        preview.setFont(new java.awt.Font("Segoe UI", 0, 14));
        close = new javax.swing.JButton("Close");
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setBackground(java.awt.Color.WHITE);
        action = new javax.swing.JButton("Choose another");
        action.setFont(new java.awt.Font("Segoe UI", 1, 14));
        action.setBackground(new java.awt.Color(255,133,168));
        javax.swing.GroupLayout g = new javax.swing.GroupLayout(this);
        setLayout(g);
        g.setHorizontalGroup(g.createSequentialGroup().addGap(26).addGroup(g.createParallelGroup()
            .addComponent(title,0,398,32767).addComponent(subtitle,0,398,32767).addComponent(preview,0,398,32767)
            .addGroup(g.createSequentialGroup().addComponent(close,0,130,32767).addGap(10).addComponent(action,0,258,32767))).addGap(26));
        g.setVerticalGroup(g.createSequentialGroup().addGap(22).addComponent(title,30,30,30).addComponent(subtitle,24,24,24)
            .addGap(10).addComponent(preview,0,4,32767).addGap(12).addGroup(g.createParallelGroup().addComponent(close,40,40,40).addComponent(action,40,40,40)).addGap(24));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel preview;
    private javax.swing.JButton close;
    private javax.swing.JButton action;
    // End of variables declaration//GEN-END:variables
}
