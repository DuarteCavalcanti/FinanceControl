package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.LayoutManager;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SummaryCardPanel extends RoundedPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel titleLabel;
    private final JLabel amountLabel;
    private final JButton detailsButton;
    private final JLabel iconLabel;
    private final ImageIcon fullIcon;
    private final ImageIcon smallIcon;
    private boolean compact;

    public SummaryCardPanel() {
        this("Title", "View");
    }

    public SummaryCardPanel(String title, String linkText) {
        this(title, linkText, getCardIconPath(title));
    }

    public SummaryCardPanel(String title, String linkText, String iconPath) {
        super(new BorderLayout(), UiStyle.BACKGROUND, UiStyle.BORDER, 30);
        boolean hasDetailsLink = linkText != null && !linkText.isEmpty();
        ImageIcon icon = iconPath == null ? null : UiStyle.icon(iconPath);
        if (icon != null && !hasDetailsLink) {
            icon = UiStyle.scaleIcon(icon, 52);
        }
        fullIcon = icon;
        if (fullIcon == null) {
            smallIcon = null;
        } else {
            smallIcon = UiStyle.scaleIcon(fullIcon, 32);
        }
        iconLabel = new JLabel(fullIcon);
        if (fullIcon != null) {
            add(iconLabel, BorderLayout.WEST);
        }

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        titleLabel = UiStyle.label(title, UiStyle.BODY, UiStyle.TEXT);
        amountLabel = UiStyle.label("R$ 0,00", UiStyle.BODY, UiStyle.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailsButton = new JButton(linkText);
        if (hasDetailsLink) {
            detailsButton.setText(linkText + " \u2192");
        }
        detailsButton.setForeground(UiStyle.GREEN);
        detailsButton.setBorder(BorderFactory.createEmptyBorder());
        detailsButton.setContentAreaFilled(false);
        detailsButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(titleLabel);
        text.add(Box.createVerticalStrut(3));
        text.add(amountLabel);
        if (hasDetailsLink) {
            text.add(Box.createVerticalStrut(6));
            text.add(detailsButton);
        }

        JPanel center = UiStyle.panel(new GridBagLayout());
        java.awt.GridBagConstraints position = new java.awt.GridBagConstraints();
        position.weightx = 1;
        position.fill = java.awt.GridBagConstraints.HORIZONTAL;
        center.add(text, position);
        add(center, BorderLayout.CENTER);
        applySize(false);
    }

    public void addDetailsListener(ActionListener listener) {
        detailsButton.addActionListener(listener);
    }

    public void setAmountText(String text) {
        amountLabel.setText(text);
        amountLabel.getParent().invalidate();
    }

    @Override
    public void doLayout() {
        boolean narrow = getWidth() < 235;
        if (narrow != compact) {
            applySize(narrow);
        }
        super.doLayout();
    }

    private void applySize(boolean narrow) {
        compact = narrow;
        if (compact) {
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            ((BorderLayout) getLayout()).setHgap(10);
            iconLabel.setIcon(smallIcon);
            titleLabel.setFont(new Font("Inter", Font.PLAIN, 13));
            amountLabel.setFont(new Font("Inter", Font.BOLD, 20));
            detailsButton.setFont(new Font("Inter", Font.PLAIN, 12));
        } else {
            setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            ((BorderLayout) getLayout()).setHgap(18);
            iconLabel.setIcon(fullIcon);
            titleLabel.setFont(new Font("Inter", Font.PLAIN, 16));
            amountLabel.setFont(new Font("Inter", Font.BOLD, 28));
            detailsButton.setFont(new Font("Inter", Font.PLAIN, 14));
        }
    }

    private static String getCardIconPath(String title) {
        String fileName;
        if ("Monthly balance".equals(title)) {
            fileName = "MonthlyBalanceIcon.png";
        } else if ("Income".equals(title)) {
            fileName = "IncomeIcon.png";
        } else if ("Expenses".equals(title)) {
            fileName = "ExpensesIcon.png";
        } else if ("Investments".equals(title)) {
            fileName = "InvestmentIIcon.png";
        } else {
            return null;
        }
        return "/icons_summarycards/" + fileName;
    }
}

class RoundedPanel extends AuthRoundedPanel {
    private static final long serialVersionUID = 1L;

    RoundedPanel(LayoutManager layout, Color fill, Color outline, int arc) {
        setLayout(layout);
        setBackground(fill);
        setOutlineColor(outline);
        setCornerDiameter(arc);
    }

    void setOutline(Color color) {
        setOutlineColor(color);
    }
}
