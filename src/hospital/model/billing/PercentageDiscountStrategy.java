package hospital.model.billing;

// Owner: Jehan
public class PercentageDiscountStrategy implements DiscountPolicy {
private double rate;

   public PercentageDiscountStrategy(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("rate must be between 0 and 1");
        }
        this.rate = rate;
    }

    @Override
    public double calculate(double amount, Invoice invoice) {
        return invoice.getSubtotal() * rate;
    }
    
}
