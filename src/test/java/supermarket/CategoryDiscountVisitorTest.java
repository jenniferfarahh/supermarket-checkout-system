package supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.item.Dairy;
import supermarket.model.item.FruitVegetables;
import supermarket.model.item.GenericItem;
import supermarket.model.item.Meat;
import supermarket.model.visitor.CategoryDiscountVisitor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("CategoryDiscountVisitor — Per-category pricing — Jennifer Farah")
class CategoryDiscountVisitorTest {

    private CategoryDiscountVisitor visitor;

    @BeforeEach
    void setUp() {
        visitor = new CategoryDiscountVisitor();
    }

    @Test
    void noDiscount_returnsFullPrice() {
        FruitVegetables item = new FruitVegetables("Apple", 3.0, 0.2);
        assertEquals(3.0, visitor.visit(item), 0.001);
    }

    @Test
    void setDiscount_fruitVegetables_appliesCorrectly() {
        visitor.setDiscount("FruitVegetables", 20.0);
        FruitVegetables item = new FruitVegetables("Apple", 10.0, 0.2);
        assertEquals(8.0, visitor.visit(item), 0.001);
    }

    @Test
    void setDiscount_dairy_appliesCorrectly() {
        visitor.setDiscount("Dairy", 10.0);
        Dairy item = new Dairy("Milk", 2.0, 1.0);
        assertEquals(1.8, visitor.visit(item), 0.001);
    }

    @Test
    void setDiscount_meat_appliesCorrectly() {
        visitor.setDiscount("Meat", 25.0);
        Meat item = new Meat("Beef", 8.0, 0.5);
        assertEquals(6.0, visitor.visit(item), 0.001);
    }

    @Test
    void setDiscount_100Percent_zeroPrice() {
        visitor.setDiscount("Dairy", 100.0);
        Dairy item = new Dairy("Cheese", 5.0, 0.5);
        assertEquals(0.0, visitor.visit(item), 0.001);
    }

    @Test
    void getDiscount_returnsSetValue() {
        visitor.setDiscount("Meat", 15.0);
        assertEquals(15.0, visitor.getDiscount("Meat"), 0.001);
    }

    @Test
    void getDiscount_unknownCategory_returnsZero() {
        assertEquals(0.0, visitor.getDiscount("UnknownCategory"), 0.001);
    }

    @Test
    void accept_callsVisitCorrectly() {
        visitor.setDiscount("FruitVegetables", 50.0);
        FruitVegetables apple = new FruitVegetables("Apple", 4.0, 0.2);
        double result = apple.accept(visitor);
        assertEquals(2.0, result, 0.001);
    }

    @Test
    void visit_genericItem_appliesDiscountByCategory() {
        visitor.setDiscount("Beverages", 10.0);
        GenericItem juice = new GenericItem("OrangeJuice", 3.0, 0.5, "Beverages");
        assertEquals(2.7, visitor.visit(juice), 0.001);
    }

    @Test
    void visit_genericItem_noDiscount_returnsFullPrice() {
        GenericItem tea = new GenericItem("GreenTea", 2.0, 0.1, "Beverages");
        assertEquals(2.0, visitor.visit(tea), 0.001);
    }
}
