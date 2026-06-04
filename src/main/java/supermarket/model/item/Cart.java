package supermarket.model.item;

import supermarket.model.delivery.Delivery;
import supermarket.model.visitor.ShoppingCartVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author Jennifer Farah
 */
public class Cart {
    private final List<CartLine> lines = new ArrayList<>();
    private boolean deliveryRequested = false;
    private Delivery delivery = null;

    public void addItem(Item item, int qty) {
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than zero");
        for (CartLine line : lines) {
            if (line.getItem().getName().equalsIgnoreCase(item.getName())) {
                line.setQuantity(line.getQuantity() + qty);
                return;
            }
        }
        lines.add(new CartLine(item, qty));
    }

    public int getQuantityForItem(Item item) {
        if (item == null) return 0;
        for (CartLine line : lines) {
            if (line.getItem().getName().equalsIgnoreCase(item.getName())) return line.getQuantity();
        }
        return 0;
    }

    public boolean isEmpty() { return lines.isEmpty(); }

    public double computeTotal() {
        return lines.stream().mapToDouble(CartLine::getSubtotal).sum();
    }

    public double applyVisitor(ShoppingCartVisitor v) {
        if (v == null) throw new IllegalArgumentException("Visitor cannot be null");
        double total = 0;
        for (CartLine line : lines) {
            double unitPrice = line.getItem().accept(v);
            unitPrice = line.getItem().applyBulkDiscount(unitPrice, line.getQuantity());
            total += unitPrice * line.getQuantity();
        }
        return total;
    }

    public double getTotalWeight() {
        return lines.stream().mapToDouble(l -> l.getItem().getWeight() * l.getQuantity()).sum();
    }

    public List<CartLine> getLines() { return Collections.unmodifiableList(lines); }
    public boolean isDeliveryRequested() { return deliveryRequested; }
    public Delivery getDelivery() { return delivery; }

    public void setDelivery(Delivery d) {
        if (d == null) throw new IllegalArgumentException("Delivery cannot be null");
        this.delivery = d;
        this.deliveryRequested = true;
    }

    public void clearDelivery() {
        delivery = null;
        deliveryRequested = false;
    }

    public void clear() {
        lines.clear();
        clearDelivery();
    }
}
