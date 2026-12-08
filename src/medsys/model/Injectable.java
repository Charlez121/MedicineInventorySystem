package medsys.model;

/**
 * INHERITANCE: injections, dispensed per vial.
 *
 * METHOD OVERRIDING: injectables are ALWAYS prescription-only, so this class
 * overrides requiresPrescription() to return true no matter what.
 */
public class Injectable extends Medicine {

    private static final long serialVersionUID = 1L;

    private boolean refrigerated;   // needs cold-chain storage (2-8 C)

    public Injectable(String id, String genericName, String brandName, String strength, Category category,
                      double unitPrice, int reorderLevel, boolean refrigerated) {
        super(id, genericName, brandName, strength, category, unitPrice, reorderLevel, true);
        this.refrigerated = refrigerated;
    }

    public boolean isRefrigerated() {
        return refrigerated;
    }

    public void setRefrigerated(boolean refrigerated) {
        this.refrigerated = refrigerated;
    }

    @Override
    public boolean requiresPrescription() {
        return true;
    }

    @Override
    public boolean isPrescriptionFixed() {
        return true;
    }

    @Override
    public String getDosageForm() {
        return "Injection";
    }

    @Override
    public String getUnit() {
        return "vial";
    }

    @Override
    public String getFormDetails() {
        return "Given by injection, counted per vial" + (refrigerated ? " (keep in the fridge)" : "");
    }

    @Override
    public String getStorageInstructions() {
        return refrigerated
                ? "Keep in the fridge (2-8 C). Do not freeze. Keep away from light."
                : "Keep below 25 C. Keep away from light.";
    }
}
