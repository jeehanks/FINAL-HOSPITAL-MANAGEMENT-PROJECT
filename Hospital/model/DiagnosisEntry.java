package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A diagnosis together with where and when it was made. Used for "previous diagnoses" lists. */
public record DiagnosisEntry(String consultationId, String doctorId, Diagnosis diagnosis, LocalDateTime date)
        implements Serializable {
}
