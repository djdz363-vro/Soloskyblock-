package com.soloskyblock.progression;

/**
 * Pet Score reward math from the Fakepixel scan.
 */
public final class PetsMath {

    private static final int[] SCORE_THRESHOLDS = {10, 25, 50, 75, 100, 130, 175, 225, 275, 325, 375, 450, 500};

    private PetsMath() {
    }

    public static int maxScoreRewardMagicFind() {
        return SCORE_THRESHOLDS.length;
    }

    /** Bonus Magic Find granted at the given pet score (0..13). */
    public static int magicFindForScore(int score) {
        int magicFind = 0;
        for (int i = 0; i < SCORE_THRESHOLDS.length; i++) {
            if (score >= SCORE_THRESHOLDS[i]) {
                magicFind = i + 1;
            } else {
                break;
            }
        }
        return magicFind;
    }

    public static int getThresholdForMagicFind(int magicFind) {
        if (magicFind <= 0) {
            return 0;
        }
        int index = Math.min(magicFind, SCORE_THRESHOLDS.length) - 1;
        return SCORE_THRESHOLDS[index];
    }
}
