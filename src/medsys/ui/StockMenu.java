package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.model.Medicine;
import medsys.model.Permission;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.transaction.StockInTransaction;
import medsys.util.TextUtil;

import java.time.LocalDate;

/**
 * Receive deliveries (new batches) and look at stock levels.
 */
public class StockMenu extends Menu {

    private final InventoryService inventory;

    public StockMenu(AppContext ctx) {
        super(ctx, "STOCK MANAGEMENT");
        this.inventory = ctx.getInventoryService();
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "Receive stock (new batch / delivery)",
            "View batches of a medicine",
            "View all batches (earliest expiry first)",
            "View low / out-of-stock medicines"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                ctx.getCurrentUser().checkPermission(Permission.RECEIVE_STOCK);
                receiveStock(inventory.findMedicine(ConsoleIO.readRequired("Medicine ID: ")));
                break;
            case 2:
                Display.medicineDetails(inventory.findMedicine(ConsoleIO.readRequired("Medicine ID: ")));
                break;
            case 3:
                Display.batchTable(inventory.getAllBatches(), true);
                break;
            case 4:
                Display.medicineTable(inventory.getLowStockMedicines());
                break;
            default:
                break;
        }
    }

    /** Also used by MedicineMenu right after a new medicine is added. */
    public void receiveStock(Medicine medicine) throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.RECEIVE_STOCK);

        ConsoleIO.subtitle("RECEIVE STOCK - " + medicine.getDisplayName());
        String lot = ConsoleIO.readLine("Batch/Lot number (ENTER to auto-generate): ");
        int quantity = ConsoleIO.readInt("Quantity received (" + medicine.getUnit() + "s): ", 1, 1000000);
        LocalDate expiry = ConsoleIO.readDate("Expiration date (YYYY-MM-DD): ");
        String supplier = ConsoleIO.readLine("Supplier: ");

        StockInTransaction t = inventory.receiveStock(user, medicine.getId(), lot, quantity, expiry, supplier);
        ctx.save();
        ConsoleIO.success("Received " + quantity + " " + medicine.getUnit() + "(s) of " + medicine.getDisplayName()
                + " as batch " + t.getBatchNumber() + " (expires " + TextUtil.date(expiry) + "). Transaction "
                + t.getId() + ".");
        ConsoleIO.info("Available stock is now " + medicine.getAvailableStock() + " " + medicine.getUnit()
                + "(s) [" + medicine.getStockStatus().getLabel() + "].");
    }
}
