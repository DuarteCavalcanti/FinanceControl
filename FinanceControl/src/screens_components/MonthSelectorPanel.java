
package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MonthSelectorPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter MONTH_FORMAT =
        DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private YearMonth selectedMonth = YearMonth.now();

    private OverviewPanel overviewPanel;

    // Listener para atualizar outras telas
    private Consumer<YearMonth> monthChangeListener;

    private final JLabel monthLabel;
    private final JButton previousButton;
    private final JButton nextButton;

    public MonthSelectorPanel() {
        super(new FlowLayout(FlowLayout.CENTER, 10, 10));

        setOpaque(false);

        setBorder(BorderFactory.createMatteBorder(
            0, 0, 1, 0, UiStyle.DIVIDER
        ));

        previousButton = createArrow("\u25C0", "Previous month");
        nextButton = createArrow("\u25B6", "Next month");

        monthLabel = UiStyle.label(
            selectedMonth.format(MONTH_FORMAT),
            new Font("Inter SemiBold", Font.PLAIN, 12),
            UiStyle.TEXT
        );

        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedPanel monthBox = new RoundedPanel(
            new BorderLayout(),
            UiStyle.BACKGROUND,
            UiStyle.DIVIDER,
            28
        );

        monthBox.setPreferredSize(new Dimension(250, 30));
        monthBox.add(monthLabel, BorderLayout.CENTER);

        add(previousButton);
        add(monthBox);
        add(nextButton);
    }

    private JButton createArrow(String symbol, String name) {
        JButton button = new JButton(symbol);

        button.setPreferredSize(new Dimension(20, 30));
        button.setFont(new Font("Dialog", Font.PLAIN, 14));
        button.setForeground(UiStyle.TEXT);

        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setFocusPainted(false);

        button.getAccessibleContext().setAccessibleName(name);
        button.addActionListener(this);

        return button;
    }

    @Override
    public void actionPerformed(ActionEvent event) {

        if (event.getSource() == previousButton) {
            selectedMonth = selectedMonth.minusMonths(1);

        } else if (event.getSource() == nextButton) {
            selectedMonth = selectedMonth.plusMonths(1);
        }

        monthLabel.setText(selectedMonth.format(MONTH_FORMAT));

        // Atualiza a Overview
        if (overviewPanel != null) {
            overviewPanel.setSelectedMonth(selectedMonth);
        }

        // Atualiza as demais telas
        if (monthChangeListener != null) {
            monthChangeListener.accept(selectedMonth);
        }
    }

    public void setOverviewPanel(OverviewPanel overviewPanel) {
        this.overviewPanel = overviewPanel;

        if (overviewPanel != null) {
            overviewPanel.setSelectedMonth(selectedMonth);
        }
    }

    // Define a tela que receberá as mudanças de mês
    public void setMonthChangeListener(Consumer<YearMonth> listener) {
        this.monthChangeListener = listener;

        if (listener != null) {
            listener.accept(selectedMonth);
        }
    }

    public YearMonth getSelectedMonth() {
        return selectedMonth;
    }
}
