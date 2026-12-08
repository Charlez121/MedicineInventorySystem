package medsys.report;

import medsys.model.Medicine;
import medsys.model.StockStatus;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.util.TextUtil;

import java.util.List;

/**
 * Full list of medicines with stock on hand, value and status.
 */
public class InventorySummaryReport extends AbstractReport {

    private static final String ROW = "%-7s %-27s %-10s %6s %6s %10s %13s  %-12s";

    private final InventoryService inventory;

    public InventorySummaryReport(InventoryService inventory, User generatedBy) {
        super(generatedBy);
        this.inventory = inventory;
    }

    @Override
    public String getTitle() {
        return "Inventory Summary Report";
    }

    @Override
    protected void writeBody(StringBuilder out) {
        List<Medicine> medicines = inventory.getAllMedicines();
        line(out, ROW, "ID", "Medicine", "Form", "Avail", "Expd", "Price", "Stock Value", "Status");
        rule(out, '-');

        int totalUnits = 0;
        int expiredUnits = 0;
        int inStock = 0;
        int low = 0;
        int outOfStock = 0;
        for (Medicine m : medicines) {
            line(out, ROW, m.getId(), TextUtil.fit(m.getGenericName() + " " + m.getStrength(), 27),
                    TextUtil.fit(m.getDosageForm(), 10), m.getAvailableStock(), m.getExpiredStock(),
                    TextUtil.number(m.getUnitPrice()), TextUtil.number(m.getStockValue()),
                    m.getStockStatus().getLabel());
            totalUnits += m.getAvailableStock();
            expiredUnits += m.getExpiredStock();
            if (m.getStockStatus() == StockStatus.IN_STOCK) {
                inStock++;
            } else if (m.getStockStatus() == StockStatus.LOW_STOCK) {
                low++;
            } else {
                outOfStock++;
            }
        }
        rule(out, '-');
        line(out, "Medicines on record           : %d", medicines.size());
        line(out, "In stock / Low / Out of stock : %d / %d / %d", inStock, low, outOfStock);
        line(out, "Usable units on hand          : %,d", totalUnits);
        line(out, "Expired units to dispose      : %,d", expiredUnits);
        line(out, "Total inventory value         : %s", TextUtil.money(inventory.getTotalInventoryValue()));
        line(out, "Note: Avail = usable (non-expired) units, Expd = expired units still on the shelf.");
    }
}
