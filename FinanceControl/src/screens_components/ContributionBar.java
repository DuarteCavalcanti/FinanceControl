package screens_components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

class ContributionBar extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color FILL = new Color(0xA771F0);
    private final double share;

    ContributionBar(double share) {
        setOpaque(false);
        this.share = share;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D brush = (Graphics2D) graphics.create();
        brush.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int top = (getHeight() - 20) / 2;
        brush.setColor(UiStyle.BORDER);
        brush.fillRoundRect(0, top, getWidth(), 20, 10, 10);
        brush.setColor(FILL);
        // A fração do total determina quantos pixels da barra ficam roxos.
        int width = Math.max(1, (int) Math.round(getWidth() * share));
        brush.fillRoundRect(0, top, width, 20, 10, 10);
        brush.dispose();
    }
}
