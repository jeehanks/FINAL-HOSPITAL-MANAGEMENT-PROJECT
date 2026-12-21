package hospital.service;

// Owner: Jehan

import hospital.model.billing.Invoice;
import hospital.persistence.Repository;

public class BillingManagement {
    private Repository<Invoice> repository;
    
    
    public Invoice generateInvoice(Appointment appointment){}
    
    public  boolean recordPayment(Invoice invoice, double amount){}
    
    // SETTERS & GETTERS 

    public void setRepository(Repository<Invoice> repository) {
        this.repository = repository;
    }

    public Repository<Invoice> getRepository() {
        return repository;
    }
    
}
