package screens_components;

import java.awt.BorderLayout;
import java.awt.Window;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

class AuthPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    AuthPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    protected void showPage(JFrame page) {
        // A próxima janela ocupa o centro da anterior antes de fecharmos a antiga.
        Window previous = SwingUtilities.getWindowAncestor(this);
        page.setLocationRelativeTo(previous);
        page.setVisible(true);
        if (previous != null) {
            previous.dispose();
        }
    }
}
