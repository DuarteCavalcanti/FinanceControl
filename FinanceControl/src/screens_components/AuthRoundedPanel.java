package screens_components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class AuthRoundedPanel extends JPanel {

    public AuthRoundedPanel() {
        setOpaque(false);
        setBackground(new Color(22, 24, 23));
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D graphicsCopy = (Graphics2D) graphics.create();
        graphicsCopy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphicsCopy.setColor(getBackground());
        graphicsCopy.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);

        graphicsCopy.setColor(new Color(48, 52, 51));
        graphicsCopy.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        graphicsCopy.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 30, 30);
        graphicsCopy.dispose();
    }
}
