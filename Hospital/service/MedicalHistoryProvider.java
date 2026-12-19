package service;

import exceptions.HospitalException;
import model.Consultation;

import java.util.List;

/**
 * WHAT MEMBER 1 NEEDS FROM MEMBER 3.
 * The patient screen shows the patient's medical history through this small interface.
 * MedicalRecordService implements it. Member 1 never depends on our repositories.
 * (This also avoids a circular dependency between Member 1 and Member 3.)
 */
public interface MedicalHistoryProvider {

    /** All consultations of the patient, newest first. */
    List<Consultation> getHistory(Actor actor, String patientId) throws HospitalException;
}
