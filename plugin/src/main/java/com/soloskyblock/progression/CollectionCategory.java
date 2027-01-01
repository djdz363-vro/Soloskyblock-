package com.soloskyblock.progression;

import org.bukkit.Material;

/**
 * Collection categories with the item targets observed on the Fakepixel scan
 * (Farming 20, Mining 22, Combat 11, Foraging 6, Fishing 11, Boss 7 = 77 total).
 */
public enum CollectionCategory {

    FARMING("Farming", Material.GOLD_HOE, 0, 20),
    MINING("Mining", Material.STONE_PICKAXE, 0, 22),
    COMBAT("Combat", Material.STONE_SWORD, 0, 11),
    FORAGING("Foraging", Material.SAPLING, 0, 6),
    FISHING("Fishing", Material.FISHING_ROD, 0, 11),
    BOSS("Boss", Material.SKULL_ITEM, 3, 7);

    private final String displayName;
    private final Material icon;
    private final int iconData;
    private final int targetItemCount;

    CollectionCategory(String displayName, Material icon, int iconData, int targetItemCount) {
        this.displayName = displayName;
        this.icon = icon;
        this.iconData = iconData;
        this.targetItemCount = targetItemCount;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    public int getIconData() {
        return iconData;
    }

    public int getTargetItemCount() {
        return targetItemCount;
    }
}
