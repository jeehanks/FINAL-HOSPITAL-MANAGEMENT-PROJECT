package hospital.facade;

import hospital.model.person.*;
import hospital.persistence.*;
import hospital.security.*;
import hospital.service.PatientManagement;
import hospital.model.clinical.*;
import hospital.model.queue.QueueEntry;
import hospital.service.ConsultationManagement;
import hospital.service.QueueManagement;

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
    private final QueueManagement queue;
    private final ConsultationManagement consultations;

    private HospitalFacade(AuthManagement auth, PatientManagement patients, StaffFactory factory, QueueManagement queue, ConsultationManagement consultations) {
        this.auth = auth;
        this.patients = patients;
        this.staffFactory = factory;
        this.queue = queue;
        this.consultations = consultations;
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
        Repository<Consultation> consultationRepo = new FileRepository<>(dataDir + "/consultations.dat");
        QueueManagement queue = new QueueManagement();
        ConsultationManagement consultations = new ConsultationManagement(consultationRepo);
        return new HospitalFacade(auth, new PatientManagement(patientRepo, auth), factory, queue, consultations);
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

    public QueueManagement queue(){
        return queue;
    }

    public ConsultationManagement consultations(){
        return consultations;
    }

    public Consultation finishConsultation(QueueEntry entry, ConsultationBuilder builder, Prescription prescription){
        Consultation c = consultations.complete(builder, prescription);
        queue.remove(entry);
        return c;
    }
}
