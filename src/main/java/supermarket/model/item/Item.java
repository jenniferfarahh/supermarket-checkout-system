package supermarket.model.item;

import supermarket.model.visitor.ShoppingCartVisitor;

/**
 * @author Jennifer Farah
 */
public abstract class Item {
    private final String name;
    private double price;
    private final double weight;

    // R3: bulk pricing — 0 = disabled
    private int bulkThreshold = 0;
    private double bulkDiscountPct = 0.0;

    protected Item(String name, double price, double weight) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Item name cannot be blank");
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Item price must be greater than zero");
        if (!Double.isFinite(weight) || weight <= 0) throw new IllegalArgumentException("Item weight must be greater than zero");
        this.name = name;
        this.price = price;
        this.weight = weight;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Item price must be greater than zero");
        this.price = price;
    }
    public double getWeight() { return weight; }
    public int getBulkThreshold() { return bulkThreshold; }
    public double getBulkDiscountPct() { return bulkDiscountPct; }

    /** R3: configure a quantity-based discount (e.g. 5+ units → 10% off). */
    public void setBulkPricing(int threshold, double discountPct) {
        if (threshold <= 0) throw new IllegalArgumentException("Bulk threshold must be greater than zero");
        if (!Double.isFinite(discountPct) || discountPct < 0 || discountPct > 100) throw new IllegalArgumentException("Bulk discount must be between 0 and 100");
        this.bulkThreshold = threshold;
        this.bulkDiscountPct = discountPct;
    }

    /** R3: returns unitPrice after applying the bulk discount if qty qualifies. */
    public double applyBulkDiscount(double unitPrice, int qty) {
        if (!Double.isFinite(unitPrice) || unitPrice < 0) throw new IllegalArgumentException("Unit price cannot be negative");
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        if (bulkThreshold > 0 && qty >= bulkThreshold) {
            return unitPrice * (1.0 - bulkDiscountPct / 100.0);
        }
        return unitPrice;
    }

    public abstract double accept(ShoppingCartVisitor v);

    @Override
    public String toString() {
        return name + " (€" + String.format(java.util.Locale.US, "%.2f", price) + ", " + weight + "kg)";
    }
}
