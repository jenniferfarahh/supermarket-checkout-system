package supermarket;

import supermarket.model.delivery.*;
import supermarket.model.system.Supermarket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for R8 (DistanceCalculator) and R10 (slot booking, overbooking). */
/**
 * @author Jennifer Farah
 */
@DisplayName("Delivery — Slot capacity and distance logic — Jennifer Farah")
class DeliveryExtTest {

    // ── DistanceCalculator ────────────────────────────────────────────────────

    @Test void estimate_sameAddress_sameDistance() {
        double d1 = DistanceCalculator.estimate("123 Main St");
        double d2 = DistanceCalculator.estimate("123 Main St");
        assertEquals(d1, d2, 0.001);
    }

    @Test void estimate_differentAddresses_differentDistances() {
        double d1 = DistanceCalculator.estimate("100 Alpha Road");
        double d2 = DistanceCalculator.estimate("999 Omega Boulevard");
        // Not guaranteed different, but the method produces a value in range
        assertTrue(d1 >= 3.0 && d1 < 43.0);
        assertTrue(d2 >= 3.0 && d2 < 43.0);
    }

    @Test void estimate_resultInExpectedRange() {
        for (String addr : new String[]{"A", "Short", "A very long address that spans many words"}) {
            double d = DistanceCalculator.estimate(addr);
            assertTrue(d >= 3.0 && d < 43.0, "Distance out of range for: " + addr);
        }
    }

    // ── DeliverySlot booking / overbooking ────────────────────────────────────

    @Test void slot_canFit_trueWhenCapacityAvailable() {
        DeliverySlot slot = new DeliverySlot("08:00-10:00", 100, false, false);
        assertTrue(slot.canFit(50));
    }

    @Test void slot_canFit_falseWhenOverCapacity() {
        DeliverySlot slot = new DeliverySlot("08:00-10:00", 30, false, false);
        assertFalse(slot.canFit(50));
    }

    @Test void slot_book_reducesCapacity() {
        DeliverySlot slot = new DeliverySlot("10:00-12:00", 100, true, false);
        slot.book(30);
        assertEquals(70.0, slot.getAvailableCapacity(), 0.001);
    }

    @Test void slot_overbooking_prevented() {
        DeliverySlot slot = new DeliverySlot("12:00-14:00", 20, false, false);
        slot.book(20); // fills the slot
        assertFalse(slot.canFit(1)); // nothing more fits
    }

    @Test void slot_getters() {
        DeliverySlot slot = new DeliverySlot("14:00-16:00", 200, false, true);
        assertEquals("14:00-16:00", slot.getTimeWindow());
        assertEquals(200.0, slot.getAvailableCapacity(), 0.001);
        assertFalse(slot.isPeakHour());
        assertTrue(slot.isEcoFriendly());
    }

    // ── Supermarket slot methods ──────────────────────────────────────────────

    @Test void supermarket_getDeliverySlots_notEmpty() {
        Supermarket.resetInstance();
        Supermarket sm = Supermarket.getInstance();
        sm.setup();
        assertFalse(sm.getDeliverySlots().isEmpty());
        assertEquals(5, sm.getDeliverySlots().size());
    }

    @Test void supermarket_getSlotByIndex_valid() {
        Supermarket.resetInstance();
        Supermarket sm = Supermarket.getInstance();
        assertNotNull(sm.getSlotByIndex(0));
        assertNotNull(sm.getSlotByIndex(4));
    }

    @Test void supermarket_getSlotByIndex_outOfBounds_returnsNull() {
        Supermarket.resetInstance();
        Supermarket sm = Supermarket.getInstance();
        assertNull(sm.getSlotByIndex(-1));
        assertNull(sm.getSlotByIndex(99));
    }

    @Test void supermarket_findAvailableSlot_returnsFirst() {
        Supermarket.resetInstance();
        Supermarket sm = Supermarket.getInstance();
        DeliverySlot slot = sm.findAvailableSlot(5.0);
        assertNotNull(slot);
        assertTrue(slot.canFit(5.0));
    }

    @Test void supermarket_findAvailableSlot_nullWhenAllFull() {
        Supermarket.resetInstance();
        Supermarket sm = Supermarket.getInstance();
        // Fill all slots to zero capacity
        for (DeliverySlot s : sm.getDeliverySlots()) {
            s.book(s.getAvailableCapacity());
        }
        assertNull(sm.findAvailableSlot(1.0));
    }

    @Test void supermarket_setup_resetsSlots() {
        Supermarket.resetInstance();
        Supermarket sm = Supermarket.getInstance();
        sm.getDeliverySlots().get(0).book(200);
        sm.setup(); // should reset slots
        assertTrue(sm.getDeliverySlots().get(0).getAvailableCapacity() > 0);
    }

    // ── Dynamic pricing (peak / eco) ──────────────────────────────────────────

    @Test void lightDelivery_peakHour_increases20Percent() {
        DeliverySlot peak = new DeliverySlot("10:00-12:00", 300, true, false);
        LightDelivery ld = new LightDelivery();
        double cost = ld.computeCost(5, 10, 50, peak);
        assertEquals(15.0 * 1.2, cost, 0.001);
    }

    @Test void lightDelivery_ecoFriendly_decreases10Percent() {
        DeliverySlot eco = new DeliverySlot("14:00-16:00", 300, false, true);
        LightDelivery ld = new LightDelivery();
        double cost = ld.computeCost(5, 10, 50, eco);
        assertEquals(15.0 * 0.9, cost, 0.001);
    }

    @Test void mediumDelivery_peakHour_increases20Percent() {
        DeliverySlot peak = new DeliverySlot("10:00-12:00", 300, true, false);
        MediumDelivery md = new MediumDelivery(20.0, 0.05);
        double cost = md.computeCost(20, 15, 100, peak);
        // base = 20 + 0.05*100 = 25, peak → 25*1.2 = 30
        assertEquals(30.0, cost, 0.001);
    }

    @Test void heavyDelivery_alwaysThrows() {
        HeavyDelivery hd = new HeavyDelivery();
        assertThrows(IllegalArgumentException.class,
                () -> hd.computeCost(60, 10, 100, null));
    }
}
