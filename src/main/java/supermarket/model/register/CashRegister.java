package supermarket.model.register;

import supermarket.model.delivery.Delivery;
import supermarket.model.delivery.DeliverySlot;
import supermarket.model.delivery.DistanceCalculator;
import supermarket.model.inventory.Inventory;
import supermarket.model.item.Cart;
import supermarket.model.item.CartLine;
import supermarket.model.item.Item;
import supermarket.model.payment.CardPayment;
import supermarket.model.system.Supermarket;
import supermarket.model.user.Customer;
import supermarket.model.visitor.CategoryDiscountVisitor;

/**
 * @author Jennifer Farah
 */
public class CashRegister {
    private Customer currentCustomer;
    private Cart currentCart;
    private final POS pos;
    private final Inventory inventory;
    private final CategoryDiscountVisitor categoryDiscountVisitor;
    private final Supermarket supermarket;

    private double lastCatalogueSubtotal = 0.0;
    private double lastItemsAfterPolicies = 0.0;
    private double lastPlanDiscount = 0.0;
    private double lastDeliveryCost = 0.0;
    private double lastBill = 0.0;
    private String lastDeliveryError = null;

    public CashRegister(POS pos, Inventory inventory, CategoryDiscountVisitor cdv, Supermarket supermarket) {
        if (pos == null || inventory == null || cdv == null || supermarket == null) {
            throw new IllegalArgumentException("Cash register dependencies cannot be null");
        }
        this.pos = pos;
        this.inventory = inventory;
        this.categoryDiscountVisitor = cdv;
        this.supermarket = supermarket;
    }

    public boolean startCheckout(Customer customer) {
        if (customer == null) throw new IllegalArgumentException("Customer cannot be null");
        if (currentCart != null) {
            System.out.println("[CashRegister] A checkout is already active. End or pay it first.");
            return false;
        }
        this.currentCustomer = customer;
        this.currentCart = new Cart();
        resetBreakdown();
        return true;
    }

    public boolean scanItem(Item item, int qty) {
        if (currentCart == null) {
            System.out.println("[CashRegister] No active checkout. Call startCheckout first.");
            return false;
        }
        if (item == null) {
            System.out.println("[CashRegister] Cannot scan a null item.");
            return false;
        }
        if (qty <= 0) {
            System.out.println("[CashRegister] Quantity must be greater than zero.");
            return false;
        }
        int alreadyInCart = currentCart.getQuantityForItem(item);
        if (!inventory.hasSufficientStock(item, alreadyInCart + qty)) {
            int available = inventory.getEntryByName(item.getName()).getQuantity();
            System.out.println("[CashRegister] Insufficient stock for " + item.getName() + ". Available: " + available);
            return false;
        }
        currentCart.addItem(item, qty);
        return true;
    }

    public double computeBill() {
        if (currentCart == null || currentCustomer == null) return 0.0;

        currentCart.clearDelivery();
        lastDeliveryError = null;
        lastDeliveryCost = 0.0;
        lastCatalogueSubtotal = currentCart.computeTotal();
        lastItemsAfterPolicies = currentCart.applyVisitor(categoryDiscountVisitor);
        double afterPlan = currentCustomer.getPlan().applyDiscount(lastItemsAfterPolicies);
        lastPlanDiscount = lastItemsAfterPolicies - afterPlan;
        double total = afterPlan;

        String deliveryAddr = currentCustomer.getPendingDeliveryAddress();
        if (deliveryAddr != null) {
            double cartWeight = currentCart.getTotalWeight();
            double distance = DistanceCalculator.estimate(deliveryAddr);
            DeliverySlot slot = currentCustomer.getPendingDeliverySlot();
            if (slot == null) slot = supermarket.findAvailableSlot(cartWeight);

            if (cartWeight > 50) {
                lastDeliveryError = "Delivery over 50 kg is not supported";
            } else if (slot == null || !slot.canFit(cartWeight)) {
                lastDeliveryError = "No delivery slot has enough remaining vehicle capacity";
            } else {
                try {
                    Delivery delivery = Delivery.create(cartWeight, distance, deliveryAddr, slot);
                    currentCart.setDelivery(delivery);
                    // R8: "a percentage of the total price for the bought items" is intentionally
                    // interpreted as the post-plan-discount price (afterPlan) so that premium
                    // customers benefit from a lower delivery base cost consistent with their overall
                    // discounted bill.  Using the raw catalogue subtotal would be equally valid.
                    lastDeliveryCost = currentCustomer.getPlan().applyDeliveryDiscount(delivery.computeCost(afterPlan));
                    total += lastDeliveryCost;
                    System.out.printf("[CashRegister] Delivery: %.0f km, slot %s%s%s -> €%.2f%n",
                            distance, slot.getTimeWindow(),
                            slot.isPeakHour() ? " [PEAK +20%]" : "",
                            slot.isEcoFriendlyFor(deliveryAddr) ? " [ECO-FRIENDLY -10%]" : "",
                            lastDeliveryCost);
                } catch (IllegalArgumentException e) {
                    lastDeliveryError = e.getMessage();
                }
            }
            if (lastDeliveryError != null) {
                System.out.println("[CashRegister] Delivery refused: " + lastDeliveryError);
            }
        }

        lastBill = total;
        return total;
    }

    public boolean pay(String cardNumber, String pin) {
        if (currentCart == null || currentCustomer == null) {
            System.out.println("[CashRegister] No active checkout.");
            return false;
        }
        if (currentCart.isEmpty()) {
            System.out.println("[CashRegister] Payment refused: the cart is empty.");
            return false;
        }

        double bill = computeBill();
        if (currentCustomer.getPendingDeliveryAddress() != null && lastDeliveryError != null) {
            System.out.println("[CashRegister] Payment refused until a valid delivery can be arranged.");
            return false;
        }
        if (!stockStillAvailable()) {
            System.out.println("[CashRegister] Payment refused: stock changed during checkout.");
            return false;
        }

        boolean authorised;
        if (pos.getForcedOutcome() != null) {
            // Reproducible test/simulation mode required by the CLUI specification.
            authorised = pos.requestAuthorisation(bill);
        } else {
            if (!(currentCustomer.getPayment() instanceof CardPayment customerCard)) {
                System.out.println("[CashRegister] Payment failed: customer has no registered bank card.");
                return false;
            }
            if (pos.readRegisteredCard(cardNumber) == null) return false;
            if (!customerCard.getCardNumber().equals(cardNumber)) {
                System.out.println("[CashRegister] Payment failed: card does not belong to the current customer.");
                return false;
            }
            if (!pos.verifyPIN(pos.getCurrentCard(), pin)) {
                System.out.println("[CashRegister] Payment failed: wrong PIN.");
                return false;
            }
            authorised = pos.requestAuthorisation(bill);
        }

        if (!authorised) {
            System.out.println("[CashRegister] Payment not authorised.");
            return false;
        }

        for (CartLine line : currentCart.getLines()) inventory.decrement(line.getItem(), line.getQuantity());

        if (currentCart.getDelivery() != null && currentCart.getDelivery().getSlot() != null) {
            currentCart.getDelivery().getSlot().book(currentCart.getTotalWeight());
            System.out.println("[CashRegister] Slot booked: " + currentCart.getDelivery().getSlot().getTimeWindow()
                    + " (remaining capacity: "
                    + String.format("%.0f", currentCart.getDelivery().getSlot().getAvailableCapacity()) + " kg)");
        }

        supermarket.addRevenue(bill);
        printReceipt();
        System.out.println("[POS] Customer receipt preference: "
                + (currentCustomer.isTransactionReceiptRequested() ? "receipt requested" : "no transaction receipt"));
        if (currentCustomer.isTransactionReceiptRequested()) printTransactionReceipt(cardNumber, bill);
        currentCustomer.clearPendingDelivery();
        currentCart.clear();
        currentCustomer = null;
        currentCart = null;
        return true;
    }

    public void printReceipt() {
        System.out.println("========== RECEIPT ==========");
        if (currentCart != null) {
            for (CartLine line : currentCart.getLines()) System.out.println("  " + line);
            System.out.printf("  Catalogue subtotal:       €%.2f%n", lastCatalogueSubtotal);
            System.out.printf("  After category/bulk rules: €%.2f%n", lastItemsAfterPolicies);
            if (lastPlanDiscount > 0) System.out.printf("  Customer plan discount:  -€%.2f%n", lastPlanDiscount);
            if (currentCart.getDelivery() != null) {
                System.out.println("  Delivery to: " + currentCart.getDelivery().getAddress());
                System.out.println("  Delivery slot: " + currentCart.getDelivery().getSlot().getTimeWindow());
                System.out.printf("  Delivery fee:              €%.2f%n", lastDeliveryCost);
            }
        }
        System.out.printf("  TOTAL:                     €%.2f%n", lastBill);
        System.out.println("  Plan: " + (currentCustomer != null ? currentCustomer.getPlan() : "N/A"));
        System.out.println("=============================");
    }

    private void printTransactionReceipt(String cardNumber, double amount) {
        String suffix = cardNumber != null && cardNumber.length() >= 4
                ? cardNumber.substring(cardNumber.length() - 4) : "SIM";
        System.out.printf("[POS RECEIPT] Card ****%s — authorised amount €%.2f%n", suffix, amount);
    }

    private boolean stockStillAvailable() {
        for (CartLine line : currentCart.getLines()) {
            if (!inventory.hasSufficientStock(line.getItem(), line.getQuantity())) return false;
        }
        return true;
    }

    private void resetBreakdown() {
        lastCatalogueSubtotal = 0;
        lastItemsAfterPolicies = 0;
        lastPlanDiscount = 0;
        lastDeliveryCost = 0;
        lastBill = 0;
        lastDeliveryError = null;
    }

    public void endCheckout() {
        currentCustomer = null;
        currentCart = null;
        resetBreakdown();
    }

    public Customer getCurrentCustomer() { return currentCustomer; }
    public Cart getCurrentCart() { return currentCart; }
    public POS getPos() { return pos; }
    public double getLastBill() { return lastBill; }
    public String getLastDeliveryError() { return lastDeliveryError; }
}
