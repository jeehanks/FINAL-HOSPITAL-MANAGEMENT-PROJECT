
package hospital.model.billing;

/**
 *
 * @author jehan
 */
public class UnpaidState implements InvoiceState {
        @Override
        public void addPayment(Invoice invoice, Payment payment) {
            invoice.recordPayment(payment);
            if (invoice.getPaid() >= invoice.getTotal() - 0.005) {
                invoice.setState(new PaidState());
            } else if (invoice.getPaid() > 0.0) {
                invoice.setState(new PartiallyPaidState());
            }
        }



        @Override
        public void cancel(Invoice invoice) {
            invoice.setState(new CancelledState());
        }

        @Override
        public String name() {
            return "UNPAID";
        }
    }