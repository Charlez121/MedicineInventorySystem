package medsys.ui;

import medsys.exception.InsufficientStockException;
import medsys.exception.PharmacyException;
import medsys.model.Medicine;
import medsys.model.Patient;
import medsys.model.Permission;
import medsys.model.StockStatus;
import medsys.model.User;
import medsys.service.DispensingService;
import medsys.service.InventoryService;
import medsys.service.PatientService;
import medsys.transaction.DispenseTransaction;
import medsys.util.TextUtil;

import java.time.LocalDate;

/**
 * Dispense medicine to patients and view dispensing records.
 */
public class DispensingMenu extends Menu {

    private final InventoryService inventory;
    private final PatientService patients;
    private final DispensingService dispensing;

    public DispensingMenu(AppContext ctx) {
        super(ctx, "DISPENSE MEDICINE");
        this.inventory = ctx.getInventoryService();
        this.patients = ctx.getPatientService();
        this.dispensing = ctx.getDispensingService();
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "Dispense medicine to a patient",
            "View today's dispensing records",
            "View all dispensing records"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                dispense();
                break;
            case 2:
                Display.dispenseTable(dispensing.getDispenseRecords(LocalDate.now(), LocalDate.now()));
                break;
            case 3:
                Display.dispenseTable(dispensing.getDispenseRecords());
                break;
            default:
                break;
        }
    }

    private void dispense() throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.DISPENSE);
        ConsoleIO.subtitle("DISPENSE MEDICINE");

        // Step 1: patient
        String patientId = ConsoleIO.readRequired("Patient ID (type L to list patients): ");
        if (patientId.equalsIgnoreCase("L")) {
            Display.patientTable(patients.getAllPatients());
            patientId = ConsoleIO.readRequired("Patient ID: ");
        }
        Patient patient = patients.findPatient(patientId);
        ConsoleIO.info("Patient : " + patient.getName() + ", " + patient.getAge() + " y/o " + patient.getSex()
                + ", " + patient.getWard());

        // Step 2: medicine
        String medicineId = ConsoleIO.readRequired("Medicine ID (type L to list available medicines): ");
        if (medicineId.equalsIgnoreCase("L")) {
            Display.medicineTable(inventory.getAvailableMedicines());
            medicineId = ConsoleIO.readRequired("Medicine ID: ");
        }
        Medicine medicine = inventory.findMedicine(medicineId);
        int available = medicine.getAvailableStock();
        ConsoleIO.info("Medicine: " + medicine.getDisplayName() + " - " + medicine.getDosageForm() + ", "
                + TextUtil.money(medicine.getUnitPrice()) + " per " + medicine.getUnit());
        ConsoleIO.info("Stock   : " + available + " usable " + medicine.getUnit() + "(s) | "
                + (medicine.requiresPrescription() ? "PRESCRIPTION REQUIRED (Rx)" : "Over-the-counter (OTC)"));
        if (available == 0) {
            throw new PharmacyException(medicine.getDisplayName() + " is OUT OF STOCK. Receive new stock first.");
        }

        // Step 3: quantity and prescription
        int quantity = ConsoleIO.readInt("Quantity to dispense: ", 1, 1000000);
        if (quantity > available) {
            throw new InsufficientStockException(medicine.getDisplayName(), quantity, available, medicine.getUnit());
        }
        String prescribedBy = medicine.requiresPrescription()
                ? ConsoleIO.readLine("Prescribing physician (required): ")
                : ConsoleIO.readLine("Prescribing physician (optional, ENTER to skip): ");

        // Step 4: confirm
        double total = quantity * medicine.getUnitPrice();
        if (!ConsoleIO.confirm("Dispense " + quantity + " " + medicine.getUnit() + "(s) of "
                + medicine.getGenericName() + " to " + patient.getName() + " for " + TextUtil.money(total) + "?")) {
            ConsoleIO.info("Dispensing cancelled. No stock was deducted.");
            return;
        }

        DispenseTransaction record = dispensing.dispense(user, patient.getId(), medicine.getId(), quantity,
                prescribedBy);
        ctx.save();
        ConsoleIO.success("Medicine dispensed. Stock was taken from the batch that expires first (FEFO).");
        Display.dispensingSlip(record);

        if (medicine.getStockStatus() != StockStatus.IN_STOCK) {
            ConsoleIO.warning(medicine.getGenericName() + " is now " + medicine.getStockStatus().getLabel() + " ("
                    + medicine.getAvailableStock() + " left, reorder level " + medicine.getReorderLevel()
                    + "). Please reorder.");
        }
    }
}
