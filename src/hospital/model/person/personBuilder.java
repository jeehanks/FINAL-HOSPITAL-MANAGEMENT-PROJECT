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
    public personBuilder setAddress(String Address){
        this.address=Address;
        return this;

    }
    public personBuilder setDateOfBirth(LocalDate dateOfBirth){
        this.dateOfBirth=dateOfBirth;
        return this;

    }
    // public Person build(){
    //     return new Person(this.id, this.name, this.phone, this.address, this.dateOfBirth);

    // }

}
