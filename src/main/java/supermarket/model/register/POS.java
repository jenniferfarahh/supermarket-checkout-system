package supermarket.model.register;

import supermarket.model.payment.CardPayment;
import supermarket.model.payment.PaymentOutcome;

/** Point Of Sale terminal used by the cash register to contact the TAS. */
/**
 * @author Jennifer Farah
 */
public class POS {
    private CardPayment currentCard;
    private PaymentOutcome forcedOutcome = null;
    private final TAS tas;

    public POS(TAS tas) {
        if (tas == null) {
            throw new IllegalArgumentException("TAS cannot be null");
        }
        this.tas = tas;
        tas.registerClient(this);
    }

    /** Reads an inserted card and verifies that it is a registered bank card. */
    public CardPayment readCard(String cardNumber, String enteredPin) {
        return readRegisteredCard(cardNumber);
    }

    /** Reads a card only when it is known by the bank TAS. */
    public CardPayment readRegisteredCard(String cardNumber) {
        if (!tas.isRegisteredCard(cardNumber)) {
            currentCard = null;
            System.out.println("[POS] Payment declined: UNREGISTERED_CARD");
            return null;
        }
        currentCard = new CardPayment(cardNumber, "");
        System.out.println("[POS] Registered bank card read: " + mask(cardNumber));
        return currentCard;
    }

    public boolean verifyPIN(CardPayment card, String pin) {
        if (card == null) return false;
        if (tas.isRegisteredCard(card.getCardNumber())) {
            return tas.verifyPin(card.getCardNumber(), pin);
        }
        return card.getPin().equals(pin);
    }

    public boolean requestAuthorisation(double amount) {
        if (forcedOutcome != null) {
            PaymentOutcome outcome = forcedOutcome;
            forcedOutcome = null;
            return switch (outcome) {
                case SUCCESS -> true;
                case INSUFFICIENT_FUNDS -> decline("INSUFFICIENT_FUNDS");
                case PIN_WRONG -> decline("PIN_WRONG");
                case AUTH_DENIED -> decline("AUTH_DENIED");
            };
        }
        if (currentCard == null) {
            System.out.println("[POS] Payment declined: NO_CARD");
            return false;
        }
        if (!tas.openConnection(this)) return false;
        try {
            return tas.authorise(this, currentCard.getCardNumber(), amount);
        } finally {
            tas.closeConnection(this);
        }
    }

    public void simulateOutcome(PaymentOutcome o) {
        if (o == null) throw new IllegalArgumentException("Payment outcome cannot be null");
        this.forcedOutcome = o;
    }

    public void clearSimulation() { forcedOutcome = null; currentCard = null; }

    public CardPayment getCurrentCard() { return currentCard; }
    public PaymentOutcome getForcedOutcome() { return forcedOutcome; }
    public TAS getTas() { return tas; }

    private boolean decline(String reason) {
        System.out.println("[POS] Payment declined: " + reason);
        return false;
    }

    private static String mask(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return "************" + cardNumber.substring(cardNumber.length() - 4);
    }
}
