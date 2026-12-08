package medsys.ui;

import medsys.AppConfig;
import medsys.exception.PharmacyException;
import medsys.model.Batch;
import medsys.model.Permission;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.transaction.DisposalTransaction;
import medsys.util.TextUtil;

import java.util.List;

/**
 * Monitor expiration dates and dispose of expired stock.
 */
public class ExpiryMenu extends Menu {

    private final InventoryService inventory;

    public ExpiryMenu(AppContext ctx) {
        super(ctx, "EXPIRY MONITORING");
        this.inventory = ctx.getInventoryService();
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View expired stock",
            "View near-expiry stock (within " + AppConfig.NEAR_EXPIRY_DAYS + " days)",
            "View expiry status of all batches",
            "Dispose all expired stock"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                showBatches("EXPIRED STOCK (cannot be dispensed)", inventory.getExpiredBatches());
                break;
            case 2:
                showBatches("NEAR-EXPIRY STOCK (dispense these first)", inventory.getNearExpiryBatches());
                break;
            case 3:
                Display.batchTable(inventory.getAllBatches(), true);
                break;
            case 4:
                disposeExpired();
                break;
            default:
                break;
        }
    }

    private void showBatches(String heading, List<Batch> batches) {
        ConsoleIO.subtitle(heading);
        Display.batchTable(batches, true);
        ConsoleIO.info(batches.size() + " batch(es), total value " + TextUtil.money(totalValue(batches)));
    }

    private void disposeExpired() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.DISPOSE_EXPIRED);

        List<Batch> expired = inventory.getExpiredBatches();
        if (expired.isEmpty()) {
            ConsoleIO.info("There is no expired stock to dispose.");
            return;
        }
        showBatches("EXPIRED STOCK TO DISPOSE", expired);
        if (!ConsoleIO.confirm("Remove all " + expired.size() + " expired batch(es) from the inventory?")) {
            ConsoleIO.info("Disposal cancelled.");
            return;
        }
        String reason = ConsoleIO.readLine("Disposal remarks (ENTER for default): ");

        List<DisposalTransaction> disposals = inventory.disposeExpiredStock(user, reason);
        ctx.save();
        int units = 0;
        double loss = 0;
        for (DisposalTransaction d : disposals) {
            units += d.getQuantity();
            loss += d.getLossValue();
        }
        ConsoleIO.success("Disposed " + disposals.size() + " batch(es), " + units + " unit(s). Recorded loss: "
                + TextUtil.money(loss) + ".");
    }

    private static double totalValue(List<Batch> batches) {
        double total = 0;
        for (Batch b : batches) {
            total += b.getValue();
        }
        return total;
    }
}
