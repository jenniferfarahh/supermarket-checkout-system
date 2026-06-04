package supermarket.model.pricing;

/**
 * @author Jennifer Farah
 */
public class NormalPlan implements PricingStrategy {
    @Override
    public double applyDiscount(double price) {
        return price;
    }

    @Override
    public double applyDeliveryDiscount(double cost) {
        return cost;
    }

    @Override
    public double getAnnualFee() { return 0.0; }

    @Override
    public String toString() { return "NormalPlan"; }
}
