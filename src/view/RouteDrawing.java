package view;

import dao.RouteFareDao.*;
import java.awt.*;
import javax.swing.*;

final class RouteDrawing extends JPanel {
    private final Details route;
    private final boolean map;
    private final Fare departure;

    RouteDrawing(Details route,boolean map,Fare departure) {
        this.route=route;
        this.map=map;
        this.departure=departure;
        setPreferredSize(new Dimension(350, map?300:route.stops().size()*54));
        setBackground(map?new Color(251,244,241):Color.WHITE);
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        var stops=route.stops();
        double west=0,south=0,width=1,height=1;
        if(map) {
            var lon=stops.stream().mapToDouble(Stop::lng).summaryStatistics();
            var lat=stops.stream().mapToDouble(Stop::lat).summaryStatistics();
            west=lon.getMin();
            south=lat.getMin();
            width=Math.max(.000001,lon.getMax()-west);
            height=Math.max(.000001,lat.getMax()-south);
        }
        int px=0,py=0;
        g.setStroke(new BasicStroke(map?3:1));
        for(int i=0;i<stops.size();i++) {
            var s=stops.get(i);
            boolean end=i==0 || i==stops.size()-1;
            int x=map?65+(int)((s.lng()-west)/width*(getWidth()-130)):96;
            int y=map?getHeight()-52-(int)((s.lat()-south)/height*(getHeight()-104)):18+i*54;
            g.setColor(RoutePopup.PINK);
            if(i>0) g.drawLine(px,py,x,y);
            px=x;
            py=y;
        }
        for(int i=0;i<stops.size();i++) {
            var s=stops.get(i);
            boolean end=i==0 || i==stops.size()-1;
            int x=map?65+(int)((s.lng()-west)/width*(getWidth()-130)):96;
            int y=map?getHeight()-52-(int)((s.lat()-south)/height*(getHeight()-104)):18+i*54;
            g.setColor(end?RoutePopup.PINK:Color.WHITE);
            g.fillOval(x-7,y-7,14,14);
            g.setColor(RoutePopup.PINK);
            g.drawOval(x-7,y-7,14,14);
            g.setColor(Color.BLACK);
            g.setFont(new Font("Segoe UI",end&&!map?Font.BOLD:Font.PLAIN,13));
            if(map) {
                int left=Math.max(5,Math.min(x+9,getWidth()-g.getFontMetrics().stringWidth(s.name())-6));
                g.drawString(s.name(),left,y+(i%2==0?22:-14));
            } else {
                g.drawString(s.name(),118,y+4);
                g.setFont(new Font("Segoe UI",Font.BOLD,13));
                g.drawString(departure==null?"+"+s.minutes()+" min":RoutePopup.TIME.format(departure.time().plusMinutes(s.minutes())),4,y+4);
                g.setColor(Color.DARK_GRAY);
                g.setFont(new Font("Segoe UI",Font.PLAIN,12));
                String label=i==0?"Boarding point":end?"Final stop":"";
                g.drawString(label+(!label.isEmpty()&&!s.note().isBlank()?" · ":"")+s.note(),118,y+22);
            }
        }
        g.dispose();
    }
}
