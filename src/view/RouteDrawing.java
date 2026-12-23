package view;

import dao.RouteFareDao.Stop;
import java.awt.*;
import java.util.List;
import javax.swing.JPanel;

/** Coordinates are samples for GUI Builder until the selected route is loaded. */
public class RouteDrawing extends JPanel {
    private List<Stop> stops=List.of(
        new Stop(1,"Kathmandu","",0,27.70,85.32),
        new Stop(2,"Mugling","",150,27.86,84.56),
        new Stop(3,"Damauli","",225,27.98,84.27),
        new Stop(4,"Dumre","",270,27.96,84.41),
        new Stop(5,"Pokhara","",390,28.21,83.99));

    public RouteDrawing() {
        setPreferredSize(new Dimension(596,300));
        setBackground(new Color(251,244,241));
    }

    void display(List<Stop> data) {
        stops=data;
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        var lon=stops.stream().mapToDouble(Stop::lng).summaryStatistics();
        var lat=stops.stream().mapToDouble(Stop::lat).summaryStatistics();
        double width=Math.max(.000001,lon.getMax()-lon.getMin());
        double height=Math.max(.000001,lat.getMax()-lat.getMin());
        Polygon path=new Polygon();
        for(Stop stop:stops) {
            int x=65+(int)((stop.lng()-lon.getMin())/width*(getWidth()-130));
            int y=52+(int)((lat.getMax()-stop.lat())/height*(getHeight()-104));
            path.addPoint(x,y);
        }
        g.setStroke(new BasicStroke(3));
        g.setColor(RoutePopup.PINK);
        g.drawPolyline(path.xpoints,path.ypoints,path.npoints);
        for(int i=0;i<stops.size();i++) {
            int x=path.xpoints[i],y=path.ypoints[i];
            String name=stops.get(i).name();
            g.setColor(i==0||i==stops.size()-1?RoutePopup.PINK:Color.WHITE);
            g.fillOval(x-7,y-7,14,14);
            g.setColor(RoutePopup.PINK);
            g.drawOval(x-7,y-7,14,14);
            g.setColor(Color.BLACK);
            int left=Math.max(5,Math.min(x+9,getWidth()-g.getFontMetrics().stringWidth(name)-6));
            g.drawString(name,left,y+(i%2==0?22:-14));
        }
        g.dispose();
    }
}
