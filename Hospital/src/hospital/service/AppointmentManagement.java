package hospital.service;
import hospital.model.appointment.TimeSlot;
import hospital.model.person.Doctor;
import hospital.model.person.Patient;
import hospital.model.appointment.Appointment;
import hospital.model.appointment.AppointmentStatus;

// Owner: M2
public class AppointmentManagement {
    private static int id = 0;
    private TimeSlot timeSlot;
    //private AppointmentStatus status;
    private ScheduleBook schedule;

    public AppointmentManagement(){
       this.schedule = new ScheduleBook();


        
    }
    public boolean checkSlot(TimeSlot timeSlot){
        if (this.schedule().isSlotFree())
            return true;
    }
    public int reschedule(Appointment appoint){
        int[] freeSlots=this.schedule.getFreeSlots();
        if (freeSlots.length!=0){
            schedule.addAppointmentAt(freeSlots[0],appoint );
        }
        
        return freeSlots[0];

    }
    
    public boolean book(TimeSlot timeSlot , Doctor doctor, Patient patient){
        //check timeslot 
        //if available book it 
        if (this.checkSlot(timeSlot)){
            this.id +=1;
            Appointment appoint = new Appointment( this.id , timeSlot , doctor , patient );

        }
        else
        {
           //if not available 
           //reschedule
            TimeSlot AvtimeSlot = this.reschedule();
            Appointment appoint = new Appointment( this.id , AvtimeSlot , doctor , patient );

        }
        this.schedule.add(appoint);
        return true;
        

    }

}
