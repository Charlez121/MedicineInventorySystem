package medsys.exception;

/**
 * Thrown when a login fails or when a user tries an action
 * their role does not allow.
 */
public class UnauthorizedException extends PharmacyException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedException(String message) {
        super(message);
    }
}
