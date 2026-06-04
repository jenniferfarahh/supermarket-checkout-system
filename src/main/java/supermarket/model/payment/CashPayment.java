package supermarket.model.payment;

/**
 * @author Jennifer Farah
 */
public class CashPayment implements PaymentMethod {
    @Override
    public boolean pay(double amount) {
        return true;
    }
}
