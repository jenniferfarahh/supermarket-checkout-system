package supermarket.model.observer;

import supermarket.model.item.Item;

/**
 * @author Jennifer Farah
 */
public class Supplier implements Observer {
    private final String name;

    public Supplier(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    @Override
    public void update(Item item, int quantity) {
        System.out.println("[Supplier " + name + "] Low stock alert: " + item.getName()
                + " has " + quantity + " units remaining. Restocking needed.");
    }
}
