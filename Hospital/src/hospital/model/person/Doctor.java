package hospital.model.person;
import hospital.model.appointment.Appointment;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Owner: M2
public class Doctor extends Staff {
   private String speciality;
   private double consultantFee;
   private ArrayList<Appointment> docSchedule = new <ArrayList>();
   
   public Doctor(){

   }

   public boolean isAvailable(LocalDateTime localDateTime){

        return true;
   }
}
