package medsys.transaction;

import medsys.model.Medicine;
import medsys.model.Patient;
import medsys.model.User;
import medsys.util.TextUtil;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * INHERITANCE: records medicine given to a patient.
 * It remembers which batches the units came from, so every dispensed
 * unit can be traced back to its lot (important for recalls).
 */
public class DispenseTransaction extends Transaction {

    private static final long serialVersionUID = 1L;

    private final Patient patient;
    private final String prescribedBy;
    private final double unitPrice;                    // price at the time of dispensing
    private final Map<String, Integer> batchesUsed;    // batch number -> units taken

    public DispenseTransaction(String id, LocalDateTime timestamp, Medicine medicine, int quantity,
                               User performedBy, Patient patient, String prescribedBy,
                               Map<String, Integer> batchesUsed) {
        super(id, timestamp, medicine, quantity, performedBy);
        this.patient = patient;
        this.prescribedBy = TextUtil.isBlank(prescribedBy) ? "-" : prescribedBy.trim();
        this.unitPrice = medicine.getUnitPrice();
        this.batchesUsed = new LinkedHashMap<>(batchesUsed);
    }

    @Override
    public String getType() {
        return "DISPENSE";
    }

    @Override
    public String getDetails() {
        return "To " + patient.getName() + ", doctor: " + prescribedBy + ", " + TextUtil.money(getTotalAmount());
    }

    public double getTotalAmount() {
        return getQuantity() * unitPrice;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getPrescribedBy() {
        return prescribedBy;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public Map<String, Integer> getBatchesUsed() {
        return Collections.unmodifiableMap(batchesUsed);
    }

    /** e.g. "LOT-00001 x10, LOT-00004 x5" */
    public String getBatchesUsedText() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : batchesUsed.entrySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(" x").append(entry.getValue());
        }
        return sb.toString();
    }
}
