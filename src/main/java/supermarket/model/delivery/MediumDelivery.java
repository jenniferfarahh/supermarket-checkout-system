package supermarket.model.delivery;

/**
 * @author Jennifer Farah
 */
public class MediumDelivery implements DeliveryStrategy {
    private final double fixedCost;
    private final double percentage;

    public MediumDelivery(double fixedCost, double percentage) {
        this.fixedCost = fixedCost;
        this.percentage = percentage;
    }

    public MediumDelivery() {
        this(20.0, 0.05);
    }

    @Override
    public double computeCost(double weight, double distance, double cartTotal, DeliverySlot slot) {
        double cost = fixedCost + percentage * cartTotal;
        if (slot != null) {
            if (slot.isPeakHour()) cost *= 1.20;
            if (slot.isEcoFriendly()) cost *= 0.90;
        }
        return cost;
    }
}
