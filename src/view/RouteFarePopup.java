package view;

public class RouteFarePopup extends javax.swing.JPanel {
    public RouteFarePopup() { initComponents(); }
    public RoutePopup.Controls controls() { return new RoutePopup.Controls(this,title,subtitle,preview,close,action); }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel("Kathmandu → Pokhara");
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        subtitle = new javax.swing.JLabel("Mugling · Damauli · Dumre · 3 stops");
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        preview = new javax.swing.JLabel("<html>Distance　　 Duration　　 Departure　　 Fare from<br><b>200 km　　 6h 30m　　　 6:30 AM　　 Rs 1,000</b><br><br><b>Fare by vehicle</b><br><br>Tourist Bus　　　 12 left　　　 Rs 1,000<br><br>Microbus　　　　 5 left　　　 Rs 1,400<br><br>Sedan Car　　　 Unavailable<br><br>Fares are per seat.</html>");
        preview.setFont(new java.awt.Font("Segoe UI", 0, 14));
        close = new javax.swing.JButton("Close");
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setBackground(java.awt.Color.WHITE);
        action = new javax.swing.JButton("Select seats");
        action.setFont(new java.awt.Font("Segoe UI", 1, 14));
        action.setBackground(new java.awt.Color(255,133,168));
        javax.swing.GroupLayout g = new javax.swing.GroupLayout(this);
        setLayout(g);
        g.setHorizontalGroup(g.createSequentialGroup().addGap(26).addGroup(g.createParallelGroup()
            .addComponent(title,0,440,32767).addComponent(subtitle,0,440,32767).addComponent(preview,0,440,32767)
            .addGroup(g.createSequentialGroup().addComponent(close,0,130,32767).addGap(10).addComponent(action,0,300,32767))).addGap(26));
        g.setVerticalGroup(g.createSequentialGroup().addGap(22).addComponent(title,30,30,30).addComponent(subtitle,24,24,24)
            .addGap(10).addComponent(preview,0,300,32767).addGap(12).addGroup(g.createParallelGroup().addComponent(close,40,40,40).addComponent(action,40,40,40)).addGap(24));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel preview;
    private javax.swing.JButton close;
    private javax.swing.JButton action;
    // End of variables declaration//GEN-END:variables
}
