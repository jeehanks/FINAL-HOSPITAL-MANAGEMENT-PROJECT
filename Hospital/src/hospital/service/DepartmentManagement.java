package hospital.service;

import java.util.ArrayList;

import hospital.model.person.Doctor;
import hospital.model.setup.Department;

// Owner: M2
public class DepartmentManagement {
    private ArrayList<Doctor> doctors = new ArrayList<>();
    private ArrayList<Department> departments = new ArrayList<>();
    private static int id;

    public void addDepartment(String name){
        this.id+=1;
        Department deparment = new Department(this.id ,name);
        this.departments.add(department);
    }

    
    public boolean addDoctorToDepartment(Doctor doctor, int departmentId) {
        Department dept = findDepartmentById(departmentId);
        if (doctor == null || dept == null) {
            return false;
        }
        doctor.setDepartmentId(departmentId); 
        if (!doctors.contains(doctor)) {
            doctors.add(doctor);
        }
        return true;
    }

  
    public ArrayList<Doctor> getDoctorsByDepartmentId(int departmentId) {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.getDepartmentId() == departmentId) {
                result.add(d);
            }
        }
        return result;
    }

    
    public Department getDepartmentByDoctorId(String doctorId) {
        for (Doctor d : doctors) {
            if (d.getId().equals(doctorId)) {
                return findDepartmentById(d.getDepartmentId());
            }
        }
        return null;
    }

    private Department findDepartmentById(int departmentId) {
        for (Department dept : departments) {
            if (dept.getId() == departmentId) {
                return dept;
            }
        }
        return null;
    }
}
}
