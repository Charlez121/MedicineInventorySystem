package medsys.transaction;

import medsys.model.Medicine;
import medsys.model.User;
import medsys.util.TextUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * INHERITANCE: records expired stock that was removed from the inventory.
 */
public class DisposalTransaction extends Transaction {

    private static final long serialVersionUID = 1L;

    private final String batchNumber;
    private final LocalDate expirationDate;
    private final String reason;
    private final double lossValue;

    public DisposalTransaction(String id, LocalDateTime timestamp, Medicine medicine, int quantity,
                               User performedBy, String batchNumber, LocalDate expirationDate, String reason) {
        super(id, timestamp, medicine, quantity, performedBy);
        this.batchNumber = batchNumber;
        this.expirationDate = expirationDate;
        this.reason = reason;
        this.lossValue = quantity * medicine.getUnitPrice();
    }

    @Override
    public String getType() {
        return "DISPOSAL";
    }

    @Override
    public String getDetails() {
        return "Batch " + batchNumber + " (expired " + TextUtil.date(expirationDate) + "), money lost "
                + TextUtil.money(lossValue);
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public String getReason() {
        return reason;
    }

    public double getLossValue() {
        return lossValue;
    }
}
