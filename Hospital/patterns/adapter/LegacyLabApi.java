package patterns.adapter;

import java.io.IOException;

/**
 * ADAPTER pattern - the ADAPTEE.
 * This class pretends to be an old third-party laboratory library that we CANNOT change.
 * Its methods do not match our TestProvider interface (other names, other parameter types,
 * other error type). The adapter solves this.
 *
 * (It is a simulation: it only keeps a counter. Use setOnline(false) to test failures.)
 */
public class LegacyLabApi {
    private boolean online = true;
    private int counter = 1000;

    public void setOnline(boolean online) {
        this.online = online;
    }

    /** Old style API: patient reference text, array of test codes, urgent flag. Returns a handle. */
    public int createLabOrder(String patientRef, String[] testCodes, boolean urgent) throws IOException {
        if (!online) {
            throw new IOException("Laboratory system is offline");
        }
        if (patientRef == null || testCodes == null || testCodes.length == 0) {
            throw new IOException("Bad lab order");
        }
        return ++counter;
    }

    /** Converts the handle to the order number printed on the lab form. */
    public String orderNumber(int handle) {
        return "LAB" + handle;
    }
}
