package screens_components;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsDevice;
import java.awt.Image;
import java.awt.LayoutManager;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Transaction;
import model.TransactionType;

final class UiStyle {
    static final Color BACKGROUND = new Color(0x161817);
    static final Color INPUT = new Color(0x131719);
    static final Color BUTTON = new Color(0x1B1E1D);
    static final Color BORDER = new Color(0x303433);
    static final Color DIVIDER = new Color(0x3C4140);
    static final Color TEXT = new Color(0xEEF1EF);
    static final Color MUTED = new Color(0xAEB3B1);
    static final Color GREEN = new Color(0xB7FF26);
    static final Color ERROR = new Color(0xF58372);
    static final Color PURPLE = new Color(0xBC88F3);
    static final Color ACTION = new Color(0xB7FF26);
    static final Color ACTION_TEXT = new Color(0x121611);
    static final Color SELECTED = new Color(0x293315);
    static final Font BODY = new Font("Inter", Font.PLAIN, 17);

    private UiStyle() {
    }

    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static void configureDialog(JDialog dialog, String title) {
        dialog.setTitle(title);
        dialog.setUndecorated(true);
        dialog.setModal(true);
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        GraphicsDevice screen = dialog.getGraphicsConfiguration().getDevice();
        if (screen.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } else {
            dialog.setBackground(BACKGROUND);
        }
    }

    static ImageIcon icon(String path) {
        URL resource = UiStyle.class.getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Icon not found: " + path);
        }
        return new ImageIcon(resource);
    }

    static ImageIcon scaleIcon(ImageIcon icon, int size) {
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        double scale = (double) size / Math.max(width, height);
        int newWidth = Math.max(1, (int) Math.round(width * scale));
        int newHeight = Math.max(1, (int) Math.round(height * scale));
        Image image = icon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }

    static String currency(double amount) {
        Locale locale = Locale.forLanguageTag("pt-BR");
        NumberFormat format = NumberFormat.getCurrencyInstance(locale);
        return format.format(amount);
    }

    static String signedAmount(Transaction transaction) {
        double amount = transaction.getAmount();
        int type = transaction.getType();

        if (amount == 0 || type == 0) {
            return currency(amount);
        }
        if (amount < 0 || type != TransactionType.INCOME) {
            return "\u2212 " + currency(Math.abs(amount));
        }
        return "+ " + currency(amount);
    }

    static Color amountColor(int type) {
        if (type == TransactionType.INCOME) {
            return GREEN;
        } else if (type == TransactionType.EXPENSE) {
            return ERROR;
        } else if (type == TransactionType.INVESTMENT) {
            return PURPLE;
        }
        return TEXT;
    }

    // Os botões reutilizam o mesmo desenho para manter a espessura da borda.
    static void paintSurface(Graphics graphics, int width, int height, int arc,
            Color fill, Color border) {
        AuthRoundedPanel.paintRoundedSurface(graphics, width, height, arc, fill, border, 2);
    }
}
