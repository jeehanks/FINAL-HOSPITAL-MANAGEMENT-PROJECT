package service;

import exceptions.HospitalException;

import java.util.List;
import java.util.Optional;

/**
 * WHAT MEMBER 3 NEEDS FROM MEMBER 2 (appointments).
 * Member 2's AppointmentService should "implements AppointmentGateway".
 * Member 2 stays the only owner of appointment status rules: we ask, we never change status ourselves.
 */
public interface AppointmentGateway {

    Optional<AppointmentInfo> findAppointment(String appointmentId);

    /** Checked-in appointments of this doctor that are waiting to be seen (queue order). */
    List<AppointmentInfo> findCheckedInForDoctor(String doctorId);

    /** CHECKED_IN -> IN_PROGRESS. Must throw if the transition is not allowed. */
    void markInProgress(String appointmentId) throws HospitalException;

    /** IN_PROGRESS -> COMPLETED. Must throw if the transition is not allowed. */
    void markCompleted(String appointmentId) throws HospitalException;
}
