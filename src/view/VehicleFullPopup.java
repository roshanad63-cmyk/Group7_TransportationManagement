package view;

public class VehicleFullPopup extends javax.swing.JPanel {
    public VehicleFullPopup() { initComponents(); }

    RoutePopup.Controls controls() {
        return new RoutePopup.Controls(this, title, subtitle, close, action,
                null, null, null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Segoe UI", 1, 21));
        title.setText("Sedan Car is full");
        subtitle = new javax.swing.JLabel();
        subtitle.setForeground(new java.awt.Color(0x6b6b6b));
        subtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        subtitle.setText("No seats are left on this trip. Try another vehicle or time.");
        close = new javax.swing.JButton();
        close.setBackground(new java.awt.Color(0xffffff));
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setText("Close");
        action = new javax.swing.JButton();
        action.setBackground(new java.awt.Color(0xff8aaa));
        action.setFont(new java.awt.Font("Segoe UI", 1, 14));
        action.setText("Choose another");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(title, 0, 398, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(subtitle, 0, 398, 32767))
                .addGroup(layout.createSequentialGroup().addComponent(close, 0, 130, 32767).addGap(8).addComponent(action, 0, 260, 32767))
                )
                .addGap(24)
            ));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addGroup(layout.createParallelGroup().addComponent(title, 31, 31, 31))
                .addGroup(layout.createParallelGroup().addComponent(subtitle, 23, 23, 23))
                .addGap(14)
                .addGap(10)
                .addGroup(layout.createParallelGroup().addComponent(close, 40, 40, 40).addComponent(action, 40, 40, 40))
                .addGap(24)
            ));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JButton close;
    private javax.swing.JButton action;
    // End of variables declaration//GEN-END:variables
}
