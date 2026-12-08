package medsys.model;

import medsys.AppConfig;
import medsys.util.TextUtil;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One delivery (lot) of a medicine. Each batch has its own quantity and
 * expiration date, which is how the system monitors expiry.
 *
 * INTERFACE (Comparable): batches sort by expiration date, earliest first.
 * This is what makes First-Expiry-First-Out (FEFO) dispensing possible.
 */
public class Batch implements Serializable, Comparable<Batch> {

    private static final long serialVersionUID = 1L;

    private final String batchNumber;
    private final int quantityReceived;
    private int quantity;
    private final LocalDate expirationDate;
    private final LocalDate dateReceived;
    private final String supplier;
    private Medicine medicine;   // the medicine this batch belongs to

    public Batch(String batchNumber, int quantity, LocalDate expirationDate, LocalDate dateReceived,
                 String supplier) {
        if (batchNumber == null || batchNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Batch number cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (expirationDate == null) {
            throw new IllegalArgumentException("Expiration date is required.");
        }
        this.batchNumber = batchNumber.trim().toUpperCase();
        this.quantityReceived = quantity;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
        this.dateReceived = dateReceived == null ? LocalDate.now() : dateReceived;
        this.supplier = (supplier == null || supplier.trim().isEmpty()) ? "N/A" : supplier.trim();
    }

    /** OVERLOADED CONSTRUCTOR: for stock that was received today. */
    public Batch(String batchNumber, int quantity, LocalDate expirationDate, String supplier) {
        this(batchNumber, quantity, expirationDate, LocalDate.now(), supplier);
    }

    /** A batch can still be used up to and including its expiration date. */
    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    /** Negative when the batch has already expired. */
    public long getDaysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    public ExpiryStatus getExpiryStatus() {
        if (isExpired()) {
            return ExpiryStatus.EXPIRED;
        }
        if (getDaysUntilExpiry() <= AppConfig.NEAR_EXPIRY_DAYS) {
            return ExpiryStatus.NEAR_EXPIRY;
        }
        return ExpiryStatus.GOOD;
    }

    /** Usable = not expired and still has stock left. */
    public boolean isUsable() {
        return !isExpired() && quantity > 0;
    }

    public boolean isEmpty() {
        return quantity == 0;
    }

    /** Peso value of the units left in this batch. */
    public double getValue() {
        return medicine == null ? 0 : quantity * medicine.getUnitPrice();
    }

    /**
     * ENCAPSULATION: package-private, so only classes in medsys.model
     * (i.e. Medicine) can lower a batch's quantity. Menus cannot change it directly.
     */
    void deduct(int amount) {
        if (amount <= 0 || amount > quantity) {
            throw new IllegalArgumentException("Invalid deduction of " + amount + " from batch " + batchNumber);
        }
        quantity -= amount;
    }

    /** Called by Medicine.addBatch() to link the batch to its medicine. */
    void assignTo(Medicine medicine) {
        this.medicine = medicine;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public LocalDate getDateReceived() {
        return dateReceived;
    }

    public String getSupplier() {
        return supplier;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    @Override
    public int compareTo(Batch other) {
        return this.expirationDate.compareTo(other.expirationDate);
    }

    @Override
    public String toString() {
        return batchNumber + " (" + quantity + " left, expires " + TextUtil.date(expirationDate) + ")";
    }
}
