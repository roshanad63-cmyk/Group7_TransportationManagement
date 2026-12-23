package view;

public class RouteFarePopup extends javax.swing.JPanel {
    public RouteFarePopup() { initComponents(); }

    RoutePopup.Controls controls() {
        return new RoutePopup.Controls(this, title, subtitle, close, action,
                new RoutePopup.DetailFields(distance, duration, departure, fareFrom, stops, map, additionalFares,
                        java.util.List.of(new RoutePopup.FareFields(vehicle1, seats1, price1),
                                new RoutePopup.FareFields(vehicle2, seats2, price2),
                                new RoutePopup.FareFields(vehicle3, seats3, price3))), null, null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        title.setText("Kathmandu → Pokhara");
        subtitle = new javax.swing.JLabel();
        subtitle.setForeground(new java.awt.Color(0x6b6b6b));
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        subtitle.setText("Mugling · Damauli · Dumre · 3 stops");
        distanceLabel = new javax.swing.JLabel();
        distanceLabel.setForeground(new java.awt.Color(0x6b6b6b));
        distanceLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        distanceLabel.setText("Distance");
        durationLabel = new javax.swing.JLabel();
        durationLabel.setForeground(new java.awt.Color(0x6b6b6b));
        durationLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        durationLabel.setText("Duration");
        departureLabel = new javax.swing.JLabel();
        departureLabel.setForeground(new java.awt.Color(0x6b6b6b));
        departureLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        departureLabel.setText("Departure");
        fareFromLabel = new javax.swing.JLabel();
        fareFromLabel.setForeground(new java.awt.Color(0x6b6b6b));
        fareFromLabel.setFont(new java.awt.Font("Segoe UI", 0, 12));
        fareFromLabel.setText("Fare from");
        distance = new javax.swing.JLabel();
        distance.setFont(new java.awt.Font("Segoe UI", 1, 16));
        distance.setText("200 km");
        duration = new javax.swing.JLabel();
        duration.setFont(new java.awt.Font("Segoe UI", 1, 16));
        duration.setText("6h 30m");
        departure = new javax.swing.JLabel();
        departure.setFont(new java.awt.Font("Segoe UI", 1, 16));
        departure.setText("6:30 AM");
        fareFrom = new javax.swing.JLabel();
        fareFrom.setFont(new java.awt.Font("Segoe UI", 1, 16));
        fareFrom.setText("Rs 1,000");
        fareHeading = new javax.swing.JLabel();
        fareHeading.setFont(new java.awt.Font("Segoe UI", 1, 14));
        fareHeading.setText("Fare by vehicle");
        vehicle1 = new javax.swing.JToggleButton();
        vehicle1.setBackground(new java.awt.Color(0xffffff));
        vehicle1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        vehicle1.setText("Tourist Bus");
        seats1 = new javax.swing.JLabel();
        seats1.setForeground(new java.awt.Color(0x6b6b6b));
        seats1.setFont(new java.awt.Font("Segoe UI", 0, 12));
        seats1.setText("40 seats · 12 left");
        price1 = new javax.swing.JLabel();
        price1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        price1.setText("Rs 1,000");
        vehicle2 = new javax.swing.JToggleButton();
        vehicle2.setBackground(new java.awt.Color(0xffffff));
        vehicle2.setFont(new java.awt.Font("Segoe UI", 1, 14));
        vehicle2.setText("Microbus");
        seats2 = new javax.swing.JLabel();
        seats2.setForeground(new java.awt.Color(0x6b6b6b));
        seats2.setFont(new java.awt.Font("Segoe UI", 0, 12));
        seats2.setText("14 seats · 5 left");
        price2 = new javax.swing.JLabel();
        price2.setFont(new java.awt.Font("Segoe UI", 1, 14));
        price2.setText("Rs 1,400");
        vehicle3 = new javax.swing.JToggleButton();
        vehicle3.setBackground(new java.awt.Color(0xffffff));
        vehicle3.setFont(new java.awt.Font("Segoe UI", 1, 14));
        vehicle3.setText("Sedan Car");
        seats3 = new javax.swing.JLabel();
        seats3.setForeground(new java.awt.Color(0x6b6b6b));
        seats3.setFont(new java.awt.Font("Segoe UI", 0, 12));
        seats3.setText("4 seats · none left");
        price3 = new javax.swing.JLabel();
        price3.setFont(new java.awt.Font("Segoe UI", 1, 14));
        price3.setText("Unavailable");
        additionalFares = new javax.swing.JPanel();
        additionalFares.setLayout(new java.awt.GridLayout(0, 1));
        additionalFares.setOpaque(false);
        fareNote = new javax.swing.JLabel();
        fareNote.setForeground(new java.awt.Color(0x6b6b6b));
        fareNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        fareNote.setText("Fares are per seat.");
        stops = new javax.swing.JButton();
        stops.setBackground(new java.awt.Color(0xffffff));
        stops.setFont(new java.awt.Font("Segoe UI", 1, 14));
        stops.setText("3 stops");
        map = new javax.swing.JButton();
        map.setBackground(new java.awt.Color(0xffffff));
        map.setFont(new java.awt.Font("Segoe UI", 1, 14));
        map.setText("View on map");
        close = new javax.swing.JButton();
        close.setBackground(new java.awt.Color(0xffffff));
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setText("Close");
        action = new javax.swing.JButton();
        action.setBackground(new java.awt.Color(0xff8aaa));
        action.setFont(new java.awt.Font("Segoe UI", 1, 14));
        action.setText("Select seats");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(title, 0, 440, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(subtitle, 0, 440, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(distanceLabel, 0, 104, 32767).addGap(8).addComponent(durationLabel, 0, 104, 32767).addGap(8).addComponent(departureLabel, 0, 104, 32767).addGap(8).addComponent(fareFromLabel, 0, 104, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(distance, 0, 104, 32767).addGap(8).addComponent(duration, 0, 104, 32767).addGap(8).addComponent(departure, 0, 104, 32767).addGap(8).addComponent(fareFrom, 0, 104, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(fareHeading, 0, 440, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(vehicle1, 0, 150, 32767).addGap(8).addComponent(seats1, 0, 164, 32767).addGap(8).addComponent(price1, 0, 110, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(vehicle2, 0, 150, 32767).addGap(8).addComponent(seats2, 0, 164, 32767).addGap(8).addComponent(price2, 0, 110, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(vehicle3, 0, 150, 32767).addGap(8).addComponent(seats3, 0, 164, 32767).addGap(8).addComponent(price3, 0, 110, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(additionalFares, 0, 440, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(fareNote, 0, 440, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(stops, 0, 216, 32767).addGap(8).addComponent(map, 0, 216, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(close, 0, 130, 32767).addGap(8).addComponent(action, 0, 302, 32767))
                )
                .addGap(24)
            ));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup().addComponent(title, 31, 31, 31))
                .addGroup(layout.createParallelGroup().addComponent(subtitle, 23, 23, 23))
                .addGap(14)
                .addGroup(layout.createParallelGroup().addComponent(distanceLabel, 19, 19, 19).addComponent(durationLabel, 19, 19, 19).addComponent(departureLabel, 19, 19, 19).addComponent(fareFromLabel, 19, 19, 19))
                .addGroup(layout.createParallelGroup().addComponent(distance, 26, 26, 26).addComponent(duration, 26, 26, 26).addComponent(departure, 26, 26, 26).addComponent(fareFrom, 26, 26, 26))
                .addGap(12)
                .addGroup(layout.createParallelGroup().addComponent(fareHeading, 23, 23, 23))
                .addGap(6)
                .addGroup(layout.createParallelGroup().addComponent(vehicle1, 38, 38, 38).addComponent(seats1, 38, 38, 38).addComponent(price1, 38, 38, 38))
                .addGap(7)
                .addGroup(layout.createParallelGroup().addComponent(vehicle2, 38, 38, 38).addComponent(seats2, 38, 38, 38).addComponent(price2, 38, 38, 38))
                .addGap(7)
                .addGroup(layout.createParallelGroup().addComponent(vehicle3, 38, 38, 38).addComponent(seats3, 38, 38, 38).addComponent(price3, 38, 38, 38))
                .addGroup(layout.createParallelGroup().addComponent(additionalFares, -2, -1, -2))
                .addGap(8)
                .addGroup(layout.createParallelGroup().addComponent(fareNote, 20, 20, 20))
                .addGap(8)
                .addGroup(layout.createParallelGroup().addComponent(stops, 33, 33, 33).addComponent(map, 33, 33, 33))
                .addGap(14)
                .addGroup(layout.createParallelGroup().addComponent(close, 40, 40, 40).addComponent(action, 40, 40, 40))
                .addGap(24)
            ));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel distanceLabel;
    private javax.swing.JLabel durationLabel;
    private javax.swing.JLabel departureLabel;
    private javax.swing.JLabel fareFromLabel;
    private javax.swing.JLabel distance;
    private javax.swing.JLabel duration;
    private javax.swing.JLabel departure;
    private javax.swing.JLabel fareFrom;
    private javax.swing.JLabel fareHeading;
    private javax.swing.JToggleButton vehicle1;
    private javax.swing.JLabel seats1;
    private javax.swing.JLabel price1;
    private javax.swing.JToggleButton vehicle2;
    private javax.swing.JLabel seats2;
    private javax.swing.JLabel price2;
    private javax.swing.JToggleButton vehicle3;
    private javax.swing.JLabel seats3;
    private javax.swing.JLabel price3;
    private javax.swing.JPanel additionalFares;
    private javax.swing.JLabel fareNote;
    private javax.swing.JButton stops;
    private javax.swing.JButton map;
    private javax.swing.JButton close;
    private javax.swing.JButton action;
    // End of variables declaration//GEN-END:variables
}
