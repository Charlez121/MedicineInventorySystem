package medsys.gui;

import medsys.model.Batch;
import medsys.model.Medicine;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import java.awt.BorderLayout;

/**
 * Tab 2 - Stock Management: receive deliveries, see every batch and the low-stock list.
 */
public class StockPanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private final ListTableModel<Batch> batchModel = batchColumns();
    private final ListTableModel<Medicine> lowModel = new ListTableModel<Medicine>()
            .column("Code", Medicine::getId)
            .column("Medicine", Medicine::getDisplayName)
            .column("Type", Medicine::getDosageForm)
            .column("In Stock", Integer.class, Medicine::getAvailableStock)
            .column("Order More At", Integer.class, Medicine::getReorderLevel)
            .column("How Many to Order", Integer.class, m -> Math.max(m.getReorderLevel() * 2 - m.getAvailableStock(), 0))
            .column("Stock", m -> Ui.stockText(m.getStockStatus()));
    private final JLabel summary = new JLabel();

    public StockPanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        JTable lowTable = Ui.table(lowModel);

        JPanel batches = new JPanel(new BorderLayout());
        batches.add(Ui.hint("Every delivery we have (a delivery is called a batch). The one that expires first is on top."), BorderLayout.NORTH);
        batches.add(new JScrollPane(Ui.table(batchModel)), BorderLayout.CENTER);
        JPanel low = new JPanel(new BorderLayout());
        low.add(Ui.hint("These medicines are running low or empty. Time to order more."), BorderLayout.NORTH);
        low.add(new JScrollPane(lowTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, batches, low);
        split.setResizeWeight(0.6);
        split.setBorder(null);

        add(Ui.header("Stock",
                "Add stock when a new delivery arrives. You can also click a medicine in the bottom list, then press \"Add Stock for Picked Medicine\".",
                new JLabel("   "),
                Ui.primaryButton("+ Add Stock", e -> receive(null)),
                Ui.button("Add Stock for Picked Medicine",
                        e -> receive(Ui.selected(lowTable, lowModel))),
                summary), BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    /** The batch columns, shared with the Expiry tab. */
    static ListTableModel<Batch> batchColumns() {
        return new ListTableModel<Batch>()
                .column("Batch No.", Batch::getBatchNumber)
                .column("Medicine", b -> b.getMedicine().getDisplayName())
                .column("Type", b -> b.getMedicine().getDosageForm())
                .column("Left", Integer.class, Batch::getQuantity)
                .column("Delivered", Integer.class, Batch::getQuantityReceived)
                .column("Date Delivered", b -> TextUtil.date(b.getDateReceived()))
                .column("Expires On", b -> TextUtil.date(b.getExpirationDate()))
                .column("Days Left", Long.class, Batch::getDaysUntilExpiry)
                .column("Status", b -> Ui.expiryText(b.getExpiryStatus()))
                .column("Cost", Double.class, Batch::getValue)
                .column("From (Supplier)", Batch::getSupplier);
    }

    @Override
    public String getTabTitle() {
        return "Stock";
    }

    @Override
    public void refresh() {
        batchModel.setRows(ctx.getInventoryService().getAllBatches());
        lowModel.setRows(ctx.getInventoryService().getLowStockMedicines());
        summary.setText("   Total cost of all stock: "
                + TextUtil.money(ctx.getInventoryService().getTotalInventoryValue()));
    }

    private void receive(Medicine medicine) {
        Ui.attempt(this, () -> {
            if (ReceiveStockForm.open(this, ctx, medicine)) {
                dataChanged();
            }
        });
    }
}
