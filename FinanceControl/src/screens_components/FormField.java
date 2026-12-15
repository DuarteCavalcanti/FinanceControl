package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

class FormField extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel title;
    private final JLabel error;
    private final RoundedPanel surface;
    private final JComponent input;

    FormField(String text, JComponent input, boolean required) {
        super(new BorderLayout(0, 7));
        setOpaque(false);
        this.input = input;

        title = UiStyle.label(text, UiStyle.BODY, UiStyle.TEXT);
        title.setLabelFor(input);
        add(title, BorderLayout.NORTH);

        surface = new RoundedPanel(new BorderLayout(), UiStyle.INPUT, UiStyle.BORDER, 22);
        surface.setBorder(BorderFactory.createEmptyBorder(0, 17, 0, 17));
        surface.setPreferredSize(new Dimension(0, 56));
        surface.add(input, BorderLayout.CENTER);
        add(surface, BorderLayout.CENTER);

        error = UiStyle.label("", new Font("Inter", Font.PLAIN, 12), UiStyle.ERROR);
        if (required) {
            Dimension errorSize = new Dimension(0, 16);
            error.setPreferredSize(errorSize);
            error.setMinimumSize(errorSize);
            add(error, BorderLayout.SOUTH);
        }
    }

    void setTitle(String text) {
        title.setText(text);
    }

    void setError(String message) {
        error.setText(message);
        if (message.isEmpty()) {
            surface.setOutline(UiStyle.BORDER);
            input.getAccessibleContext().setAccessibleDescription(null);
        } else {
            surface.setOutline(UiStyle.ERROR);
            input.getAccessibleContext().setAccessibleDescription(message);
        }
    }
}
