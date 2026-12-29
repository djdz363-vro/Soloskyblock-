package com.soloskyblock.minion;

/**
 * Pure-Java math helpers for Hypixel Skyblock minions (unit-testable without Bukkit).
 */
public final class MinionMath {

    public static final int MIN_TIER = 1;
    public static final int MAX_TIER = 11;

    private MinionMath() {
    }

    public static int clampTier(int tier) {
        if (tier < MIN_TIER) return MIN_TIER;
        if (tier > MAX_TIER) return MAX_TIER;
        return tier;
    }

    /**
     * Unlocked storage slots inside the minion GUI (mirrors Hypixel Skyblock progression).
     */
    public static int getStorageSlots(int tier) {
        int t = clampTier(tier);
        if (t <= 1) return 1;
        if (t == 2) return 3;
        if (t == 3 || t == 4) return 6;
        if (t == 5 || t == 6) return 9;
        if (t == 7 || t == 8) return 12;
        return 15; // Tier IX, X, XI
    }

    /**
     * Calculates effective time between actions taking fuel speed bonus into account.
     * In Hypixel Skyblock, effectiveTime = baseTime / (1 + bonusPercent).
     */
    public static double getEffectiveActionSeconds(double baseSeconds, double fuelSpeedBonus) {
        double safeBonus = Math.max(0.0, fuelSpeedBonus);
        return Math.max(0.5, baseSeconds / (1.0 + safeBonus));
    }

    /**
     * Computes how many items are produced during an elapsed offline/idle period.
     * Each full action cycle alternates between placing and harvesting (so 1 item per 2 actions),
     * matching Hypixel Skyblock's authentic minion cycle!
     */
    public static int computeOfflineItems(long elapsedMillis, double effectiveActionSeconds, int maxOfflineHours) {
        if (elapsedMillis <= 0 || effectiveActionSeconds <= 0.0) {
            return 0;
        }
        long capMillis = Math.max(1L, maxOfflineHours) * 3600L * 1000L;
        long clamped = Math.min(elapsedMillis, capMillis);
        double elapsedSeconds = clamped / 1000.0;
        double fullHarvestCycles = elapsedSeconds / (effectiveActionSeconds * 2.0);
        return (int) Math.floor(fullHarvestCycles);
    }

    /**
     * Computes total unlocked minion slots from the count of unique minion tier crafts.
     */
    public static int computeMinionSlots(int uniqueCraftCount, int baseSlots, int maxSlots) {
        int bonus = 0;
        if (uniqueCraftCount >= 5) bonus++;
        if (uniqueCraftCount >= 10) bonus++;
        if (uniqueCraftCount >= 15) bonus++;
        if (uniqueCraftCount >= 25) bonus++;
        if (uniqueCraftCount >= 35) bonus++;
        if (uniqueCraftCount >= 50) bonus++;
        if (uniqueCraftCount >= 65) bonus++;
        if (uniqueCraftCount >= 80) bonus++;
        return Math.min(maxSlots, baseSlots + bonus);
    }

    /**
     * Next fuel speed bonus from item id.
     */
    public static double getFuelSpeedBonus(String fuelItemId) {
        if (fuelItemId == null || fuelItemId.isEmpty()) {
            return 0.0;
        }
        String id = fuelItemId.toLowerCase();
        if (id.equals("enchanted_lava_bucket")) return 0.25;
        if (id.equals("enchanted_coal")) return 0.10;
        if (id.equals("coal")) return 0.05;
        return 0.0;
    }

    /**
     * Coins earned per item when overflow is sold via Budget Hopper (50% NPC sell price).
     */
    public static double getHopperSellRatio(String hopperItemId) {
        if (hopperItemId == null || hopperItemId.isEmpty()) {
            return 0.0;
        }
        if (hopperItemId.equalsIgnoreCase("budget_hopper")) {
            return 0.50;
        }
        return 0.0;
    }
}
