package view;

public class DatabasePrompt extends javax.swing.JPanel {
    public DatabasePrompt() {
        initComponents();
    }

    public DatabasePrompt(String port, String username) {
        this();
        server.setText("MySQL on localhost:" + port + " / gati");
        login.setText(username);
        userLabel.setLabelFor(login);
        passLabel.setLabelFor(secret);
    }

    public String username() { return login.getText().strip(); }
    public char[] password() { return secret.getPassword(); }
    public void clearPassword() { secret.setText(""); }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xffffff));
        server = new javax.swing.JLabel();
        server.setFont(new java.awt.Font("Arial", 1, 17));
        server.setText("MySQL on localhost:3306 / gati");
        server.setForeground(new java.awt.Color(0x232323));
        userLabel = new javax.swing.JLabel();
        userLabel.setFont(new java.awt.Font("Arial", 1, 14));
        userLabel.setText("Username");
        userLabel.setForeground(new java.awt.Color(0x232323));
        login = new javax.swing.JTextField();
        login.setFont(new java.awt.Font("Arial", 0, 14));
        login.setText("");
        login.setForeground(new java.awt.Color(0x232323));
        passLabel = new javax.swing.JLabel();
        passLabel.setFont(new java.awt.Font("Arial", 1, 14));
        passLabel.setText("Password (kept only for this session)");
        passLabel.setForeground(new java.awt.Color(0x232323));
        secret = new javax.swing.JPasswordField();
        secret.setFont(new java.awt.Font("Arial", 0, 14));
        secret.setText("");
        secret.setForeground(new java.awt.Color(0x232323));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup().addComponent(server,0,330,32767))
                .addGroup(layout.createSequentialGroup().addComponent(userLabel,0,330,32767))
                .addGroup(layout.createSequentialGroup().addComponent(login,0,330,32767))
                .addGroup(layout.createSequentialGroup().addComponent(passLabel,0,330,32767))
                .addGroup(layout.createSequentialGroup().addComponent(secret,0,330,32767))).addGap(12));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(12)
            .addGroup(layout.createParallelGroup().addComponent(server,32,32,32)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(userLabel,20,20,20)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(login,36,36,36)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(passLabel,22,22,22)).addGap(8)
            .addGroup(layout.createParallelGroup().addComponent(secret,36,36,36)).addGap(12));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel server;
    private javax.swing.JLabel userLabel;
    private javax.swing.JTextField login;
    private javax.swing.JLabel passLabel;
    private javax.swing.JPasswordField secret;
    // End of variables declaration//GEN-END:variables
}
