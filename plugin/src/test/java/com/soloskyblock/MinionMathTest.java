package com.soloskyblock;

import com.soloskyblock.minion.MinionMath;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MinionMathTest {

    @Test
    public void testStorageSlotsByTier() {
        assertEquals(1, MinionMath.getStorageSlots(1));
        assertEquals(3, MinionMath.getStorageSlots(2));
        assertEquals(6, MinionMath.getStorageSlots(3));
        assertEquals(6, MinionMath.getStorageSlots(4));
        assertEquals(9, MinionMath.getStorageSlots(5));
        assertEquals(12, MinionMath.getStorageSlots(7));
        assertEquals(15, MinionMath.getStorageSlots(9));
        assertEquals(15, MinionMath.getStorageSlots(11));
    }

    @Test
    public void testFuelSpeedBonusAndOfflineProduction() {
        double base = 14.0;
        double lavaBonus = MinionMath.getFuelSpeedBonus("enchanted_lava_bucket");
        assertEquals(0.25, lavaBonus, 0.0001);
        assertEquals(11.2, MinionMath.getEffectiveActionSeconds(base, lavaBonus), 0.0001);

        // 10 minutes = 600s, effective action 10s -> 1 harvest per 20s -> 30 items
        assertEquals(30, MinionMath.computeOfflineItems(600_000L, 10.0, 48));
        // Capped at maxOfflineHours = 1h (3600s) -> 180 items even if elapsed is 10h
        assertEquals(180, MinionMath.computeOfflineItems(36_000_000L, 10.0, 1));
    }

    @Test
    public void testMinionSlotsAndHopperRatio() {
        assertEquals(5, MinionMath.computeMinionSlots(1, 5, 24));
        assertEquals(6, MinionMath.computeMinionSlots(5, 5, 24));
        assertEquals(8, MinionMath.computeMinionSlots(15, 5, 24));
        assertEquals(0.5, MinionMath.getHopperSellRatio("budget_hopper"), 0.0001);
        assertEquals(0.0, MinionMath.getHopperSellRatio(null), 0.0001);
    }
}
