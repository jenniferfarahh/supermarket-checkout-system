package supermarket.model.register;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Transaction Authorisation System (TAS).
 *
 * The TAS owns the bank-side card/account registry.  It only authorises
 * transactions coming from registered POS clients with an open secure
 * connection.  A successful authorisation debits the card holder and credits
 * the supermarket shop account.
 */
/**
 * @author Jennifer Farah
 */
public class TAS {
    private static final class BankAccount {
        private final String pin;
        private double balance;

        private BankAccount(String pin, double balance) {
            this.pin = pin;
            this.balance = balance;
        }
    }

    private final Map<String, BankAccount> accounts = new HashMap<>();
    private final Set<POS> registeredClients = new HashSet<>();
    private final Set<POS> openConnections = new HashSet<>();
    private double shopBalance = 0.0;

    public void registerClient(POS pos) {
        if (pos == null) {
            throw new IllegalArgumentException("POS client cannot be null");
        }
        registeredClients.add(pos);
    }

    public void registerCard(String cardNumber, String pin, double initialBalance) {
        validateCardDetails(cardNumber, pin);
        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        if (accounts.containsKey(cardNumber)) {
            throw new IllegalArgumentException("Card number is already registered: " + cardNumber);
        }
        accounts.put(cardNumber, new BankAccount(pin, initialBalance));
    }

    /** Resets bank accounts and the shop account while keeping registered POS clients. */
    public void resetAccounts() {
        accounts.clear();
        openConnections.clear();
        shopBalance = 0.0;
    }

    public boolean isRegisteredCard(String cardNumber) {
        return cardNumber != null && accounts.containsKey(cardNumber);
    }

    public boolean verifyPin(String cardNumber, String enteredPin) {
        BankAccount account = accounts.get(cardNumber);
        return account != null && account.pin.equals(enteredPin);
    }

    public boolean openConnection(POS pos) {
        if (!registeredClients.contains(pos)) {
            System.out.println("[TAS] Secure connection refused: unregistered POS client");
            return false;
        }
        openConnections.add(pos);
        System.out.println("[TAS] Secure connection opened");
        return true;
    }

    public boolean authorise(POS pos, String cardNumber, double amount) {
        System.out.println("[TAS] Authorising card " + cardNumber + " for amount €" + String.format("%.2f", amount));
        if (!openConnections.contains(pos)) {
            System.out.println("[TAS] Authorisation denied: no secure connection");
            return false;
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("[TAS] Authorisation denied: invalid amount");
            return false;
        }
        BankAccount account = accounts.get(cardNumber);
        if (account == null) {
            System.out.println("[TAS] Authorisation denied: unregistered bank card");
            return false;
        }
        if (account.balance + 1e-9 < amount) {
            System.out.println("[TAS] Authorisation denied: insufficient funds");
            return false;
        }
        account.balance -= amount;
        shopBalance += amount;
        System.out.println("[TAS] Transaction authorised and balances updated");
        return true;
    }

    public void closeConnection(POS pos) {
        openConnections.remove(pos);
        System.out.println("[TAS] Secure connection closed");
    }

    public double getCardBalance(String cardNumber) {
        BankAccount account = accounts.get(cardNumber);
        if (account == null) {
            throw new IllegalArgumentException("Unknown card: " + cardNumber);
        }
        return account.balance;
    }

    public double getShopBalance() {
        return shopBalance;
    }

    public void setCardBalance(String cardNumber, double balance) {
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        BankAccount account = accounts.get(cardNumber);
        if (account == null) {
            throw new IllegalArgumentException("Unknown card: " + cardNumber);
        }
        account.balance = balance;
    }

    private static void validateCardDetails(String cardNumber, String pin) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must contain exactly 16 digits");
        }
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must contain exactly 4 digits");
        }
    }
}
