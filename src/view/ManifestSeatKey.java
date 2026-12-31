package view;

public class ManifestSeatKey extends javax.swing.JPanel {
    public ManifestSeatKey() {
        initComponents();
    }

    ManifestSeatKey(boolean compact, boolean canCall) {
        this();
        setBorder(javax.swing.BorderFactory.createLineBorder(PassengerManifest.LINE));
        booked.setBorder(javax.swing.BorderFactory.createLineBorder(PassengerManifest.PINK));
        empty.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY));
        heading.setVisible(!compact);
        tip.setVisible(!compact);
        note.setVisible(!compact);
        privacy.setVisible(!compact && !canCall);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xffffff));
        heading = new javax.swing.JLabel();
        heading.setFont(new java.awt.Font("Arial", 1, 16));
        heading.setText("Seat key");
        heading.setForeground(new java.awt.Color(0x232323));
        booked = new javax.swing.JLabel();
        booked.setFont(new java.awt.Font("Arial", 0, 14));
        booked.setText("Booked");
        booked.setForeground(new java.awt.Color(0x232323));
        booked.setBackground(new java.awt.Color(0xffe3eb));
        booked.setOpaque(true);
        booked.setHorizontalAlignment(0);
        empty = new javax.swing.JLabel();
        empty.setFont(new java.awt.Font("Arial", 0, 14));
        empty.setText("Empty");
        empty.setForeground(new java.awt.Color(0x232323));
        empty.setBackground(new java.awt.Color(0xffffff));
        empty.setOpaque(true);
        empty.setHorizontalAlignment(0);
        tip = new javax.swing.JLabel();
        tip.setFont(new java.awt.Font("Arial", 0, 13));
        tip.setText("Tap a booked seat to see the passenger.");
        tip.setForeground(new java.awt.Color(0x232323));
        note = new javax.swing.JLabel();
        note.setFont(new java.awt.Font("Arial", 0, 13));
        note.setText("A dot marks a passenger note.");
        note.setForeground(new java.awt.Color(0x232323));
        privacy = new javax.swing.JLabel();
        privacy.setFont(new java.awt.Font("Arial", 0, 13));
        privacy.setText("Phone numbers are hidden until you accept.");
        privacy.setForeground(new java.awt.Color(0x696969));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(heading,0,294,32767))
                .addGroup(layout.createSequentialGroup().addComponent(booked,0,143,32767).addGap(8).addComponent(empty,0,143,32767))
                .addGroup(layout.createSequentialGroup().addComponent(tip,0,294,32767))
                .addGroup(layout.createSequentialGroup().addComponent(note,0,294,32767))
                .addGroup(layout.createSequentialGroup().addComponent(privacy,0,294,32767))).addGap(12));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup().addComponent(heading,28,28,28)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(booked,36,36,36).addComponent(empty,36,36,36)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(tip,26,26,26)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(note,22,22,22)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(privacy,26,26,26)).addGap(12));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel heading;
    private javax.swing.JLabel booked;
    private javax.swing.JLabel empty;
    private javax.swing.JLabel tip;
    private javax.swing.JLabel note;
    private javax.swing.JLabel privacy;
    // End of variables declaration//GEN-END:variables
}
