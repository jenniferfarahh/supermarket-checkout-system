package supermarket.model.delivery;

/**
 * @author Jennifer Farah
 */
public class HeavyDelivery implements DeliveryStrategy {
    @Override
    public double computeCost(double weight, double distance, double cartTotal, DeliverySlot slot) {
        throw new IllegalArgumentException("Delivery over 50kg not supported");
    }
}
