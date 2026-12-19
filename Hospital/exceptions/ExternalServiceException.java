package exceptions;

/** An outside system (for example the laboratory system) failed or is offline. */
public class ExternalServiceException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ExternalServiceException(String message) {
        super(message);
    }
}
