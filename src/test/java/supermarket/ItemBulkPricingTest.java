package supermarket;

import supermarket.model.item.*;
import supermarket.model.visitor.CategoryDiscountVisitor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for R3 (quantity-based pricing) and GenericItem (R6b). */
/**
 * @author Jennifer Farah
 */
@DisplayName("Item — Bulk pricing and category aliasing — Jennifer Farah")
class ItemBulkPricingTest {

    // ── Item.setBulkPricing / applyBulkDiscount ───────────────────────────────

    @Test void applyBulkDiscount_belowThreshold_noDiscount() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(5, 10.0);
        assertEquals(2.0, apple.applyBulkDiscount(2.0, 3), 0.001);
    }

    @Test void applyBulkDiscount_atThreshold_appliesDiscount() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(5, 10.0);
        assertEquals(1.8, apple.applyBulkDiscount(2.0, 5), 0.001);
    }

    @Test void applyBulkDiscount_aboveThreshold_appliesDiscount() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(5, 20.0);
        assertEquals(1.6, apple.applyBulkDiscount(2.0, 10), 0.001);
    }

    @Test void applyBulkDiscount_thresholdZero_noDiscountEver() {
        Dairy milk = new Dairy("Milk", 1.5, 1.0);
        // default threshold = 0 → disabled
        assertEquals(1.5, milk.applyBulkDiscount(1.5, 100), 0.001);
    }

    @Test void getBulkThreshold_defaultIsZero() {
        Meat beef = new Meat("Beef", 9.0, 0.8);
        assertEquals(0, beef.getBulkThreshold());
    }

    @Test void getBulkDiscountPct_defaultIsZero() {
        Meat beef = new Meat("Beef", 9.0, 0.8);
        assertEquals(0.0, beef.getBulkDiscountPct(), 0.001);
    }

    @Test void getBulkThreshold_afterSet() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(3, 15.0);
        assertEquals(3, apple.getBulkThreshold());
        assertEquals(15.0, apple.getBulkDiscountPct(), 0.001);
    }

    // ── Cart.applyVisitor with bulk discount ──────────────────────────────────

    @Test void cart_applyVisitor_appliesBulkDiscount() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(3, 10.0); // 10% off when 3+
        Cart cart = new Cart();
        cart.addItem(apple, 5);
        CategoryDiscountVisitor v = new CategoryDiscountVisitor();
        // 2.0 * 0.9 (bulk) * 5 = 9.0
        assertEquals(9.0, cart.applyVisitor(v), 0.001);
    }

    @Test void cart_applyVisitor_noBulkBelowThreshold() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(5, 10.0);
        Cart cart = new Cart();
        cart.addItem(apple, 3); // below threshold
        CategoryDiscountVisitor v = new CategoryDiscountVisitor();
        assertEquals(6.0, cart.applyVisitor(v), 0.001);
    }

    @Test void cart_applyVisitor_categoryAndBulkCombined() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        apple.setBulkPricing(3, 10.0); // 10% bulk off
        Cart cart = new Cart();
        cart.addItem(apple, 4);
        CategoryDiscountVisitor v = new CategoryDiscountVisitor();
        v.setDiscount("FruitVegetables", 20.0); // 20% category off
        // unit: 2.0 * 0.8 (category) = 1.6, then * 0.9 (bulk) = 1.44, * 4 = 5.76
        assertEquals(5.76, cart.applyVisitor(v), 0.001);
    }

    // ── GenericItem ───────────────────────────────────────────────────────────

    @Test void genericItem_getCategoryName() {
        GenericItem item = new GenericItem("Juice", 2.5, 0.3, "Beverages");
        assertEquals("Beverages", item.getCategoryName());
    }

    @Test void genericItem_getPrice() {
        GenericItem item = new GenericItem("Juice", 2.5, 0.3, "Beverages");
        assertEquals(2.5, item.getPrice(), 0.001);
    }

    @Test void genericItem_getWeight() {
        GenericItem item = new GenericItem("Juice", 2.5, 0.3, "Beverages");
        assertEquals(0.3, item.getWeight(), 0.001);
    }

    @Test void genericItem_getName() {
        GenericItem item = new GenericItem("Juice", 2.5, 0.3, "Beverages");
        assertEquals("Juice", item.getName());
    }

    @Test void genericItem_accept_noDiscount() {
        GenericItem item = new GenericItem("Tea", 1.5, 0.1, "Beverages");
        CategoryDiscountVisitor v = new CategoryDiscountVisitor();
        assertEquals(1.5, item.accept(v), 0.001);
    }

    @Test void genericItem_accept_withDiscount() {
        GenericItem item = new GenericItem("Tea", 2.0, 0.1, "Beverages");
        CategoryDiscountVisitor v = new CategoryDiscountVisitor();
        v.setDiscount("Beverages", 25.0);
        assertEquals(1.5, item.accept(v), 0.001);
    }

    @Test void genericItem_bulkPricing_works() {
        GenericItem item = new GenericItem("Soda", 3.0, 0.5, "Beverages");
        item.setBulkPricing(4, 10.0);
        assertEquals(2.7, item.applyBulkDiscount(3.0, 5), 0.001);
    }

    // ── Item.setPrice / toString ──────────────────────────────────────────────

    @Test void item_setPrice_updatesPrice() {
        FruitVegetables apple = new FruitVegetables("Apple", 1.5, 0.2);
        apple.setPrice(2.0);
        assertEquals(2.0, apple.getPrice(), 0.001);
    }

    @Test void item_toString_containsName() {
        FruitVegetables apple = new FruitVegetables("Apple", 1.5, 0.2);
        assertTrue(apple.toString().contains("Apple")); //true
        assertTrue(apple.toString().contains("1.50"));
    }

    @Test void cartLine_toString_containsNameAndSubtotal() {
        FruitVegetables apple = new FruitVegetables("Apple", 2.0, 0.2);
        CartLine line = new CartLine(apple, 3);
        assertTrue(line.toString().contains("Apple"));
        assertTrue(line.toString().contains("6.00"));
    }

    // ── Delivery.getters ─────────────────────────────────────────────────────

    @Test void delivery_getters_returnCorrectValues() {
        supermarket.model.delivery.DeliverySlot slot =
                new supermarket.model.delivery.DeliverySlot("08:00-10:00", 100, false, false);
        supermarket.model.delivery.Delivery d =
                supermarket.model.delivery.Delivery.create(5, 10, "Home", slot);
        assertEquals(5.0,   d.getWeight(), 0.001);
        assertEquals(10.0,  d.getDistance(), 0.001);
        assertEquals("Home", d.getAddress());
        assertSame(slot, d.getSlot());
        assertNotNull(d.getStrategy());
    }
}
