
package hospital.model.billing;

/**
 *
 * @author jehan
 */
public class ConstantDiscountStrategy implements DiscountPolicy {
    private double discount;

   public ConstantDiscountStrategy(double discount, Invoice invoice) {
        if (discount > invoice.getSubtotal()) {
            throw new IllegalArgumentException("discount must be less than the subtotal.");
        }
        this.discount = discount;
    }
   
    @Override
    public double calculate(double amount, Invoice invoice) {
        return invoice.getSubtotal() - discount;
    }
    
    
    
}
