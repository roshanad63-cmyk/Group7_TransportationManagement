package view;

public class PassengersEmptyPanel extends javax.swing.JPanel {
    public PassengersEmptyPanel() {
        initComponents();
    }



    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xffffff));
        message = new javax.swing.JLabel();
        message.setFont(new java.awt.Font("Arial", 1, 14));
        message.setText("No passengers have booked this trip.");
        message.setForeground(new java.awt.Color(0x696969));
        message.setHorizontalAlignment(0);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(message,0,330,32767))).addGap(12));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup().addComponent(message,46,46,46)).addGap(12));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel message;
    // End of variables declaration//GEN-END:variables
}
