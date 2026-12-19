package repository;

import exceptions.PersistenceException;
import model.MedicalRecord;

import java.nio.file.Path;
import java.util.Optional;

/** File-based implementation (data/medical_records.dat). */
public class FileMedicalRecordRepository extends FileRepository<MedicalRecord> implements MedicalRecordRepository {

    public FileMedicalRecordRepository(Path file) throws PersistenceException {
        super(file);
    }

    @Override
    public Optional<MedicalRecord> findByConsultationId(String consultationId) {
        return findAll().stream()
                .filter(record -> record.findConsultation(consultationId).isPresent())
                .findFirst();
    }
}
