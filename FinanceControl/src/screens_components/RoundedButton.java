package screens_components;

import java.awt.Color;

import javax.swing.BorderFactory;

class RoundedButton extends AuthRoundedButton {
    private static final long serialVersionUID = 1L;

    RoundedButton(String text, Color fill, Color textColor, Color outline, int arc) {
        setText(text);
        setBackground(fill);
        setForeground(textColor);
        setFont(UiStyle.BODY);
        setBorder(BorderFactory.createEmptyBorder());
        setShape(arc, outline);
    }
}
