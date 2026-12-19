package model;

/**
 * Life of a prescription. Member 4 (pharmacy) changes it only through PrescriptionService.
 *
 * PENDING --> PARTIALLY_DISPENSED --> DISPENSED
 * PENDING --> DISPENSED | REJECTED | CANCELLED
 */
public enum PrescriptionStatus {
    PENDING,
    PARTIALLY_DISPENSED,
    DISPENSED,
    REJECTED,
    CANCELLED;

    /** Allowed next states. Staying in PARTIALLY_DISPENSED is allowed (another partial dispense). */
    public boolean canTransitionTo(PrescriptionStatus next) {
        return switch (this) {
            case PENDING -> next != PENDING;
            case PARTIALLY_DISPENSED -> next == PARTIALLY_DISPENSED || next == DISPENSED;
            case DISPENSED, REJECTED, CANCELLED -> false;
        };
    }

    /** Open = the pharmacy can still work on it. */
    public boolean isOpen() {
        return this == PENDING || this == PARTIALLY_DISPENSED;
    }
}
