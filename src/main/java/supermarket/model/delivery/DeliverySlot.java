package supermarket.model.delivery;

/**
 * @author Jennifer Farah
 */
public class DeliverySlot {
    private final String timeWindow;
    private double availableCapacity;
    private final boolean isPeakHour;
    private final boolean isEcoFriendly;
    private final String ecoVicinityKeyword;

    public DeliverySlot(String timeWindow, double availableCapacity, boolean isPeakHour, boolean isEcoFriendly) {
        this(timeWindow, availableCapacity, isPeakHour, isEcoFriendly, null);
    }

    /** Optional ecoVicinityKeyword documents the area where a truck is already nearby. */
    public DeliverySlot(String timeWindow, double availableCapacity, boolean isPeakHour,
                        boolean isEcoFriendly, String ecoVicinityKeyword) {
        if (timeWindow == null || timeWindow.isBlank()) throw new IllegalArgumentException("Time window cannot be blank");
        if (!Double.isFinite(availableCapacity) || availableCapacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
        this.timeWindow = timeWindow;
        this.availableCapacity = availableCapacity;
        this.isPeakHour = isPeakHour;
        this.isEcoFriendly = isEcoFriendly;
        this.ecoVicinityKeyword = ecoVicinityKeyword == null ? null : ecoVicinityKeyword.toLowerCase();
    }

    public String getTimeWindow() { return timeWindow; }
    public double getAvailableCapacity() { return availableCapacity; }
    public boolean isPeakHour() { return isPeakHour; }
    public boolean isEcoFriendly() { return isEcoFriendly; }
    public String getEcoVicinityKeyword() { return ecoVicinityKeyword; }

    public boolean isEcoFriendlyFor(String address) {
        if (!isEcoFriendly) return false;
        return ecoVicinityKeyword == null || ecoVicinityKeyword.isBlank()
                || (address != null && address.toLowerCase().contains(ecoVicinityKeyword));
    }

    public boolean canFit(double weight) {
        return Double.isFinite(weight) && weight > 0 && availableCapacity + 1e-9 >= weight;
    }

    public void book(double weight) {
        if (!Double.isFinite(weight) || weight <= 0) throw new IllegalArgumentException("Booked weight must be greater than zero");
        if (!canFit(weight)) throw new IllegalArgumentException("Delivery slot capacity exceeded");
        availableCapacity -= weight;
    }
}
