package supermarket.model.delivery;

/**
 * @author Jennifer Farah
 */
public class Delivery {
    private final double weight;
    private final double distance;
    private final String address;
    private final DeliveryStrategy strategy;
    private final DeliverySlot slot;

    private Delivery(double weight, double distance, String address, DeliveryStrategy strategy, DeliverySlot slot) {
        this.weight = weight;
        this.distance = distance;
        this.address = address;
        this.strategy = strategy;
        this.slot = slot;
    }

    public static Delivery create(double weight, double distance, String address, DeliverySlot slot) {
        if (!Double.isFinite(weight) || weight <= 0) throw new IllegalArgumentException("Delivery weight must be greater than zero");
        if (!Double.isFinite(distance) || distance < 0) throw new IllegalArgumentException("Delivery distance cannot be negative");
        if (address == null || address.isBlank()) throw new IllegalArgumentException("Delivery address cannot be blank");
        DeliveryStrategy strategy;
        if (weight > 50) strategy = new HeavyDelivery();
        else if (weight >= 10 || distance >= 30) strategy = new MediumDelivery();
        else strategy = new LightDelivery();
        return new Delivery(weight, distance, address, strategy, slot);
    }

    public double computeCost(double cartTotal) {
        double cost = strategy.computeCost(weight, distance, cartTotal, slot);
        // If the slot is marked eco-friendly for a specific vicinity, only apply
        // the eco reduction when the customer address is actually in that vicinity.
        if (slot != null && slot.isEcoFriendly() && !slot.isEcoFriendlyFor(address)) {
            cost /= 0.90; // reverse the strategy's generic eco reduction
        }
        return cost;
    }

    public double getWeight() { return weight; }
    public double getDistance() { return distance; }
    public String getAddress() { return address; }
    public DeliverySlot getSlot() { return slot; }
    public DeliveryStrategy getStrategy() { return strategy; }
}
