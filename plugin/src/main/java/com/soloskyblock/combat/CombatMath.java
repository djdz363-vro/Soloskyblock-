package com.soloskyblock.combat;

/** Damage formulas, kept free of Bukkit so they can be tested alone. */
public final class CombatMath {
    /** How strongly Intelligence raises ability damage. */
    public static final double INTELLIGENCE_SCALING = 0.3;

    private CombatMath() {
    }

    /** roll is a random number from 0 (inclusive) to 100 (exclusive). */
    public static boolean isCrit(int critChance, double roll) {
        return roll < critChance;
    }

    public static double critMultiplier(int critDamage) {
        return 1.0 + Math.max(0, critDamage) / 100.0;
    }

    public static double strengthMultiplier(int strength) {
        return 1.0 + Math.max(0, strength) / 100.0;
    }

    public static double magic(double baseDamage, int intelligence) {
        return baseDamage * (1.0 + Math.max(0, intelligence) / 100.0 * INTELLIGENCE_SCALING);
    }
}
