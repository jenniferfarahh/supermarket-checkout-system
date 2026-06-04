package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.payment.CardPayment;
import supermarket.model.payment.PaymentOutcome;
import supermarket.model.register.POS;
import supermarket.model.register.TAS;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("POS / TAS — Card validation and authorisation — Jennifer Farah")
class POSTest {
    private static final String CARD = "1111222233334444";
    private static final String PIN = "5678";

    private POS pos;
    private TAS tas;

    @BeforeEach
    void setUp() {
        tas = new TAS();
        pos = new POS(tas);
        tas.registerCard(CARD, PIN, 100.0);
    }

    @Test void readCard_registeredCard_returnsCardPayment() {
        CardPayment card = pos.readCard(CARD, PIN);
        assertNotNull(card);
        assertEquals(CARD, card.getCardNumber());
    }

    @Test void readCard_unregisteredCard_returnsNull() {
        assertNull(pos.readCard("1234567890123456", "1234"));
    }

    @Test void verifyPIN_correctPin_returnsTrue() {
        CardPayment card = pos.readCard(CARD, PIN);
        assertTrue(pos.verifyPIN(card, PIN));
    }

    @Test void verifyPIN_wrongPin_returnsFalse() {
        CardPayment card = pos.readCard(CARD, PIN);
        assertFalse(pos.verifyPIN(card, "0000"));
    }

    @Test void normalAuthorisation_debitsCardAndCreditsShop() {
        pos.readCard(CARD, PIN);
        assertTrue(pos.requestAuthorisation(50.0));
        assertEquals(50.0, tas.getCardBalance(CARD), 0.001);
        assertEquals(50.0, tas.getShopBalance(), 0.001);
    }

    @Test void normalAuthorisation_insufficientFunds_returnsFalse() {
        pos.readCard(CARD, PIN);
        assertFalse(pos.requestAuthorisation(150.0));
        assertEquals(100.0, tas.getCardBalance(CARD), 0.001);
    }

    @Test void simulateOutcome_success_authorisationTrue() {
        pos.simulateOutcome(PaymentOutcome.SUCCESS);
        assertTrue(pos.requestAuthorisation(50.0));
    }

    @Test void simulateOutcome_insufficientFunds_authorisationFalse() {
        pos.simulateOutcome(PaymentOutcome.INSUFFICIENT_FUNDS);
        assertFalse(pos.requestAuthorisation(50.0));
    }

    @Test void simulateOutcome_pinWrong_authorisationFalse() {
        pos.simulateOutcome(PaymentOutcome.PIN_WRONG);
        assertFalse(pos.requestAuthorisation(50.0));
    }

    @Test void simulateOutcome_authDenied_authorisationFalse() {
        pos.simulateOutcome(PaymentOutcome.AUTH_DENIED);
        assertFalse(pos.requestAuthorisation(50.0));
    }

    @Test void simulateOutcome_consumedAfterUse() {
        pos.simulateOutcome(PaymentOutcome.INSUFFICIENT_FUNDS);
        pos.requestAuthorisation(50.0);
        assertNull(pos.getForcedOutcome());
    }
}
