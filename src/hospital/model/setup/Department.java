package hospital.model.setup;
import hospital.model.person.Doctor;
import java.util.ArrayList;

// Owner: M2
public class Department {
    private int id;
    private String name;
    private boolean active = true;
    private  ArrayList<Doctor> doctors = new ArrayList<>();
    //------------------------------------getters-------------------------------//
    public Department(int id,String name){
        this.id=id;
        this.name=name;
    }
    public int getId(){
        return this.id;
    }
    public  ArrayList<Doctor> getDoctors(){
        return this.doctors;
    }
    public String getName(){
        return this.name;
    }
    public boolean isActive(){
        return this.active;
    }
    //------------------------------------setters--------------------------//
    public void AddDoctor(Doctor doc){
        this.doctors.add(doc);

    }
    public void Activate(){
        this.active=true;
       
    }
    public void deActivate(){
        this.active=false;
        
    }


}
