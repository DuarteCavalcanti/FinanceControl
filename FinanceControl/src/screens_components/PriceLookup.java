package screens_components;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Locale;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import service.BrapiService;

class PriceLookup implements DocumentListener, ActionListener {
    static final String PRICE_TITLE = "Price (R$) *";

    private final NewTransactionDialog form;
    private final JTextField name;
    private final JTextField date;
    private final JTextField price;
    private final FormField priceField;
    private final BrapiService brapi = new BrapiService();
    private final Timer timer = new Timer(550, this);
    private String lastDate;
    private boolean automatic;
    private boolean fillingPrice;
    private int version;

    PriceLookup(NewTransactionDialog form, JTextField name, JTextField date,
            JTextField price, FormField priceField) {
        this.form = form;
        this.name = name;
        this.date = date;
        this.price = price;
        this.priceField = priceField;
        timer.setRepeats(false);
        name.addActionListener(this);
        name.getDocument().addDocumentListener(this);
        date.getDocument().addDocumentListener(this);
        price.getDocument().addDocumentListener(this);
    }

    void setAutomatic(boolean automatic) {
        this.automatic = automatic;
        lastDate = date.getText();
    }

    void stop() {
        timer.stop();
        // Uma resposta que chegar depois da troca de ativo ou data será ignorada.
        version++;
        priceField.setTitle(PRICE_TITLE);
        priceField.setError("");
    }

    private String ticker() {
        return name.getText().trim().toUpperCase(Locale.ROOT);
    }

    void schedule() {
        stop();
        fillPrice("");
        if (automatic && BrapiService.isTicker(ticker())) {
            // A contagem recomeça a cada tecla. Só consultamos após uma pausa.
            timer.restart();
        }
    }

    private void fillPrice(String text) {
        fillingPrice = true;
        price.setText(text);
        fillingPrice = false;
    }

    @Override
    public void insertUpdate(DocumentEvent event) {
        fieldChanged(event);
    }

    @Override
    public void removeUpdate(DocumentEvent event) {
        fieldChanged(event);
    }

    @Override
    public void changedUpdate(DocumentEvent event) {
        fieldChanged(event);
    }

    private void fieldChanged(DocumentEvent event) {
        if (!automatic || fillingPrice) {
            return;
        }
        if (event.getDocument() == price.getDocument()) {
            // O valor digitado pelo usuário tem prioridade sobre a resposta da API.
            stop();
        } else if (event.getDocument() == name.getDocument()) {
            schedule();
        } else {
            // O seletor apaga e reescreve a data. Esperamos o texto ficar completo.
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    if (automatic && !date.getText().equals(lastDate)) {
                        lastDate = date.getText();
                        schedule();
                    }
                }
            });
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (!automatic || !form.isDisplayable()) {
            return;
        }
        if (event.getSource() == name) {
            schedule();
            return;
        }
        if (!price.getText().isEmpty()) {
            return;
        }
        LocalDate day = form.readDate();
        if (day != null) {
            priceField.setTitle("Price (R$) * - Loading...");
            QuoteRequest request = new QuoteRequest(ticker(), day);
            request.execute();
        }
    }

    // O SwingWorker consulta a rede em segundo plano para a janela continuar respondendo.
    private class QuoteRequest extends SwingWorker<Void, Void> {
        private final String symbol;
        private final LocalDate day;
        private final int requestVersion;
        private BrapiService.Quote quote;
        private String error = "Enter price manually.";

        QuoteRequest(String symbol, LocalDate day) {
            this.symbol = symbol;
            this.day = day;
            requestVersion = version;
        }

        @Override
        protected Void doInBackground() {
            try {
                quote = brapi.getQuote(symbol, day);
            } catch (IOException exception) {
                error = exception.getMessage();
            }
            return null;
        }

        @Override
        protected void done() {
            // O Swing chama este método na tela depois que a consulta termina.
            if (requestVersion != version || !form.isDisplayable()) {
                return;
            }
            priceField.setTitle(PRICE_TITLE);
            if (quote == null) {
                priceField.setError(error);
                return;
            }
            priceField.setError("");
            fillPrice(String.format(Locale.forLanguageTag("pt-BR"), "%.2f", quote.price()));
            if (!quote.date().equals(day)) {
                priceField.setTitle(PRICE_TITLE + " - " + quote.date().format(NewTransactionDialog.DATE_FORMAT));
            }
        }
    }
}
