package medsys.data;

import medsys.exception.InsufficientStockException;
import medsys.model.Admin;
import medsys.model.Batch;
import medsys.model.Category;
import medsys.model.Injectable;
import medsys.model.LiquidMedicine;
import medsys.model.Medicine;
import medsys.model.OralSolid;
import medsys.model.Patient;
import medsys.model.Pharmacist;
import medsys.model.TopicalMedicine;
import medsys.model.User;
import medsys.transaction.DispenseTransaction;
import medsys.transaction.StockInTransaction;

import java.time.LocalDate;
import java.util.Map;

/**
 * Builds a ready-to-demo data set the first time the program runs.
 * Dates are relative to TODAY, so there is always some expired,
 * near-expiry and low-stock data to show during the presentation.
 */
public final class SampleData {

    private static final String SUPPLIER_A = "MedSupply Distributors";
    private static final String SUPPLIER_B = "PharmaLink Trading";
    private static final String DR_REYES = "Dr. Jose Reyes";
    private static final String DR_LIM = "Dr. Andrea Lim";

    private SampleData() {
    }

    public static PharmacyData create() {
        PharmacyData data = new PharmacyData();
        LocalDate today = LocalDate.now();

        // ---------------- User accounts ----------------
        User admin = new Admin(data.nextUserId(), "Ma. Teresa Lopez", "09171234567", "admin", "admin123");
        User pharmacist = new Pharmacist(data.nextUserId(), "Juan Dela Cruz", "09181234567", "pharma",
                "pharma123", "PRC-0045123");
        data.getUsers().add(admin);
        data.getUsers().add(pharmacist);

        // ---------------- Patients ----------------
        Patient ana = addPatient(data, "Ana Marie Santos", 34, "F", "Ward 3 - Bed 12", "09201112233");
        Patient roberto = addPatient(data, "Roberto Garcia", 58, "M", "ICU - Bed 2", "09211112233");
        Patient liza = addPatient(data, "Liza Mendoza", 7, "F", "Pedia Ward - Bed 4", "09221112233");
        Patient carlos = addPatient(data, "Carlos Bautista", 45, "M", "Emergency Room", "09231112233");
        Patient elena = addPatient(data, "Elena Ramos", 67, "F", "Out-Patient", "09241112233");

        // ---------------- Medicines + stock batches ----------------
        Medicine paracetamol = addMedicine(data, new OralSolid(data.nextMedicineId(), "Paracetamol", "Biogesic",
                "500 mg", Category.ANALGESIC, 4.50, 100, false, "Tablet"));
        receive(data, admin, paracetamol, 300, today.plusMonths(18), 30, SUPPLIER_A);
        receive(data, admin, paracetamol, 40, today.plusDays(45), 200, SUPPLIER_A);      // near expiry

        Medicine amoxicillin = addMedicine(data, new OralSolid(data.nextMedicineId(), "Amoxicillin", "Amoxil",
                "500 mg", Category.ANTIBIOTIC, 12.00, 80, true, "Capsule"));
        receive(data, admin, amoxicillin, 150, today.plusMonths(12), 20, SUPPLIER_B);
        receive(data, admin, amoxicillin, 25, today.minusDays(15), 400, SUPPLIER_B);      // expired

        Medicine losartan = addMedicine(data, new OralSolid(data.nextMedicineId(), "Losartan", "Cozaar",
                "50 mg", Category.ANTIHYPERTENSIVE, 18.00, 60, true, "Tablet"));
        receive(data, admin, losartan, 200, today.plusMonths(20), 15, SUPPLIER_A);

        Medicine metformin = addMedicine(data, new OralSolid(data.nextMedicineId(), "Metformin", "Glucophage",
                "500 mg", Category.ANTIDIABETIC, 6.75, 100, true, "Tablet"));
        receive(data, admin, metformin, 90, today.plusMonths(14), 60, SUPPLIER_A);       // becomes low stock

        Medicine cetirizine = addMedicine(data, new OralSolid(data.nextMedicineId(), "Cetirizine", "Zyrtec",
                "10 mg", Category.ANTIHISTAMINE, 8.00, 50, false, "Tablet"));
        receive(data, admin, cetirizine, 120, today.plusMonths(10), 10, SUPPLIER_B);

        Medicine omeprazole = addMedicine(data, new OralSolid(data.nextMedicineId(), "Omeprazole", "Losec",
                "20 mg", Category.GASTROINTESTINAL, 15.00, 50, true, "Capsule"));
        receive(data, admin, omeprazole, 90, today.plusDays(60), 150, SUPPLIER_A);       // near expiry

        Medicine salbutamol = addMedicine(data, new LiquidMedicine(data.nextMedicineId(), "Salbutamol",
                "Ventolin", "2 mg/5 mL", Category.RESPIRATORY, 85.00, 20, true, "Syrup", 60));
        receive(data, admin, salbutamol, 35, today.plusMonths(12), 12, SUPPLIER_B);

        Medicine ascorbic = addMedicine(data, new LiquidMedicine(data.nextMedicineId(), "Ascorbic Acid",
                "Ceelin", "100 mg/5 mL", Category.VITAMIN, 120.00, 15, false, "Syrup", 120));
        receive(data, admin, ascorbic, 8, today.minusDays(5), 380, SUPPLIER_A);           // expired
        receive(data, admin, ascorbic, 10, today.plusMonths(9), 25, SUPPLIER_A);         // low stock

        Medicine ceftriaxone = addMedicine(data, new Injectable(data.nextMedicineId(), "Ceftriaxone",
                "Rocephin", "1 g", Category.ANTIBIOTIC, 250.00, 30, false));
        receive(data, admin, ceftriaxone, 50, today.plusMonths(16), 18, SUPPLIER_B);

        Medicine insulin = addMedicine(data, new Injectable(data.nextMedicineId(), "Human Insulin",
                "Humulin R", "100 IU/mL", Category.ANTIDIABETIC, 650.00, 10, true));
        receive(data, admin, insulin, 6, today.plusMonths(5), 8, SUPPLIER_A);            // low stock

        Medicine mupirocin = addMedicine(data, new TopicalMedicine(data.nextMedicineId(), "Mupirocin",
                "Bactroban", "2%", Category.DERMATOLOGICAL, 320.00, 10, true, "Ointment", 15));
        receive(data, admin, mupirocin, 25, today.plusMonths(11), 40, SUPPLIER_B);

        addMedicine(data, new TopicalMedicine(data.nextMedicineId(), "Hydrocortisone", "", "1%",
                Category.DERMATOLOGICAL, 95.00, 10, false, "Cream", 10));                  // out of stock

        // ---------------- Past dispensing records ----------------
        dispense(data, pharmacist, ana, amoxicillin, 21, DR_REYES, 3, 9);
        dispense(data, pharmacist, ana, paracetamol, 10, DR_REYES, 3, 9);
        dispense(data, pharmacist, roberto, ceftriaxone, 2, DR_REYES, 2, 14);
        dispense(data, pharmacist, roberto, omeprazole, 14, DR_REYES, 2, 14);
        dispense(data, pharmacist, liza, salbutamol, 1, DR_LIM, 2, 16);
        dispense(data, pharmacist, liza, ascorbic, 1, "", 2, 16);
        dispense(data, pharmacist, carlos, paracetamol, 20, "", 1, 22);
        dispense(data, admin, elena, losartan, 30, DR_LIM, 1, 10);
        dispense(data, admin, elena, metformin, 30, DR_LIM, 1, 10);

        return data;
    }

    private static Patient addPatient(PharmacyData data, String name, int age, String sex, String ward,
                                      String contact) {
        Patient patient = new Patient(data.nextPatientId(), name, age, sex, ward, contact);
        data.getPatients().add(patient);
        return patient;
    }

    private static Medicine addMedicine(PharmacyData data, Medicine medicine) {
        data.getMedicines().add(medicine);
        return medicine;
    }

    private static void receive(PharmacyData data, User by, Medicine medicine, int quantity, LocalDate expiry,
                                int daysAgo, String supplier) {
        LocalDate received = LocalDate.now().minusDays(daysAgo);
        String lot = data.nextLotNumber();
        medicine.addBatch(new Batch(lot, quantity, expiry, received, supplier));
        data.recordTransaction(new StockInTransaction(data.nextTransactionId(), received.atTime(8, 30),
                medicine, quantity, by, lot, expiry, supplier));
    }

    private static void dispense(PharmacyData data, User by, Patient patient, Medicine medicine, int quantity,
                                 String doctor, int daysAgo, int hour) {
        try {
            Map<String, Integer> batchesUsed = medicine.deductStock(quantity);
            data.recordTransaction(new DispenseTransaction(data.nextTransactionId(),
                    LocalDate.now().minusDays(daysAgo).atTime(hour, 15), medicine, quantity, by, patient, doctor,
                    batchesUsed));
        } catch (InsufficientStockException e) {
            throw new IllegalStateException("Sample data error: " + e.getMessage());
        }
    }
}
