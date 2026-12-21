package hospital.security;

<<<<<<< HEAD
import src.hospital.Exception.ValidationException;
import src.hospital.model.person.*;
=======
import hospital.Exception.ValidationException;
import hospital.model.person.*;

>>>>>>> ae21bf7e6191584d83cfcfa6eb98509e84c88ff6
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;


/**
 * FACTORY pattern. Creates the right Staff subclass for a role. Open/Closed: a
 * new role is added by
 * calling register(...) from its own module - this class is never edited.
 */
public class StaffFactory {
    private final Map<Role, Function<StaffData, Staff>> creators = new EnumMap<>(Role.class);

    public StaffFactory() {
        register(Role.ADMIN, Administrator::new);
    }

    public void register(Role role, Function<StaffData, Staff> creator) {
        creators.put(role, creator);
    }

    public boolean supports(Role role) {
        return creators.containsKey(role);
    }

    public Staff create(Role role, StaffData data) {
        Function<StaffData, Staff> c = creators.get(role);
        if (c == null)
            throw new ValidationException("Role " + role.label() + " is not available yet.");
        return c.apply(data);
    }
}
