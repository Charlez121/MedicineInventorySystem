package medsys.model;

/**
 * INHERITANCE: syrups, suspensions and drops. Dispensed per bottle.
 */
public class LiquidMedicine extends Medicine {

    private static final long serialVersionUID = 1L;

    private String form;      // "Syrup", "Suspension" or "Drops"
    private int volumeMl;     // contents of one bottle

    public LiquidMedicine(String id, String genericName, String brandName, String strength, Category category,
                          double unitPrice, int reorderLevel, boolean prescriptionRequired,
                          String form, int volumeMl) {
        super(id, genericName, brandName, strength, category, unitPrice, reorderLevel, prescriptionRequired);
        this.form = (form == null || form.trim().isEmpty()) ? "Syrup" : form.trim();
        setVolumeMl(volumeMl);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Bottle volume must be greater than zero.");
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public String getDosageForm() {
        return form;
    }

    @Override
    public String getUnit() {
        return "bottle";
    }

    @Override
    public String getFormDetails() {
        return "Liquid taken by mouth, " + volumeMl + " mL per bottle";
    }

    @Override
    public String getStorageInstructions() {
        return "Keep below 25 C. Do not freeze. Shake well before use.";
    }
}
