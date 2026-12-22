package hospital.model.appointment;

// Owner: M2
public enum AppointmentStatus {
    BOOKED, CHECKED_IN, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW;

    // the rules: from the current status, which status can come next?
    public boolean canMoveTo(AppointmentStatus next) {
        switch (this) {
            case BOOKED:
                return next == CHECKED_IN || next == CANCELLED || next == NO_SHOW;
            case CHECKED_IN:
                return next == IN_PROGRESS || next == NO_SHOW;
            case IN_PROGRESS:
                return next == COMPLETED;
            default:
                return false; // COMPLETED, CANCELLED and NO_SHOW are final
        }
    }
}
