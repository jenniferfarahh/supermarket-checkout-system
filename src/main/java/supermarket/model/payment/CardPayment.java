package supermarket.model.payment;

/**
 * @author Jennifer Farah
 */
public class CardPayment implements PaymentMethod {
    private final String cardNumber;
    private final String pin;

    public CardPayment(String cardNumber, String pin) {
        if (cardNumber == null || cardNumber.isBlank()) {
            throw new IllegalArgumentException("Card number cannot be blank");
        }
        if (pin == null) {
            throw new IllegalArgumentException("PIN cannot be null");
        }
        this.cardNumber = cardNumber;
        this.pin = pin;
    }

    public String getCardNumber() { return cardNumber; }
    public String getPin() { return pin; }

    @Override
    public boolean pay(double amount) {
        return amount > 0;
    }
}
