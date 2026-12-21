
package hospital.model.billing;

/**
 *
 * @author jehan
 */
public class CancelledState implements InvoiceState {
        @Override
        public void addPayment(Invoice invoice, Payment payment) {
            throw new IllegalStateException("Cannot pay a CANCELLED invoice");
        }

    
        @Override
        public void cancel(Invoice invoice) {
            // idempotent
        }

        @Override
        public String name() {
            return "CANCELLED";
        }
    }