package medsys.model;

/**
 * ENUM: expiry condition of a stock batch.
 */
public enum ExpiryStatus {

    GOOD("Good"),
    NEAR_EXPIRY("NEAR EXPIRY"),
    EXPIRED("EXPIRED");

    private final String label;

    ExpiryStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
