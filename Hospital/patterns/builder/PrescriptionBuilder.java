package patterns.builder;

import exceptions.ValidationException;
import model.Prescription;
import model.PrescriptionItem;
import utils.IdGenerator;
import utils.Validator;

import java.util.ArrayList;
import java.util.List;

/**
 * BUILDER pattern (creational).
 *
 * Problem: a prescription has many parts (who, which consultation, a list of medicines
 * each with 6 fields). A constructor with all of them is hard to read and easy to misuse.
 * The builder collects the parts step by step and checks everything once, in build().
 *
 * Example:
 *   Prescription p = new PrescriptionBuilder()
 *       .forConsultation("CON-1", "P-10", "D-1")
 *       .addItem("Amoxicillin", "500 mg", "3 times daily", 7, 21, "After meals")
 *       .build();
 */
public class PrescriptionBuilder {
    private String consultationId;
    private String patientId;
    private String doctorId;
    private final List<PrescriptionItem> items = new ArrayList<>();

    public PrescriptionBuilder forConsultation(String consultationId, String patientId, String doctorId) {
        this.consultationId = consultationId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        return this;
    }

    public PrescriptionBuilder addItem(PrescriptionItem item) {
        items.add(item);
        return this;
    }

    public PrescriptionBuilder addItem(String medication, String dosage, String frequency,
                                       int durationDays, int quantity, String instructions)
            throws ValidationException {
        return addItem(new PrescriptionItem(medication, dosage, frequency, durationDays, quantity, instructions));
    }

    public Prescription build() throws ValidationException {
        List<String> errors = new ArrayList<>();
        if (Validator.isBlank(consultationId) || Validator.isBlank(patientId) || Validator.isBlank(doctorId)) {
            errors.add("A prescription must belong to a consultation, a patient and a doctor.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return new Prescription(IdGenerator.next("RX"), patientId, doctorId, consultationId, items);
    }
}
