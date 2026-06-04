package supermarket.model.observer;

import supermarket.model.item.Item;

/**
 * @author Jennifer Farah
 */
public interface Observable {
    void addObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers(Item item);
}
