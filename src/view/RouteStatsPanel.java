package view;

public class RouteStatsPanel extends javax.swing.JPanel {
    public RouteStatsPanel() {
        initComponents();
    }

    void display(dao.RouteFareDao.Details route, dao.RouteFareDao.Fare selected) {
        distance.setText(route.km()+" km");
        duration.setText(route.minutes()/60+"h "+route.minutes()%60+"m");
        fare.setText(route.lowest().isPresent()?RoutePopup.money(route.lowest().getAsInt()):"—");
        select(selected);
    }

    void select(dao.RouteFareDao.Fare selected) {
        departure.setText(selected==null?"—":RoutePopup.TIME.format(selected.time()));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        distanceLabel = new javax.swing.JLabel();
        distanceLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        distanceLabel.setText("Distance");
        durationLabel = new javax.swing.JLabel();
        durationLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        durationLabel.setText("Duration");
        departureLabel = new javax.swing.JLabel();
        departureLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        departureLabel.setText("Departure");
        fareLabel = new javax.swing.JLabel();
        fareLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        fareLabel.setText("Fare from");
        distance = new javax.swing.JLabel();
        distance.setFont(new java.awt.Font("Segoe UI", 1, 16));
        distance.setText("200 km");
        duration = new javax.swing.JLabel();
        duration.setFont(new java.awt.Font("Segoe UI", 1, 16));
        duration.setText("6h 30m");
        departure = new javax.swing.JLabel();
        departure.setFont(new java.awt.Font("Segoe UI", 1, 16));
        departure.setText("6:30 AM");
        fare = new javax.swing.JLabel();
        fare.setFont(new java.awt.Font("Segoe UI", 1, 16));
        fare.setText("Rs 1,000");
        caption = new javax.swing.JLabel();
        caption.setFont(new java.awt.Font("Segoe UI", 1, 13));
        caption.setText("Fare by vehicle   ·   per seat");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup().addComponent(distanceLabel,0,110,32767).addComponent(durationLabel,0,110,32767).addComponent(departureLabel,0,110,32767).addComponent(fareLabel,0,110,32767))
            .addGroup(layout.createSequentialGroup().addComponent(distance,0,110,32767).addComponent(duration,0,110,32767).addComponent(departure,0,110,32767).addComponent(fare,0,110,32767))
            .addGroup(layout.createSequentialGroup().addComponent(caption,0,440,32767)));
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup().addComponent(distanceLabel,21,21,21).addComponent(durationLabel,21,21,21).addComponent(departureLabel,21,21,21).addComponent(fareLabel,21,21,21))
            .addGroup(layout.createParallelGroup().addComponent(distance,25,25,25).addComponent(duration,25,25,25).addComponent(departure,25,25,25).addComponent(fare,25,25,25))
            .addGroup(layout.createParallelGroup().addComponent(caption,30,30,30)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel distanceLabel;
    private javax.swing.JLabel durationLabel;
    private javax.swing.JLabel departureLabel;
    private javax.swing.JLabel fareLabel;
    private javax.swing.JLabel distance;
    private javax.swing.JLabel duration;
    private javax.swing.JLabel departure;
    private javax.swing.JLabel fare;
    private javax.swing.JLabel caption;
    // End of variables declaration//GEN-END:variables
}

