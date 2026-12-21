package hospital.service;

<<<<<<< HEAD
import src.hospital.Exception.ValidationException;
import src.hospital.model.person.*;
import src.hospital.persistence.Repository;
import src.hospital.security.AuthManagement;
=======
import hospital.Exception.ValidationException;
import hospital.model.person.*;
import hospital.persistence.Repository;
import hospital.security.AuthManagement;
>>>>>>> ae21bf7e6191584d83cfcfa6eb98509e84c88ff6

import java.time.LocalDate;
import java.util.*;

public class PatientManagement {
    private static final Role[] WRITERS = {Role.ADMIN, Role.RECEPTIONIST};
    private final Repository<Patient> repository;
    private final AuthManagement auth;

    public PatientManagement(Repository<Patient> repository, AuthManagement auth) { this.repository = repository; this.auth = auth; }

    /** Used by the GUI to show errors inline before attempting the operation. */
    public List<String> validate(String name, String phone, String address, LocalDate dob, String emergency) {
        return PatientValidator.validate(name, phone, address, dob, emergency);
    }

    public synchronized Patient register(String name, String phone, String address, LocalDate dob,
                                         String emergency, List<String> allergies) {
        auth.requireRole(WRITERS);
        requireValid(name, phone, address, dob, emergency);
        rejectDuplicate(null, name, dob);
        Patient p = new Patient(nextId(), name.trim(), phone.trim(), address.trim(), dob, emergency.trim(), allergies);
        repository.save(p);
        return p;
    }

    /** Works on a copy returned by the repository, so a failed save leaves stored data untouched. */
    public synchronized Patient edit(String id, String name, String phone, String address, LocalDate dob,
                                     String emergency, List<String> allergies) {
        auth.requireRole(WRITERS);
        Patient p = require(id);
        requireValid(name, phone, address, dob, emergency);
        rejectDuplicate(id, name, dob);
        p.setName(name.trim()); p.setPhone(phone.trim()); p.setAddress(address.trim());
        p.setDateOfBirth(dob); p.setEmergencyContact(emergency.trim()); p.setAllergies(allergies);
        repository.save(p);
        return p;
    }

    public synchronized void setActive(String id, boolean active) {
        auth.requireRole(WRITERS);
        Patient p = require(id);
        p.setActive(active);
        repository.save(p);
    }

    public Optional<Patient> findById(String id) { auth.requireRole(Role.values()); return repository.findById(id); }

    /** Case-insensitive search by id, name or phone; blank query returns everyone. */
    public List<Patient> search(String query) {
        auth.requireRole(Role.values());
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Patient> out = new ArrayList<>();
        for (Patient p : repository.findAll())
            if (q.isEmpty() || p.getId().toLowerCase().contains(q) || p.getName().toLowerCase().contains(q) || p.getPhone().contains(q))
                out.add(p);
        out.sort(Comparator.comparing(p -> p.getName().toLowerCase()));
        return out;
    }

    private Patient require(String id) {
        return repository.findById(id).orElseThrow(() -> new ValidationException("Patient " + id + " does not exist."));
    }
    private void requireValid(String name, String phone, String address, LocalDate dob, String emergency) {
        List<String> errors = validate(name, phone, address, dob, emergency);
        if (!errors.isEmpty()) throw new ValidationException(String.join("\n", errors));
    }
    private void rejectDuplicate(String ownId, String name, LocalDate dob) {
        for (Patient p : repository.findAll())
            if (!p.getId().equals(ownId) && p.getName().equalsIgnoreCase(name.trim()) && p.getDateOfBirth().equals(dob))
                throw new ValidationException("A patient named '" + p.getName() + "' with this date of birth already exists (" + p.getId() + ").");
    }
    private String nextId() {
        int max = repository.findAll().stream().map(p -> p.getId().replaceAll("\\D", "")).filter(s -> !s.isEmpty())
                .mapToInt(Integer::parseInt).max().orElse(0);
        return String.format("P-%04d", max + 1);
    }
}
