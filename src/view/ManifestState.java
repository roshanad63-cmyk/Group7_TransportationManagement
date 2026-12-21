package view;

import javax.swing.*;

public class ManifestState extends JPanel {
    public ManifestState() {
        initComponents();
        setBorder(BorderFactory.createLineBorder(PassengerManifest.LINE));
        PassengerManifest.button(action, true);
    }

    ManifestState(String icon, String title, String hint, String label, Runnable run) {
        this();
        symbol.setText(icon);
        heading.setText(title);
        message.setText(hint);
        action.setText(label);
        action.addActionListener(e -> run.run());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(new java.awt.Color(0xffffff));
        symbol = new javax.swing.JLabel();
        symbol.setFont(new java.awt.Font("Arial", 1, 21));
        symbol.setForeground(new java.awt.Color(0x222222));
        symbol.setBackground(new java.awt.Color(0xffe3eb));
        symbol.setText("?");
        symbol.setOpaque(true);
        symbol.setHorizontalAlignment(0);
        heading = new javax.swing.JLabel();
        heading.setFont(new java.awt.Font("Arial", 1, 17));
        heading.setForeground(new java.awt.Color(0x222222));
        heading.setText("No matches found");
        heading.setHorizontalAlignment(0);
        message = new javax.swing.JLabel();
        message.setFont(new java.awt.Font("Arial", 0, 13));
        message.setForeground(new java.awt.Color(0x696969));
        message.setText("No passenger matches your search.");
        message.setHorizontalAlignment(0);
        action = new javax.swing.JButton();
        action.setFont(new java.awt.Font("Arial", 1, 14));
        action.setForeground(new java.awt.Color(0x222222));
        action.setBackground(new java.awt.Color(0xff85a9));
        action.setText("Clear search");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGap(0, 133, 32767)
                .addComponent(symbol, 48, 48, 48)
                .addGap(0, 133, 32767)
                .addGap(0, 0, 0))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(heading, 0, 314, 32767)
                .addGap(0, 0, 0))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(message, 0, 314, 32767)
                .addGap(0, 0, 0))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGap(0, 87, 32767)
                .addComponent(action, 140, 140, 140)
                .addGap(0, 87, 32767)
                .addGap(0, 0, 0)));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup()
                    .addComponent(symbol, 46, 46, 46))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(heading, 24, 24, 24))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(message, 20, 20, 20))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup()
                    .addComponent(action, 40, 40, 40))
                .addGap(22, 22, 22)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel symbol;
    private javax.swing.JLabel heading;
    private javax.swing.JLabel message;
    private javax.swing.JButton action;
    // End of variables declaration//GEN-END:variables
}
