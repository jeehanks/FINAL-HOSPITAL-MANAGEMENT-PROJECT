package hospital.service;
import hospital.model.person.Doctor;
import hospital.model.person.Patient;
import hospital.model.appointment.*;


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
    public boolean reschedule(Appointment appoint){
        int[] freeSlots=ScheduleBook.getFreeSlots();
        if (freeSlots.length!=0 && appoint.getStatus()==AppointmentStatus.BOOKED){
            ScheduleBook.remove(appoint); // free the old slot
            ScheduleBook.addAppointmentAt(freeSlots[0],appoint );
            appoint.setTimeSlot(freeSlots[0]);
            return true;
        }
        
        return false;

    }
    
    public Appointment book(int timeSlot , Doctor doctor, Patient patient){
        //check timeslot 
        //if available book it 
        if (this.checkSlot(timeSlot)){
            this.id +=1;
            Appointment appoint = new Appointment( this.id , timeSlot , doctor , patient );
            ScheduleBook.addAppointmentAt(timeSlot, appoint);
            return appoint;
        }
        //if not available 
        //reschedule
        int[] freeSlots=ScheduleBook.getFreeSlots();
        if (freeSlots.length==0)
            return null; // all the slots are full
        this.id +=1;
        Appointment appoint = new Appointment( this.id , freeSlots[0] , doctor , patient );
        ScheduleBook.addAppointmentAt(freeSlots[0], appoint);

        return appoint;
        

    }

    public boolean cancel (Appointment appoint){
        if (appoint.convertTo(AppointmentStatus.CANCELLED) && ScheduleBook.remove(appoint)){
            return true;
        }
        return false;
        
    }

}
