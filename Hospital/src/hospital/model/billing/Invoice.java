package hospital.model.billing;

import hospital.model.appointment.Appointment;
import hospital.persistence.Identifiable;
import java.util.ArrayList;
import java.util.List;


// Owner: Jehan
public class Invoice implements Identifiable {
    private String id;
    private Appointment appointment;
    private InvoiceStatus status;
    private List<InvoiceItem> items;

   public Invoice(InvoiceBuilder builder) {
   this.id = builder.getId();
   this.appointment = builder.getAppointment();
    this.items = new ArrayList<>(builder.getItems());
    this.status = InvoiceStatus.UNPAID;
}
    
    
public double getSubtotal(){}
public double getTotal(){}
public double getPaid(){}
public double getRemaining(){}
public void addPayment(Payment payment){}


    @Override
    public String getId() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
