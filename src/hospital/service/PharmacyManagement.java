package hospital.service;
import hospital.model.clinical.*;
import java.util.LinkedHashMap;
import java.util.Map;
import hospital.model.pharmacy.Medication;
import hospital.persistence.Repository;

// Owner: Jehan
public class PharmacyManagement {
    private Repository<Medication> inventory;
    
    // Dispenses every item or nothing.
    public boolean dispense(Prescription p){
        if (p == null || p.getStatus() != PrescriptionStatus.PENDING || p.getItems().isEmpty()) {
            return false;
        }
        Map<String, Medication> updated = new LinkedHashMap<>();
        for (PrescriptionItem item : p.getItems()) {
            String id = item.getMedication().getId();
            Medication m = updated.containsKey(id) ? updated.get(id) : inventory.findById(id).orElse(null);
            if (m == null || m.getStock() < item.getQuantity()) {
                return false;
            }
            m.deduct(item.getQuantity());
            updated.put(id, m);
        }
        updated.values().forEach(inventory::save);
        p.setStatus(PrescriptionStatus.DISPENSED);
        return true;
    }

    public boolean checkAvailability(Medication medication, int value){
        return value > 0 && medication.getStock() >= value;
    }

    public void addStock(Medication medication, int value){
        medication.addStock(value);
        inventory.save(medication);
    }

    // SETTERS & GETTERS

    public Repository<Medication> getInventory() {
        return inventory;
    }

    public void setInventory(Repository<Medication> inventory) {
        this.inventory = inventory;
    }
    
    
    
}
