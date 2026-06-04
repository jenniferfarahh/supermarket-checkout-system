package supermarket.model.item;

import supermarket.model.visitor.ShoppingCartVisitor;

/**
 * @author Jennifer Farah
 */
public class Meat extends Item {
    public Meat(String name, double price, double weight) {
        super(name, price, weight);
    }

    @Override
    public double accept(ShoppingCartVisitor v) {
        return v.visit(this);
    }
}
