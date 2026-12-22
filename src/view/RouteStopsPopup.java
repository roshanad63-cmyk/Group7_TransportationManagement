package view;

public class RouteStopsPopup extends javax.swing.JPanel {
    public RouteStopsPopup() { initComponents(); }
    public RoutePopup.Controls controls() { return new RoutePopup.Controls(this,title,subtitle,preview,close,null); }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel("Stops");
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        subtitle = new javax.swing.JLabel("Kathmandu → Pokhara · 200 km · 6h 30m");
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        preview = new javax.swing.JLabel("<html>6:30 AM　　 ●　 Kathmandu (Kalanki)<br>　　　　　　　　 Boarding point<br><br>9:00 AM　　 ○　 Mugling<br>　　　　　　　　 15 min break<br><br>10:15 AM　　○　 Damauli<br><br>11:00 AM　　○　 Dumre<br><br>1:00 PM　　 ●　 Pokhara (Prithvi Chowk)</html>");
        preview.setFont(new java.awt.Font("Segoe UI", 0, 14));
        close = new javax.swing.JButton("Close");
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setBackground(java.awt.Color.WHITE);
        javax.swing.GroupLayout g = new javax.swing.GroupLayout(this);
        setLayout(g);
        g.setHorizontalGroup(g.createSequentialGroup().addGap(26).addGroup(g.createParallelGroup()
            .addComponent(title,0,390,32767).addComponent(subtitle,0,390,32767).addComponent(preview,0,390,32767)
            .addGroup(g.createSequentialGroup().addComponent(close,0,390,32767))).addGap(26));
        g.setVerticalGroup(g.createSequentialGroup().addGap(22).addComponent(title,30,30,30).addComponent(subtitle,24,24,24)
            .addGap(10).addComponent(preview,0,266,32767).addGap(12).addGroup(g.createParallelGroup().addComponent(close,40,40,40)).addGap(24));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel preview;
    private javax.swing.JButton close;
    // End of variables declaration//GEN-END:variables
}
