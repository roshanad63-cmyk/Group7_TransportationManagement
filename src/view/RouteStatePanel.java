package view;

public class RouteStatePanel extends javax.swing.JPanel {
    public RouteStatePanel() {
        initComponents();
    }

    RouteStatePanel(String text, Runnable again, Runnable dismiss) {
        this();
        message.putClientProperty("html.disable",true);
        message.setText(text);
        close.setVisible(dismiss!=null);
        if(dismiss!=null) close.addActionListener(e->dismiss.run());
        retry.setVisible(again!=null);
        if(again!=null) {
            retry.addActionListener(e->again.run());
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        message = new javax.swing.JLabel();
        message.setFont(new java.awt.Font("Segoe UI", 0, 13));
        message.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        message.setText("No map coordinates available.");
        retry = new javax.swing.JButton();
        retry.setBackground(new java.awt.Color(255,138,170));
        retry.setFont(new java.awt.Font("Segoe UI", 1, 14));
        retry.setText("Try again");
        close = new javax.swing.JButton();
        close.setBackground(java.awt.Color.WHITE);
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setText("Close");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup().addComponent(message,0,380,32767))
            .addGroup(layout.createSequentialGroup().addComponent(retry,0,380,32767))
            .addGroup(layout.createSequentialGroup().addComponent(close,0,380,32767)));
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup().addComponent(message,32,32,32))
            .addGroup(layout.createParallelGroup().addComponent(retry,36,36,36))
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
            .addGroup(layout.createParallelGroup().addComponent(close,36,36,36)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton close;
    private javax.swing.JLabel message;
    private javax.swing.JButton retry;
    // End of variables declaration//GEN-END:variables
}

