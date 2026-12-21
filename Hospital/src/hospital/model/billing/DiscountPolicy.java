package hospital.model.billing;

// Owner: Jehan
public interface DiscountPolicy {
   
    public  double calculate(double amount, Invoice invoice);
}
