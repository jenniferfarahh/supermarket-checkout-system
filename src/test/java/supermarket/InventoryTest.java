package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.inventory.Inventory;
import supermarket.model.inventory.InventoryEntry;
import supermarket.model.item.Dairy;
import supermarket.model.item.FruitVegetables;
import supermarket.model.item.Meat;
import supermarket.model.observer.Observer;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("Inventory — Stock management and Observer pattern — Jennifer Farah")
class InventoryTest {

    private Inventory inventory;
    private Meat chicken;
    private Dairy milk;
    private FruitVegetables apple;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();
        chicken = new Meat("Chicken", 6.0, 1.5);
        milk = new Dairy("Milk", 1.2, 1.0);
        apple = new FruitVegetables("Apple", 1.5, 0.2);

        inventory.addItem(chicken, 10, 3);
        inventory.addItem(milk, 10, 3);
        inventory.addItem(apple, 10, 3);
    }

    @Test
    void inventoryEntry_isBelowThreshold_falseWhenAbove() {
        InventoryEntry entry = inventory.getEntryByName("Chicken");
        assertNotNull(entry);
        assertFalse(entry.isBelowThreshold());
    }

    @Test
    void inventoryEntry_isBelowThreshold_trueWhenBelow() {
        InventoryEntry entry = inventory.getEntryByName("Chicken");
        entry.decrement(8); // 10 - 8 = 2 < 3
        assertTrue(entry.isBelowThreshold());
    }

    @Test
    void inventoryEntry_isPerishable_trueForMeat() {
        InventoryEntry entry = inventory.getEntryByName("Chicken");
        assertTrue(entry.isPerishable());
    }

    @Test
    void inventoryEntry_isPerishable_trueForDairy() {
        InventoryEntry entry = inventory.getEntryByName("Milk");
        assertTrue(entry.isPerishable());
    }

    @Test
    void inventoryEntry_isPerishable_falseForFruitVeg() {
        InventoryEntry entry = inventory.getEntryByName("Apple");
        assertFalse(entry.isPerishable());
    }

    @Test
    void inventory_decrement_triggersObserver_forPerishableBelowThreshold() {
        List<String> notifications = new ArrayList<>();
        Observer obs = (item, qty) -> notifications.add(item.getName());
        inventory.addObserver(obs);

        inventory.decrement(chicken, 8); // 10 - 8 = 2 < 3, perishable
        assertEquals(1, notifications.size());
        assertEquals("Chicken", notifications.get(0));
    }

    @Test
    void inventory_decrement_doesNotTriggerObserver_forFruitVeg() {
        List<String> notifications = new ArrayList<>();
        Observer obs = (item, qty) -> notifications.add(item.getName());
        inventory.addObserver(obs);

        inventory.decrement(apple, 8); // below threshold but NOT perishable
        assertEquals(0, notifications.size());
    }

    @Test
    void inventory_decrement_doesNotTriggerObserver_aboveThreshold() {
        List<String> notifications = new ArrayList<>();
        Observer obs = (item, qty) -> notifications.add(item.getName());
        inventory.addObserver(obs);

        inventory.decrement(chicken, 5); // 10 - 5 = 5 >= 3, no notification
        assertEquals(0, notifications.size());
    }

    @Test
    void inventory_decrement_triggersObserver_forDairy() {
        List<String> notifications = new ArrayList<>();
        Observer obs = (item, qty) -> notifications.add(item.getName());
        inventory.addObserver(obs);

        inventory.decrement(milk, 8); // 10 - 8 = 2 < 3, perishable dairy
        assertEquals(1, notifications.size());
        assertEquals("Milk", notifications.get(0));
    }

    @Test
    void inventory_restock_increasesQuantity() {
        InventoryEntry entry = inventory.getEntryByName("Chicken");
        int before = entry.getQuantity();
        inventory.restock(chicken, 5);
        assertEquals(before + 5, entry.getQuantity());
    }

    @Test
    void inventory_getItemByName_caseFolding() {
        assertNotNull(inventory.getItemByName("chicken"));
        assertNotNull(inventory.getItemByName("CHICKEN"));
        assertNull(inventory.getItemByName("unknown"));
    }

    @Test
    void inventory_multipleObservers_allNotified() {
        List<String> log1 = new ArrayList<>();
        List<String> log2 = new ArrayList<>();
        inventory.addObserver((item, qty) -> log1.add(item.getName()));
        inventory.addObserver((item, qty) -> log2.add(item.getName()));

        inventory.decrement(chicken, 8);
        assertEquals(1, log1.size());
        assertEquals(1, log2.size());
    }
}
