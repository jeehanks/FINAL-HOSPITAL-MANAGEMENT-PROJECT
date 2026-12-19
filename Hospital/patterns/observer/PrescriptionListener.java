package patterns.observer;

import model.Prescription;
import model.PrescriptionStatus;

/**
 * OBSERVER pattern (observer side) for prescriptions.
 * The pharmacy screen uses it to show a new prescription as soon as a doctor creates it.
 * Kept separate from ConsultationListener on purpose (Interface Segregation).
 */
public interface PrescriptionListener {

    default void onPrescriptionCreated(Prescription prescription) {
    }

    default void onPrescriptionStatusChanged(Prescription prescription, PrescriptionStatus previousStatus) {
    }
}
