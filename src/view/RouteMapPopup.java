package view;

public class RouteMapPopup extends javax.swing.JPanel {
    public RouteMapPopup() { initComponents(); }
    public RoutePopup.Controls controls() { return new RoutePopup.Controls(this,title,subtitle,preview,close,null); }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel("Route map");
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        subtitle = new javax.swing.JLabel("Kathmandu → Pokhara · 5 stops");
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        preview = new javax.swing.JLabel("Kathmandu ● ─── ○ Mugling ─── ○ Damauli ─── ○ Dumre ─── ● Pokhara");
        preview.setFont(new java.awt.Font("Segoe UI", 0, 14));
        close = new javax.swing.JButton("Close");
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setBackground(java.awt.Color.WHITE);
        javax.swing.GroupLayout g = new javax.swing.GroupLayout(this);
        setLayout(g);
        g.setHorizontalGroup(g.createSequentialGroup().addGap(26).addGroup(g.createParallelGroup()
            .addComponent(title,0,596,32767).addComponent(subtitle,0,596,32767).addComponent(preview,0,596,32767)
            .addGroup(g.createSequentialGroup().addComponent(close,0,596,32767))).addGap(26));
        g.setVerticalGroup(g.createSequentialGroup().addGap(22).addComponent(title,30,30,30).addComponent(subtitle,24,24,24)
            .addGap(10).addComponent(preview,0,314,32767).addGap(12).addGroup(g.createParallelGroup().addComponent(close,40,40,40)).addGap(24));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel preview;
    private javax.swing.JButton close;
    // End of variables declaration//GEN-END:variables
}
