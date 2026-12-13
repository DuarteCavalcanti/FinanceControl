package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.net.URL;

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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import model.Transaction;
import model.TransactionType;

public class TransactionsPanel extends RoundedPanel implements ActionListener, MouseListener {
    private static final long serialVersionUID = 1L;

    static final Font TABLE_FONT = new Font("Inter", Font.BOLD, 15);
    static final int CATEGORY_COLUMN = 2;
    static final int AMOUNT_COLUMN = 3;
    static final int DETAILS_COLUMN = 4;

    private static final int ROW_HEIGHT = 46;
    private static final int FILTER_HEIGHT = 36;
    private static final String OPEN_DETAILS = "openTransactionDetails";
    private static final String[] MONTH_NAMES = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    private final JToggleButton allButton = createFilter("All");
    private final JToggleButton incomeButton = createFilter("Income");
    private final JToggleButton expensesButton = createFilter("Expenses");
    private final JToggleButton investmentsButton = createFilter("Investments");

    private final TransactionTableModel tableModel = new TransactionTableModel();
    private final TransactionTable table = new TransactionTable(tableModel);
    private Transaction[] displayedTransactions = new Transaction[0];
    private Transaction[] transactions = new Transaction[0];
    private int selectedType;

    public TransactionsPanel() {
        super(new BorderLayout(0, 20), UiStyle.BACKGROUND, UiStyle.BORDER, 30);
        setBorder(BorderFactory.createEmptyBorder(18, 26, 16, 26));
        add(createTopPanel(), BorderLayout.NORTH);
        configureTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(UiStyle.BACKGROUND);
        scroll.getViewport().setBackground(UiStyle.BACKGROUND);
        scroll.getColumnHeader().setBackground(UiStyle.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
        add(scroll, BorderLayout.CENTER);
        updateTable();
    }

    private JPanel createTopPanel() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = UiStyle.label("Monthly transactions", new Font("Inter", Font.BOLD, 26), UiStyle.TEXT);
        JLabel subtitle = UiStyle.label("Only days with transactions.", TABLE_FONT, UiStyle.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(subtitle);
        header.add(Box.createVerticalStrut(24));

        RoundedPanel filters = new RoundedPanel(new GridLayout(1, 4),
            UiStyle.BACKGROUND, UiStyle.BORDER, FILTER_HEIGHT);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Dimension filterSize = new Dimension(470, FILTER_HEIGHT);
        filters.setPreferredSize(filterSize);
        filters.setMaximumSize(filterSize);

        ButtonGroup group = new ButtonGroup();
        JToggleButton[] buttons = {allButton, incomeButton, expensesButton, investmentsButton};
        for (JToggleButton button : buttons) {
            button.addActionListener(this);
            group.add(button);
            filters.add(button);
        }
        allButton.setSelected(true);
        header.add(filters);
        return header;
    }

    private static JToggleButton createFilter(String name) {
        JToggleButton button = new TransactionToggleButton(name, null, null,
            UiStyle.SELECTED, UiStyle.TEXT, FILTER_HEIGHT);
        button.setFont(TABLE_FONT);
        return button;
    }

    private void configureTable() {
        table.setFont(TABLE_FONT);
        table.setBackground(UiStyle.BACKGROUND);
        table.setForeground(UiStyle.TEXT);
        table.setSelectionBackground(new java.awt.Color(0x242B26));
        table.setSelectionForeground(UiStyle.TEXT);
        table.setGridColor(UiStyle.BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setRowHeight(ROW_HEIGHT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.addMouseListener(this);
        table.registerKeyboardAction(this, OPEN_DETAILS,
            KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_FOCUSED);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setDefaultRenderer(new TransactionHeaderRenderer());

        TableColumnModel columns = table.getColumnModel();
        int[] widths = {190, 250, 230, 230};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(DETAILS_COLUMN).setMinWidth(44);
        columns.getColumn(DETAILS_COLUMN).setMaxWidth(44);
        columns.getColumn(DETAILS_COLUMN).setPreferredWidth(44);

        URL resource = getClass().getResource("/icons_transactions/DetailsIcon.png");
        ImageIcon icon = null;
        if (resource != null) {
            icon = new ImageIcon(resource);
        }
        table.setDefaultRenderer(Object.class, new TransactionCellRenderer(this, icon));
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (OPEN_DETAILS.equals(event.getActionCommand())) {
            openDetails(table.getSelectedRow());
            return;
        }

        Object source = event.getSource();
        if (source == incomeButton) {
            selectedType = TransactionType.INCOME;
        } else if (source == expensesButton) {
            selectedType = TransactionType.EXPENSE;
        } else if (source == investmentsButton) {
            selectedType = TransactionType.INVESTMENT;
        } else {
            selectedType = 0;
        }
        updateTable();
    }

    @Override
    public void mouseClicked(MouseEvent event) {
        if (event.getButton() == MouseEvent.BUTTON1) {
            openDetails(table.rowAtPoint(event.getPoint()));
        }
    }

    @Override
    public void mousePressed(MouseEvent event) {
    }

    @Override
    public void mouseReleased(MouseEvent event) {
    }

    @Override
    public void mouseEntered(MouseEvent event) {
    }

    @Override
    public void mouseExited(MouseEvent event) {
    }

    private void openDetails(int viewRow) {
        if (viewRow < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        TransactionDetailsDialog dialog = new TransactionDetailsDialog();
        dialog.setTransaction(displayedTransactions[row]);
        DialogBackdrop.show(this, dialog);
    }

    public void loadTransactions(Transaction[] transactions) {
        this.transactions = new Transaction[transactions.length];
        for (int i = 0; i < transactions.length; i++) {
            this.transactions[i] = transactions[i];
        }
        updateTable();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        displayedTransactions = new Transaction[transactions.length];
        int displayedIndex = 0;

        for (Transaction transaction : transactions) {
            if (transaction == null) {
                continue;
            }
            if (selectedType == 0 || transaction.getType() == selectedType) {
                String category = transaction.getCategory();
                if (category == null) {
                    category = "";
                }
                displayedTransactions[displayedIndex] = transaction;
                displayedIndex++;
                Object[] row = {
                    formatDate(transaction.getDate()),
                    transaction.getDescription(),
                    category,
                    UiStyle.signedAmount(transaction),
                    "\u2026"
                };
                tableModel.addRow(row);
            }
        }
        table.setEmptyMessageVisible(transactions.length == 0);
    }

    int getDisplayedType(int modelRow) {
        return displayedTransactions[modelRow].getType();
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
        } catch (NumberFormatException exception) {
            return date;
        }
    }
}

class TransactionTable extends JTable {
    private static final long serialVersionUID = 1L;
    private static final String EMPTY_MESSAGE = "Your activity for this month will appear here.";

    private boolean showEmptyMessage;

    TransactionTable(TransactionTableModel model) {
        super(model);
    }

    void setEmptyMessageVisible(boolean visible) {
        showEmptyMessage = visible;
        if (visible) {
            getAccessibleContext().setAccessibleDescription(EMPTY_MESSAGE);
        } else {
            getAccessibleContext().setAccessibleDescription(null);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (showEmptyMessage) {
            Graphics brush = graphics.create();
            brush.setFont(getFont());
            brush.setColor(UiStyle.MUTED);
            FontMetrics metrics = brush.getFontMetrics();
            Rectangle area = getVisibleRect();
            int x = area.x + (area.width - metrics.stringWidth(EMPTY_MESSAGE)) / 2;
            int y = area.y + (area.height - metrics.getHeight()) / 2 + metrics.getAscent();
            brush.drawString(EMPTY_MESSAGE, x, y);
            brush.dispose();
        }
    }
}

class TransactionTableModel extends DefaultTableModel {
    private static final long serialVersionUID = 1L;

    TransactionTableModel() {
        super(new String[] {"Date", "Description", "Category", "Amount", ""}, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}

class TransactionCellRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;
    private static final Color TAG_BACKGROUND = new Color(0x282C29);
    private static final Font TAG_FONT = new Font("Inter", Font.BOLD, 14);

    private final TransactionsPanel panel;
    private final ImageIcon detailsIcon;
    private boolean showCategory;

    TransactionCellRenderer(TransactionsPanel panel, ImageIcon detailsIcon) {
        this.panel = panel;
        this.detailsIcon = detailsIcon;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean selected, boolean focused, int row, int column) {
        super.getTableCellRendererComponent(table, value, selected, false, row, column);

        int index = table.convertColumnIndexToModel(column);
        showCategory = index == TransactionsPanel.CATEGORY_COLUMN && !getText().isEmpty();
        setOpaque(!showCategory);
        setFont(TransactionsPanel.TABLE_FONT);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        setHorizontalAlignment(SwingConstants.LEFT);
        setIcon(null);

        if (selected) {
            setBackground(table.getSelectionBackground());
        } else {
            setBackground(UiStyle.BACKGROUND);
        }
        setForeground(UiStyle.TEXT);

        if (showCategory) {
            setFont(TAG_FONT);
            setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 10));
        } else if (index == TransactionsPanel.AMOUNT_COLUMN) {
            setForeground(UiStyle.amountColor(panel.getDisplayedType(table.convertRowIndexToModel(row))));
        } else if (index == TransactionsPanel.DETAILS_COLUMN) {
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(UiStyle.MUTED);
            if (detailsIcon != null) {
                setIcon(detailsIcon);
                setText("");
            }
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (showCategory) {
            Graphics2D brush = (Graphics2D) graphics.create();
            brush.setColor(getBackground());
            brush.fillRect(0, 0, getWidth(), getHeight());
            brush.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            brush.setColor(TAG_BACKGROUND);
            int wordWidth = getFontMetrics(getFont()).stringWidth(getText());
            int width = Math.min(wordWidth + 24, getWidth() - 20);
            brush.fillRoundRect(10, (getHeight() - 31) / 2, width, 31, 18, 18);
            brush.dispose();
        }
        super.paintComponent(graphics);
    }
}

class TransactionHeaderRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean selected, boolean focused, int row, int column) {
        super.getTableCellRendererComponent(table, value, false, false, row, column);
        setFont(TransactionsPanel.TABLE_FONT);
        setForeground(UiStyle.MUTED);
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.BORDER),
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
        ));
        return this;
    }
}
