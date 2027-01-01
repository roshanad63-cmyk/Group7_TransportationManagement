package controller;

import com.github.lgooddatepicker.components.DatePicker;
import java.awt.Component;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Basic date picker dialog for fields that currently use text. */
public final class DatePickerHelper {

    private DatePickerHelper() {
    }

    public static LocalDate choose(Component parent, LocalDate initial) {
        DatePicker picker = new DatePicker();
        picker.setDate(initial);
        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        JPanel actions = new JPanel();
        actions.add(ok);
        actions.add(cancel);
        JDialog dialog = new JDialog(JOptionPane.getFrameForComponent(parent), "Choose date", true);
        dialog.setLayout(new java.awt.BorderLayout(8, 8));
        dialog.add(picker, java.awt.BorderLayout.CENTER);
        dialog.add(actions, java.awt.BorderLayout.SOUTH);
        final LocalDate[] selected = {null};
        ok.addActionListener(e -> {
            selected[0] = picker.getDate();
            dialog.dispose();
        });
        cancel.addActionListener(e -> dialog.dispose());
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return selected[0];
    }
}
