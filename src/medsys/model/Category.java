package medsys.model;

/**
 * ENUM: therapeutic category of a medicine.
 */
public enum Category {

    ANALGESIC("Pain & Fever"),
    ANTIBIOTIC("Infection"),
    ANTIHYPERTENSIVE("Blood Pressure"),
    ANTIDIABETIC("Diabetes"),
    ANTIHISTAMINE("Allergy"),
    GASTROINTESTINAL("Stomach"),
    RESPIRATORY("Cough & Colds"),
    VITAMIN("Vitamins"),
    DERMATOLOGICAL("Skin"),
    OTHER("Other");

    private final String label;

    Category(String label) {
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
