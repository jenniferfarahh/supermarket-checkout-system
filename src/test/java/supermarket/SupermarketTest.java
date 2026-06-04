package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.system.Supermarket;
import supermarket.model.user.Cashier;
import supermarket.model.user.Customer;
import supermarket.model.user.Manager;
import supermarket.model.user.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("Supermarket — Singleton, setup and user management — Jennifer Farah")
class SupermarketTest {

    private Supermarket supermarket;

    @BeforeEach
    void setUp() {
        Supermarket.resetInstance();
        supermarket = Supermarket.getInstance();
        supermarket.setup();
    }

    @Test
    void singleton_sameInstance() {
        Supermarket s1 = Supermarket.getInstance();
        Supermarket s2 = Supermarket.getInstance();
        assertSame(s1, s2);
    }

    @Test
    void setup_defaultCashierExists() {
        User user = supermarket.getUserByUsername("cashier1");
        assertNotNull(user);
        assertInstanceOf(Cashier.class, user);
    }

    @Test
    void setup_defaultCustomerExists() {
        User user = supermarket.getUserByUsername("customer1");
        assertNotNull(user);
        assertInstanceOf(Customer.class, user);
    }

    @Test
    void setup_defaultManagerExists() {
        User user = supermarket.getUserByUsername("ceo");
        assertNotNull(user);
        assertInstanceOf(Manager.class, user);
    }

    @Test
    void setup_inventoryHasItems() {
        assertNotNull(supermarket.getInventory().getItemByName("Apple"));
        assertNotNull(supermarket.getInventory().getItemByName("Milk"));
        assertNotNull(supermarket.getInventory().getItemByName("Chicken"));
    }

    @Test
    void setup_initialRevenueIsZero() {
        assertEquals(0.0, supermarket.showRevenue(), 0.001);
    }

    @Test
    void registerCashier_addsToUserList() {
        supermarket.registerCashier("Jane", "Doe", "cashier2", "pass2");
        User u = supermarket.getUserByUsername("cashier2");
        assertNotNull(u);
        assertInstanceOf(Cashier.class, u);
    }

    @Test
    void registerCustomer_addsToUserList() {
        supermarket.registerCustomer("Bob", "Brown", "bob1", "addr1", "pass");
        User u = supermarket.getUserByUsername("bob1");
        assertNotNull(u);
        assertInstanceOf(Customer.class, u);
    }

    @Test
    void addRevenue_accumulatesCorrectly() {
        supermarket.addRevenue(100.0);
        supermarket.addRevenue(50.5);
        assertEquals(150.5, supermarket.showRevenue(), 0.001);
    }

    @Test
    void getUserByUsername_caseInsensitive() {
        assertNotNull(supermarket.getUserByUsername("CASHIER1"));
        assertNotNull(supermarket.getUserByUsername("cashier1"));
    }

    @Test
    void getUserByUsername_unknownReturnsNull() {
        assertNull(supermarket.getUserByUsername("nobody"));
    }

    @Test
    void isUsernameTaken_returnsTrueForExisting() {
        assertTrue(supermarket.isUsernameTaken("customer1"));
        assertFalse(supermarket.isUsernameTaken("newuser"));
    }

    @Test
    void addItem_addsToInventory() {
        supermarket.addItem("Spinach", "FruitVegetables", 2.50, 0.3, 20);
        assertNotNull(supermarket.getInventory().getItemByName("Spinach"));
    }

    @Test
    void addItem_unknownCategory_doesNotCrash() {
        assertDoesNotThrow(() -> supermarket.addItem("Widget", "Unknown", 1.0, 0.1, 10));
    }

    @Test
    void checkPassword_correctPassword() {
        User user = supermarket.getUserByUsername("cashier1");
        assertTrue(user.checkPassword("pass"));
        assertFalse(user.checkPassword("wrong"));
    }

    @Test
    void addItem_genericCategory_addedToInventory() {
        supermarket.addItem("Soda", "Beverages", 2.50, 0.5, 15);
        assertNotNull(supermarket.getInventory().getItemByName("Soda"));
    }

    @Test
    void getPos_notNull() {
        assertNotNull(supermarket.getPos());
    }

    @Test
    void getTas_notNull() {
        assertNotNull(supermarket.getTas());
    }

    @Test
    void getCategoryDiscountVisitor_notNull() {
        assertNotNull(supermarket.getCategoryDiscountVisitor());
    }

    @Test
    void getUsers_containsDefaultUsers() {
        assertFalse(supermarket.getUsers().isEmpty());
    }

    @Test
    void setCategoryDiscount_reflected() {
        supermarket.setCategoryDiscount("Dairy", 15.0);
        assertEquals(15.0, supermarket.getCategoryDiscountVisitor().getDiscount("dairy"), 0.001);
    }

    @Test
    void ceoExistsBeforeSetup() {
        Supermarket.resetInstance();
        Supermarket fresh = Supermarket.getInstance();
        assertNotNull(fresh.getUserByUsername("ceo"));
    }

    @Test
    void addItem_dairyCategory() {
        supermarket.addItem("Yogurt2", "dairy", 1.80, 0.25, 20);
        assertNotNull(supermarket.getInventory().getItemByName("Yogurt2"));
    }

    @Test
    void addItem_meatCategory() {
        supermarket.addItem("Lamb", "meat", 12.0, 1.0, 5);
        assertNotNull(supermarket.getInventory().getItemByName("Lamb"));
    }

    @Test
    void addItem_fruitAlias() {
        supermarket.addItem("Mango", "fruit", 3.0, 0.3, 10);
        assertNotNull(supermarket.getInventory().getItemByName("Mango"));
    }

    @Test
    void addItem_vegetablesAlias() {
        supermarket.addItem("Carrot", "vegetables", 0.80, 0.2, 30);
        assertNotNull(supermarket.getInventory().getItemByName("Carrot"));
    }

    @Test
    void setup_calledTwice_resetsRevenue() {
        supermarket.addRevenue(100.0);
        supermarket.setup();
        assertEquals(0.0, supermarket.showRevenue(), 0.001,
                "setup() must reset total revenue to zero");
    }

    @Test
    void setup_calledTwice_resetsInventory() {
        supermarket.addItem("Temp", "Beverages", 1.0, 0.1, 5);
        supermarket.setup();
        assertNull(supermarket.getInventory().getItemByName("Temp"),
                "setup() must clear items added after the previous setup");
    }
}
