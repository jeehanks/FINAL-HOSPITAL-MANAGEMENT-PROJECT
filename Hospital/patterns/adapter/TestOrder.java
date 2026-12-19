package patterns.adapter;

/** What our system wants to ask from a laboratory. */
public record TestOrder(String patientId, String testName, String requestedByDoctorId) {
}
