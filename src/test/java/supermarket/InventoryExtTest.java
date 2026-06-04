package supermarket;

import supermarket.model.inventory.Inventory;
import supermarket.model.item.*;
import supermarket.model.observer.Observer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Extra coverage for Inventory branches not hit by InventoryTest. */
/**
 * @author Jennifer Farah
 */
@DisplayName("Inventory — Threshold display and observer trigger — Jennifer Farah")
class InventoryExtTest {

    private Inventory inventory;
    private Meat chicken;

    @BeforeEach void setUp() {
        inventory = new Inventory();
        chicken = new Meat("Chicken", 6.0, 1.5);
        inventory.addItem(chicken, 10, 3);
    }

    @Test void decrement_unknownItem_isRejected() {
        Meat phantom = new Meat("Phantom", 1.0, 0.1);
        assertThrows(IllegalArgumentException.class, () -> inventory.decrement(phantom, 1));
    }

    @Test void restock_unknownItem_isRejected() {
        FruitVegetables ghost = new FruitVegetables("Ghost", 1.0, 0.1);
        assertThrows(IllegalArgumentException.class, () -> inventory.restock(ghost, 5));
    }

    @Test void getEntryByName_unknownItem_returnsNull() {
        assertNull(inventory.getEntryByName("DoesNotExist"));
    }

    @Test void removeObserver_removesCorrectly() {
        List<String> log = new ArrayList<>();
        Observer obs = (item, qty) -> log.add(item.getName());
        inventory.addObserver(obs);
        inventory.removeObserver(obs);
        inventory.decrement(chicken, 8); // would trigger if observer still present
        assertEquals(0, log.size());
    }

    @Test void showStock_doesNotThrow() {
        assertDoesNotThrow(() -> inventory.showStock());
    }

    @Test void decrement_moreThanStock_isRejectedAndStockUnchanged() {
        assertThrows(IllegalArgumentException.class, () -> inventory.decrement(chicken, 100));
        assertEquals(10, inventory.getEntryByName("Chicken").getQuantity());
    }

    @Test void notifyObservers_withNoObservers_doesNotThrow() {
        inventory.clearObservers();
        assertDoesNotThrow(() -> inventory.decrement(chicken, 8));
    }

    @Test void getEntries_returnsAllEntries() {
        inventory.addItem(new Dairy("Milk", 1.2, 1.0), 5, 2);
        assertEquals(2, inventory.getEntries().size());
    }

    @Test void showStock_showsLowFlag_whenBelowThreshold() {
        // Decrement chicken below threshold (10 - 8 = 2 < 3) → [LOW] shown
        inventory.decrement(chicken, 8);
        // Just verify no exception; the [LOW] branch is executed
        assertDoesNotThrow(() -> inventory.showStock());
    }

    @Test void notifyObservers_itemNotInInventory_quantityZero() {
        // Call notifyObservers directly with an item not in inventory → qty defaults to 0
        List<Integer> quantities = new java.util.ArrayList<>();
        inventory.addObserver((item, qty) -> quantities.add(qty));
        Meat phantom = new Meat("Phantom", 1.0, 0.1);
        // notifyObservers is public (Observable interface) — covers the entry==null branch
        inventory.notifyObservers(phantom);
        assertEquals(1, quantities.size());
        assertEquals(0, (int) quantities.get(0));
    }
}
