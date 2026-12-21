package src.hospital.model.person;

import java.time.LocalDate;

/** Parameter object passed to StaffFactory so every role is built the same way. */
public record StaffData(String id, String name, String phone, String address, LocalDate dateOfBirth,
                        String username, String password) { }
