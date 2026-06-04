package supermarket.cli;

import supermarket.model.delivery.DeliverySlot;
import supermarket.model.delivery.DistanceCalculator;
import supermarket.model.item.Item;
import supermarket.model.payment.PaymentOutcome;
import supermarket.model.pricing.PricingStrategy;
import supermarket.model.register.CashRegister;
import supermarket.model.system.Supermarket;
import supermarket.model.user.Cashier;
import supermarket.model.user.Customer;
import supermarket.model.user.Manager;
import supermarket.model.user.User;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Jennifer Farah
 */
public class CLI {
    private final Supermarket supermarket;
    private User currentUser = null;

    public CLI(Supermarket supermarket) {
        if (supermarket == null) throw new IllegalArgumentException("Supermarket cannot be null");
        this.supermarket = supermarket;
    }

    public void run() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Supermarket Checkout System. Type 'help' for commands.");
        try {
            String line;
            while (true) {
                System.out.print(">> ");
                System.out.flush();
                line = reader.readLine();
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                processCommand(line);
            }
        } catch (IOException e) {
            System.out.println("[CLI] IO error: " + e.getMessage());
        }
    }

    public void processCommand(String line) {
        final List<String> parts;
        try {
            parts = tokenize(line);
        } catch (IllegalArgumentException e) {
            System.out.println("[CLI] Syntax error: " + e.getMessage());
            return;
        }
        if (parts.isEmpty()) return;
        String cmd = parts.get(0).toLowerCase();

        try {
            switch (cmd) {
                case "login" -> {
                    requireArgs(parts, 3, "login <username> <password>");
                    login(parts.get(1), parts.get(2));
                }
                case "logout" -> {
                    requireArgs(parts, 1, "logout");
                    logout();
                }
                case "setup" -> {
                    requireArgs(parts, 1, "setup");
                    if (currentUser == null) { System.out.println("[CLI] Not logged in."); return; }
                    if (!(currentUser instanceof Manager)) { System.out.println("[CLI] Only managers can run setup."); return; }
                    setup();
                }
                case "registercashier" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 5, "registerCashier <firstName> <lastName> <username> <password>");
                    registerCashier(parts.get(1), parts.get(2), parts.get(3), parts.get(4));
                }
                case "registercustomer" -> {
                    if (!requireRole(Manager.class)) return;
                    if (parts.size() < 6) throw new UsageException("registerCustomer <firstName> <lastName> <username> <address> <password>");
                    String address = join(parts, 4, parts.size() - 1);
                    registerCustomer(parts.get(1), parts.get(2), parts.get(3), address, parts.get(parts.size() - 1));
                }
                case "additem" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 6, "addItem <itemName> <categoryName> <unitPrice> <weight> <initialStock>");
                    supermarket.addItem(parts.get(1), parts.get(2), parseDouble(parts.get(3), "unit price"),
                            parseDouble(parts.get(4), "weight"), parseInt(parts.get(5), "initial stock"));
                }
                case "restock" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 3, "restock <itemName> <quantity>");
                    Item item = requireItem(parts.get(1));
                    supermarket.getInventory().restock(item, parseInt(parts.get(2), "quantity"));
                }
                case "setcategoricaldiscount", "setcategorydiscount" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 3, "setCategoryDiscount <categoryName> <discountPercent>");
                    supermarket.setCategoryDiscount(parts.get(1), parseDouble(parts.get(2), "discount"));
                }
                case "setlowstockthreshold" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 3, "setLowStockThreshold <itemName> <threshold>");
                    supermarket.setLowStockThreshold(parts.get(1), parseInt(parts.get(2), "threshold"));
                }
                case "settestcardbalance" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 3, "setTestCardBalance <cardNumber> <amount>");
                    supermarket.setTestCardBalance(parts.get(1), parseDouble(parts.get(2), "balance"));
                }
                case "defineplan", "addplan", "modifyplan" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 6, "definePlan <planName> <annualFee> <itemDiscountPct> <minimumBill> <deliveryDiscountPct>");
                    supermarket.definePlan(parts.get(1), parseDouble(parts.get(2), "annual fee"),
                            parseDouble(parts.get(3), "item discount"), parseDouble(parts.get(4), "minimum bill"),
                            parseDouble(parts.get(5), "delivery discount"));
                }
                case "subscribetoplan" -> {
                    if (!requireRole(Customer.class)) return;
                    requireArgs(parts, 2, "subscribeToPlan <planName>");
                    subscribeToPlan(parts.get(1));
                }
                case "setreceiptpreference" -> {
                    if (!requireRole(Customer.class)) return;
                    requireArgs(parts, 2, "setReceiptPreference <yes|no>");
                    String value = parts.get(1).toLowerCase();
                    if (!value.equals("yes") && !value.equals("no")) throw new IllegalArgumentException("Receipt preference must be yes or no");
                    ((Customer) currentUser).setTransactionReceiptRequested(value.equals("yes"));
                    System.out.println("[CLI] Transaction receipt preference set to: " + value);
                }
                case "startcheckout" -> {
                    if (!requireRole(Cashier.class)) return;
                    requireArgs(parts, 2, "startCheckout <customerUsername>");
                    startCheckout(parts.get(1));
                }
                case "scanitem" -> {
                    if (!requireRole(Cashier.class)) return;
                    requireArgs(parts, 3, "scanItem <itemName> <quantity>");
                    scanItem(parts.get(1), parseInt(parts.get(2), "quantity"));
                }
                case "computebill" -> {
                    if (!requireRole(Cashier.class)) return;
                    requireArgs(parts, 1, "computeBill");
                    computeBill();
                }
                case "requestdelivery" -> {
                    if (!requireRole(Customer.class)) return;
                    if (parts.size() < 2) throw new UsageException("requestDelivery <address>");
                    String addr = join(parts, 1, parts.size());
                    ((Customer) currentUser).requestDelivery(addr);
                    double dist = DistanceCalculator.estimate(addr);
                    System.out.printf("[CLI] Delivery requested to: %s (estimated %.0f km). Use selectDeliverySlot <id> to pick a time-slot.%n", addr, dist);
                }
                case "listdeliveryslots", "showdeliveryslots" -> {
                    requireArgs(parts, 1, "listDeliverySlots");
                    listDeliverySlots();
                }
                case "selectdeliveryslot" -> {
                    if (!requireRole(Customer.class)) return;
                    requireArgs(parts, 2, "selectDeliverySlot <slotId>");
                    selectDeliverySlot(parseInt(parts.get(1), "slot id"));
                }
                case "pay" -> {
                    if (!requireRole(Cashier.class)) return;
                    requireArgs(parts, 3, "pay <cardNumber> <pin>");
                    supermarket.getCashRegister().pay(parts.get(1), parts.get(2));
                }
                case "simulatepayment" -> {
                    if (!requireRole(Cashier.class)) return;
                    requireArgs(parts, 2, "simulatePayment <outcome>");
                    try {
                        PaymentOutcome outcome = PaymentOutcome.valueOf(parts.get(1).toUpperCase());
                        supermarket.getPos().simulateOutcome(outcome);
                        System.out.println("[CLI] Next payment will result in: " + outcome);
                    } catch (IllegalArgumentException e) {
                        System.out.println("[CLI] Unknown outcome: " + parts.get(1)
                                + ". Valid: SUCCESS, INSUFFICIENT_FUNDS, PIN_WRONG, AUTH_DENIED");
                    }
                }
                case "showinventory" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 1, "showInventory");
                    supermarket.getInventory().showStock();
                }
                case "showrevenue" -> {
                    if (!requireRole(Manager.class)) return;
                    requireArgs(parts, 1, "showRevenue");
                    System.out.printf("[Supermarket] Total revenue: €%.2f%n", supermarket.showRevenue());
                }
                case "runtest" -> {
                    requireArgs(parts, 2, "runTest <testScenario-file>");
                    runTest(parts.get(1));
                }
                case "help" -> {
                    requireArgs(parts, 1, "help");
                    help();
                }
                default -> System.out.println("[CLI] Unknown command: " + cmd + ". Type 'help' for commands.");
            }
        } catch (UsageException e) {
            System.out.println("Usage: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("[CLI] Invalid number format: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[CLI] Error: " + e.getMessage());
        }
    }

    public void login(String username, String password) {
        User user = supermarket.getUserByUsername(username);
        if (user == null) {
            System.out.println("[CLI] User not found: " + username);
            return;
        }
        if (!user.checkPassword(password)) {
            System.out.println("[CLI] Wrong password.");
            return;
        }
        currentUser = user;
        System.out.println("[CLI] Logged in as " + username + " (" + user.getClass().getSimpleName() + ")");
    }

    public void logout() {
        if (currentUser == null) {
            System.out.println("[CLI] Not logged in.");
            return;
        }
        System.out.println("[CLI] Logged out: " + currentUser.getUsername());
        currentUser = null;
    }

    public void setup() {
        supermarket.setup();
        currentUser = supermarket.getUserByUsername("ceo");
        System.out.println("[CLI] Default setup complete.");
    }

    /** Loads the initial configuration silently. */
    public void loadConfig(String filename) {
        java.io.PrintStream original = System.out;
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                processCommand(line);
            }
        } catch (IOException e) {
            System.setOut(original);
            System.out.println("[CLI] Cannot read config: " + filename + " — " + e.getMessage());
        } finally {
            System.setOut(original);
        }
    }

    /** Executes a scenario file and echoes each command. */
    public void runTest(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                System.out.println(">> " + line);
                processCommand(line);
            }
        } catch (IOException e) {
            System.out.println("[CLI] Cannot read file: " + filename + " — " + e.getMessage());
        }
    }

    private void registerCashier(String firstName, String lastName, String username, String password) {
        supermarket.registerCashier(firstName, lastName, username, password);
        System.out.println("[CLI] Cashier registered: " + username);
    }

    private void registerCustomer(String firstName, String lastName, String username, String address, String password) {
        Customer c = supermarket.registerCustomer(firstName, lastName, username, address, password);
        System.out.println("[CLI] Customer registered: " + username + " — test card "
                + ((supermarket.model.payment.CardPayment) c.getPayment()).getCardNumber() + " / PIN 0000");
    }

    private void subscribeToPlan(String planName) {
        Customer customer = (Customer) currentUser;
        PricingStrategy plan = supermarket.getPlanByName(planName);
        if (plan == null) {
            System.out.println("[CLI] Unknown plan: " + planName + ". Valid: " + String.join(", ", supermarket.getPlanNames()));
            return;
        }
        if (supermarket.subscribeCustomerToPlan(customer, plan)) {
            System.out.println("[CLI] " + customer.getUsername() + " subscribed to " + plan);
        }
    }

    private void startCheckout(String customerUsername) {
        User user = supermarket.getUserByUsername(customerUsername);
        if (user == null) {
            System.out.println("[CLI] Customer not found: " + customerUsername);
            return;
        }
        if (!(user instanceof Customer customer)) {
            System.out.println("[CLI] User is not a customer: " + customerUsername);
            return;
        }
        if (supermarket.getCashRegister().startCheckout(customer)) {
            System.out.println("[CLI] Checkout started for: " + customerUsername);
        }
    }

    private void scanItem(String itemName, int qty) {
        CashRegister register = supermarket.getCashRegister();
        if (register.getCurrentCart() == null) {
            System.out.println("[CLI] No active checkout. Use startCheckout first.");
            return;
        }
        Item item = requireItem(itemName);
        if (register.scanItem(item, qty)) {
            System.out.printf("[CLI] Scanned: %s x%d — unit price €%.2f%n", item.getName(), qty, item.getPrice());
        }
    }

    private void computeBill() {
        CashRegister register = supermarket.getCashRegister();
        if (register.getCurrentCart() == null) {
            System.out.println("[CLI] No active checkout.");
            return;
        }
        System.out.printf("[CLI] Bill: €%.2f%n", register.computeBill());
    }

    private void selectDeliverySlot(int idx) {
        DeliverySlot slot = supermarket.getSlotByIndex(idx);
        if (slot == null) {
            System.out.println("[CLI] Invalid slot id. Use listDeliverySlots to see available slots.");
            return;
        }
        ((Customer) currentUser).selectDeliverySlot(slot);
        System.out.printf("[CLI] Slot [%d] selected: %s%s%s%n", idx, slot.getTimeWindow(),
                slot.isPeakHour() ? " (PEAK, +20%)" : "",
                slot.isEcoFriendly() ? " (ECO-FRIENDLY route, -10% when in vicinity)" : "");
    }

    private Item requireItem(String itemName) {
        Item item = supermarket.getInventory().getItemByName(itemName);
        if (item == null) throw new IllegalArgumentException("Unknown item: " + itemName);
        return item;
    }

    private boolean requireRole(Class<?> roleClass) {
        if (currentUser == null) {
            System.out.println("[CLI] Not logged in.");
            return false;
        }
        if (!roleClass.isInstance(currentUser)) {
            System.out.println("[CLI] Access denied. Required role: " + roleClass.getSimpleName());
            return false;
        }
        return true;
    }

    public void help() {
        System.out.println("=== Supermarket CLI Commands ===");
        System.out.println("  login <username> <password>");
        System.out.println("  logout");
        System.out.println("  setup [manager]");
        System.out.println("  registerCashier <fn> <ln> <user> <pass> [manager]");
        System.out.println("  registerCustomer <fn> <ln> <user> <address> <pass> [manager]");
        System.out.println("  addItem <name> <category> <price> <weight> <stock> [manager]");
        System.out.println("  restock <itemName> <quantity> [manager]");
        System.out.println("  setCategoryDiscount <category> <pct> [manager]");
        System.out.println("  setLowStockThreshold <itemName> <threshold> [manager]");
        System.out.println("  setTestCardBalance <cardNumber> <amount> [manager, test support]");
        System.out.println("  definePlan <name> <fee> <itemPct> <minimumBill> <deliveryPct> [manager]");
        System.out.println("  subscribeToPlan <planName> [customer]");
        System.out.println("  setReceiptPreference <yes|no> [customer]");
        System.out.println("  requestDelivery <address> [customer]");
        System.out.println("  listDeliverySlots");
        System.out.println("  selectDeliverySlot <slotId> [customer]");
        System.out.println("  startCheckout <customerUsername> [cashier]");
        System.out.println("  scanItem <itemName> <quantity> [cashier]");
        System.out.println("  computeBill [cashier]");
        System.out.println("  pay <cardNumber> <pin> [cashier]");
        System.out.println("  simulatePayment <SUCCESS|INSUFFICIENT_FUNDS|PIN_WRONG|AUTH_DENIED> [cashier]");
        System.out.println("  showInventory [manager]");
        System.out.println("  showRevenue [manager]");
        System.out.println("  runTest <filename>");
        System.out.println("  help");
        System.out.println("Quoted arguments are supported, e.g. requestDelivery \"45 Suburb Lane\"");
        System.out.println("================================");
    }

    public void listDeliverySlots() {
        System.out.println("=== Delivery Slots ===");
        List<DeliverySlot> slots = supermarket.getDeliverySlots();
        for (int i = 0; i < slots.size(); i++) {
            DeliverySlot s = slots.get(i);
            String tags = "";
            if (s.isPeakHour()) tags += " [PEAK +20%]";
            if (s.isEcoFriendly()) tags += " [ECO route: " + (s.getEcoVicinityKeyword() == null ? "configured vicinity" : s.getEcoVicinityKeyword()) + "]";
            System.out.printf("  [%d] %-14s capacity remaining: %.0f kg%s%n", i, s.getTimeWindow(), s.getAvailableCapacity(), tags);
        }
        System.out.println("=====================");
    }

    public User getCurrentUser() { return currentUser; }

    private static int parseInt(String value, String label) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { throw new NumberFormatException(label + " must be an integer"); }
    }

    private static double parseDouble(String value, String label) {
        try {
            double result = Double.parseDouble(value);
            if (!Double.isFinite(result)) throw new NumberFormatException();
            return result;
        } catch (NumberFormatException e) {
            throw new NumberFormatException(label + " must be a finite number");
        }
    }

    private static void requireArgs(List<String> parts, int exactSize, String usage) {
        if (parts.size() != exactSize) throw new UsageException(usage);
    }

    private static String join(List<String> parts, int fromInclusive, int toExclusive) {
        return String.join(" ", parts.subList(fromInclusive, toExclusive));
    }

    /** Tokenises Linux-style commands with support for single and double quotes. */
    static List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        if (line == null) return tokens;
        StringBuilder current = new StringBuilder();
        char quote = 0;
        boolean escaping = false;
        boolean tokenStarted = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                current.append(c);
                tokenStarted = true;
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
                tokenStarted = true;
            } else if (quote != 0) {
                if (c == quote) quote = 0;
                else current.append(c);
                tokenStarted = true;
            } else if (c == '\'' || c == '"') {
                quote = c;
                tokenStarted = true;
            } else if (Character.isWhitespace(c)) {
                if (tokenStarted) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    tokenStarted = false;
                }
            } else {
                current.append(c);
                tokenStarted = true;
            }
        }
        if (escaping) current.append('\\');
        if (quote != 0) throw new IllegalArgumentException("unclosed quote");
        if (tokenStarted) tokens.add(current.toString());
        return tokens;
    }

    private static final class UsageException extends IllegalArgumentException {
        private UsageException(String message) { super(message); }
    }
}
