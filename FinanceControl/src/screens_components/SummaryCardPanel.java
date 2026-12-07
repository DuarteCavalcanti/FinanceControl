package screens_components;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class SummaryCardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Colors
    private static final Color CARD_BACKGROUND = new Color(0x161917);
    private static final Color CARD_BORDER = new Color(0x343A37);
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color LINK_COLOR = new Color(0xBEF34C);
    private static final int CORNER_DIAMETER = 30;
    private static final int COMPACT_WIDTH = 235;
    private static final int COMPACT_ICON_SIZE = 32;
    private final JLabel titleLabel;
    private final JLabel amountLabel;
    private final JButton detailsButton;
    private final JLabel iconLabel;
    private final ImageIcon fullIcon;
    private final ImageIcon compactIcon;
    private boolean compact;

    public SummaryCardPanel() {
        this("Title", "View");
    }
    public SummaryCardPanel(String title, String buttonText) {
        setOpaque(false);
        setLayout(new BorderLayout());
        fullIcon = loadIcon(title);
        compactIcon = fullIcon == null ? null : scaleIcon(fullIcon, COMPACT_ICON_SIZE);
        iconLabel = new JLabel(fullIcon);
        if (fullIcon != null) {
            add(iconLabel, BorderLayout.WEST);
        }
        titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT_COLOR);
        amountLabel = new JLabel("R$ 0,00");
        amountLabel.setForeground(TEXT_COLOR);
        detailsButton = new JButton(
            buttonText == null || buttonText.isEmpty() ? buttonText : buttonText + " \u2192"
        );
        detailsButton.getAccessibleContext().setAccessibleName(buttonText);
        detailsButton.setHorizontalAlignment(SwingConstants.LEFT);
        detailsButton.setForeground(LINK_COLOR);
        detailsButton.setContentAreaFilled(false);
        detailsButton.setOpaque(false);
        detailsButton.setBorder(BorderFactory.createEmptyBorder());
        detailsButton.setBorderPainted(false);

        JPanel textPanel = new JPanel(new GridBagLayout());
        textPanel.setOpaque(false);
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(0, 0, 3, 0);
        textPanel.add(titleLabel, row);

        row.gridy++;
        row.insets = new Insets(0, 0, 6, 0);
        textPanel.add(amountLabel, row);

        row.gridy++;
        row.insets = new Insets(0, 0, 0, 0);
        textPanel.add(detailsButton, row);

        add(textPanel, BorderLayout.CENTER);
        applySize(false);
    }
    public void setAmountText(String text) {
        amountLabel.setText(text);
    }
    @Override
    public void doLayout() {
        // Give the amount more room in smaller windows.
        boolean useCompactSize = getWidth() < COMPACT_WIDTH;
        if (useCompactSize != compact) {
            applySize(useCompactSize);
        }
        super.doLayout();
    }
    private void applySize(boolean useCompactSize) {
        compact = useCompactSize;

        int horizontalPadding = compact ? 12 : 20;
        setBorder(BorderFactory.createEmptyBorder(10, horizontalPadding, 10, horizontalPadding));
        ((BorderLayout) getLayout()).setHgap(compact ? 10 : 18);

        iconLabel.setIcon(compact ? compactIcon : fullIcon);
        titleLabel.setFont(new Font("Inter", Font.BOLD, compact ? 13 : 16));
        amountLabel.setFont(new Font("Inter", Font.BOLD, compact ? 20 : 28));
        detailsButton.setFont(new Font("Inter", Font.BOLD, compact ? 12 : 14));
    }
    private static ImageIcon loadIcon(String title) {
        if (title == null) {
            return null;
        }
        String fileName = switch (title) {
            case "Monthly balance" -> "MonthlyBalanceIcon.png";
            case "Income" -> "IncomeIcon.png";
            case "Expenses" -> "ExpensesIcon.png";
            case "Investments" -> "InvestmentIIcon.png";
            default -> null;
        };
        if (fileName == null) {
            return null;
        }
        String path = "/icons_summarycards/" + fileName;
        URL resource = SummaryCardPanel.class.getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Icon not found: " + path);
        }
        return new ImageIcon(resource);
    }
    private static ImageIcon scaleIcon(ImageIcon icon, int maxSize) {
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        double scale = (double) maxSize / Math.max(width, height);
        int targetWidth = Math.max(1, (int) Math.round(width * scale));
        int targetHeight = Math.max(1, (int) Math.round(height * scale));
        return new ImageIcon(icon.getImage().getScaledInstance(
            targetWidth, targetHeight, Image.SCALE_SMOOTH
        ));
    }
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
        RoundRectangle2D shape = new RoundRectangle2D.Double(
            1, 1, getWidth() - 2, getHeight() - 2,
            CORNER_DIAMETER, CORNER_DIAMETER
        );
        g2.setColor(CARD_BACKGROUND);
        g2.fill(shape);
        g2.setColor(CARD_BORDER);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(shape);
        g2.dispose();
    }
}
