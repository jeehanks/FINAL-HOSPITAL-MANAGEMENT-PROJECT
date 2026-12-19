package model;

import exceptions.ValidationException;
import utils.IdGenerator;
import utils.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A medical test (blood test, X-ray...) requested during a consultation. */
public class TestRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String testName;
    private final LocalDateTime requestedAt;
    private TestStatus status;
    private String externalReference;

    public TestRequest(String testName) throws ValidationException {
        List<String> errors = new ArrayList<>();
        Validator.checkText(testName, "Test name", 100, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        this.id = IdGenerator.next("TST");
        this.testName = testName.trim();
        this.requestedAt = LocalDateTime.now();
        this.status = TestStatus.QUEUED;
        this.externalReference = "";
    }

    public void markSent(String reference) {
        this.status = TestStatus.SENT;
        this.externalReference = Validator.clean(reference);
    }

    public String getId() {
        return id;
    }

    public String getTestName() {
        return testName;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public TestStatus getStatus() {
        return status;
    }

    public String getExternalReference() {
        return externalReference;
    }

    @Override
    public String toString() {
        return testName + " [" + status + (externalReference.isEmpty() ? "" : ", ref " + externalReference) + "]";
    }
}
