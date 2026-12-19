package service;

import exceptions.EntityNotFoundException;
import exceptions.HospitalException;
import model.Consultation;
import model.DiagnosisEntry;
import model.MedicalRecord;
import model.Prescription;
import repository.MedicalRecordRepository;

import java.util.List;

/**
 * Read side of the medical file: history, previous diagnoses, previous prescriptions.
 * It implements MedicalHistoryProvider so Member 1's patient screen can show the history.
 */
public class MedicalRecordService implements MedicalHistoryProvider {

    private final MedicalRecordRepository records;
    private final PatientLookup patients;
    private final PrescriptionService prescriptions;
    private final AccessPolicy policy;

    public MedicalRecordService(MedicalRecordRepository records, PatientLookup patients,
                                PrescriptionService prescriptions, AccessPolicy policy) {
        this.records = records;
        this.patients = patients;
        this.prescriptions = prescriptions;
        this.policy = policy;
    }

    /** Opens the patient's medical file. A patient without visits gets an empty (unsaved) file. */
    public MedicalRecord getRecord(Actor actor, String patientId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_MEDICAL_RECORD);
        if (!patients.patientExists(patientId)) {
            throw new EntityNotFoundException("Patient", patientId);
        }
        return records.findById(patientId).orElseGet(() -> new MedicalRecord(patientId));
    }

    @Override
    public List<Consultation> getHistory(Actor actor, String patientId) throws HospitalException {
        return getRecord(actor, patientId).getConsultationsNewestFirst();
    }

    public List<DiagnosisEntry> getPreviousDiagnoses(Actor actor, String patientId) throws HospitalException {
        return getRecord(actor, patientId).getAllDiagnoses();
    }

    public List<Prescription> getPreviousPrescriptions(Actor actor, String patientId) throws HospitalException {
        getRecord(actor, patientId); // checks permission and that the patient exists
        return prescriptions.getByPatient(actor, patientId);
    }

    public String patientName(String patientId) throws EntityNotFoundException {
        String name = patients.patientName(patientId);
        if (name == null) {
            throw new EntityNotFoundException("Patient", patientId);
        }
        return name;
    }
}
