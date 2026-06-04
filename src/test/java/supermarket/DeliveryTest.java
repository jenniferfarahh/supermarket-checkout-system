package supermarket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import supermarket.model.delivery.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Jennifer Farah
 */
@DisplayName("Delivery — Strategy selection and cost computation — Jennifer Farah")
class DeliveryTest {

    private DeliverySlot normalSlot() {
        return new DeliverySlot("10:00-12:00", 1000, false, false);
    }

    private DeliverySlot peakSlot() {
        return new DeliverySlot("08:00-10:00", 1000, true, false);
    }

    private DeliverySlot ecoSlot() {
        return new DeliverySlot("14:00-16:00", 1000, false, true);
    }

    @Test
    void lightDelivery_fixedCost15() {
        LightDelivery ld = new LightDelivery();
        assertEquals(15.0, ld.computeCost(5, 10, 100, normalSlot()), 0.001);
    }

    @Test
    void lightDelivery_peakSurcharge_20Percent() {
        LightDelivery ld = new LightDelivery();
        assertEquals(18.0, ld.computeCost(5, 10, 100, peakSlot()), 0.001);
    }

    @Test
    void lightDelivery_ecoDiscount_10Percent() {
        LightDelivery ld = new LightDelivery();
        assertEquals(13.5, ld.computeCost(5, 10, 100, ecoSlot()), 0.001);
    }

    @Test
    void lightDelivery_nullSlot_noAdjustment() {
        LightDelivery ld = new LightDelivery();
        assertEquals(15.0, ld.computeCost(5, 10, 100, null), 0.001);
    }

    @Test
    void mediumDelivery_fixedPlusPercentage() {
        MediumDelivery md = new MediumDelivery(20.0, 0.05);
        // 20 + 0.05 * 100 = 25
        assertEquals(25.0, md.computeCost(20, 20, 100, normalSlot()), 0.001);
    }

    @Test
    void mediumDelivery_peakSurcharge() {
        MediumDelivery md = new MediumDelivery(20.0, 0.05);
        // (20 + 5) * 1.2 = 30
        assertEquals(30.0, md.computeCost(20, 20, 100, peakSlot()), 0.001);
    }

    @Test
    void mediumDelivery_ecoDiscount() {
        MediumDelivery md = new MediumDelivery(20.0, 0.05);
        // (20 + 5) * 0.9 = 22.5
        assertEquals(22.5, md.computeCost(20, 20, 100, ecoSlot()), 0.001);
    }

    @Test
    void heavyDelivery_throwsException() {
        HeavyDelivery hd = new HeavyDelivery();
        assertThrows(IllegalArgumentException.class,
                () -> hd.computeCost(60, 50, 200, normalSlot()));
    }

    @Test
    void delivery_create_lightStrategy_forSmallWeightShortDistance() {
        DeliverySlot slot = normalSlot();
        Delivery d = Delivery.create(5, 10, "Test St", slot);
        assertInstanceOf(LightDelivery.class, d.getStrategy());
        assertEquals(15.0, d.computeCost(100), 0.001);
    }

    @Test
    void delivery_create_mediumStrategy_forHeavierWeight() {
        DeliverySlot slot = normalSlot();
        Delivery d = Delivery.create(20, 20, "Test St", slot);
        assertInstanceOf(MediumDelivery.class, d.getStrategy());
    }

    @Test
    void delivery_create_heavyStrategy_over50kg() {
        DeliverySlot slot = normalSlot();
        Delivery d = Delivery.create(60, 20, "Test St", slot);
        assertInstanceOf(HeavyDelivery.class, d.getStrategy());
        assertThrows(IllegalArgumentException.class, () -> d.computeCost(100));
    }

    @Test
    void deliverySlot_canFit_trueWhenCapacitySufficient() {
        DeliverySlot slot = new DeliverySlot("10:00-12:00", 50, false, false);
        assertTrue(slot.canFit(30));
        assertTrue(slot.canFit(50));
    }

    @Test
    void deliverySlot_canFit_falseWhenExceedsCapacity() {
        DeliverySlot slot = new DeliverySlot("10:00-12:00", 20, false, false);
        assertFalse(slot.canFit(21));
    }

    @Test
    void deliverySlot_book_reducesCapacity() {
        DeliverySlot slot = new DeliverySlot("10:00-12:00", 100, false, false);
        slot.book(30);
        assertEquals(70, slot.getAvailableCapacity(), 0.001);
    }
}
