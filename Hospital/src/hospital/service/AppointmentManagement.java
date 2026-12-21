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
       //this.schedule = new ScheduleBook();


        
    }
    public boolean checkSlot(int index){
        if (ScheduleBook.isSlotFree(index))
            return true;
        return false;
    }
    public int reschedule(Appointment appoint){
        int[] freeSlots=ScheduleBook.getFreeSlots();
        if (freeSlots.length!=0){
            ScheduleBook.addAppointmentAt(freeSlots[0],appoint );
        }
        
        return freeSlots[0];

    }
    
    public boolean book(int index , Doctor doctor, Patient patient){
        //check timeslot 
        //if available book it 
        if (this.checkSlot(index)){
            this.id +=1;
            Appointment appoint = new Appointment( this.id , index , doctor , patient );

        }
        else
        {
           //if not available 
           //reschedule
            int[] AvtimeSlot = this.reschedule();
            Appointment appoint = new Appointment( this.id , AvtimeSlot[0] , doctor , patient );

        }
        ScheduleBook.add(appoint);
        return true;
        

    }

}
