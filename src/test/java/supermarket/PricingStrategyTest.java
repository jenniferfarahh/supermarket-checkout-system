package supermarket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.pricing.NormalPlan;
import supermarket.model.pricing.PlatinumPlan;
import supermarket.model.pricing.PrimePlan;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("PricingStrategy — Prime, Platinum and Normal plans — Jennifer Farah")
class PricingStrategyTest {

    @Test
    void normalPlan_noDiscount() {
        NormalPlan plan = new NormalPlan();
        assertEquals(100.0, plan.applyDiscount(100.0), 0.001);
        assertEquals(30.0, plan.applyDiscount(30.0), 0.001);
    }

    @Test
    void normalPlan_deliveryDiscount_none() {
        NormalPlan plan = new NormalPlan();
        assertEquals(15.0, plan.applyDeliveryDiscount(15.0), 0.001);
    }

    @Test
    void primePlan_noDiscount_belowThreshold() {
        PrimePlan plan = new PrimePlan();
        assertEquals(30.0, plan.applyDiscount(30.0), 0.001);
        assertEquals(49.99, plan.applyDiscount(49.99), 0.001);
    }

    @Test
    void primePlan_discount20Percent_atThreshold() {
        PrimePlan plan = new PrimePlan();
        assertEquals(40.0, plan.applyDiscount(50.0), 0.001);
    }

    @Test
    void primePlan_discount20Percent_aboveThreshold() {
        PrimePlan plan = new PrimePlan();
        assertEquals(80.0, plan.applyDiscount(100.0), 0.001);
    }

    @Test
    void primePlan_deliveryDiscount_50Percent() {
        PrimePlan plan = new PrimePlan();
        assertEquals(7.5, plan.applyDeliveryDiscount(15.0), 0.001);
    }

    @Test
    void platinumPlan_discount30Percent_always() {
        PlatinumPlan plan = new PlatinumPlan();
        assertEquals(7.0, plan.applyDiscount(10.0), 0.001);
        assertEquals(35.0, plan.applyDiscount(50.0), 0.001);
        assertEquals(70.0, plan.applyDiscount(100.0), 0.001);
    }

    @Test
    void platinumPlan_deliveryDiscount_free() {
        PlatinumPlan plan = new PlatinumPlan();
        assertEquals(0.0, plan.applyDeliveryDiscount(15.0), 0.001);
        assertEquals(0.0, plan.applyDeliveryDiscount(100.0), 0.001);
    }
}
