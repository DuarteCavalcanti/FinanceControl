package screens_components;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

class ExpenseCategoryBar extends JPanel {

    private static final long serialVersionUID = 1L;
    private double share;

    ExpenseCategoryBar(double share) {
        setOpaque(false);
        if (share < 0) {
            this.share = 0;
        } else if (share > 1) {
            this.share = 1;
        } else {
            this.share = share;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int panelWidth = getWidth();
        int panelHeight = getHeight();
        int barHeight = 10;
        int arc = 10;
        int y = (panelHeight - barHeight) / 2;

        g2.setColor(UiStyle.BORDER);
        g2.fillRoundRect(0, y, panelWidth, barHeight, arc, arc);

        if (share > 0 && panelWidth > 0) {
            int barWidth = (int) Math.round(panelWidth * share);
            if (barWidth < 4 && panelWidth >= 4) {
                barWidth = 4;
            }
            if (barWidth > panelWidth) {
                barWidth = panelWidth;
            }
            g2.setColor(UiStyle.ERROR);
            g2.fillRoundRect(0, y, barWidth, barHeight, arc, arc);
        }

        g2.dispose();
    }
}