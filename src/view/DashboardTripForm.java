package view;

public class DashboardTripForm extends javax.swing.JPanel {
    public DashboardTripForm() {
        initComponents();
    }

    private void details(String journey, String date, String bus, String assistant, int booked, int capacity) {
        route.setText(journey);
        departure.setText("   Departure    " + date);
        vehicle.setText("   Vehicle    " + bus);
        helper.setText("   Helper    " + assistant);
        seats.setText("   Seats booked    " + booked + " / " + capacity);
    }

    public void view(java.awt.Window owner, int id, String journey, String date, String bus,
            String assistant, int booked, int capacity, String status) {
        title.setText("Trip details");
        subtitle.setText("T-" + id + "   •   " + status);
        details(journey, date, bus, assistant, booked, capacity);
        cancel.setVisible(false);
        confirm.setText("Close");
        DashboardDialog.open(owner, title.getText(), this, confirm);
    }

    public boolean respond(java.awt.Window owner, boolean accept, int id, String journey,
            String date, String bus, String assistant, int booked, int capacity) {
        title.setText(accept ? "Accept trip?" : "Reject trip?");
        subtitle.setText("T-" + id + "   •   Awaiting your response");
        details(journey, date, bus, assistant, booked, capacity);
        confirm.setText(accept ? "Accept trip" : "Reject trip");
        return DashboardDialog.open(owner, title.getText(), this, cancel, confirm) == 1;
    }

    public static void main(String[] args) {
        DashboardDialog.preview(DashboardTripForm::new);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        accent = new javax.swing.JLabel();
        title = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        route = new javax.swing.JLabel();
        departure = new javax.swing.JLabel();
        vehicle = new javax.swing.JLabel();
        helper = new javax.swing.JLabel();
        seats = new javax.swing.JLabel();
        spacer = new javax.swing.JLabel();
        cancel = new javax.swing.JButton();
        confirm = new javax.swing.JButton();

        setBackground(java.awt.Color.WHITE);
        accent.setBackground(new java.awt.Color(0xff85a9));
        accent.setOpaque(true);

        title.setForeground(new java.awt.Color(0x222222));
        title.setFont(new java.awt.Font("Arial", 1, 23));
        title.setText("Accept trip?");

        subtitle.setForeground(new java.awt.Color(0x6b6265));
        subtitle.setFont(new java.awt.Font("Arial", 0, 14));
        subtitle.setText("T-310   •   Awaiting your response");

        route.setForeground(new java.awt.Color(0x222222));
        route.setFont(new java.awt.Font("Arial", 1, 18));
        route.setText("Kathmandu → Pokhara");

        departure.setForeground(new java.awt.Color(0x222222));
        departure.setFont(new java.awt.Font("Arial", 0, 14));
        departure.setBackground(new java.awt.Color(0xfff7f5));
        departure.setOpaque(true);
        departure.setText("   Departure    3 Nov 2026, 6:30 AM");

        vehicle.setForeground(new java.awt.Color(0x222222));
        vehicle.setFont(new java.awt.Font("Arial", 0, 14));
        vehicle.setBackground(new java.awt.Color(0xfff7f5));
        vehicle.setOpaque(true);
        vehicle.setText("   Vehicle    Tourist Bus");

        helper.setForeground(new java.awt.Color(0x222222));
        helper.setFont(new java.awt.Font("Arial", 0, 14));
        helper.setBackground(new java.awt.Color(0xfff7f5));
        helper.setOpaque(true);
        helper.setText("   Helper    Anita");

        seats.setForeground(new java.awt.Color(0x222222));
        seats.setFont(new java.awt.Font("Arial", 0, 14));
        seats.setBackground(new java.awt.Color(0xfff7f5));
        seats.setOpaque(true);
        seats.setText("   Seats booked    22 / 40");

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
        confirm.setText("Accept trip");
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
                        .addComponent(route, 0, 440, Short.MAX_VALUE)
                        .addComponent(departure, 0, 440, Short.MAX_VALUE)
                        .addComponent(vehicle, 0, 440, Short.MAX_VALUE)
                        .addComponent(helper, 0, 440, Short.MAX_VALUE)
                        .addComponent(seats, 0, 440, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(spacer, 0, 170, Short.MAX_VALUE)
                            .addGap(12)
                            .addComponent(cancel, 100, 100, 100)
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
                    .addGap(18)
                    .addComponent(route, 32, 32, 32)
                    .addGap(2)
                    .addComponent(departure, 36, 36, 36)
                    .addGap(2)
                    .addComponent(vehicle, 36, 36, 36)
                    .addGap(2)
                    .addComponent(helper, 36, 36, 36)
                    .addGap(2)
                    .addComponent(seats, 36, 36, 36)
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
    private javax.swing.JLabel route;
    private javax.swing.JLabel departure;
    private javax.swing.JLabel vehicle;
    private javax.swing.JLabel helper;
    private javax.swing.JLabel seats;
    private javax.swing.JLabel spacer;
    private javax.swing.JButton cancel;
    private javax.swing.JButton confirm;
    // End of variables declaration//GEN-END:variables
}
