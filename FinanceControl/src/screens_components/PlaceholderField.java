package screens_components;

import java.awt.FontMetrics;
import java.awt.Graphics;

import javax.swing.JTextField;

class PlaceholderField extends JTextField {
    private static final long serialVersionUID = 1L;
    private String placeholder;

    PlaceholderField(String placeholder) {
        this.placeholder = placeholder;
    }

    void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getText().isEmpty()) {
            Graphics brush = graphics.create();
            brush.setFont(getFont());
            brush.setColor(UiStyle.MUTED);
            FontMetrics metrics = brush.getFontMetrics();
            int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            brush.drawString(placeholder, 0, baseline);
            brush.dispose();
        }
    }
}
