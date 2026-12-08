package medsys.service;

import medsys.data.PharmacyData;
import medsys.exception.PharmacyException;
import medsys.exception.PrescriptionRequiredException;
import medsys.model.Medicine;
import medsys.model.Patient;
import medsys.model.Permission;
import medsys.model.User;
import medsys.transaction.DispenseTransaction;
import medsys.util.TextUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Gives medicine to patients and keeps the dispensing records.
 */
public class DispensingService {

    private final PharmacyData data;

    public DispensingService(PharmacyData data) {
        this.data = data;
    }

    /**
     * Dispenses medicine to a patient. The rules checked here:
     * 1. the user must have the DISPENSE permission;
     * 2. the patient and medicine must exist;
     * 3. Rx medicines need the prescribing physician's name;
     * 4. there must be enough NON-EXPIRED stock (expired batches are never dispensed);
     * 5. stock is taken from the batch that expires first (FEFO).
     */
    public DispenseTransaction dispense(User actor, String patientId, String medicineId, int quantity,
                                        String prescribedBy) throws PharmacyException {
        actor.checkPermission(Permission.DISPENSE);
        Patient patient = data.getPatients().findById(patientId);
        Medicine medicine = data.getMedicines().findById(medicineId);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (medicine.requiresPrescription() && TextUtil.isBlank(prescribedBy)) {
            throw new PrescriptionRequiredException(medicine.getDisplayName());
        }

        Map<String, Integer> batchesUsed = medicine.deductStock(quantity);   // may throw InsufficientStockException

        DispenseTransaction record = new DispenseTransaction(data.nextTransactionId(), LocalDateTime.now(),
                medicine, quantity, actor, patient, prescribedBy, batchesUsed);
        data.recordTransaction(record);
        return record;
    }

    /** OVERLOADING: all dispensing records... */
    public List<DispenseTransaction> getDispenseRecords() {
        return data.getTransactions(DispenseTransaction.class);
    }

    /** ...or only those within a date range (both dates included). */
    public List<DispenseTransaction> getDispenseRecords(LocalDate from, LocalDate to) {
        List<DispenseTransaction> result = new ArrayList<>();
        for (DispenseTransaction record : getDispenseRecords()) {
            LocalDate day = record.getTimestamp().toLocalDate();
            if (!day.isBefore(from) && !day.isAfter(to)) {
                result.add(record);
            }
        }
        return result;
    }
}
