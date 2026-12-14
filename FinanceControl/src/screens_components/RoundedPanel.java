package screens_components;

import java.awt.Color;
import java.awt.LayoutManager;

class RoundedPanel extends AuthRoundedPanel {
    private static final long serialVersionUID = 1L;

    RoundedPanel(LayoutManager layout, Color fill, Color outline, int arc) {
        setLayout(layout);
        setBackground(fill);
        setOutlineColor(outline);
        setCornerDiameter(arc);
    }

    void setOutline(Color color) {
        setOutlineColor(color);
    }
}
