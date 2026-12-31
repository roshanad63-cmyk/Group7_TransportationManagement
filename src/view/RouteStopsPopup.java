package view;

public class RouteStopsPopup extends javax.swing.JPanel {
    public RouteStopsPopup() { initComponents(); }

    RoutePopup.Controls controls() {
        return new RoutePopup.Controls(this, title, subtitle, close, null,
                null, new RoutePopup.StopList(additionalStops, java.util.List.of(
                        new RoutePopup.StopFields(time1, marker1, station1, line1, note1),
                        new RoutePopup.StopFields(time2, marker2, station2, line2, note2),
                        new RoutePopup.StopFields(time3, marker3, station3, line3, note3),
                        new RoutePopup.StopFields(time4, marker4, station4, line4, note4),
                        new RoutePopup.StopFields(time5, marker5, station5, line5, note5))), null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        title.setText("Stops");
        subtitle = new javax.swing.JLabel();
        subtitle.setForeground(new java.awt.Color(0x6b6b6b));
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        subtitle.setText("Kathmandu → Pokhara · 200 km · 6h 30m");
        time1 = new javax.swing.JLabel();
        time1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        time1.setText("6:30 AM");
        marker1 = new javax.swing.JLabel();
        marker1.setForeground(new java.awt.Color(0xff8aaa));
        marker1.setFont(new java.awt.Font("Segoe UI", 1, 17));
        marker1.setText("●");
        station1 = new javax.swing.JLabel();
        station1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        station1.setText("Kathmandu (Kalanki)");
        line1 = new javax.swing.JLabel();
        line1.setForeground(new java.awt.Color(0xff8aaa));
        line1.setFont(new java.awt.Font("Segoe UI", 0, 13));
        line1.setText("                        │");
        note1 = new javax.swing.JLabel();
        note1.setForeground(new java.awt.Color(0x6b6b6b));
        note1.setFont(new java.awt.Font("Segoe UI", 0, 12));
        note1.setText("Boarding point");
        time2 = new javax.swing.JLabel();
        time2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        time2.setText("9:00 AM");
        marker2 = new javax.swing.JLabel();
        marker2.setForeground(new java.awt.Color(0xff8aaa));
        marker2.setFont(new java.awt.Font("Segoe UI", 1, 17));
        marker2.setText("○");
        station2 = new javax.swing.JLabel();
        station2.setFont(new java.awt.Font("Segoe UI", 0, 14));
        station2.setText("Mugling");
        line2 = new javax.swing.JLabel();
        line2.setForeground(new java.awt.Color(0xff8aaa));
        line2.setFont(new java.awt.Font("Segoe UI", 0, 13));
        line2.setText("                        │");
        note2 = new javax.swing.JLabel();
        note2.setForeground(new java.awt.Color(0x6b6b6b));
        note2.setFont(new java.awt.Font("Segoe UI", 0, 12));
        note2.setText("15 min break");
        time3 = new javax.swing.JLabel();
        time3.setFont(new java.awt.Font("Segoe UI", 1, 13));
        time3.setText("10:15 AM");
        marker3 = new javax.swing.JLabel();
        marker3.setForeground(new java.awt.Color(0xff8aaa));
        marker3.setFont(new java.awt.Font("Segoe UI", 1, 17));
        marker3.setText("○");
        station3 = new javax.swing.JLabel();
        station3.setFont(new java.awt.Font("Segoe UI", 0, 14));
        station3.setText("Damauli");
        line3 = new javax.swing.JLabel();
        line3.setForeground(new java.awt.Color(0xff8aaa));
        line3.setFont(new java.awt.Font("Segoe UI", 0, 13));
        line3.setText("                        │");
        note3 = new javax.swing.JLabel();
        note3.setForeground(new java.awt.Color(0x6b6b6b));
        note3.setFont(new java.awt.Font("Segoe UI", 0, 12));
        note3.setText("");
        time4 = new javax.swing.JLabel();
        time4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        time4.setText("11:00 AM");
        marker4 = new javax.swing.JLabel();
        marker4.setForeground(new java.awt.Color(0xff8aaa));
        marker4.setFont(new java.awt.Font("Segoe UI", 1, 17));
        marker4.setText("○");
        station4 = new javax.swing.JLabel();
        station4.setFont(new java.awt.Font("Segoe UI", 0, 14));
        station4.setText("Dumre");
        line4 = new javax.swing.JLabel();
        line4.setForeground(new java.awt.Color(0xff8aaa));
        line4.setFont(new java.awt.Font("Segoe UI", 0, 13));
        line4.setText("                        │");
        note4 = new javax.swing.JLabel();
        note4.setForeground(new java.awt.Color(0x6b6b6b));
        note4.setFont(new java.awt.Font("Segoe UI", 0, 12));
        note4.setText("");
        time5 = new javax.swing.JLabel();
        time5.setFont(new java.awt.Font("Segoe UI", 1, 13));
        time5.setText("1:00 PM");
        marker5 = new javax.swing.JLabel();
        marker5.setForeground(new java.awt.Color(0xff8aaa));
        marker5.setFont(new java.awt.Font("Segoe UI", 1, 17));
        marker5.setText("●");
        station5 = new javax.swing.JLabel();
        station5.setFont(new java.awt.Font("Segoe UI", 1, 14));
        station5.setText("Pokhara (Prithvi Chowk)");
        line5 = new javax.swing.JLabel();
        line5.setForeground(new java.awt.Color(0xff8aaa));
        line5.setFont(new java.awt.Font("Segoe UI", 0, 13));
        line5.setText("                        ");
        note5 = new javax.swing.JLabel();
        note5.setForeground(new java.awt.Color(0x6b6b6b));
        note5.setFont(new java.awt.Font("Segoe UI", 0, 12));
        note5.setText("Final stop");
        additionalStops = new javax.swing.JPanel();
        additionalStops.setLayout(new java.awt.GridLayout(0, 1));
        additionalStops.setOpaque(false);
        close = new javax.swing.JButton();
        close.setBackground(new java.awt.Color(0xffffff));
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setText("Close");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(title, 0, 390, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(subtitle, 0, 390, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(time1, 0, 84, 32767).addGap(8).addComponent(marker1, 0, 22, 32767).addGap(8).addComponent(station1, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(line1, 0, 114, 32767).addGap(8).addComponent(note1, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(time2, 0, 84, 32767).addGap(8).addComponent(marker2, 0, 22, 32767).addGap(8).addComponent(station2, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(line2, 0, 114, 32767).addGap(8).addComponent(note2, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(time3, 0, 84, 32767).addGap(8).addComponent(marker3, 0, 22, 32767).addGap(8).addComponent(station3, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(line3, 0, 114, 32767).addGap(8).addComponent(note3, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(time4, 0, 84, 32767).addGap(8).addComponent(marker4, 0, 22, 32767).addGap(8).addComponent(station4, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(line4, 0, 114, 32767).addGap(8).addComponent(note4, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(time5, 0, 84, 32767).addGap(8).addComponent(marker5, 0, 22, 32767).addGap(8).addComponent(station5, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(line5, 0, 114, 32767).addGap(8).addComponent(note5, 0, 268, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(additionalStops, 0, 390, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(close, 0, 390, 32767))
                )
                .addGap(24)
            ));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup().addComponent(title, 31, 31, 31))
                .addGroup(layout.createParallelGroup().addComponent(subtitle, 23, 23, 23))
                .addGap(14)
                .addGroup(layout.createParallelGroup().addComponent(time1, 23, 23, 23).addComponent(marker1, 23, 23, 23).addComponent(station1, 23, 23, 23))
                .addGroup(layout.createParallelGroup().addComponent(line1, 19, 19, 19).addComponent(note1, 19, 19, 19))
                .addGap(6)
                .addGroup(layout.createParallelGroup().addComponent(time2, 23, 23, 23).addComponent(marker2, 23, 23, 23).addComponent(station2, 23, 23, 23))
                .addGroup(layout.createParallelGroup().addComponent(line2, 19, 19, 19).addComponent(note2, 19, 19, 19))
                .addGap(6)
                .addGroup(layout.createParallelGroup().addComponent(time3, 23, 23, 23).addComponent(marker3, 23, 23, 23).addComponent(station3, 23, 23, 23))
                .addGroup(layout.createParallelGroup().addComponent(line3, 19, 19, 19).addComponent(note3, 19, 19, 19))
                .addGap(6)
                .addGroup(layout.createParallelGroup().addComponent(time4, 23, 23, 23).addComponent(marker4, 23, 23, 23).addComponent(station4, 23, 23, 23))
                .addGroup(layout.createParallelGroup().addComponent(line4, 19, 19, 19).addComponent(note4, 19, 19, 19))
                .addGap(6)
                .addGroup(layout.createParallelGroup().addComponent(time5, 23, 23, 23).addComponent(marker5, 23, 23, 23).addComponent(station5, 23, 23, 23))
                .addGroup(layout.createParallelGroup().addComponent(line5, 19, 19, 19).addComponent(note5, 19, 19, 19))
                .addGap(6)
                .addGroup(layout.createParallelGroup().addComponent(additionalStops, -2, -1, -2))
                .addGap(8)
                .addGroup(layout.createParallelGroup().addComponent(close, 40, 40, 40))
                .addGap(24)
            ));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel time1;
    private javax.swing.JLabel marker1;
    private javax.swing.JLabel station1;
    private javax.swing.JLabel line1;
    private javax.swing.JLabel note1;
    private javax.swing.JLabel time2;
    private javax.swing.JLabel marker2;
    private javax.swing.JLabel station2;
    private javax.swing.JLabel line2;
    private javax.swing.JLabel note2;
    private javax.swing.JLabel time3;
    private javax.swing.JLabel marker3;
    private javax.swing.JLabel station3;
    private javax.swing.JLabel line3;
    private javax.swing.JLabel note3;
    private javax.swing.JLabel time4;
    private javax.swing.JLabel marker4;
    private javax.swing.JLabel station4;
    private javax.swing.JLabel line4;
    private javax.swing.JLabel note4;
    private javax.swing.JLabel time5;
    private javax.swing.JLabel marker5;
    private javax.swing.JLabel station5;
    private javax.swing.JLabel line5;
    private javax.swing.JLabel note5;
    private javax.swing.JPanel additionalStops;
    private javax.swing.JButton close;
    // End of variables declaration//GEN-END:variables
}
