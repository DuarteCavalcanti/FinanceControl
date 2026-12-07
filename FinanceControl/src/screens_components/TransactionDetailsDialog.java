package screens_components;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import model.Transaction;
import model.TransactionType;

public class TransactionDetailsDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    // Colors And Fonts
    private static final Color PANEL_BACKGROUND = new Color(0x161917);
    private static final Color BUTTON_BACKGROUND = new Color(0x1B1E1C);
    private static final Color BORDER_COLOR = new Color(0x343A37);
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color MUTED_COLOR = new Color(0xAEB5BA);
    private static final Color PRIMARY_BACKGROUND = new Color(0xB5FF2A);
    private static final Color PRIMARY_TEXT = new Color(0x101112);
    private static final Color INCOME_COLOR = new Color(0xBEF34C);
    private static final Color EXPENSE_COLOR = new Color(0xF58372);
    private static final Color INVESTMENT_COLOR = new Color(0xBC88F3);
    private static final Font TITLE_FONT = new Font("Inter", Font.BOLD, 28);
    private static final Font AMOUNT_FONT = new Font("Inter", Font.BOLD, 36);
    private static final Font BODY_FONT = new Font("Inter", Font.BOLD, 17);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String UNSPECIFIED = "Not specified";
    private final JLabel descriptionLabel = new JLabel();
    private final JLabel amountLabel = new JLabel();
    private final JLabel dateValueLabel = new JLabel();
    private final JLabel categoryLabel = new JLabel("Category");
    private final JLabel categoryValueLabel = new JLabel();

    public TransactionDetailsDialog() {
        setTitle("Transaction details");
        setUndecorated(true);
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        GraphicsDevice screen = getGraphicsConfiguration().getDevice();
        setBackground(screen.isWindowTranslucencySupported(
            GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT
        ) ? new Color(0, 0, 0, 0) : PANEL_BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                paintSurface(graphics, getWidth(), getHeight(), 28, PANEL_BACKGROUND, BORDER_COLOR);
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(27, 28, 28, 28));
        mainPanel.setPreferredSize(new Dimension(640, 430));
        setContentPane(mainPanel);

        mainPanel.add(createHeading(), BorderLayout.NORTH);
        mainPanel.add(createDetails(), BorderLayout.CENTER);

        JButton backButton = new DialogButton("Back to transactions", true, 22);
        backButton.setPreferredSize(new Dimension(0, 49));
        backButton.addActionListener(event -> dispose());
        mainPanel.add(backButton, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(
            event -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        pack();
    }
    private JPanel createHeading() {
        JPanel heading = transparentPanel(new BorderLayout(16, 0));
        JPanel titleBlock = transparentPanel(new BorderLayout(0, 4));

        JLabel title = new JLabel("Transaction details");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_COLOR);
        titleBlock.add(title, BorderLayout.NORTH);

        styleBodyLabel(descriptionLabel, MUTED_COLOR);
        titleBlock.add(descriptionLabel, BorderLayout.CENTER);
        heading.add(titleBlock, BorderLayout.CENTER);

        JButton close = new DialogButton("\u00D7", false, 18);
        close.setPreferredSize(new Dimension(36, 36));
        close.getAccessibleContext().setAccessibleName("Close");
        close.addActionListener(event -> dispose());
        JPanel closePanel = transparentPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closePanel.add(close);
        heading.add(closePanel, BorderLayout.EAST);
        return heading;
    }
    private JPanel createDetails() {
        JPanel details = transparentPanel(new BorderLayout(0, 28));
        details.setBorder(BorderFactory.createEmptyBorder(42, 0, 26, 0));

        amountLabel.setFont(AMOUNT_FONT);
        amountLabel.setForeground(TEXT_COLOR);
        details.add(amountLabel, BorderLayout.NORTH);

        JPanel rows = transparentPanel(new GridLayout(2, 2, 0, 12));
        JLabel dateLabel = new JLabel("Date");
        styleBodyLabel(dateLabel, MUTED_COLOR);
        styleBodyLabel(dateValueLabel, TEXT_COLOR);
        styleBodyLabel(categoryLabel, MUTED_COLOR);
        styleBodyLabel(categoryValueLabel, TEXT_COLOR);
        rows.add(dateLabel);
        rows.add(dateValueLabel);
        rows.add(categoryLabel);
        rows.add(categoryValueLabel);
        details.add(rows, BorderLayout.CENTER);
        return details;
    }
    public void setTransaction(Transaction transaction) {
        String description = transaction.getDescription();
        descriptionLabel.setText(description);
        descriptionLabel.setToolTipText(description);

        TransactionType type = transaction.getType();
        BigDecimal amount = transaction.getAmount();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

        String sign = "";
        if (amount.signum() < 0 || (amount.signum() > 0 && type != null && type != TransactionType.INCOME)) {
            sign = "\u2212 ";
        } else if (amount.signum() > 0 && type == TransactionType.INCOME) {
            sign = "+ ";
        }

        amountLabel.setText(sign + currency.format(amount.abs()));
        amountLabel.setForeground(amountColor(type));
        dateValueLabel.setText(transaction.getDate().format(DATE_FORMAT));

        categoryLabel.setText(type == TransactionType.INVESTMENT ? "Type" : "Category");
        String category = transaction.getCategory();
        categoryValueLabel.setText(category == null || category.isBlank() ? UNSPECIFIED : category);
    }
    private static Color amountColor(TransactionType type) {
        if (type == null) {
            return TEXT_COLOR;
        }
        return switch (type) {
            case INCOME -> INCOME_COLOR;
            case EXPENSE -> EXPENSE_COLOR;
            case INVESTMENT -> INVESTMENT_COLOR;
        };
    }
    private static void styleBodyLabel(JLabel label, Color color) {
        label.setFont(BODY_FONT);
        label.setForeground(color);
    }
    private static JPanel transparentPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }
    private static void paintSurface(Graphics graphics, int width, int height, int arc,
            Color fill, Color border) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Double(
            1, 1, width - 2, height - 2, arc, arc
        );
        g2.setColor(fill);
        g2.fill(shape);
        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(shape);
        }
        g2.dispose();
    }
    private static class DialogButton extends JButton {

        private static final long serialVersionUID = 1L;
        private final boolean primary;
        private final int arc;
        private DialogButton(String text, boolean primary, int arc) {
            super(text);
            this.primary = primary;
            this.arc = arc;
            setFont(BODY_FONT);
            setForeground(primary ? PRIMARY_TEXT : TEXT_COLOR);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder());
            setBorderPainted(false);
            setFocusPainted(false);
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            paintSurface(graphics, getWidth(), getHeight(), arc,
                primary ? PRIMARY_BACKGROUND : BUTTON_BACKGROUND,
                primary ? null : BORDER_COLOR);
            super.paintComponent(graphics);
        }
    }
}
