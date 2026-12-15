package screens_components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;

class DialogBackdrop extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color DIM_COLOR = new Color(0, 0, 0, 128);

    DialogBackdrop() {
        setOpaque(false);
    }

    static void show(Component parent, JDialog dialog) {
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(parent));
        JRootPane root = SwingUtilities.getRootPane(parent);
        if (root == null) {
            dialog.setVisible(true);
            return;
        }

        Component original = root.getGlassPane();
        boolean wasVisible = original.isVisible();
        DialogBackdrop backdrop = new DialogBackdrop();

        try {
            root.setGlassPane(backdrop);
            backdrop.setVisible(true);
            dialog.setVisible(true);
        } finally {
            // Ao fechar a janela, retiramos a camada escura e restauramos a anterior.
            root.setGlassPane(original);
            original.setVisible(wasVisible);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        graphics.setColor(DIM_COLOR);
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }
}
