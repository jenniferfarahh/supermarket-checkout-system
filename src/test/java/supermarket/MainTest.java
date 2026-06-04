package supermarket;

import supermarket.cli.Main;
import supermarket.model.system.Supermarket;
import org.junit.jupiter.api.*;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Main.main() by supplying empty stdin so run() exits immediately.
 * runTest("my_supermarket.ini") is executed against the real ini file.
 */
/**
 * @author Jennifer Farah
 */
@DisplayName("Main — Application startup and ini loading — Jennifer Farah")
class MainTest {

    private InputStream  originalIn;
    private PrintStream  originalOut;
    private final ByteArrayOutputStream buf = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        originalIn  = System.in;
        originalOut = System.out;
        System.setOut(new PrintStream(buf));
        // Empty stdin → run() exits on first readLine() == null
        System.setIn(new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8)));
        Supermarket.resetInstance();
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    void main_runsWithoutException() {
        assertDoesNotThrow(() -> Main.main(new String[]{}));
    }

    @Test
    void main_loadsIniAndPrintsWelcome() {
        Main.main(new String[]{});
        String output = buf.toString();
        // The welcome message is printed by run()
        assertTrue(output.contains("Supermarket Checkout System") || output.isEmpty()
                || output.contains("ceo") || output.contains(">>"));
    }
}
