package supermarket.model.item;

/**
 * @author Jennifer Farah
 */
public class CartLine {
    private final Item item;
    private int quantity;

    public CartLine(Item item, int quantity) {
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        this.item = item;
        this.quantity = quantity;
    }

    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return item.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return item.getName() + " x" + quantity + " = €" + String.format(java.util.Locale.US, "%.2f", getSubtotal());
    }
}
