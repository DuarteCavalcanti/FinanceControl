package screens_components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

public class AuthRoundedButton extends JButton {

    public AuthRoundedButton() {
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("SansSerif", Font.PLAIN, 13));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(new Color(238, 241, 239));
        setBackground(new Color(27, 30, 29));
    }

    protected void paintComponent(Graphics graphics) {
        Graphics2D graphicsCopy = (Graphics2D) graphics.create();
        graphicsCopy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphicsCopy.setColor(getBackground());
        graphicsCopy.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

        if (getBackground().equals(new Color(27, 30, 29))) {
            graphicsCopy.setColor(new Color(62, 67, 66));
            graphicsCopy.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
        }

        if (isFocusOwner()) {
            graphicsCopy.setColor(getForeground());
            graphicsCopy.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 18, 18);
        }

        graphicsCopy.dispose();
        super.paintComponent(graphics);
    }
}
