package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.inventory.Inventory;
import supermarket.model.item.*;
import supermarket.model.payment.CardPayment;
import supermarket.model.payment.PaymentOutcome;
import supermarket.model.pricing.NormalPlan;
import supermarket.model.pricing.PlatinumPlan;
import supermarket.model.pricing.PrimePlan;
import supermarket.model.register.CashRegister;
import supermarket.model.system.Supermarket;
import supermarket.model.user.Customer;
import supermarket.model.visitor.CategoryDiscountVisitor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("CashRegister — Billing, discounts and payment — Jennifer Farah")
class CashRegisterTest {

    private Supermarket supermarket;
    private CashRegister register;
    private Inventory inventory;
    private CategoryDiscountVisitor visitor;
    private Customer customer;
    private String customerCardNumber;
    private String customerPin;

    @BeforeEach
    void setUp() {
        Supermarket.resetInstance();
        supermarket = Supermarket.getInstance();
        supermarket.setup();

        register = supermarket.getCashRegister();
        inventory = supermarket.getInventory();
        visitor = supermarket.getCategoryDiscountVisitor();

        customer = (Customer) supermarket.getUserByUsername("customer1");
        customerCardNumber = ((CardPayment) customer.getPayment()).getCardNumber();
        customerPin = ((CardPayment) customer.getPayment()).getPin();
    }

    @Test
    void computeBill_normalPlan_noCategoryDiscount() {
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 2 * 1.50 = 3.00
        double bill = register.computeBill();
        assertEquals(3.0, bill, 0.001);
    }

    @Test
    void computeBill_withCategoryDiscount() {
        visitor.setDiscount("FruitVegetables", 10.0);
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 2 * 1.50 * 0.9 = 2.70
        double bill = register.computeBill();
        assertEquals(2.7, bill, 0.001);
    }

    @Test
    void computeBill_primePlan_discountAboveThreshold() {
        customer.subscribeToPlan(new PrimePlan());
        register.startCheckout(customer);
        Item beef = inventory.getItemByName("Beef");
        register.scanItem(beef, 7); // 7 * 9.0 = 63.0 >= 50 → 63 * 0.8 = 50.4
        double bill = register.computeBill();
        assertEquals(50.4, bill, 0.001);
    }

    @Test
    void computeBill_primePlan_noDiscountBelowThreshold() {
        customer.subscribeToPlan(new PrimePlan());
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 2 * 1.5 = 3.0 < 50 → no discount
        double bill = register.computeBill();
        assertEquals(3.0, bill, 0.001);
    }

    @Test
    void computeBill_platinumPlan_always30PercentOff() {
        customer.subscribeToPlan(new PlatinumPlan());
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 2 * 1.5 = 3.0 * 0.7 = 2.1
        double bill = register.computeBill();
        assertEquals(2.1, bill, 0.001);
    }

    @Test
    void computeBill_withDelivery_normalPlan() {
        customer.requestDelivery("Test Address");
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // total = 3.0, weight = 0.4kg < 10 and distance=10 < 30 → LightDelivery
        // LightDelivery = 15.0, NormalPlan pays full
        double bill = register.computeBill();
        assertEquals(18.0, bill, 0.001);
    }

    @Test
    void computeBill_withDelivery_primePlan_50PercentDeliveryCost() {
        customer.subscribeToPlan(new PrimePlan());
        customer.requestDelivery("Test Address");
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 3.0 < 50 → no item discount
        // delivery = 15.0, prime pays 50% = 7.5
        double bill = register.computeBill();
        assertEquals(10.5, bill, 0.001);
    }

    @Test
    void computeBill_withDelivery_platinumPlan_freeDelivery() {
        customer.subscribeToPlan(new PlatinumPlan());
        customer.requestDelivery("Test Address");
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 3.0 * 0.7 = 2.1, delivery = 0
        double bill = register.computeBill();
        assertEquals(2.1, bill, 0.001);
    }

    @Test
    void pay_success_decrementInventory() {
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        int before = inventory.getEntryByName("Apple").getQuantity();
        register.scanItem(apple, 2);
        boolean result = register.pay(customerCardNumber, customerPin);
        assertTrue(result);
        assertEquals(before - 2, inventory.getEntryByName("Apple").getQuantity());
    }

    @Test
    void pay_simulatedFailure_insufficientFunds() {
        supermarket.getPos().simulateOutcome(PaymentOutcome.INSUFFICIENT_FUNDS);
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 1);
        boolean result = register.pay(customerCardNumber, customerPin);
        assertFalse(result);
    }

    @Test
    void pay_wrongPin_fails() {
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 1);
        boolean result = register.pay(customerCardNumber, "9999"); // wrong PIN
        assertFalse(result);
    }

    @Test
    void pay_success_clearsCart() {
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 1);
        register.pay(customerCardNumber, customerPin);
        assertNull(register.getCurrentCart()); // cart cleared after successful pay
    }

    @Test
    void pay_success_addsRevenue() {
        double revenueBefore = supermarket.showRevenue();
        register.startCheckout(customer);
        Item apple = inventory.getItemByName("Apple");
        register.scanItem(apple, 2); // 3.0
        register.pay(customerCardNumber, customerPin);
        assertEquals(revenueBefore + 3.0, supermarket.showRevenue(), 0.001);
    }
}
