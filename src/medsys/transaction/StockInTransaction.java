package medsys.transaction;

import medsys.model.Medicine;
import medsys.model.User;
import medsys.util.TextUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * INHERITANCE: records a delivery of new stock (a new batch).
 */
public class StockInTransaction extends Transaction {

    private static final long serialVersionUID = 1L;

    private final String batchNumber;
    private final LocalDate expirationDate;
    private final String supplier;

    public StockInTransaction(String id, LocalDateTime timestamp, Medicine medicine, int quantity,
                              User performedBy, String batchNumber, LocalDate expirationDate, String supplier) {
        super(id, timestamp, medicine, quantity, performedBy);
        this.batchNumber = batchNumber;
        this.expirationDate = expirationDate;
        this.supplier = supplier;
    }

    @Override
    public String getType() {
        return "STOCK-IN";
    }

    @Override
    public String getDetails() {
        return "Batch " + batchNumber + ", expires " + TextUtil.date(expirationDate) + ", from " + supplier;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public String getSupplier() {
        return supplier;
    }
}
