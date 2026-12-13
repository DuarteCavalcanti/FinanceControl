package screens_components;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import model.Transaction;
import model.TransactionType;

public class TransactionsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Colors And Dimensions
    private static final Color PANEL_BACKGROUND = new Color(0x161917);
    private static final Color PANEL_BORDER = new Color(0x343A37);
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color MUTED_COLOR = new Color(0xAEB5BA);
    private static final Color CATEGORY_BACKGROUND = new Color(0x282C29);
    private static final Color ROW_SELECTION = new Color(0x242B26);
    private static final Color FILTER_SELECTION = new Color(0x465F21);
    private static final Color INCOME_COLOR = new Color(0xBEF34C);
    private static final Color EXPENSE_COLOR = new Color(0xF58372);
    private static final Color INVESTMENT_COLOR = new Color(0xBC88F3);
    private static final int ROW_HEIGHT = 46;
    private static final int HEADER_HEIGHT = 42;
    private static final int FILTER_WIDTH = 470;
    private static final int FILTER_HEIGHT = 36;
    private static final int PANEL_ARC = 30;
    private static final Font TABLE_FONT = new Font("Inter", Font.BOLD, 15);
    private static final Font CATEGORY_FONT = new Font("Inter", Font.BOLD, 14);
    private static final Font HEADING_FONT = new Font("Inter", Font.BOLD, 26);
    private static final int CATEGORY_COLUMN = 2;
    private static final int AMOUNT_COLUMN = 3;
    private static final int DETAILS_COLUMN = 4;
    private static final String[] COLUMN_NAMES = {"Date", "Description", "Category", "Amount", ""};
    private static final String EMPTY_MESSAGE = "Your activity for this month will appear here.";
    private static final String[] MONTH_NAMES = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };
    private final NumberFormat currencyFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private final DefaultTableModel tableModel;
    private final JTable transactionsTable;
    private final ImageIcon detailsIcon = loadDetailsIcon();
    private Transaction[] transactions = new Transaction[0];
    private Transaction[] displayedTransactions = new Transaction[0];
    private int selectedType;

    public TransactionsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(18, 26, 16, 26));

        add(createTopPanel(), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionsTable = new JTable(tableModel) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (transactions.length == 0) {
                    paintEmptyMessage(graphics, getVisibleRect());
                }
            }
        };
        transactionsTable.getAccessibleContext().setAccessibleDescription(EMPTY_MESSAGE);
        styleTable();
        configureDetailsAction();

        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        scrollPane.setColumnHeaderView(transactionsTable.getTableHeader());
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(PANEL_BACKGROUND);
        scrollPane.getViewport().setBackground(PANEL_BACKGROUND);
        scrollPane.getColumnHeader().setBackground(PANEL_BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = PANEL_BORDER;
                thumbHighlightColor = PANEL_BORDER;
                thumbLightShadowColor = PANEL_BORDER;
                thumbDarkShadowColor = PANEL_BORDER;
                trackColor = PANEL_BACKGROUND;
            }
        });
        add(scrollPane, BorderLayout.CENTER);
    }
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Monthly transactions");
        heading.setFont(HEADING_FONT);
        heading.setForeground(TEXT_COLOR);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(heading);

        JLabel subtitle = new JLabel("Only days with transactions.");
        subtitle.setFont(TABLE_FONT);
        subtitle.setForeground(MUTED_COLOR);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(subtitle);
        topPanel.add(Box.createVerticalStrut(24));

        JPanel filters = new JPanel(new GridLayout(1, 4)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                paintSurface(graphics, getWidth(), getHeight(), FILTER_HEIGHT,
                    PANEL_BACKGROUND, PANEL_BORDER);
            }
        };
        filters.setOpaque(false);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Dimension filterSize = new Dimension(FILTER_WIDTH, FILTER_HEIGHT);
        filters.setPreferredSize(filterSize);
        filters.setMaximumSize(filterSize);

        ButtonGroup group = new ButtonGroup();
        addFilter(filters, group, "All", 0, true);
        addFilter(filters, group, "Income", TransactionType.INCOME, false);
        addFilter(filters, group, "Expenses", TransactionType.EXPENSE, false);
        addFilter(filters, group, "Investments", TransactionType.INVESTMENT, false);

        topPanel.add(filters);
        return topPanel;
    }
    private void addFilter(JPanel panel, ButtonGroup group, String text,
            int type, boolean initiallySelected) {
        JToggleButton button = new JToggleButton(text, initiallySelected) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                if (isSelected() || isFocusOwner()) {
                    paintSurface(graphics, getWidth(), getHeight(), getHeight(),
                        isSelected() ? FILTER_SELECTION : PANEL_BACKGROUND,
                        isFocusOwner() ? MUTED_COLOR : null);
                }
                super.paintComponent(graphics);
            }
        };
        button.setForeground(TEXT_COLOR);
        button.setFont(TABLE_FONT);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.addActionListener(event -> {
            selectedType = type;
            updateTable();
        });
        group.add(button);
        panel.add(button);
    }
    private void styleTable() {
        transactionsTable.setFont(TABLE_FONT);
        transactionsTable.setBackground(PANEL_BACKGROUND);
        transactionsTable.setForeground(TEXT_COLOR);
        transactionsTable.setSelectionBackground(ROW_SELECTION);
        transactionsTable.setSelectionForeground(TEXT_COLOR);
        transactionsTable.setGridColor(PANEL_BORDER);
        transactionsTable.setShowVerticalLines(false);
        transactionsTable.setShowHorizontalLines(true);
        transactionsTable.setIntercellSpacing(new Dimension(0, 1));
        transactionsTable.setRowHeight(ROW_HEIGHT);
        transactionsTable.setFillsViewportHeight(true);
        transactionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = transactionsTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(PANEL_BACKGROUND);
        header.setPreferredSize(new Dimension(0, HEADER_HEIGHT));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, false, false, row, column);
                setFont(TABLE_FONT);
                setForeground(MUTED_COLOR);
                setBackground(PANEL_BACKGROUND);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, PANEL_BORDER),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return this;
            }
        });
        TableColumnModel columns = transactionsTable.getColumnModel();
        int[] widths = {190, 250, 230, 230};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(DETAILS_COLUMN).setMinWidth(44);
        columns.getColumn(DETAILS_COLUMN).setMaxWidth(44);
        columns.getColumn(DETAILS_COLUMN).setPreferredWidth(44);

        transactionsTable.setDefaultRenderer(Object.class, new CellRenderer());
    }
    private void configureDetailsAction() {
        transactionsTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        transactionsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1) {
                    openDetails(transactionsTable.rowAtPoint(event.getPoint()));
                }
            }
        });
        transactionsTable.getInputMap(JComponent.WHEN_FOCUSED).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openTransactionDetails"
        );
        transactionsTable.getActionMap().put("openTransactionDetails", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                openDetails(transactionsTable.getSelectedRow());
            }
        });
    }
    private void openDetails(int viewRow) {
        if (viewRow < 0) {
            return;
        }
        int modelRow = transactionsTable.convertRowIndexToModel(viewRow);
        TransactionDetailsDialog dialog = new TransactionDetailsDialog();
        dialog.setTransaction(displayedTransactions[modelRow]);
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        OverviewPanel.showDimmed(this, dialog);
    }
    public void loadTransactions(Transaction[] transactions) {
        this.transactions = new Transaction[transactions.length];
        for (int i = 0; i < transactions.length; i++) {
            this.transactions[i] = transactions[i];
        }
        updateTable();
        transactionsTable.getAccessibleContext().setAccessibleDescription(
            this.transactions.length == 0 ? EMPTY_MESSAGE : null
        );
        transactionsTable.repaint();
    }
    private static ImageIcon loadDetailsIcon() {
        URL resource = TransactionsPanel.class.getResource("/icons_transactions/DetailsIcon.png");
        return resource == null ? null : new ImageIcon(resource);
    }
    private static void paintEmptyMessage(Graphics graphics, Rectangle area) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );
        g2.setFont(TABLE_FONT);
        g2.setColor(MUTED_COLOR);
        FontMetrics metrics = g2.getFontMetrics();
        int x = area.x + (area.width - metrics.stringWidth(EMPTY_MESSAGE)) / 2;
        int y = area.y + (area.height - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(EMPTY_MESSAGE, x, y);
        g2.dispose();
    }
    private void updateTable() {
        tableModel.setRowCount(0);
        displayedTransactions = new Transaction[transactions.length];
        int displayedIndex = 0;

        for (Transaction transaction : transactions) {
            if (transaction == null) {
                continue;
            }
            if (selectedType != 0 && transaction.getType() != selectedType) {
                continue;
            }
            String category = transaction.getCategory();
            displayedTransactions[displayedIndex] = transaction;
            displayedIndex++;
            tableModel.addRow(new Object[] {
                formatDate(transaction.getDate()),
                transaction.getDescription(),
                category == null ? "" : category,
                formatAmount(transaction),
                "\u2026"
            });
        }
    }
    private String formatAmount(Transaction transaction) {
        double amount = transaction.getAmount();
        int type = transaction.getType();
        if (amount == 0 || type == 0) {
            return currencyFormat.format(amount);
        }
        String sign = amount < 0 || type != TransactionType.INCOME ? "\u2212 " : "+ ";
        if (amount < 0) {
            amount = -amount;
        }
        return sign + currencyFormat.format(amount);
    }
    private static String formatDate(String date) {
        if (date == null) {
            return "";
        }
        if (date.length() != 10) {
            return date;
        }

        try {
            int month = Integer.parseInt(date.substring(3, 5));
            if (month < 1 || month > 12) {
                return date;
            }
            return MONTH_NAMES[month - 1] + " " + date.substring(0, 2);
        } catch (NumberFormatException e) {
            return date;
        }
    }

    private static Color amountColor(int type) {
        if (type == TransactionType.INCOME) {
            return INCOME_COLOR;
        }
        if (type == TransactionType.EXPENSE) {
            return EXPENSE_COLOR;
        }
        return type == TransactionType.INVESTMENT ? INVESTMENT_COLOR : TEXT_COLOR;
    }
    private static void paintSurface(Graphics graphics, int width, int height, int arc,
            Color fill, Color border) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
        RoundRectangle2D shape = new RoundRectangle2D.Double(
            1, 1, width - 2, height - 2, arc, arc
        );
        g2.setColor(fill);
        g2.fill(shape);

        if (border != null) {
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(border);
            g2.draw(shape);
        }
        g2.dispose();
    }
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        paintSurface(graphics, getWidth(), getHeight(), PANEL_ARC,
            PANEL_BACKGROUND, PANEL_BORDER);
    }
    private class CellRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private boolean categoryPill;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);

            int modelColumn = table.convertColumnIndexToModel(column);
            categoryPill = modelColumn == CATEGORY_COLUMN && getText().length() > 0;
            setFont(categoryPill ? CATEGORY_FONT : TABLE_FONT);
            setOpaque(!categoryPill);
            setBackground(selected ? ROW_SELECTION : PANEL_BACKGROUND);
            setForeground(TEXT_COLOR);
            setIcon(null);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, categoryPill ? 22 : 10, 0, 10));

            if (modelColumn == AMOUNT_COLUMN) {
                int modelRow = table.convertRowIndexToModel(row);
                setForeground(amountColor(displayedTransactions[modelRow].getType()));
            } else if (modelColumn == DETAILS_COLUMN) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(MUTED_COLOR);
                if (detailsIcon != null) {
                    setIcon(detailsIcon);
                    setText("");
                }
            }
            return this;
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            if (categoryPill) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setColor(CATEGORY_BACKGROUND);
                int textWidth = getFontMetrics(getFont()).stringWidth(getText());
                int pillWidth = Math.min(textWidth + 24, getWidth() - 20);
                g2.fillRoundRect(10, (getHeight() - 31) / 2, pillWidth, 31, 18, 18);
                g2.dispose();
            }
            super.paintComponent(graphics);
        }
    }
}
