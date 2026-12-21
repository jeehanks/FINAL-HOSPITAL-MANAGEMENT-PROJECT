/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hospital.model.billing;

/**
 *
 * @author jehan
 */
public class PaidState implements InvoiceState {
        @Override
        public void addPayment(Invoice invoice, Payment payment) {
            throw new IllegalStateException("Invoice is already PAID");
        }



        @Override
        public void cancel(Invoice invoice) {
            throw new IllegalStateException("Cannot cancel a PAID invoice");
        }

        @Override
        public String name() {
            return "PAID";
        }
    }