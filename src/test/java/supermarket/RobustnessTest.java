package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.inventory.Inventory;
import supermarket.model.item.Dairy;
import supermarket.model.item.Item;
import supermarket.model.payment.CardPayment;
import supermarket.model.payment.PaymentOutcome;
import supermarket.model.pricing.PricingStrategy;
import supermarket.model.register.CashRegister;
import supermarket.model.system.Supermarket;
import supermarket.model.user.Customer;
import supermarket.model.visitor.CategoryDiscountVisitor;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the defensive and extensibility requirements most likely to be checked by external testers. */
/**
 * @author Jennifer Farah
 */
@DisplayName("Robustness — Defensive validation and extensibility — Jennifer Farah")
class RobustnessTest {
    private Supermarket sm;
    private CashRegister register;
    private Customer customer;
    private CardPayment card;

    @BeforeEach
    void setUp() {
        Supermarket.resetInstance();
        sm = Supermarket.getInstance();
        sm.setup();
        register = sm.getCashRegister();
        customer = (Customer) sm.getUserByUsername("customer1");
        card = (CardPayment) customer.getPayment();
    }

    @Test void unknownCard_isRejected() {
        register.startCheckout(customer);
        register.scanItem(sm.getInventory().getItemByName("Apple"), 1);
        assertFalse(register.pay("9999999999999999", "0000"));
    }

    @Test void otherCustomersRegisteredCard_isRejected() {
        Customer other = sm.registerCustomer("Bob", "Brown", "bob", "Home", "pass");
        CardPayment otherCard = (CardPayment) other.getPayment();
        register.startCheckout(customer);
        register.scanItem(sm.getInventory().getItemByName("Apple"), 1);
        assertFalse(register.pay(otherCard.getCardNumber(), otherCard.getPin()));
    }

    @Test void successfulPayment_debitsCustomerAndCreditsShop() {
        double customerBefore = sm.getTas().getCardBalance(card.getCardNumber());
        double shopBefore = sm.getTas().getShopBalance();
        register.startCheckout(customer);
        register.scanItem(sm.getInventory().getItemByName("Apple"), 2);
        assertTrue(register.pay(card.getCardNumber(), card.getPin()));
        assertEquals(customerBefore - 3.0, sm.getTas().getCardBalance(card.getCardNumber()), 0.001);
        assertEquals(shopBefore + 3.0, sm.getTas().getShopBalance(), 0.001);
    }

    @Test void realInsufficientFunds_isRejectedWithoutChangingInventory() {
        sm.setTestCardBalance(card.getCardNumber(), 1.0);
        Item beef = sm.getInventory().getItemByName("Beef");
        int before = sm.getInventory().getEntryByName("Beef").getQuantity();
        register.startCheckout(customer);
        register.scanItem(beef, 1);
        assertFalse(register.pay(card.getCardNumber(), card.getPin()));
        assertEquals(before, sm.getInventory().getEntryByName("Beef").getQuantity());
    }

    @Test void subscriptionFee_isChargedBeforePlanChanges() {
        PricingStrategy prime = sm.getPlanByName("prime");
        double balanceBefore = sm.getTas().getCardBalance(card.getCardNumber());
        double revenueBefore = sm.showRevenue();
        assertTrue(sm.subscribeCustomerToPlan(customer, prime));
        assertSame(prime, customer.getPlan());
        assertEquals(balanceBefore - prime.getAnnualFee(), sm.getTas().getCardBalance(card.getCardNumber()), 0.001);
        assertEquals(revenueBefore + prime.getAnnualFee(), sm.showRevenue(), 0.001);
    }

    @Test void subscriptionFeeFailure_keepsOldPlan() {
        PricingStrategy oldPlan = customer.getPlan();
        sm.setTestCardBalance(card.getCardNumber(), 1.0);
        assertFalse(sm.subscribeCustomerToPlan(customer, sm.getPlanByName("platinum")));
        assertSame(oldPlan, customer.getPlan());
    }

    @Test void customPlan_canBeDefinedAndUsed() {
        sm.definePlan("student", 10, 10, 0, 25);
        PricingStrategy plan = sm.getPlanByName("student");
        assertNotNull(plan);
        assertEquals(90.0, plan.applyDiscount(100.0), 0.001);
        assertEquals(75.0, plan.applyDeliveryDiscount(100.0), 0.001);
    }

    @Test void categoryAlias_fruitAndVegetablesWorks() {
        CategoryDiscountVisitor visitor = sm.getCategoryDiscountVisitor();
        sm.setCategoryDiscount("fruit-and-vegetables", 10);
        assertEquals(1.35, sm.getInventory().getItemByName("Apple").accept(visitor), 0.001);
    }

    @Test void invalidDiscount_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> sm.setCategoryDiscount("Dairy", 101));
        assertThrows(IllegalArgumentException.class, () -> sm.setCategoryDiscount("Dairy", -1));
    }

    @Test void invalidItemValues_areRejected() {
        assertThrows(IllegalArgumentException.class, () -> sm.addItem("Bad", "Dairy", -1, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> sm.addItem("Bad", "Dairy", 1, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> sm.addItem("Bad", "Dairy", 1, 1, -2));
    }

    @Test void invalidScanAndOverstock_areRejected() {
        register.startCheckout(customer);
        Item milk = sm.getInventory().getItemByName("Milk");
        assertFalse(register.scanItem(milk, -1));
        assertFalse(register.scanItem(milk, 9999));
        assertTrue(register.getCurrentCart().isEmpty());
    }

    @Test void inventoryThreshold_isConfigurable() {
        Inventory inventory = sm.getInventory();
        sm.setLowStockThreshold("Milk", 12);
        assertEquals(12, inventory.getEntryByName("Milk").getThreshold());
    }

    @Test void inventoryRejectsNegativeRestockAndOverDecrement() {
        Inventory inventory = new Inventory();
        Dairy milk = new Dairy("Milk", 1.2, 1.0);
        inventory.addItem(milk, 5, 2);
        assertThrows(IllegalArgumentException.class, () -> inventory.restock(milk, -1));
        assertThrows(IllegalArgumentException.class, () -> inventory.decrement(milk, 6));
        assertEquals(5, inventory.getEntryByName("Milk").getQuantity());
    }
    @Test void modifyingExistingPlan_updatesAlreadySubscribedCustomers() {
        customer.subscribeToPlan(sm.getPlanByName("prime"));
        sm.definePlan("prime", 60, 25, 0, 60);
        assertEquals(75.0, customer.getPlan().applyDiscount(100.0), 0.001);
        assertEquals(40.0, customer.getPlan().applyDeliveryDiscount(100.0), 0.001);
    }

    @Test void repeatedSetup_resetsCheckoutAndDefaultCardNumber() {
        register.startCheckout(customer);
        sm.setup();
        assertNull(register.getCurrentCart());
        Customer resetCustomer = (Customer) sm.getUserByUsername("customer1");
        assertEquals("4000000000000001", ((CardPayment) resetCustomer.getPayment()).getCardNumber());
    }

    @Test void nonFiniteValues_areRejected() {
        assertThrows(IllegalArgumentException.class, () -> sm.addItem("NaNPrice", "Dairy", Double.NaN, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> sm.setCategoryDiscount("Dairy", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> sm.setTestCardBalance(card.getCardNumber(), Double.POSITIVE_INFINITY));
    }

    @Test void simulatedFailure_doesNotDecrementInventory() {
        sm.getPos().simulateOutcome(PaymentOutcome.INSUFFICIENT_FUNDS);
        Item apple = sm.getInventory().getItemByName("Apple");
        int before = sm.getInventory().getEntryByName("Apple").getQuantity();
        register.startCheckout(customer);
        register.scanItem(apple, 3);
        register.pay("sim", "0");
        assertEquals(before, sm.getInventory().getEntryByName("Apple").getQuantity(),
                "Inventory must not be decremented after a simulated payment failure");
    }

}
