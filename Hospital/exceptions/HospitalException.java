package exceptions;

/**
 * Base class of every business/technical error in the Smart Hospital system.
 * It is a CHECKED exception on purpose: callers (services, GUI) are forced to
 * decide how to show the problem to the user.
 *
 * SHARED PACKAGE: if another member already created this class, keep one copy.
 */
public class HospitalException extends Exception {
    private static final long serialVersionUID = 1L;

    public HospitalException(String message) {
        super(message);
    }

    public HospitalException(String message, Throwable cause) {
        super(message, cause);
    }
}
