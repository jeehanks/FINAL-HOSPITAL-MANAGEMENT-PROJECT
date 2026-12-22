package hospital.model.billing;

// Owner: Jehan
public class NoDiscountStrategy implements DiscountPolicy {

    @Override
    public double calculate(double amount, Invoice invoice) {
return 0.0;
    }

    
    
    
    
}
