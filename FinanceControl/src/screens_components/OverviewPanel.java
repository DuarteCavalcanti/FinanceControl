package screens_components;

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
import java.time.YearMonth;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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

    private final TransactionRepository repository;
    private YearMonth selectedMonth = YearMonth.now();
    private final TransactionService service = new TransactionService();
    private final SummaryCardPanel balanceCard = new SummaryCardPanel("Monthly balance", "View Performance");
    private final SummaryCardPanel incomeCard = new SummaryCardPanel("Income", "View Income");
    private final SummaryCardPanel expensesCard = new SummaryCardPanel("Expenses", "View Expenses");
    private final SummaryCardPanel investmentsCard = new SummaryCardPanel("Investments", "View Investments");
    private final TransactionsPanel transactionsPanel = new TransactionsPanel();
    private final JPanel dashboard = UiStyle.panel(new BorderLayout(0, 30));

    public OverviewPanel() {
        this(0);
    }

    public OverviewPanel(int userId) {
        super(new BorderLayout());
        repository = new TransactionRepository(userId);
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

    public void setSelectedMonth(YearMonth selectedMonth) {
        if (selectedMonth == null) {
            throw new IllegalArgumentException("Select a month.");
        }
        this.selectedMonth = selectedMonth;
        updateOverview();
    }

    private void updateOverview() {
        try {
            Transaction[] transactions = service.filterByMonth(
                repository.getAll(), selectedMonth.getMonthValue(), selectedMonth.getYear()
            );
            transactionsPanel.loadTransactions(transactions);
            balanceCard.setAmountText(UiStyle.currency(service.calculateBalance(transactions)));
            incomeCard.setAmountText(UiStyle.currency(service.calculateTotal(transactions, TransactionType.INCOME)));
            expensesCard.setAmountText(UiStyle.currency(service.calculateTotal(transactions, TransactionType.EXPENSE)));
            investmentsCard.setAmountText(UiStyle.currency(service.calculateTotal(transactions, TransactionType.INVESTMENT)));
        } catch (IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage());
        }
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

    static String currency(double amount) {
        Locale locale = Locale.forLanguageTag("pt-BR");
        NumberFormat format = NumberFormat.getCurrencyInstance(locale);
        return format.format(amount);
    }

    static String signedAmount(Transaction transaction) {
        double amount = transaction.getAmount();
        int type = transaction.getType();

        if (amount == 0 || type == 0) {
            return currency(amount);
        }
        if (amount < 0 || type != TransactionType.INCOME) {
            return "\u2212 " + currency(Math.abs(amount));
        }
        return "+ " + currency(amount);
    }

    static Color amountColor(int type) {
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
    }
}
