package medsys.model;

/**
 * INHERITANCE: ointments, creams and gels. Dispensed per tube.
 */
public class TopicalMedicine extends Medicine {

    private static final long serialVersionUID = 1L;

    private String form;        // "Ointment", "Cream" or "Gel"
    private int netWeightGrams; // contents of one tube

    public TopicalMedicine(String id, String genericName, String brandName, String strength, Category category,
                           double unitPrice, int reorderLevel, boolean prescriptionRequired,
                           String form, int netWeightGrams) {
        super(id, genericName, brandName, strength, category, unitPrice, reorderLevel, prescriptionRequired);
        this.form = (form == null || form.trim().isEmpty()) ? "Ointment" : form.trim();
        setNetWeightGrams(netWeightGrams);
    }

    public int getNetWeightGrams() {
        return netWeightGrams;
    }

    public void setNetWeightGrams(int netWeightGrams) {
        if (netWeightGrams <= 0) {
            throw new IllegalArgumentException("Net weight must be greater than zero.");
        }
        this.netWeightGrams = netWeightGrams;
    }

    @Override
    public String getDosageForm() {
        return form;
    }

    @Override
    public String getUnit() {
        return "tube";
    }

    @Override
    public String getFormDetails() {
        return "For the skin only, " + netWeightGrams + " g per tube";
    }

    @Override
    public String getStorageInstructions() {
        return "Keep below 30 C. Close the cap tightly. For the skin only, do not swallow.";
    }
}
