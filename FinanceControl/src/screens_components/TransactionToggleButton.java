package screens_components;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.BorderFactory;
import javax.swing.JToggleButton;

class TransactionToggleButton extends JToggleButton {
    private static final long serialVersionUID = 1L;

    private final Color fill;
    private final Color outline;
    private final Color selectedFill;
    private final int arc;

    TransactionToggleButton(String text, Color fill, Color outline,
            Color selectedFill, Color textColor, int arc) {
        super(text);
        this.fill = fill;
        this.outline = outline;
        this.selectedFill = selectedFill;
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
        Color background = fill;
        if (isSelected()) {
            background = selectedFill;
        }
        UiStyle.paintSurface(graphics, getWidth(), getHeight(), arc, background, outline);
        super.paintComponent(graphics);
    }
}
