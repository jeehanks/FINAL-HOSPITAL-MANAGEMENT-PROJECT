package service;

import model.Consultation;

import java.util.List;
import java.util.Optional;

/**
 * WHAT MEMBER 4 NEEDS FROM MEMBER 3 (billing).
 * Read-only access to COMPLETED consultations, to create invoices.
 * It is a system-to-system call, so it needs no logged-in user.
 */
public interface ConsultationQuery {

    Optional<Consultation> findCompletedByAppointment(String appointmentId);

    List<Consultation> findCompletedForPatient(String patientId);
}
