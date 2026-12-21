package hospital.model.person;

public enum Role {
    ADMIN("Administrator"), RECEPTIONIST("Receptionist"), DOCTOR("Doctor"), PHARMACIST("Pharmacist"),
    ACCOUNTANT("Accountant");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
