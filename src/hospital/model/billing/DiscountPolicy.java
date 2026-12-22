package hospital.model.billing;

// Owner: Jehan
public interface DiscountPolicy extends java.io.Serializable {
   
    public  double calculate(double amount, Invoice invoice);
}
