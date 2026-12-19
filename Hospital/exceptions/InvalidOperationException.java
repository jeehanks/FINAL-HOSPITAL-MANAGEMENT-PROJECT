package exceptions;

/** The operation is not allowed in the current state (business rule violated). */
public class InvalidOperationException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public InvalidOperationException(String message) {
        super(message);
    }
}
