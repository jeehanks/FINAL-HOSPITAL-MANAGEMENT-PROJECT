package service;

import exceptions.EntityNotFoundException;
import exceptions.ExternalServiceException;
import exceptions.HospitalException;
import exceptions.InvalidOperationException;
import exceptions.PersistenceException;
import exceptions.UnauthorizedException;
import exceptions.ValidationException;
import model.Consultation;
import model.Diagnosis;
import model.MedicalRecord;
import model.TestRequest;
import model.Vitals;
import patterns.adapter.TestOrder;
import patterns.adapter.TestProvider;
import patterns.observer.ConsultationListener;
import patterns.observer.EventPublisher;
import repository.MedicalRecordRepository;
import utils.IdGenerator;
import utils.Validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Business logic of a consultation: start it, record the medical data, complete it.
 *
 * All other things it needs (patients, doctors, appointments, laboratory) are reached
 * through small interfaces, so this class does not know Member 1, 2 or 4's code.
 */
public class ConsultationService implements ConsultationQuery {
    private static final Logger LOG = Logger.getLogger(ConsultationService.class.getName());

    /** One change made to a consultation. Lets every edit share the same safe workflow. */
    @FunctionalInterface
    private interface Edit {
        void apply(Consultation consultation) throws HospitalException;
    }

    private final MedicalRecordRepository records;
    private final PatientLookup patients;
    private final DoctorLookup doctors;
    private final AppointmentGateway appointments;
    private final TestProvider laboratory;
    private final AccessPolicy policy;
    private final EventPublisher<ConsultationListener> events = new EventPublisher<>();

    public ConsultationService(MedicalRecordRepository records, PatientLookup patients, DoctorLookup doctors,
                               AppointmentGateway appointments, TestProvider laboratory, AccessPolicy policy) {
        this.records = records;
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
        this.laboratory = laboratory;
        this.policy = policy;
    }

    // ------------------------------------------------------------------ observers

    public void addListener(ConsultationListener listener) {
        events.add(listener);
    }

    public void removeListener(ConsultationListener listener) {
        events.remove(listener);
    }

    // ------------------------------------------------------------------ start / complete

    /** Doctor opens the consultation of a CHECKED_IN appointment. */
    public Consultation startConsultation(Actor actor, String appointmentId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.START_CONSULTATION);
        if (Validator.isBlank(appointmentId)) {
            throw new ValidationException("Choose an appointment first.");
        }
        AppointmentInfo appointment = appointments.findAppointment(appointmentId.trim())
                .orElseThrow(() -> new EntityNotFoundException("Appointment", appointmentId));
        if (!appointment.isCheckedIn()) {
            throw new InvalidOperationException("The appointment must be CHECKED_IN to start (current status: "
                    + appointment.status() + ").");
        }
        if (!appointment.doctorId().equals(actor.userId())) {
            throw new UnauthorizedException("This appointment belongs to another doctor.");
        }
        if (!doctors.isActiveDoctor(appointment.doctorId())) {
            throw new InvalidOperationException("The doctor is not active.");
        }
        String patientId = appointment.patientId();
        if (!patients.patientExists(patientId)) {
            throw new EntityNotFoundException("Patient", patientId);
        }

        MedicalRecord before = records.findById(patientId).orElse(null); // copy used for rollback
        MedicalRecord record = records.findById(patientId).orElseGet(() -> new MedicalRecord(patientId));
        if (record.hasConsultationForAppointment(appointment.id())) {
            throw new InvalidOperationException("A consultation already exists for this appointment.");
        }
        Consultation consultation = new Consultation(IdGenerator.next("CON"), appointment.id(),
                patientId, appointment.doctorId());
        record.addConsultation(consultation);
        records.save(record);

        try {
            appointments.markInProgress(appointment.id());
        } catch (HospitalException e) {
            // The appointment module refused: undo our save so both modules stay consistent.
            throw failWithRestore(patientId, before, e);
        }
        events.publish(l -> l.onConsultationStarted(consultation));
        return consultation;
    }

    /** Doctor finishes the visit. Needs at least one diagnosis. */
    public Consultation completeConsultation(Actor actor, String consultationId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.EDIT_CONSULTATION);
        MedicalRecord record = findRecordOf(consultationId);
        MedicalRecord before = findRecordOf(consultationId); // second copy for rollback
        Consultation consultation = findIn(record, consultationId);
        requireOwner(actor, consultation);

        consultation.complete(); // throws if no diagnosis or already completed
        records.save(record);
        try {
            appointments.markCompleted(consultation.getAppointmentId());
        } catch (HospitalException e) {
            throw failWithRestore(consultation.getPatientId(), before, e);
        }
        events.publish(l -> l.onConsultationCompleted(consultation));
        return consultation;
    }

    // ------------------------------------------------------------------ recording medical data

    public Consultation recordSymptoms(Actor actor, String consultationId, String symptoms) throws HospitalException {
        return update(actor, consultationId, c -> c.setSymptoms(symptoms));
    }

    public Consultation recordVitals(Actor actor, String consultationId, Vitals vitals) throws HospitalException {
        return update(actor, consultationId, c -> c.setVitals(vitals));
    }

    public Consultation addDiagnosis(Actor actor, String consultationId, Diagnosis diagnosis) throws HospitalException {
        return update(actor, consultationId, c -> c.addDiagnosis(diagnosis));
    }

    public Consultation recordNotes(Actor actor, String consultationId, String notes) throws HospitalException {
        return update(actor, consultationId, c -> c.setNotes(notes));
    }

    /**
     * Requests a medical test. If the laboratory system is offline the request is still saved
     * (status QUEUED) so the doctor does not lose work.
     */
    public Consultation requestTest(Actor actor, String consultationId, String testName) throws HospitalException {
        return update(actor, consultationId, c -> {
            TestRequest request = new TestRequest(testName);
            try {
                String reference = laboratory.submit(
                        new TestOrder(c.getPatientId(), request.getTestName(), c.getDoctorId()));
                request.markSent(reference);
            } catch (ExternalServiceException e) {
                LOG.log(Level.WARNING, "Laboratory unavailable, test saved as QUEUED", e);
            }
            c.addTestRequest(request);
        });
    }

    /** Called by PrescriptionService after it saved a prescription. */
    public Consultation linkPrescription(Actor actor, String consultationId, String prescriptionId)
            throws HospitalException {
        return update(actor, consultationId, c -> c.linkPrescription(prescriptionId));
    }

    // ------------------------------------------------------------------ reading

    public Consultation getConsultation(Actor actor, String consultationId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_MEDICAL_RECORD);
        return findIn(findRecordOf(consultationId), consultationId);
    }

    /** Checked-in patients waiting for this doctor (used by the "Start consultation" list). */
    public List<AppointmentInfo> getWaitingAppointments(Actor actor) throws HospitalException {
        policy.ensureAllowed(actor, Permission.START_CONSULTATION);
        return appointments.findCheckedInForDoctor(actor.userId());
    }

    /** Consultations of this doctor that are still open (to continue after a restart). */
    public List<Consultation> findInProgress(Actor actor) throws HospitalException {
        policy.ensureAllowed(actor, Permission.EDIT_CONSULTATION);
        List<Consultation> open = new ArrayList<>();
        for (MedicalRecord record : records.findAll()) {
            for (Consultation c : record.getConsultations()) {
                if (c.isInProgress() && c.getDoctorId().equals(actor.userId())) {
                    open.add(c);
                }
            }
        }
        open.sort(Comparator.comparing(Consultation::getStartedAt));
        return open;
    }

    public String patientName(String patientId) throws EntityNotFoundException {
        String name = patients.patientName(patientId);
        if (name == null) {
            throw new EntityNotFoundException("Patient", patientId);
        }
        return name;
    }

    @Override
    public Optional<Consultation> findCompletedByAppointment(String appointmentId) {
        return records.findAll().stream()
                .flatMap(r -> r.getConsultations().stream())
                .filter(c -> c.getAppointmentId().equals(appointmentId) && !c.isInProgress())
                .findFirst();
    }

    @Override
    public List<Consultation> findCompletedForPatient(String patientId) {
        return records.findById(patientId)
                .map(r -> r.getConsultationsNewestFirst().stream().filter(c -> !c.isInProgress()).toList())
                .orElse(List.of());
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Common workflow of every edit: check permission, load a COPY, check owner, apply, save.
     * If apply() throws, nothing was saved, so stored data is never half-changed.
     */
    private Consultation update(Actor actor, String consultationId, Edit edit) throws HospitalException {
        policy.ensureAllowed(actor, Permission.EDIT_CONSULTATION);
        MedicalRecord record = findRecordOf(consultationId);
        Consultation consultation = findIn(record, consultationId);
        requireOwner(actor, consultation);
        edit.apply(consultation);
        records.save(record);
        return consultation;
    }

    private MedicalRecord findRecordOf(String consultationId) throws EntityNotFoundException {
        return records.findByConsultationId(consultationId)
                .orElseThrow(() -> new EntityNotFoundException("Consultation", consultationId));
    }

    private Consultation findIn(MedicalRecord record, String consultationId) throws EntityNotFoundException {
        return record.findConsultation(consultationId)
                .orElseThrow(() -> new EntityNotFoundException("Consultation", consultationId));
    }

    private void requireOwner(Actor actor, Consultation consultation) throws UnauthorizedException {
        if (!consultation.getDoctorId().equals(actor.userId())) {
            throw new UnauthorizedException("This consultation belongs to another doctor.");
        }
    }

    private void restore(String patientId, MedicalRecord before) throws PersistenceException {
        if (before == null) {
            records.delete(patientId);
        } else {
            records.save(before);
        }
    }

    /** Puts the saved data back. Returns the exception to throw to the caller. */
    private HospitalException failWithRestore(String patientId, MedicalRecord before, HospitalException original) {
        try {
            restore(patientId, before);
            return original;
        } catch (PersistenceException restoreError) {
            return new PersistenceException("The operation failed (" + original.getMessage()
                    + ") and the previous data could not be restored. Please contact the administrator.",
                    restoreError);
        }
    }
}
