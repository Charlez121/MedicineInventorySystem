package medsys.gui;

import medsys.AppConfig;
import medsys.model.Batch;
import medsys.model.Permission;
import medsys.service.InventoryService;
import medsys.transaction.DisposalTransaction;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Tab 5 - Expiry Monitoring: expired and near-expiry stock, and disposal of expired stock.
 */
public class ExpiryPanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private static final String EXPIRED = "Already expired";
    private static final String NEAR = "Expires in the next " + AppConfig.NEAR_EXPIRY_DAYS + " days";
    private static final String ALL = "Everything";

    private final InventoryService inventory;
    private final JComboBox<String> viewBox = new JComboBox<>(new String[] {EXPIRED, NEAR, ALL});
    private final ListTableModel<Batch> model = StockPanel.batchColumns();
    private final JLabel summary = new JLabel();

    public ExpiryPanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        this.inventory = ctx.getInventoryService();
        viewBox.addActionListener(e -> refresh());

        add(Ui.header("Expiring Medicine",
                "Check which medicine is expired or will expire soon. Expired medicine should be thrown away.",
                new JLabel("   Show:"), viewBox, summary), BorderLayout.NORTH);
        add(new JScrollPane(Ui.table(model)), BorderLayout.CENTER);
        add(Ui.row(Ui.primaryButton("Throw Away All Expired Medicine", e -> dispose())), BorderLayout.SOUTH);
    }

    @Override
    public String getTabTitle() {
        return "Expiring";
    }

    @Override
    public void refresh() {
        Object view = viewBox.getSelectedItem();
        List<Batch> batches;
        if (EXPIRED.equals(view)) {
            batches = inventory.getExpiredBatches();
        } else if (NEAR.equals(view)) {
            batches = inventory.getNearExpiryBatches();
        } else {
            batches = inventory.getAllBatches();
        }
        model.setRows(batches);
        double value = 0;
        int units = 0;
        for (Batch batch : batches) {
            value += batch.getValue();
            units += batch.getQuantity();
        }
        summary.setText("   " + batches.size() + " batch(es), " + units + " piece(s), cost "
                + TextUtil.money(value));
    }

    private void dispose() {
        Ui.attempt(this, () -> {
            user().checkPermission(Permission.DISPOSE_EXPIRED);
            List<Batch> expired = inventory.getExpiredBatches();
            if (expired.isEmpty()) {
                Ui.info(this, "Good news! There is no expired medicine to throw away.");
                return;
            }
            String reason = JOptionPane.showInputDialog(this,
                    expired.size() + " expired batch(es) will be removed from the stock.\n\n"
                            + "Add a note if you want (you can leave this empty):",
                    "Throw Away Expired Medicine", JOptionPane.WARNING_MESSAGE);
            if (reason == null) {
                return;   // cancelled
            }
            List<DisposalTransaction> disposals = inventory.disposeExpiredStock(user(), reason);
            dataChanged();
            double loss = 0;
            for (DisposalTransaction d : disposals) {
                loss += d.getLossValue();
            }
            Ui.info(this, "Threw away " + disposals.size() + " expired batch(es).\nMoney lost: "
                    + TextUtil.money(loss));
        });
    }
}
