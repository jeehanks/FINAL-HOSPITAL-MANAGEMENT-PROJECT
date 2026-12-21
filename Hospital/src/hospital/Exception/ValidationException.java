package com.hospital.exception;

/** Business rule violation (invalid data, duplicates, illegal state). */
public class ValidationException extends HospitalException {
    public ValidationException(String message) { super(message); }
}
