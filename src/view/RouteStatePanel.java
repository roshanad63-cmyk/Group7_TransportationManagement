package view;

public class RouteStatePanel extends javax.swing.JPanel {
    public RouteStatePanel() {
        initComponents();
    }

    RouteStatePanel(String text, Runnable again) {
        this();
        message.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        message.setText(text);
        retry.setVisible(again!=null);
        if(again!=null) {
            retry.setBackground(RoutePopup.PINK);
            retry.addActionListener(e->again.run());
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        message = new javax.swing.JLabel();
        message.setFont(new java.awt.Font("Segoe UI", 0, 13));
        message.setText("No map coordinates available.");
        retry = new javax.swing.JButton();
        retry.setFont(new java.awt.Font("Segoe UI", 1, 14));
        retry.setText("Try again");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup().addComponent(message,0,380,32767))
            .addGroup(layout.createSequentialGroup().addComponent(retry,0,380,32767)));
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup().addComponent(message,32,32,32))
            .addGroup(layout.createParallelGroup().addComponent(retry,36,36,36)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel message;
    private javax.swing.JButton retry;
    // End of variables declaration//GEN-END:variables
}

