package hospital.model.clinical;

import java.io.Serializable;
import hospital.Exception.ValidationException;
import hospital.model.pharmacy.Medication;

// Owner: M3
public class PrescriptionItem implements Serializable {
    private final Medication medication;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private final int quantity;

    public PrescriptionItem(Medication medication, String dosage, String frequency, int durationDays, String instructions, int quantity) {
        if (medication == null) {
            throw new ValidationException("Medication is required.");
        }
        if (dosage == null || dosage.isBlank()) {
            throw new ValidationException("Dosage is required.");
        }
        if (frequency == null || frequency.isBlank()) {
            throw new ValidationException("Frequency is required.");
        }
        if (durationDays <= 0) {
            throw new ValidationException("Duration must be at least 1 day.");
        }
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be at least 1.");
        }

        this.medication = medication;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions == null ? "" : instructions;
        this.quantity = quantity;
    }

    public Medication getMedication(){
        return medication;
    }
    public String getDosage(){
        return dosage;
    }
    public String getFrequency(){
        return frequency;
    }
    public int getDurationDays(){
        return durationDays;
    }
    public String getInstructions(){
        return instructions;
    }
    public int getQuantity(){
        return quantity;
    }
}
