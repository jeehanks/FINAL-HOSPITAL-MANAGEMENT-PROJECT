package hospital.service;
import hospital.model.clinical.Prescription;
import hospital.model.pharmacy.Medication;
import hospital.persistence.Repository;

// Owner: Jehan
public class PharmacyManagement {
    private Repository<Medication> inventory;
    
    public boolean dispense(Prescription p){
        return false; // placeholder
    }
    
    public boolean checkAvailability(Medication name, int value){
    return name.isLowStock(value);
    }
    
    public void addStock(Medication name, int value){
    name.addStock(value);}
    
    // SETTERS & GETTERS

    public Repository<Medication> getInventory() {
        return inventory;
    }

    public void setInventory(Repository<Medication> inventory) {
        this.inventory = inventory;
    }
    
    
    
}
