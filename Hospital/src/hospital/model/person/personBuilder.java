package hospital.model.person;

import java.time.LocalDate;

public class personBuilder {
    //private static final long serialVersionUID = 1L;
    protected String id, name, phone, address;
    protected LocalDate dateOfBirth;
    public personBuilder(){

    }
    public personBuilder setId(String id){
        this.id=id;
        return this;

    }
    public personBuilder setName(String Name){
        this.name=Name;
        return this;
        
    }
    public personBuilder setAddress(String){
        
    }

}
