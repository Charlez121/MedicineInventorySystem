package medsys.report;

import medsys.model.Medicine;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.util.TextUtil;

import java.util.List;

/**
 * Medicines at or below their reorder level, with a suggested order quantity.
 */
public class LowStockReport extends AbstractReport {

    private static final String ROW = "%-7s %-34s %-9s %8s %8s %12s  %-12s";

    private final InventoryService inventory;

    public LowStockReport(InventoryService inventory, User generatedBy) {
        super(generatedBy);
        this.inventory = inventory;
    }

    @Override
    public String getTitle() {
        return "Low Stock Report";
    }

    @Override
    protected void writeBody(StringBuilder out) {
        List<Medicine> lowStock = inventory.getLowStockMedicines();
        if (lowStock.isEmpty()) {
            line(out, "All medicines are above their reorder levels. No reorder needed.");
            return;
        }
        line(out, ROW, "ID", "Medicine", "Unit", "On Hand", "Reorder", "Suggest Ord.", "Status");
        rule(out, '-');
        for (Medicine m : lowStock) {
            int suggested = Math.max(m.getReorderLevel() * 2 - m.getAvailableStock(), 1);
            line(out, ROW, m.getId(), TextUtil.fit(m.getDisplayName(), 34), m.getUnit(), m.getAvailableStock(),
                    m.getReorderLevel(), suggested, m.getStockStatus().getLabel());
        }
        rule(out, '-');
        line(out, "%d medicine(s) need to be reordered.", lowStock.size());
        line(out, "Suggested order = enough to bring stock up to twice the reorder level.");
    }
}
