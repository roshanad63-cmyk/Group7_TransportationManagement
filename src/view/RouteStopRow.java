package view;

public class RouteStopRow extends javax.swing.JPanel {
    public RouteStopRow() { initComponents(); }


    RoutePopup.StopFields fields() {
        return new RoutePopup.StopFields(time, marker, station, line, note);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        time = new javax.swing.JLabel();
        time.setFont(new java.awt.Font("Segoe UI", 1, 13));
        time.setText("9:00 AM");
        marker = new javax.swing.JLabel();
        marker.setForeground(new java.awt.Color(0xff8aaa));
        marker.setFont(new java.awt.Font("Segoe UI", 1, 17));
        marker.setText("○");
        station = new javax.swing.JLabel();
        station.setFont(new java.awt.Font("Segoe UI", 0, 14));
        station.setText("Mugling");
        line = new javax.swing.JLabel();
        line.setForeground(new java.awt.Color(0xff8aaa));
        line.setFont(new java.awt.Font("Segoe UI", 0, 13));
        line.setText("                        │");
        note = new javax.swing.JLabel();
        note.setForeground(new java.awt.Color(0x6b6b6b));
        note.setFont(new java.awt.Font("Segoe UI", 0, 12));
        note.setText("15 min break");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(time, 0, 84, 32767).addGap(8).addComponent(marker, 0, 22, 32767).addGap(8).addComponent(station, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(line, 0, 114, 32767).addGap(8).addComponent(note, 0, 268, 32767))
                )
            ));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup().addComponent(time, 23, 23, 23).addComponent(marker, 23, 23, 23).addComponent(station, 23, 23, 23))
                .addGroup(layout.createParallelGroup().addComponent(line, 19, 19, 19).addComponent(note, 19, 19, 19))
            ));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel time;
    private javax.swing.JLabel marker;
    private javax.swing.JLabel station;
    private javax.swing.JLabel line;
    private javax.swing.JLabel note;
    // End of variables declaration//GEN-END:variables
}
