package model;

import exceptions.ValidationException;
import utils.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** One diagnosis written by a doctor. The ICD code is optional. */
public final class Diagnosis implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String description;
    private final String icdCode;
    private final LocalDateTime recordedAt;

    public Diagnosis(String description, String icdCode) throws ValidationException {
        List<String> errors = new ArrayList<>();
        Validator.checkText(description, "Diagnosis", 200, errors);
        Validator.checkOptionalText(icdCode, "ICD code", 20, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        this.description = description.trim();
        this.icdCode = Validator.clean(icdCode);
        this.recordedAt = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public String getIcdCode() {
        return icdCode;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    @Override
    public String toString() {
        return icdCode.isEmpty() ? description : description + " (" + icdCode + ")";
    }
}
