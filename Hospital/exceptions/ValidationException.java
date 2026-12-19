package exceptions;

import java.util.List;

/** The data entered by the user (or received from another module) is invalid. */
public class ValidationException extends HospitalException {
    private static final long serialVersionUID = 1L;
    private final List<String> errors;

    public ValidationException(String message) {
        super(message);
        this.errors = List.of(message);
    }

    public ValidationException(List<String> errors) {
        super(String.join("\n", errors));
        this.errors = List.copyOf(errors);
    }

    /** Every problem found, so the GUI can show all of them at once. */
    public List<String> getErrors() {
        return errors;
    }
}
