<<<<<<< HEAD
package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import model.Transaction;
import model.TransactionType;

public class TransactionDetailsDialog extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JLabel description = UiStyle.label("", UiStyle.BODY, UiStyle.MUTED);
    private final JLabel amount = UiStyle.label("", new Font("Inter", Font.BOLD, 36), UiStyle.TEXT);
    private final JLabel date = UiStyle.label("", UiStyle.BODY, UiStyle.TEXT);
    private final JLabel categoryTitle = UiStyle.label("Category", UiStyle.BODY, UiStyle.MUTED);
    private final JLabel category = UiStyle.label("", UiStyle.BODY, UiStyle.TEXT);

    public TransactionDetailsDialog() {
        UiStyle.configureDialog(this, "Transaction details");

        RoundedPanel main = new RoundedPanel(new BorderLayout(),
            UiStyle.BACKGROUND, UiStyle.BORDER, 28);
        main.setBorder(BorderFactory.createEmptyBorder(27, 28, 28, 28));
        main.setPreferredSize(new Dimension(640, 430));
        setContentPane(main);

        main.add(createHeading(), BorderLayout.NORTH);
        main.add(createDetails(), BorderLayout.CENTER);

        RoundedButton back = new RoundedButton("Back to transactions",
            UiStyle.ACTION, UiStyle.ACTION_TEXT, null, 22);
        back.setPreferredSize(new Dimension(0, 49));
        back.addActionListener(this);
        main.add(back, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(this,
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
    }

    private JPanel createHeading() {
        JPanel heading = UiStyle.panel(new BorderLayout(16, 0));
        JPanel title = UiStyle.panel(new BorderLayout(0, 4));
        title.add(UiStyle.label("Transaction details", new Font("Inter", Font.BOLD, 28),
            UiStyle.TEXT), BorderLayout.NORTH);
        title.add(description, BorderLayout.CENTER);
        heading.add(title, BorderLayout.CENTER);

        RoundedButton close = new RoundedButton("\u00D7", UiStyle.BUTTON, UiStyle.TEXT, UiStyle.BORDER, 18);
        close.setPreferredSize(new Dimension(36, 36));
        close.getAccessibleContext().setAccessibleName("Close");
        close.addActionListener(this);

        JPanel closePanel = UiStyle.panel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closePanel.add(close);
        heading.add(closePanel, BorderLayout.EAST);
        return heading;
    }

    private JPanel createDetails() {
        JPanel details = UiStyle.panel(new BorderLayout(0, 28));
        details.setBorder(BorderFactory.createEmptyBorder(42, 0, 26, 0));
        details.add(amount, BorderLayout.NORTH);

        JPanel rows = UiStyle.panel(new GridLayout(2, 2, 0, 12));
        rows.add(UiStyle.label("Date", UiStyle.BODY, UiStyle.MUTED));
        rows.add(date);
        rows.add(categoryTitle);
        rows.add(category);
        details.add(rows, BorderLayout.CENTER);
        return details;
    }

    public void setTransaction(Transaction transaction) {
        description.setText(transaction.getDescription());
        description.setToolTipText(transaction.getDescription());
        amount.setText(UiStyle.signedAmount(transaction));
        amount.setForeground(UiStyle.amountColor(transaction.getType()));
        date.setText(transaction.getDate().format(DATE_FORMAT));

        if (transaction.getType() == TransactionType.INVESTMENT) {
            categoryTitle.setText("Type");
        } else {
            categoryTitle.setText("Category");
        }

        String value = transaction.getCategory();
        if (value == null || value.trim().isEmpty()) {
            value = "Not specified";
        }
        category.setText(value);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        dispose();
    }
}

class RoundedButton extends JButton {
    private static final long serialVersionUID = 1L;

    private final Color fill;
    private final Color outline;
    private final int arc;

    RoundedButton(String text, Color fill, Color textColor, Color outline, int arc) {
        super(text);
        this.fill = fill;
        this.outline = outline;
        this.arc = arc;
        setFont(UiStyle.BODY);
        setForeground(textColor);
        setContentAreaFilled(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());
        setBorderPainted(false);
        setFocusPainted(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        UiStyle.paintSurface(graphics, getWidth(), getHeight(), arc, fill, outline);
        super.paintComponent(graphics);
    }
}

class DialogBackdrop extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color DIM_COLOR = new Color(0, 0, 0, 128);

    DialogBackdrop() {
        setOpaque(false);
    }

    static void show(Component parent, JDialog dialog) {
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(parent));
        JRootPane root = SwingUtilities.getRootPane(parent);
        if (root == null) {
            dialog.setVisible(true);
            return;
        }

        Component original = root.getGlassPane();
        boolean wasVisible = original.isVisible();
        DialogBackdrop backdrop = new DialogBackdrop();

        try {
            root.setGlassPane(backdrop);
            backdrop.setVisible(true);
            dialog.setVisible(true);
        } finally {
            // A modal dialog returns here when it closes.
            root.setGlassPane(original);
            original.setVisible(wasVisible);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        graphics.setColor(DIM_COLOR);
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }
}
=======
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
import java.text.NumberFormat;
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

        int type = transaction.getType();
        double amount = transaction.getAmount();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

        String sign = "";
        if (amount < 0 || (amount > 0 && type != 0 && type != TransactionType.INCOME)) {
            sign = "\u2212 ";
        } else if (amount > 0 && type == TransactionType.INCOME) {
            sign = "+ ";
        }

        if (amount < 0) {
            amount = -amount;
        }
        amountLabel.setText(sign + currency.format(amount));
        amountLabel.setForeground(amountColor(type));
        dateValueLabel.setText(transaction.getDate());

        categoryLabel.setText(type == TransactionType.INVESTMENT ? "Type" : "Category");
        String category = transaction.getCategory();
        categoryValueLabel.setText(category == null || category.trim().length() == 0 ? UNSPECIFIED : category);
    }
    private static Color amountColor(int type) {
        if (type == TransactionType.INCOME) {
            return INCOME_COLOR;
        }
        if (type == TransactionType.EXPENSE) {
            return EXPENSE_COLOR;
        }
        if (type == TransactionType.INVESTMENT) {
            return INVESTMENT_COLOR;
        }
        return TEXT_COLOR;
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
>>>>>>> branch 'main' of https://github.com/DuarteCavalcanti/FinanceControl.git
