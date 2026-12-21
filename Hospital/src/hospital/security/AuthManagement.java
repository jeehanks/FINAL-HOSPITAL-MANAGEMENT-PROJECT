package hospital.security;

<<<<<<< HEAD
import src.hospital.Exception.*;
import src.hospital.persistence.Repository;
import src.hospital.model.person.*;
=======
import hospital.Exception.*;
import hospital.model.person.*;
import hospital.persistence.Repository;
>>>>>>> ae21bf7e6191584d83cfcfa6eb98509e84c88ff6

import java.time.LocalDate;
import java.util.*;

/** Login/logout, role checks, and user administration. */
public class AuthManagement {
    private final Repository<Staff> staff;
    private final StaffFactory factory;
    private Staff current;

    public AuthManagement(Repository<Staff> staff, StaffFactory factory) {
        this.staff = staff;
        this.factory = factory;
    }

    public Staff login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new UnauthorizedException("Enter your username and password.");
        Staff s = findByUsername(username.trim()).orElse(null);
        if (s == null || !s.checkPassword(password))
            throw new UnauthorizedException("Invalid username or password.");
        if (!s.isActive())
            throw new UnauthorizedException("This account has been deactivated. Contact an administrator.");
        current = s;
        return s;
    }

    public void logout() {
        current = null;
    }

    public Staff getCurrentUser() {
        return current;
    }

    /** Guard used by every service before a restricted operation. */
    public void requireRole(Role... allowed) {
        if (current == null)
            throw new UnauthorizedException("Please log in first.");
        for (Role r : allowed)
            if (current.getRole() == r)
                return;
        throw new UnauthorizedException(
                "Your role (" + current.getRole().label() + ") is not allowed to perform this operation.");
    }

    public Staff addStaff(Role role, String name, String phone, String address, LocalDate dob, String username,
            String password) {
        requireRole(Role.ADMIN);
        List<String> errors = new ArrayList<>();
        if (name == null || name.isBlank())
            errors.add("Name is required.");
        if (username == null || !username.trim().matches("[A-Za-z0-9._-]{3,20}"))
            errors.add("Username must be 3-20 letters, digits, '.', '_' or '-'.");
        else if (findByUsername(username.trim()).isPresent())
            errors.add("Username '" + username.trim() + "' is already taken.");
        if (password == null || password.length() < 6)
            errors.add("Password must be at least 6 characters.");
        if (dob == null || dob.isAfter(LocalDate.now().minusYears(18)))
            errors.add("Staff must be at least 18 (date of birth yyyy-MM-dd).");
        if (!factory.supports(role))
            errors.add("Role " + role.label() + " is not available yet.");
        if (!errors.isEmpty())
            throw new ValidationException(String.join("\n", errors));
        Staff s = factory.create(role, new StaffData(nextId(), name.trim(), phone == null ? "" : phone.trim(),
                address == null ? "" : address.trim(), dob, username.trim(), password));
        staff.save(s);
        return s;
    }

    public void setActive(String staffId, boolean active) {
        requireRole(Role.ADMIN);
        Staff s = staff.findById(staffId).orElseThrow(() -> new ValidationException("User not found."));
        if (!active && s.getId().equals(current.getId()))
            throw new ValidationException("You cannot deactivate your own account.");
        s.setActive(active);
        staff.save(s);
    }

    public List<Staff> listStaff() {
        requireRole(Role.ADMIN);
        List<Staff> all = staff.findAll();
        all.sort(Comparator.comparing(Staff::getId));
        return all;
    }

    /**
     * First run only: guarantees someone can log in. Change the password
     * afterwards.
     */
    public void seedDefaultAdmin() {
        if (!staff.findAll().isEmpty())
            return;
        staff.save(factory.create(Role.ADMIN, new StaffData("S-0001", "System Administrator", "", "",
                LocalDate.of(1990, 1, 1), "admin", "admin123")));
    }

    private Optional<Staff> findByUsername(String u) {
        return staff.findAll().stream().filter(s -> s.getUsername().equalsIgnoreCase(u)).findFirst();
    }

    private String nextId() {
        int max = staff.findAll().stream().map(s -> s.getId().replaceAll("\\D", "")).filter(x -> !x.isEmpty())
                .mapToInt(Integer::parseInt).max().orElse(0);
        return String.format("S-%04d", max + 1);
    }
}
