package supermarket.model.payment;

/**
 * @author Jennifer Farah
 */
public interface PaymentMethod {
    boolean pay(double amount);
}
