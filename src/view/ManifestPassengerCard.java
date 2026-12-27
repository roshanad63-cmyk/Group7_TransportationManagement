package view;

public class ManifestPassengerCard extends javax.swing.JPanel {
    public ManifestPassengerCard() {
        initComponents();
    }

    ManifestPassengerCard(String title, String details, String note, Runnable open) {
        this();
        passenger.setText(title);
        booking.setText(details);
        notes.setText(note);
        setBorder(javax.swing.BorderFactory.createLineBorder(PassengerManifest.LINE));
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        view.setContentAreaFilled(false);
        view.setBorderPainted(false);
        view.addActionListener(e->open.run());
        var click=new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if(javax.swing.SwingUtilities.isLeftMouseButton(e)) open.run();
            }
        };
        addMouseListener(click);
        for(var label:new javax.swing.JLabel[]{passenger,booking,notes}) {
            label.setToolTipText(label.getText());
            label.addMouseListener(click);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xffffff));
        passenger = new javax.swing.JLabel();
        passenger.setFont(new java.awt.Font("Arial", 1, 16));
        passenger.setText("1C    Laxmi Magar");
        passenger.setForeground(new java.awt.Color(0x232323));
        view = new javax.swing.JButton();
        view.setFont(new java.awt.Font("Arial", 1, 14));
        view.setText("<html><u>View</u></html>");
        view.setForeground(new java.awt.Color(0xd71447));
        booking = new javax.swing.JLabel();
        booking.setFont(new java.awt.Font("Arial", 0, 13));
        booking.setText("GT-2045    ·    Hidden until accepted");
        booking.setForeground(new java.awt.Color(0x232323));
        notes = new javax.swing.JLabel();
        notes.setFont(new java.awt.Font("Arial", 0, 13));
        notes.setText("Notes    —");
        notes.setForeground(new java.awt.Color(0x696969));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(passenger,0,177,32767).addGap(8).addComponent(view,0,74,32767))
                .addGroup(layout.createSequentialGroup().addComponent(booking,0,259,32767))
                .addGroup(layout.createSequentialGroup().addComponent(notes,0,259,32767))).addGap(12));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup().addComponent(passenger,32,32,32).addComponent(view,32,32,32)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(booking,20,20,20)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(notes,20,20,20)).addGap(12));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel passenger;
    private javax.swing.JButton view;
    private javax.swing.JLabel booking;
    private javax.swing.JLabel notes;
    // End of variables declaration//GEN-END:variables
}
