package view;

public class VehicleFareRow extends javax.swing.JPanel {
    public VehicleFareRow() {
        initComponents();
    }

    javax.swing.JToggleButton bind(dao.RouteFareDao.Fare fare, boolean selected) {
        String type=fare.type().replace("&","&amp;").replace("<","&lt;");
        String summary=fare.total()+(fare.total()==1?" seat":" seats")+" · "+fare.left()+" left · "+RoutePopup.TIME.format(fare.time());
        vehicle.setText("<html><table cellspacing='0' cellpadding='0'><tr><td width='206'>"
            +"<b>"+type+"</b><br><font color='#555555' size='3'>"+summary+"</font>"
            +"</td><td align='right' width='85'><b>"+(fare.available()?RoutePopup.money(fare.price()):"Unavailable")
            +"</b></td></tr></table></html>");
        vehicle.setBackground(java.awt.Color.WHITE);
        vehicle.putClientProperty("FlatLaf.style","selectedBackground: #ffe4ea");
        vehicle.setSelected(selected && fare.available());
        vehicle.putClientProperty("fare",fare);
        return vehicle;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        vehicle = new javax.swing.JToggleButton();
        vehicle.setFont(new java.awt.Font("Segoe UI", 1, 14));
        vehicle.setText("<html><b>Tourist Bus</b>　　　 Rs 1,000<br>40 seats · 12 left · 6:30 AM</html>");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup().addComponent(vehicle,0,390,32767)));
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup().addComponent(vehicle,52,52,52)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton vehicle;
    // End of variables declaration//GEN-END:variables
}

