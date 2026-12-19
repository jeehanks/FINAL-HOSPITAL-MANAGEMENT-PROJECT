package patterns.observer;

import model.Consultation;

/**
 * OBSERVER pattern (observer side).
 * Other modules (billing, dashboard, GUI) register to hear about consultation events
 * without ConsultationService knowing who they are.
 * Default methods do nothing, so a listener overrides only what it needs.
 */
public interface ConsultationListener {

    default void onConsultationStarted(Consultation consultation) {
    }

    default void onConsultationCompleted(Consultation consultation) {
    }
}
