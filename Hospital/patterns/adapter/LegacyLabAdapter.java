package patterns.adapter;

import exceptions.ExternalServiceException;

import java.io.IOException;
import java.util.Locale;

/**
 * ADAPTER pattern - the ADAPTER.
 * Makes LegacyLabApi look like a TestProvider:
 *  - converts TestOrder to the old parameters (patient text, test code array),
 *  - converts the handle to a reference string,
 *  - converts the old IOException to our ExternalServiceException.
 * Tomorrow we can write another adapter for a different laboratory
 * and nothing else in the system changes (Open/Closed Principle).
 */
public class LegacyLabAdapter implements TestProvider {
    private final LegacyLabApi api;

    public LegacyLabAdapter(LegacyLabApi api) {
        this.api = api;
    }

    @Override
    public String submit(TestOrder order) throws ExternalServiceException {
        try {
            String patientRef = "PAT:" + order.patientId() + "/DR:" + order.requestedByDoctorId();
            String code = order.testName().trim().toUpperCase(Locale.ROOT).replace(' ', '_');
            int handle = api.createLabOrder(patientRef, new String[]{code}, false);
            return api.orderNumber(handle);
        } catch (IOException e) {
            throw new ExternalServiceException("The laboratory system could not accept the order: " + e.getMessage(), e);
        }
    }
}
