
package hospital.model.billing;

import hospital.model.appointment.Appointment;
import java.util.ArrayList;
import java.util.List;
import hospital.model.billing.Invoice;


/**
 *
 * @author jehan
 */
public class InvoiceBuilder {
    private final String id;
    private final Appointment appointment;
    private final List<InvoiceItem> items = new ArrayList<>();

    public InvoiceBuilder (String id, Appointment appointment) {
        this.id = id;
        this.appointment = appointment;
    }

    public InvoiceBuilder addItem(String description, int qty, double unitPrice) {
        items.add(new InvoiceItem(description, qty, unitPrice));
        return this;
    }

    public Invoice build() {
        return new Invoice(this);
    }

    // SETTERS & GETTERS 

    public String getId() {
        return id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }
    
    
}
