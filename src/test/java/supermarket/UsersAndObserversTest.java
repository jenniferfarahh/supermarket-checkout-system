package supermarket;

import supermarket.model.delivery.DeliverySlot;
import supermarket.model.item.Dairy;
import supermarket.model.item.Meat;
import supermarket.model.observer.Supplier;
import supermarket.model.payment.CardPayment;
import supermarket.model.payment.CashPayment;
import supermarket.model.pricing.*;
import supermarket.model.user.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for users, observers, payment classes and pricing getAnnualFee. */
/**
 * @author Jennifer Farah
 */
@DisplayName("Users and Observers — Roles, plans and notifications — Jennifer Farah")
class UsersAndObserversTest {

    private final ByteArrayOutputStream buf = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach void setUp() {
        Customer.resetIdCounter();
        originalOut = System.out;
        System.setOut(new PrintStream(buf));
    }
    @AfterEach void tearDown() { System.setOut(originalOut); }
    private String out() { return buf.toString(); }

    // ── Cashier ───────────────────────────────────────────────────────────────

    @Test void cashier_constructor_setsUsername() {
        Cashier c = new Cashier("Alice", "Wonder", "awonder", "secret");
        assertEquals("awonder", c.getUsername());
    }
    @Test void cashier_checkPassword_correct() {
        Cashier c = new Cashier("A", "B", "ab", "mypass");
        assertTrue(c.checkPassword("mypass"));
    }
    @Test void cashier_checkPassword_wrong() {
        Cashier c = new Cashier("A", "B", "ab", "mypass");
        assertFalse(c.checkPassword("wrong"));
    }

    // ── Manager (Observer) ────────────────────────────────────────────────────

    @Test void manager_update_printsAlert() {
        Manager m = new Manager("mgr", "pass");
        Meat chicken = new Meat("Chicken", 6.0, 1.5);
        m.update(chicken, 2);
        assertTrue(out().contains("ALERT") || out().contains("Low stock") || out().contains("Chicken"));
    }
    @Test void manager_checkPassword() {
        Manager m = new Manager("ceo", "secret");
        assertTrue(m.checkPassword("secret"));
        assertFalse(m.checkPassword("wrong"));
    }

    // ── Supplier (Observer) ───────────────────────────────────────────────────

    @Test void supplier_getName() {
        Supplier s = new Supplier("FreshCo");
        assertEquals("FreshCo", s.getName());
    }
    @Test void supplier_update_printsAlert() {
        Supplier s = new Supplier("FreshCo");
        Dairy milk = new Dairy("Milk", 1.2, 1.0);
        s.update(milk, 1);
        assertTrue(out().contains("FreshCo") || out().contains("Low stock") || out().contains("Milk"));
    }

    // ── Customer slot selection ───────────────────────────────────────────────

    @Test void customer_selectDeliverySlot_and_get() {
        Customer c = new Customer("Bob", "Smith", "bsmith", "home", "pass");
        DeliverySlot slot = new DeliverySlot("08:00-10:00", 100, false, false);
        c.selectDeliverySlot(slot);
        assertSame(slot, c.getPendingDeliverySlot());
    }
    @Test void customer_clearPendingDelivery_clearsSlot() {
        Customer c = new Customer("Bob", "Smith", "bsmith", "home", "pass");
        c.requestDelivery("somewhere");
        c.selectDeliverySlot(new DeliverySlot("10:00-12:00", 100, true, false));
        c.clearPendingDelivery();
        assertNull(c.getPendingDeliveryAddress());
        assertNull(c.getPendingDeliverySlot());
    }
    @Test void customer_getPendingDeliverySlot_nullByDefault() {
        Customer c = new Customer("Eve", "Jones", "ejones", "addr", "pass");
        assertNull(c.getPendingDeliverySlot());
    }
    @Test void customer_getters() {
        Customer c = new Customer("Jane", "Doe", "jdoe", "123 Street", "pw");
        assertEquals("Jane", c.getFirstName());
        assertEquals("Doe", c.getSurname());
        assertEquals("123 Street", c.getAddress());
        assertTrue(c.getCustomerID() > 0);
    }
    @Test void customer_getCart_notNull() {
        Customer c = new Customer("A", "B", "ab", "addr", "pw");
        assertNotNull(c.getCart());
    }
    @Test void customer_autoCard_generated() {
        Customer c = new Customer("X", "Y", "xy", "addr", "pw");
        assertNotNull(c.getPayment());
        assertInstanceOf(CardPayment.class, c.getPayment());
    }
    @Test void customer_setPaymentMethod() {
        Customer c = new Customer("X", "Y", "xy", "addr", "pw");
        CashPayment cash = new CashPayment();
        c.setPaymentMethod(cash);
        assertSame(cash, c.getPayment());
    }

    // ── Cashier getters ───────────────────────────────────────────────────────

    @Test void cashier_getFirstName() {
        Cashier c = new Cashier("Alice", "Wonder", "awonder", "secret");
        assertEquals("Alice", c.getFirstName());
    }
    @Test void cashier_getLastName() {
        Cashier c = new Cashier("Alice", "Wonder", "awonder", "secret");
        assertEquals("Wonder", c.getLastName());
    }

    // ── CashPayment ───────────────────────────────────────────────────────────

    @Test void cashPayment_payReturnsTrue() {
        CashPayment cp = new CashPayment();
        assertTrue(cp.pay(100.0));
    }

    // ── CardPayment ───────────────────────────────────────────────────────────

    @Test void cardPayment_getCardNumber() {
        CardPayment cp = new CardPayment("1234567890", "4321");
        assertEquals("1234567890", cp.getCardNumber());
    }
    @Test void cardPayment_getPin() {
        CardPayment cp = new CardPayment("1234567890", "4321");
        assertEquals("4321", cp.getPin());
    }
    @Test void cardPayment_payReturnsTrue() {
        CardPayment cp = new CardPayment("1234567890", "4321");
        assertTrue(cp.pay(50.0));
    }

    // ── PricingStrategy.getAnnualFee ─────────────────────────────────────────

    @Test void normalPlan_annualFeeIsZero() {
        assertEquals(0.0, new NormalPlan().getAnnualFee(), 0.001);
    }
    @Test void primePlan_annualFeeIs50() {
        assertEquals(50.0, new PrimePlan().getAnnualFee(), 0.001);
    }
    @Test void platinumPlan_annualFeeIs200() {
        assertEquals(200.0, new PlatinumPlan().getAnnualFee(), 0.001);
    }
    @Test void platinumPlan_applyDiscount() {
        assertEquals(70.0, new PlatinumPlan().applyDiscount(100.0), 0.001);
    }
    @Test void platinumPlan_deliveryIsFree() {
        assertEquals(0.0, new PlatinumPlan().applyDeliveryDiscount(50.0), 0.001);
    }
}
