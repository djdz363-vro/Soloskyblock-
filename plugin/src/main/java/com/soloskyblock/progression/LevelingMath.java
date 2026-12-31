package com.soloskyblock.progression;

/**
 * SkyBlock Leveling math (Classic Mode).
 * Total XP needed to reach level L is 100 * L * L.
 * Level: 0 -> 0 XP, 1 -> 100 XP, 2 -> 400 XP, 3 -> 900 XP ...
 */
public final class LevelingMath {

    public static final long XP_PER_LEVEL_UNIT = 100L;

    private LevelingMath() {
    }

    /** Total accumulated SkyBlock XP required to be at the given level. */
    public static long totalXpForLevel(int level) {
        if (level <= 0) {
            return 0L;
        }
        return XP_PER_LEVEL_UNIT * (long) level * (long) level;
    }

    public static int levelForXp(long totalXp) {
        if (totalXp <= 0L) {
            return 0;
        }
        int level = (int) Math.floor(Math.sqrt(totalXp / (double) XP_PER_LEVEL_UNIT));
        while (totalXpForLevel(level + 1) <= totalXp) {
            level++;
        }
        while (level > 0 && totalXpForLevel(level) > totalXp) {
            level--;
        }
        return level;
    }

    /** XP earned inside the current level. */
    public static long xpIntoLevel(long totalXp) {
        int level = levelForXp(totalXp);
        return Math.max(0L, totalXp - totalXpForLevel(level));
    }

    /** XP span of the current level (next threshold minus current threshold). */
    public static long xpForCurrentLevel(long totalXp) {
        int level = levelForXp(totalXp);
        return totalXpForLevel(level + 1) - totalXpForLevel(level);
    }

    public static int progressPercent(long totalXp) {
        long needed = xpForCurrentLevel(totalXp);
        if (needed <= 0L) {
            return 100;
        }
        return (int) Math.min(100L, Math.max(0L, (xpIntoLevel(totalXp) * 100L) / needed));
    }
}
