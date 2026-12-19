package exceptions;

/** The logged-in user is not allowed to do this operation. */
public class UnauthorizedException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public UnauthorizedException(String message) {
        super(message);
    }
}
