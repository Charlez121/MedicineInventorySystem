package medsys.report;

import medsys.AppConfig;
import medsys.model.Batch;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.util.TextUtil;

import java.util.List;

/**
 * Lists expired batches (to dispose) and near-expiry batches (to use first).
 */
public class ExpiryReport extends AbstractReport {

    private static final String ROW = "%-10s %-34s %7s %-10s %9s %14s";

    private final InventoryService inventory;

    public ExpiryReport(InventoryService inventory, User generatedBy) {
        super(generatedBy);
        this.inventory = inventory;
    }

    @Override
    public String getTitle() {
        return "Expiry Monitoring Report";
    }

    @Override
    protected void writeBody(StringBuilder out) {
        double expiredValue = writeSection(out, "A. EXPIRED STOCK - remove from shelves and dispose",
                inventory.getExpiredBatches());
        blank(out);
        double nearValue = writeSection(out, "B. NEAR-EXPIRY STOCK - expires within " + AppConfig.NEAR_EXPIRY_DAYS
                + " days, dispense these first", inventory.getNearExpiryBatches());
        blank(out);
        line(out, "Value of expired stock (loss)        : %s", TextUtil.money(expiredValue));
        line(out, "Value of near-expiry stock (at risk) : %s", TextUtil.money(nearValue));
    }

    /** Writes one table and returns the total value of its batches. */
    private double writeSection(StringBuilder out, String heading, List<Batch> batches) {
        line(out, heading);
        if (batches.isEmpty()) {
            line(out, "   None.");
            return 0;
        }
        line(out, ROW, "Batch", "Medicine", "Qty", "Expiry", "Days Left", "Value");
        double total = 0;
        for (Batch b : batches) {
            line(out, ROW, b.getBatchNumber(), TextUtil.fit(b.getMedicine().getDisplayName(), 34),
                    b.getQuantity(), TextUtil.date(b.getExpirationDate()), b.getDaysUntilExpiry(),
                    TextUtil.number(b.getValue()));
            total += b.getValue();
        }
        line(out, "   %d batch(es), total value %s", batches.size(), TextUtil.money(total));
        return total;
    }
}
