
package hospital.model.person;

// Owner: M2
public class Receptionist extends Staff {

    public Receptionist(StaffData d) {
        super(d);
    }

    @Override
    public Role getRole() {
          return Role.RECEPTIONIST;
}

}
