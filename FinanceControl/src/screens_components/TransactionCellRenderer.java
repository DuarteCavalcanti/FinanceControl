package screens_components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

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

        // O Swing reutiliza este componente. Limpamos o ícone e as cores a cada célula.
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
            int modelRow = table.convertRowIndexToModel(row);
            int type = panel.getDisplayedType(modelRow);
            setForeground(UiStyle.amountColor(type));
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
