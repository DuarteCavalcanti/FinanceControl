package screens_components;

import javax.swing.table.DefaultTableModel;

class TransactionTableModel extends DefaultTableModel {
    private static final long serialVersionUID = 1L;

    TransactionTableModel() {
        super(new String[] {"Date", "Description", "Category", "Amount", ""}, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
