package hospital.service;

import java.util.ArrayList;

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
                j+=1;
                freeSlots[j]= i ;
            }
        }
        return freeSlots;

    }

    public static Appointment[] getDocSchedule(Doctor doctor) {

        Appointment[] docSchedule= new Appointment[appoints.length];
        int j=0;
        for(int i =0; i<appoints.length; i++){
            if (appoints[i].getDoctor().equals(doctor)){
                j+=1;
                docSchedule[j]=appoints[i];
            }
        }
        return docSchedule;
    }

    public static boolean remove(Appointment appoint)
    {
        for (int i =0; i<appoints.length ;i++){
            if (appoints[i].equals(appoint)){
                appoints[i]=null;
                return true; 

            }
        }
        return false;
    }
}
