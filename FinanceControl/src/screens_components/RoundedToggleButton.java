package screens_components;

import java.awt.Color;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

// O menu usa o mesmo botão dos filtros, mas também muda a cor do texto.
class RoundedToggleButton extends TransactionToggleButton implements ItemListener {
    private static final long serialVersionUID = 1L;
    private final Color selectedText;

    RoundedToggleButton(String text, Color selectedFill, Color selectedText) {
        super(text, null, null, selectedFill, UiStyle.TEXT, 18);
        this.selectedText = selectedText;
        addItemListener(this);
    }

    @Override
    public void itemStateChanged(ItemEvent event) {
        if (isSelected()) {
            setForeground(selectedText);
        } else {
            setForeground(UiStyle.TEXT);
        }
        repaint();
    }
}
