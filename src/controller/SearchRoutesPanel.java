/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package controller;

import java.awt.*;
import javax.swing.*;
import view.*;

/**
 *
 * @author han
 */
public class SearchRoutesPanel extends javax.swing.JPanel {

    /**
     * Creates new form SearchRoutesPanel
     */
    public SearchRoutesPanel() {
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        for(var separator:new JSeparator[]{typeCardLine,priceCardLine,timeCardLine})
            { separator.setOpaque(true); separator.setBackground(new Color(0xebdeda)); }
        for(JButton chip:new JButton[]{chipOne,chipTwo}) {
            chip.setBorder(BorderFactory.createEmptyBorder());
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        Color line=new Color(0xebdeda);
        fromField.putClientProperty("JTextField.placeholderText","Starting point");
        toField.putClientProperty("JTextField.placeholderText","Destination");
        dateField.putClientProperty("JTextField.placeholderText","Select date (mm/dd/yyyy)");
        for(JTextField field:new JTextField[]{fromField,toField,dateField}) {
            field.setMargin(new Insets(4,11,4,11));
        }
        for(JCheckBox box:filters()) {
            box.putClientProperty("FlatLaf.style","icon.selectedBackground: #ff85a9; icon.selectedBorderColor: #ff85a9; icon.checkmarkColor: #222222");
            box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        timeSlider.putClientProperty("FlatLaf.style","thumbColor: #ed4779; trackValueColor: #ff85a9");
        for(JButton b:new JButton[]{searchButton,viewDetailsButton,viewMapButton,clearAllButton}) {
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.putClientProperty("FlatLaf.style","arc: 0");
        }
        clearAllButton.setText("<html><u>Clear all</u></html>");
        clearAllButton.setContentAreaFilled(false);
        clearAllButton.setBorderPainted(false);
        searchButton.setBorder(BorderFactory.createEmptyBorder());
        searchButton.setIcon(icon("search"));
        viewMapButton.setIcon(icon("map-pin"));
        resultsScroll.setBorder(BorderFactory.createLineBorder(line));
        resultsScroll.getViewport().setBackground(Color.WHITE);
        resultsTable.setRowHeight(45);
        resultsTable.setShowHorizontalLines(true);
        resultsTable.setGridColor(line);
        resultsTable.setSelectionBackground(new Color(0xffe3ea));
        resultsTable.setSelectionForeground(Color.BLACK);
        resultsTable.setFillsViewportHeight(true);
        var header=resultsTable.getTableHeader();
        header.setPreferredSize(new Dimension(0,38));
        header.setBackground(new Color(0xfbf3f0));
        header.setForeground(Color.DARK_GRAY);
        header.setFont(new Font("Segoe UI",Font.BOLD,13));
        header.setReorderingAllowed(false);
        javax.swing.table.DefaultTableCellRenderer heading=new javax.swing.table.DefaultTableCellRenderer();
        heading.setBackground(header.getBackground());
        heading.setForeground(new Color(0x686868));
        heading.setFont(header.getFont());
        heading.setBorder(BorderFactory.createEmptyBorder(0,12,0,4));
        header.setDefaultRenderer(heading);
        resultsTable.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int column) {
                super.getTableCellRendererComponent(table,value,selected,focus,row,column);
                setFont(table.getFont().deriveFont(column==0?Font.BOLD:Font.PLAIN));
                setBorder(BorderFactory.createEmptyBorder(0,10,0,4));
                setForeground(column==5?new Color(0xc61d54):new Color(0x232323));
                if(column==5) setFont(getFont().deriveFont(java.util.Map.of(
                        java.awt.font.TextAttribute.UNDERLINE,java.awt.font.TextAttribute.UNDERLINE_ON)));
                setToolTipText(String.valueOf(value));
                return this;
            }
        });
    }

    private Icon icon(String name) {
        var url=getClass().getResource("/images/"+name+"@2x.png");
        return url==null?null:new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(17,17,Image.SCALE_SMOOTH));
    }

    JCheckBox[] filters() {
        return new JCheckBox[]{busCheck,carCheck,microbusCheck,touristCheck,priceUnder500Check,
            price500to1000Check,price1000to2000Check,priceOver2000Check};
    }


    public void showFilters(boolean limited) {
        var active=new java.util.ArrayList<JCheckBox>();
        for(var box:filters()) if(box.isSelected()) active.add(box);
        var labels=new java.util.ArrayList<String>();
        for(var box:active) labels.add(box.getText());
        if(limited) labels.add(timeInfoLabel.getText());
        JButton[] chips={chipOne,chipTwo};
        for(int i=0;i<chips.length;i++) {
            JButton chip=chips[i];
            for(var listener:chip.getActionListeners()) chip.removeActionListener(listener);
            chip.setVisible(i<labels.size());
            if(i>=labels.size()) continue;
            chip.setText(labels.get(i)+"  ×");
            chip.setToolTipText("Remove "+labels.get(i));
            if(i<active.size()) {
                var box=active.get(i);
                chip.addActionListener(e->box.doClick());
            } else chip.addActionListener(e->timeSlider.setValue(timeSlider.getMaximum()));
        }
        extraCount.setText(labels.size()>2?"+"+(labels.size()-2)+" more":"");
        extraCount.setToolTipText(String.join(", ",labels));
        activeFiltersLabel.setText(labels.isEmpty()?"No filters":"Active filters");
    }

    public void status(String title, String detail) {
        recommendedTagLabel.setVisible(false);
        reasonLabel.setVisible(false);
        recRouteLabel.setText(title);
        recInfoLabel.setText(detail);
        recStopsLabel.setText("");
        viaLabel.setText("");
        recPriceLabel.setText("");
        viewDetailsButton.setEnabled(false);
        viewDetailsButton.setVisible(false);
        viewMapButton.setEnabled(false);
        viewMapButton.setVisible(false);
        moreLabel.setVisible(false);
        resultsScroll.setVisible(false);
    }

    public void showTrips(int count, String via) {
        viaLabel.setText(via);
        viaLabel.setToolTipText(via.isBlank()?null:via);
        viewDetailsButton.setVisible(true);
        viewMapButton.setVisible(true);
        resultsScroll.setVisible(count>0);
        moreLabel.setVisible(count>0);
        int[] widths={235,115,145,90,105,90};
        for(int i=0;i<widths.length;i++)
            resultsTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setBackground(new java.awt.Color(0xfff7f5));
        subtitleLabel = new javax.swing.JLabel();
        subtitleLabel.setForeground(new java.awt.Color(0x686868));
        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 14));
        subtitleLabel.setText("Search, filter and compare trips. Log in only when you are ready to book.");
        searchCard = new javax.swing.JPanel();
        searchCard.setBackground(new java.awt.Color(0xffffff));
        searchCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xebdeda),1));
        fromLabel = new javax.swing.JLabel();
        fromLabel.setForeground(new java.awt.Color(0x232323));
        fromLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        fromLabel.setText("From");
        fromField = new javax.swing.JTextField();
        fromField.setBackground(new java.awt.Color(0xffffff));
        fromField.setForeground(new java.awt.Color(0x232323));
        fromField.setFont(new java.awt.Font("Segoe UI", 0, 15));
        toLabel = new javax.swing.JLabel();
        toLabel.setForeground(new java.awt.Color(0x232323));
        toLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        toLabel.setText("To");
        toField = new javax.swing.JTextField();
        toField.setBackground(new java.awt.Color(0xffffff));
        toField.setForeground(new java.awt.Color(0x232323));
        toField.setFont(new java.awt.Font("Segoe UI", 0, 15));
        dateLabel = new javax.swing.JLabel();
        dateLabel.setForeground(new java.awt.Color(0x232323));
        dateLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        dateLabel.setText("Date");
        dateField = new javax.swing.JTextField();
        dateField.setBackground(new java.awt.Color(0xffffff));
        dateField.setForeground(new java.awt.Color(0x232323));
        dateField.setFont(new java.awt.Font("Segoe UI", 0, 15));
        searchButton = new javax.swing.JButton();
        searchButton.setBackground(new java.awt.Color(0xff85a9));
        searchButton.setForeground(new java.awt.Color(0x232323));
        searchButton.setFont(new java.awt.Font("Segoe UI", 1, 15));
        searchButton.setText("Search");
        javax.swing.GroupLayout searchCardLayout = new javax.swing.GroupLayout(searchCard);
        searchCard.setLayout(searchCardLayout);
        searchCardLayout.setHorizontalGroup(searchCardLayout.createParallelGroup()
            .addGroup(searchCardLayout.createSequentialGroup().addGap(4).addGap(14)
            .addGroup(searchCardLayout.createParallelGroup()
            .addComponent(fromLabel, 0, 270, 32767)
            .addComponent(fromField, 0, 270, 32767)).addGap(14)
            .addGroup(searchCardLayout.createParallelGroup()
            .addComponent(toLabel, 0, 270, 32767)
            .addComponent(toField, 0, 270, 32767)).addGap(14)
            .addGroup(searchCardLayout.createParallelGroup()
            .addComponent(dateLabel, 0, 270, 32767)
            .addComponent(dateField, 0, 270, 32767)).addGap(14)
            .addComponent(searchButton, 136, 136, 136).addGap(18)));
        searchCardLayout.setVerticalGroup(searchCardLayout.createParallelGroup()
            .addGroup(searchCardLayout.createSequentialGroup().addGap(8)
            .addGroup(searchCardLayout.createParallelGroup()
            .addComponent(fromLabel, 20, 20, 20)
            .addComponent(toLabel, 20, 20, 20)
            .addComponent(dateLabel, 20, 20, 20)).addGap(3)
            .addGroup(searchCardLayout.createParallelGroup()
            .addComponent(fromField, 40, 40, 40)
            .addComponent(toField, 40, 40, 40)
            .addComponent(dateField, 40, 40, 40)
            .addComponent(searchButton, 40, 40, 40)).addGap(11)));
        typeCard = new javax.swing.JPanel();
        typeCard.setBackground(new java.awt.Color(0xffffff));
        typeCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xebdeda),1));
        filtersLabel = new javax.swing.JLabel();
        filtersLabel.setForeground(new java.awt.Color(0x232323));
        filtersLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        filtersLabel.setText("Filters");
        typeCardLine = new javax.swing.JSeparator();
        busCheck = new javax.swing.JCheckBox();
        busCheck.setBackground(new java.awt.Color(0xffffff));
        busCheck.setForeground(new java.awt.Color(0x232323));
        busCheck.setFont(new java.awt.Font("Segoe UI", 0, 14));
        busCheck.setText("Bus");
        carCheck = new javax.swing.JCheckBox();
        carCheck.setBackground(new java.awt.Color(0xffffff));
        carCheck.setForeground(new java.awt.Color(0x232323));
        carCheck.setFont(new java.awt.Font("Segoe UI", 0, 14));
        carCheck.setText("Car");
        microbusCheck = new javax.swing.JCheckBox();
        microbusCheck.setBackground(new java.awt.Color(0xffffff));
        microbusCheck.setForeground(new java.awt.Color(0x232323));
        microbusCheck.setFont(new java.awt.Font("Segoe UI", 0, 14));
        microbusCheck.setText("Microbus");
        touristCheck = new javax.swing.JCheckBox();
        touristCheck.setBackground(new java.awt.Color(0xffffff));
        touristCheck.setForeground(new java.awt.Color(0x232323));
        touristCheck.setFont(new java.awt.Font("Segoe UI", 0, 14));
        touristCheck.setText("Tourist coach");
        javax.swing.GroupLayout typeCardLayout = new javax.swing.GroupLayout(typeCard);
        typeCard.setLayout(typeCardLayout);
        typeCardLayout.setHorizontalGroup(typeCardLayout.createParallelGroup()
            .addGroup(typeCardLayout.createSequentialGroup().addGap(17)
            .addGroup(typeCardLayout.createParallelGroup()
            .addComponent(filtersLabel, 0, 190, 32767)
            .addComponent(busCheck, 0, 190, 32767)
            .addComponent(carCheck, 0, 190, 32767)
            .addComponent(microbusCheck, 0, 190, 32767)
            .addComponent(touristCheck, 0, 190, 32767)).addGap(15))
            .addComponent(typeCardLine, 0, 222, 32767));
        typeCardLayout.setVerticalGroup(typeCardLayout.createParallelGroup()
            .addGroup(typeCardLayout.createSequentialGroup()
            .addComponent(filtersLabel, 34, 34, 34)
            .addComponent(typeCardLine, 1, 1, 1).addGap(5)
            .addComponent(busCheck, 25, 25, 25)
            .addComponent(carCheck, 25, 25, 25)
            .addComponent(microbusCheck, 25, 25, 25)
            .addComponent(touristCheck, 25, 25, 25).addGap(8)));
        priceCard = new javax.swing.JPanel();
        priceCard.setBackground(new java.awt.Color(0xffffff));
        priceCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xebdeda),1));
        priceLabel = new javax.swing.JLabel();
        priceLabel.setForeground(new java.awt.Color(0x232323));
        priceLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        priceLabel.setText("Price range");
        priceCardLine = new javax.swing.JSeparator();
        priceUnder500Check = new javax.swing.JCheckBox();
        priceUnder500Check.setBackground(new java.awt.Color(0xffffff));
        priceUnder500Check.setForeground(new java.awt.Color(0x232323));
        priceUnder500Check.setFont(new java.awt.Font("Segoe UI", 0, 14));
        priceUnder500Check.setText("Under Rs 500");
        price500to1000Check = new javax.swing.JCheckBox();
        price500to1000Check.setBackground(new java.awt.Color(0xffffff));
        price500to1000Check.setForeground(new java.awt.Color(0x232323));
        price500to1000Check.setFont(new java.awt.Font("Segoe UI", 0, 14));
        price500to1000Check.setText("Rs 500 – 1,000");
        price1000to2000Check = new javax.swing.JCheckBox();
        price1000to2000Check.setBackground(new java.awt.Color(0xffffff));
        price1000to2000Check.setForeground(new java.awt.Color(0x232323));
        price1000to2000Check.setFont(new java.awt.Font("Segoe UI", 0, 14));
        price1000to2000Check.setText("Rs 1,000 – 2,000");
        priceOver2000Check = new javax.swing.JCheckBox();
        priceOver2000Check.setBackground(new java.awt.Color(0xffffff));
        priceOver2000Check.setForeground(new java.awt.Color(0x232323));
        priceOver2000Check.setFont(new java.awt.Font("Segoe UI", 0, 14));
        priceOver2000Check.setText("Over Rs 2,000");
        javax.swing.GroupLayout priceCardLayout = new javax.swing.GroupLayout(priceCard);
        priceCard.setLayout(priceCardLayout);
        priceCardLayout.setHorizontalGroup(priceCardLayout.createParallelGroup()
            .addGroup(priceCardLayout.createSequentialGroup().addGap(17)
            .addGroup(priceCardLayout.createParallelGroup()
            .addComponent(priceLabel, 0, 190, 32767)
            .addComponent(priceUnder500Check, 0, 190, 32767)
            .addComponent(price500to1000Check, 0, 190, 32767)
            .addComponent(price1000to2000Check, 0, 190, 32767)
            .addComponent(priceOver2000Check, 0, 190, 32767)).addGap(15))
            .addComponent(priceCardLine, 0, 222, 32767));
        priceCardLayout.setVerticalGroup(priceCardLayout.createParallelGroup()
            .addGroup(priceCardLayout.createSequentialGroup()
            .addComponent(priceLabel, 34, 34, 34)
            .addComponent(priceCardLine, 1, 1, 1).addGap(5)
            .addComponent(priceUnder500Check, 25, 25, 25)
            .addComponent(price500to1000Check, 25, 25, 25)
            .addComponent(price1000to2000Check, 25, 25, 25)
            .addComponent(priceOver2000Check, 25, 25, 25).addGap(8)));
        timeCard = new javax.swing.JPanel();
        timeCard.setBackground(new java.awt.Color(0xffffff));
        timeCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xebdeda),1));
        timeLabel = new javax.swing.JLabel();
        timeLabel.setForeground(new java.awt.Color(0x232323));
        timeLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        timeLabel.setText("Departure time");
        timeCardLine = new javax.swing.JSeparator();
        timeSlider = new javax.swing.JSlider();
        timeSlider.setBackground(new java.awt.Color(0xffffff));
        timeSlider.setForeground(new java.awt.Color(0xff85a9));
        timeSlider.setFont(new java.awt.Font("Segoe UI", 0, 14));
        timeSlider.setMaximum(22);
        timeSlider.setMinimum(6);
        timeSlider.setValue(22);
        timeRangeLabel = new javax.swing.JLabel();
        timeRangeLabel.setForeground(new java.awt.Color(0x686868));
        timeRangeLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        timeRangeLabel.setText("6 AM                         10 PM");
        timeInfoLabel = new javax.swing.JLabel();
        timeInfoLabel.setForeground(new java.awt.Color(0x232323));
        timeInfoLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        timeInfoLabel.setText("Any departure time");
        javax.swing.GroupLayout timeCardLayout = new javax.swing.GroupLayout(timeCard);
        timeCard.setLayout(timeCardLayout);
        timeCardLayout.setHorizontalGroup(timeCardLayout.createParallelGroup()
            .addGroup(timeCardLayout.createSequentialGroup().addGap(17)
            .addGroup(timeCardLayout.createParallelGroup()
            .addComponent(timeLabel, 0, 190, 32767)
            .addComponent(timeSlider, 0, 190, 32767)
            .addComponent(timeRangeLabel, 0, 190, 32767)
            .addComponent(timeInfoLabel, 0, 190, 32767)).addGap(15))
            .addComponent(timeCardLine, 0, 222, 32767));
        timeCardLayout.setVerticalGroup(timeCardLayout.createParallelGroup()
            .addGroup(timeCardLayout.createSequentialGroup()
            .addComponent(timeLabel, 34, 34, 34)
            .addComponent(timeCardLine, 1, 1, 1).addGap(5)
            .addComponent(timeSlider, 26, 26, 26)
            .addComponent(timeRangeLabel, 22, 22, 22)
            .addComponent(timeInfoLabel, 28, 28, 28).addGap(8)));
        activeFiltersLabel = new javax.swing.JLabel();
        activeFiltersLabel.setForeground(new java.awt.Color(0x686868));
        activeFiltersLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        activeFiltersLabel.setText("Active filters");
        chipOne = new javax.swing.JButton();
        chipOne.setBackground(new java.awt.Color(0xf0e9e7));
        chipOne.setForeground(new java.awt.Color(0x232323));
        chipOne.setFont(new java.awt.Font("Segoe UI", 1, 13));
        chipOne.setText("Car  ×");
        chipTwo = new javax.swing.JButton();
        chipTwo.setBackground(new java.awt.Color(0xf0e9e7));
        chipTwo.setForeground(new java.awt.Color(0x232323));
        chipTwo.setFont(new java.awt.Font("Segoe UI", 1, 13));
        chipTwo.setText("Rs 500 – 1,000  ×");
        extraCount = new javax.swing.JLabel();
        extraCount.setForeground(new java.awt.Color(0x686868));
        extraCount.setFont(new java.awt.Font("Segoe UI", 0, 13));
        extraCount.setText("");
        clearAllButton = new javax.swing.JButton();
        clearAllButton.setBackground(new java.awt.Color(0xffffff));
        clearAllButton.setForeground(new java.awt.Color(0x232323));
        clearAllButton.setFont(new java.awt.Font("Segoe UI", 1, 15));
        clearAllButton.setText("Clear all");
        recommendation = new javax.swing.JPanel();
        recommendation.setBackground(new java.awt.Color(0xffffff));
        recommendation.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xff85a9),2));
        recommendedTagLabel = new javax.swing.JLabel();
        recommendedTagLabel.setBackground(new java.awt.Color(0xffe3ea));
        recommendedTagLabel.setForeground(new java.awt.Color(0x232323));
        recommendedTagLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        recommendedTagLabel.setText("  Recommended");
        recommendedTagLabel.setOpaque(true);
        reasonLabel = new javax.swing.JLabel();
        reasonLabel.setForeground(new java.awt.Color(0x686868));
        reasonLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        reasonLabel.setText("Fastest route with the fewest stops");
        recRouteLabel = new javax.swing.JLabel();
        recRouteLabel.setForeground(new java.awt.Color(0x232323));
        recRouteLabel.setFont(new java.awt.Font("Segoe UI", 1, 20));
        recRouteLabel.setText("Kathmandu → Pokhara");
        recInfoLabel = new javax.swing.JLabel();
        recInfoLabel.setForeground(new java.awt.Color(0x232323));
        recInfoLabel.setFont(new java.awt.Font("Segoe UI", 0, 14));
        recInfoLabel.setText("Departs 6:30 AM     ·     6h 30m");
        recStopsLabel = new javax.swing.JLabel();
        recStopsLabel.setForeground(new java.awt.Color(0x232323));
        recStopsLabel.setFont(new java.awt.Font("Segoe UI", 0, 14));
        recStopsLabel.setText("4 stops");
        viaLabel = new javax.swing.JLabel();
        viaLabel.setForeground(new java.awt.Color(0x686868));
        viaLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        viaLabel.setText("Mugling   ·   Damauli   ·   Dumre   ·   Bandipur");
        recPriceLabel = new javax.swing.JLabel();
        recPriceLabel.setForeground(new java.awt.Color(0x232323));
        recPriceLabel.setFont(new java.awt.Font("Segoe UI", 1, 21));
        recPriceLabel.setText("Rs 1,000");
        viewDetailsButton = new javax.swing.JButton();
        viewDetailsButton.setBackground(new java.awt.Color(0xffffff));
        viewDetailsButton.setForeground(new java.awt.Color(0x232323));
        viewDetailsButton.setFont(new java.awt.Font("Segoe UI", 1, 15));
        viewDetailsButton.setText("View Details");
        javax.swing.GroupLayout recommendationLayout = new javax.swing.GroupLayout(recommendation);
        recommendation.setLayout(recommendationLayout);
        recommendationLayout.setHorizontalGroup(recommendationLayout.createParallelGroup()
            .addGroup(recommendationLayout.createSequentialGroup().addGap(18)
            .addGroup(recommendationLayout.createParallelGroup()
            .addGroup(recommendationLayout.createSequentialGroup()
            .addComponent(recommendedTagLabel, 111, 111, 111).addGap(10)
            .addComponent(reasonLabel, 0, 310, 32767))
            .addComponent(recRouteLabel, 0, 470, 32767)
            .addGroup(recommendationLayout.createSequentialGroup()
            .addComponent(recInfoLabel, 315, 315, 315).addGap(10)
            .addComponent(recStopsLabel, 0, 90, 32767))
            .addComponent(viaLabel, 0, 470, 32767)).addGap(14)
            .addGroup(recommendationLayout.createParallelGroup()
            .addComponent(recPriceLabel, 140, 140, 140)
            .addComponent(viewDetailsButton, 140, 140, 140)).addGap(18)));
        recommendationLayout.setVerticalGroup(recommendationLayout.createParallelGroup()
            .addGroup(recommendationLayout.createSequentialGroup().addGap(10)
            .addGroup(recommendationLayout.createParallelGroup()
            .addGroup(recommendationLayout.createSequentialGroup()
            .addGroup(recommendationLayout.createParallelGroup()
            .addComponent(recommendedTagLabel, 22, 22, 22)
            .addComponent(reasonLabel, 22, 22, 22)).addGap(4)
            .addComponent(recRouteLabel, 28, 28, 28).addGap(3)
            .addGroup(recommendationLayout.createParallelGroup()
            .addComponent(recInfoLabel, 21, 21, 21)
            .addComponent(recStopsLabel, 21, 21, 21)).addGap(3)
            .addComponent(viaLabel, 21, 21, 21))
            .addGroup(recommendationLayout.createSequentialGroup().addGap(10)
            .addComponent(recPriceLabel, 32, 32, 32).addGap(7)
            .addComponent(viewDetailsButton, 40, 40, 40))).addGap(10)));
        moreLabel = new javax.swing.JLabel();
        moreLabel.setForeground(new java.awt.Color(0x232323));
        moreLabel.setFont(new java.awt.Font("Segoe UI", 1, 15));
        moreLabel.setText("More trips on this route");
        resultsScroll = new javax.swing.JScrollPane();
        resultsTable = new javax.swing.JTable();
        resultsTable.setBackground(new java.awt.Color(0xffffff));
        resultsTable.setForeground(new java.awt.Color(0x232323));
        resultsTable.setFont(new java.awt.Font("Segoe UI", 0, 14));
        resultsTable.setModel(new javax.swing.table.DefaultTableModel(new String[]{"Route","Departure","Vehicle","Seats","Price","Details"},0) { public boolean isCellEditable(int row,int col) { return false; } });
        resultsScroll.setViewportView(resultsTable);
        viewMapButton = new javax.swing.JButton();
        viewMapButton.setBackground(new java.awt.Color(0xffffff));
        viewMapButton.setForeground(new java.awt.Color(0x232323));
        viewMapButton.setFont(new java.awt.Font("Segoe UI", 1, 15));
        viewMapButton.setText("View on map");
        javax.swing.GroupLayout thisLayout = new javax.swing.GroupLayout(this);
        this.setLayout(thisLayout);
        thisLayout.setHorizontalGroup(thisLayout.createParallelGroup()
            .addComponent(subtitleLabel, 0, 1144, 32767)
            .addComponent(searchCard, 0, 1144, 32767)
            .addGroup(thisLayout.createSequentialGroup()
            .addGroup(thisLayout.createParallelGroup()
            .addComponent(typeCard, 228, 228, 228)
            .addComponent(priceCard, 228, 228, 228)
            .addComponent(timeCard, 228, 228, 228)).addGap(19)
            .addGroup(thisLayout.createParallelGroup()
            .addGroup(thisLayout.createSequentialGroup()
            .addComponent(activeFiltersLabel, 101, 101, 101)
            .addComponent(chipOne, 142, 142, 142).addGap(8)
            .addComponent(chipTwo, 142, 142, 142).addGap(8)
            .addComponent(extraCount, 0, 391, 32767)
            .addComponent(clearAllButton, 105, 105, 105))
            .addComponent(recommendation, 0, 897, 32767)
            .addComponent(moreLabel, 0, 897, 32767)
            .addComponent(resultsScroll, 0, 897, 32767)
            .addComponent(viewMapButton, 0, 897, 32767))));
        thisLayout.setVerticalGroup(thisLayout.createParallelGroup()
            .addGroup(thisLayout.createSequentialGroup()
            .addComponent(subtitleLabel, 20, 20, 20).addGap(6)
            .addComponent(searchCard, 84, 84, 84).addGap(10)
            .addGroup(thisLayout.createParallelGroup()
            .addGroup(thisLayout.createSequentialGroup()
            .addComponent(typeCard, 148, 148, 148).addGap(9)
            .addComponent(priceCard, 148, 148, 148).addGap(9)
            .addComponent(timeCard, 124, 124, 124))
            .addGroup(thisLayout.createSequentialGroup()
            .addGroup(thisLayout.createParallelGroup()
            .addComponent(activeFiltersLabel, 26, 26, 26)
            .addComponent(chipOne, 26, 26, 26)
            .addComponent(chipTwo, 26, 26, 26)
            .addComponent(extraCount, 26, 26, 26)
            .addComponent(clearAllButton, 26, 26, 26)).addGap(7)
            .addComponent(recommendation, 126, 126, 126).addGap(8)
            .addComponent(moreLabel, 23, 23, 23).addGap(6)
            .addComponent(resultsScroll, 0, 192, 32767).addGap(10)
            .addComponent(viewMapButton, 40, 40, 40)))));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JPanel searchCard;
    private javax.swing.JLabel fromLabel;
    private javax.swing.JTextField fromField;
    private javax.swing.JLabel toLabel;
    private javax.swing.JTextField toField;
    private javax.swing.JLabel dateLabel;
    private javax.swing.JTextField dateField;
    private javax.swing.JButton searchButton;
    private javax.swing.JPanel typeCard;
    private javax.swing.JLabel filtersLabel;
    private javax.swing.JSeparator typeCardLine;
    private javax.swing.JCheckBox busCheck;
    private javax.swing.JCheckBox carCheck;
    private javax.swing.JCheckBox microbusCheck;
    private javax.swing.JCheckBox touristCheck;
    private javax.swing.JPanel priceCard;
    private javax.swing.JLabel priceLabel;
    private javax.swing.JSeparator priceCardLine;
    private javax.swing.JCheckBox priceUnder500Check;
    private javax.swing.JCheckBox price500to1000Check;
    private javax.swing.JCheckBox price1000to2000Check;
    private javax.swing.JCheckBox priceOver2000Check;
    private javax.swing.JPanel timeCard;
    private javax.swing.JLabel timeLabel;
    private javax.swing.JSeparator timeCardLine;
    private javax.swing.JSlider timeSlider;
    private javax.swing.JLabel timeRangeLabel;
    private javax.swing.JLabel timeInfoLabel;
    private javax.swing.JLabel activeFiltersLabel;
    private javax.swing.JButton chipOne;
    private javax.swing.JButton chipTwo;
    private javax.swing.JLabel extraCount;
    private javax.swing.JButton clearAllButton;
    private javax.swing.JPanel recommendation;
    private javax.swing.JLabel recommendedTagLabel;
    private javax.swing.JLabel reasonLabel;
    private javax.swing.JLabel recRouteLabel;
    private javax.swing.JLabel recInfoLabel;
    private javax.swing.JLabel recStopsLabel;
    private javax.swing.JLabel viaLabel;
    private javax.swing.JLabel recPriceLabel;
    private javax.swing.JButton viewDetailsButton;
    private javax.swing.JLabel moreLabel;
    private javax.swing.JScrollPane resultsScroll;
    private javax.swing.JTable resultsTable;
    private javax.swing.JButton viewMapButton;
    // End of variables declaration//GEN-END:variables

    public javax.swing.JLabel getSubtitleLabel() {
        return subtitleLabel;
    }

    public javax.swing.JTextField getFromField() {
        return fromField;
    }

    public javax.swing.JTextField getToField() {
        return toField;
    }

    public javax.swing.JTextField getDateField() {
        return dateField;
    }

    public javax.swing.JButton getSearchButton() {
        return searchButton;
    }

    public javax.swing.JCheckBox getBusCheck() {
        return busCheck;
    }

    public javax.swing.JCheckBox getCarCheck() {
        return carCheck;
    }

    public javax.swing.JCheckBox getMicrobusCheck() {
        return microbusCheck;
    }

    public javax.swing.JCheckBox getTouristCheck() {
        return touristCheck;
    }

    public javax.swing.JCheckBox getPriceUnder500Check() {
        return priceUnder500Check;
    }

    public javax.swing.JCheckBox getPrice500to1000Check() {
        return price500to1000Check;
    }

    public javax.swing.JCheckBox getPrice1000to2000Check() {
        return price1000to2000Check;
    }

    public javax.swing.JCheckBox getPriceOver2000Check() {
        return priceOver2000Check;
    }

    public javax.swing.JSlider getTimeSlider() {
        return timeSlider;
    }

    public javax.swing.JLabel getTimeInfoLabel() {
        return timeInfoLabel;
    }

    public javax.swing.JLabel getActiveFiltersLabel() {
        return activeFiltersLabel;
    }

    public javax.swing.JButton getClearAllButton() {
        return clearAllButton;
    }

    public javax.swing.JLabel getRecommendedTagLabel() {
        return recommendedTagLabel;
    }

    public javax.swing.JLabel getReasonLabel() {
        return reasonLabel;
    }

    public javax.swing.JLabel getRecRouteLabel() {
        return recRouteLabel;
    }

    public javax.swing.JLabel getRecInfoLabel() {
        return recInfoLabel;
    }

    public javax.swing.JLabel getRecStopsLabel() {
        return recStopsLabel;
    }

    public javax.swing.JLabel getRecPriceLabel() {
        return recPriceLabel;
    }

    public javax.swing.JButton getViewDetailsButton() {
        return viewDetailsButton;
    }

    public javax.swing.JLabel getMoreLabel() {
        return moreLabel;
    }

    public javax.swing.JTable getResultsTable() {
        return resultsTable;
    }

    public javax.swing.JButton getViewMapButton() {
        return viewMapButton;
    }
}
