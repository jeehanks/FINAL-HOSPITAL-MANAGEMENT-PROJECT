package hospital.service;

// Owner: Jehan

import hospital.model.appointment.Appointment;
import hospital.model.billing.Invoice;
import hospital.model.billing.InvoiceBuilder;
import hospital.model.billing.Payment;
import hospital.persistence.Repository;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class BillingManagement {
    private Repository<Invoice> repository;

    public BillingManagement(Repository<Invoice> repository) {
        this.repository = Objects.requireNonNull(repository, "repository required");
    }

    public Invoice generateInvoice(Appointment appointment) {
        Objects.requireNonNull(appointment, "appointment required");

        Invoice invoice = new InvoiceBuilder(UUID.randomUUID().toString(), appointment).build();
        repository.save(invoice);
        return invoice;
    }

    public boolean recordPayment(Invoice invoice, double amount, LocalDateTime date, String method) {
        if (invoice == null || amount <= 0.0 || Double.isNaN(amount) || Double.isInfinite(amount)
                || amount > invoice.getRemaining() + 0.005) {
            return false;
        }
        try {
            Payment payment = new Payment(amount, date, method);
            invoice.addPayment(payment);
            repository.save(invoice);
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    // SETTERS & GETTERS

    public void setRepository(Repository<Invoice> repository) {
        this.repository = repository;
    }

    public Repository<Invoice> getRepository() {
        return repository;
    }
}