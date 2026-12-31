package view;

import dao.RouteFareDao;
import dao.RouteFareDao.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.IntConsumer;
import javax.swing.*;

public final class RoutePopup {
    public enum Page { DETAILS, STOPS, MAP, FULL }
    record Controls(JPanel panel, JLabel title, JLabel subtitle, JButton close, JButton action,
                    DetailFields details, StopList stops, RouteDrawing drawing) {}
    record DetailFields(JLabel distance, JLabel duration, JLabel departure, JLabel fare,
                        JButton stops, JButton map, JPanel extra, java.util.List<FareFields> rows) {}
    record FareFields(JToggleButton vehicle, JLabel seats, JLabel price) {
        void hide() {
            vehicle.setVisible(false);
            seats.setVisible(false);
            price.setVisible(false);
        }

        void display(Fare fare, boolean selected) {
            vehicle.putClientProperty("html.disable",true);
            vehicle.setText(fare.type());
            vehicle.setSelected(selected && fare.available());
            vehicle.putClientProperty("fare",fare);
            vehicle.putClientProperty("FlatLaf.style","selectedBackground: #ffe3ea");
            seats.setText(fare.total()+" seats · "+fare.left()+" left · "+TIME.format(fare.time()));
            seats.setToolTipText(seats.getText());
            price.setText(fare.available()?money(fare.price()):"Unavailable");
            MouseAdapter click=new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { vehicle.doClick(); }
            };
            seats.addMouseListener(click);
            price.addMouseListener(click);
        }
    }
    record StopList(JPanel extra, java.util.List<StopFields> rows) {}
    record StopFields(JLabel time, JLabel marker, JLabel station, JLabel line, JLabel note) {
        void hide() {
            for(JLabel field:new JLabel[]{time,marker,station,line,note}) field.setVisible(false);
        }
        void display(Stop stop, Fare fare, int index, int count) {
            time.setText(fare==null?"+"+stop.minutes()+" min":TIME.format(fare.time().plusMinutes(stop.minutes())));
            String label=index==0?"Boarding point":index==count-1?"Final stop":"";
            marker.setText(label.isEmpty()?"○":"●");
            if(index==count-1) line.setText("");
            station.putClientProperty("html.disable",true);
            note.putClientProperty("html.disable",true);
            station.setText(stop.name());
            note.setText(label+(!label.isEmpty() && !stop.note().isBlank()?" · ":"")+stop.note());
            note.setToolTipText(note.getText());
        }
    }
    static final Color PINK=new Color(255,133,168), PALE=new Color(255,228,234);
    static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("h:mm a",Locale.ENGLISH);
    private final int route,preferred;
    private final LocalDate date;
    private final boolean featured;
    private final Runnable login;
    private final IntConsumer select;
    private final Page page;
    private final Controls ui;
    private final JDialog dialog;
    private final JPanel shade;
    private JComponent visible;
    private Fare chosen;

    public RoutePopup(Component owner,int route,LocalDate date,int trip,boolean featured,Page page,Runnable login,IntConsumer select) {
        this.route=route;
        this.date=date;
        this.preferred=trip;
        this.featured=featured;
        this.page=page;
        this.login=login;
        this.select=select;
        ui=switch(page) {
            case MAP -> new RouteMapPopup().controls();
            case STOPS -> new RouteStopsPopup().controls();
            case FULL -> new VehicleFullPopup().controls();
            case DETAILS -> RouteFareDao.access().management()?new AdminRoutePopup().controls():new RouteFarePopup().controls();
        };
        Window window=SwingUtilities.getWindowAncestor(owner);
        dialog=new JDialog(window,Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        shade=new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(0,0,0,98));
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        shade.setOpaque(false);

        shade.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if(visible!=null && !visible.getBounds().contains(e.getPoint())) dialog.dispose();
            }
        });
        dialog.setContentPane(shade);
        if(window.getGraphicsConfiguration().getDevice().isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT))
            dialog.setBackground(new Color(0,0,0,0));
        else shade.setBackground(Color.LIGHT_GRAY);
        dialog.setBounds(window.getBounds());
        ui.close().addActionListener(e->dialog.dispose());
        dialog.getRootPane().registerKeyboardAction(e->dialog.dispose(),KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        ui.title().putClientProperty("html.disable",true);
        ui.subtitle().putClientProperty("html.disable",true);
    }

    private void present(JComponent panel) {
        shade.removeAll();
        visible=panel;
        // Recalculate GroupLayout after binding more rows than the design sample.
        panel.invalidate();
        Dimension size=panel.getPreferredSize();
        int height=Math.max(160,dialog.getHeight()-36);
        int width=Math.max(220,dialog.getWidth()-36);
        if(size.height>height || size.width>width) {
            JScrollPane scroll=new JScrollPane(panel);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(24);
            scroll.setPreferredSize(new Dimension(Math.min(width,size.width+22),Math.min(height,size.height+22)));
            visible=scroll;
        }
        shade.add(visible);
        shade.revalidate();
        shade.repaint();
    }

    private void showState(String message,Runnable retry) {
        RouteStatePanel state=new RouteStatePanel(message,retry,dialog::dispose);
        state.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        present(state);
    }

    public void show() {
        load();
        dialog.setVisible(true);
    }
    private void load() {
        showState("Loading…",null);
        new SwingWorker<Details,Void>() {
            protected Details doInBackground() throws Exception { return RouteFareDao.load(route,date,featured); }
            protected void done() {
                if(!dialog.isDisplayable()) return;
                try {
                    Details d=get();
                    if(d.role()!=RouteFareDao.access()) { dialog.dispose(); return; }
                    render(d);
                } catch(Exception ex) {
                    if(ex.getCause() instanceof java.util.NoSuchElementException) showState("Route not found",null);
                    else {
                        System.getLogger("routes").log(System.Logger.Level.ERROR,"Route load failed",ex);
                        showState("Couldn't load route details",RoutePopup.this::load);
                    }
                }
            }
        }.execute();
    }
    private void child(Page next,int trip) {
        new RoutePopup(ui.panel(),route,date,trip,featured,next,login,select).show();
    }
    private void action(String text,Runnable click) {
        ui.action().setVisible(true);
        ui.action().setText(text);
        ui.action().addActionListener(e->click.run());
    }
    private void render(Details d) {
        chosen=d.fares().stream().filter(f->f.trip()==preferred).findFirst()
            .orElseGet(()->d.fares().stream().filter(Fare::available).findFirst().orElse(
                d.fares().isEmpty()?null:d.fares().get(0)));
        String stats=d.km()+" km   ·   "+d.minutes()/60+"h "+d.minutes()%60+"m";
        ui.subtitle().setText(d.name()+"   ·   "+stats);
        switch(page) {
            case FULL -> {
                boolean full=chosen!=null && chosen.trip()==preferred && chosen.left()==0;
                ui.title().setText(full?chosen.type()+" is full":"Availability changed");
                ui.subtitle().setText(full?"No seats are left on this trip. Try another vehicle or time.":"Check the vehicle list again.");
                action("Choose another",dialog::dispose);
            }
            case MAP -> {
                ui.title().setText("Route map");
                ui.subtitle().setText(d.name()+"   ·   "+d.stops().size()+" stops");
                if(!d.mapped()) { showState("Map not available",null); return; }
                ui.drawing().display(d.stops());
            }
            case STOPS -> {
                ui.title().setText("Stops");
                if(d.stops().isEmpty()) { showState("No stops available.",null); return; }
                StopList list=ui.stops();
                int count=d.stops().size();
                for(int i=0;i<Math.max(count,list.rows().size());i++) {
                    StopFields fields;
                    if(i<list.rows().size()) fields=list.rows().get(i);
                    else {
                        RouteStopRow extra=new RouteStopRow();
                        list.extra().add(extra);
                        fields=extra.fields();
                    }
                    if(i<count) fields.display(d.stops().get(i),chosen,i,count);
                    else fields.hide();
                }
            }
            case DETAILS -> details(d);
        }
        present(ui.panel());
        ui.close().requestFocusInWindow();
    }
    private void details(Details d) {
        ui.title().setText(d.name());
        if(chosen!=null && !chosen.available())
            chosen=d.fares().stream().filter(Fare::available).findFirst().orElse(chosen);
        ui.subtitle().setText(d.role().management()?(d.active()?"Active":"Inactive")+" route   ·   "+d.upcoming()+" upcoming trips":
            (d.recommended()?"Recommended"+(d.stops().size()>2?"   ·   ":""):"")+String.join(" · ",d.stops().stream().skip(1).limit(Math.max(0,d.stops().size()-2)).map(Stop::name).toList()));
        DetailFields fields=ui.details();
        fields.distance().setText(d.km()+" km");
        fields.duration().setText(d.minutes()/60+"h "+d.minutes()%60+"m");
        fields.departure().setText(chosen==null?"—":TIME.format(chosen.time()));
        fields.fare().setText(d.lowest().isPresent()?money(d.lowest().getAsInt()):"—");
        ButtonGroup group=new ButtonGroup();
        for(int i=0;i<Math.max(fields.rows().size(),d.fares().size());i++) {
            FareFields fareRow;
            if(i<fields.rows().size()) fareRow=fields.rows().get(i);
            else {
                VehicleFareRow extra=new VehicleFareRow();
                fields.extra().add(extra);
                fareRow=extra.fields();
            }
            if(i>=d.fares().size()) { fareRow.hide(); continue; }
            Fare f=d.fares().get(i);
            fareRow.display(f,f==chosen);
            JToggleButton row=fareRow.vehicle();
            group.add(row);
            row.addActionListener(e->{
                if(!f.available()) {
                    group.clearSelection();
                    for(var buttons=group.getElements();buttons.hasMoreElements();) {
                        var button=buttons.nextElement();
                        if(button.getClientProperty("fare")==chosen && chosen!=null && chosen.available()) button.setSelected(true);
                    }
                    if(f.left()==0) child(Page.FULL,f.trip());
                    return;
                }
                chosen=f;
                fields.departure().setText(TIME.format(f.time()));
                if(ui.action()!=null) ui.action().setEnabled(true);
            });
        }
        if(d.fares().isEmpty()) fields.extra().add(new RouteStatePanel("No departures on this date.",null,null));
        int count=Math.max(0,d.stops().size()-2);
        fields.stops().setText(count+(count==1?" stop":" stops"));
        fields.stops().addActionListener(e->child(Page.STOPS,chosen==null?0:chosen.trip()));
        fields.map().addActionListener(e->child(Page.MAP,0));
        if(!d.role().management()) {
            action(d.role()==Access.VISITOR?"Log in to book":"Select seats",()->{
                if(d.role()!=RouteFareDao.access()) { dialog.dispose(); return; }
                if(d.role()==Access.VISITOR) { dialog.dispose(); login.run(); }
                else if(chosen!=null && chosen.available()) { dialog.dispose(); select.accept(chosen.trip()); }
            });
            ui.action().setEnabled(d.role()==Access.VISITOR || (chosen!=null && chosen.available()));
        }
    }
    static String money(int amount) { return String.format(Locale.ENGLISH,"Rs %,d",amount); }
}
