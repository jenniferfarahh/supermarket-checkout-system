package supermarket.model.user;

import supermarket.model.item.Item;
import supermarket.model.observer.Observer;

/**
 * @author Jennifer Farah
 */
public class Manager extends User implements Observer {
    public Manager(String username, String password) {
        super(username, password);
    }

    @Override
    public void update(Item item, int quantity) {
        System.out.println("[Manager " + username + "] ALERT: Low stock on perishable item '"
                + item.getName() + "' — only " + quantity + " units left!");
    }
}
