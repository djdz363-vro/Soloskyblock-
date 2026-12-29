package com.soloskyblock.item;

/**
 * Hypixel Skyblock stat types and lore formatting.
 */
public enum StatType {
    DAMAGE("Damage", "&c", ""),
    STRENGTH("Strength", "&c", ""),
    CRIT_CHANCE("Crit Chance", "&c", "%"),
    CRIT_DAMAGE("Crit Damage", "&c", "%"),
    HEALTH("Health", "&a", ""),
    DEFENSE("Defense", "&a", ""),
    SPEED("Speed", "&a", ""),
    INTELLIGENCE("Intelligence", "&a", "");

    private final String displayName;
    private final String valueColor;
    private final String suffix;

    StatType(String displayName, String valueColor, String suffix) {
        this.displayName = displayName;
        this.valueColor = valueColor;
        this.suffix = suffix;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getValueColor() {
        return valueColor;
    }

    public String getSuffix() {
        return suffix;
    }

    public String formatLine(int value) {
        String sign = value >= 0 ? "+" : "";
        return "&7" + displayName + ": " + valueColor + sign + value + suffix;
    }
}
