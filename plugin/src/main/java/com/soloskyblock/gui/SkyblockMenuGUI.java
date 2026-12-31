package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.minion.MinionData;
import com.soloskyblock.player.PlayerStats;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import com.soloskyblock.util.RomanNumeral;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Main Hypixel Skyblock-style menu plus sub-menus (Settings, Bank, Minions, Reset Confirm).
 */
public final class SkyblockMenuGUI {

    private SkyblockMenuGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player, IslandData island) {
        MenuHolder holder = new MenuHolder(MenuType.MAIN, island);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Skyblock Menu"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        PlayerStats stats = plugin.getPlayerManager().getStats(player);
        com.soloskyblock.progression.SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        int placed = plugin.getMinionManager().getMinionsByOwner(player.getUniqueId()).size();
        int maxSlots = plugin.getMinionManager().getMaxMinionSlots(player.getUniqueId());

        // 13 - Profile skull with all 22 scanned stats
        inv.setItem(13, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aYour Skyblock Profile")
                .lore(
                        "&c\u2764 Health &f" + stats.health,
                        "&a\u2748 Defense &f" + stats.defense,
                        "&c\u2741 Strength &f" + stats.strength,
                        "&f\u2726 Speed &f" + stats.speed,
                        "&9\u2623 Crit Chance &f" + stats.critChance + "%",
                        "&9\u2620 Crit Damage &f" + stats.critDamage + "%",
                        "&b\u270E Intelligence &f" + stats.intelligence,
                        "&c\u2694 Bonus Attack Speed &f" + stats.bonusAttackSpeed + "%",
                        "&6\u2E15 Mining Speed &f" + stats.miningSpeed,
                        "&3\u1D11 Sea Creature Chance &f" + stats.seaCreatureChance + "%",
                        "&d\u272F Magic Find &f" + stats.magicFind + "%",
                        "&a\u2663 Pet Luck &f" + stats.petLuck,
                        "&f\u2742 True Defense &f" + stats.trueDefense,
                        "&c// Ferocity &f" + stats.ferocity + "%",
                        "&c\u2763 Vitality &f" + stats.vitality,
                        "&d\u2604 Mending &f" + stats.mending,
                        "&b\u0E51 Ability Damage &f" + stats.abilityDamage + "%",
                        "&6\u2618 Mining Fortune &f" + stats.miningFortune,
                        "&6\u2618 Ore Fortune &f" + stats.oreFortune,
                        "&6\u2618 Farming Fortune &f" + stats.farmingFortune,
                        "&6\u2618 Foraging Fortune &f" + stats.foragingFortune,
                        "&b\u2602 Fishing Speed &f" + stats.fishingSpeed,
                        "",
                        "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()),
                        "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()),
                        "",
                        "&eClick to view your profile!"
                )
                .build());

        // 19 - Your Skills
        inv.setItem(19, new ItemBuilder(Material.DIAMOND_SWORD, 1)
                .name("&aYour Skills")
                .lore(
                        "&7View your Skill progression and",
                        "&7rewards.",
                        "",
                        "&7Also accessible via &e/skills",
                        "&7.",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 20 - Collection
        int unlockedCollections = CollectionGUI.countUnlockedItems(data);
        int totalCollections = com.soloskyblock.progression.CollectionCatalog.getTotalItems();
        int collectionPercent = totalCollections == 0 ? 0 : (unlockedCollections * 100) / totalCollections;
        inv.setItem(20, new ItemBuilder(Material.PAINTING, 1)
                .name("&aCollection")
                .lore(
                        "&7View all of the items available in Skyblock.",
                        "&7Collect more of an item to unlock",
                        "&7rewards on your way to becoming a",
                        "&7master of Skyblock!",
                        "",
                        "&7Collection Unlocked: &f" + collectionPercent + "%",
                        "&f" + unlockedCollections + "&7/&f" + totalCollections,
                        "&7Also accessible via &e/collection",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 21 - Recipe Book
        int unlockedRecipes = RecipeBookGUI.countUnlockedProjectRecipes(data);
        int projectRecipes = com.soloskyblock.progression.RecipeCatalog.getProjectTotal();
        int recipePercent = projectRecipes == 0 ? 0 : (unlockedRecipes * 100) / projectRecipes;
        inv.setItem(21, new ItemBuilder(Material.BOOK, 1)
                .name("&aRecipe Book")
                .lore(
                        "&7Through your adventure, you will unlock",
                        "&7recipes for all kinds of special items!",
                        "&7You can view how to craft them here.",
                        "",
                        "&7SoloSkyblock recipes unlocked: &f" + recipePercent + "%",
                        "&f" + unlockedRecipes + "&7/&f" + projectRecipes,
                        "&8Fakepixel reference: 0/642",
                        "&7Also accessible via &e/recipes",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 22 - SkyBlock Leveling
        long sbXp = data.getSkyblockXp();
        int sbLevel = data.getSkyblockLevel();
        inv.setItem(22, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aSkyBlock Leveling")
                .lore(
                        "&7Classic Mode",
                        "&7Your level: &e[" + sbLevel + "]",
                        "&7You have: &b" + ColorUtil.formatInt(sbXp) + " XP",
                        "",
                        "&7Determine how far you've progressed in",
                        "&7SkyBlock and earn rewards from",
                        "&7completing unique tasks.",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 23 - Quest Log
        inv.setItem(23, new ItemBuilder(Material.BOOK_AND_QUILL, 1)
                .name("&aQuest Log")
                .lore(
                        "&7View your active quests,",
                        "&7progress, and rewards.",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 24 - Calendar and Events
        long now = System.currentTimeMillis();
        com.soloskyblock.progression.CalendarMath.ScheduledEvent nextEvent =
                com.soloskyblock.progression.CalendarMath.nextEvent(now);
        com.soloskyblock.progression.CalendarMath.ScheduledEvent activeEvent =
                com.soloskyblock.progression.CalendarMath.getActiveEvent(now);
        inv.setItem(24, new ItemBuilder(Material.WATCH, 1)
                .name("&aCalendar and Events")
                .lore(
                        "&7View the Skyblock Calendar,",
                        "&7upcoming events, and event rewards!",
                        "",
                        "&7Active event: " + (activeEvent == null ? "&fnone" : "&e" + activeEvent.event.name),
                        "&7Next Event: &e" + nextEvent.event.name,
                        "&7Starting in: &f" + com.soloskyblock.progression.CalendarMath.formatCountdown(nextEvent.millisUntilStart(now)),
                        "",
                        "&eClick to view!"
                )
                .build());

        // 25 - Storage
        inv.setItem(25, new ItemBuilder(Material.ENDER_CHEST, 1)
                .name("&aStorage")
                .lore(
                        "&7Store global items that you want to",
                        "&7access at any time from anywhere here.",
                        "",
                        "&7Also accessible via &e/storage",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 29 - Your Bags
        inv.setItem(29, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aYour Bags")
                .lore(
                        "&7Different bags allow you to store",
                        "&7many different items inside!",
                        "",
                        "&7Also accessible via &e/bags",
                        "",
                        "&eClick to open!"
                )
                .build());

        // 30 - Pets
        inv.setItem(30, new ItemBuilder(Material.BONE, 1)
                .name("&aPets")
                .lore(
                        "&7View and manage all of your Pets.",
                        "&7Level up your pets faster by",
                        "&7gaining xp in their favorite skill!",
                        "",
                        "&7Selected pet: &fnone",
                        "&7Also accessible via &e/pets",
                        "",
                        "&eClick to view!"
                )
                .build());

        // 31 - Crafting Table
        inv.setItem(31, new ItemBuilder(Material.WORKBENCH, 1)
                .name("&aCrafting Table")
                .lore(
                        "&7Opens the crafting grid.",
                        "&7Also accessible via &e/craft",
                        "",
                        "&eClick to open!"
                )
                .build());

        // 32 - Wardrobe (locked, requires SkyBlock level 5)
        boolean wardrobeUnlocked = sbLevel >= 5;
        inv.setItem(32, new ItemBuilder(Material.INK_SACK, 1, wardrobeUnlocked ? 10 : 1)
                .name("&cWardrobe")
                .lore(
                        "&7Store armor sets and quickly swap",
                        "&7between them!",
                        "",
                        wardrobeUnlocked ? "&aUnlocked!" : "&cRequires SkyBlock level 5.",
                        "&7Your SkyBlock level: &e" + sbLevel,
                        "&7Wardrobe storage is not available yet in this phase."
                )
                .build());

        // 33 - Personal Bank (existing bank stays accessible)
        inv.setItem(33, new ItemBuilder(Material.GOLD_INGOT, 1)
                .name("&6Personal Bank")
                .lore(
                        "&7Contact your Banker from anywhere.",
                        "&8Fakepixel requires Emerald Collection VI.",
                        "&7Bank access is always open in SoloSkyblock.",
                        "",
                        "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()),
                        "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()),
                        "",
                        "&eClick to manage!"
                )
                .build());

        // 38 - Jerry's Workshop warp (event placeholder)
        inv.setItem(38, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner("Jerry")
                .name("&bWarp to: &cJerry's Workshop")
                .lore(
                        "&7Teleports you to Jerry's",
                        "&7Workshop. Available for a",
                        "&7limited time!",
                        "",
                        "&cThis event is not active on this server.",
                        "&eClick to try!"
                )
                .build());

        // 47 - Fast Travel
        inv.setItem(47, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&bFast Travel")
                .lore(
                        "&7Teleport to islands you've",
                        "&7already visited.",
                        "",
                        "&7Also accessible via &e/warp",
                        "",
                        "&eClick to pick location!"
                )
                .build());

        // 48 - Profile Management
        inv.setItem(48, new ItemBuilder(Material.NAME_TAG, 1)
                .name("&aProfile Management")
                .lore(
                        "&7You can have multiple Skyblock",
                        "&7profiles at the same time.",
                        "&7Each profile has its own island,",
                        "&7inventory, quest log...",
                        "",
                        "&7Profiles: &f1/2",
                        "&7Playing on: &a" + player.getName(),
                        "&7Also accessible via &e/profiles",
                        "",
                        "&eClick to manage!"
                )
                .build());

        // 49 - Close
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());

        // 50 - Settings
        inv.setItem(50, new ItemBuilder(Material.REDSTONE_TORCH_ON, 1)
                .name("&aSettings")
                .lore(
                        "&7View and edit your Skyblock",
                        "&7settings.",
                        "",
                        "&7Also accessible via &e/viewsettings",
                        "",
                        "&eClick to view!"
                )
                .build());

        // Existing SoloSkyblock features kept in unused slots
        inv.setItem(10, new ItemBuilder(Material.COBBLESTONE, 1)
                .name("&aIsland Minions")
                .lore(
                        "&7View and track all minions placed",
                        "&7on your Private Island.",
                        "",
                        "&7Placed: &e" + placed + "&7/&e" + maxSlots,
                        "&7Unique Crafts: &b" + island.getCraftedMinions().size(),
                        "",
                        "&eClick to view!"
                )
                .glow(true)
                .build());

        inv.setItem(11, new ItemBuilder(Material.EMERALD, 1)
                .name("&aIsland Merchant")
                .lore(
                        "&7Buy starter blocks, tools, upgrades,",
                        "&7and sell your harvested resources!",
                        "",
                        "&eClick to open!"
                )
                .build());

        inv.setItem(12, new ItemBuilder(Material.ANVIL, 1)
                .name("&bBlacksmith Reforge")
                .lore(
                        "&7Reforge your Skyblock swords and",
                        "&7armor for bonus stats!",
                        "",
                        "&eClick to open!"
                )
                .build());

        inv.setItem(15, new ItemBuilder(Material.MONSTER_EGG, 1, 120)
                .name("&aJerry's Island Guide")
                .lore("&7Talk to Jerry, change biomes,", "&7or grab a Move Jerry egg.", "", "&eClick to open!")
                .build());

        inv.setItem(16, new ItemBuilder(Material.BED, 1)
                .name("&aTeleport to Island Spawn")
                .lore("&7Warps you straight back to your", "&7Private Island bedrock spawn!", "", "&eClick to teleport!")
                .build());

        inv.setItem(26, new ItemBuilder(Material.TNT, 1)
                .name("&cReset Private Island")
                .lore("&7Clears your island and rebuilds", "&7the starter island from scratch.", "", "&cClick to confirm!")
                .build());

        inv.setItem(45, new ItemBuilder(Material.REDSTONE_COMPARATOR, 1)
                .name("&aIsland Settings")
                .lore(
                        "&7Customize Time, Mob Spawning,",
                        "&7Void Safety, PvP, and Biomes.",
                        "",
                        "&eClick to configure!"
                )
                .build());

        player.openInventory(inv);
    }

    public static void openSettings(SoloSkyblockPlugin plugin, Player player, IslandData island) {
        MenuHolder holder = new MenuHolder(MenuType.SETTINGS, island);
        Inventory inv = Bukkit.createInventory(holder, 36, ColorUtil.color("&8Island Settings"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, bg);
        }

        inv.setItem(10, new ItemBuilder(Material.WATCH, 1)
                .name("&eTime Mode: &6" + island.getTimeMode())
                .lore("&7Cycles between:", "&7CYCLE → DAY → NIGHT", "", "&eClick to switch!")
                .build());

        inv.setItem(12, new ItemBuilder(Material.ROTTEN_FLESH, 1)
                .name("&eMob Spawning: " + (island.isMobSpawning() ? "&aON" : "&cOFF"))
                .lore("&7Allow hostile mobs to spawn", "&7on dark blocks on your island.", "", "&eClick to toggle!")
                .build());

        inv.setItem(14, new ItemBuilder(Material.FEATHER, 1)
                .name("&eVoid Coin Protection: " + (island.isVoidSave() ? "&aON" : "&cOFF"))
                .lore("&7When ON, falling into the void", "&7won't deduct purse coins.", "", "&eClick to toggle!")
                .build());

        inv.setItem(16, new ItemBuilder(Material.IRON_SWORD, 1)
                .name("&eIsland PvP: " + (island.isPvpEnabled() ? "&aON" : "&cOFF"))
                .lore("&7Toggle PvP inside your island.", "", "&eClick to toggle!")
                .build());

        inv.setItem(22, new ItemBuilder(Material.SAPLING, 1)
                .name("&aIsland Biome: &b" + island.getBiome().name())
                .lore("&7Click to open Jerry's", "&7Biome Selector!", "", "&eClick to open!")
                .build());

        inv.setItem(31, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").build());
        player.openInventory(inv);
    }

    public static void openBank(SoloSkyblockPlugin plugin, Player player, IslandData island) {
        MenuHolder holder = new MenuHolder(MenuType.BANK, island);
        Inventory inv = Bukkit.createInventory(holder, 36, ColorUtil.color("&8Personal Bank"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, bg);
        }

        inv.setItem(11, new ItemBuilder(Material.CHEST, 1)
                .name("&aDeposit All")
                .lore("&7Move all purse coins into your Bank.", "", "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()), "", "&eClick to deposit!")
                .build());
        inv.setItem(13, new ItemBuilder(Material.GOLD_BLOCK, 1)
                .name("&6Bank Balance")
                .lore("&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()), "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()))
                .glow(true)
                .build());
        inv.setItem(15, new ItemBuilder(Material.DROPPER, 1)
                .name("&eWithdraw All")
                .lore("&7Move all bank coins into your Purse.", "", "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()), "", "&eClick to withdraw!")
                .build());

        inv.setItem(31, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").build());
        player.openInventory(inv);
    }

    public static void openMinionList(SoloSkyblockPlugin plugin, Player player, IslandData island) {
        MenuHolder holder = new MenuHolder(MenuType.MINIONS, island);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Island Minions"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        List<MinionData> list = new ArrayList<MinionData>(plugin.getMinionManager().getMinionsByOwner(player.getUniqueId()));
        int placed = list.size();
        int max = plugin.getMinionManager().getMaxMinionSlots(player.getUniqueId());
        inv.setItem(4, new ItemBuilder(Material.NETHER_STAR, 1)
                .name("&aMinion Summary")
                .lore(
                        "&7Placed: &e" + placed + "&7/&e" + max,
                        "&7Unique Crafts: &b" + island.getCraftedMinions().size(),
                        "",
                        "&7Craft more unique minion tiers to",
                        "&7unlock additional minion slots!"
                )
                .build());

        int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };
        for (int i = 0; i < slots.length && i < list.size(); i++) {
            MinionData m = list.get(i);
            inv.setItem(slots[i], new ItemBuilder(m.getType().getHeadBlock(), 1)
                    .name("&9" + m.getType().getDisplayName() + " Minion " + RomanNumeral.toRoman(m.getTier()))
                    .lore(
                            "&7Status: " + m.getStatusText(),
                            "&7Resources Generated: &b" + ColorUtil.formatInt(m.getTotalResources()),
                            "&7Hopper Coins: &6" + ColorUtil.formatCoins(m.getStoredCoins()),
                            "&7Location: &f" + m.getLocation().getBlockX() + ", " + m.getLocation().getBlockY() + ", " + m.getLocation().getBlockZ(),
                            "",
                            "&eClick to open Minion GUI!"
                    )
                    .build());
            holder.getMinionSlots().put(slots[i], m);
        }

        inv.setItem(49, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").build());
        player.openInventory(inv);
    }

    public static void openResetConfirm(Player player, IslandData island) {
        MenuHolder holder = new MenuHolder(MenuType.RESET_CONFIRM, island);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.color("&cConfirm Island Reset?"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, bg);
        }

        inv.setItem(11, new ItemBuilder(Material.WOOL, 1, 5)
                .name("&a&lCONFIRM RESET")
                .lore("&7Clears your Private Island and", "&7rebuilds the starter island!", "", "&cThis cannot be undone!")
                .build());
        inv.setItem(15, new ItemBuilder(Material.WOOL, 1, 14)
                .name("&c&lCANCEL")
                .lore("&7Return to the Skyblock Menu.")
                .build());

        player.openInventory(inv);
    }

    public enum MenuType {
        MAIN, SETTINGS, BANK, MINIONS, RESET_CONFIRM
    }

    public static class MenuHolder implements InventoryHolder {
        private final MenuType type;
        private final IslandData island;
        private Inventory inventory;
        private final java.util.Map<Integer, MinionData> minionSlots = new java.util.HashMap<Integer, MinionData>();

        public MenuHolder(MenuType type, IslandData island) {
            this.type = type;
            this.island = island;
        }

        public MenuType getType() {
            return type;
        }

        public IslandData getIsland() {
            return island;
        }

        public java.util.Map<Integer, MinionData> getMinionSlots() {
            return minionSlots;
        }

        public void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
