package medsys.exception;

/**
 * Thrown when a prescription-only (Rx) medicine is dispensed without
 * the name of the prescribing physician.
 */
public class PrescriptionRequiredException extends PharmacyException {

    private static final long serialVersionUID = 1L;

    public PrescriptionRequiredException(String medicineName) {
        super(medicineName + " needs a doctor's prescription. "
                + "Please type the doctor's name before giving it.");
    }
}
