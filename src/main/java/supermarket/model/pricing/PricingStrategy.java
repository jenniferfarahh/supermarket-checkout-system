package supermarket.model.pricing;

/**
 * @author Jennifer Farah
 */
public interface PricingStrategy {
    double applyDiscount(double price);
    double applyDeliveryDiscount(double cost);
    double getAnnualFee();
}
