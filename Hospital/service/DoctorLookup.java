package service;

/**
 * WHAT MEMBER 3 NEEDS FROM MEMBER 2 (doctors).
 * Member 2's DoctorService should "implements DoctorLookup".
 */
public interface DoctorLookup {

    /** True only if the doctor exists AND is active. */
    boolean isActiveDoctor(String doctorId);

    /** Name of the doctor, or null if the doctor does not exist. */
    String doctorName(String doctorId);
}
