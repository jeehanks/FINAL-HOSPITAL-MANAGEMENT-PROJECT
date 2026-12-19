package repository;

import model.Prescription;
import model.PrescriptionStatus;

import java.util.List;

/** Storage of prescriptions. */
public interface PrescriptionRepository extends Repository<Prescription> {

    List<Prescription> findByPatientId(String patientId);

    List<Prescription> findByStatus(PrescriptionStatus status);
}
