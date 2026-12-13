package screens_components;

<<<<<<< HEAD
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
=======
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SpinnerDateModel;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

public class NewTransactionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    // Colors And Fonts
    private static final Color PANEL_BACKGROUND = new Color(0x161917);
    private static final Color INPUT_BACKGROUND = new Color(0x121618);
    private static final Color BUTTON_BACKGROUND = new Color(0x1B1E1C);
    private static final Color BORDER_COLOR = new Color(0x343A37);
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color MUTED_COLOR = new Color(0xAEB5BA);
    private static final Color TYPE_SELECTED = new Color(0x465F21);
    private static final Color SAVE_BACKGROUND = new Color(0xB5FF2A);
    private static final Color SAVE_TEXT = new Color(0x101112);
    private static final Color ERROR_COLOR = new Color(0xF58372);
    private static final Font TITLE_FONT = new Font("Inter", Font.BOLD, 28);
    private static final Font FIELD_FONT = new Font("Inter", Font.BOLD, 17);
    private static final Font ERROR_FONT = new Font("Inter", Font.PLAIN, 12);
    private static final int FIELD_HEIGHT = 56;
    private final JTextField descriptionField = new PlaceholderField("E.x. / Coffee and snacks");
    private final JTextField amountField = new PlaceholderField("R$ 0,00");
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> categoryComboBox = new JComboBox<>();
    private final DefaultComboBoxModel<String> categoryOptions =
        new DefaultComboBoxModel<>(new String[] {"Select category"});
    private final DefaultComboBoxModel<String> investmentOptions =
        new DefaultComboBoxModel<>(new String[] {
            "Select type", "FIIs", "Ações", "Poupança", "Criptomoeda",
            "Stocks", "Renda fixa", "Tesouro Direto"
        });
    private final JToggleButton expenseButton = new TypeButton("Expense");
    private final JToggleButton incomeButton = new TypeButton("Income");
    private final JToggleButton investmentButton = new TypeButton("Investment");

    private FormField descriptionInput;
    private FormField amountInput;
    private FormField dateInput;
    private JFormattedTextField dateTextField;

    private TransactionRepository transactionRepository;

    public NewTransactionDialog() {
        setTitle("Add transaction");
        setUndecorated(true);
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        GraphicsDevice screen = getGraphicsConfiguration().getDevice();
        if (screen.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            setBackground(new Color(0, 0, 0, 0));
        } else {
            setBackground(PANEL_BACKGROUND);
        }

        JPanel mainPanel = new SurfacePanel(PANEL_BACKGROUND, 28);
        mainPanel.setLayout(new BorderLayout(0, 26));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(27, 28, 28, 28));
        mainPanel.setPreferredSize(new Dimension(640, 600));
        setContentPane(mainPanel);

        mainPanel.add(createTopPanel(), BorderLayout.NORTH);
        mainPanel.add(createFormPanel(), BorderLayout.CENTER);
        mainPanel.add(createButtonsPanel(), BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(
            event -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        pack();
    }
    private JPanel createTopPanel() {
        JPanel top = transparentPanel(new BorderLayout(0, 27));

        JPanel heading = transparentPanel(new BorderLayout(16, 0));
        JPanel titleBlock = transparentPanel(new BorderLayout(0, 4));
        JLabel title = new JLabel("Add transaction");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_COLOR);
        titleBlock.add(title, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("Organize your transactions in a few steps.");
        subtitle.setFont(FIELD_FONT);
        subtitle.setForeground(MUTED_COLOR);
        titleBlock.add(subtitle, BorderLayout.CENTER);
        heading.add(titleBlock, BorderLayout.CENTER);

        JButton close = new FormButton("\u00D7", false, 18);
        close.setPreferredSize(new Dimension(36, 36));
        close.getAccessibleContext().setAccessibleName("Close");
        close.addActionListener(event -> dispose());
        JPanel closePanel = transparentPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closePanel.add(close);
        heading.add(closePanel, BorderLayout.EAST);
        top.add(heading, BorderLayout.NORTH);

        JPanel types = transparentPanel(new GridLayout(1, 3, 12, 0));
        ButtonGroup group = new ButtonGroup();
        for (JToggleButton button : new JToggleButton[] {
            expenseButton, incomeButton, investmentButton
        }) {
            group.add(button);
            types.add(button);
        }
        expenseButton.setSelected(true);
        top.add(types, BorderLayout.CENTER);

        return top;
    }
    private JPanel createFormPanel() {
        JPanel form = transparentPanel(new GridBagLayout());
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.weighty = 1;
        row.fill = GridBagConstraints.BOTH;
        row.insets = new Insets(0, 0, 5, 0);

        styleTextField(descriptionField);
        styleTextField(amountField);
        descriptionInput = new FormField("Description *", descriptionField, true);
        form.add(descriptionInput, row);

        dateSpinner.setUI(new DateSpinnerUI());
        dateSpinner.setBorder(BorderFactory.createEmptyBorder());
        dateSpinner.setOpaque(false);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        dateEditor.getFormat().setLenient(false);
        dateEditor.setOpaque(false);
        dateTextField = dateEditor.getTextField();
        styleTextField(dateTextField);
        dateTextField.setHorizontalAlignment(JTextField.LEFT);
        dateTextField.setFocusLostBehavior(JFormattedTextField.PERSIST);

        JPanel amountAndDate = transparentPanel(new GridLayout(1, 2, 24, 0));
        amountInput = new FormField("Amount *", amountField, true);
        dateInput = new FormField("Date *", dateSpinner, true);
        amountAndDate.add(amountInput);
        amountAndDate.add(dateInput);
        row.gridy++;
        form.add(amountAndDate, row);

        styleCategoryComboBox();
        FormField categoryInput = new FormField("Category", categoryComboBox, false);
        investmentButton.addItemListener(event -> {
            boolean investment = investmentButton.isSelected();
            categoryInput.label.setText(investment ? "Type" : "Category");
            categoryComboBox.setModel(investment ? investmentOptions : categoryOptions);
        });
        row.gridy++;
        row.insets = new Insets(0, 0, 0, 0);
        form.add(categoryInput, row);
        return form;
    }
    private JPanel createButtonsPanel() {
        JPanel buttons = transparentPanel(new BorderLayout(24, 0));

        JButton cancelButton = new FormButton("Cancel", false, 22);
        cancelButton.setPreferredSize(new Dimension(212, 49));
        cancelButton.addActionListener(event -> dispose());
        buttons.add(cancelButton, BorderLayout.WEST);

        JButton saveButton = new FormButton("Save transaction", true, 22);
        saveButton.setPreferredSize(new Dimension(0, 49));
        saveButton.addActionListener(event -> validateForm());
        buttons.add(saveButton, BorderLayout.CENTER);
        return buttons;
    }
    private static JPanel transparentPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }
    private static void styleTextField(JTextField field) {
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(false);
        field.setFont(FIELD_FONT);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(TEXT_COLOR);
        field.setSelectionColor(TYPE_SELECTED);
        field.setSelectedTextColor(TEXT_COLOR);
    }
    private void styleCategoryComboBox() {
        categoryComboBox.setModel(categoryOptions);
        categoryComboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("\u25BE");
                arrow.setForeground(MUTED_COLOR);
                arrow.setFont(FIELD_FONT);
                arrow.setContentAreaFilled(false);
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusable(false);
                return arrow;
            }
            @Override
            public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean focused) {
                // The field surface paints the background.
            }
        });
        categoryComboBox.setFont(FIELD_FONT);
        categoryComboBox.setOpaque(false);
        categoryComboBox.setBorder(BorderFactory.createEmptyBorder());
        categoryComboBox.setBackground(INPUT_BACKGROUND);
        categoryComboBox.setForeground(TEXT_COLOR);
        categoryComboBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setFont(FIELD_FONT);
                setOpaque(index >= 0);
                setBorder(BorderFactory.createEmptyBorder(4, index < 0 ? 0 : 8, 4, 8));
                setBackground(selected ? TYPE_SELECTED : INPUT_BACKGROUND);
                boolean placeholder = index == 0 || (index < 0 && categoryComboBox.getSelectedIndex() <= 0);
                setForeground(placeholder ? MUTED_COLOR : TEXT_COLOR);
                return this;
            }
        });
    }
    public void setTransactionRepository(
            TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }
    private void validateForm() {
        String description = descriptionField.getText().trim();
        String amountText = amountField.getText().trim();
        String descriptionError = description.length() == 0 ? "Enter a description." : "";

        double amount = 0;
        String amountError = "";
        if (amountText.length() == 0) {
            amountError = "Enter an amount.";
        } else {
            try {
                amount = parseAmount(amountText);
                if (amount <= 0) {
                    amountError = "The amount must be greater than zero.";
                }
            } catch (NumberFormatException e) {
                amountError = "Enter a valid amount, such as 25.000,50.";
            }
        }

        String date = null;
        String dateError = "";
        if (dateTextField.getText().trim().length() == 0) {
            dateError = "Select a date.";
        } else {
            try {
                dateSpinner.commitEdit();
                JSpinner.DateEditor dateEditor =
                    (JSpinner.DateEditor) dateSpinner.getEditor();
                date = dateEditor.getFormat().format(dateSpinner.getValue());
            } catch (ParseException e) {
                dateError = "Enter a valid date (DD/MM/YYYY).";
            }
        }

        descriptionInput.setError(descriptionError);
        amountInput.setError(amountError);
        dateInput.setError(dateError);
        if (descriptionError.length() > 0 || amountError.length() > 0 || dateError.length() > 0) {
            return;
        }

        int type = 0;
        if (expenseButton.isSelected()) {
            type = TransactionType.EXPENSE;
        } else if (incomeButton.isSelected()) {
            type = TransactionType.INCOME;
        } else if (investmentButton.isSelected()) {
            type = TransactionType.INVESTMENT;
        }
        String category =
            (String) categoryComboBox.getSelectedItem();
        if (categoryComboBox.getSelectedIndex() <= 0) {
            category = null;
        }
        Transaction transaction = new Transaction(
            description,
            amount,
            date,
            category,
            type
        );
        TransactionService transactionService =
            new TransactionService();
        String errorMessage =
            transactionService.validateTransaction(transaction);
        if (errorMessage.length() > 0) {
            JOptionPane.showMessageDialog(this, errorMessage);
            return;
        }
        if (transactionRepository == null) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to save. Close and reopen the transaction form."
            );
            return;
        }
        try {
            transactionRepository.add(transaction);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "Transaction saved successfully."
        );
        dispose();
    }
    private double parseAmount(String amountText) {
        if (amountText.matches(
                "[+-]?\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?")) {
            amountText = amountText.replace(".", "");
            amountText = amountText.replace(",", ".");
        } else if (amountText.matches(
                "[+-]?\\d+([,.]\\d{1,2})?")) {
            amountText = amountText.replace(",", ".");
        } else {
            throw new NumberFormatException();
        }
        double amount = Double.parseDouble(amountText);
        if (amount < -Double.MAX_VALUE || amount > Double.MAX_VALUE) {
            throw new NumberFormatException();
        }
        return amount;
    }
    private static void paintSurface(Graphics graphics, int width, int height, int arc,
            Color fill, Color border) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Double(
            1, 1, width - 2, height - 2, arc, arc
        );
        g2.setColor(fill);
        g2.fill(shape);
        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(shape);
        }
        g2.dispose();
    }
    private static class FormField extends JPanel {

        private static final long serialVersionUID = 1L;
        private final JLabel label;
        private final JLabel errorLabel = new JLabel();
        private final SurfacePanel surface = new SurfacePanel(INPUT_BACKGROUND, 22);
        private final JComponent input;

        private FormField(String title, JComponent input, boolean required) {
            super(new BorderLayout(0, 7));
            this.input = input;
            setOpaque(false);

            label = new JLabel(title);
            label.setFont(FIELD_FONT);
            label.setForeground(TEXT_COLOR);
            label.setLabelFor(input);
            add(label, BorderLayout.NORTH);

            surface.setLayout(new BorderLayout());
            surface.setBorder(BorderFactory.createEmptyBorder(0, 17, 0, 17));
            surface.setPreferredSize(new Dimension(0, FIELD_HEIGHT));
            surface.add(input, BorderLayout.CENTER);
            add(surface, BorderLayout.CENTER);

            if (required) {
                // Reserve the error line so validation does not move the inputs.
                errorLabel.setFont(ERROR_FONT);
                errorLabel.setForeground(ERROR_COLOR);
                Dimension errorSize = new Dimension(0, 16);
                errorLabel.setPreferredSize(errorSize);
                errorLabel.setMinimumSize(errorSize);
                add(errorLabel, BorderLayout.SOUTH);
            }
        }

        private void setError(String message) {
            errorLabel.setText(message);
            surface.invalid = message.length() > 0;
            surface.repaint();
            input.getAccessibleContext().setAccessibleDescription(surface.invalid ? message : null);
        }
    }

    private static class SurfacePanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color fill;
        private final int arc;
        private boolean invalid;
        private SurfacePanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            paintSurface(graphics, getWidth(), getHeight(), arc, fill,
                invalid ? ERROR_COLOR : BORDER_COLOR);
        }
    }
    private static class TypeButton extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private TypeButton(String text) {
            super(text);
            setFont(FIELD_FONT);
            setForeground(TEXT_COLOR);
            setPreferredSize(new Dimension(0, 40));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            paintSurface(graphics, getWidth(), getHeight(), getHeight(),
                isSelected() ? TYPE_SELECTED : BUTTON_BACKGROUND,
                isSelected() ? null : BORDER_COLOR);
            super.paintComponent(graphics);
        }
    }
    private static class FormButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final boolean primary;
        private final int arc;
        private FormButton(String text, boolean primary, int arc) {
            super(text);
            this.primary = primary;
            this.arc = arc;
            setFont(FIELD_FONT);
            setForeground(primary ? SAVE_TEXT : TEXT_COLOR);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder());
            setBorderPainted(false);
            setFocusPainted(false);
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            paintSurface(graphics, getWidth(), getHeight(), arc,
                primary ? SAVE_BACKGROUND : BUTTON_BACKGROUND,
                primary ? null : BORDER_COLOR);
            super.paintComponent(graphics);
        }
    }
    private static class PlaceholderField extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String placeholder;
        private PlaceholderField(String placeholder) {
            this.placeholder = placeholder;
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getDocument().getLength() != 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );
            g2.setFont(getFont());
            g2.setColor(MUTED_COLOR);
            FontMetrics metrics = g2.getFontMetrics();
            int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(placeholder, 0, baseline);
            g2.dispose();
        }
    }
    private static class DateSpinnerUI extends BasicSpinnerUI {
        @Override
        protected Component createNextButton() {
            JButton button = createStepButton("\u25B4", "Next date");
            installNextButtonListeners(button);
            return button;
        }
        @Override
        protected Component createPreviousButton() {
            JButton button = createStepButton("\u25BE", "Previous date");
            installPreviousButtonListeners(button);
            return button;
        }
        private JButton createStepButton(String symbol, String accessibleName) {
            JButton button = new JButton(symbol);
            button.setPreferredSize(new Dimension(22, 14));
            button.setFont(FIELD_FONT);
            button.setForeground(MUTED_COLOR);
            button.setContentAreaFilled(false);
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setFocusable(false);
            button.getAccessibleContext().setAccessibleName(accessibleName);
            return button;
>>>>>>> branch 'main' of https://github.com/DuarteCavalcanti/FinanceControl.git
        }
    }
}
