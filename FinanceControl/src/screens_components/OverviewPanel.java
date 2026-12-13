package screens_components;

<<<<<<< HEAD
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.net.URL;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

public class OverviewPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private static final int MAX_WIDTH = 1280;
    private static final int VERTICAL_PADDING = 64;
    private static final int SIDE_PADDING = 24;

    private final TransactionRepository repository = new TransactionRepository();
    private final TransactionService service = new TransactionService();
    private final SummaryCardPanel balanceCard = new SummaryCardPanel("Monthly balance", "View Performance");
    private final SummaryCardPanel incomeCard = new SummaryCardPanel("Income", "View Income");
    private final SummaryCardPanel expensesCard = new SummaryCardPanel("Expenses", "View Expenses");
    private final SummaryCardPanel investmentsCard = new SummaryCardPanel("Investments", "View Investments");
    private final TransactionsPanel transactionsPanel = new TransactionsPanel();
    private final JPanel dashboard = UiStyle.panel(new BorderLayout(0, 30));

    public OverviewPanel() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(
            VERTICAL_PADDING, SIDE_PADDING, VERTICAL_PADDING, SIDE_PADDING
        ));

        JPanel top = UiStyle.panel(new BorderLayout(0, 28));
        top.add(createHeader(), BorderLayout.NORTH);
        top.add(createSummary(), BorderLayout.CENTER);
        dashboard.add(top, BorderLayout.NORTH);
        dashboard.add(transactionsPanel, BorderLayout.CENTER);
        add(dashboard, BorderLayout.CENTER);

        updateOverview();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int extraWidth = dashboard.getWidth() - MAX_WIDTH;
        if (extraWidth > 0) {
            dashboard.setBounds(dashboard.getX() + extraWidth / 2,
                dashboard.getY(), MAX_WIDTH, dashboard.getHeight());
        }
    }

    private JPanel createHeader() {
        JPanel header = UiStyle.panel(new BorderLayout(16, 0));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = UiStyle.label("Overview", new Font("Inter", Font.BOLD, 38), UiStyle.TEXT);
        JLabel subtitle = UiStyle.label("Your month, made clearer.",
            new Font("Inter", Font.BOLD, 20), UiStyle.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        RoundedButton button = new RoundedButton("New transaction",
            UiStyle.ACTION, UiStyle.ACTION_TEXT, null, 26);
        button.setIcon(UiStyle.icon("/icons_summarycards/AddTransactionIcon.png"));
        button.setIconTextGap(24);
        button.setPreferredSize(new Dimension(233, 49));
        button.setFont(new Font("Inter Medium", Font.PLAIN, 17));
        button.addActionListener(this);

        JPanel buttonPanel = UiStyle.panel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.add(button);
        header.add(buttonPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createSummary() {
        JPanel cards = UiStyle.panel(new GridLayout(1, 4, 18, 0));
        cards.setPreferredSize(new Dimension(0, 128));
        cards.add(balanceCard);
        cards.add(incomeCard);
        cards.add(expensesCard);
        cards.add(investmentsCard);
        return cards;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        NewTransactionDialog dialog = new NewTransactionDialog();
        dialog.setTransactionRepository(repository);
        DialogBackdrop.show(this, dialog);
        updateOverview();
    }

    private void updateOverview() {
        ArrayList<Transaction> transactions = repository.getAll();
        transactionsPanel.loadTransactions(transactions);
        balanceCard.setAmountText(UiStyle.currency(service.calculateBalance(transactions)));
        incomeCard.setAmountText(UiStyle.currency(service.calculateTotal(transactions, TransactionType.INCOME)));
        expensesCard.setAmountText(UiStyle.currency(service.calculateTotal(transactions, TransactionType.EXPENSE)));
        investmentsCard.setAmountText(UiStyle.currency(service.calculateTotal(transactions, TransactionType.INVESTMENT)));
    }
}

final class UiStyle {
    static final Color BACKGROUND = new Color(0x161917);
    static final Color INPUT = new Color(0x121618);
    static final Color BUTTON = new Color(0x1B1E1C);
    static final Color BORDER = new Color(0x343A37);
    static final Color DIVIDER = new Color(0x555B5D);
    static final Color TEXT = new Color(0xF5F7F8);
    static final Color MUTED = new Color(0xAEB5BA);
    static final Color GREEN = new Color(0xBEF34C);
    static final Color ERROR = new Color(0xF58372);
    static final Color PURPLE = new Color(0xBC88F3);
    static final Color ACTION = new Color(0xB5FF2A);
    static final Color ACTION_TEXT = new Color(0x101112);
    static final Color SELECTED = new Color(0x465F21);
    static final Font BODY = new Font("Inter", Font.PLAIN, 17);

    private UiStyle() {
    }

    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static void configureDialog(JDialog dialog, String title) {
        dialog.setTitle(title);
        dialog.setUndecorated(true);
        dialog.setModal(true);
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        GraphicsDevice screen = dialog.getGraphicsConfiguration().getDevice();
        if (screen.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } else {
            dialog.setBackground(BACKGROUND);
        }
    }

    static ImageIcon icon(String path) {
        URL resource = UiStyle.class.getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Icon not found: " + path);
        }
        return new ImageIcon(resource);
    }

    static ImageIcon scaleIcon(ImageIcon icon, int size) {
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        double scale = (double) size / Math.max(width, height);
        int newWidth = Math.max(1, (int) Math.round(width * scale));
        int newHeight = Math.max(1, (int) Math.round(height * scale));
        Image image = icon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }

    static String currency(BigDecimal amount) {
        Locale locale = Locale.forLanguageTag("pt-BR");
        NumberFormat format = NumberFormat.getCurrencyInstance(locale);
        return format.format(amount);
    }

    static String signedAmount(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();
        TransactionType type = transaction.getType();

        if (amount.signum() == 0 || type == null) {
            return currency(amount);
        }
        if (amount.signum() < 0 || type != TransactionType.INCOME) {
            return "\u2212 " + currency(amount.abs());
        }
        return "+ " + currency(amount);
    }

    static Color amountColor(TransactionType type) {
        if (type == TransactionType.INCOME) {
            return GREEN;
        } else if (type == TransactionType.EXPENSE) {
            return ERROR;
        } else if (type == TransactionType.INVESTMENT) {
            return PURPLE;
        }
        return TEXT;
    }

    // Swing calls this method when a rounded component is drawn.
    static void paintSurface(Graphics graphics, int width, int height, int arc,
            Color fill, Color border) {
        Graphics2D brush = (Graphics2D) graphics.create();
        brush.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        if (fill != null) {
            brush.setColor(fill);
            brush.fillRoundRect(1, 1, width - 2, height - 2, arc, arc);
        }
        if (border != null) {
            brush.setColor(border);
            brush.setStroke(new BasicStroke(2.0f));
            brush.drawRoundRect(1, 1, width - 3, height - 3, arc, arc);
        }
        brush.dispose();
=======
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.net.URL;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

public class OverviewPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Layout
    private static final int DASHBOARD_MAX_WIDTH = 1280;
    private static final int TOP_PADDING = 27;
    private static final int SIDE_PADDING = 24;
    private static final int BOTTOM_PADDING = TOP_PADDING;
    private static final int HEADER_GAP = 28;
    private static final int SECTION_GAP = 30;
    private static final int CARD_GAP = 18;
    private static final int CARD_HEIGHT = 128;

    // Colors
    private static final Color TITLE_COLOR = new Color(0xF5F7F8);
    private static final Color SUBTITLE_COLOR = new Color(0xAEB5BA);
    private static final Color ACTION_BACKGROUND = new Color(0xB5FF2A);
    private static final Color ACTION_TEXT = new Color(0x101112);
    private static final Font TITLE_FONT = new Font("Inter", Font.BOLD, 38);
    private static final Font SUBTITLE_FONT = new Font("Inter", Font.BOLD, 20);
    private static final Font ACTION_FONT = new Font("Inter Medium", Font.BOLD, 17);
    private final SummaryCardPanel balanceCard;
    private final SummaryCardPanel incomeCard;
    private final SummaryCardPanel expensesCard;
    private final SummaryCardPanel investmentsCard;
    private final TransactionsPanel transactionsPanel;
    private final JPanel dashboard;
    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;
    private YearMonth selectedMonth = YearMonth.now();

    public OverviewPanel() {
        this(0);
    }

    public OverviewPanel(int userId) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(
            TOP_PADDING, SIDE_PADDING, BOTTOM_PADDING, SIDE_PADDING
        ));
        transactionRepository = new TransactionRepository(userId);
        transactionService = new TransactionService();

        dashboard = new JPanel(new BorderLayout(0, SECTION_GAP));
        dashboard.setOpaque(false);
        add(dashboard, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout(0, HEADER_GAP));
        topPanel.setOpaque(false);
        topPanel.add(createHeader(), BorderLayout.NORTH);
        dashboard.add(topPanel, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, CARD_GAP, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.setPreferredSize(new Dimension(0, CARD_HEIGHT));
        topPanel.add(summaryPanel, BorderLayout.CENTER);

        balanceCard = new SummaryCardPanel("Monthly balance", "View Performance");
        incomeCard = new SummaryCardPanel("Income", "View Income");
        expensesCard = new SummaryCardPanel("Expenses", "View Expenses");
        investmentsCard = new SummaryCardPanel("Investments", "View Investments");
        summaryPanel.add(balanceCard);
        summaryPanel.add(incomeCard);
        summaryPanel.add(expensesCard);
        summaryPanel.add(investmentsCard);

        transactionsPanel = new TransactionsPanel();
        dashboard.add(transactionsPanel, BorderLayout.CENTER);

        updateOverview();
    }
    @Override
    public void doLayout() {
        super.doLayout();
        int extraWidth = dashboard.getWidth() - DASHBOARD_MAX_WIDTH;
        if (extraWidth > 0) {
            dashboard.setBounds(
                dashboard.getX() + extraWidth / 2, dashboard.getY(),
                DASHBOARD_MAX_WIDTH, dashboard.getHeight()
            );
        }
    }
    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Overview");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(4));

        JLabel subtitleLabel = new JLabel("Your month, made clearer.");
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(SUBTITLE_COLOR);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(subtitleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionPanel.setOpaque(false);
        JButton newTransactionButton = new NewTransactionButton();
        newTransactionButton.addActionListener(event -> openNewTransactionDialog());
        actionPanel.add(newTransactionButton);
        headerPanel.add(actionPanel, BorderLayout.EAST);

        return headerPanel;
    }
    private void openNewTransactionDialog() {
        NewTransactionDialog dialog = new NewTransactionDialog();
        dialog.setTransactionRepository(transactionRepository);
        dialog.setLocationRelativeTo(this);
        showDimmed(this, dialog);
        updateOverview();
    }

    static void showDimmed(Component parent, JDialog dialog) {
        JRootPane rootPane = SwingUtilities.getRootPane(parent);
        if (rootPane == null) {
            dialog.setVisible(true);
            return;
        }

        Component previousGlassPane = rootPane.getGlassPane();
        boolean wasVisible = previousGlassPane.isVisible();

        JComponent backdrop = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setComposite(AlphaComposite.SrcOver.derive(0.5f));
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        backdrop.setOpaque(false);

        try {
            rootPane.setGlassPane(backdrop);
            backdrop.setVisible(true);
            // The modal call returns when the dialog closes.
            dialog.setVisible(true);
        } finally {
            rootPane.setGlassPane(previousGlassPane);
            previousGlassPane.setVisible(wasVisible);
        }
    }
    public void setSelectedMonth(YearMonth selectedMonth) {
        if (selectedMonth == null) {
            throw new IllegalArgumentException("Select a month.");
        }

        this.selectedMonth = selectedMonth;
        updateOverview();
    }

    private void updateOverview() {
        try {
            Transaction[] transactions = transactionService.filterByMonth(
                transactionRepository.getAll(),
                selectedMonth.getMonthValue(),
                selectedMonth.getYear()
            );
            transactionsPanel.loadTransactions(transactions);
            double income = transactionService.calculateTotal(
                transactions, TransactionType.INCOME
            );
            double expenses = transactionService.calculateTotal(
                transactions, TransactionType.EXPENSE
            );
            double investments = transactionService.calculateTotal(
                transactions, TransactionType.INVESTMENT
            );
            double balance = transactionService.calculateBalance(transactions);
            NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pt-BR")
            );
            balanceCard.setAmountText(currencyFormatter.format(balance));
            incomeCard.setAmountText(currencyFormatter.format(income));
            expensesCard.setAmountText(currencyFormatter.format(expenses));
            investmentsCard.setAmountText(currencyFormatter.format(investments));
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    private static class NewTransactionButton extends JButton {
        private static final long serialVersionUID = 1L;
        private static final int WIDTH = 233;
        private static final int HEIGHT = 49;
        private static final int CORNER_DIAMETER = 26;
        private NewTransactionButton() {
            super("New transaction", loadAddTransactionIcon());
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setFont(ACTION_FONT);
            setForeground(ACTION_TEXT);
            setIconTextGap(24);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
        }
        private static ImageIcon loadAddTransactionIcon() {
            String path = "/icons_summarycards/AddTransactionIcon.png";
            URL resource = OverviewPanel.class.getResource(path);
            if (resource == null) {
                throw new IllegalStateException("Icon not found: " + path);
            }
            return new ImageIcon(resource);
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(ACTION_BACKGROUND);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_DIAMETER, CORNER_DIAMETER);
            g2.dispose();
            super.paintComponent(graphics);
        }
>>>>>>> branch 'main' of https://github.com/DuarteCavalcanti/FinanceControl.git
    }
}
