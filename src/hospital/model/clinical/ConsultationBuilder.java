package hospital.model.clinical;

import hospital.Exception.ValidationException;
import hospital.model.appointment.Appointment;
import java.util.ArrayList;
import java.util.List;

public class ConsultationBuilder {
    private final String id;
    private final Appointment appointment;
    private String bloodPressure = "";
    private int heartRate;
    private double temperature;
    private int oxygen;
    private String symptoms = "";
    private String diagnosis = "";
    private String notes = "";
    private final List<String> testsRequested = new ArrayList<>();

    public ConsultationBuilder(String id, Appointment appointment){
        if(id == null || id.isBlank()){
            throw new ValidationException("Consultation id is required.");
        }
        if(appointment == null){
            throw new ValidationException("Appointment is required.");
        }
        this.id = id;
        this.appointment = appointment;
    }

    public ConsultationBuilder bloodPressure(String bp){
        this.bloodPressure = bp;
        return this; 
    }
    public ConsultationBuilder heartRate(int hr){
        this.heartRate = hr;
        return this;
    }
    public ConsultationBuilder temperature(double t){
        this.temperature = t;
        return this;
    }
    public ConsultationBuilder oxygen(int o){
        this.oxygen = o;
        return this;
    }
    public ConsultationBuilder symptoms(String s){
        this.symptoms = s;
        return this;
    }
    public ConsultationBuilder diagnosis(String d){
        this.diagnosis = d;
        return this; 
    }
    public ConsultationBuilder notes(String n){
        this.notes = n;
        return this;
    }
    public ConsultationBuilder addTest(String test){
        this.testsRequested.add(test);
        return this;
    }

    public Consultation build(){
        if(heartRate < 0 || heartRate > 300){
            throw new ValidationException("Heart rate must be between 0 and 300.");
        }
        if(oxygen < 0 || oxygen > 100){
            throw new ValidationException("Oxygen must be between 0 and 100.");
        }
        if(temperature != 0 && (temperature < 30 || temperature > 45)){
            throw new ValidationException("Temperature must be between 30 and 45 °C.");
        }
        return new Consultation(this);
    }

    String getId(){
        return id;
    }
    Appointment getAppointment(){
        return appointment;
    }
    String getBloodPressure(){
        return bloodPressure;
    }
    int getHeartRate(){
        return heartRate;
    }
    double getTemperature(){
        return temperature;
    }
    int getOxygen(){
        return oxygen;
    }
    String getSymptoms(){
        return symptoms;
    }
    String getDiagnosis(){
        return diagnosis;
    }
    String getNotes(){
        return notes;
    }
    List<String> getTestsRequested(){
        return new ArrayList<>(testsRequested);
    }
}
