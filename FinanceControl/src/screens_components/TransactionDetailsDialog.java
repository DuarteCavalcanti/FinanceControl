package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import model.Transaction;
import model.TransactionType;

public class TransactionDetailsDialog extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;

    private final JLabel description = UiStyle.label("", UiStyle.BODY, UiStyle.MUTED);
    private final JLabel amount = UiStyle.label("", new Font("Inter", Font.BOLD, 36), UiStyle.TEXT);
    private final JLabel date = UiStyle.label("", UiStyle.BODY, UiStyle.TEXT);
    private final JLabel categoryTitle = UiStyle.label("Category", UiStyle.BODY, UiStyle.MUTED);
    private final JLabel category = UiStyle.label("", UiStyle.BODY, UiStyle.TEXT);

    public TransactionDetailsDialog() {
        UiStyle.configureDialog(this, "Transaction details");

        RoundedPanel main = new RoundedPanel(new BorderLayout(),
            UiStyle.BACKGROUND, UiStyle.BORDER, 28);
        main.setBorder(BorderFactory.createEmptyBorder(27, 28, 28, 28));
        main.setPreferredSize(new Dimension(640, 430));
        setContentPane(main);

        main.add(createHeading(), BorderLayout.NORTH);
        main.add(createDetails(), BorderLayout.CENTER);

        RoundedButton back = new RoundedButton("Back to transactions",
            UiStyle.ACTION, UiStyle.ACTION_TEXT, null, 22);
        back.setPreferredSize(new Dimension(0, 49));
        back.addActionListener(this);
        main.add(back, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(this,
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
    }

    private JPanel createHeading() {
        JPanel heading = UiStyle.panel(new BorderLayout(16, 0));
        JPanel title = UiStyle.panel(new BorderLayout(0, 4));
        title.add(UiStyle.label("Transaction details", new Font("Inter", Font.BOLD, 28),
            UiStyle.TEXT), BorderLayout.NORTH);
        title.add(description, BorderLayout.CENTER);
        heading.add(title, BorderLayout.CENTER);

        RoundedButton close = new RoundedButton("\u00D7", UiStyle.BUTTON, UiStyle.TEXT, UiStyle.BORDER, 18);
        close.setPreferredSize(new Dimension(36, 36));
        close.getAccessibleContext().setAccessibleName("Close");
        close.addActionListener(this);

        RoundedButton edit = new RoundedButton("", UiStyle.BUTTON, UiStyle.TEXT, UiStyle.BORDER, 18);
        edit.setPreferredSize(new Dimension(36, 36));
        edit.setIcon(UiStyle.icon("/icons_transactions/EditIcon.png"));
        edit.setToolTipText("Edit transaction");
        edit.getAccessibleContext().setAccessibleName("Edit transaction");

        RoundedButton delete = new RoundedButton("", UiStyle.BUTTON, UiStyle.TEXT, UiStyle.BORDER, 18);
        delete.setPreferredSize(new Dimension(36, 36));
        delete.setIcon(UiStyle.icon("/icons_transactions/DeleteIcon.png"));
        delete.setToolTipText("Delete transaction");
        delete.getAccessibleContext().setAccessibleName("Delete transaction");

        JPanel buttons = UiStyle.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(close);
        heading.add(buttons, BorderLayout.EAST);
        return heading;
    }

    private JPanel createDetails() {
        JPanel details = UiStyle.panel(new BorderLayout(0, 28));
        details.setBorder(BorderFactory.createEmptyBorder(42, 0, 26, 0));
        details.add(amount, BorderLayout.NORTH);

        JPanel rows = UiStyle.panel(new GridLayout(2, 2, 0, 12));
        rows.add(UiStyle.label("Date", UiStyle.BODY, UiStyle.MUTED));
        rows.add(date);
        rows.add(categoryTitle);
        rows.add(category);
        details.add(rows, BorderLayout.CENTER);
        return details;
    }

    public void setTransaction(Transaction transaction) {
        description.setText(transaction.getDescription());
        description.setToolTipText(transaction.getDescription());
        amount.setText(UiStyle.signedAmount(transaction));
        amount.setForeground(UiStyle.amountColor(transaction.getType()));
        date.setText(transaction.getDate());

        if (transaction.getType() == TransactionType.INVESTMENT) {
            categoryTitle.setText("Type");
        } else {
            categoryTitle.setText("Category");
        }

        String value = transaction.getCategory();
        if (value == null || value.trim().isEmpty()) {
            value = "Not specified";
        }
        category.setText(value);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        dispose();
    }
}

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
            // A modal dialog returns here when it closes.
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
