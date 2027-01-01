package controller;

import view.*;

public class DashboardStatusPanel extends javax.swing.JPanel {
    public DashboardStatusPanel() {
        initComponents();
    }

    public DashboardStatusPanel(String text, Runnable onRetry) {
        this();
        message.setText(text);
        retry.setVisible(onRetry!=null);
        if(onRetry!=null) retry.addActionListener(e->onRetry.run());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xfff7f5));
        message = new javax.swing.JLabel();
        message.setFont(new java.awt.Font("Arial", 1, 18));
        message.setText("Couldn’t load dashboard");
        message.setForeground(new java.awt.Color(0x232323));
        message.setHorizontalAlignment(0);
        retry = new javax.swing.JButton();
        retry.setFont(new java.awt.Font("Arial", 1, 15));
        retry.setText("Try again");
        retry.setForeground(new java.awt.Color(0x232323));
        retry.setBackground(new java.awt.Color(0xff85a9));
        retry.setOpaque(true);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(message,0,400,32767))
                .addGroup(layout.createSequentialGroup().addComponent(retry,0,400,32767))).addGap(12));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup().addComponent(message,38,38,38)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(retry,40,40,40)).addGap(12));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel message;
    private javax.swing.JButton retry;
    // End of variables declaration//GEN-END:variables
}
