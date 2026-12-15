package screens_components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

public class AuthRoundedButton extends JButton {

    private static final long serialVersionUID = 1L;
    private static final Color SECONDARY_BACKGROUND = new Color(27, 30, 29);
    private static final Color SECONDARY_OUTLINE = new Color(62, 67, 66);

    private Color customOutline;
    private int cornerDiameter = 24;
    private boolean useDefaultOutline = true;

    public AuthRoundedButton() {
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("SansSerif", Font.PLAIN, 13));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(new Color(238, 241, 239));
        setBackground(SECONDARY_BACKGROUND);
    }

    protected void setShape(int diameter, Color outline) {
        cornerDiameter = diameter;
        customOutline = outline;
        useDefaultOutline = false;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Color outline = customOutline;
        if (useDefaultOutline && SECONDARY_BACKGROUND.equals(getBackground())) {
            outline = SECONDARY_OUTLINE;
        }

        AuthRoundedPanel.paintRoundedSurface(graphics, getWidth(), getHeight(), cornerDiameter,
            getBackground(), outline, 1);

        // A borda interna indica qual botão está selecionado pelo teclado.
        if (isFocusOwner()) {
            Graphics2D graphicsCopy = (Graphics2D) graphics.create();
            graphicsCopy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphicsCopy.setColor(getForeground());
            graphicsCopy.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7,
                cornerDiameter - 6, cornerDiameter - 6);
            graphicsCopy.dispose();
        }

        super.paintComponent(graphics);
    }
}
