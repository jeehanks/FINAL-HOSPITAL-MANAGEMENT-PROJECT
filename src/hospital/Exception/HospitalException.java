package hospital.Exception;

/**
 * Root of all application-specific errors. Unchecked so business code stays
 * clean; the GUI catches it once per action.
 */
public abstract class HospitalException extends RuntimeException {
    protected HospitalException(String message) {
        super(message);
    }

    protected HospitalException(String message, Throwable cause) {
        super(message, cause);
    }
}
