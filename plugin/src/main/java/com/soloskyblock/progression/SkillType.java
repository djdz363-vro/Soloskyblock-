package com.soloskyblock.progression;

import org.bukkit.Material;

/**
 * The 12 Fakepixel / Hypixel SkyBlock skills tracked by SoloSkyblock.
 */
public enum SkillType {

    FARMING("Farming", Material.GOLD_HOE, 0,
            "Harvest crops and shear sheep to earn Farming XP!",
            true,
            new String[]{
                    "&aFarmhand I",
                    "&7Grants &a+4 \u2618 Farming Fortune&7.",
                    "&7+2 \u2764 Health",
                    "&7Access to The Barn",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    MINING("Mining", Material.STONE_PICKAXE, 0,
            "Spelunk islands for ores and valuable materials to earn Mining XP!",
            true,
            new String[]{
                    "&aSpelunker I",
                    "&7Grants &a+4 \u2618 Mining Fortune&7.",
                    "&7+1 \u2748 Defense",
                    "&7Access to Gold Mine",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    COMBAT("Combat", Material.STONE_SWORD, 0,
            "Fight mobs and players to earn Combat XP!",
            true,
            new String[]{
                    "&aWarrior I",
                    "&7Deal &a+4% &7more damage to mobs.",
                    "&7+0.5% Crit Chance",
                    "&7Access to Spider's Den",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    FORAGING("Foraging", Material.SAPLING, 0,
            "Cut trees and forage for other plants to earn Foraging XP!",
            true,
            new String[]{
                    "&aLogger I",
                    "&7Grants &a+4 \u2618 Foraging Fortune&7.",
                    "&7+1 \u2741 Strength",
                    "&7Access to Birch Park",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    FISHING("Fishing", Material.FISHING_ROD, 0,
            "Visit your local pond to fish and earn Fishing XP!",
            true,
            new String[]{
                    "&aTreasure Hunter I",
                    "&7Increases the chance to find treasure",
                    "&7when fishing by &a+0.2&7.",
                    "&7+2 \u2764 Health",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    ENCHANTING("Enchanting", Material.ENCHANTMENT_TABLE, 0,
            "Enchant items to earn Enchanting XP!",
            false,
            new String[]{
                    "&aConjurer I",
                    "&7Gain &a+4% &7more experience orbs.",
                    "&7+0.5% \uA95C Ability Damage",
                    "&7+1 \u270E Intelligence",
                    "&7Scavenger Enchantment",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    ALCHEMY("Alchemy", Material.BREWING_STAND_ITEM, 0,
            "Brew potions to earn Alchemy XP!",
            false,
            new String[]{
                    "&aBrewer I",
                    "&7Potions that you brew have a",
                    "&a4% &7longer duration.",
                    "&7+1 \u270E Intelligence",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    RUNECRAFTING("Runecrafting", Material.MAGMA_CREAM, 0,
            "Slay bosses, runic mobs & fuse runes to earn Runecrafting XP!",
            false,
            new String[]{
                    "&aAccess to Level 1 Runes",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    SOCIAL("Social", Material.NAME_TAG, 0,
            "Gain Social XP for every new unique guest, hosting guests, and visiting islands!",
            false,
            new String[]{
                    "&7Ability to purchase Parkour Blocks",
                    "&7from Amelia",
                    "&7+25 Coins"
            }),
    CARPENTRY("Carpentry", Material.WORKBENCH, 0,
            "Craft items to earn Carpentry XP!",
            true,
            new String[]{
                    "&aLevel I Rewards",
                    "&7+1\u2764 Health",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            }),
    DUNGEONEERING("Dungeoneering", Material.SKULL_ITEM, 3,
            "Complete Dungeons to level up your classes!",
            false,
            new String[]{
                    "&cRequires Combat Level 15",
                    "&7to enter a Dungeon.",
                    "&7Dungeons are not available yet."
            }),
    TAMING("Taming", Material.MONSTER_EGG, 0,
            "Level up pets to earn Taming XP!",
            false,
            new String[]{
                    "&aZoologist I",
                    "&7+1 \u2663 Pet Luck",
                    "&7+5 Skyblock XP",
                    "&7+25 Coins"
            });

    private final String displayName;
    private final Material icon;
    private final int iconData;
    private final String description;
    private final boolean xpHook;
    private final String[] level1Rewards;

    SkillType(String displayName, Material icon, int iconData, String description,
              boolean xpHook, String[] level1Rewards) {
        this.displayName = displayName;
        this.icon = icon;
        this.iconData = iconData;
        this.description = description;
        this.xpHook = xpHook;
        this.level1Rewards = level1Rewards;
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

    public String getDescription() {
        return description;
    }

    /**
     * True when real gameplay in this plugin awards XP for this skill.
     * False means the skill starts at 0 XP and its XP source is a clear placeholder.
     */
    public boolean hasXpHook() {
        return xpHook;
    }

    public String[] getLevel1Rewards() {
        return level1Rewards.clone();
    }

    public static SkillType fromString(String name) {
        if (name == null) {
            return null;
        }
        for (SkillType type : values()) {
            if (type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
