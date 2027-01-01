package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class AdminAddTeamMemberForm extends javax.swing.JPanel {
    public AdminAddTeamMemberForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(AdminAddTeamMemberForm::new);
    }

    public DashboardEntry entry(Entry type, boolean preview) {
        role.setSelectedItem(type.title.substring(4,5).toUpperCase() + type.title.substring(5));
        password.setVisible(!preview);
        passwordLabel.setVisible(!preview);
        return new DashboardEntry(this, title, subtitle, cancel, confirm, password,
                role, fullName, email, phone);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Add staff or driver");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Choose a role and enter details.");
        roleLabel = new javax.swing.JLabel();
        roleLabel.setFont(new java.awt.Font("Arial", 1, 12));
        roleLabel.setForeground(new java.awt.Color(0x222222));
        roleLabel.setText("Role");
        role = new javax.swing.JComboBox<>();
        role.setFont(new java.awt.Font("Arial", 0, 14));
        role.setForeground(new java.awt.Color(0x222222));
        role.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Staff","Driver","Helper"}));
        fullNameLabel = new javax.swing.JLabel();
        fullNameLabel.setFont(new java.awt.Font("Arial", 1, 12));
        fullNameLabel.setForeground(new java.awt.Color(0x222222));
        fullNameLabel.setText("Full name");
        fullName = new javax.swing.JTextField();
        fullName.setFont(new java.awt.Font("Arial", 0, 14));
        fullName.setForeground(new java.awt.Color(0x222222));
        emailLabel = new javax.swing.JLabel();
        emailLabel.setFont(new java.awt.Font("Arial", 1, 12));
        emailLabel.setForeground(new java.awt.Color(0x222222));
        emailLabel.setText("Email address");
        email = new javax.swing.JTextField();
        email.setFont(new java.awt.Font("Arial", 0, 14));
        email.setForeground(new java.awt.Color(0x222222));
        phoneLabel = new javax.swing.JLabel();
        phoneLabel.setFont(new java.awt.Font("Arial", 1, 12));
        phoneLabel.setForeground(new java.awt.Color(0x222222));
        phoneLabel.setText("Phone");
        phone = new javax.swing.JTextField();
        phone.setFont(new java.awt.Font("Arial", 0, 14));
        phone.setForeground(new java.awt.Color(0x222222));
        passwordLabel = new javax.swing.JLabel();
        passwordLabel.setFont(new java.awt.Font("Arial", 1, 12));
        passwordLabel.setForeground(new java.awt.Color(0x222222));
        passwordLabel.setText("Initial password");
        password = new javax.swing.JPasswordField();
        password.setFont(new java.awt.Font("Arial", 0, 14));
        password.setForeground(new java.awt.Color(0x222222));
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Cancel");
        confirm = new javax.swing.JButton();
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setText("Add member");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(title, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(subtitle, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(roleLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(role, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(fullNameLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(fullName, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(emailLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(email, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(phoneLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(phone, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(passwordLabel, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(password, 374, 374, 374)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(96, 96, 96)
                .addComponent(cancel, 104, 104, 104)
                .addGap(10, 10, 10)
                .addComponent(confirm, 164, 164, 164)
                .addGap(28, 28, 28)));
        layout.setVerticalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup()
                    .addComponent(title, 28, 28, 28))
                .addGap(3, 3, 3)
                .addGroup(layout.createParallelGroup()
                    .addComponent(subtitle, 20, 20, 20))
                .addGap(12, 12, 12)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(roleLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(role, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(fullNameLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(fullName, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(emailLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(email, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(phoneLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(phone, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup()
                    .addComponent(passwordLabel, 18, 18, 18))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(password, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40)
                    .addComponent(confirm, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JComboBox<String> role;
    private javax.swing.JLabel fullNameLabel;
    private javax.swing.JTextField fullName;
    private javax.swing.JLabel emailLabel;
    private javax.swing.JTextField email;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JTextField phone;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JPasswordField password;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
