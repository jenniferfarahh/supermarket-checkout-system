package supermarket.model.observer;

import supermarket.model.item.Item;

/**
 * @author Jennifer Farah
 */
public interface Observer {
    void update(Item item, int quantity);
}
