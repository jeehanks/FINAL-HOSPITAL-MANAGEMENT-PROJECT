package hospital.service;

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

    public static boolean addAppointmentAt(int index, Appointment appoint) {
        if (!isSlotFree(index)) {
            return false;
        }
        appoints[index] = appoint;
        return true;
    }

    public static boolean clearSlot(int index) {
        if (index < 0 || index >= appoints.length) {
            return false;
        }
        appoints[index] = null;
        return true;
    }

    public static int[] getFreeSlots() {
        return java.util.stream.IntStream.range(0, appoints.length).filter(ScheduleBook::isSlotFree).toArray();
    }

    // Index = time slot; null means this doctor has nothing in that slot.
    public static Appointment[] getDocSchedule(Doctor doctor) {
        Appointment[] docSchedule = new Appointment[appoints.length];
        for (int i = 0; i < appoints.length; i++) {
            if (appoints[i] != null && appoints[i].getDoctor().equals(doctor)) {
                docSchedule[i] = appoints[i];
            }
        }
        return docSchedule;
    }

    public static boolean remove(Appointment appoint) {
        for (int i = 0; i < appoints.length; i++) {
            if (appoints[i] != null && appoints[i] == appoint) {
                appoints[i] = null;
                return true;
            }
        }
        return false;
    }
}
