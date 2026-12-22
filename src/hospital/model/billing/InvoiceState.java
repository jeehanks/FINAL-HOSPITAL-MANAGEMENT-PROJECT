package hospital.model.billing;

// Owner: Jehan
public  interface InvoiceState extends java.io.Serializable {
        void addPayment(Invoice invoice, Payment payment);
        void cancel(Invoice invoice);
        String name();
    }
