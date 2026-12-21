package hospital.model.person;
import hospital.model.appointment.Appointment;
import hospital.service.ScheduleBook;

import java.time.LocalDateTime;
import java.util.ArrayList;

// Owner: M2
public class Doctor extends Staff {
   private String speciality;
   private double consultantFee;
   private ArrayList<Appointment> docSchedule = new ArrayList<>();

   public Doctor(String speciality , double consultantFee){
        super(S)
        this.speciality=speciality;
        this.consultantFee=consultantFee;
        docSchedule = ScheduleBook.getDocSchedule(this);

   }

   public boolean isAvailable(LocalDateTime localDateTime){

        return true;
   }
}
