package model;

import exceptions.ValidationException;
import utils.Validator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Vital signs measured during a consultation. Immutable and always valid. */
public final class Vitals implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double temperatureC;
    private final int systolic;
    private final int diastolic;
    private final int heartRate;
    private final double weightKg;

    public Vitals(double temperatureC, int systolic, int diastolic, int heartRate, double weightKg)
            throws ValidationException {
        List<String> errors = validate(temperatureC, systolic, diastolic, heartRate, weightKg);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        this.temperatureC = temperatureC;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.heartRate = heartRate;
        this.weightKg = weightKg;
    }

    /**
     * Ordinary validation: returns the list of problems (empty list = valid).
     * The GUI can call this before creating the object, without using exceptions.
     */
    public static List<String> validate(double temperatureC, int systolic, int diastolic,
                                        int heartRate, double weightKg) {
        List<String> errors = new ArrayList<>();
        Validator.checkRange(temperatureC, "Temperature (C)", 30, 45, errors);
        Validator.checkRange(systolic, "Systolic pressure", 50, 260, errors);
        Validator.checkRange(diastolic, "Diastolic pressure", 30, 160, errors);
        if (Validator.inRange(systolic, 50, 260) && Validator.inRange(diastolic, 30, 160)
                && diastolic >= systolic) {
            errors.add("Diastolic pressure must be lower than systolic pressure.");
        }
        Validator.checkRange(heartRate, "Heart rate", 20, 250, errors);
        Validator.checkRange(weightKg, "Weight (kg)", 0.5, 500, errors);
        return errors;
    }

    public double getTemperatureC() {
        return temperatureC;
    }

    public int getSystolic() {
        return systolic;
    }

    public int getDiastolic() {
        return diastolic;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getWeightKg() {
        return weightKg;
    }

    @Override
    public String toString() {
        return String.format("Temp %.1f C, BP %d/%d, HR %d bpm, Weight %.1f kg",
                temperatureC, systolic, diastolic, heartRate, weightKg);
    }
}
