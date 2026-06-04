package supermarket.model.item;

import supermarket.model.visitor.ShoppingCartVisitor;

/** Represents an item of a dynamically-created category (R6b). */
/**
 * @author Jennifer Farah
 */
public class GenericItem extends Item {
    private final String categoryName;

    public GenericItem(String name, double price, double weight, String categoryName) {
        super(name, price, weight);
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be blank");
        }
        this.categoryName = categoryName;
    }

    public String getCategoryName() { return categoryName; }

    @Override
    public double accept(ShoppingCartVisitor v) {
        return v.visit(this);
    }
}
