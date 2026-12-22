package hospital.service;

import hospital.Exception.ValidationException;
import hospital.model.appointment.Appointment;
import hospital.model.appointment.AppointmentStatus;
import hospital.model.clinical.Consultation;
import hospital.model.clinical.ConsultationBuilder;
import hospital.model.clinical.Prescription;
import hospital.persistence.Repository;
import hospital.model.person.Patient;

import java.util.ArrayList;
import java.util.List;

// Owner: M3
public class ConsultationManagement {

    private final Repository<Consultation> repository;

    public ConsultationManagement(Repository<Consultation> repository){
        if(repository == null){
            throw new ValidationException("Repository is required.");
        }
        this.repository = repository;
    }

    public void start(Appointment appointment){
        if(appointment == null){
            throw new ValidationException("Appointment is required.");
        }

        if(!appointment.convertTo(AppointmentStatus.IN_PROGRESS)){
            throw new ValidationException("This consultation can't be started.");
        }
    }

    public Consultation complete(ConsultationBuilder builder, Prescription prescription) {
        if(builder == null){
            throw new ValidationException("Consultation details are required.");
        }

        Consultation consultation = builder.build();
        Appointment appointment = consultation.getAppointment();

        if(appointment.getStatus() != AppointmentStatus.IN_PROGRESS){
            throw new ValidationException("Consultation was not started.");
        }

        if(prescription != null){
            consultation.setPrescription(prescription);
        }

        repository.save(consultation);
        appointment.convertTo(AppointmentStatus.COMPLETED);
        return consultation;
    }

    public List<Consultation> getHistory(Patient patient){
        if(patient == null){
            throw new ValidationException("Patient is required.");
        }

        List<Consultation> history = new ArrayList<>();

        for(Consultation c : repository.findAll()){
            Patient p = c.getAppointment().getPatient();
            if(p.getId().equals(patient.getId())){
                history.add(c);
            }
        }

        history.sort(this::compareByDate);

        return history;
    }

    // newest consultation first
    private int compareByDate(Consultation a, Consultation b){
        return b.getCreatedAt().compareTo(a.getCreatedAt());
    }

    public int getCompletedCount(){
        return repository.findAll().size();
    }
}
