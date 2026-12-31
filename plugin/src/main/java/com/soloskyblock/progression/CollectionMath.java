package com.soloskyblock.progression;

/**
 * Pure collection tier math. Every collection item uses the same clear tier ladder.
 */
public final class CollectionMath {

    /** Tier thresholds: Tier I..IX. */
    private static final long[] TIER_THRESHOLDS = {10L, 25L, 50L, 100L, 200L, 500L, 1000L, 2500L, 5000L};
    private static final String[] TIER_NAMES = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

    private CollectionMath() {
    }

    public static int maxTier() {
        return TIER_THRESHOLDS.length;
    }

    /** Threshold (total items collected) required to reach the given 1-based tier. */
    public static long thresholdForTier(int tier) {
        if (tier <= 0) {
            return 0L;
        }
        int index = Math.min(tier, TIER_THRESHOLDS.length) - 1;
        return TIER_THRESHOLDS[index];
    }

    /** Tier reached with the given collected amount (0 = not started, 1..9). */
    public static int tierForCount(long count) {
        int tier = 0;
        for (int i = 0; i < TIER_THRESHOLDS.length; i++) {
            if (count >= TIER_THRESHOLDS[i]) {
                tier = i + 1;
            } else {
                break;
            }
        }
        return tier;
    }

    /** Items still needed for the next tier, or 0 at max tier. */
    public static long amountToNextTier(long count) {
        int tier = tierForCount(count);
        if (tier >= TIER_THRESHOLDS.length) {
            return 0L;
        }
        return Math.max(0L, TIER_THRESHOLDS[tier] - count);
    }

    public static String tierName(int tier) {
        if (tier <= 0) {
            return "0";
        }
        int index = Math.min(tier, TIER_NAMES.length) - 1;
        return TIER_NAMES[index];
    }

    public static String tierRoman(int tier) {
        return tierName(tier);
    }
}
