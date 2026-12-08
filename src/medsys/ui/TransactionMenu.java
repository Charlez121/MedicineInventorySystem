package medsys.ui;

import medsys.data.PharmacyData;
import medsys.exception.PharmacyException;
import medsys.transaction.DispenseTransaction;
import medsys.transaction.DisposalTransaction;
import medsys.transaction.StockInTransaction;

/**
 * The audit trail: every stock-in, dispense and disposal ever recorded.
 */
public class TransactionMenu extends Menu {

    public TransactionMenu(AppContext ctx) {
        super(ctx, "TRANSACTION HISTORY");
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "All transactions",
            "Stock-in transactions",
            "Dispense transactions",
            "Disposal transactions"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        PharmacyData data = ctx.getData();
        switch (choice) {
            case 1:
                Display.transactionTable(data.getTransactions());
                break;
            case 2:
                Display.transactionTable(data.getTransactions(StockInTransaction.class));
                break;
            case 3:
                Display.transactionTable(data.getTransactions(DispenseTransaction.class));
                break;
            case 4:
                Display.transactionTable(data.getTransactions(DisposalTransaction.class));
                break;
            default:
                break;
        }
    }
}
