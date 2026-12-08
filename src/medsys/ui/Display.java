package medsys.ui;

import medsys.AppConfig;
import medsys.model.Batch;
import medsys.model.Medicine;
import medsys.model.Patient;
import medsys.model.Permission;
import medsys.model.User;
import medsys.transaction.DispenseTransaction;
import medsys.transaction.Transaction;
import medsys.util.TextUtil;

import java.util.List;

/**
 * Prints tables and detail screens. Shared by all menus so every
 * screen looks the same.
 */
public final class Display {

    private Display() {
    }

    // ==================================================================
    // Medicines
    // ==================================================================

    public static void medicineTable(List<Medicine> medicines) {
        if (medicines.isEmpty()) {
            ConsoleIO.info("No medicines found.");
            return;
        }
        String row = "%-7s %-27s %-10s %-16s %10s %6s %-3s %-12s%n";
        System.out.printf(row, "ID", "Medicine", "Form", "Category", "Price", "Stock", "Rx", "Status");
        ConsoleIO.line('-');
        for (Medicine m : medicines) {
            System.out.printf(row, m.getId(), TextUtil.fit(m.getGenericName() + " " + m.getStrength(), 27),
                    TextUtil.fit(m.getDosageForm(), 10), m.getCategory().getLabel(),
                    TextUtil.number(m.getUnitPrice()), m.getAvailableStock(),
                    m.requiresPrescription() ? "Rx" : "", m.getStockStatus().getLabel());
        }
        ConsoleIO.line('-');
        ConsoleIO.info(medicines.size() + " medicine(s). Price in " + AppConfig.CURRENCY
                + " per unit. Stock = usable (non-expired) units. Rx = prescription required.");
    }

    public static void medicineDetails(Medicine m) {
        ConsoleIO.subtitle("MEDICINE DETAILS");
        ConsoleIO.field("Medicine ID", m.getId());
        ConsoleIO.field("Generic Name", m.getGenericName());
        ConsoleIO.field("Brand Name", m.getBrandName().isEmpty() ? "-" : m.getBrandName());
        ConsoleIO.field("Strength", m.getStrength());
        ConsoleIO.field("Dosage Form", m.getDosageForm());
        ConsoleIO.field("Form Details", m.getFormDetails());
        ConsoleIO.field("Category", m.getCategory().getLabel());
        ConsoleIO.field("Unit Price", TextUtil.money(m.getUnitPrice()) + " per " + m.getUnit());
        ConsoleIO.field("Prescription", m.requiresPrescription() ? "REQUIRED (Rx)" : "Not required (OTC)");
        ConsoleIO.field("Storage", m.getStorageInstructions());
        ConsoleIO.field("Reorder Level", m.getReorderLevel() + " " + m.getUnit() + "(s)");
        ConsoleIO.field("Available Stock", m.getAvailableStock() + " " + m.getUnit() + "(s)  ["
                + m.getStockStatus().getLabel() + "]");
        ConsoleIO.field("Expired Stock", m.getExpiredStock() + " " + m.getUnit() + "(s)");
        ConsoleIO.field("Nearest Expiry", TextUtil.date(m.getNearestExpiry()));
        ConsoleIO.field("Stock Value", TextUtil.money(m.getStockValue()));
        System.out.println();
        System.out.println("  STOCK BATCHES (earliest expiry first):");
        batchTable(m.getBatches(), false);
    }

    // ==================================================================
    // Batches
    // ==================================================================

    public static void batchTable(List<Batch> batches, boolean showMedicine) {
        if (batches.isEmpty()) {
            ConsoleIO.info("No stock batches.");
            return;
        }
        if (showMedicine) {
            String row = "%-10s %-27s %6s %-10s %9s  %-11s %-20s%n";
            System.out.printf(row, "Batch", "Medicine", "Qty", "Expiry", "Days Left", "Status", "Supplier");
            ConsoleIO.line('-');
            for (Batch b : batches) {
                System.out.printf(row, b.getBatchNumber(), TextUtil.fit(b.getMedicine().getDisplayName(), 27),
                        b.getQuantity(), TextUtil.date(b.getExpirationDate()), b.getDaysUntilExpiry(),
                        b.getExpiryStatus().getLabel(), TextUtil.fit(b.getSupplier(), 20));
            }
        } else {
            String row = "%-10s %6s %8s %-10s %-10s %9s  %-11s %-22s%n";
            System.out.printf(row, "Batch", "Left", "Received", "Date In", "Expiry", "Days Left", "Status",
                    "Supplier");
            ConsoleIO.line('-');
            for (Batch b : batches) {
                System.out.printf(row, b.getBatchNumber(), b.getQuantity(), b.getQuantityReceived(),
                        TextUtil.date(b.getDateReceived()), TextUtil.date(b.getExpirationDate()),
                        b.getDaysUntilExpiry(), b.getExpiryStatus().getLabel(), TextUtil.fit(b.getSupplier(), 22));
            }
        }
        ConsoleIO.line('-');
    }

    // ==================================================================
    // Patients
    // ==================================================================

    public static void patientTable(List<Patient> patients) {
        if (patients.isEmpty()) {
            ConsoleIO.info("No patients found.");
            return;
        }
        String row = "%-9s %-26s %4s %-7s %-24s %-14s%n";
        System.out.printf(row, "ID", "Name", "Age", "Sex", "Ward / Room", "Contact");
        ConsoleIO.line('-');
        for (Patient p : patients) {
            System.out.printf(row, p.getId(), TextUtil.fit(p.getName(), 26), p.getAge(), p.getSex(),
                    TextUtil.fit(p.getWard(), 24), p.getContactNumber());
        }
        ConsoleIO.line('-');
        ConsoleIO.info(patients.size() + " patient(s).");
    }

    public static void patientDetails(Patient p) {
        ConsoleIO.subtitle("PATIENT PROFILE");
        ConsoleIO.field("Patient ID", p.getId());
        ConsoleIO.field("Name", p.getName());
        ConsoleIO.field("Age / Sex", p.getAge() + " / " + p.getSex());
        ConsoleIO.field("Ward / Room", p.getWard());
        ConsoleIO.field("Contact", p.getContactNumber());
    }

    // ==================================================================
    // Transactions
    // ==================================================================

    public static void dispenseTable(List<DispenseTransaction> records) {
        if (records.isEmpty()) {
            ConsoleIO.info("No dispensing records found.");
            return;
        }
        String row = "%-16s %-9s %-18s %-30s %5s %12s%n";
        System.out.printf(row, "Date/Time", "Txn ID", "Patient", "Medicine", "Qty", "Amount");
        ConsoleIO.line('-');
        double total = 0;
        for (DispenseTransaction r : records) {
            System.out.printf(row, TextUtil.dateTime(r.getTimestamp()), r.getId(),
                    TextUtil.fit(r.getPatient().getName(), 18), TextUtil.fit(r.getMedicine().getDisplayName(), 30),
                    r.getQuantity(), TextUtil.number(r.getTotalAmount()));
            total += r.getTotalAmount();
        }
        ConsoleIO.line('-');
        ConsoleIO.info(records.size() + " record(s). Total amount: " + TextUtil.money(total));
    }

    /**
     * WILDCARD GENERICS: accepts a list of ANY Transaction subclass.
     * getType() and getDetails() run the subclass's own version (POLYMORPHISM).
     */
    public static void transactionTable(List<? extends Transaction> transactions) {
        if (transactions.isEmpty()) {
            ConsoleIO.info("No transactions found.");
            return;
        }
        String row = "%-9s %-16s %-9s %-26s %6s  %s%n";
        System.out.printf(row, "Txn ID", "Date/Time", "Type", "Medicine", "Qty", "Details");
        ConsoleIO.line('-');
        for (Transaction t : transactions) {
            System.out.printf(row, t.getId(), TextUtil.dateTime(t.getTimestamp()), t.getType(),
                    TextUtil.fit(t.getMedicine().getGenericName() + " " + t.getMedicine().getStrength(), 26),
                    t.getQuantity(), TextUtil.fit(t.getDetails(), 28));
        }
        ConsoleIO.line('-');
        ConsoleIO.info(transactions.size() + " transaction(s).");
    }

    public static void dispensingSlip(DispenseTransaction t) {
        Medicine m = t.getMedicine();
        Patient p = t.getPatient();
        System.out.println();
        System.out.println("  +------------------------ DISPENSING SLIP ------------------------+");
        ConsoleIO.field("Transaction ID", t.getId());
        ConsoleIO.field("Date / Time", TextUtil.dateTime(t.getTimestamp()));
        ConsoleIO.field("Patient", p.getId() + " - " + p.getName() + " (" + p.getWard() + ")");
        ConsoleIO.field("Medicine", m.getDisplayName() + " - " + m.getDosageForm());
        ConsoleIO.field("Quantity", t.getQuantity() + " " + m.getUnit() + "(s)");
        ConsoleIO.field("Batches Used", t.getBatchesUsedText());
        ConsoleIO.field("Unit Price", TextUtil.money(t.getUnitPrice()));
        ConsoleIO.field("TOTAL AMOUNT", TextUtil.money(t.getTotalAmount()));
        ConsoleIO.field("Prescribed By", t.getPrescribedBy());
        ConsoleIO.field("Dispensed By", t.getPerformedBy());
        ConsoleIO.field("Storage", m.getStorageInstructions());
        System.out.println("  +-----------------------------------------------------------------+");
    }

    // ==================================================================
    // Users
    // ==================================================================

    public static void userTable(List<User> users) {
        String row = "%-7s %-24s %-12s %-14s %-14s %s%n";
        System.out.printf(row, "ID", "Name", "Username", "Role", "Contact", "Permissions");
        ConsoleIO.line('-');
        for (User u : users) {
            System.out.printf(row, u.getId(), TextUtil.fit(u.getName(), 24), u.getUsername(), u.getRole(),
                    u.getContactNumber(), u.getPermissions().size() + " of " + Permission.values().length);
        }
        ConsoleIO.line('-');
    }
}
