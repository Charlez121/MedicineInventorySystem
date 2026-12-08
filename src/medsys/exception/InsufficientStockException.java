package medsys.exception;

/**
 * Thrown when more units are requested than the usable (non-expired) stock.
 */
public class InsufficientStockException extends PharmacyException {

    private static final long serialVersionUID = 1L;

    private final int requested;
    private final int available;

    public InsufficientStockException(String medicineName, int requested, int available, String unit) {
        super("Not enough " + medicineName + ". You asked for " + requested + " " + unit
                + "(s) but only " + available + " can be given (expired ones do not count).");
        this.requested = requested;
        this.available = available;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}
