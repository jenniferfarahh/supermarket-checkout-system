package supermarket.model.user;

import supermarket.model.delivery.DeliverySlot;
import supermarket.model.item.Cart;
import supermarket.model.payment.CardPayment;
import supermarket.model.payment.PaymentMethod;
import supermarket.model.pricing.NormalPlan;
import supermarket.model.pricing.PricingStrategy;

/**
 * @author Jennifer Farah
 */
public class Customer extends User {
    private static int nextId = 1;

    public static void resetIdCounter() { nextId = 1; }

    private final int customerID;
    private final String firstName;
    private final String surname;
    private final String address;
    private String pendingDeliveryAddress = null;
    private DeliverySlot pendingDeliverySlot = null;
    private PricingStrategy plan;
    private PaymentMethod payment;
    private boolean transactionReceiptRequested = true;
    private final Cart cart;

    public Customer(String firstName, String surname, String username, String address, String password) {
        super(username, password);
        if (firstName == null || firstName.isBlank()) throw new IllegalArgumentException("First name cannot be blank");
        if (surname == null || surname.isBlank()) throw new IllegalArgumentException("Surname cannot be blank");
        if (address == null || address.isBlank()) throw new IllegalArgumentException("Address cannot be blank");
        this.customerID = nextId++;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.plan = new NormalPlan();
        String autoCard = "4000" + String.format("%012d", customerID);
        this.payment = new CardPayment(autoCard, "0000");
        this.cart = new Cart();
    }

    public int getCustomerID() { return customerID; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getPendingDeliveryAddress() { return pendingDeliveryAddress; }
    public DeliverySlot getPendingDeliverySlot() { return pendingDeliverySlot; }
    public PricingStrategy getPlan() { return plan; }
    public PaymentMethod getPayment() { return payment; }
    public boolean isTransactionReceiptRequested() { return transactionReceiptRequested; }
    public Cart getCart() { return cart; }

    public void subscribeToPlan(PricingStrategy plan) {
        if (plan == null) throw new IllegalArgumentException("Plan cannot be null");
        this.plan = plan;
    }

    public void setPaymentMethod(PaymentMethod m) {
        if (m == null) throw new IllegalArgumentException("Payment method cannot be null");
        this.payment = m;
    }

    public void setTransactionReceiptRequested(boolean requested) {
        this.transactionReceiptRequested = requested;
    }

    public void requestDelivery(String addr) {
        if (addr == null || addr.isBlank()) throw new IllegalArgumentException("Delivery address cannot be blank");
        this.pendingDeliveryAddress = addr;
    }

    /** R10: customer selects a specific delivery time-slot. */
    public void selectDeliverySlot(DeliverySlot slot) {
        if (slot == null) throw new IllegalArgumentException("Delivery slot cannot be null");
        this.pendingDeliverySlot = slot;
    }

    public void clearPendingDelivery() {
        this.pendingDeliveryAddress = null;
        this.pendingDeliverySlot = null;
    }
}
