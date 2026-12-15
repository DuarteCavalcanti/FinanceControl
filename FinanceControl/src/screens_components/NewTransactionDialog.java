package screens_components;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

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
import service.TransactionValues;

public class NewTransactionDialog extends JDialog implements ActionListener, ItemListener {
    private static final long serialVersionUID = 1L;
    private static final String SAVE_COMMAND = "save";
    private static final String MANUAL_FIELDS = "manual";
    private static final String QUOTED_FIELDS = "quoted";
    private static final String[] TYPES = {
        "Select type", "FIIs", "A\u00e7\u00f5es", "Poupan\u00e7a", "Criptomoeda",
        "Stocks", "Renda fixa", "Tesouro Direto"
    };

    private final PlaceholderField description = new PlaceholderField("E.x. / Coffee and snacks");
    private final JTextField amount = new PlaceholderField("R$ 0,00");
    private final PlaceholderField investmentName = new PlaceholderField("E.x. / PETR4");
    private final PlaceholderField quantity = new PlaceholderField("E.x. / 10");
    private final JTextField unitPrice = new PlaceholderField("0,00");
    private PriceLookup priceLookup;
    private final FormField nameField = new FormField("Name *", investmentName, true);
    private final FormField quantityField = new FormField("Quantity *", quantity, true);
    private final FormField priceField = new FormField(PriceLookup.PRICE_TITLE, unitPrice, true);
    private boolean usesQuantity;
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

    private final CardLayout nameLayout = new CardLayout();
    private final CardLayout quantityLayout = new CardLayout();
    private final JPanel nameRow = UiStyle.panel(nameLayout);
    private final JPanel quantityColumn = UiStyle.panel(quantityLayout);

    private JFormattedTextField dateText;
    private RoundedButton saveButton;
    private TransactionRepository repository;
    private final Transaction original;
    private final TransactionValues values = new TransactionValues();

    public NewTransactionDialog() {
        this(null);
    }

    public NewTransactionDialog(Transaction original) {
        this.original = original;
        String title = "Add transaction";
        if (original != null) {
            title = "Edit transaction";
        }
        UiStyle.configureDialog(this, title);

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
        if (original != null) {
            loadTransaction();
        }
        // Só observamos os campos depois de carregar a compra para preservar o preço salvo.
        priceLookup = new PriceLookup(this, investmentName, dateText, unitPrice, priceField);
        priceLookup.setAutomatic(usesBrapi());
        pack();
    }

    private void loadTransaction() {
        saveButton.setText("Save changes");
        if (original.getType() == TransactionType.INCOME) {
            incomeButton.setSelected(true);
        } else if (original.getType() == TransactionType.INVESTMENT) {
            investmentButton.setSelected(true);
        }
        String savedCategory = original.getCategory();
        if (savedCategory != null && !savedCategory.isBlank()) {
            DefaultComboBoxModel<String> options = categoryOptions;
            if (investmentButton.isSelected()) {
                options = investmentOptions;
            }
            if (options.getIndexOf(savedCategory) < 0) {
                category.addItem(savedCategory);
            }
            category.setSelectedItem(savedCategory);
        }

        try {
            JSpinner.DateEditor editor = (JSpinner.DateEditor) date.getEditor();
            date.setValue(editor.getFormat().parse(original.getDate()));
        } catch (java.text.ParseException exception) {
            dateText.setText(original.getDate());
        }
        String text = original.getDescription();
        if (!usesQuantity) {
            description.setText(text);
            amount.setText(String.format(Locale.ROOT, "%.2f", original.getAmount()).replace('.', ','));
            return;
        }

        loadInvestment(text);
    }

    private void loadInvestment(String text) {
        // Os lançamentos antigos guardam quantidade e preço no texto "MXRF11 (20 x R$ 8,54)".
        int start = text.lastIndexOf(" (");
        int separator = text.indexOf(" x R$", start);
        if (start > 0 && separator > start + 2 && text.endsWith(")")) {
            investmentName.setText(text.substring(0, start));
            quantity.setText(text.substring(start + 2, separator));
            String price = text.substring(separator + " x R$".length(), text.length() - 1);
            unitPrice.setText(price.replace("\u00a0", "").trim());
        } else {
            investmentName.setText(text);
            priceField.setError("Enter the original price and quantity.");
        }
    }

    private JPanel createTop() {
        JPanel top = UiStyle.panel(new BorderLayout(0, 27));
        JPanel header = UiStyle.panel(new BorderLayout(16, 0));
        JPanel titles = UiStyle.panel(new BorderLayout(0, 4));

        JLabel title = UiStyle.label(getTitle(), new Font("Inter", Font.BOLD, 28), UiStyle.TEXT);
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
        JToggleButton button = new TransactionToggleButton(name, UiStyle.BUTTON, UiStyle.BORDER,
            UiStyle.SELECTED, UiStyle.TEXT, 40);
        button.setPreferredSize(new Dimension(0, 40));
        return button;
    }

    private JPanel createForm() {
        styleTextField(description);
        styleTextField(amount);
        styleTextField(investmentName);
        styleTextField(quantity);
        styleTextField(unitPrice);
        configureDate();
        category.setModel(categoryOptions);
        category.setBorder(BorderFactory.createEmptyBorder());
        category.setBackground(UiStyle.INPUT);
        category.setForeground(UiStyle.TEXT);
        category.setFont(UiStyle.BODY);
        investmentButton.addItemListener(this);
        category.addItemListener(this);

        JPanel form = UiStyle.panel(new GridBagLayout());
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.weighty = 1;
        row.fill = GridBagConstraints.BOTH;
        row.insets = new Insets(0, 0, 5, 0);
        JPanel nameAndPrice = UiStyle.panel(new GridLayout(1, 2, 24, 0));
        nameAndPrice.add(nameField);
        nameAndPrice.add(priceField);
        nameRow.add(descriptionField, MANUAL_FIELDS);
        nameRow.add(nameAndPrice, QUOTED_FIELDS);
        form.add(nameRow, row);

        quantityColumn.add(amountField, MANUAL_FIELDS);
        quantityColumn.add(quantityField, QUOTED_FIELDS);
        JPanel amountAndDate = UiStyle.panel(new GridLayout(1, 2, 24, 0));
        amountAndDate.add(quantityColumn);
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

        saveButton = new RoundedButton("Save transaction", UiStyle.ACTION, UiStyle.ACTION_TEXT, null, 22);
        saveButton.setPreferredSize(new Dimension(0, 49));
        saveButton.setActionCommand(SAVE_COMMAND);
        saveButton.addActionListener(this);
        buttons.add(saveButton, BorderLayout.CENTER);
        return buttons;
    }

    @Override
    public void itemStateChanged(ItemEvent event) {
        if (event.getSource() == investmentButton) {
            if (investmentButton.isSelected()) {
                categoryField.setTitle("Type");
                category.setModel(investmentOptions);
            } else {
                categoryField.setTitle("Category");
                category.setModel(categoryOptions);
            }
        }
        updateInvestmentFields();
    }

    private boolean usesBrapi() {
        Object type = category.getSelectedItem();
        return investmentButton.isSelected() && ("FIIs".equals(type) || "A\u00e7\u00f5es".equals(type));
    }

    private void updateInvestmentFields() {
        Object selectedType = category.getSelectedItem();
        String nameExample = "";
        String quantityExample = "10";

        if (investmentButton.isSelected()) {
            descriptionField.setTitle("Name *");
            description.setPlaceholder("E.x. / Investment");

            if ("FIIs".equals(selectedType)) {
                nameExample = "MXRF11";
            } else if ("A\u00e7\u00f5es".equals(selectedType)) {
                nameExample = "PETR4";
            } else if ("Criptomoeda".equals(selectedType)) {
                nameExample = "BTC";
                quantityExample = "0,05";
            } else if ("Stocks".equals(selectedType)) {
                nameExample = "AAPL";
            } else if ("Tesouro Direto".equals(selectedType)) {
                nameExample = "Tesouro Selic";
                quantityExample = "0,01";
            } else if ("Poupan\u00e7a".equals(selectedType)) {
                description.setPlaceholder("E.x. / Emergency savings");
            } else if ("Renda fixa".equals(selectedType)) {
                description.setPlaceholder("E.x. / CDB");
            }
        } else {
            descriptionField.setTitle("Description *");
            description.setPlaceholder("E.x. / Coffee and snacks");
        }

        usesQuantity = !nameExample.isEmpty();
        if (priceLookup != null) {
            priceLookup.setAutomatic(usesBrapi());
            priceLookup.schedule();
        }
        // O CardLayout troca os campos sem precisar reconstruir a janela.
        if (usesQuantity) {
            investmentName.setPlaceholder("E.x. / " + nameExample);
            quantity.setPlaceholder("E.x. / " + quantityExample);
            nameLayout.show(nameRow, QUOTED_FIELDS);
            quantityLayout.show(quantityColumn, QUOTED_FIELDS);
        } else {
            nameLayout.show(nameRow, MANUAL_FIELDS);
            quantityLayout.show(quantityColumn, MANUAL_FIELDS);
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

    @Override
    public void dispose() {
        if (priceLookup != null) {
            priceLookup.stop();
        }
        super.dispose();
    }

    // O modo estrito rejeita datas inexistentes, como 31/02.
    static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    LocalDate readDate() {
        try {
            LocalDate day = LocalDate.parse(dateText.getText().trim(), DATE_FORMAT);
            dateField.setError("");
            return day;
        } catch (DateTimeParseException exception) {
            dateField.setError("Enter a valid date (DD/MM/YYYY).");
            return null;
        }
    }

    private Transaction readInvestment(LocalDate day) {
        String name = investmentName.getText().trim();
        nameField.setError("");
        priceField.setError("");
        quantityField.setError("");
        if (name.isEmpty()) {
            nameField.setError("Enter an asset.");
        }

        double price;
        try {
            price = values.parseAmount(unitPrice.getText().trim());
        } catch (NumberFormatException exception) {
            priceField.setError("Enter a positive price in BRL.");
            return null;
        }
        if (!Double.isFinite(price) || price <= 0) {
            priceField.setError("Enter a positive price in BRL.");
            return null;
        }

        String units = quantity.getText().trim().replace(',', '.');
        if (!values.isValidQuantity(units)) {
            quantityField.setError("Enter a quantity, e.g. 10 or 0,05.");
            return null;
        }
        double total = values.calculateTotal(units, price);
        if (total <= 0 || !Double.isFinite(total)) {
            quantityField.setError("Check the quantity and total.");
            return null;
        }
        if (name.isEmpty()) {
            return null;
        }
        String text = name + " (" + units.replace('.', ',') + " x " + UiStyle.currency(price) + ")";
        return createTransaction(text, total, day);
    }

    private Transaction readManualTransaction(LocalDate day) {
        String text = description.getText().trim();
        descriptionField.setError("");
        amountField.setError("");
        if (text.isEmpty()) {
            descriptionField.setError("Enter a description.");
        }

        double value;
        try {
            value = values.parseAmount(amount.getText().trim());
        } catch (NumberFormatException exception) {
            amountField.setError("Enter a valid amount, such as 25.000,50.");
            return null;
        }
        if (value <= 0 || !Double.isFinite(value)) {
            amountField.setError("The amount must be greater than zero.");
            return null;
        }
        if (text.isEmpty()) {
            return null;
        }
        return createTransaction(text, value, day);
    }

    private Transaction createTransaction(String text, double value, LocalDate dateValue) {
        // A data e os demais campos são validados juntos para mostrar todos os erros de uma vez.
        if (dateValue == null) {
            return null;
        }
        String day = dateValue.format(DATE_FORMAT);
        int type = TransactionType.EXPENSE;
        if (incomeButton.isSelected()) {
            type = TransactionType.INCOME;
        } else if (investmentButton.isSelected()) {
            type = TransactionType.INVESTMENT;
        }

        String selectedCategory = null;
        if (category.getSelectedIndex() > 0) {
            selectedCategory = (String) category.getSelectedItem();
        }

        if (original == null) {
            return new Transaction(text, value, day, selectedCategory, type);
        }
        // Ao editar, mantemos o identificador para atualizar a mesma linha do banco.
        return new Transaction(original.getId(), text, value, day, selectedCategory, type);
    }

    private void saveTransaction() {
        LocalDate day = readDate();
        Transaction transaction;
        if (usesQuantity) {
            transaction = readInvestment(day);
        } else {
            transaction = readManualTransaction(day);
        }
        if (transaction == null) {
            return;
        }
        String error = new TransactionService().validateTransaction(transaction);
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error);
            return;
        }
        if (repository == null) {
            JOptionPane.showMessageDialog(this, "Unable to save. Close and reopen the transaction form.");
            return;
        }

        try {
            if (original == null) {
                repository.add(transaction);
            } else {
                repository.update(transaction);
            }
        } catch (IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "Transaction saved successfully.");
        dispose();
    }
}
