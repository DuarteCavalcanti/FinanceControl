package screens_components;

import model.Transaction;

// As duas tabelas avisam a tela principal qual lançamento foi escolhido.
interface TransactionDetailsListener {
    void showTransactionDetails(Transaction transaction);
}
