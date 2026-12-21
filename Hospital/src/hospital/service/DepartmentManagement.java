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
    public AddDoctor

}
