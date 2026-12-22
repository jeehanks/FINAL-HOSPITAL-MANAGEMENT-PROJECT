package hospital.model.person;

import hospital.persistence.Identifiable;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

/**
 * Shared identity/contact data for everyone in the system (inheritance root).
 */
public abstract class Person implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;
    protected String id, name, phone, address;
    protected LocalDate dateOfBirth;

    protected Person(String id, String name, String phone, String address, LocalDate dateOfBirth) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public String getId() {
        return id;
    }

    // Same id means same person, even for copies loaded from a repository.
    @Override
    public boolean equals(Object o) {
        return this == o || o != null && o.getClass() == getClass() && id.equals(((Person) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setDateOfBirth(LocalDate d) {
        this.dateOfBirth = d;
    }

    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
