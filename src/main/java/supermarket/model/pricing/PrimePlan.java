package supermarket.model.pricing;

/**
 * @author Jennifer Farah
 */
public class PrimePlan implements PricingStrategy {
    public static final double ANNUAL_FEE = 50.0;
    private static final double THRESHOLD = 50.0;
    private static final double DISCOUNT = 0.20;

    @Override
    public double applyDiscount(double price) {
        if (price >= THRESHOLD) {
            return price * (1.0 - DISCOUNT);
        }
        return price;
    }

    @Override
    public double applyDeliveryDiscount(double cost) {
        return cost * 0.5;
    }

    @Override
    public double getAnnualFee() { return ANNUAL_FEE; }

    @Override
    public String toString() { return "PrimePlan"; }
}
