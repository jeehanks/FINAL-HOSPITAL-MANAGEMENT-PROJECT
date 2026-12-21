package hospital.model.person;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Patient extends Person {
    private static final long serialVersionUID = 1L;
    private String emergencyContact;
    private List<String> allergies;
    private boolean active = true;

    public Patient(String id, String name, String phone, String address, LocalDate dob,
            String emergencyContact, List<String> allergies) {
        super(id, name, phone, address, dob);
        this.emergencyContact = emergencyContact;
        this.allergies = new ArrayList<>(allergies);
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String e) {
        this.emergencyContact = e;
    }

    public List<String> getAllergies() {
        return new ArrayList<>(allergies);
    }

    public void setAllergies(List<String> a) {
        this.allergies = new ArrayList<>(a);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
