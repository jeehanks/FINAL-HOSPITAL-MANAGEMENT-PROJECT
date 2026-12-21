package hospital.model.billing;

import hospital.model.appointment.Appointment;
import hospital.persistence.Identifiable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


// Owner: Jehan
public class Invoice implements Identifiable {
    private String id;
    private Appointment appointment;
    private InvoiceStatus status;
    private List<InvoiceItem> items;
    private Payment payment;
    private DiscountPolicy discountStrategy = new NoDiscountStrategy();

   public Invoice(InvoiceBuilder builder) {
   this.id = builder.getId();
   this.appointment = builder.getAppointment();
    this.items = new ArrayList<>(builder.getItems());
    this.status = InvoiceStatus.UNPAID;
}
    public void setDiscountStrategy(DiscountPolicy strategy) {
        if (status == InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot change discount on a PAID invoice");
        }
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
    
public double getSubtotal(){
    double subtotal = 0.0;
for (InvoiceItem item: items){
    subtotal += item.getAmountPrice();    
}
return subtotal;}

public double getPaid(){
    double paid = payment.getAmount();
 return paid;
}

public double getRemaining(){
    double remaining = 0.0;
    if (getTotal() > getPaid()){
 remaining = getTotal() - getPaid();
return remaining;}
    else return 0.0;}


public void addPayment(Payment payment){}

// SETTERS & GETTERS

    @Override
    public String getId() {
 return this.id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public void setItems(List<InvoiceItem> items) {
        this.items = items;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
    
}
