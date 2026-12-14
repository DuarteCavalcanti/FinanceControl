package screens_components;

import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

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
