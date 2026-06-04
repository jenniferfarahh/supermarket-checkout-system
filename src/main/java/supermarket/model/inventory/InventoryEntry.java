package supermarket.model.inventory;

import supermarket.model.item.Dairy;
import supermarket.model.item.Item;
import supermarket.model.item.Meat;

/**
 * @author Jennifer Farah
 */
public class InventoryEntry {
    private final Item item;
    private int quantity;
    private int threshold;

    public InventoryEntry(Item item, int quantity, int threshold) {
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        if (quantity < 0) throw new IllegalArgumentException("Stock cannot be negative");
        if (threshold < 0) throw new IllegalArgumentException("Threshold cannot be negative");
        this.item = item;
        this.quantity = quantity;
        this.threshold = threshold;
    }

    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }
    public int getThreshold() { return threshold; }

    public void setThreshold(int threshold) {
        if (threshold < 0) throw new IllegalArgumentException("Threshold cannot be negative");
        this.threshold = threshold;
    }

    public void decrement(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        if (qty > quantity) throw new IllegalArgumentException("Insufficient stock for " + item.getName());
        this.quantity -= qty;
    }

    public void increment(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        this.quantity += qty;
    }

    public boolean isBelowThreshold() {
        return quantity < threshold;
    }

    public boolean isPerishable() {
        return item instanceof Meat || item instanceof Dairy;
    }
}
