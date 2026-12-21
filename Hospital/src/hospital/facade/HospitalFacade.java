package src.hospital.facade;

import src.hospital.model.person.*;
import src.hospital.persistence.*;
import src.hospital.security.*;
import src.hospital.service.AuthManagement;
import src.hospital.service.PatientManagement;

/**
 * FACADE pattern: the single entry point the GUI talks to. It wires
 * repositories and services together
 * so screens never construct them (or know about files). Teammates add their
 * services here.
 */
public class HospitalFacade {
    private final AuthManagement auth;
    private final PatientManagement patients;
    private final StaffFactory staffFactory;

    private HospitalFacade(AuthManagement auth, PatientManagement patients, StaffFactory factory) {
        this.auth = auth;
        this.patients = patients;
        this.staffFactory = factory;
    }

    /**
     * @throws com.hospital.exception.PersistenceException if a data file exists but
     *                                                     cannot be read
     */
    public static HospitalFacade open(String dataDir) {
        Repository<Staff> staffRepo = new FileRepository<>(dataDir + "/staff.dat");
        Repository<Patient> patientRepo = new FileRepository<>(dataDir + "/patients.dat");
        StaffFactory factory = new StaffFactory();
        AuthManagement auth = new AuthManagement(staffRepo, factory);
        auth.seedDefaultAdmin();
        return new HospitalFacade(auth, new PatientManagement(patientRepo, auth), factory);
    }

    public AuthManagement auth() {
        return auth;
    }

    public PatientManagement patients() {
        return patients;
    }

    public StaffFactory staffFactory() {
        return staffFactory;
    }

    public Staff login(String u, String p) {
        return auth.login(u, p);
    }

    public void logout() {
        auth.logout();
    }
}
