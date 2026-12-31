package view;

public class RouteMessagePopup extends javax.swing.JPanel {
    public RouteMessagePopup() {
        initComponents();
    }

    static void showMessage(java.awt.Component parent,String text) {
        RouteMessagePopup panel=new RouteMessagePopup();
        panel.message.putClientProperty("html.disable",true);
        panel.message.setText(text);
        panel.close.setBackground(RoutePopup.PINK);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16,24,22,24));
        javax.swing.JDialog dialog=new javax.swing.JDialog(javax.swing.SwingUtilities.getWindowAncestor(parent),
                "Gati",java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(panel);
        panel.close.addActionListener(e->dialog.dispose());
        dialog.getRootPane().setDefaultButton(panel.close);
        panel.registerKeyboardAction(e->dialog.dispose(),javax.swing.KeyStroke.getKeyStroke("ESCAPE"),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        panel.setPreferredSize(new java.awt.Dimension(
                Math.max(panel.getPreferredSize().width, panel.message.getPreferredSize().width + 48),
                panel.getPreferredSize().height));
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        heading = new javax.swing.JLabel();
        heading.setFont(new java.awt.Font("Segoe UI", 1, 19));
        heading.setText("Route details");
        message = new javax.swing.JLabel();
        message.setFont(new java.awt.Font("Segoe UI", 0, 13));
        message.setText("Enter today or a later date (mm/dd/yyyy).");
        close = new javax.swing.JButton();
        close.setFont(new java.awt.Font("Segoe UI", 1, 14));
        close.setText("Close");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup().addComponent(heading,0,380,32767))
            .addGroup(layout.createSequentialGroup().addComponent(message,0,380,32767))
            .addGroup(layout.createSequentialGroup().addComponent(close,0,380,32767)));
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup().addComponent(heading,36,36,36))
            .addGroup(layout.createParallelGroup().addComponent(message,48,48,48))
            .addGroup(layout.createParallelGroup().addComponent(close,38,38,38)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel heading;
    private javax.swing.JLabel message;
    private javax.swing.JButton close;
    // End of variables declaration//GEN-END:variables
}

