package supermarket.model.delivery;

/**
 * @author Jennifer Farah
 */
public class LightDelivery implements DeliveryStrategy {
    private static final double FIXED_COST = 15.0;

    @Override
    public double computeCost(double weight, double distance, double cartTotal, DeliverySlot slot) {
        double cost = FIXED_COST;
        if (slot != null) {
            if (slot.isPeakHour()) cost *= 1.20;
            if (slot.isEcoFriendly()) cost *= 0.90;
        }
        return cost;
    }
}
