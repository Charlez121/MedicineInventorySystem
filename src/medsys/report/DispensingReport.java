package medsys.report;

import medsys.model.User;
import medsys.service.DispensingService;
import medsys.transaction.DispenseTransaction;
import medsys.util.TextUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * All dispensing within a date range, plus totals per medicine.
 */
public class DispensingReport extends AbstractReport {

    private static final String ROW = "%-16s %-9s %-18s %-30s %5s %13s";
    private static final String SUMMARY_ROW = "%-40s %8s %10s %16s";

    private final DispensingService dispensing;
    private final LocalDate from;
    private final LocalDate to;

    public DispensingReport(DispensingService dispensing, User generatedBy, LocalDate from, LocalDate to) {
        super(generatedBy);
        this.dispensing = dispensing;
        this.from = from;
        this.to = to;
    }

    @Override
    public String getTitle() {
        return "Dispensing Report";
    }

    @Override
    protected void writeBody(StringBuilder out) {
        line(out, "Period covered : %s to %s", TextUtil.date(from), TextUtil.date(to));
        blank(out);
        List<DispenseTransaction> records = dispensing.getDispenseRecords(from, to);
        if (records.isEmpty()) {
            line(out, "No medicines were dispensed during this period.");
            return;
        }

        line(out, ROW, "Date/Time", "Txn ID", "Patient", "Medicine", "Qty", "Amount");
        rule(out, '-');
        Map<String, MedicineTotal> totals = new TreeMap<>();
        int totalUnits = 0;
        double totalAmount = 0;
        for (DispenseTransaction r : records) {
            String medicineName = r.getMedicine().getDisplayName();
            line(out, ROW, TextUtil.dateTime(r.getTimestamp()), r.getId(), TextUtil.fit(r.getPatient().getName(), 18),
                    TextUtil.fit(medicineName, 30), r.getQuantity(), TextUtil.number(r.getTotalAmount()));

            MedicineTotal total = totals.get(medicineName);
            if (total == null) {
                total = new MedicineTotal();
                totals.put(medicineName, total);
            }
            total.add(r.getQuantity(), r.getTotalAmount());
            totalUnits += r.getQuantity();
            totalAmount += r.getTotalAmount();
        }
        rule(out, '-');
        blank(out);

        line(out, "SUMMARY PER MEDICINE");
        line(out, SUMMARY_ROW, "Medicine", "Times", "Units", "Amount");
        for (Map.Entry<String, MedicineTotal> entry : totals.entrySet()) {
            MedicineTotal t = entry.getValue();
            line(out, SUMMARY_ROW, TextUtil.fit(entry.getKey(), 40), t.times, t.units, TextUtil.number(t.amount));
        }
        blank(out);
        line(out, "Dispensing transactions : %d", records.size());
        line(out, "Units dispensed         : %,d", totalUnits);
        line(out, "Total amount            : %s", TextUtil.money(totalAmount));
    }

    /** NESTED CLASS: running totals for one medicine. */
    private static class MedicineTotal {
        private int times;
        private int units;
        private double amount;

        void add(int quantity, double value) {
            times++;
            units += quantity;
            amount += value;
        }
    }
}
