package supermarket.model.delivery;

/**
 * @author Jennifer Farah
 */
public interface DeliveryStrategy {
    double computeCost(double weight, double distance, double cartTotal, DeliverySlot slot);
}
