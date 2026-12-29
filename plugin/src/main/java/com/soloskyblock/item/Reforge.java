package com.soloskyblock.item;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Classic Hypixel Skyblock Blacksmith reforges for swords and armor.
 */
public enum Reforge {

    SHARP("Sharp", true, false, 1500.0,
            pair(StatType.CRIT_CHANCE, 14), pair(StatType.CRIT_DAMAGE, 35)),
    SPICY("Spicy", true, false, 2000.0,
            pair(StatType.STRENGTH, 8), pair(StatType.CRIT_CHANCE, 1), pair(StatType.CRIT_DAMAGE, 50)),
    HEROIC("Heroic", true, false, 2500.0,
            pair(StatType.STRENGTH, 25), pair(StatType.INTELLIGENCE, 80)),
    LEGENDARY("Legendary", true, false, 2500.0,
            pair(StatType.STRENGTH, 20), pair(StatType.CRIT_CHANCE, 10), pair(StatType.CRIT_DAMAGE, 20), pair(StatType.INTELLIGENCE, 20)),
    GENTLE("Gentle", true, false, 500.0,
            pair(StatType.STRENGTH, 10), pair(StatType.DAMAGE, 5)),
    ODD("Odd", true, false, 500.0,
            pair(StatType.CRIT_CHANCE, 15), pair(StatType.CRIT_DAMAGE, 10)),

    FIERCE("Fierce", false, true, 1500.0,
            pair(StatType.STRENGTH, 8), pair(StatType.CRIT_CHANCE, 5), pair(StatType.CRIT_DAMAGE, 14)),
    WISE("Wise", false, true, 1500.0,
            pair(StatType.HEALTH, 10), pair(StatType.INTELLIGENCE, 75), pair(StatType.SPEED, 2)),
    TITANIC("Titanic", false, true, 1500.0,
            pair(StatType.HEALTH, 35), pair(StatType.DEFENSE, 30)),
    PURE("Pure", false, true, 2000.0,
            pair(StatType.HEALTH, 8), pair(StatType.DEFENSE, 8), pair(StatType.STRENGTH, 8), pair(StatType.CRIT_CHANCE, 6), pair(StatType.SPEED, 2));

    private final String displayName;
    private final boolean weapon;
    private final boolean armor;
    private final double cost;
    private final Map<StatType, Integer> bonuses;

    @SafeVarargs
    Reforge(String displayName, boolean weapon, boolean armor, double cost, Object[]... entries) {
        this.displayName = displayName;
        this.weapon = weapon;
        this.armor = armor;
        this.cost = cost;
        Map<StatType, Integer> map = new EnumMap<StatType, Integer>(StatType.class);
        for (Object[] entry : entries) {
            map.put((StatType) entry[0], (Integer) entry[1]);
        }
        this.bonuses = Collections.unmodifiableMap(map);
    }

    private static Object[] pair(StatType type, int value) {
        return new Object[]{type, Integer.valueOf(value)};
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isWeapon() {
        return weapon;
    }

    public boolean isArmor() {
        return armor;
    }

    public double getCost() {
        return cost;
    }

    public Map<StatType, Integer> getBonuses() {
        return bonuses;
    }

    public static Reforge fromString(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
