/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hospital.model.billing;

/**
 *
 * @author jehan
 * 
 * 
 */
public  class PartiallyPaidState implements InvoiceState {
        @Override
        public void addPayment(Invoice invoice, Payment payment) {
            invoice.recordPayment(payment);
            if (invoice.getPaid() >= invoice.getTotal() - 0.005) {
                invoice.setState(new PaidState());
            }
        }


        @Override
        public void cancel(Invoice invoice) {
            throw new IllegalStateException("Cannot cancel an invoice with payments");
        }

        @Override
        public String name() {
            return "PARTIALLY_PAID";
        }
    }