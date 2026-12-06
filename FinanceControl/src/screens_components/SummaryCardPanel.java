package screens_components;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SummaryCardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JLabel titleLabel;
    private JLabel amountLabel;
    private JButton detailsButton;

    public SummaryCardPanel() {
        this("Title", "View");
    }

    public SummaryCardPanel(String title, String buttonText) {
        setLayout(new BorderLayout(0, 8));

        titleLabel = new JLabel(title);
        add(titleLabel, BorderLayout.NORTH);

        amountLabel = new JLabel("R$ 0,00");
        add(amountLabel, BorderLayout.CENTER);

        detailsButton = new JButton(buttonText);
        add(detailsButton, BorderLayout.SOUTH);
    }

    public void setAmountText(String text) {
        amountLabel.setText(text);
    }
}

