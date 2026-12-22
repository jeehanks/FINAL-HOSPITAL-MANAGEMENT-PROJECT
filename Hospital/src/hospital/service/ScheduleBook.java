package hospital.service;

import java.util.Arrays;

import hospital.model.appointment.Appointment;
import hospital.model.appointment.TimeSlot;
import hospital.model.person.Doctor;

// Owner: M2
public class ScheduleBook {
    private static final Appointment[] appoints= new Appointment[4];


    public static boolean isSlotFree(int index) {
        return index >= 0 && index < appoints.length && appoints[index] == null;
    }

    
    public static Appointment getAppointmentAt(int index) {
        if (index < 0 || index >= appoints.length) {
            return null;
        }
        return appoints[index];
    }

    public static boolean addAppointmentAt(int index, Appointment Appoint) {
        if (index < 0 || index >= appoints.length) {
            return false;
        }
        
        appoints[index]=Appoint;
        return true ;
    }

    public static boolean clearSlot(int index) {
        if (index < 0 || index >= appoints.length) {
            return false;
        }
        appoints[index] = null;
        return true;
    }

    public static int[] getFreeSlots(){
        int[] freeSlots = new int[appoints.length];
        int j= 0;
        for(int i =0; i<appoints.length; i++){
            if (appoints[i]==null){
                freeSlots[j]= i ;
                j+=1;
            }
        }
        return Arrays.copyOf(freeSlots, j); // only the free ones, without the extra zeros

    }

    public static Appointment[] getDocSchedule(Doctor doctor) {

        Appointment[] docSchedule= new Appointment[appoints.length];
        for(int i =0; i<appoints.length; i++){
            if (appoints[i]!=null && appoints[i].getDoctor().equals(doctor)){
                docSchedule[i]=appoints[i];
            }
        }
        return docSchedule;
    }

    public static boolean remove(Appointment appoint)
    {
        for (int i =0; i<appoints.length ;i++){
            if (appoints[i]!=null && appoints[i].equals(appoint)){
                appoints[i]=null;
                return true; 

            }
        }
        return false;
    }
}
