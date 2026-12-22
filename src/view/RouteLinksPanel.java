package view;

public class RouteLinksPanel extends javax.swing.JPanel {
    public RouteLinksPanel() {
        initComponents();
    }

    void bind(int count, Runnable showStops, Runnable showMap) {
        stops.setText(count+(count==1?" stop":" stops"));
        stops.addActionListener(e->showStops.run());
        map.addActionListener(e->showMap.run());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        stops = new javax.swing.JButton();
        stops.setFont(new java.awt.Font("Segoe UI", 0, 13));
        stops.setText("3 stops");
        map = new javax.swing.JButton();
        map.setFont(new java.awt.Font("Segoe UI", 0, 13));
        map.setText("View on map");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup().addComponent(stops,0,220,32767).addComponent(map,0,220,32767)));
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup().addComponent(stops,34,34,34).addComponent(map,34,34,34)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton stops;
    private javax.swing.JButton map;
    // End of variables declaration//GEN-END:variables
}

