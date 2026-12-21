package view;

public class DashboardEntryForm extends javax.swing.JPanel {
    public DashboardEntryForm() {
        initComponents();
    }

    private int count;

    public void edit(javax.swing.JPanel source, String heading, String[] labels, String[] initial,
            boolean requiresPassword, boolean preview, Runnable submit) {
        title.setText(heading);
        subtitle.setText(preview ? "Preview • Changes last for this window only." : "Enter the details below.");
        var names = new javax.swing.JLabel[]{label0,label1,label2,label3,label4};
        var inputs = fields();
        count = labels.length;
        for (int i=0; i<inputs.length; i++) {
            names[i].setVisible(i < count);
            inputs[i].setVisible(i < count);
            if (i < count) names[i].setText(labels[i]);
            if (i < initial.length) inputs[i].setText(initial[i]);
        }
        passwordLabel.setVisible(requiresPassword);
        password.setVisible(requiresPassword);
        var owner = View.owner(source);
        var dialog = new javax.swing.JDialog(owner, heading, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(this);
        dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        confirm.setText(heading.startsWith("Add ") ? heading : "Save");
        cancel.addActionListener(e -> dialog.dispose());
        confirm.addActionListener(e -> submit.run());
        registerKeyboardAction(e -> cancel.doClick(), javax.swing.KeyStroke.getKeyStroke("ESCAPE"),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        DashboardDialog.show(owner, dialog);
    }

    private javax.swing.JComboBox<dao.DashboardDao.Crew> choice(javax.swing.JTextField field,
            java.util.List<dao.DashboardDao.Crew> items, boolean open) {
        var combo = new javax.swing.JComboBox<>(items.toArray(dao.DashboardDao.Crew[]::new));
        if (!open || items.isEmpty()) {
            combo.addItem(new dao.DashboardDao.Crew(0,open ? "None available" : "Already assigned"));
            combo.setEnabled(false);
        }
        ((javax.swing.GroupLayout)getLayout()).replace(field,combo);
        return combo;
    }

    public dao.DashboardData.Assignment assign(java.awt.Window owner, dao.DashboardDao.Trip trip,
            dao.DashboardData.Choices options) {
        title.setText("Assign trip T-" + trip.id());
        subtitle.setText(trip.route() + "  ·  " + trip.departure());
        label0.setText("Vehicle");
        label1.setText("Driver");
        label2.setText("Helper");
        var vehicle = choice(field0,options.vehicles(),true);
        var driver = choice(field1,options.drivers(),options.driverOpen());
        var helper = choice(field2,options.helpers(),options.helperOpen());
        for (var c : new java.awt.Component[]{label3,label4,field3,field4,password,passwordLabel}) c.setVisible(false);
        confirm.setText("Assign trip");
        if (DashboardDialog.open(owner,title.getText(),this,cancel,confirm)!=1) return null;
        return new dao.DashboardData.Assignment(vehicle.getItemAt(vehicle.getSelectedIndex()).id(),
                driver.getItemAt(driver.getSelectedIndex()).id(), helper.getItemAt(helper.getSelectedIndex()).id());
    }

    public void saving(boolean busy) {
        confirm.setEnabled(!busy);
        cancel.setEnabled(!busy);
    }

    public void done() {
        View.owner(this).dispose();
    }

    private javax.swing.JTextField[] fields() {
        return new javax.swing.JTextField[]{field0,field1,field2,field3,field4};
    }

    public String[] values() {
        return java.util.Arrays.stream(fields()).limit(count).map(f -> f.getText().strip()).toArray(String[]::new);
    }

    public String takePassword() {
        char[] secret = password.getPassword();
        password.setText("");
        try { return new String(secret); }
        finally { java.util.Arrays.fill(secret, '\0'); }
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardEntryForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        label0 = new javax.swing.JLabel();
        field0 = new javax.swing.JTextField();
        label1 = new javax.swing.JLabel();
        field1 = new javax.swing.JTextField();
        label2 = new javax.swing.JLabel();
        field2 = new javax.swing.JTextField();
        label3 = new javax.swing.JLabel();
        field3 = new javax.swing.JTextField();
        label4 = new javax.swing.JLabel();
        field4 = new javax.swing.JTextField();
        passwordLabel = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        spacer = new javax.swing.JLabel();
        cancel = new javax.swing.JButton();
        confirm = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Add details");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("Enter the details below.");

        label0.setForeground(new java.awt.Color(0x222222));
        label0.setFont(new java.awt.Font("Arial", 1, 14));
        label0.setText("Origin");

        field0.setForeground(new java.awt.Color(0x222222));
        field0.setFont(new java.awt.Font("Arial", 0, 14));

        label1.setForeground(new java.awt.Color(0x222222));
        label1.setFont(new java.awt.Font("Arial", 1, 14));
        label1.setText("Destination");

        field1.setForeground(new java.awt.Color(0x222222));
        field1.setFont(new java.awt.Font("Arial", 0, 14));

        label2.setForeground(new java.awt.Color(0x222222));
        label2.setFont(new java.awt.Font("Arial", 1, 14));
        label2.setText("Distance (km)");

        field2.setForeground(new java.awt.Color(0x222222));
        field2.setFont(new java.awt.Font("Arial", 0, 14));

        label3.setForeground(new java.awt.Color(0x222222));
        label3.setFont(new java.awt.Font("Arial", 1, 14));
        label3.setText("Duration (minutes)");

        field3.setForeground(new java.awt.Color(0x222222));
        field3.setFont(new java.awt.Font("Arial", 0, 14));

        label4.setForeground(new java.awt.Color(0x222222));
        label4.setFont(new java.awt.Font("Arial", 1, 14));
        label4.setText("Base fare (Rs)");

        field4.setForeground(new java.awt.Color(0x222222));
        field4.setFont(new java.awt.Font("Arial", 0, 14));

        passwordLabel.setForeground(new java.awt.Color(0x222222));
        passwordLabel.setFont(new java.awt.Font("Arial", 1, 14));
        passwordLabel.setText("Initial password");

        password.setForeground(new java.awt.Color(0x222222));
        password.setFont(new java.awt.Font("Arial", 0, 14));

        spacer.setText(" ");

        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setText("Cancel");
        cancel.setFocusPainted(false);
        cancel.setOpaque(true);

        confirm.setBackground(new java.awt.Color(0xff85a9));
        confirm.setForeground(new java.awt.Color(0x222222));
        confirm.setFont(new java.awt.Font("Arial", 1, 14));
        confirm.setText("Save");
        confirm.setFocusPainted(false);
        confirm.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addComponent(accent, 0, 452, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(title, 0, 404, Short.MAX_VALUE)
                        .addComponent(subtitle, 0, 404, Short.MAX_VALUE)
                        .addComponent(label0, 0, 404, Short.MAX_VALUE)
                        .addComponent(field0, 0, 404, Short.MAX_VALUE)
                        .addComponent(label1, 0, 404, Short.MAX_VALUE)
                        .addComponent(field1, 0, 404, Short.MAX_VALUE)
                        .addComponent(label2, 0, 404, Short.MAX_VALUE)
                        .addComponent(field2, 0, 404, Short.MAX_VALUE)
                        .addComponent(label3, 0, 404, Short.MAX_VALUE)
                        .addComponent(field3, 0, 404, Short.MAX_VALUE)
                        .addComponent(label4, 0, 404, Short.MAX_VALUE)
                        .addComponent(field4, 0, 404, Short.MAX_VALUE)
                        .addComponent(passwordLabel, 0, 404, Short.MAX_VALUE)
                        .addComponent(password, 0, 404, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 156, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(cancel, 98, 98, 98)
                            .addGap(12)
                            .addComponent(confirm, 126, 126, 126)))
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
                    .addGap(9)
                    .addComponent(label0, 19, 19, 19)
                    .addGap(3)
                    .addComponent(field0, 34, 34, 34)
                    .addGap(9)
                    .addComponent(label1, 19, 19, 19)
                    .addGap(3)
                    .addComponent(field1, 34, 34, 34)
                    .addGap(9)
                    .addComponent(label2, 19, 19, 19)
                    .addGap(3)
                    .addComponent(field2, 34, 34, 34)
                    .addGap(9)
                    .addComponent(label3, 19, 19, 19)
                    .addGap(3)
                    .addComponent(field3, 34, 34, 34)
                    .addGap(9)
                    .addComponent(label4, 19, 19, 19)
                    .addGap(3)
                    .addComponent(field4, 34, 34, 34)
                    .addGap(9)
                    .addComponent(passwordLabel, 19, 19, 19)
                    .addGap(3)
                    .addComponent(password, 34, 34, 34)
                    .addGap(24)
                    .addGroup(layout.createParallelGroup()
                        .addComponent(spacer, 1, 1, 1)
                        .addComponent(cancel, 40, 40, 40)
                        .addComponent(confirm, 40, 40, 40))
                    .addGap(24))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel accent;
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel label0;
    private javax.swing.JTextField field0;
    private javax.swing.JLabel label1;
    private javax.swing.JTextField field1;
    private javax.swing.JLabel label2;
    private javax.swing.JTextField field2;
    private javax.swing.JLabel label3;
    private javax.swing.JTextField field3;
    private javax.swing.JLabel label4;
    private javax.swing.JTextField field4;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JPasswordField password;
    private javax.swing.JLabel spacer;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
