package hospital.service;

import java.util.ArrayList;

import hospital.model.appointment.Appointment;
import hospital.model.appointment.TimeSlot;
import hospital.model.person.Doctor;

// Owner: M2
public class ScheduleBook {
    private final Appointment[] appoints= new Appointment[TimeSlot.value().length];

    public boolean isSlotFree(int index) {
        return index >= 0 && index < appoints.length && appoints[index] == null;
    }

    
    public Appointment getAppointmentAt(int index) {
        if (index < 0 || index >= this.appoints.length) {
            return null;
        }
        return this.appoints[index];
    }

    public boolean addAppointmentAt(int index, Appointment Appoint) {
        if (index < 0 || index >= this.appoints.length) {
            return false;
        }
        
        this.appoints[index]=Appoint;
        return true ;
    }

    public boolean clearSlot(int index) {
        if (index < 0 || index >= appoints.length) {
            return false;
        }
        appoints[index] = null;
        return true;
    }

    public int[] getFreeSlots(){
        int[] freeSlots ;
        int j= 0;
        for(int i =0; i<appoints.length; i++){
            if (appoints[i]==null){
                j+=1;
                freeSlots[j]= i ;
            }
        }
        return freeSlots;

    }

    public Appointment[] getDocSchedule(Doctor doctor) {

        Appointment[] docSchedule= new Appointment[TimeSlot.value().length];
        int j=0;
        for(int i =0; i<appoints.length; i++){
            if (appoints[i].getDoctor().equals(doctor)){
                j+=1;
                docSchedule[j]=appoints[i];
            }
        }
    }
}
