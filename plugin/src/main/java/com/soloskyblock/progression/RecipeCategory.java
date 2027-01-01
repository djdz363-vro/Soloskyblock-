package com.soloskyblock.progression;

import org.bukkit.Material;

/**
 * Recipe Book categories. The target counts are the Fakepixel scan reference numbers,
 * NOT the number of recipes that exist in this plugin.
 */
public enum RecipeCategory {

    FARMING("Farming", Material.GOLD_HOE, 162),
    MINING("Mining", Material.STONE_PICKAXE, 234),
    COMBAT("Combat", Material.STONE_SWORD, 87),
    FISHING("Fishing", Material.FISHING_ROD, 81),
    FORAGING("Foraging", Material.SAPLING, 40),
    ALCHEMY("Alchemy", Material.BREWING_STAND_ITEM, 21),
    SLAYER("Slayer", Material.BOW, 136),
    ENCHANTING("Enchanting", Material.ENCHANTMENT_TABLE, 39),
    TRADES("Trades", Material.EMERALD, 24);

    private final String displayName;
    private final Material icon;
    private final int FakepixelTargetCount;

    RecipeCategory(String displayName, Material icon, int targetCount) {
        this.displayName = displayName;
        this.icon = icon;
        this.FakepixelTargetCount = targetCount;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    /** Reference target from the Fakepixel scan (not the plugin's real recipe count). */
    public int getReferenceTargetCount() {
        return FakepixelTargetCount;
    }
}
