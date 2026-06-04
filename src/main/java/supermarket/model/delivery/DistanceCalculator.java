package supermarket.model.delivery;

/** Deterministic address-to-distance estimator used for reproducible tests. */
/**
 * @author Jennifer Farah
 */
public final class DistanceCalculator {
    private static final double MIN_KM = 3.0;
    private static final double RANGE_KM = 40.0;

    private DistanceCalculator() {}

    public static double estimate(String address) {
        if (address == null || address.isBlank()) throw new IllegalArgumentException("Address cannot be blank");
        int hash = Math.floorMod(address.hashCode(), (int) RANGE_KM);
        return MIN_KM + hash;
    }
}
