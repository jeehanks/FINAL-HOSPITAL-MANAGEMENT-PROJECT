package hospital.service;

import hospital.Exception.ValidationException;
import hospital.model.pharmacy.Medication;
import java.util.ArrayList;
import java.util.List;

// Owner: M3
public class ReportManagement {

    private final PatientManagement patients;
    private final QueueManagement queue;
    private final ConsultationManagement consultations;
    private final PharmacyManagement pharmacy;

    public ReportManagement(PatientManagement patients, QueueManagement queue, ConsultationManagement consultations, PharmacyManagement pharmacy) {
        if (patients == null || queue == null || consultations == null || pharmacy == null) {
            throw new ValidationException("All services are required.");
        }
        this.patients = patients;
        this.queue = queue;
        this.consultations = consultations;
        this.pharmacy = pharmacy;
    }

    public List<Medication> lowStock() {
        List<Medication> low = new ArrayList<>();
        for (Medication m : pharmacy.getInventory().findAll()) {
            if (m.getStock() <= m.getReorderLevel()) { 
                low.add(m);
            }
        }
        return low;
    }

    public DashboardStats dashboardStats() {
        int totalPatients = patients.search("").size();
        int waiting = queue.getWaitingCount();
        int completed = consultations.getCompletedCount();
        int lowStockCount = lowStock().size();

        // needs M2 (appointments) and M4 (billing)
        int todayAppointments = 0;
        int cancellations = 0;
        double revenueToday = 0;

        return new DashboardStats(totalPatients, waiting, completed, lowStockCount, todayAppointments, cancellations, revenueToday);
    }
}