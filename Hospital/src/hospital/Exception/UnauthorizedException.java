package src.hospital.Exception;

/** Bad credentials, no session, or role not allowed to perform an operation. */
public class UnauthorizedException extends HospitalException {
    public UnauthorizedException(String message) { super(message); }
}
