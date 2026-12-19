package exceptions;

/** A patient, doctor, appointment, consultation, prescription... does not exist. */
public class EntityNotFoundException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public EntityNotFoundException(String entityName, String id) {
        super(entityName + " not found: " + id);
    }
}
