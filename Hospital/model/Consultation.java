package model;

import exceptions.InvalidOperationException;
import exceptions.ValidationException;
import utils.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * One visit of a patient to a doctor. It always knows its patient, doctor and appointment.
 * Rules (like "no changes after completion") live here, so no screen can break them.
 */
public class Consultation implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private ConsultationStatus status;

    private String symptoms = "";
    private String notes = "";
    private Vitals vitals;
    private final List<Diagnosis> diagnoses = new ArrayList<>();
    private final List<TestRequest> testRequests = new ArrayList<>();
    private final List<String> prescriptionIds = new ArrayList<>();

    public Consultation(String id, String appointmentId, String patientId, String doctorId) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.startedAt = LocalDateTime.now();
        this.status = ConsultationStatus.IN_PROGRESS;
    }

    // ----- editing (only while IN_PROGRESS) -----

    public void setSymptoms(String symptoms) throws InvalidOperationException, ValidationException {
        ensureEditable();
        if (Validator.isBlank(symptoms)) {
            throw new ValidationException("Symptoms are required.");
        }
        if (symptoms.trim().length() > 1000) {
            throw new ValidationException("Symptoms must be at most 1000 characters.");
        }
        this.symptoms = symptoms.trim();
    }

    public void setNotes(String notes) throws InvalidOperationException, ValidationException {
        ensureEditable();
        if (notes != null && notes.trim().length() > 2000) {
            throw new ValidationException("Notes must be at most 2000 characters.");
        }
        this.notes = Validator.clean(notes);
    }

    public void setVitals(Vitals vitals) throws InvalidOperationException {
        ensureEditable();
        if (vitals == null) {
            throw new IllegalArgumentException("vitals must not be null");
        }
        this.vitals = vitals;
    }

    public void addDiagnosis(Diagnosis diagnosis) throws InvalidOperationException {
        ensureEditable();
        diagnoses.add(diagnosis);
    }

    public void addTestRequest(TestRequest request) throws InvalidOperationException {
        ensureEditable();
        testRequests.add(request);
    }

    public void linkPrescription(String prescriptionId) throws InvalidOperationException {
        ensureEditable();
        if (!prescriptionIds.contains(prescriptionId)) {
            prescriptionIds.add(prescriptionId);
        }
    }

    /** A consultation can be completed only once and only after at least one diagnosis. */
    public void complete() throws InvalidOperationException {
        ensureEditable();
        if (diagnoses.isEmpty()) {
            throw new InvalidOperationException("Add at least one diagnosis before completing the consultation.");
        }
        this.status = ConsultationStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    private void ensureEditable() throws InvalidOperationException {
        if (status != ConsultationStatus.IN_PROGRESS) {
            throw new InvalidOperationException("This consultation is already completed and cannot be changed.");
        }
    }

    // ----- reading -----

    public Optional<TestRequest> findTestRequest(String testId) {
        return testRequests.stream().filter(t -> t.getId().equals(testId)).findFirst();
    }

    public boolean isInProgress() {
        return status == ConsultationStatus.IN_PROGRESS;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public ConsultationStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getNotes() {
        return notes;
    }

    public Optional<Vitals> getVitals() {
        return Optional.ofNullable(vitals);
    }

    public List<Diagnosis> getDiagnoses() {
        return Collections.unmodifiableList(diagnoses);
    }

    public List<TestRequest> getTestRequests() {
        return Collections.unmodifiableList(testRequests);
    }

    public List<String> getPrescriptionIds() {
        return Collections.unmodifiableList(prescriptionIds);
    }

    @Override
    public String toString() {
        return id + " (patient " + patientId + ", " + status + ")";
    }
}
