package supermarket.model.pricing;

/**
 * @author Jennifer Farah
 */
public class PlatinumPlan implements PricingStrategy {
    public static final double ANNUAL_FEE = 200.0;
    private static final double DISCOUNT = 0.30;

    @Override
    public double applyDiscount(double price) {
        return price * (1.0 - DISCOUNT);
    }

    @Override
    public double applyDeliveryDiscount(double cost) {
        return 0.0;
    }

    @Override
    public double getAnnualFee() { return ANNUAL_FEE; }

    @Override
    public String toString() { return "PlatinumPlan"; }
}
