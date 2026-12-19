package model;

import exceptions.InvalidOperationException;
import exceptions.ValidationException;
import utils.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A prescription written by a doctor during a consultation.
 * Create it with patterns.builder.PrescriptionBuilder.
 * The pharmacy (Member 4) works on it only through PrescriptionService.
 */
public class Prescription implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String patientId;
    private final String doctorId;
    private final String consultationId;
    private final LocalDateTime createdAt;
    private final List<PrescriptionItem> items;
    private PrescriptionStatus status = PrescriptionStatus.PENDING;
    private String statusReason = "";
    private LocalDateTime updatedAt;

    public Prescription(String id, String patientId, String doctorId, String consultationId,
                        List<PrescriptionItem> items) throws ValidationException {
        List<String> errors = new ArrayList<>();
        if (items == null || items.isEmpty()) {
            errors.add("A prescription needs at least one medication.");
        } else {
            Set<String> names = new HashSet<>();
            for (PrescriptionItem item : items) {
                if (!names.add(item.getMedicationName().toLowerCase())) {
                    errors.add("Medication listed twice: " + item.getMedicationName());
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.consultationId = consultationId;
        this.items = new ArrayList<>(items);
        this.createdAt = LocalDateTime.now();
        this.updatedAt = createdAt;
    }

    /** Pharmacy gives some units of one medication. Status is updated automatically. */
    public void dispense(String medicationName, int units) throws InvalidOperationException {
        if (!status.isOpen()) {
            throw new InvalidOperationException("Prescription " + id + " is " + status + " and cannot be dispensed.");
        }
        PrescriptionItem item = findItem(medicationName).orElseThrow(() ->
                new InvalidOperationException("Medication '" + medicationName + "' is not in prescription " + id + "."));
        item.dispense(units);
        boolean allDone = items.stream().allMatch(PrescriptionItem::isFullyDispensed);
        changeStatus(allDone ? PrescriptionStatus.DISPENSED : PrescriptionStatus.PARTIALLY_DISPENSED, "");
    }

    /** Pharmacy refuses the whole prescription (only if nothing was dispensed yet). */
    public void reject(String reason) throws InvalidOperationException, ValidationException {
        if (Validator.isBlank(reason)) {
            throw new ValidationException("A reason is required to reject a prescription.");
        }
        changeStatus(PrescriptionStatus.REJECTED, reason.trim());
    }

    /** The doctor withdraws the prescription (only if nothing was dispensed yet). */
    public void cancel(String reason) throws InvalidOperationException, ValidationException {
        if (Validator.isBlank(reason)) {
            throw new ValidationException("A reason is required to cancel a prescription.");
        }
        changeStatus(PrescriptionStatus.CANCELLED, reason.trim());
    }

    private void changeStatus(PrescriptionStatus next, String reason) throws InvalidOperationException {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException("Prescription " + id + " cannot change from " + status + " to " + next + ".");
        }
        this.status = next;
        if (!reason.isEmpty()) {
            this.statusReason = reason;
        }
        this.updatedAt = LocalDateTime.now();
    }

    public Optional<PrescriptionItem> findItem(String medicationName) {
        return items.stream()
                .filter(i -> i.getMedicationName().equalsIgnoreCase(Validator.clean(medicationName)))
                .findFirst();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public String getStatusReason() {
        return statusReason;
    }

    public List<PrescriptionItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public String toString() {
        return id + " (" + status + ", " + items.size() + " item(s))";
    }
}
