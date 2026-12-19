package model;

/** Life of a medical test request. */
public enum TestStatus {
    /** Saved in our system, but the laboratory system could not be reached yet. */
    QUEUED,
    /** Accepted by the laboratory system. */
    SENT
}
