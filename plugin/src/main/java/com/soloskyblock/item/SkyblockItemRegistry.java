package com.soloskyblock.item;

import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Registry of all Hypixel Skyblock-inspired custom items (1.8.8 / 1.8.9 safe materials).
 */
public class SkyblockItemRegistry {

    private final Map<String, SkyblockItem> items = new LinkedHashMap<String, SkyblockItem>();

    public SkyblockItemRegistry() {
        registerAll();
    }

    private void register(SkyblockItem item) {
        items.put(item.getId().toLowerCase(), item);
    }

    private void registerAll() {
        // --- Menu & Island Utility ---
        register(new SkyblockItem("skyblock_menu", "Skyblock Menu", Material.NETHER_STAR, 0, Rarity.COMMON, "")
                .lore("&7View all of your Skyblock", "&7progress, minions, settings,", "&7recipes, and island tools!", "", "&eClick to open!")
                .unbreakable(false));

        register(new SkyblockItem("damage_dummy", "Damage Dummy", Material.ARMOR_STAND, 0, Rarity.SPECIAL, "")
                .lore("&7Right click to place a target", "&7for testing your damage.",
                        "", "&7Single use. Right click the", "&7dummy to pick it up again."));

        register(new SkyblockItem("move_jerry", "Move Jerry", Material.MONSTER_EGG, 120, Rarity.COMMON, "")
                .lore("&7Place this egg on your island", "&7to move &aJerry &7to that spot!")
                .unbreakable(false));

        register(new SkyblockItem("day_saver", "Day Saver", Material.DAYLIGHT_DETECTOR, 0, Rarity.RARE, "")
                .ability("Permanent Day", "RIGHT CLICK", 0, 1,
                        "&7Locks your Private Island time",
                        "&7to bright sunny daylight!")
                .glow(true)
                .unbreakable(false));

        register(new SkyblockItem("night_saver", "Night Saver", Material.DAYLIGHT_DETECTOR, 0, Rarity.RARE, "")
                .ability("Permanent Night", "RIGHT CLICK", 0, 1,
                        "&7Locks your Private Island time",
                        "&7to peaceful starlit night!")
                .glow(true)
                .unbreakable(false));

        // --- Iconic Weapons ---
        register(new SkyblockItem("aote", "Aspect of the End", Material.DIAMOND_SWORD, 0, Rarity.RARE, "SWORD")
                .stat(StatType.DAMAGE, 100)
                .stat(StatType.STRENGTH, 100)
                .ability("Instant Transmission", "RIGHT CLICK", 50, 0,
                        "&7Teleport &a8 blocks &7ahead of",
                        "&7you and gain &a+50 &fSpeed",
                        "&7for &a3 seconds&7.")
                .sellPrice(2500));

        register(new SkyblockItem("aotv", "Aspect of the Void", Material.DIAMOND_SPADE, 0, Rarity.EPIC, "SWORD")
                .stat(StatType.DAMAGE, 100)
                .stat(StatType.STRENGTH, 100)
                .ability("Instant Transmission", "RIGHT CLICK", 50, 0,
                        "&7Teleport &a9 blocks &7ahead of",
                        "&7you and gain &a+50 &fSpeed",
                        "&7for &a3 seconds&7.",
                        "&eSneak + right-click &7to Etherwarp",
                        "&7up to &a57 blocks &7(180 Mana).")
                .sellPrice(5000));

        register(new SkyblockItem("hyperion", "Hyperion", Material.IRON_SWORD, 0, Rarity.MYTHIC, "SWORD")
                .stat(StatType.DAMAGE, 260)
                .stat(StatType.STRENGTH, 150)
                .stat(StatType.INTELLIGENCE, 350)
                .ability("Wither Impact", "RIGHT CLICK", 150, 1,
                        "&7Teleport &a10 blocks &7ahead of",
                        "&7you. Then implode dealing massive",
                        "&7damage to nearby enemies and",
                        "&7granting healing & absorption.")
                .glow(true)
                .sellPrice(10000));

        register(new SkyblockItem("rogue_sword", "Rogue Sword", Material.GOLD_SWORD, 0, Rarity.COMMON, "SWORD")
                .stat(StatType.DAMAGE, 20)
                .ability("Speed Boost", "RIGHT CLICK", 50, 0,
                        "&7Increases your movement &fSpeed",
                        "&7by &a+100 &7for &a30 seconds&7.")
                .sellPrice(10));

        register(new SkyblockItem("asotj", "Aspect of the Jerry", Material.WOOD_SWORD, 0, Rarity.COMMON, "SWORD")
                .stat(StatType.DAMAGE, 1)
                .ability("Parley", "RIGHT CLICK", 0, 5,
                        "&7Channel your inner Jerry.")
                .sellPrice(1));

        // --- Iconic Island Tools ---
        register(new SkyblockItem("grappling_hook", "Grappling Hook", Material.FISHING_ROD, 0, Rarity.UNCOMMON, "")
                .lore("&7Travel around your island in", "&7style using this Grappling Hook!", "", "&82 Second Cooldown")
                .sellPrice(100));

        register(new SkyblockItem("jungle_axe", "Jungle Axe", Material.WOOD_AXE, 0, Rarity.UNCOMMON, "AXE")
                .ability("Timber", "LEFT CLICK", 0, 2,
                        "&7A powerful axe which can break",
                        "&7up to &a10 connected wood blocks",
                        "&7in a single swing!")
                .enchant(Enchantment.DIG_SPEED, 3)
                .sellPrice(200));

        register(new SkyblockItem("treecapitator", "Treecapitator", Material.GOLD_AXE, 0, Rarity.EPIC, "AXE")
                .ability("Super Timber", "LEFT CLICK", 0, 2,
                        "&7A forceful gold axe which can",
                        "&7break up to &a35 connected logs",
                        "&7in a single swing!")
                .enchant(Enchantment.DIG_SPEED, 5)
                .glow(true)
                .sellPrice(5000));

        register(new SkyblockItem("rookie_pickaxe", "Rookie Pickaxe", Material.STONE_PICKAXE, 0, Rarity.COMMON, "PICKAXE")
                .lore("&7A reliable starter pickaxe", "&7for your Private Island!")
                .enchant(Enchantment.DIG_SPEED, 1)
                .sellPrice(10));

        register(new SkyblockItem("stonk", "Stonk", Material.GOLD_PICKAXE, 0, Rarity.EPIC, "PICKAXE")
                .lore("&7When mining End Stone, Cobblestone,", "&7or Stone, this pickaxe shreds", "&7blocks at lightning speed!")
                .enchant(Enchantment.DIG_SPEED, 6)
                .sellPrice(2000));

        register(new SkyblockItem("magical_water_bucket", "Magical Water Bucket", Material.WATER_BUCKET, 0, Rarity.COMMON, "")
                .lore("&7This Magical Water Bucket will", "&7never run out of water, no matter", "&7how many times you empty it!")
                .glow(true)
                .unbreakable(false)
                .sellPrice(50));

        register(new SkyblockItem("plumbers_sponge", "Plumber's Sponge", Material.SPONGE, 0, Rarity.UNCOMMON, "")
                .ability("Drain Water", "RIGHT CLICK", 0, 1,
                        "&7Instantly clears connected water",
                        "&7within &a5 blocks&7! Reusable.")
                .glow(true)
                .unbreakable(false)
                .sellPrice(250));

        register(new SkyblockItem("builders_wand", "Builder's Wand", Material.BLAZE_ROD, 0, Rarity.LEGENDARY, "")
                .ability("Grand Architect", "RIGHT CLICK", 0, 0,
                        "&7Click the face of a block to",
                        "&7extend all connected matching",
                        "&7blocks using items in your inventory!",
                        "&8Max 64 blocks per click.")
                .glow(true)
                .unbreakable(false)
                .sellPrice(5000));

        // --- Minion Upgrades & Fuel ---
        register(new SkyblockItem("compactor", "Compactor", Material.DROPPER, 0, Rarity.UNCOMMON, "MINION UPGRADE")
                .lore("&7Place in a minion's upgrade slot", "&7to automatically turn items into", "&7their &eblock form&7!")
                .glow(true)
                .unbreakable(false)
                .sellPrice(100));

        register(new SkyblockItem("super_compactor_3000", "Super Compactor 3000", Material.DROPPER, 0, Rarity.RARE, "MINION UPGRADE")
                .lore("&7Place in a minion's upgrade slot", "&7to automatically turn &e160 items", "&7into their &aEnchanted form&7!")
                .glow(true)
                .unbreakable(false)
                .sellPrice(2000));

        register(new SkyblockItem("budget_hopper", "Budget Hopper", Material.HOPPER, 0, Rarity.UNCOMMON, "MINION UPGRADE")
                .lore("&7Place in a minion's Automated", "&7Shipping slot to sell overflow", "&7items for &650% &7NPC value!")
                .glow(true)
                .unbreakable(false)
                .sellPrice(500));

        register(new SkyblockItem("enchanted_lava_bucket", "Enchanted Lava Bucket", Material.LAVA_BUCKET, 0, Rarity.EPIC, "MINION FUEL")
                .lore("&7Increases the speed of your", "&7minion by &a25%&7!", "&8Unlimited duration!")
                .glow(true)
                .unbreakable(false)
                .sellPrice(3000));

        // --- Enchanted Materials ---
        register(new SkyblockItem("enchanted_cobblestone", "Enchanted Cobblestone", Material.COBBLESTONE, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Cobblestone.")
                .glow(true).unbreakable(false).sellPrice(160));
        register(new SkyblockItem("enchanted_coal", "Enchanted Coal", Material.COAL, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Coal.", "&7Can also fuel minions (&a+10%&7).")
                .glow(true).unbreakable(false).sellPrice(320));
        register(new SkyblockItem("enchanted_iron", "Enchanted Iron", Material.IRON_INGOT, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Iron Ingot.")
                .glow(true).unbreakable(false).sellPrice(480));
        register(new SkyblockItem("enchanted_gold", "Enchanted Gold", Material.GOLD_INGOT, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Gold Ingot.")
                .glow(true).unbreakable(false).sellPrice(640));
        register(new SkyblockItem("enchanted_diamond", "Enchanted Diamond", Material.DIAMOND, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Diamond.")
                .glow(true).unbreakable(false).sellPrice(1280));
        register(new SkyblockItem("enchanted_oak_wood", "Enchanted Oak Wood", Material.LOG, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Oak Wood.")
                .glow(true).unbreakable(false).sellPrice(320));
        register(new SkyblockItem("enchanted_hay_bale", "Enchanted Hay Bale", Material.HAY_BLOCK, 0, Rarity.UNCOMMON, "")
                .lore("&7Crafted from 160x Wheat.")
                .glow(true).unbreakable(false).sellPrice(240));

        // --- Armor Sets (Farm Suit & Lapis Armor) ---
        Color farmYellow = Color.fromRGB(245, 220, 70);
        register(new SkyblockItem("farm_suit_helmet", "Farm Suit Helmet", Material.LEATHER_HELMET, 0, Rarity.COMMON, "HELMET")
                .stat(StatType.DEFENSE, 15).stat(StatType.SPEED, 5).leatherColor(farmYellow).sellPrice(25));
        register(new SkyblockItem("farm_suit_chestplate", "Farm Suit Chestplate", Material.LEATHER_CHESTPLATE, 0, Rarity.COMMON, "CHESTPLATE")
                .stat(StatType.DEFENSE, 35).stat(StatType.SPEED, 5).leatherColor(farmYellow).sellPrice(40));
        register(new SkyblockItem("farm_suit_leggings", "Farm Suit Leggings", Material.LEATHER_LEGGINGS, 0, Rarity.COMMON, "LEGGINGS")
                .stat(StatType.DEFENSE, 25).stat(StatType.SPEED, 5).leatherColor(farmYellow).sellPrice(35));
        register(new SkyblockItem("farm_suit_boots", "Farm Suit Boots", Material.LEATHER_BOOTS, 0, Rarity.COMMON, "BOOTS")
                .stat(StatType.DEFENSE, 15).stat(StatType.SPEED, 5).leatherColor(farmYellow).sellPrice(20));

        Color lapisBlue = Color.fromRGB(35, 85, 210);
        register(new SkyblockItem("lapis_helmet", "Lapis Armor Helmet", Material.SEA_LANTERN, 0, Rarity.UNCOMMON, "HELMET")
                .stat(StatType.HEALTH, 25).stat(StatType.DEFENSE, 25).stat(StatType.INTELLIGENCE, 25).sellPrice(120));
        register(new SkyblockItem("lapis_chestplate", "Lapis Armor Chestplate", Material.LEATHER_CHESTPLATE, 0, Rarity.UNCOMMON, "CHESTPLATE")
                .stat(StatType.HEALTH, 40).stat(StatType.DEFENSE, 40).stat(StatType.INTELLIGENCE, 25).leatherColor(lapisBlue).sellPrice(180));
        register(new SkyblockItem("lapis_leggings", "Lapis Armor Leggings", Material.LEATHER_LEGGINGS, 0, Rarity.UNCOMMON, "LEGGINGS")
                .stat(StatType.HEALTH, 35).stat(StatType.DEFENSE, 35).stat(StatType.INTELLIGENCE, 25).leatherColor(lapisBlue).sellPrice(150));
        register(new SkyblockItem("lapis_boots", "Lapis Armor Boots", Material.LEATHER_BOOTS, 0, Rarity.UNCOMMON, "BOOTS")
                .stat(StatType.HEALTH, 20).stat(StatType.DEFENSE, 20).stat(StatType.INTELLIGENCE, 25).leatherColor(lapisBlue).sellPrice(100));
    }

    public SkyblockItem getDefinition(String id) {
        if (id == null) {
            return null;
        }
        return items.get(id.toLowerCase());
    }

    public SkyblockItem getDefinition(ItemStack stack) {
        return getDefinition(ItemTagUtil.getSkyblockId(stack));
    }

    public ItemStack createItem(String id, int amount) {
        SkyblockItem def = getDefinition(id);
        return def == null ? null : def.build(amount);
    }

    public ItemStack createItem(String id, int amount, Reforge reforge) {
        SkyblockItem def = getDefinition(id);
        return def == null ? null : def.build(amount, reforge);
    }

    public Collection<SkyblockItem> getAllDefinitions() {
        return Collections.unmodifiableCollection(items.values());
    }

    public Set<String> getAllIds() {
        return Collections.unmodifiableSet(items.keySet());
    }
}
