package screens_components;

import java.awt.Dimension;

import javax.swing.JButton;
import javax.swing.plaf.basic.BasicScrollBarUI;

class InvestmentScrollBar extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
        trackColor = UiStyle.INPUT;
        thumbColor = UiStyle.DIVIDER;
        thumbDarkShadowColor = thumbColor;
        thumbHighlightColor = thumbColor;
        thumbLightShadowColor = thumbColor;
    }

    // Ocultamos as setas para deixar apenas a barra de rolagem.
    @Override
    protected JButton createDecreaseButton(int direction) {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }

    @Override
    protected JButton createIncreaseButton(int direction) {
        return createDecreaseButton(direction);
    }
}
