package supermarket.model.system;

import supermarket.model.delivery.DeliverySlot;
import supermarket.model.inventory.Inventory;
import supermarket.model.item.Dairy;
import supermarket.model.item.FruitVegetables;
import supermarket.model.item.GenericItem;
import supermarket.model.item.Item;
import supermarket.model.item.Meat;
import supermarket.model.observer.Supplier;
import supermarket.model.payment.CardPayment;
import supermarket.model.pricing.ConfigurablePlan;
import supermarket.model.pricing.NormalPlan;
import supermarket.model.pricing.PlatinumPlan;
import supermarket.model.pricing.PricingStrategy;
import supermarket.model.pricing.PrimePlan;
import supermarket.model.register.CashRegister;
import supermarket.model.register.POS;
import supermarket.model.register.TAS;
import supermarket.model.user.Cashier;
import supermarket.model.user.Customer;
import supermarket.model.user.Manager;
import supermarket.model.user.User;
import supermarket.model.visitor.CategoryDiscountVisitor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Jennifer Farah
 */
public class Supermarket {
    public static final double DEFAULT_CUSTOMER_BALANCE = 10_000.0;

    private static Supermarket instance;

    private final List<User> users = new ArrayList<>();
    private final List<DeliverySlot> deliverySlots = new ArrayList<>();
    private final Map<String, PricingStrategy> plans = new LinkedHashMap<>();
    private double totalRevenue = 0.0;

    private final Inventory inventory;
    private final TAS tas;
    private final POS pos;
    private final CashRegister cashRegister;
    private final CategoryDiscountVisitor categoryDiscountVisitor;

    private Supermarket() {
        inventory = new Inventory();
        categoryDiscountVisitor = new CategoryDiscountVisitor();
        tas = new TAS();
        pos = new POS(tas);
        cashRegister = new CashRegister(pos, inventory, categoryDiscountVisitor, this);
        initialisePlans();

        // The CEO manager must always exist, even before setup() is called.
        Manager ceo = new Manager("ceo", "123456789");
        users.add(ceo);
        inventory.addObserver(ceo);
        initDeliverySlots();
    }

    public static Supermarket getInstance() {
        if (instance == null) instance = new Supermarket();
        return instance;
    }

    /** For testing: reset the singleton and ID counters. */
    public static void resetInstance() {
        instance = null;
        Customer.resetIdCounter();
    }

    public void setup() {
        cashRegister.endCheckout();
        pos.clearSimulation();
        Customer.resetIdCounter();
        users.clear();
        inventory.clear();
        inventory.clearObservers();
        categoryDiscountVisitor.clearDiscounts();
        tas.resetAccounts();
        totalRevenue = 0.0;
        initialisePlans();
        initDeliverySlots();

        Cashier cashier = new Cashier("John", "Doe", "cashier1", "pass");
        users.add(cashier);

        Customer customer = registerCustomer("Alice", "Smith", "customer1", "123 Main St", "pass");

        Manager manager = new Manager("ceo", "123456789");
        users.add(manager);
        inventory.addObserver(manager);
        inventory.addObserver(new Supplier("FreshSupply"));

        FruitVegetables apple = new FruitVegetables("Apple", 1.50, 0.2);
        FruitVegetables banana = new FruitVegetables("Banana", 0.80, 0.15);
        Dairy milk = new Dairy("Milk", 1.20, 1.0);
        Dairy cheese = new Dairy("Cheese", 4.50, 0.5);
        Meat chicken = new Meat("Chicken", 6.00, 1.5);
        Meat beef = new Meat("Beef", 9.00, 0.8);

        apple.setBulkPricing(5, 10);
        banana.setBulkPricing(6, 8);
        milk.setBulkPricing(3, 5);
        chicken.setBulkPricing(2, 8);

        inventory.addItem(apple, 100, 10);
        inventory.addItem(banana, 80, 10);
        inventory.addItem(milk, 50, 5);
        inventory.addItem(cheese, 30, 5);
        inventory.addItem(chicken, 20, 3);
        inventory.addItem(beef, 15, 3);

        // Explicit reference documents that the default customer's test card is bank-registered.
        if (!tas.isRegisteredCard(((CardPayment) customer.getPayment()).getCardNumber())) {
            throw new IllegalStateException("Default customer card was not registered");
        }
    }

    public Cashier registerCashier(String firstName, String lastName, String username, String password) {
        if (isUsernameTaken(username)) throw new IllegalArgumentException("Username already taken: " + username);
        Cashier c = new Cashier(firstName, lastName, username, password);
        users.add(c);
        return c;
    }

    public Customer registerCustomer(String firstName, String lastName, String username,
                                     String address, String password) {
        if (isUsernameTaken(username)) throw new IllegalArgumentException("Username already taken: " + username);
        Customer c = new Customer(firstName, lastName, username, address, password);
        users.add(c);
        CardPayment card = (CardPayment) c.getPayment();
        tas.registerCard(card.getCardNumber(), card.getPin(), DEFAULT_CUSTOMER_BALANCE);
        return c;
    }

    public void addItem(String name, String categoryName, double price, double weight, int initialStock) {
        if (inventory.getItemByName(name) != null) throw new IllegalArgumentException("Item already exists: " + name);
        if (initialStock < 0) throw new IllegalArgumentException("Initial stock cannot be negative");
        String normalized = CategoryDiscountVisitor.normalizeCategory(categoryName);
        Item item = switch (normalized) {
            case "dairy" -> new Dairy(name, price, weight);
            case "meat" -> new Meat(name, price, weight);
            case "fruitvegetables" -> new FruitVegetables(name, price, weight);
            default -> {
                System.out.println("[Supermarket] New category '" + categoryName + "' created on the fly (R6b).");
                yield new GenericItem(name, price, weight, categoryName);
            }
        };
        inventory.addItem(item, initialStock, 5);
        System.out.println("[Supermarket] Added item: " + name + " (" + categoryName + ")");
    }

    public void setCategoryDiscount(String category, double pct) {
        categoryDiscountVisitor.setDiscount(category, pct);
        System.out.println("[Supermarket] Set " + pct + "% discount for category: " + category);
    }

    public void setLowStockThreshold(String itemName, int threshold) {
        Item item = inventory.getItemByName(itemName);
        if (item == null) throw new IllegalArgumentException("Unknown item: " + itemName);
        inventory.setThreshold(item, threshold);
    }

    /** Test-support operation for reproducible real insufficient-funds scenarios. */
    public void setTestCardBalance(String cardNumber, double balance) {
        tas.setCardBalance(cardNumber, balance);
        System.out.printf("[Supermarket] Test card %s balance set to €%.2f%n", cardNumber, balance);
    }

    /** Manager-facing R5b operation: add or replace a plan without changing Java code. */
    public void definePlan(String name, double annualFee, double itemDiscountPercent,
                           double minimumBill, double deliveryDiscountPercent) {
        PricingStrategy plan = new ConfigurablePlan(name, annualFee, itemDiscountPercent, minimumBill, deliveryDiscountPercent);
        String key = name.toLowerCase();
        plans.put(key, plan);
        for (User user : users) {
            if (user instanceof Customer customer && planKey(customer.getPlan()).equals(key)) {
                customer.subscribeToPlan(plan);
            }
        }
        System.out.println("[Supermarket] Plan defined: " + name);
    }

    public PricingStrategy getPlanByName(String name) {
        if (name == null) return null;
        return plans.get(name.toLowerCase());
    }

    public List<String> getPlanNames() { return new ArrayList<>(plans.keySet()); }

    /** Charges the annual fee immediately; changes the plan only on success. */
    public boolean subscribeCustomerToPlan(Customer customer, PricingStrategy plan) {
        if (customer == null || plan == null) throw new IllegalArgumentException("Customer and plan are required");
        double fee = plan.getAnnualFee();
        if (fee > 0) {
            if (!(customer.getPayment() instanceof CardPayment card)) {
                System.out.println("[Supermarket] Subscription refused: customer has no bank card.");
                return false;
            }
            if (pos.readRegisteredCard(card.getCardNumber()) == null || !pos.verifyPIN(pos.getCurrentCard(), card.getPin())) {
                System.out.println("[Supermarket] Subscription refused: card validation failed.");
                return false;
            }
            if (!pos.requestAuthorisation(fee)) {
                System.out.println("[Supermarket] Subscription refused: annual fee payment not authorised.");
                return false;
            }
            addRevenue(fee);
            System.out.printf("[Supermarket] Annual fee of €%.2f charged.%n", fee);
        }
        customer.subscribeToPlan(plan);
        return true;
    }

    public void addRevenue(double amount) {
        if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("Revenue must be finite and non-negative");
        totalRevenue += amount;
    }

    public double showRevenue() { return totalRevenue; }

    public User getUserByUsername(String username) {
        if (username == null) return null;
        for (User u : users) if (u.getUsername().equalsIgnoreCase(username)) return u;
        return null;
    }

    public boolean isUsernameTaken(String username) { return getUserByUsername(username) != null; }


    private static String planKey(PricingStrategy plan) {
        if (plan instanceof NormalPlan) return "normal";
        if (plan instanceof PrimePlan) return "prime";
        if (plan instanceof PlatinumPlan) return "platinum";
        if (plan instanceof ConfigurablePlan configurable) return configurable.getName().toLowerCase();
        return plan.toString().toLowerCase();
    }

    private void initialisePlans() {
        plans.clear();
        plans.put("normal", new NormalPlan());
        plans.put("prime", new PrimePlan());
        plans.put("platinum", new PlatinumPlan());
    }

    /** R10: initialise daily two-hour slots with vehicle weight capacity. */
    private void initDeliverySlots() {
        deliverySlots.clear();
        deliverySlots.add(new DeliverySlot("08:00-10:00", 300, false, false));
        deliverySlots.add(new DeliverySlot("10:00-12:00", 300, true, false));
        deliverySlots.add(new DeliverySlot("12:00-14:00", 300, true, false));
        // A truck is already in the Pine vicinity during this slot.
        deliverySlots.add(new DeliverySlot("14:00-16:00", 300, false, true, "pine"));
        deliverySlots.add(new DeliverySlot("18:00-20:00", 300, true, false));
    }

    public List<DeliverySlot> getDeliverySlots() { return deliverySlots; }

    public DeliverySlot getSlotByIndex(int index) {
        if (index < 0 || index >= deliverySlots.size()) return null;
        return deliverySlots.get(index);
    }

    public DeliverySlot findAvailableSlot(double weight) {
        for (DeliverySlot s : deliverySlots) if (s.canFit(weight)) return s;
        return null;
    }

    public Inventory getInventory() { return inventory; }
    public CashRegister getCashRegister() { return cashRegister; }
    public TAS getTas() { return tas; }
    public CategoryDiscountVisitor getCategoryDiscountVisitor() { return categoryDiscountVisitor; }
    public List<User> getUsers() { return users; }
    public POS getPos() { return pos; }
}
