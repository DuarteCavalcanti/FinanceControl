package screens_components;

import java.awt.FlowLayout;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MonthSelectorPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private YearMonth selectedMonth = YearMonth.now();

    private final DateTimeFormatter monthFormatter =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private JLabel monthLabel;

    public MonthSelectorPanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 8));

        JButton previousMonthButton = new JButton("<");
        add(previousMonthButton);

        monthLabel = new JLabel(
            selectedMonth.format(monthFormatter)
        );
        add(monthLabel);

        JButton nextMonthButton = new JButton(">");
        add(nextMonthButton);

        previousMonthButton.addActionListener(
            event -> changeMonth(-1)
        );

        nextMonthButton.addActionListener(
            event -> changeMonth(1)
        );
    }

    private void changeMonth(int months) {
        selectedMonth = selectedMonth.plusMonths(months);
        monthLabel.setText(selectedMonth.format(monthFormatter));
    }

    public YearMonth getSelectedMonth() {
        return selectedMonth;
    }
}