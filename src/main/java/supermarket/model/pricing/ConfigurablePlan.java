package supermarket.model.pricing;

/** A manager-defined pricing plan used to satisfy the extensibility requirement R5b. */
/**
 * @author Jennifer Farah
 */
public class ConfigurablePlan implements PricingStrategy {
    private final String name;
    private final double annualFee;
    private final double itemDiscountPercent;
    private final double minimumBill;
    private final double deliveryDiscountPercent;

    public ConfigurablePlan(String name, double annualFee, double itemDiscountPercent,
                            double minimumBill, double deliveryDiscountPercent) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Plan name cannot be blank");
        if (!Double.isFinite(annualFee) || !Double.isFinite(minimumBill) || annualFee < 0 || minimumBill < 0) throw new IllegalArgumentException("Fees and minimum bill cannot be negative");
        if (!Double.isFinite(itemDiscountPercent) || !Double.isFinite(deliveryDiscountPercent)
                || itemDiscountPercent < 0 || itemDiscountPercent > 100
                || deliveryDiscountPercent < 0 || deliveryDiscountPercent > 100) {
            throw new IllegalArgumentException("Discount percentages must be between 0 and 100");
        }
        this.name = name;
        this.annualFee = annualFee;
        this.itemDiscountPercent = itemDiscountPercent;
        this.minimumBill = minimumBill;
        this.deliveryDiscountPercent = deliveryDiscountPercent;
    }

    @Override
    public double applyDiscount(double price) {
        if (price >= minimumBill) return price * (1.0 - itemDiscountPercent / 100.0);
        return price;
    }

    @Override
    public double applyDeliveryDiscount(double cost) {
        return cost * (1.0 - deliveryDiscountPercent / 100.0);
    }

    @Override public double getAnnualFee() { return annualFee; }
    public String getName() { return name; }
    public double getItemDiscountPercent() { return itemDiscountPercent; }
    public double getMinimumBill() { return minimumBill; }
    public double getDeliveryDiscountPercent() { return deliveryDiscountPercent; }

    @Override public String toString() { return name; }
}
