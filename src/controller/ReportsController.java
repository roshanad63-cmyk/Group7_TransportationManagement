package controller;

import dao.ReportDao;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;
import model.ReportData;

import view.ReportsPanel;

/** Logic for the Reports page (used by the admin window; staff can reuse it). */
public class ReportsController {

    private final ReportDao dao = new ReportDao();
    private final ReportsPanel panel;
    private final JFreeChartReportChart chart = new JFreeChartReportChart();

    public ReportsController(ReportsPanel panel) {
        this.panel = panel;
        panel.getChartHost().setLayout(new BorderLayout());
        panel.getChartHost().add(chart, BorderLayout.CENTER);
        panel.getTopTable().setRowHeight(28);
        panel.getRangeCombo().addActionListener(e -> load());
    }

    public void load() {
        int days = panel.getRangeCombo().getSelectedIndex() == 1 ? 30 : 7;
        ReportData d = dao.report(days);
        panel.getBookingsValue().setText(String.valueOf(d.bookings));
        panel.getConfirmedValue().setText(String.valueOf(d.confirmed));
        panel.getCancelledValue().setText(String.valueOf(d.cancelled));
        panel.getRevenueValue().setText(Fmt.money(d.fareValue));
        DateTimeFormatter f = DateTimeFormatter.ofPattern(days <= 7 ? "EEE" : "d/M", Locale.ENGLISH);
        List<String> labels = new ArrayList<>();
        d.days.forEach(x -> labels.add(x.format(f)));
        chart.setData(labels, d.perDay);
        panel.getTopTable().setModel(new DefaultTableModel(d.topRoutes.toArray(new Object[0][]),
                new String[]{"Route", "Bookings"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
    }
}
