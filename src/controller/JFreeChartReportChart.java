package controller;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

/** JFreeChart report graph. */
public final class JFreeChartReportChart extends JPanel {

    private final DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    private final JFreeChart chart = ChartFactory.createBarChart(
            "Bookings by day", "Day", "Bookings", dataset);

    public JFreeChartReportChart() {
        setLayout(new BorderLayout());
        add(new ChartPanel(chart), BorderLayout.CENTER);
    }

    public void setData(List<String> labels, List<Integer> values) {
        dataset.clear();
        for (int i = 0; i < labels.size(); i++) {
            dataset.addValue(values.get(i), "Bookings", labels.get(i));
        }
    }
}
