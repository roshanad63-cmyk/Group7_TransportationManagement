package view;

public class RouteMapPopup extends javax.swing.JPanel {
    public RouteMapPopup() { initComponents(); }

    RoutePopup.Controls controls() {
        return new RoutePopup.Controls(this, title, subtitle, close, null,
                null, null, routeMap);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        title.setText("Route map");
        subtitle = new javax.swing.JLabel();
        subtitle.setForeground(new java.awt.Color(0x6b6b6b));
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        subtitle.setText("Kathmandu → Pokhara · 5 stops");
        routeMap = new view.RouteDrawing();
        close = new javax.swing.JButton();
        close.setBackground(new java.awt.Color(0xffffff));
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setText("Close");
        hint = new javax.swing.JLabel();
        hint.setForeground(new java.awt.Color(0x6b6b6b));
        hint.setFont(new java.awt.Font("Segoe UI", 0, 12));
        hint.setText("Map is a guide. Stop times may change.");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(title, 0, 596, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(subtitle, 0, 596, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(routeMap, 0, 596, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(close, 0, 128, 32767).addGap(8).addComponent(hint, 0, 460, 32767))
                )
                .addGap(24)
            ));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup().addComponent(title, 31, 31, 31))
                .addGroup(layout.createParallelGroup().addComponent(subtitle, 23, 23, 23))
                .addGap(14)
                .addGroup(layout.createParallelGroup().addComponent(routeMap, 300, 300, 300))
                .addGap(15)
                .addGroup(layout.createParallelGroup().addComponent(close, 40, 40, 40).addComponent(hint, 40, 40, 40))
                .addGap(24)
            ));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private view.RouteDrawing routeMap;
    private javax.swing.JButton close;
    private javax.swing.JLabel hint;
    // End of variables declaration//GEN-END:variables
}
