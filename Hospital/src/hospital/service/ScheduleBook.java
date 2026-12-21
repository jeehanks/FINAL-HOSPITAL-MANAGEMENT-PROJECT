package hospital.service;

import java.util.ArrayList;

import hospital.model.appointment.Appointment;
import hospital.model.appointment.TimeSlot;

// Owner: M2
public class ScheduleBook {
    private final Appointment[] appoints= new Appointment[TimeSlot.value().length]

    public boolean isSlotFree(int index) {
        return index >= 0 && index < appoints.length && appoints[index] == null;
    }

    
    public Appointment getAppointmentAt(int index) {
        if (index < 0 || index >= this.appoints.length) {
            return null;
        }
        return this.appoints[index];
    }

    public boolean clearSlot(int index) {
        if (index < 0 || index >= appoints.length) {
            return false;
        }
        appoints[index] = null;
        return true;
    }

}
