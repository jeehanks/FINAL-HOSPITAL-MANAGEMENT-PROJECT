package hospital.model.appointment;
import hospital.model.appointment.*;
import hospital.model.person.Doctor;
import hospital.model.person.Patient;

// Owner: M2
public class Appointment {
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

    public boolean convertTo(AppointmentStatus status){

        this.status= status;
        return true;

    }
    
}
