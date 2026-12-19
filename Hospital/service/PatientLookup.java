package service;

/**
 * WHAT MEMBER 3 NEEDS FROM MEMBER 1.
 * Member 1's PatientService should "implements PatientLookup".
 * We depend on this small interface, not on the whole Patient class.
 */
public interface PatientLookup {

    boolean patientExists(String patientId);

    /** Full name of the patient, or null if the patient does not exist. */
    String patientName(String patientId);
}
