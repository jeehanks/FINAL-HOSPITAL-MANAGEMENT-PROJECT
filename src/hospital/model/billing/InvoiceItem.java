package hospital.model.billing;

// Owner: Jehan
public class InvoiceItem implements java.io.Serializable {
    private String description;
    private int qty;
    private double unitPrice;

    public InvoiceItem(String description, int qty, double unitPrice) {
        this.description = description;
        this.qty = qty;
        this.unitPrice = unitPrice;
    }
    
    public double getAmountPrice(){
        return qty*unitPrice;
    }
}
