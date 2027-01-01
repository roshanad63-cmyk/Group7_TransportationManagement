package controller;

import view.*;

public class DashboardMessageForm extends javax.swing.JPanel {
    public DashboardMessageForm() {
        initComponents();
    }

    public static void showMessage(java.awt.Window owner, String text) {
        var form = new DashboardMessageForm();
        form.message.setText(text);
        form.message.setCaretPosition(0);
        DashboardDialog.open(owner, "Gati", form, form.confirm);
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardMessageForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        messageScroll = new javax.swing.JScrollPane();
        message = new javax.swing.JTextArea();
        spacer = new javax.swing.JLabel();
        confirm = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Gati");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("Dashboard notice");

        message.setForeground(new java.awt.Color(0x222222));
        message.setFont(new java.awt.Font("Arial", 0, 14));
        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setBackground(new java.awt.Color(0xfff7f5));
        message.setText("No items available.");

        messageScroll.setViewportView(message);

        spacer.setText(" ");

        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setText("Close");
        confirm.setFocusPainted(false);
        confirm.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addComponent(accent, 0, 488, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, 0, 440, Short.MAX_VALUE)
                        .addComponent(subtitle, 0, 440, Short.MAX_VALUE)
                        .addComponent(messageScroll, 0, 440, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 282, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(confirm, 146, 146, 146)))
                    .addGap(24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addComponent(accent, 5, 5, 5)
                    .addGap(20)
                    .addComponent(title, 30, 30, 30)
                    .addGap(3)
                    .addComponent(subtitle, 22, 22, 22)
                    .addGap(16)
                    .addComponent(messageScroll, 0, 96, Short.MAX_VALUE)
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(spacer, 1, 1, 1)
                        .addComponent(confirm, 40, 40, 40))
                    .addGap(24))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JScrollPane messageScroll;
    private javax.swing.JTextArea message;
    private javax.swing.JLabel spacer;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
