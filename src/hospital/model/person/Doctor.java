package hospital.model.person;

import hospital.model.appointment.Appointment;
import hospital.service.ScheduleBook;

// Owner: M2
public class Doctor extends Staff {
    private String speciality;
    private double consultantFee;
    private int departmentId;
    private boolean Active=true;

    public Doctor(StaffData d, String speciality, double consultantFee) {
        super(d);
        this.speciality = speciality;
        this.consultantFee = consultantFee;
    }
     @Override
     public Role getRole() {
     return Role.DOCTOR;
     }
    public double getConsultantFee(){
     return consultantFee;

    }
    public String getSpeciality(){
     return speciality;
    }

    public boolean getActivity(){
     return Active;
    }
    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public Appointment[] getDocSchedule() {
        return ScheduleBook.getDocSchedule(this);
    }

    public boolean isAvailable(int index) {
        Appointment[] docSchedule = getDocSchedule();
        if ( index < 0 || index >= docSchedule.length) {
            return false;
        }
        return docSchedule[index] == null;
    }
    public void deactivate(){
     this.Active=false;
    }
}