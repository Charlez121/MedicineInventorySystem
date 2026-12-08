package medsys.exception;

/**
 * Thrown when an ID (medicine, patient, user...) does not exist.
 */
public class RecordNotFoundException extends PharmacyException {

    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String recordType, String id) {
        super("No " + recordType.toLowerCase() + " was found with the number '" + id + "'.");
    }
}
