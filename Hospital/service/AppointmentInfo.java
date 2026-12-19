package service;

/**
 * Small read-only view of an appointment, owned by Member 2.
 * status is the name of Member 2's AppointmentStatus constant (BOOKED, CHECKED_IN, ...).
 */
public record AppointmentInfo(String id, String patientId, String doctorId, String status) {

    public boolean isCheckedIn() {
        return "CHECKED_IN".equals(status);
    }
}
