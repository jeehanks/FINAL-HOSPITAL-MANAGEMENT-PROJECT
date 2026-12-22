package hospital.model.billing;

import hospital.model.appointment.Appointment;
import hospital.persistence.Identifiable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Owner: Jehan
public class Invoice implements Identifiable, java.io.Serializable {
    private String id;
    private Appointment appointment;
    private InvoiceState state;
    private List<InvoiceItem> items;
    private List<Payment> payments = new ArrayList<>();
    private DiscountPolicy discountStrategy = new NoDiscountStrategy();

    public Invoice(InvoiceBuilder builder) {
        this.id = builder.getId();
        this.appointment = builder.getAppointment();
        this.items = new ArrayList<>(builder.getItems());
        this.state = new UnpaidState();
    }

    public void setDiscountStrategy(DiscountPolicy strategy) {
        this.discountStrategy = Objects.requireNonNull(strategy);
    }

    public double getDiscountAmount() {
        double subtotal = getSubtotal();
        double raw = discountStrategy.calculate(subtotal, this);
        return Math.max(0.0, Math.min(subtotal, raw));
    }

    public double getTotal() {
        return getSubtotal() - getDiscountAmount();
    }

    public double getSubtotal() {
        double subtotal = 0.0;
        for (InvoiceItem item : items) {
            subtotal += item.getAmountPrice();
        }
        return subtotal;
    }

    public double getPaid() {
        double paid = 0.0;
        for (Payment payment : payments) {
            if (payment != null) {
                paid += payment.getAmount();
            }
        }
        return paid;
    }

    public double getRemaining() {
        double remaining = 0.0;
        if (getTotal() > getPaid()) {
            remaining = getTotal() - getPaid();
            return remaining;
        } else {
            return 0.0;
        }
    }

    public void addPayment(Payment payment) {
        state.addPayment(this, payment);
    }

    // SETTERS & GETTERS

    @Override
    public String getId() {
        return this.id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public InvoiceState getState() {
        return state;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public void setState(InvoiceState state) {
        this.state = state;
    }

    public void setItems(List<InvoiceItem> items) {
        this.items = items;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    void recordPayment(Payment payment) {
        this.payments.add(payment);
    }
}