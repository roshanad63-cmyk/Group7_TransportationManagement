package view;

public class VehicleFareRow extends javax.swing.JPanel {
    public VehicleFareRow() { initComponents(); }


    RoutePopup.FareFields fields() {
        return new RoutePopup.FareFields(vehicle, seats, price);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        vehicle = new javax.swing.JToggleButton();
        vehicle.setBackground(new java.awt.Color(0xffffff));
        vehicle.setFont(new java.awt.Font("Segoe UI", 1, 14));
        vehicle.setText("Tourist Bus");
        seats = new javax.swing.JLabel();
        seats.setForeground(new java.awt.Color(0x6b6b6b));
        seats.setFont(new java.awt.Font("Segoe UI", 0, 12));
        seats.setText("40 seats · 12 left");
        price = new javax.swing.JLabel();
        price.setFont(new java.awt.Font("Segoe UI", 1, 14));
        price.setText("Rs 1,000");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(vehicle, 0, 150, 32767).addGap(8).addComponent(seats, 0, 164, 32767).addGap(8).addComponent(price, 0, 110, 32767))
                )
            ));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup().addComponent(vehicle, 38, 38, 38).addComponent(seats, 38, 38, 38).addComponent(price, 38, 38, 38))
            ));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton vehicle;
    private javax.swing.JLabel seats;
    private javax.swing.JLabel price;
    // End of variables declaration//GEN-END:variables
}
