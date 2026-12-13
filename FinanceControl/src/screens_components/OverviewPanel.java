package screens_components;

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
    }
}
