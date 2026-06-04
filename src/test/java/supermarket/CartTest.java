package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.item.*;
import supermarket.model.visitor.CategoryDiscountVisitor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("Cart — Item accumulation and totals — Jennifer Farah")
class CartTest {

    private Cart cart;
    private FruitVegetables apple;
    private Dairy milk;
    private Meat chicken;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        apple = new FruitVegetables("Apple", 2.0, 0.2);
        milk = new Dairy("Milk", 1.5, 1.0);
        chicken = new Meat("Chicken", 8.0, 1.5);
    }

    @Test
    void cartLine_getSubtotal() {
        CartLine line = new CartLine(apple, 3);
        assertEquals(6.0, line.getSubtotal(), 0.001);
    }

    @Test
    void cartLine_getSubtotal_singleItem() {
        CartLine line = new CartLine(milk, 1);
        assertEquals(1.5, line.getSubtotal(), 0.001);
    }

    @Test
    void cart_computeTotal_emptyCart() {
        assertEquals(0.0, cart.computeTotal(), 0.001);
    }

    @Test
    void cart_computeTotal_multipleItems() {
        cart.addItem(apple, 2);
        cart.addItem(milk, 3);
        // 2*2.0 + 3*1.5 = 4.0 + 4.5 = 8.5
        assertEquals(8.5, cart.computeTotal(), 0.001);
    }

    @Test
    void cart_addItem_mergesExistingItem() {
        cart.addItem(apple, 2);
        cart.addItem(apple, 3);
        assertEquals(1, cart.getLines().size());
        assertEquals(5, cart.getLines().get(0).getQuantity());
    }

    @Test
    void cart_getTotalWeight() {
        cart.addItem(apple, 2);   // 2 * 0.2 = 0.4
        cart.addItem(chicken, 1); // 1 * 1.5 = 1.5
        assertEquals(1.9, cart.getTotalWeight(), 0.001);
    }

    @Test
    void cart_applyVisitor_noDiscount() {
        CategoryDiscountVisitor visitor = new CategoryDiscountVisitor();
        cart.addItem(apple, 2);
        cart.addItem(milk, 1);
        // 2*2.0 + 1*1.5 = 5.5
        assertEquals(5.5, cart.applyVisitor(visitor), 0.001);
    }

    @Test
    void cart_applyVisitor_withCategoryDiscount() {
        CategoryDiscountVisitor visitor = new CategoryDiscountVisitor();
        visitor.setDiscount("FruitVegetables", 50.0); // 50% off fruits
        cart.addItem(apple, 2); // 2 * 2.0 * 0.5 = 2.0
        cart.addItem(milk, 1);  // 1 * 1.5 * 1.0 = 1.5
        assertEquals(3.5, cart.applyVisitor(visitor), 0.001);
    }

    @Test
    void cart_clear_resetsState() {
        cart.addItem(apple, 2);
        cart.clear();
        assertEquals(0, cart.getLines().size());
        assertFalse(cart.isDeliveryRequested());
        assertNull(cart.getDelivery());
    }

    @Test
    void cart_setDelivery_setsFlag() {
        supermarket.model.delivery.DeliverySlot slot =
                new supermarket.model.delivery.DeliverySlot("10:00-12:00", 100, false, false);
        supermarket.model.delivery.Delivery delivery =
                supermarket.model.delivery.Delivery.create(5, 10, "Test St", slot);
        cart.setDelivery(delivery);
        assertTrue(cart.isDeliveryRequested());
        assertNotNull(cart.getDelivery());
    }
}
