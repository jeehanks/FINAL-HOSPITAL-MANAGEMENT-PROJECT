package hospital.service;
import hospital.model.person.Doctor;
import hospital.model.person.Patient;
import hospital.model.appointment.*;
import hospital.Exception.ValidationException;


// Owner: M2
public class AppointmentManagement {
    private static int id = 0;
    private int timeSlot;
    //private AppointmentStatus status;
    private ScheduleBook schedule;

    public AppointmentManagement(){
       //this.schedule = new ScheduleBook();


        
    }
    public boolean checkSlot(int index){
        if (ScheduleBook.isSlotFree(index))
            return true;
        return false;
    }
    public boolean reschedule(Appointment appoint) {
        int[] freeSlots = ScheduleBook.getFreeSlots();
        if (freeSlots.length == 0 || appoint == null || appoint.getStatus() != AppointmentStatus.BOOKED
                || !ScheduleBook.remove(appoint)) {
            return false;
        }
        appoint.setTimeSlot(freeSlots[0]);
        return ScheduleBook.addAppointmentAt(freeSlots[0], appoint);
    }

    // Books the requested slot, or the first free one if it is taken.
    public Appointment book(int timeSlot, Doctor doctor, Patient patient) {
        if (doctor == null || patient == null) {
            throw new ValidationException("Doctor and patient are required.");
        }
        if (!checkSlot(timeSlot)) {
            int[] freeSlots = ScheduleBook.getFreeSlots();
            if (freeSlots.length == 0) {
                throw new ValidationException("No free slots are left.");
            }
            timeSlot = freeSlots[0];
        }
        Appointment appoint = new Appointment(++id, timeSlot, doctor, patient);
        ScheduleBook.addAppointmentAt(timeSlot, appoint);
        return appoint;
    }

    public boolean cancel(Appointment appoint) {
        if (appoint == null || !appoint.convertTo(AppointmentStatus.CANCELLED)) {
            return false;
        }
        ScheduleBook.remove(appoint);
        return true;
    }
}
