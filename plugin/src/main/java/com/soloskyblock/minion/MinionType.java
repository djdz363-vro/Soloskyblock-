package com.soloskyblock.minion;

import org.bukkit.Color;
import org.bukkit.Material;

/**
 * Minion types inspired by Hypixel Skyblock (all materials 1.8.8/1.8.9 safe).
 */
public enum MinionType {

    COBBLESTONE(
            "Cobblestone",
            Material.COBBLESTONE,
            Material.COBBLESTONE,
            Material.COBBLESTONE,
            0,
            Material.WOOD_PICKAXE,
            "enchanted_cobblestone",
            160,
            null, // Already a block
            0,
            1.0,
            Color.fromRGB(130, 130, 130),
            new double[]{14.0, 14.0, 12.0, 12.0, 10.0, 10.0, 9.0, 9.0, 8.0, 8.0, 7.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    ),
    COAL(
            "Coal",
            Material.COAL_ORE,
            Material.COAL_ORE,
            Material.COAL,
            0,
            Material.WOOD_PICKAXE,
            "enchanted_coal",
            160,
            Material.COAL_BLOCK,
            9,
            2.0,
            Color.fromRGB(45, 45, 45),
            new double[]{15.0, 15.0, 13.0, 13.0, 12.0, 12.0, 10.0, 10.0, 9.0, 9.0, 7.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    ),
    IRON(
            "Iron",
            Material.IRON_ORE,
            Material.IRON_ORE,
            Material.IRON_INGOT,
            0,
            Material.STONE_PICKAXE,
            "enchanted_iron",
            160,
            Material.IRON_BLOCK,
            9,
            3.0,
            Color.fromRGB(210, 210, 220),
            new double[]{17.0, 17.0, 15.0, 15.0, 14.0, 14.0, 12.0, 12.0, 10.0, 10.0, 8.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    ),
    GOLD(
            "Gold",
            Material.GOLD_ORE,
            Material.GOLD_ORE,
            Material.GOLD_INGOT,
            0,
            Material.IRON_PICKAXE,
            "enchanted_gold",
            160,
            Material.GOLD_BLOCK,
            9,
            4.0,
            Color.fromRGB(245, 200, 45),
            new double[]{22.0, 22.0, 20.0, 20.0, 18.0, 18.0, 16.0, 16.0, 14.0, 14.0, 11.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    ),
    DIAMOND(
            "Diamond",
            Material.DIAMOND_ORE,
            Material.DIAMOND_ORE,
            Material.DIAMOND,
            0,
            Material.DIAMOND_PICKAXE,
            "enchanted_diamond",
            160,
            Material.DIAMOND_BLOCK,
            9,
            8.0,
            Color.fromRGB(70, 220, 235),
            new double[]{29.0, 29.0, 27.0, 27.0, 25.0, 25.0, 22.0, 22.0, 19.0, 19.0, 15.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    ),
    OAK(
            "Oak",
            Material.LOG,
            Material.LOG,
            Material.LOG,
            0,
            Material.WOOD_AXE,
            "enchanted_oak_wood",
            160,
            null,
            0,
            2.0,
            Color.fromRGB(130, 95, 50),
            new double[]{24.0, 24.0, 22.0, 22.0, 20.0, 20.0, 18.0, 18.0, 16.0, 16.0, 13.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    ),
    WHEAT(
            "Wheat",
            Material.HAY_BLOCK,
            Material.CROPS,
            Material.WHEAT,
            0,
            Material.WOOD_HOE,
            "enchanted_hay_bale",
            160,
            Material.HAY_BLOCK,
            9,
            1.5,
            Color.fromRGB(235, 210, 90),
            new double[]{15.0, 15.0, 13.0, 13.0, 11.0, 11.0, 10.0, 10.0, 9.0, 9.0, 7.0},
            new int[]{80, 160, 320, 512, 8, 16, 32, 64, 128, 256, 512}
    );

    private final String displayName;
    private final Material headBlock;
    private final Material placedBlock;
    private final Material dropMaterial;
    private final int dropData;
    private final Material toolMaterial;
    private final String enchantedItemId;
    private final int enchantedRatio;
    private final Material compactBlock;
    private final int compactRatio;
    private final double npcSellPrice;
    private final Color armorColor;
    private final double[] actionSecondsByTier; // index 0 = Tier I, index 10 = Tier XI
    private final int[] upgradeCostByTier;      // index 0 = craft Tier I, index 1..10 = upgrade to Tier II..XI (for tiers >=5, uses enchanted!)

    MinionType(String displayName,
               Material headBlock,
               Material placedBlock,
               Material dropMaterial,
               int dropData,
               Material toolMaterial,
               String enchantedItemId,
               int enchantedRatio,
               Material compactBlock,
               int compactRatio,
               double npcSellPrice,
               Color armorColor,
               double[] actionSecondsByTier,
               int[] upgradeCostByTier) {
        this.displayName = displayName;
        this.headBlock = headBlock;
        this.placedBlock = placedBlock;
        this.dropMaterial = dropMaterial;
        this.dropData = dropData;
        this.toolMaterial = toolMaterial;
        this.enchantedItemId = enchantedItemId;
        this.enchantedRatio = enchantedRatio;
        this.compactBlock = compactBlock;
        this.compactRatio = compactRatio;
        this.npcSellPrice = npcSellPrice;
        this.armorColor = armorColor;
        this.actionSecondsByTier = actionSecondsByTier;
        this.upgradeCostByTier = upgradeCostByTier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getHeadBlock() {
        return headBlock;
    }

    public Material getPlacedBlock() {
        return placedBlock;
    }

    public Material getDropMaterial() {
        return dropMaterial;
    }

    public int getDropData() {
        return dropData;
    }

    public Material getToolMaterial() {
        return toolMaterial;
    }

    public String getEnchantedItemId() {
        return enchantedItemId;
    }

    public int getEnchantedRatio() {
        return enchantedRatio;
    }

    public Material getCompactBlock() {
        return compactBlock;
    }

    public int getCompactRatio() {
        return compactRatio;
    }

    public double getNpcSellPrice() {
        return npcSellPrice;
    }

    public Color getArmorColor() {
        return armorColor;
    }

    public double getBaseActionSeconds(int tier) {
        int idx = Math.max(0, Math.min(10, tier - 1));
        return actionSecondsByTier[idx];
    }

    public boolean upgradeUsesEnchanted(int nextTier) {
        return nextTier >= 5;
    }

    public int getUpgradeAmount(int nextTier) {
        int idx = Math.max(0, Math.min(10, nextTier - 1));
        return upgradeCostByTier[idx];
    }

    public static MinionType fromString(String name) {
        if (name == null) {
            return null;
        }
        String norm = name.trim().toUpperCase();
        if (norm.equals("COBBLE")) {
            return COBBLESTONE;
        }
        if (norm.equals("WOOD") || norm.equals("LOG")) {
            return OAK;
        }
        try {
            return valueOf(norm);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
