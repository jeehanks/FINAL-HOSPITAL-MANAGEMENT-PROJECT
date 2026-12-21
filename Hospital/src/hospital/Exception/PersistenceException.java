package src.hospital.Exception;

/** File missing/corrupt/unwritable. */
public class PersistenceException extends HospitalException {
    public PersistenceException(String message, Throwable cause) { super(message, cause); }
}
