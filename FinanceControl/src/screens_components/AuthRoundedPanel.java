package screens_components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class AuthRoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private Color outlineColor = new Color(48, 52, 51);
    private int cornerDiameter = 32;

    public AuthRoundedPanel() {
        setOpaque(false);
        setBackground(new Color(22, 24, 23));
    }

    protected void setOutlineColor(Color color) {
        outlineColor = color;
        repaint();
    }

    protected void setCornerDiameter(int diameter) {
        cornerDiameter = diameter;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        paintRoundedSurface(graphics, getWidth(), getHeight(), cornerDiameter,
            getBackground(), outlineColor, 2);
    }

    static void paintRoundedSurface(Graphics graphics, int width, int height,
            int diameter, Color fill, Color outline, int borderWidth) {
        // A cópia permite suavizar as curvas sem mudar o desenho dos outros componentes.
        Graphics2D graphicsCopy = (Graphics2D) graphics.create();
        graphicsCopy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (fill != null) {
            graphicsCopy.setColor(fill);
            graphicsCopy.fillRoundRect(0, 0, width, height, diameter, diameter);
        }

        if (outline != null) {
            graphicsCopy.setColor(outline);
            graphicsCopy.drawRoundRect(0, 0, width - 1, height - 1, diameter, diameter);
            if (borderWidth == 2) {
                graphicsCopy.drawRoundRect(1, 1, width - 3, height - 3, diameter - 2, diameter - 2);
            }
        }

        graphicsCopy.dispose();
    }
}
