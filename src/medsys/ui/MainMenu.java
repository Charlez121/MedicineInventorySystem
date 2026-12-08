package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.util.TextUtil;

import java.time.LocalDate;

/**
 * The main menu shown after logging in, with alerts at the top.
 */
public class MainMenu extends Menu {

    public MainMenu(AppContext ctx) {
        super(ctx, "MAIN MENU");
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "Medicine Management",
            "Stock Management",
            "Dispense Medicine",
            "Patient Records",
            "Expiry Monitoring",
            "Reports",
            "Transaction History",
            "User Accounts"
        };
    }

    @Override
    protected String getExitLabel() {
        return "Logout";
    }

    /** Shows who is logged in and any stock or expiry alerts. */
    @Override
    protected void showBanner() {
        User user = ctx.getCurrentUser();
        ConsoleIO.info("User: " + user.getName() + " (" + user.getRole() + ")      Date: "
                + TextUtil.date(LocalDate.now()));

        InventoryService inventory = ctx.getInventoryService();
        int expired = inventory.getExpiredBatches().size();
        int nearExpiry = inventory.getNearExpiryBatches().size();
        int lowStock = inventory.getLowStockMedicines().size();
        if (expired + nearExpiry + lowStock > 0) {
            ConsoleIO.warning(String.format("ALERTS: %d expired batch(es) | %d near-expiry batch(es) | "
                    + "%d low/out-of-stock medicine(s)", expired, nearExpiry, lowStock));
        } else {
            ConsoleIO.info("No alerts. Inventory is in good condition.");
        }
        System.out.println();
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                open(new MedicineMenu(ctx));
                break;
            case 2:
                open(new StockMenu(ctx));
                break;
            case 3:
                open(new DispensingMenu(ctx));
                break;
            case 4:
                open(new PatientMenu(ctx));
                break;
            case 5:
                open(new ExpiryMenu(ctx));
                break;
            case 6:
                open(new ReportMenu(ctx));
                break;
            case 7:
                open(new TransactionMenu(ctx));
                break;
            case 8:
                open(new UserMenu(ctx));
                break;
            default:
                break;
        }
    }
}
