package medsys.exception;

/**
 * CUSTOM CHECKED EXCEPTION: the parent of every business-rule error in the system.
 * Menus catch this one type and show its message to the user.
 */
public class PharmacyException extends Exception {

    private static final long serialVersionUID = 1L;

    public PharmacyException(String message) {
        super(message);
    }
}
