package controller;

import dao.DashboardDao.*;
import dao.DashboardData.*;
import view.*;
import java.awt.Window;
import javax.swing.*;

public class PassengerSeatMapForm extends javax.swing.JPanel {
    public PassengerSeatMapForm() {
        initComponents();
    }

    public static void main(String[] args) {
        DashboardDialog.preview(PassengerSeatMapForm::new);
    }

    private static String label(String seat) {
        String s = seat.strip().toUpperCase(java.util.Locale.ROOT);
        return s.matches("[A-Z][0-9]+") ? s.substring(1) + s.charAt(0) : s;
    }

    public void open(Window owner, Booking b, SeatMap map) {
        String mine = label(map.ownSeat());
        var occupied = map.occupied().stream().map(PassengerSeatMapForm::label).toList();
        var labels = new java.util.ArrayList<String>();
        for (int i = 0; i < map.capacity(); i++)
            labels.add(mine.matches("[0-9]+") ? Integer.toString(i+1) : Integer.toString(i/4+1) + "ABCD".charAt(i%4));
        if (!labels.containsAll(occupied) || !labels.contains(mine)) {
            DashboardMessageForm.showMessage(owner, "Your seat is " + mine + ". This vehicle uses a different seating layout.");
            return;
        }
        title.setText("Your seat · " + mine);
        DashboardDialog.value(subtitle, b.route() + " · " + b.departure());
        JLabel[] cells = {seat1A, seat1B, seat1C, seat1D,
                seat2A, seat2B, seat2C, seat2D,
                seat3A, seat3B, seat3C, seat3D,
                seat4A, seat4B, seat4C, seat4D,
                seat5A, seat5B, seat5C, seat5D,
                seat6A, seat6B, seat6C, seat6D,
                seat7A, seat7B, seat7C, seat7D,
                seat8A, seat8B, seat8C, seat8D,
                seat9A, seat9B, seat9C, seat9D,
                seat10A, seat10B, seat10C, seat10D};
        int pages = (labels.size()+39)/40;
        int start = labels.indexOf(mine)/40;
        if (pages > 1) {
            var pager = new JComboBox<String>();
            for (int page=0;page<pages;page++) pager.addItem("Seats " + (page*40+1) + "–" + Math.min(labels.size(),page*40+40));
            pager.setSelectedIndex(start);
            pager.addActionListener(e -> display(cells, labels, occupied, mine, pager.getSelectedIndex()));
            ((GroupLayout)getLayout()).replace(front, pager);
        }
        display(cells, labels, occupied, mine, start);
        DashboardDialog.open(owner, title.getText(), this, cancel);
    }

    private void display(JLabel[] cells, java.util.List<String> labels, java.util.List<String> occupied,
                         String mine, int page) {
        for (int i=0;i<cells.length;i++) {
            int index = page*40+i;
            JLabel cell = cells[i];
            cell.setVisible(index<labels.size());
            if (index>=labels.size()) continue;
            String seat = labels.get(index);
            cell.setText(seat);
            cell.setBackground(new java.awt.Color(mine.equals(seat) ? 0xff85a9 :
                    occupied.contains(seat) ? 0xe6dfdd : 0xffffff));
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setBackground(java.awt.Color.WHITE);
        title = new javax.swing.JLabel();
        title.setFont(new java.awt.Font("Arial", 1, 21));
        title.setForeground(new java.awt.Color(0x222222));
        title.setText("Your seat · 5B");
        subtitle = new javax.swing.JLabel();
        subtitle.setFont(new java.awt.Font("Arial", 0, 13));
        subtitle.setForeground(new java.awt.Color(0x696969));
        subtitle.setText("Kathmandu → Pokhara · 3 Nov, 6:30 AM");
        front = new javax.swing.JLabel();
        front.setFont(new java.awt.Font("Arial", 0, 12));
        front.setForeground(new java.awt.Color(0x696969));
        front.setText("Front");
        front.setHorizontalAlignment(0);
        seat1A = new javax.swing.JLabel();
        seat1A.setFont(new java.awt.Font("Arial", 1, 12));
        seat1A.setBackground(new java.awt.Color(0xffffff));
        seat1A.setForeground(new java.awt.Color(0x222222));
        seat1A.setText("1A");
        seat1A.setHorizontalAlignment(0);
        seat1A.setOpaque(true);
        seat1A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat1B = new javax.swing.JLabel();
        seat1B.setFont(new java.awt.Font("Arial", 1, 12));
        seat1B.setBackground(new java.awt.Color(0xffffff));
        seat1B.setForeground(new java.awt.Color(0x222222));
        seat1B.setText("1B");
        seat1B.setHorizontalAlignment(0);
        seat1B.setOpaque(true);
        seat1B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat1C = new javax.swing.JLabel();
        seat1C.setFont(new java.awt.Font("Arial", 1, 12));
        seat1C.setBackground(new java.awt.Color(0xe6dfdd));
        seat1C.setForeground(new java.awt.Color(0x222222));
        seat1C.setText("1C");
        seat1C.setHorizontalAlignment(0);
        seat1C.setOpaque(true);
        seat1C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat1D = new javax.swing.JLabel();
        seat1D.setFont(new java.awt.Font("Arial", 1, 12));
        seat1D.setBackground(new java.awt.Color(0xe6dfdd));
        seat1D.setForeground(new java.awt.Color(0x222222));
        seat1D.setText("1D");
        seat1D.setHorizontalAlignment(0);
        seat1D.setOpaque(true);
        seat1D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat2A = new javax.swing.JLabel();
        seat2A.setFont(new java.awt.Font("Arial", 1, 12));
        seat2A.setBackground(new java.awt.Color(0xe6dfdd));
        seat2A.setForeground(new java.awt.Color(0x222222));
        seat2A.setText("2A");
        seat2A.setHorizontalAlignment(0);
        seat2A.setOpaque(true);
        seat2A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat2B = new javax.swing.JLabel();
        seat2B.setFont(new java.awt.Font("Arial", 1, 12));
        seat2B.setBackground(new java.awt.Color(0xffffff));
        seat2B.setForeground(new java.awt.Color(0x222222));
        seat2B.setText("2B");
        seat2B.setHorizontalAlignment(0);
        seat2B.setOpaque(true);
        seat2B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat2C = new javax.swing.JLabel();
        seat2C.setFont(new java.awt.Font("Arial", 1, 12));
        seat2C.setBackground(new java.awt.Color(0xffffff));
        seat2C.setForeground(new java.awt.Color(0x222222));
        seat2C.setText("2C");
        seat2C.setHorizontalAlignment(0);
        seat2C.setOpaque(true);
        seat2C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat2D = new javax.swing.JLabel();
        seat2D.setFont(new java.awt.Font("Arial", 1, 12));
        seat2D.setBackground(new java.awt.Color(0xffffff));
        seat2D.setForeground(new java.awt.Color(0x222222));
        seat2D.setText("2D");
        seat2D.setHorizontalAlignment(0);
        seat2D.setOpaque(true);
        seat2D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat3A = new javax.swing.JLabel();
        seat3A.setFont(new java.awt.Font("Arial", 1, 12));
        seat3A.setBackground(new java.awt.Color(0xffffff));
        seat3A.setForeground(new java.awt.Color(0x222222));
        seat3A.setText("3A");
        seat3A.setHorizontalAlignment(0);
        seat3A.setOpaque(true);
        seat3A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat3B = new javax.swing.JLabel();
        seat3B.setFont(new java.awt.Font("Arial", 1, 12));
        seat3B.setBackground(new java.awt.Color(0xe6dfdd));
        seat3B.setForeground(new java.awt.Color(0x222222));
        seat3B.setText("3B");
        seat3B.setHorizontalAlignment(0);
        seat3B.setOpaque(true);
        seat3B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat3C = new javax.swing.JLabel();
        seat3C.setFont(new java.awt.Font("Arial", 1, 12));
        seat3C.setBackground(new java.awt.Color(0xffffff));
        seat3C.setForeground(new java.awt.Color(0x222222));
        seat3C.setText("3C");
        seat3C.setHorizontalAlignment(0);
        seat3C.setOpaque(true);
        seat3C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat3D = new javax.swing.JLabel();
        seat3D.setFont(new java.awt.Font("Arial", 1, 12));
        seat3D.setBackground(new java.awt.Color(0xffffff));
        seat3D.setForeground(new java.awt.Color(0x222222));
        seat3D.setText("3D");
        seat3D.setHorizontalAlignment(0);
        seat3D.setOpaque(true);
        seat3D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat4A = new javax.swing.JLabel();
        seat4A.setFont(new java.awt.Font("Arial", 1, 12));
        seat4A.setBackground(new java.awt.Color(0xe6dfdd));
        seat4A.setForeground(new java.awt.Color(0x222222));
        seat4A.setText("4A");
        seat4A.setHorizontalAlignment(0);
        seat4A.setOpaque(true);
        seat4A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat4B = new javax.swing.JLabel();
        seat4B.setFont(new java.awt.Font("Arial", 1, 12));
        seat4B.setBackground(new java.awt.Color(0xffffff));
        seat4B.setForeground(new java.awt.Color(0x222222));
        seat4B.setText("4B");
        seat4B.setHorizontalAlignment(0);
        seat4B.setOpaque(true);
        seat4B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat4C = new javax.swing.JLabel();
        seat4C.setFont(new java.awt.Font("Arial", 1, 12));
        seat4C.setBackground(new java.awt.Color(0xe6dfdd));
        seat4C.setForeground(new java.awt.Color(0x222222));
        seat4C.setText("4C");
        seat4C.setHorizontalAlignment(0);
        seat4C.setOpaque(true);
        seat4C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat4D = new javax.swing.JLabel();
        seat4D.setFont(new java.awt.Font("Arial", 1, 12));
        seat4D.setBackground(new java.awt.Color(0xffffff));
        seat4D.setForeground(new java.awt.Color(0x222222));
        seat4D.setText("4D");
        seat4D.setHorizontalAlignment(0);
        seat4D.setOpaque(true);
        seat4D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat5A = new javax.swing.JLabel();
        seat5A.setFont(new java.awt.Font("Arial", 1, 12));
        seat5A.setBackground(new java.awt.Color(0xe6dfdd));
        seat5A.setForeground(new java.awt.Color(0x222222));
        seat5A.setText("5A");
        seat5A.setHorizontalAlignment(0);
        seat5A.setOpaque(true);
        seat5A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat5B = new javax.swing.JLabel();
        seat5B.setFont(new java.awt.Font("Arial", 1, 12));
        seat5B.setBackground(new java.awt.Color(0xff85a9));
        seat5B.setForeground(new java.awt.Color(0x222222));
        seat5B.setText("5B");
        seat5B.setHorizontalAlignment(0);
        seat5B.setOpaque(true);
        seat5B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat5C = new javax.swing.JLabel();
        seat5C.setFont(new java.awt.Font("Arial", 1, 12));
        seat5C.setBackground(new java.awt.Color(0xe6dfdd));
        seat5C.setForeground(new java.awt.Color(0x222222));
        seat5C.setText("5C");
        seat5C.setHorizontalAlignment(0);
        seat5C.setOpaque(true);
        seat5C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat5D = new javax.swing.JLabel();
        seat5D.setFont(new java.awt.Font("Arial", 1, 12));
        seat5D.setBackground(new java.awt.Color(0xe6dfdd));
        seat5D.setForeground(new java.awt.Color(0x222222));
        seat5D.setText("5D");
        seat5D.setHorizontalAlignment(0);
        seat5D.setOpaque(true);
        seat5D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat6A = new javax.swing.JLabel();
        seat6A.setFont(new java.awt.Font("Arial", 1, 12));
        seat6A.setBackground(new java.awt.Color(0xe6dfdd));
        seat6A.setForeground(new java.awt.Color(0x222222));
        seat6A.setText("6A");
        seat6A.setHorizontalAlignment(0);
        seat6A.setOpaque(true);
        seat6A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat6B = new javax.swing.JLabel();
        seat6B.setFont(new java.awt.Font("Arial", 1, 12));
        seat6B.setBackground(new java.awt.Color(0xe6dfdd));
        seat6B.setForeground(new java.awt.Color(0x222222));
        seat6B.setText("6B");
        seat6B.setHorizontalAlignment(0);
        seat6B.setOpaque(true);
        seat6B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat6C = new javax.swing.JLabel();
        seat6C.setFont(new java.awt.Font("Arial", 1, 12));
        seat6C.setBackground(new java.awt.Color(0xe6dfdd));
        seat6C.setForeground(new java.awt.Color(0x222222));
        seat6C.setText("6C");
        seat6C.setHorizontalAlignment(0);
        seat6C.setOpaque(true);
        seat6C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat6D = new javax.swing.JLabel();
        seat6D.setFont(new java.awt.Font("Arial", 1, 12));
        seat6D.setBackground(new java.awt.Color(0xffffff));
        seat6D.setForeground(new java.awt.Color(0x222222));
        seat6D.setText("6D");
        seat6D.setHorizontalAlignment(0);
        seat6D.setOpaque(true);
        seat6D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat7A = new javax.swing.JLabel();
        seat7A.setFont(new java.awt.Font("Arial", 1, 12));
        seat7A.setBackground(new java.awt.Color(0xe6dfdd));
        seat7A.setForeground(new java.awt.Color(0x222222));
        seat7A.setText("7A");
        seat7A.setHorizontalAlignment(0);
        seat7A.setOpaque(true);
        seat7A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat7B = new javax.swing.JLabel();
        seat7B.setFont(new java.awt.Font("Arial", 1, 12));
        seat7B.setBackground(new java.awt.Color(0xe6dfdd));
        seat7B.setForeground(new java.awt.Color(0x222222));
        seat7B.setText("7B");
        seat7B.setHorizontalAlignment(0);
        seat7B.setOpaque(true);
        seat7B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat7C = new javax.swing.JLabel();
        seat7C.setFont(new java.awt.Font("Arial", 1, 12));
        seat7C.setBackground(new java.awt.Color(0xffffff));
        seat7C.setForeground(new java.awt.Color(0x222222));
        seat7C.setText("7C");
        seat7C.setHorizontalAlignment(0);
        seat7C.setOpaque(true);
        seat7C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat7D = new javax.swing.JLabel();
        seat7D.setFont(new java.awt.Font("Arial", 1, 12));
        seat7D.setBackground(new java.awt.Color(0xe6dfdd));
        seat7D.setForeground(new java.awt.Color(0x222222));
        seat7D.setText("7D");
        seat7D.setHorizontalAlignment(0);
        seat7D.setOpaque(true);
        seat7D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat8A = new javax.swing.JLabel();
        seat8A.setFont(new java.awt.Font("Arial", 1, 12));
        seat8A.setBackground(new java.awt.Color(0xe6dfdd));
        seat8A.setForeground(new java.awt.Color(0x222222));
        seat8A.setText("8A");
        seat8A.setHorizontalAlignment(0);
        seat8A.setOpaque(true);
        seat8A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat8B = new javax.swing.JLabel();
        seat8B.setFont(new java.awt.Font("Arial", 1, 12));
        seat8B.setBackground(new java.awt.Color(0xffffff));
        seat8B.setForeground(new java.awt.Color(0x222222));
        seat8B.setText("8B");
        seat8B.setHorizontalAlignment(0);
        seat8B.setOpaque(true);
        seat8B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat8C = new javax.swing.JLabel();
        seat8C.setFont(new java.awt.Font("Arial", 1, 12));
        seat8C.setBackground(new java.awt.Color(0xe6dfdd));
        seat8C.setForeground(new java.awt.Color(0x222222));
        seat8C.setText("8C");
        seat8C.setHorizontalAlignment(0);
        seat8C.setOpaque(true);
        seat8C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat8D = new javax.swing.JLabel();
        seat8D.setFont(new java.awt.Font("Arial", 1, 12));
        seat8D.setBackground(new java.awt.Color(0xffffff));
        seat8D.setForeground(new java.awt.Color(0x222222));
        seat8D.setText("8D");
        seat8D.setHorizontalAlignment(0);
        seat8D.setOpaque(true);
        seat8D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat9A = new javax.swing.JLabel();
        seat9A.setFont(new java.awt.Font("Arial", 1, 12));
        seat9A.setBackground(new java.awt.Color(0xffffff));
        seat9A.setForeground(new java.awt.Color(0x222222));
        seat9A.setText("9A");
        seat9A.setHorizontalAlignment(0);
        seat9A.setOpaque(true);
        seat9A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat9B = new javax.swing.JLabel();
        seat9B.setFont(new java.awt.Font("Arial", 1, 12));
        seat9B.setBackground(new java.awt.Color(0xe6dfdd));
        seat9B.setForeground(new java.awt.Color(0x222222));
        seat9B.setText("9B");
        seat9B.setHorizontalAlignment(0);
        seat9B.setOpaque(true);
        seat9B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat9C = new javax.swing.JLabel();
        seat9C.setFont(new java.awt.Font("Arial", 1, 12));
        seat9C.setBackground(new java.awt.Color(0xe6dfdd));
        seat9C.setForeground(new java.awt.Color(0x222222));
        seat9C.setText("9C");
        seat9C.setHorizontalAlignment(0);
        seat9C.setOpaque(true);
        seat9C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat9D = new javax.swing.JLabel();
        seat9D.setFont(new java.awt.Font("Arial", 1, 12));
        seat9D.setBackground(new java.awt.Color(0xffffff));
        seat9D.setForeground(new java.awt.Color(0x222222));
        seat9D.setText("9D");
        seat9D.setHorizontalAlignment(0);
        seat9D.setOpaque(true);
        seat9D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat10A = new javax.swing.JLabel();
        seat10A.setFont(new java.awt.Font("Arial", 1, 12));
        seat10A.setBackground(new java.awt.Color(0xe6dfdd));
        seat10A.setForeground(new java.awt.Color(0x222222));
        seat10A.setText("10A");
        seat10A.setHorizontalAlignment(0);
        seat10A.setOpaque(true);
        seat10A.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat10B = new javax.swing.JLabel();
        seat10B.setFont(new java.awt.Font("Arial", 1, 12));
        seat10B.setBackground(new java.awt.Color(0xe6dfdd));
        seat10B.setForeground(new java.awt.Color(0x222222));
        seat10B.setText("10B");
        seat10B.setHorizontalAlignment(0);
        seat10B.setOpaque(true);
        seat10B.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat10C = new javax.swing.JLabel();
        seat10C.setFont(new java.awt.Font("Arial", 1, 12));
        seat10C.setBackground(new java.awt.Color(0xffffff));
        seat10C.setForeground(new java.awt.Color(0x222222));
        seat10C.setText("10C");
        seat10C.setHorizontalAlignment(0);
        seat10C.setOpaque(true);
        seat10C.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        seat10D = new javax.swing.JLabel();
        seat10D.setFont(new java.awt.Font("Arial", 1, 12));
        seat10D.setBackground(new java.awt.Color(0xffffff));
        seat10D.setForeground(new java.awt.Color(0x222222));
        seat10D.setText("10D");
        seat10D.setHorizontalAlignment(0);
        seat10D.setOpaque(true);
        seat10D.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xddd6d4)));
        key = new javax.swing.JLabel();
        key.setFont(new java.awt.Font("Arial", 0, 13));
        key.setForeground(new java.awt.Color(0x696969));
        key.setText("Pink is your seat. Grey seats are booked.");
        cancel = new javax.swing.JButton();
        cancel.setFont(new java.awt.Font("Arial", 1, 14));
        cancel.setBackground(new java.awt.Color(0xffffff));
        cancel.setForeground(new java.awt.Color(0x222222));
        cancel.setText("Close");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup()
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(title, 302, 302, 302)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(subtitle, 302, 302, 302)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(front, 302, 302, 302)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat1A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat1B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat1C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat1D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat2A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat2B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat2C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat2D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat3A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat3B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat3C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat3D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat4A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat4B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat4C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat4D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat5A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat5B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat5C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat5D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat6A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat6B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat6C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat6D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat7A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat7B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat7C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat7D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat8A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat8B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat8C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat8D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat9A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat9B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat9C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat9D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(51, 51, 51)
                .addComponent(seat10A, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat10B, 36, 36, 36)
                .addGap(40, 40, 40)
                .addComponent(seat10C, 36, 36, 36)
                .addGap(4, 4, 4)
                .addComponent(seat10D, 36, 36, 36)
                .addGap(51, 51, 51)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(key, 302, 302, 302)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGap(198, 198, 198)
                .addComponent(cancel, 104, 104, 104)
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
                .addGroup(layout.createParallelGroup()
                    .addComponent(front, 20, 20, 20))
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat1A, 36, 36, 36)
                    .addComponent(seat1B, 36, 36, 36)
                    .addComponent(seat1C, 36, 36, 36)
                    .addComponent(seat1D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat2A, 36, 36, 36)
                    .addComponent(seat2B, 36, 36, 36)
                    .addComponent(seat2C, 36, 36, 36)
                    .addComponent(seat2D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat3A, 36, 36, 36)
                    .addComponent(seat3B, 36, 36, 36)
                    .addComponent(seat3C, 36, 36, 36)
                    .addComponent(seat3D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat4A, 36, 36, 36)
                    .addComponent(seat4B, 36, 36, 36)
                    .addComponent(seat4C, 36, 36, 36)
                    .addComponent(seat4D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat5A, 36, 36, 36)
                    .addComponent(seat5B, 36, 36, 36)
                    .addComponent(seat5C, 36, 36, 36)
                    .addComponent(seat5D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat6A, 36, 36, 36)
                    .addComponent(seat6B, 36, 36, 36)
                    .addComponent(seat6C, 36, 36, 36)
                    .addComponent(seat6D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat7A, 36, 36, 36)
                    .addComponent(seat7B, 36, 36, 36)
                    .addComponent(seat7C, 36, 36, 36)
                    .addComponent(seat7D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat8A, 36, 36, 36)
                    .addComponent(seat8B, 36, 36, 36)
                    .addComponent(seat8C, 36, 36, 36)
                    .addComponent(seat8D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat9A, 36, 36, 36)
                    .addComponent(seat9B, 36, 36, 36)
                    .addComponent(seat9C, 36, 36, 36)
                    .addComponent(seat9D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(seat10A, 36, 36, 36)
                    .addComponent(seat10B, 36, 36, 36)
                    .addComponent(seat10C, 36, 36, 36)
                    .addComponent(seat10D, 36, 36, 36))
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup()
                    .addComponent(key, 20, 20, 20))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup()
                    .addComponent(cancel, 40, 40, 40))
                .addGap(24, 24, 24)));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel subtitle;
    private javax.swing.JLabel front;
    private javax.swing.JLabel seat1A;
    private javax.swing.JLabel seat1B;
    private javax.swing.JLabel seat1C;
    private javax.swing.JLabel seat1D;
    private javax.swing.JLabel seat2A;
    private javax.swing.JLabel seat2B;
    private javax.swing.JLabel seat2C;
    private javax.swing.JLabel seat2D;
    private javax.swing.JLabel seat3A;
    private javax.swing.JLabel seat3B;
    private javax.swing.JLabel seat3C;
    private javax.swing.JLabel seat3D;
    private javax.swing.JLabel seat4A;
    private javax.swing.JLabel seat4B;
    private javax.swing.JLabel seat4C;
    private javax.swing.JLabel seat4D;
    private javax.swing.JLabel seat5A;
    private javax.swing.JLabel seat5B;
    private javax.swing.JLabel seat5C;
    private javax.swing.JLabel seat5D;
    private javax.swing.JLabel seat6A;
    private javax.swing.JLabel seat6B;
    private javax.swing.JLabel seat6C;
    private javax.swing.JLabel seat6D;
    private javax.swing.JLabel seat7A;
    private javax.swing.JLabel seat7B;
    private javax.swing.JLabel seat7C;
    private javax.swing.JLabel seat7D;
    private javax.swing.JLabel seat8A;
    private javax.swing.JLabel seat8B;
    private javax.swing.JLabel seat8C;
    private javax.swing.JLabel seat8D;
    private javax.swing.JLabel seat9A;
    private javax.swing.JLabel seat9B;
    private javax.swing.JLabel seat9C;
    private javax.swing.JLabel seat9D;
    private javax.swing.JLabel seat10A;
    private javax.swing.JLabel seat10B;
    private javax.swing.JLabel seat10C;
    private javax.swing.JLabel seat10D;
    private javax.swing.JLabel key;
    private javax.swing.JButton cancel;
    // End of variables declaration//GEN-END:variables
}
