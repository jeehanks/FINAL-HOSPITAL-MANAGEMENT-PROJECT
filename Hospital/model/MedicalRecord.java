package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The medical file of ONE patient (its id is the patient id).
 * It owns its consultations: a consultation cannot exist without a record (composition).
 */
public class MedicalRecord implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String patientId;
    private final LocalDateTime createdAt;
    private final List<Consultation> consultations = new ArrayList<>();

    public MedicalRecord(String patientId) {
        this.patientId = patientId;
        this.createdAt = LocalDateTime.now();
    }

    public void addConsultation(Consultation consultation) {
        if (!consultation.getPatientId().equals(patientId)) {
            // programming error: a consultation must never go into another patient's file
            throw new IllegalArgumentException("Consultation belongs to another patient");
        }
        consultations.add(consultation);
    }

    public Optional<Consultation> findConsultation(String consultationId) {
        return consultations.stream().filter(c -> c.getId().equals(consultationId)).findFirst();
    }

    public boolean hasConsultationForAppointment(String appointmentId) {
        return consultations.stream().anyMatch(c -> c.getAppointmentId().equals(appointmentId));
    }

    /** Newest first. */
    public List<Consultation> getConsultationsNewestFirst() {
        List<Consultation> copy = new ArrayList<>(consultations);
        copy.sort(Comparator.comparing(Consultation::getStartedAt).reversed());
        return copy;
    }

    /** Every diagnosis ever made for this patient, newest first. */
    public List<DiagnosisEntry> getAllDiagnoses() {
        List<DiagnosisEntry> entries = new ArrayList<>();
        for (Consultation c : consultations) {
            for (Diagnosis d : c.getDiagnoses()) {
                entries.add(new DiagnosisEntry(c.getId(), c.getDoctorId(), d, d.getRecordedAt()));
            }
        }
        entries.sort(Comparator.comparing(DiagnosisEntry::date).reversed());
        return entries;
    }

    public List<Consultation> getConsultations() {
        return Collections.unmodifiableList(consultations);
    }

    @Override
    public String getId() {
        return patientId;
    }

    public String getPatientId() {
        return patientId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
