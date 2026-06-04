package supermarket.model.item;

import supermarket.model.visitor.ShoppingCartVisitor;

/**
 * @author Jennifer Farah
 */
public class Dairy extends Item {
    public Dairy(String name, double price, double weight) {
        super(name, price, weight);
    }

    @Override
    public double accept(ShoppingCartVisitor v) {
        return v.visit(this);
    }
}
