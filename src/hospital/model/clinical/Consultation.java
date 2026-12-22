package hospital.model.clinical;

import hospital.persistence.Identifiable;
import java.io.Serializable;
import hospital.model.appointment.Appointment;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

// Owner: M3
public class Consultation implements Identifiable, Serializable {
    private final String id;
    private final Appointment appointment;
    private final String bloodPressure;
    private final int heartRate;
    private final double temperature;
    private final int oxygen;
    private final String symptoms;
    private final String diagnosis;
    private final String notes;
    private final List<String> testsRequested;
    private Prescription prescription;
    private final LocalDateTime createdAt;

    Consultation(ConsultationBuilder b){
        this.id = b.getId();
        this.appointment = b.getAppointment();
        this.bloodPressure = b.getBloodPressure();
        this.heartRate = b.getHeartRate();
        this.temperature = b.getTemperature();
        this.oxygen = b.getOxygen();
        this.symptoms = b.getSymptoms();
        this.diagnosis = b.getDiagnosis();
        this.notes = b.getNotes();
        this.testsRequested = b.getTestsRequested();
        this.createdAt = LocalDateTime.now();
    }

    public String getId(){
        return id;
    }
    public Appointment getAppointment(){
        return appointment;
    }
    public String getBloodPressure(){ 
        return bloodPressure;
    }
    public int getHeartRate(){
        return heartRate;
    }
    public double getTemperature(){
        return temperature;
    }
    public int getOxygen(){
        return oxygen;
    }
    public String getSymptoms(){
        return symptoms;
    }
    public String getDiagnosis(){
        return diagnosis;
    }
    public String getNotes(){
        return notes;
    }
    public Prescription getPrescription(){
        return prescription;
    }
    public List<String> getTestsRequested(){
        // copy, because lists are mutable
        return new ArrayList<>(testsRequested);
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
    }
}
