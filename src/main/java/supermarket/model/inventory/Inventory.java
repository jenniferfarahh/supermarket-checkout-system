package supermarket.model.inventory;

import supermarket.model.item.Item;
import supermarket.model.observer.Observable;
import supermarket.model.observer.Observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author Jennifer Farah
 */
public class Inventory implements Observable {
    private final List<InventoryEntry> entries = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();

    public void addItem(Item item, int stock, int threshold) {
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        if (stock < 0) throw new IllegalArgumentException("Initial stock cannot be negative");
        if (threshold < 0) throw new IllegalArgumentException("Threshold cannot be negative");
        if (getEntryByName(item.getName()) != null) throw new IllegalArgumentException("Item already exists: " + item.getName());
        entries.add(new InventoryEntry(item, stock, threshold));
    }

    public void decrement(Item item, int qty) {
        InventoryEntry entry = requireEntry(item);
        boolean wasBelow = entry.isBelowThreshold();
        entry.decrement(qty);
        if (!wasBelow && entry.isBelowThreshold() && entry.isPerishable()) {
            notifyObservers(item);
        }
    }

    public void restock(Item item, int qty) {
        InventoryEntry entry = requireEntry(item);
        entry.increment(qty);
        System.out.println("[Inventory] Restocked " + item.getName() + " by " + qty + ". New stock: " + entry.getQuantity());
    }

    public void setThreshold(Item item, int threshold) {
        InventoryEntry entry = requireEntry(item);
        entry.setThreshold(threshold);
        System.out.println("[Inventory] Threshold for " + item.getName() + " set to " + threshold);
    }

    public boolean hasSufficientStock(Item item, int qty) {
        if (item == null || qty <= 0) return false;
        InventoryEntry entry = findEntry(item);
        return entry != null && entry.getQuantity() >= qty;
    }

    public Item getItemByName(String name) {
        if (name == null) return null;
        for (InventoryEntry e : entries) {
            if (e.getItem().getName().equalsIgnoreCase(name)) return e.getItem();
        }
        return null;
    }

    public InventoryEntry getEntryByName(String name) {
        if (name == null) return null;
        for (InventoryEntry e : entries) {
            if (e.getItem().getName().equalsIgnoreCase(name)) return e;
        }
        return null;
    }

    public List<InventoryEntry> getEntries() { return Collections.unmodifiableList(entries); }

    public void clear() { entries.clear(); }
    public void clearObservers() { observers.clear(); }

    public void showStock() {
        System.out.println("=== Inventory ===");
        for (InventoryEntry e : entries) {
            String flag = e.isBelowThreshold() ? " [LOW]" : "";
            System.out.printf("  %-20s qty=%-5d threshold=%-5d%s%n", e.getItem().getName(), e.getQuantity(), e.getThreshold(), flag);
        }
        System.out.println("=================");
    }

    private InventoryEntry requireEntry(Item item) {
        InventoryEntry entry = findEntry(item);
        if (entry == null) throw new IllegalArgumentException("Item not found: " + (item == null ? "null" : item.getName()));
        return entry;
    }

    private InventoryEntry findEntry(Item item) {
        if (item == null) return null;
        return getEntryByName(item.getName());
    }

    @Override
    public void addObserver(Observer o) {
        if (o == null) throw new IllegalArgumentException("Observer cannot be null");
        if (!observers.contains(o)) observers.add(o);
    }

    @Override public void removeObserver(Observer o) { observers.remove(o); }

    @Override
    public void notifyObservers(Item item) {
        InventoryEntry entry = findEntry(item);
        int qty = (entry != null) ? entry.getQuantity() : 0;
        for (Observer o : observers) o.update(item, qty);
    }
}
