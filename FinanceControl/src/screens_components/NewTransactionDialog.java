package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SpinnerDateModel;

import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

public class NewTransactionDialog extends JDialog implements ActionListener, ItemListener {
    private static final long serialVersionUID = 1L;
    private static final String SAVE_COMMAND = "save";
    private static final String[] TYPES = {
        "Select type", "FIIs", "Ações", "Poupança", "Criptomoeda",
        "Stocks", "Renda fixa", "Tesouro Direto"
    };

    private final JTextField description = new PlaceholderField("E.x. / Coffee and snacks");
    private final JTextField amount = new PlaceholderField("R$ 0,00");
    private final JSpinner date = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> category = new JComboBox<>();
    private final DefaultComboBoxModel<String> categoryOptions =
        new DefaultComboBoxModel<>(new String[] {"Select category"});
    private final DefaultComboBoxModel<String> investmentOptions = new DefaultComboBoxModel<>(TYPES);

    private final FormField descriptionField = new FormField("Description *", description, true);
    private final FormField amountField = new FormField("Amount *", amount, true);
    private final FormField dateField = new FormField("Date *", date, true);
    private final FormField categoryField = new FormField("Category", category, false);

    private final JToggleButton expenseButton = createTypeButton("Expense");
    private final JToggleButton incomeButton = createTypeButton("Income");
    private final JToggleButton investmentButton = createTypeButton("Investment");

    private JFormattedTextField dateText;
    private TransactionRepository repository;

    public NewTransactionDialog() {
        UiStyle.configureDialog(this, "Add transaction");

        RoundedPanel main = new RoundedPanel(new BorderLayout(0, 26),
            UiStyle.BACKGROUND, UiStyle.BORDER, 28);
        main.setBorder(BorderFactory.createEmptyBorder(27, 28, 28, 28));
        main.setPreferredSize(new Dimension(640, 600));
        setContentPane(main);

        main.add(createTop(), BorderLayout.NORTH);
        main.add(createForm(), BorderLayout.CENTER);
        main.add(createButtons(), BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(this,
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
    }

    private JPanel createTop() {
        JPanel top = UiStyle.panel(new BorderLayout(0, 27));
        JPanel header = UiStyle.panel(new BorderLayout(16, 0));
        JPanel titles = UiStyle.panel(new BorderLayout(0, 4));

        JLabel title = UiStyle.label("Add transaction", new Font("Inter", Font.BOLD, 28), UiStyle.TEXT);
        JLabel subtitle = UiStyle.label("Organize your transactions in a few steps.",
            UiStyle.BODY, UiStyle.MUTED);
        titles.add(title, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.CENTER);
        header.add(titles, BorderLayout.CENTER);

        RoundedButton close = new RoundedButton("\u00D7", UiStyle.BUTTON, UiStyle.TEXT, UiStyle.BORDER, 18);
        close.setPreferredSize(new Dimension(36, 36));
        close.getAccessibleContext().setAccessibleName("Close");
        close.addActionListener(this);
        JPanel closePanel = UiStyle.panel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closePanel.add(close);
        header.add(closePanel, BorderLayout.EAST);
        top.add(header, BorderLayout.NORTH);

        JPanel types = UiStyle.panel(new GridLayout(1, 3, 12, 0));
        ButtonGroup group = new ButtonGroup();
        JToggleButton[] buttons = {expenseButton, incomeButton, investmentButton};
        for (JToggleButton button : buttons) {
            group.add(button);
            types.add(button);
        }
        expenseButton.setSelected(true);
        top.add(types, BorderLayout.CENTER);
        return top;
    }

    private JToggleButton createTypeButton(String name) {
        JToggleButton button = new RoundedToggleButton(name, UiStyle.BUTTON, UiStyle.BORDER,
            UiStyle.SELECTED, UiStyle.TEXT, 40);
        button.setPreferredSize(new Dimension(0, 40));
        return button;
    }

    private JPanel createForm() {
        styleTextField(description);
        styleTextField(amount);
        configureDate();

        category.setModel(categoryOptions);
        category.setBorder(BorderFactory.createEmptyBorder());
        category.setBackground(UiStyle.INPUT);
        category.setForeground(UiStyle.TEXT);
        category.setFont(UiStyle.BODY);
        investmentButton.addItemListener(this);

        JPanel form = UiStyle.panel(new GridBagLayout());
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.weighty = 1;
        row.fill = GridBagConstraints.BOTH;
        row.insets = new Insets(0, 0, 5, 0);
        form.add(descriptionField, row);

        JPanel amountAndDate = UiStyle.panel(new GridLayout(1, 2, 24, 0));
        amountAndDate.add(amountField);
        amountAndDate.add(dateField);
        row.gridy++;
        form.add(amountAndDate, row);

        row.gridy++;
        row.insets = new Insets(0, 0, 0, 0);
        form.add(categoryField, row);
        return form;
    }

    private void configureDate() {
        date.setBorder(BorderFactory.createEmptyBorder());
        date.setBackground(UiStyle.INPUT);
        date.setOpaque(false);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(date, "dd/MM/yyyy");
        date.setEditor(editor);
        editor.getFormat().setLenient(false);
        editor.setOpaque(false);
        dateText = editor.getTextField();
        styleTextField(dateText);
        dateText.setHorizontalAlignment(JTextField.LEFT);
        dateText.setFocusLostBehavior(JFormattedTextField.PERSIST);
    }

    private void styleTextField(JTextField field) {
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(false);
        field.setFont(UiStyle.BODY);
        field.setForeground(UiStyle.TEXT);
        field.setCaretColor(UiStyle.TEXT);
        field.setSelectionColor(UiStyle.SELECTED);
        field.setSelectedTextColor(UiStyle.TEXT);
    }

    private JPanel createButtons() {
        JPanel buttons = UiStyle.panel(new BorderLayout(24, 0));

        RoundedButton cancel = new RoundedButton("Cancel", UiStyle.BUTTON, UiStyle.TEXT, UiStyle.BORDER, 22);
        cancel.setPreferredSize(new Dimension(212, 49));
        cancel.addActionListener(this);
        buttons.add(cancel, BorderLayout.WEST);

        RoundedButton save = new RoundedButton("Save transaction", UiStyle.ACTION, UiStyle.ACTION_TEXT, null, 22);
        save.setPreferredSize(new Dimension(0, 49));
        save.setActionCommand(SAVE_COMMAND);
        save.addActionListener(this);
        buttons.add(save, BorderLayout.CENTER);
        return buttons;
    }

    @Override
    public void itemStateChanged(ItemEvent event) {
        if (investmentButton.isSelected()) {
            categoryField.setTitle("Type");
            category.setModel(investmentOptions);
        } else {
            categoryField.setTitle("Category");
            category.setModel(categoryOptions);
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (SAVE_COMMAND.equals(event.getActionCommand())) {
            saveTransaction();
        } else {
            dispose();
        }
    }

    public void setTransactionRepository(TransactionRepository transactionRepository) {
        repository = transactionRepository;
    }

    private void saveTransaction() {
        String text = description.getText().trim();
        String descriptionError = "";
        if (text.isEmpty()) {
            descriptionError = "Enter a description.";
        }

        String amountText = amount.getText().trim();
        BigDecimal value = null;
        String amountError = "";
        if (amountText.isEmpty()) {
            amountError = "Enter an amount.";
        } else {
            try {
                value = parseAmount(amountText);
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    amountError = "The amount must be greater than zero.";
                }
            } catch (NumberFormatException exception) {
                amountError = "Enter a valid amount, such as 25.000,50.";
            }
        }

        LocalDate day = null;
        String dateError = "";
        if (dateText.getText().trim().isEmpty()) {
            dateError = "Select a date.";
        } else {
            try {
                date.commitEdit();
                Date selected = (Date) date.getValue();
                day = selected.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            } catch (ParseException exception) {
                dateError = "Enter a valid date (DD/MM/YYYY).";
            }
        }

        // Validate all required fields before returning.
        descriptionField.setError(descriptionError);
        amountField.setError(amountError);
        dateField.setError(dateError);
        if (!descriptionError.isEmpty() || !amountError.isEmpty() || !dateError.isEmpty()) {
            return;
        }

        TransactionType type = TransactionType.EXPENSE;
        if (incomeButton.isSelected()) {
            type = TransactionType.INCOME;
        } else if (investmentButton.isSelected()) {
            type = TransactionType.INVESTMENT;
        }

        String selectedCategory = null;
        if (category.getSelectedIndex() > 0) {
            selectedCategory = (String) category.getSelectedItem();
        }

        Transaction transaction = new Transaction(text, value, day, selectedCategory, type);
        String error = new TransactionService().validateTransaction(transaction);
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error);
            return;
        }
        if (repository == null) {
            JOptionPane.showMessageDialog(this, "Unable to save. Close and reopen the transaction form.");
            return;
        }

        repository.add(transaction);
        JOptionPane.showMessageDialog(this, "Transaction saved successfully.");
        dispose();
    }

    private BigDecimal parseAmount(String text) {
        String sign = "";
        if (!text.isEmpty() && (text.charAt(0) == '+' || text.charAt(0) == '-')) {
            sign = text.substring(0, 1);
            text = text.substring(1);
        }

        int decimal = text.indexOf(',');
        int dot = text.indexOf('.');
        if (decimal < 0 && dot >= 0 && text.indexOf('.', dot + 1) < 0) {
            int count = text.length() - dot - 1;
            if (count == 1 || count == 2) {
                decimal = dot;
            }
        }

        String wholePart = text;
        String fractionalPart = "";
        if (decimal >= 0) {
            wholePart = text.substring(0, decimal);
            String digits = text.substring(decimal + 1);
            if (digits.length() > 2 || !hasOnlyDigits(digits)) {
                throw new NumberFormatException();
            }
            fractionalPart = "." + digits;
        }
        return new BigDecimal(sign + readWholePart(wholePart) + fractionalPart);
    }

    private String readWholePart(String text) {
        int dot = text.indexOf('.');
        if (dot < 0) {
            if (!hasOnlyDigits(text)) {
                throw new NumberFormatException();
            }
            return text;
        }

        String digits = text.substring(0, dot);
        if (digits.length() > 3 || !hasOnlyDigits(digits)) {
            throw new NumberFormatException();
        }

        int start = dot + 1;
        while (start <= text.length()) {
            int end = text.indexOf('.', start);
            if (end < 0) {
                end = text.length();
            }
            String group = text.substring(start, end);
            if (group.length() != 3 || !hasOnlyDigits(group)) {
                throw new NumberFormatException();
            }
            digits = digits + group;
            start = end + 1;
        }
        return digits;
    }

    private boolean hasOnlyDigits(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char digit = text.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }
}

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

class PlaceholderField extends JTextField {
    private static final long serialVersionUID = 1L;
    private final String placeholder;

    PlaceholderField(String placeholder) {
        this.placeholder = placeholder;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getText().isEmpty()) {
            Graphics brush = graphics.create();
            brush.setFont(getFont());
            brush.setColor(UiStyle.MUTED);
            FontMetrics metrics = brush.getFontMetrics();
            int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            brush.drawString(placeholder, 0, baseline);
            brush.dispose();
        }
    }
}
