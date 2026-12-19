package model;

import exceptions.InvalidOperationException;
import exceptions.ValidationException;
import utils.Validator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** One medicine line of a prescription. */
public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private final int quantity;
    private int quantityDispensed;

    public PrescriptionItem(String medicationName, String dosage, String frequency,
                            int durationDays, int quantity, String instructions) throws ValidationException {
        List<String> errors = validate(medicationName, dosage, frequency, durationDays, quantity, instructions);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        this.medicationName = medicationName.trim();
        this.dosage = dosage.trim();
        this.frequency = frequency.trim();
        this.durationDays = durationDays;
        this.quantity = quantity;
        this.instructions = Validator.clean(instructions);
    }

    /** Ordinary validation. Returns the problems found (empty list = valid). */
    public static List<String> validate(String medicationName, String dosage, String frequency,
                                        int durationDays, int quantity, String instructions) {
        List<String> errors = new ArrayList<>();
        Validator.checkText(medicationName, "Medication", 100, errors);
        Validator.checkText(dosage, "Dosage", 50, errors);
        Validator.checkText(frequency, "Frequency", 50, errors);
        Validator.checkRange(durationDays, "Duration (days)", 1, 365, errors);
        Validator.checkRange(quantity, "Quantity", 1, 1000, errors);
        Validator.checkOptionalText(instructions, "Instructions", 300, errors);
        return errors;
    }

    /** Records that the pharmacy gave some units. Cannot give more than what is still missing. */
    public void dispense(int units) throws InvalidOperationException {
        if (units <= 0) {
            throw new InvalidOperationException("Dispensed quantity must be greater than zero.");
        }
        if (units > remaining()) {
            throw new InvalidOperationException("Cannot dispense " + units + " of " + medicationName
                    + ": only " + remaining() + " still to dispense.");
        }
        quantityDispensed += units;
    }

    public int remaining() {
        return quantity - quantityDispensed;
    }

    public boolean isFullyDispensed() {
        return remaining() == 0;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getQuantityDispensed() {
        return quantityDispensed;
    }

    @Override
    public String toString() {
        return medicationName + " " + dosage + ", " + frequency + ", " + durationDays + " days";
    }
}
