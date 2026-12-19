package repository;

import model.MedicalRecord;

import java.util.Optional;

/** Storage of patient medical files. The record id is the patient id. */
public interface MedicalRecordRepository extends Repository<MedicalRecord> {

    /** Finds the record that contains the given consultation. */
    Optional<MedicalRecord> findByConsultationId(String consultationId);
}
