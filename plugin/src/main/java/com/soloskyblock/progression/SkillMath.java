package com.soloskyblock.progression;

/**
 * Pure skill XP / level math.
 *
 * XP needed to go from level L to L+1 is:
 *     base * (L + 1) * (L + 1)
 * With the default base of 50:
 *     Level 0 -> 1 = 50 XP (matches the Fakepixel scan)
 *     Level 1 -> 2 = 200 XP
 *     Level 2 -> 3 = 450 XP
 * Every threshold scales quadratically and is easy to re-tune with the base value.
 */
public final class SkillMath {

    public static final long DEFAULT_BASE_XP = 50L;
    public static final int DEFAULT_MAX_LEVEL = 50;

    private SkillMath() {
    }

    public static long xpForNextLevel(int currentLevel) {
        return xpForNextLevel(currentLevel, DEFAULT_BASE_XP);
    }

    public static long xpForNextLevel(int currentLevel, long baseXp) {
        if (currentLevel < 0) {
            return baseXp;
        }
        long next = (long) currentLevel + 1L;
        return baseXp * next * next;
    }

    public static long totalXpForLevel(int targetLevel) {
        return totalXpForLevel(targetLevel, DEFAULT_BASE_XP);
    }

    public static long totalXpForLevel(int targetLevel, long baseXp) {
        long total = 0L;
        for (int level = 0; level < targetLevel; level++) {
            total += xpForNextLevel(level, baseXp);
        }
        return total;
    }

    public static int levelFromXp(long totalXp) {
        return levelFromXp(totalXp, DEFAULT_BASE_XP, DEFAULT_MAX_LEVEL);
    }

    public static int levelFromXp(long totalXp, long baseXp, int maxLevel) {
        if (totalXp <= 0L) {
            return 0;
        }
        int level = 0;
        long remaining = totalXp;
        while (level < maxLevel) {
            long needed = xpForNextLevel(level, baseXp);
            if (remaining < needed) {
                break;
            }
            remaining -= needed;
            level++;
        }
        return level;
    }

    /** XP earned inside the current level (0 .. xpForNextLevel). */
    public static long xpIntoLevel(long totalXp) {
        return xpIntoLevel(totalXp, DEFAULT_BASE_XP, DEFAULT_MAX_LEVEL);
    }

    public static long xpIntoLevel(long totalXp, long baseXp, int maxLevel) {
        if (totalXp <= 0L) {
            return 0L;
        }
        long remaining = totalXp;
        for (int level = 0; level < maxLevel; level++) {
            long needed = xpForNextLevel(level, baseXp);
            if (remaining < needed) {
                return remaining;
            }
            remaining -= needed;
        }
        return 0L;
    }

    /** XP required for the current level to reach the next level, 0 at max level. */
    public static long xpForCurrentLevel(long totalXp) {
        return xpForCurrentLevel(totalXp, DEFAULT_BASE_XP, DEFAULT_MAX_LEVEL);
    }

    public static long xpForCurrentLevel(long totalXp, long baseXp, int maxLevel) {
        int level = levelFromXp(totalXp, baseXp, maxLevel);
        if (level >= maxLevel) {
            return 0L;
        }
        return xpForNextLevel(level, baseXp);
    }

    /** Progress in the current level as a whole percent (0..100). */
    public static int progressPercent(long totalXp) {
        return progressPercent(totalXp, DEFAULT_BASE_XP, DEFAULT_MAX_LEVEL);
    }

    public static int progressPercent(long totalXp, long baseXp, int maxLevel) {
        long needed = xpForCurrentLevel(totalXp, baseXp, maxLevel);
        if (needed <= 0L) {
            return 100;
        }
        long into = xpIntoLevel(totalXp, baseXp, maxLevel);
        return (int) Math.min(100L, Math.max(0L, (into * 100L) / needed));
    }
}
