package exceptions;

/** A data file could not be read or written. Data in memory stays unchanged. */
public class PersistenceException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    public PersistenceException(String message) {
        super(message);
    }
}
