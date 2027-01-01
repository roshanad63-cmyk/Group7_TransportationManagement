package controller;

import dao.NotificationDao;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import model.NotificationInfo;
import model.UserData;
import model.Session;
import view.NotificationsPanel;

/** Logic for the Notifications page. Clicking a row marks it as read. */
public class NotificationsController {

    private final NotificationDao dao = new NotificationDao();
    private final NotificationsPanel panel;
    private final IntConsumer onUnreadCount;
    private List<NotificationInfo> items = new ArrayList<>();
    private int lastUnread;

    /** @param onUnreadCount told how many notifications are unread after every load */
    public NotificationsController(NotificationsPanel panel, IntConsumer onUnreadCount) {
        this.panel = panel;
        this.onUnreadCount = onUnreadCount;
        panel.getListTable().setRowHeight(30);
        panel.getListTable().getSelectionModel().addListSelectionListener(this::rowSelected);
        panel.getMarkAllButton().addActionListener(e -> {
            UserData u = Session.getCurrentUser();
            if (u != null) dao.markAllRead(u.getId());
            load();
        });
    }

    /** Refreshes the unread count without drawing the page. */
    public int refreshCount() {
        UserData u = Session.getCurrentUser();
        int unread = 0;
        if (u != null) {
            for (NotificationInfo n : dao.list(u.getId())) if (!n.read) unread++;
        }
        onUnreadCount.accept(unread);
        if (unread > lastUnread) NotificationSound.play();
        if (unread > lastUnread) DesktopNotification.show("Gati", unread + " unread notification(s).");
        lastUnread = unread;
        return unread;
    }

    public void load() {
        UserData u = Session.getCurrentUser();
        items = u == null ? new ArrayList<>() : dao.list(u.getId());
        draw();
        int unread = 0;
        for (NotificationInfo n : items) if (!n.read) unread++;
        onUnreadCount.accept(unread);
        if (unread > lastUnread) NotificationSound.play();
        if (unread > lastUnread) DesktopNotification.show("Gati", unread + " unread notification(s).");
        lastUnread = unread;
        panel.getMarkAllButton().setEnabled(unread > 0);
        panel.getSummaryLabel().setText(items.isEmpty() ? "No notifications yet." : unread + " unread of " + items.size());
    }

    private void draw() {
        Object[][] rows = new Object[items.size()][];
        for (int i = 0; i < items.size(); i++) {
            NotificationInfo n = items.get(i);
            rows[i] = new Object[]{(n.read ? "" : "● ") + n.title + " - " + n.body,
                n.createdAt == null ? "" : n.createdAt.format(Fmt.WHEN)};
        }
        panel.getListTable().setModel(new DefaultTableModel(rows, new String[]{"Notification", "Received"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        panel.getListTable().getColumnModel().getColumn(0).setPreferredWidth(600);
    }

    private void rowSelected(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = panel.getListTable().getSelectedRow();
        if (row < 0 || row >= items.size()) return;
        NotificationInfo n = items.get(row);
        if (n.read) return;
        UserData u = Session.getCurrentUser();
        if (u != null && dao.markRead(n.id, u.getId())) {
            n.read = true;
            javax.swing.SwingUtilities.invokeLater(this::load);
        }
    }
}
