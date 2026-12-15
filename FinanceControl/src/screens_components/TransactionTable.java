package screens_components;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;

import javax.swing.JTable;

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
