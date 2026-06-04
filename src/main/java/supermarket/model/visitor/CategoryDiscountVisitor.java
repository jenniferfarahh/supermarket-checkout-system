package supermarket.model.visitor;

import supermarket.model.item.Dairy;
import supermarket.model.item.FruitVegetables;
import supermarket.model.item.GenericItem;
import supermarket.model.item.Meat;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Jennifer Farah
 */
public class CategoryDiscountVisitor implements ShoppingCartVisitor {
    private final Map<String, Double> discounts = new HashMap<>();

    public void setDiscount(String category, double pct) {
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Category cannot be blank");
        if (!Double.isFinite(pct) || pct < 0 || pct > 100) throw new IllegalArgumentException("Discount must be between 0 and 100");
        discounts.put(normalizeCategory(category), pct);
    }

    public double getDiscount(String category) {
        if (category == null) return 0.0;
        return discounts.getOrDefault(normalizeCategory(category), 0.0);
    }

    public void clearDiscounts() { discounts.clear(); }

    @Override public double visit(FruitVegetables item) { return discounted(item.getPrice(), "fruitvegetables"); }
    @Override public double visit(Dairy item) { return discounted(item.getPrice(), "dairy"); }
    @Override public double visit(Meat item) { return discounted(item.getPrice(), "meat"); }
    @Override public double visit(GenericItem item) { return discounted(item.getPrice(), item.getCategoryName()); }

    private double discounted(double price, String category) {
        return price * (1.0 - getDiscount(category) / 100.0);
    }

    /** Normalises aliases such as fruit-and-vegetables and FruitVegetables. */
    public static String normalizeCategory(String category) {
        String key = category.toLowerCase().replaceAll("[^a-z0-9]", "");
        return switch (key) {
            case "fruit", "vegetable", "vegetables", "fruitvegetables", "fruitandvegetables", "fruitsandvegetables" -> "fruitvegetables";
            case "dairyproduct", "dairyproducts" -> "dairy";
            default -> key;
        };
    }
}
