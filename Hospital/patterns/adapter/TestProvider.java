package patterns.adapter;

import exceptions.ExternalServiceException;

/**
 * ADAPTER pattern - the TARGET interface (what our code wants to use).
 * ConsultationService only knows this interface, never the real laboratory system.
 */
public interface TestProvider {

    /** Sends the order to the laboratory and returns the laboratory reference number. */
    String submit(TestOrder order) throws ExternalServiceException;
}
