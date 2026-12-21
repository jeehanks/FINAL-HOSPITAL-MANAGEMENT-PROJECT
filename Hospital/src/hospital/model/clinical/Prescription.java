package hospital.model.clinical;

// Owner: M3
public class Prescription {
    private String ID;
    private PrescriptionStatus status;

    
    
    // SETTERS & GETTERS jehan: mb dawg thought that class was mine
    
    public String getID() {
        return ID;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public void setStatus(PrescriptionStatus status) {
        this.status = status;
    }
    
    
    
    
}
