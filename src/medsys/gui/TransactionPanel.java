package medsys.gui;

import medsys.transaction.DispenseTransaction;
import medsys.transaction.DisposalTransaction;
import medsys.transaction.StockInTransaction;
import medsys.transaction.Transaction;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tab 7 - Transaction History: the audit trail of every stock-in, dispense and disposal.
 */
public class TransactionPanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private static final String ALL = "Everything";
    private static final String STOCK_IN = "Stock added";
    private static final String DISPENSE = "Medicine given";
    private static final String DISPOSAL = "Thrown away";

    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {ALL, STOCK_IN, DISPENSE, DISPOSAL});
    private final JLabel countLabel = new JLabel();
    private final ListTableModel<Transaction> model = new ListTableModel<Transaction>()
            .column("Record No.", Transaction::getId)
            .column("When", t -> TextUtil.dateTime(t.getTimestamp()))
            .column("What Happened", t -> plainType(t.getType()))   // POLYMORPHISM: each subclass names itself
            .column("Medicine", t -> t.getMedicine().getDisplayName())
            .column("How Many", Integer.class, Transaction::getQuantity)
            .column("Done By", Transaction::getPerformedBy)
            .column("Details", Transaction::getDetails);     // ...and describes itself

    public TransactionPanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        typeBox.addActionListener(e -> refresh());
        add(Ui.header("History",
                "A list of everything that happened: stock added, medicine given and medicine thrown away.",
                new JLabel("   Show:"), typeBox, countLabel), BorderLayout.NORTH);
        javax.swing.JTable table = Ui.table(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public String getTabTitle() {
        return "History";
    }

    @Override
    public void refresh() {
        Object type = typeBox.getSelectedItem();
        List<Transaction> list;
        if (STOCK_IN.equals(type)) {
            list = new ArrayList<>(ctx.getData().getTransactions(StockInTransaction.class));
        } else if (DISPENSE.equals(type)) {
            list = new ArrayList<>(ctx.getData().getTransactions(DispenseTransaction.class));
        } else if (DISPOSAL.equals(type)) {
            list = new ArrayList<>(ctx.getData().getTransactions(DisposalTransaction.class));
        } else {
            list = ctx.getData().getTransactions();
        }
        Collections.reverse(list);   // newest first
        model.setRows(list);
        countLabel.setText("   " + list.size() + " record(s), newest on top");
    }

    /** Turns STOCK-IN / DISPENSE / DISPOSAL into everyday words. */
    private static String plainType(String type) {
        switch (type) {
            case "STOCK-IN": return "Stock added";
            case "DISPENSE": return "Medicine given";
            case "DISPOSAL": return "Thrown away";
            default:         return type;
        }
    }
}
