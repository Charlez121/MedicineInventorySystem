package medsys.transaction;

import medsys.model.Identifiable;
import medsys.model.Medicine;
import medsys.model.User;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ABSTRACT CLASS: a record of anything that changed the stock.
 * Subclasses: StockInTransaction, DispenseTransaction, DisposalTransaction.
 *
 * Transactions are never edited after they are created (all fields are final),
 * so the history can be trusted as an audit trail.
 */
public abstract class Transaction implements Identifiable, Serializable, Comparable<Transaction> {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final LocalDateTime timestamp;
    private final Medicine medicine;
    private final int quantity;
    private final String performedBy;

    protected Transaction(String id, LocalDateTime timestamp, Medicine medicine, int quantity, User performedBy) {
        this.id = id;
        this.timestamp = timestamp;
        this.medicine = medicine;
        this.quantity = quantity;
        // Keep the name (not the object) so history stays readable even if the account is changed later.
        this.performedBy = performedBy == null ? "System" : performedBy.getName();
    }

    /** POLYMORPHISM: each transaction type names itself... */
    public abstract String getType();

    /** ...and describes its own details. */
    public abstract String getDetails();

    @Override
    public String getId() {
        return id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    /** Transactions sort from oldest to newest. */
    @Override
    public int compareTo(Transaction other) {
        return this.timestamp.compareTo(other.timestamp);
    }

    @Override
    public String toString() {
        return id + " " + getType() + " " + quantity + " x " + medicine.getDisplayName() + " - " + getDetails();
    }
}
