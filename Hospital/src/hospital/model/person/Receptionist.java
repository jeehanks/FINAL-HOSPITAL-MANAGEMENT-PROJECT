
package hospital.model.person;

import hospital.model.appointment.Appointment;
import hospital.model.queue.*;
import hospital.service.QueueManagement;

// Owner: M2
public class Receptionist extends Staff {
    public Receptionist(StaffData d) {
        super(d);
    }

    @Override
    public Role getRole() {
        return Role.RECEPTIONIST;
    }

    // the queue changes the status to CHECKED_IN and gives the patient a token
    public QueueEntry checkInPatient(Appointment appointment, QueueManagement queue) {
        return queue.checkIn(appointment, Priority.NORMAL);
    }
}
