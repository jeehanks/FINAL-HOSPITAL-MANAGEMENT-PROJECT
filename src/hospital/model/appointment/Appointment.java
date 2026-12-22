package hospital.model.appointment;
import hospital.model.appointment.*;
import hospital.model.person.Doctor;
import hospital.model.person.Patient;

// Owner: M2
public class Appointment implements java.io.Serializable {
    private int id;
    private int timeSlot;
    private AppointmentStatus status = AppointmentStatus.BOOKED;
    private Doctor doctor;
    private Patient patient;

    public Appointment(int id , int timeSlot , Doctor doctor, Patient patient){
        this.id=id;
        this.timeSlot=timeSlot;
        this.doctor=doctor;
        this.patient=patient;
    }
    //--------------------------methods--------------------------------//
    //-------------------------getters---------------------------------//
    public int getTimeSlot(){
        return this.timeSlot;
    }

    public Doctor getDoctor(){
        return this.doctor;
    }

    public Patient getPatient(){
         return this.patient;
    }

    public AppointmentStatus getStatus(){
        return this.status;
    }

    public void setTimeSlot(int timeSlot){
        this.timeSlot = timeSlot;
    }

    // Only allows moves that make sense, e.g. a cancelled appointment stays cancelled.
    public boolean convertTo(AppointmentStatus next){
        boolean allowed = switch (status) {
            case BOOKED -> next == AppointmentStatus.CHECKED_IN || next == AppointmentStatus.CANCELLED
                    || next == AppointmentStatus.NO_SHOW;
            case CHECKED_IN -> next == AppointmentStatus.IN_PROGRESS || next == AppointmentStatus.CANCELLED
                    || next == AppointmentStatus.NO_SHOW;
            case IN_PROGRESS -> next == AppointmentStatus.COMPLETED;
            default -> false;
        };
        if (allowed) status = next;
        return allowed;
    }
}
