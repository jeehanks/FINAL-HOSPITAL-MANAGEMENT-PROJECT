package src.hospital.model;

public class Administrator extends Staff {
    private static final long serialVersionUID = 1L;
    public Administrator(StaffData d) { super(d); }
    @Override public Role getRole() { return Role.ADMIN; }
}
