package hospital.model.person;

import hospital.model.appointment.Appointment;
import hospital.service.ScheduleBook;

// Owner: M2
public class Doctor extends Staff {
    private String speciality;
    private double consultantFee;
    private int departmentId;
    private Appointment[] docSchedule;
    private boolean Active=true;

    public Doctor(StaffData d, String speciality, double consultantFee) {
        super(d);
        this.speciality = speciality;
        this.consultantFee = consultantFee;
        this.docSchedule = ScheduleBook.getDocSchedule(this);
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
        docSchedule = ScheduleBook.getDocSchedule(this); // get the latest bookings
        return docSchedule;
    }

    public boolean isAvailable(int index) {
        docSchedule = ScheduleBook.getDocSchedule(this); // get the latest bookings
        if (docSchedule == null || index < 0 || index >= docSchedule.length) {
            return false;
        }
        return docSchedule[index] == null;
    }
    public void deactivate(){
     this.Active=false;
    }

    // ---- added ----
    public void setSpeciality(String speciality) {
        this.speciality = speciality;
    }

    public void setConsultantFee(double consultantFee) {
        this.consultantFee = consultantFee;
    }

    // same id = same doctor (the file gives us a new copy of the doctor every time)
    @Override
    public boolean equals(Object other) {
        return other instanceof Doctor && getId().equals(((Doctor) other).getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }
}
