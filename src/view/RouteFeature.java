package view;

import dao.RouteFareDao;
import dao.TripDao;
import dao.UserDao;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.List;
import java.util.Comparator;
import java.util.function.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.TripResult;
import util.Session;
import static view.RoutePopup.Page.*;

public final class RouteFeature {
    private final Runnable login;
    private final IntConsumer select;
    public RouteFeature(Runnable login,IntConsumer select) {
        this.login=login;
        this.select=select;
    }
    public void open(Component owner,int route,LocalDate day,int trip,boolean featured,RoutePopup.Page page) {
        new RoutePopup(owner,route,day,trip,featured,page,login,select).show();
    }
    public void bindAdmin(JTable table,int nameColumn,IntUnaryOperator routeAt) {
        click(table,nameColumn,row->{
            if(RouteFareDao.access().management())
                open(table,routeAt.applyAsInt(row),LocalDate.now(RouteFareDao.ZONE),0,false,DETAILS);
        });
    }
    public void bindDetails(RouteDetailsPanel panel,int route,LocalDate date,int trip,IntFunction<TripResult> vehicleAt) {
        panel.getViewMapButton().addActionListener(e->open(panel,route,date,trip,false,MAP));
        click(panel.getStopsTable(),-1,row->open(panel,route,date,trip,false,STOPS));
        click(panel.getVehiclesTable(),-1,row->{
            TripResult vehicle=vehicleAt.apply(row);
            if(vehicle.seatsLeft==0) open(panel,route,date,vehicle.tripId,false,FULL);
        });
    }
    private static void click(JTable table,int column,IntConsumer handler) {
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row=table.rowAtPoint(e.getPoint()), col=table.columnAtPoint(e.getPoint());
                if(row>=0 && col>=0 && (column<0 || table.convertColumnIndexToModel(col)==column))
                    handler.accept(table.convertRowIndexToModel(row));
            }
        });
    }

    /** Attach to the existing search controller's current featured trip and model rows. */
    public void bindSearch(SearchRoutesPanel p,Supplier<TripResult> featured,IntFunction<TripResult> rowAt) {
        p.getViewDetailsButton().addActionListener(e->showTrip(p,featured.get(),DETAILS,true));
        p.getRecStopsLabel().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.getRecStopsLabel().addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showTrip(p,featured.get(),STOPS,true); }
        });
        var table=p.getResultsTable();
        click(table,5,row->showTrip(p,rowAt.apply(row),DETAILS,false));
        p.getViewMapButton().addActionListener(e->{
            int row=table.getSelectedRow();
            showTrip(p,row<0?featured.get():rowAt.apply(table.convertRowIndexToModel(row)),MAP,false);
        });
    }
    private void showTrip(Component owner,TripResult t,RoutePopup.Page page,boolean featured) {
        if(t!=null) open(owner,t.routeId,t.tripDate,t.tripId,featured,page);
    }

    public static void main(String[] args) {
        View.launch(()->{
            RoutesVisitorFrame frame=new RoutesVisitorFrame();
            var p=frame.getSearchRoutesPanel();
            Runnable login=()->{
                signIn(frame);
                if(Session.getCurrentUser()!=null) p.getSearchButton().doClick();
            };
            frame.getLoginButton().addActionListener(e->{
                if(Session.getCurrentUser()==null) login.run();
                else { Session.clear(); frame.getLoginButton().setText("Login"); p.getSearchButton().doClick(); }
            });
            RouteFeature feature=new RouteFeature(login,id->RouteMessagePopup.showMessage(frame,
                "Seat selection is not installed on this branch. Trip "+id+"."));
            new Search(p,feature);
            return frame;
        });
    }
    private static void signIn(RoutesVisitorFrame owner) {
        login form=new login();
        JDialog dialog=new JDialog(owner,"Login",true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(form.getContentPane());
        form.dispose();
        form.getForgotPasswordButton().setVisible(false);
        form.getSignUpLinkButton().setVisible(false);
        form.getLoginButton().addActionListener(e->{
            String email=form.getEmailField().getText().trim();
            char[] password=form.getPasswordField().getPassword();
            form.getPasswordField().setText("");
            form.getLoginButton().setEnabled(false);
            new SwingWorker<model.UserData,Void>() {
                protected model.UserData doInBackground() {
                    try {
                        UserDao users=new UserDao();
                        var user=users.findByEmail(email);
                        if(user==null || user.isLocked() || !"ACTIVE".equals(user.getStatus())) return null;
                        if(!util.PasswordUtil.verify(new String(password),user.getPasswordHash())) {
                            users.recordFailedAttempt(user.getId());
                            return null;
                        }
                        if(!List.of("USER","PASSENGER","STAFF","ADMIN").contains(user.getRole())) return null;
                        users.resetFailedAttempts(user.getId());
                        return user;
                    } finally { java.util.Arrays.fill(password,'\0'); }
                }
                protected void done() {
                    if(!dialog.isDisplayable()) return;
                    form.getLoginButton().setEnabled(true);
                    try {
                        var user=get();
                        if(user!=null) {
                            Session.setCurrentUser(user);
                            owner.getLoginButton().setText("Log out");
                            dialog.dispose();
                            return;
                        }
                    } catch(Exception ex) {
                        RouteMessagePopup.showMessage(dialog,"Couldn’t connect. Try again.");
                        return;
                    }
                    RouteMessagePopup.showMessage(dialog,"Unable to sign in with this account.");
                }
            }.execute();
        });
        dialog.getRootPane().setDefaultButton(form.getLoginButton());
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static final class Search {
        private final SearchRoutesPanel p;
        private List<TripResult> results=List.of();
        Search(SearchRoutesPanel p,RouteFeature feature) {
            this.p=p;
            feature.bindSearch(p,()->results.isEmpty()?null:results.get(0),i->results.get(i+1));
            p.getSearchButton().addActionListener(e->refresh());
            refresh();
        }
        void refresh() {
            results=List.of();
            p.getResultsTable().setModel(new DefaultTableModel());
            p.getRecRouteLabel().setText("");
            p.getRecInfoLabel().setText("");
            p.getRecPriceLabel().setText("");
            p.getRecStopsLabel().setText("");
            p.getViewDetailsButton().setEnabled(false);
            p.getViewMapButton().setEnabled(false);
            String input=p.getDateField().getText().trim();
            LocalDate date;
            try {
                date=input.isEmpty()?null:LocalDate.parse(input,DateTimeFormatter.ofPattern("M/d/uuuu").withResolverStyle(ResolverStyle.STRICT));
                if(date!=null && date.isBefore(LocalDate.now(RouteFareDao.ZONE))) throw new DateTimeException("Past date");
            } catch(DateTimeException ex) {
                RouteMessagePopup.showMessage(p,"Enter today or a later date (mm/dd/yyyy).");
                return;
            }
            String from=p.getFromField().getText(), to=p.getToField().getText();
            p.getSearchButton().setEnabled(false);
            p.getSubtitleLabel().setText("Loading trips…");
            var session=Session.getCurrentUser();
            new SwingWorker<List<TripResult>,Void>() {
                protected List<TripResult> doInBackground() throws Exception {
                    var matches=new TripDao().search(from,to,date);
                    matches.sort(Comparator.comparingInt((TripResult t)->t.durationMin).thenComparingInt(t->t.stopCount));
                    matches.addAll(RouteFareDao.inactive(from,to,date));
                    return List.copyOf(matches);

                }
                protected void done() {
                    p.getSearchButton().setEnabled(true);
                    if(session!=Session.getCurrentUser()) { refresh(); return; }
                    try { results=get(); }
                    catch(Exception ex) { p.getSubtitleLabel().setText("Search failed. Try again."); return; }
                    boolean found=!results.isEmpty();
                    p.getViewDetailsButton().setEnabled(found);
                    p.getViewMapButton().setEnabled(found);
                    p.getSubtitleLabel().setText(found?"Select a trip to view fares.":"No upcoming trips found.");
                    p.getRecRouteLabel().setText(found?name(results.get(0)):"—");
                    p.getRecInfoLabel().setText("");
                    p.getRecStopsLabel().setText("");
                    p.getRecPriceLabel().setText("");
                    boolean scheduled=found && results.get(0).departure!=null;
                    p.getRecommendedTagLabel().setVisible(scheduled);
                    p.getReasonLabel().setVisible(scheduled);
                    if(found && !scheduled) p.getRecInfoLabel().setText("Inactive route");
                    if(scheduled) {
                        var t=results.get(0);
                        p.getRecInfoLabel().setText(t.tripDate+"   "+RoutePopup.TIME.format(t.departure)+"   "+t.vehicleType);
                        p.getRecStopsLabel().setText(t.stopCount+" stops");
                        p.getRecPriceLabel().setText(RoutePopup.money(t.fare));
                    }
                    var model=new DefaultTableModel(new String[]{"Route","Departure","Vehicle","Seats","Price","Details"},0) {
                        public boolean isCellEditable(int row,int col) { return false; }
                    };
                    results.stream().skip(1).forEach(t->model.addRow(t.departure==null?new Object[]{name(t),"Inactive","—","—","—","Details"}:new Object[]{name(t),RoutePopup.TIME.format(t.departure),t.vehicleType,
                        t.seatsLeft+" left",RoutePopup.money(t.fare),"Details"}));
                    p.getResultsTable().setModel(model);
                    var link=new javax.swing.table.DefaultTableCellRenderer();
                    p.getResultsTable().getColumnModel().getColumn(5).setCellRenderer((table,value,selected,focus,row,col)->{
                        var cell=link.getTableCellRendererComponent(table,value,selected,focus,row,col);
                        cell.setFont(table.getFont().deriveFont(java.util.Map.of(
                                java.awt.font.TextAttribute.UNDERLINE,java.awt.font.TextAttribute.UNDERLINE_ON)));
                        return cell;
                    });
                    p.getMoreLabel().setText("More trips ("+model.getRowCount()+")");
                }
            }.execute();
        }
        String name(TripResult t) { return t.origin+" → "+t.destination; }
    }
}
