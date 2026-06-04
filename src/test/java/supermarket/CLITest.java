package supermarket;

import supermarket.cli.CLI;
import supermarket.model.system.Supermarket;
import supermarket.model.user.Customer;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CLI.processCommand() — covers every command branch.
 * System.out is redirected so assertions can check printed messages.
 */
/**
 * @author Jennifer Farah
 */
@DisplayName("CLI — Command parsing and role access — Jennifer Farah")
class CLITest {

    private CLI cli;
    private Supermarket sm;
    private final ByteArrayOutputStream buf = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        System.setOut(new PrintStream(buf));
        Supermarket.resetInstance();
        sm = Supermarket.getInstance();
        sm.setup();
        cli = new CLI(sm);
        buf.reset(); // discard setup noise
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private String out() { return buf.toString(); }
    private void cmd(String c) { cli.processCommand(c); }

    // ── helpers ──────────────────────────────────────────────────────────────
    private void loginManager()  { cmd("login ceo 123456789"); buf.reset(); }
    private void loginCashier()  { cmd("login cashier1 pass");  buf.reset(); }
    private void loginCustomer() { cmd("login customer1 pass"); buf.reset(); }

    // ── unknown / empty ───────────────────────────────────────────────────────
    @Test void unknownCommand_printsError() {
        cmd("foobar");
        assertTrue(out().contains("Unknown command"));
    }
    @Test void emptyParts_noException() {
        assertDoesNotThrow(() -> cmd("   "));
    }

    // ── help ──────────────────────────────────────────────────────────────────
    @Test void help_noLoginRequired() {
        cmd("help");
        assertTrue(out().contains("login"));
        assertTrue(out().contains("logout"));
    }
    @Test void noArgumentCommands_rejectExtraArguments() {
        cmd("help extra");
        assertTrue(out().contains("Usage"));
        buf.reset();
        loginManager();
        cmd("showRevenue extra");
        assertTrue(out().contains("Usage"));
    }

    // ── login ─────────────────────────────────────────────────────────────────
    @Test void login_success() {
        cmd("login ceo 123456789");
        assertTrue(out().contains("Logged in as ceo"));
    }
    @Test void login_wrongPassword() {
        cmd("login ceo wrongpass");
        assertTrue(out().contains("Wrong password"));
    }
    @Test void login_unknownUser() {
        cmd("login nobody pass");
        assertTrue(out().contains("User not found"));
    }
    @Test void login_missingArgs_printsUsage() {
        cmd("login ceo");
        assertTrue(out().contains("Usage"));
    }
    @Test void login_setsCurrentUser() {
        cmd("login ceo 123456789");
        assertNotNull(cli.getCurrentUser());
    }

    // ── logout ────────────────────────────────────────────────────────────────
    @Test void logout_whenLoggedIn() {
        loginManager();
        cmd("logout");
        assertTrue(out().contains("Logged out"));
        assertNull(cli.getCurrentUser());
    }
    @Test void logout_whenNotLoggedIn() {
        cmd("logout");
        assertTrue(out().contains("Not logged in"));
    }

    // ── setup ─────────────────────────────────────────────────────────────────
    @Test void setup_asManager_succeeds() {
        loginManager();
        cmd("setup");
        assertTrue(out().contains("Default setup complete"));
    }
    @Test void setup_notLoggedIn_denied() {
        cmd("setup");
        assertTrue(out().contains("Not logged in"));
    }
    @Test void setup_asCashier_denied() {
        loginCashier();
        cmd("setup");
        assertTrue(out().contains("Only managers"));
    }

    // ── registerCashier ───────────────────────────────────────────────────────
    @Test void registerCashier_asManager_succeeds() {
        loginManager();
        cmd("registerCashier Jane Doe jdoe passX");
        assertTrue(out().contains("Cashier registered"));
    }
    @Test void registerCashier_duplicateUsername() {
        loginManager();
        cmd("registerCashier Jane Doe cashier1 pass");
        assertTrue(out().contains("already taken"));
    }
    @Test void registerCashier_notLoggedIn_denied() {
        cmd("registerCashier A B c d");
        assertTrue(out().contains("Not logged in"));
    }
    @Test void registerCashier_missingArgs_printsUsage() {
        loginManager();
        cmd("registerCashier Jane Doe");
        assertTrue(out().contains("Usage"));
    }

    // ── registerCustomer ──────────────────────────────────────────────────────
    @Test void registerCustomer_asManager_succeeds() {
        loginManager();
        cmd("registerCustomer Bob Brown bbrown Home pass");
        assertTrue(out().contains("Customer registered"));
    }
    @Test void registerCustomer_duplicateUsername() {
        loginManager();
        cmd("registerCustomer Bob Brown customer1 Home pass");
        assertTrue(out().contains("already taken"));
    }
    @Test void registerCustomer_missingArgs_printsUsage() {
        loginManager();
        cmd("registerCustomer Bob Brown");
        assertTrue(out().contains("Usage"));
    }

    // ── addItem ───────────────────────────────────────────────────────────────
    @Test void addItem_knownCategory() {
        loginManager();
        cmd("addItem Spinach FruitVegetables 1.50 0.3 20");
        assertTrue(out().contains("Added item"));
    }
    @Test void addItem_unknownCategory_createdOnTheFly() {
        loginManager();
        cmd("addItem Widget Gadgets 9.99 0.5 10");
        assertTrue(out().contains("on the fly") || out().contains("Added item") || out().contains("Gadgets"));
    }
    @Test void addItem_invalidNumber_printsError() {
        loginManager();
        cmd("addItem Apple FruitVegetables notANumber 0.2 10");
        assertTrue(out().contains("Invalid number") || out().toLowerCase().contains("number"));
    }
    @Test void addItem_missingArgs_printsUsage() {
        loginManager();
        cmd("addItem Apple");
        assertTrue(out().contains("Usage"));
    }
    @Test void addItem_notLoggedIn_denied() {
        cmd("addItem Apple FruitVegetables 1.0 0.2 10");
        assertTrue(out().contains("Not logged in"));
    }

    // ── restock ───────────────────────────────────────────────────────────────
    @Test void restock_knownItem_succeeds() {
        loginManager();
        cmd("restock Apple 10");
        assertTrue(out().contains("Restocked"));
    }
    @Test void restock_unknownItem() {
        loginManager();
        cmd("restock Phantom 5");
        assertTrue(out().contains("Unknown item"));
    }
    @Test void restock_invalidQty() {
        loginManager();
        cmd("restock Apple abc");
        assertTrue(out().contains("Invalid quantity") || out().toLowerCase().contains("invalid"));
    }
    @Test void restock_missingArgs_printsUsage() {
        loginManager();
        cmd("restock Apple");
        assertTrue(out().contains("Usage"));
    }
    @Test void restock_notLoggedIn_denied() {
        cmd("restock Apple 5");
        assertTrue(out().contains("Not logged in"));
    }

    // ── setCategoryDiscount ───────────────────────────────────────────────────
    @Test void setCategoryDiscount_asManager() {
        loginManager();
        cmd("setCategoryDiscount Dairy 10");
        assertTrue(out().contains("discount") || out().contains("Dairy"));
    }
    @Test void setCategoryDiscount_invalidValue() {
        loginManager();
        cmd("setCategoryDiscount Dairy nope");
        assertTrue(out().contains("Invalid discount") || out().toLowerCase().contains("invalid"));
    }
    @Test void setCategoryDiscount_missingArgs_printsUsage() {
        loginManager();
        cmd("setCategoryDiscount Dairy");
        assertTrue(out().contains("Usage"));
    }
    @Test void setCategoryDiscount_notLoggedIn_denied() {
        cmd("setCategoryDiscount Dairy 10");
        assertTrue(out().contains("Not logged in"));
    }

    // ── subscribeToPlan ───────────────────────────────────────────────────────
    @Test void subscribeToPlan_prime_asCustomer() {
        loginCustomer();
        cmd("subscribeToPlan prime");
        assertTrue(out().contains("prime") || out().contains("Prime"));
    }
    @Test void subscribeToPlan_platinum_asCustomer() {
        loginCustomer();
        cmd("subscribeToPlan platinum");
        assertTrue(out().contains("platinum") || out().contains("Platinum"));
    }
    @Test void subscribeToPlan_normal_asCustomer() {
        loginCustomer();
        cmd("subscribeToPlan normal");
        assertTrue(out().contains("normal") || out().contains("Normal"));
    }
    @Test void subscribeToPlan_unknownPlan() {
        loginCustomer();
        cmd("subscribeToPlan gold");
        assertTrue(out().contains("Unknown plan"));
    }
    @Test void subscribeToPlan_asManager_denied() {
        loginManager();
        cmd("subscribeToPlan prime");
        assertTrue(out().contains("Access denied"));
    }
    @Test void subscribeToPlan_missingArgs_printsUsage() {
        loginCustomer();
        cmd("subscribeToPlan");
        assertTrue(out().contains("Usage"));
    }

    // ── requestDelivery ───────────────────────────────────────────────────────
    @Test void requestDelivery_asCustomer_succeeds() {
        loginCustomer();
        cmd("requestDelivery 42 Maple Street");
        assertTrue(out().contains("Delivery requested") || out().contains("42 Maple Street"));
    }
    @Test void requestDelivery_notLoggedIn_denied() {
        cmd("requestDelivery somewhere");
        assertTrue(out().contains("Not logged in"));
    }
    @Test void requestDelivery_missingArgs() {
        loginCustomer();
        cmd("requestDelivery");
        assertTrue(out().contains("Usage"));
    }

    // ── listDeliverySlots ────────────────────────────────────────────────────
    @Test void listDeliverySlots_noLoginNeeded() {
        cmd("listDeliverySlots");
        assertTrue(out().contains("Delivery Slots") || out().contains("08:00"));
    }

    // ── selectDeliverySlot ───────────────────────────────────────────────────
    @Test void selectDeliverySlot_validId_asCustomer() {
        loginCustomer();
        cmd("selectDeliverySlot 0");
        assertTrue(out().contains("08:00") || out().contains("Slot"));
    }
    @Test void selectDeliverySlot_ecoFriendlySlot() {
        loginCustomer();
        cmd("selectDeliverySlot 3");
        assertTrue(out().contains("ECO") || out().contains("14:00"));
    }
    @Test void selectDeliverySlot_invalidIndex() {
        loginCustomer();
        cmd("selectDeliverySlot 99");
        assertTrue(out().contains("Invalid slot") || out().contains("invalid"));
    }
    @Test void selectDeliverySlot_notANumber() {
        loginCustomer();
        cmd("selectDeliverySlot abc");
        assertTrue(out().contains("number") || out().contains("Number"));
    }
    @Test void selectDeliverySlot_notLoggedIn_denied() {
        cmd("selectDeliverySlot 0");
        assertTrue(out().contains("Not logged in"));
    }
    @Test void selectDeliverySlot_asCashier_denied() {
        loginCashier();
        cmd("selectDeliverySlot 0");
        assertTrue(out().contains("Access denied"));
    }
    @Test void selectDeliverySlot_missingArgs() {
        loginCustomer();
        cmd("selectDeliverySlot");
        assertTrue(out().contains("Usage"));
    }

    // ── startCheckout ─────────────────────────────────────────────────────────
    @Test void startCheckout_valid() {
        loginCashier();
        cmd("startCheckout customer1");
        assertTrue(out().contains("Checkout started"));
    }
    @Test void startCheckout_unknownCustomer() {
        loginCashier();
        cmd("startCheckout nobody");
        assertTrue(out().contains("not found") || out().contains("Customer not found"));
    }
    @Test void startCheckout_nonCustomerUser() {
        loginCashier();
        cmd("startCheckout cashier1");
        assertTrue(out().contains("not a customer") || out().contains("not a Customer"));
    }
    @Test void startCheckout_asCashierMissingArgs() {
        loginCashier();
        cmd("startCheckout");
        assertTrue(out().contains("Usage"));
    }
    @Test void startCheckout_notLoggedIn_denied() {
        cmd("startCheckout customer1");
        assertTrue(out().contains("Not logged in"));
    }

    // ── scanItem ──────────────────────────────────────────────────────────────
    @Test void scanItem_valid() {
        loginCashier();
        cmd("startCheckout customer1"); buf.reset();
        cmd("scanItem Apple 2");
        assertTrue(out().contains("Scanned"));
    }
    @Test void scanItem_noActiveCheckout() {
        loginCashier();
        cmd("scanItem Apple 2");
        assertTrue(out().contains("No active checkout") || out().contains("startCheckout"));
    }
    @Test void scanItem_unknownItem() {
        loginCashier();
        cmd("startCheckout customer1"); buf.reset();
        cmd("scanItem Phantom 1");
        assertTrue(out().contains("Unknown item"));
    }
    @Test void scanItem_invalidQty() {
        loginCashier();
        cmd("startCheckout customer1"); buf.reset();
        cmd("scanItem Apple xyz");
        assertTrue(out().contains("Invalid quantity") || out().toLowerCase().contains("invalid"));
    }
    @Test void scanItem_missingArgs() {
        loginCashier();
        cmd("scanItem Apple");
        assertTrue(out().contains("Usage"));
    }
    @Test void scanItem_notLoggedIn_denied() {
        cmd("scanItem Apple 1");
        assertTrue(out().contains("Not logged in"));
    }

    // ── computeBill ───────────────────────────────────────────────────────────
    @Test void computeBill_valid() {
        loginCashier();
        cmd("startCheckout customer1"); buf.reset();
        cmd("scanItem Apple 2");  buf.reset();
        cmd("computeBill");
        assertTrue(out().contains("Bill:") || out().contains("$"));
    }
    @Test void computeBill_noCheckout() {
        loginCashier();
        cmd("computeBill");
        assertTrue(out().contains("No active checkout") || out().contains("checkout"));
    }
    @Test void computeBill_notLoggedIn_denied() {
        cmd("computeBill");
        assertTrue(out().contains("Not logged in"));
    }

    // ── simulatePayment ───────────────────────────────────────────────────────
    @Test void simulatePayment_validOutcome() {
        loginCashier();
        cmd("simulatePayment INSUFFICIENT_FUNDS");
        assertTrue(out().contains("INSUFFICIENT_FUNDS") || out().contains("next payment"));
    }
    @Test void simulatePayment_invalidOutcome() {
        loginCashier();
        cmd("simulatePayment UNICORN");
        assertTrue(out().contains("Unknown outcome") || out().contains("Valid"));
    }
    @Test void simulatePayment_missingArgs() {
        loginCashier();
        cmd("simulatePayment");
        assertTrue(out().contains("Usage"));
    }
    @Test void simulatePayment_notLoggedIn_denied() {
        cmd("simulatePayment SUCCESS");
        assertTrue(out().contains("Not logged in"));
    }

    // ── showInventory ─────────────────────────────────────────────────────────
    @Test void showInventory_asManager() {
        loginManager();
        cmd("showInventory");
        assertTrue(out().contains("Inventory") || out().contains("Apple"));
    }
    @Test void showInventory_notLoggedIn_denied() {
        cmd("showInventory");
        assertTrue(out().contains("Not logged in"));
    }

    // ── showRevenue ───────────────────────────────────────────────────────────
    @Test void showRevenue_asManager() {
        loginManager();
        cmd("showRevenue");
        assertTrue(out().contains("revenue") || out().contains("Revenue"));
    }
    @Test void showRevenue_notLoggedIn_denied() {
        cmd("showRevenue");
        assertTrue(out().contains("Not logged in"));
    }

    // ── runTest ───────────────────────────────────────────────────────────────
    @Test void runTest_missingFile_printsError() {
        cmd("runTest nonexistent_file_xyz.txt");
        assertTrue(out().contains("Cannot read") || out().contains("nonexistent"));
    }
    @Test void runTest_missingArg_printsUsage() {
        cmd("runTest");
        assertTrue(out().contains("Usage"));
    }

    // ── pay ───────────────────────────────────────────────────────────────────
    @Test void pay_notLoggedIn_denied() {
        cmd("pay 1234 0000");
        assertTrue(out().contains("Not logged in"));
    }
    @Test void pay_missingArgs_printsUsage() {
        loginCashier();
        cmd("pay 1234");
        assertTrue(out().contains("Usage"));
    }
    @Test void pay_noActiveCheckout() {
        loginCashier();
        cmd("pay 1234 0000");
        assertTrue(out().contains("No active checkout") || out().contains("checkout"));
    }

    // ── getCurrentUser ────────────────────────────────────────────────────────
    @Test void getCurrentUser_nullBeforeLogin() {
        assertNull(cli.getCurrentUser());
    }
    @Test void getCurrentUser_notNullAfterLogin() {
        loginManager();
        assertNotNull(cli.getCurrentUser());
    }

    // ── run() with mocked stdin ───────────────────────────────────────────────
    @Test void run_readsAndProcessesStdin() throws Exception {
        java.io.InputStream originalIn = System.in;
        try {
            // Feed "help\n" then EOF so run() exits cleanly
            byte[] input = "help\n".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            System.setIn(new java.io.ByteArrayInputStream(input));
            assertDoesNotThrow(() -> cli.run());
            assertTrue(out().contains("login") || out().contains(">>"));
        } finally {
            System.setIn(originalIn);
        }
    }

    @Test void run_ignoresCommentLines() throws Exception {
        java.io.InputStream originalIn = System.in;
        try {
            byte[] input = "# this is a comment\nhelp\n".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            System.setIn(new java.io.ByteArrayInputStream(input));
            assertDoesNotThrow(() -> cli.run());
        } finally {
            System.setIn(originalIn);
        }
    }

    // ── runTest with a real temporary file ────────────────────────────────────
    @Test void runTest_realFile_executesCommands() throws Exception {
        java.io.File tmp = java.io.File.createTempFile("scenario", ".txt");
        tmp.deleteOnExit();
        java.nio.file.Files.writeString(tmp.toPath(),
            "# comment line — ignored\n\nhelp\nlogin ceo 123456789\nlogout\n");
        assertDoesNotThrow(() -> cli.runTest(tmp.getAbsolutePath()));
        String o = out();
        assertTrue(o.contains(">>") || o.contains("Logged in") || o.contains("login"));
    }

    @Test void runTest_emptyLinesIgnored() throws Exception {
        java.io.File tmp = java.io.File.createTempFile("empty", ".txt");
        tmp.deleteOnExit();
        java.nio.file.Files.writeString(tmp.toPath(), "\n\n\nhelp\n");
        assertDoesNotThrow(() -> cli.runTest(tmp.getAbsolutePath()));
    }

    @Test void run_ioError_printsMessage() {
        java.io.InputStream originalIn = System.in;
        try {
            System.setIn(new java.io.InputStream() {
                @Override public int read() throws java.io.IOException {
                    throw new java.io.IOException("simulated IO error");
                }
            });
            assertDoesNotThrow(() -> cli.run());
            assertTrue(out().contains("IO error") || out().contains(">>"));
        } finally {
            System.setIn(originalIn);
        }
    }

    // ── listDeliverySlots ─────────────────────────────────────────────────────
    @Test void listDeliverySlots_showsPeakAndEco() {
        cli.listDeliverySlots();
        String o = out();
        assertTrue(o.contains("PEAK") || o.contains("08:00"));
        assertTrue(o.contains("ECO") || o.contains("14:00"));
    }
    @Test void registerCustomer_quotedAddress_isPreserved() {
        loginManager();
        cmd("registerCustomer Jane Doe jane1 \"45 Suburb Lane\" passJ");
        Customer c = (Customer) sm.getUserByUsername("jane1");
        assertNotNull(c);
        assertEquals("45 Suburb Lane", c.getAddress());
    }

    @Test void setLowStockThreshold_asManager() {
        loginManager();
        cmd("setLowStockThreshold Milk 12");
        assertEquals(12, sm.getInventory().getEntryByName("Milk").getThreshold());
    }

    @Test void definePlan_asManager() {
        loginManager();
        cmd("definePlan student 10 10 0 25");
        assertNotNull(sm.getPlanByName("student"));
    }

    @Test void setTestCardBalance_asManager() {
        loginManager();
        cmd("setTestCardBalance 4000000000000001 5");
        assertEquals(5.0, sm.getTas().getCardBalance("4000000000000001"), 0.001);
    }

    @Test void setReceiptPreference_asCustomer() {
        loginCustomer();
        cmd("setReceiptPreference no");
        assertFalse(((Customer) cli.getCurrentUser()).isTransactionReceiptRequested());
    }

}
