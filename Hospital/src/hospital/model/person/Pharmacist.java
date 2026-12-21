package hospital.model.person;

import hospital.model.clinical.Prescription;
import hospital.service.PharmacyManagement;


// Owner: Jehan
public class Pharmacist extends Staff {

    public Pharmacist(StaffData d) {
        super(d);
    }

    @Override
    public Role getRole() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
   
    public boolean dispense(Prescription prescription, PharmacyManagement pharmacyManagement) {
        if (!isActive() || prescription == null || pharmacyManagement == null) {
            return false;
        }
        return pharmacyManagement.dispense(prescription);
}
}
