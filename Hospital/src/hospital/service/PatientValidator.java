package hospital.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Single responsibility: patient field rules. Returns all problems at once (no
 * exceptions for ordinary validation).
 */
public final class PatientValidator {
    private PatientValidator() {
    }

    private static final String PHONE = "\\+?[0-9]{8,15}";

    public static List<String> validate(String name, String phone, String address, LocalDate dob, String emergency) {
        List<String> e = new ArrayList<>();
        if (name == null || name.trim().length() < 2)
            e.add("Name is required (at least 2 characters).");
        else if (!name.trim().matches("[\\p{L} .'-]+"))
            e.add("Name may only contain letters, spaces, '.', ''' and '-'.");
        if (phone == null || !phone.trim().matches(PHONE))
            e.add("Phone must be 8-15 digits (optional leading +).");
        if (address == null || address.isBlank())
            e.add("Address is required.");
        if (dob == null)
            e.add("Date of birth is required (format yyyy-MM-dd).");
        else if (dob.isAfter(LocalDate.now()))
            e.add("Date of birth cannot be in the future.");
        else if (dob.isBefore(LocalDate.now().minusYears(130)))
            e.add("Date of birth is not realistic.");
        if (emergency == null || emergency.isBlank())
            e.add("Emergency contact is required.");
        else if (!emergency.replaceAll("[^0-9]", "").matches("[0-9]{8,15}"))
            e.add("Emergency contact must include a valid phone number.");
        return e;
    }
}
