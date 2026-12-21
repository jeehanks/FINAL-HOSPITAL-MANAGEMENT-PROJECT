package src.hospital.model.person;

import src.hospital.security.PasswordHasher;

/**
 * Base class of all system users. Subclasses (Doctor, Receptionist, ...) only
 * declare their role and extras.
 */
public abstract class Staff extends Person {
    private static final long serialVersionUID = 1L;
    private final String username;
    private final String salt;
    private String passwordHash;
    private boolean active = true;

    protected Staff(StaffData d) {
        super(d.id(), d.name(), d.phone(), d.address(), d.dateOfBirth());
        this.username = d.username();
        this.salt = PasswordHasher.newSalt();
        this.passwordHash = PasswordHasher.hash(salt, d.password());
    }

    public abstract Role getRole();

    public String getUsername() {
        return username;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean checkPassword(String password) {
        return password != null && PasswordHasher.matches(salt, password, passwordHash);
    }
}
