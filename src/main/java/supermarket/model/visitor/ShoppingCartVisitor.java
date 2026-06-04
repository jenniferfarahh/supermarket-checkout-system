package supermarket.model.visitor;

import supermarket.model.item.Dairy;
import supermarket.model.item.FruitVegetables;
import supermarket.model.item.GenericItem;
import supermarket.model.item.Meat;

/**
 * @author Jennifer Farah
 */
public interface ShoppingCartVisitor {
    double visit(FruitVegetables item);
    double visit(Dairy item);
    double visit(Meat item);
    double visit(GenericItem item);
}
