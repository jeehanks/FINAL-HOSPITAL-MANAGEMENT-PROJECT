package repository;

import exceptions.PersistenceException;
import model.Prescription;
import model.PrescriptionStatus;

import java.nio.file.Path;
import java.util.List;

/** File-based implementation (data/prescriptions.dat). */
public class FilePrescriptionRepository extends FileRepository<Prescription> implements PrescriptionRepository {

    public FilePrescriptionRepository(Path file) throws PersistenceException {
        super(file);
    }

    @Override
    public List<Prescription> findByPatientId(String patientId) {
        return findAll().stream().filter(p -> p.getPatientId().equals(patientId)).toList();
    }

    @Override
    public List<Prescription> findByStatus(PrescriptionStatus status) {
        return findAll().stream().filter(p -> p.getStatus() == status).toList();
    }
}
