<<<<<<< HEAD
package hospital.model.person;
import hospital.model.appointment.Appointment;
import java.time.LocalDateTime;
import java.util.ArrayList;
=======
package src.hospital.model.person;
>>>>>>> db87a6b9fbc5b1c167bf972242c9744d87f988c8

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
