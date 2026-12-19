package service;

import exceptions.EntityNotFoundException;
import exceptions.HospitalException;
import exceptions.InvalidOperationException;
import exceptions.PersistenceException;
import exceptions.UnauthorizedException;
import exceptions.ValidationException;
import model.Consultation;
import model.Prescription;
import model.PrescriptionItem;
import model.PrescriptionStatus;
import patterns.builder.PrescriptionBuilder;
import patterns.observer.EventPublisher;
import patterns.observer.PrescriptionListener;
import repository.PrescriptionRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Business logic of prescriptions.
 * Doctors create them (Member 3). The pharmacy (Member 4) reads the pending ones and reports
 * what it dispensed or rejected, always through this service.
 */
public class PrescriptionService {

    private final PrescriptionRepository prescriptions;
    private final ConsultationService consultations;
    private final MedicationCatalog catalog;
    private final AccessPolicy policy;
    private final EventPublisher<PrescriptionListener> events = new EventPublisher<>();

    public PrescriptionService(PrescriptionRepository prescriptions, ConsultationService consultations,
                               MedicationCatalog catalog, AccessPolicy policy) {
        this.prescriptions = prescriptions;
        this.consultations = consultations;
        this.catalog = catalog;
        this.policy = policy;
    }

    public void addListener(PrescriptionListener listener) {
        events.add(listener);
    }

    public void removeListener(PrescriptionListener listener) {
        events.remove(listener);
    }

    // ------------------------------------------------------------------ doctor side

    /** Creates a prescription inside an IN_PROGRESS consultation of the acting doctor. */
    public Prescription createPrescription(Actor actor, String consultationId, List<PrescriptionItem> items)
            throws HospitalException {
        policy.ensureAllowed(actor, Permission.CREATE_PRESCRIPTION);
        Consultation consultation = consultations.getConsultation(actor, consultationId);
        if (!consultation.getDoctorId().equals(actor.userId())) {
            throw new UnauthorizedException("This consultation belongs to another doctor.");
        }
        if (!consultation.isInProgress()) {
            throw new InvalidOperationException("Prescriptions can only be created during an active consultation.");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("A prescription needs at least one medication.");
        }

        List<String> unknown = new ArrayList<>();
        for (PrescriptionItem item : items) {
            if (!catalog.isKnownMedication(item.getMedicationName())) {
                unknown.add("Unknown medication: " + item.getMedicationName());
            }
        }
        if (!unknown.isEmpty()) {
            throw new ValidationException(unknown);
        }

        PrescriptionBuilder builder = new PrescriptionBuilder()
                .forConsultation(consultation.getId(), consultation.getPatientId(), consultation.getDoctorId());
        items.forEach(builder::addItem);
        Prescription prescription = builder.build();

        prescriptions.save(prescription);
        try {
            consultations.linkPrescription(actor, consultationId, prescription.getId());
        } catch (HospitalException e) {
            // could not link: remove the prescription so no orphan remains
            throw removeAfterFailure(prescription.getId(), e);
        }
        events.publish(l -> l.onPrescriptionCreated(prescription));
        return prescription;
    }

    /** The doctor who wrote it withdraws it (only before the pharmacy started). */
    public Prescription cancel(Actor actor, String prescriptionId, String reason) throws HospitalException {
        policy.ensureAllowed(actor, Permission.CREATE_PRESCRIPTION);
        Prescription prescription = load(prescriptionId);
        if (!prescription.getDoctorId().equals(actor.userId())) {
            throw new UnauthorizedException("This prescription was written by another doctor.");
        }
        PrescriptionStatus previous = prescription.getStatus();
        prescription.cancel(reason);
        return saveAndNotify(prescription, previous);
    }

    // ------------------------------------------------------------------ pharmacy side (Member 4)

    /** Prescriptions the pharmacy can still work on (PENDING or PARTIALLY_DISPENSED), oldest first. */
    public List<Prescription> getPending(Actor actor) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_PRESCRIPTIONS);
        List<Prescription> open = new ArrayList<>();
        for (Prescription p : prescriptions.findAll()) {
            if (p.getStatus().isOpen()) {
                open.add(p);
            }
        }
        open.sort(Comparator.comparing(Prescription::getCreatedAt));
        return open;
    }

    /**
     * The pharmacy gives {@code quantity} units of one medication.
     * Fails (and changes nothing) if the quantity is more than what is still to dispense.
     * Status moves to PARTIALLY_DISPENSED or DISPENSED automatically.
     */
    public Prescription recordDispense(Actor actor, String prescriptionId, String medicationName, int quantity)
            throws HospitalException {
        policy.ensureAllowed(actor, Permission.DISPENSE_PRESCRIPTION);
        Prescription prescription = load(prescriptionId);
        PrescriptionStatus previous = prescription.getStatus();
        prescription.dispense(medicationName, quantity);
        return saveAndNotify(prescription, previous);
    }

    /** The pharmacy refuses the prescription (for example: medicine not available). A reason is required. */
    public Prescription reject(Actor actor, String prescriptionId, String reason) throws HospitalException {
        policy.ensureAllowed(actor, Permission.DISPENSE_PRESCRIPTION);
        Prescription prescription = load(prescriptionId);
        PrescriptionStatus previous = prescription.getStatus();
        prescription.reject(reason);
        return saveAndNotify(prescription, previous);
    }

    // ------------------------------------------------------------------ reading

    public Prescription getById(Actor actor, String prescriptionId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_PRESCRIPTIONS);
        return load(prescriptionId);
    }

    public List<Prescription> getAll(Actor actor) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_PRESCRIPTIONS);
        List<Prescription> all = prescriptions.findAll();
        all.sort(Comparator.comparing(Prescription::getCreatedAt).reversed());
        return all;
    }

    public List<Prescription> getByPatient(Actor actor, String patientId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_PRESCRIPTIONS);
        List<Prescription> list = new ArrayList<>(prescriptions.findByPatientId(patientId));
        list.sort(Comparator.comparing(Prescription::getCreatedAt).reversed());
        return list;
    }

    public List<Prescription> getByConsultation(Actor actor, String consultationId) throws HospitalException {
        policy.ensureAllowed(actor, Permission.VIEW_PRESCRIPTIONS);
        return prescriptions.findAll().stream()
                .filter(p -> p.getConsultationId().equals(consultationId))
                .sorted(Comparator.comparing(Prescription::getCreatedAt))
                .toList();
    }

    // ------------------------------------------------------------------ helpers

    private Prescription load(String prescriptionId) throws EntityNotFoundException {
        return prescriptions.findById(prescriptionId)
                .orElseThrow(() -> new EntityNotFoundException("Prescription", prescriptionId));
    }

    private Prescription saveAndNotify(Prescription prescription, PrescriptionStatus previous)
            throws PersistenceException {
        prescriptions.save(prescription);
        events.publish(l -> l.onPrescriptionStatusChanged(prescription, previous));
        return prescription;
    }

    private HospitalException removeAfterFailure(String prescriptionId, HospitalException original) {
        try {
            prescriptions.delete(prescriptionId);
            return original;
        } catch (PersistenceException e) {
            return new PersistenceException("The operation failed (" + original.getMessage()
                    + ") and the unfinished prescription could not be removed. Please contact the administrator.", e);
        }
    }
}
