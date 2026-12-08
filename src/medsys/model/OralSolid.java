package medsys.model;

/**
 * INHERITANCE: tablets and capsules. Counted and dispensed per piece.
 */
public class OralSolid extends Medicine {

    private static final long serialVersionUID = 1L;

    private String form;   // "Tablet" or "Capsule"

    public OralSolid(String id, String genericName, String brandName, String strength, Category category,
                     double unitPrice, int reorderLevel, boolean prescriptionRequired, String form) {
        super(id, genericName, brandName, strength, category, unitPrice, reorderLevel, prescriptionRequired);
        setForm(form);
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = "capsule".equalsIgnoreCase(form == null ? "" : form.trim()) ? "Capsule" : "Tablet";
    }

    @Override
    public String getDosageForm() {
        return form;
    }

    @Override
    public String getUnit() {
        return form.toLowerCase();
    }

    @Override
    public String getFormDetails() {
        return "Taken by mouth, counted per " + form.toLowerCase();
    }

    @Override
    public String getStorageInstructions() {
        return "Keep below 30 C in a dry place. Keep it in its original pack.";
    }
}
