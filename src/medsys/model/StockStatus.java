package medsys.model;

/**
 * ENUM: stock level of a medicine compared with its reorder level.
 */
public enum StockStatus {

    IN_STOCK("In Stock"),
    LOW_STOCK("LOW STOCK"),
    OUT_OF_STOCK("OUT OF STOCK");

    private final String label;

    StockStatus(String label) {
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
