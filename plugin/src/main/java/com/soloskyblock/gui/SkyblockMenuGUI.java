package com.soloskyblock.gui;

import com.soloskyblock.economy.BankMath;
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
        // Keep the profile and Bank shortcut balances current when the main menu opens.
        plugin.applyPendingBankInterest(player, island);

        MenuHolder holder = new MenuHolder(MenuType.MAIN, island);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Skyblock Menu"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        PlayerStats stats = plugin.getPlayerManager().getStats(player);
        int placed = plugin.getMinionManager().getMinionsByOwner(player.getUniqueId()).size();
        int maxSlots = plugin.getMinionManager().getMaxMinionSlots(player.getUniqueId());

        // Profile skull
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
                        "",
                        "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()),
                        "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins())
                )
                .build());

        // Minion Manager
        inv.setItem(20, new ItemBuilder(Material.COBBLESTONE, 1)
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

        // Recipe Book
        inv.setItem(21, new ItemBuilder(Material.BOOK, 1)
                .name("&aRecipe Book")
                .lore(
                        "&7Browse all custom Skyblock recipes",
                        "&7including Enchanted materials,",
                        "&7Minions, Tools, and Weapons!",
                        "",
                        "&eClick to view!"
                )
                .build());

        // Island Bank
        inv.setItem(22, new ItemBuilder(Material.GOLD_INGOT, 1)
                .name("&6Personal Bank")
                .lore(
                        "&7Coins stored in the Bank are safe",
                        "&7and earn interest over time!",
                        "",
                        "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()),
                        "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()),
                        "",
                        "&eClick to manage!"
                )
                .build());

        // Island Shop
        inv.setItem(23, new ItemBuilder(Material.EMERALD, 1)
                .name("&aIsland Merchant")
                .lore(
                        "&7Buy starter blocks, tools, upgrades,",
                        "&7and sell your harvested resources!",
                        "",
                        "&eClick to open!"
                )
                .build());

        // Blacksmith Reforge
        inv.setItem(24, new ItemBuilder(Material.ANVIL, 1)
                .name("&bBlacksmith Reforge")
                .lore(
                        "&7Reforge your Skyblock swords and",
                        "&7armor for bonus stats!",
                        "",
                        "&eClick to open!"
                )
                .build());

        // Crafting Table
        inv.setItem(31, new ItemBuilder(Material.WORKBENCH, 1)
                .name("&aCrafting Table")
                .lore("&7Opens a portable 3x3 crafting grid.", "", "&eClick to open!")
                .build());

        // Island Settings
        inv.setItem(30, new ItemBuilder(Material.REDSTONE_COMPARATOR, 1)
                .name("&aIsland Settings")
                .lore(
                        "&7Customize Time, Mob Spawning,",
                        "&7Void Safety, PvP, and Biomes.",
                        "",
                        "&eClick to configure!"
                )
                .build());

        // Jerry Menu shortcut
        inv.setItem(32, new ItemBuilder(Material.MONSTER_EGG, 1, 120)
                .name("&aJerry's Island Guide")
                .lore("&7Talk to Jerry, change biomes,", "&7or grab a Move Jerry egg.", "", "&eClick to open!")
                .build());

        // Teleport Home
        inv.setItem(39, new ItemBuilder(Material.BED, 1)
                .name("&aTeleport to Island Spawn")
                .lore("&7Warps you straight back to your", "&7Private Island bedrock spawn!", "", "&eClick to teleport!")
                .build());

        // Reset Island
        inv.setItem(41, new ItemBuilder(Material.TNT, 1)
                .name("&cReset Private Island")
                .lore("&7Clears your island and rebuilds", "&7the starter island from scratch.", "", "&cClick to confirm!")
                .build());

        // Close
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());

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

    private static String[] bankLore(SoloSkyblockPlugin plugin, IslandData island) {
        long periodMinutes = Math.max(1L, plugin.getConfig().getLong(
                "gameplay.bank-interest-period-minutes", BankMath.PERIOD_MINUTES));
        String periodLabel = periodMinutes % 60L == 0L
                ? (periodMinutes / 60L) + " hours" : periodMinutes + " min";
        double firstPercent = plugin.getConfig().getDouble(
                "gameplay.bank-starter-first-percent", BankMath.FIRST_TRANCHE_PERCENT);
        double firstLimit = plugin.getConfig().getDouble(
                "gameplay.bank-starter-first-limit-coins", BankMath.FIRST_TRANCHE_LIMIT_COINS);
        double secondPercent = plugin.getConfig().getDouble(
                "gameplay.bank-starter-second-percent", BankMath.SECOND_TRANCHE_PERCENT);
        double secondTranche = plugin.getConfig().getDouble(
                "gameplay.bank-starter-second-tranche-coins", BankMath.SECOND_TRANCHE_COINS);
        double maxPerPeriod = plugin.getConfig().getDouble(
                "gameplay.bank-interest-max-coins-per-period", BankMath.MAX_INTEREST_PER_PERIOD);
        int maxHours = plugin.getConfig().getInt("gameplay.bank-max-interest-hours", 0);
        String offlineLine = maxHours > 0
                ? "&7Counts online & offline (max " + maxHours + "h)."
                : "&7Counts online & offline (no cap).";
        return new String[]{
                "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()),
                "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()),
                "&7Storage: &6" + ColorUtil.formatCoins(island.getBankCoins())
                        + " &7/ &6" + ColorUtil.formatCoins(BankMath.MAX_BANK_BALANCE_COINS),
                "",
                "&7Interest every &a" + periodLabel + "&7:",
                "&7 &a" + firstPercent + "% &7on first &6" + ColorUtil.formatCoins(firstLimit),
                "&7 &a" + secondPercent + "% &7on next &6" + ColorUtil.formatCoins(secondTranche),
                "&7Max &6" + ColorUtil.formatCoins(maxPerPeriod) + " &7per payout.",
                offlineLine};
    }

    public static void openBank(SoloSkyblockPlugin plugin, Player player, IslandData island) {
        plugin.applyPendingBankInterest(player, island);
        MenuHolder holder = new MenuHolder(MenuType.BANK, island);
        Inventory inv = Bukkit.createInventory(holder, 36, ColorUtil.color("&8Personal Bank"));
        holder.setInventory(inv);
        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 36; i++) inv.setItem(i, bg);

        inv.setItem(11, new ItemBuilder(Material.CHEST, 1)
                .name("&aDeposit Coins")
                .lore("&7Move coins from your Purse", "&7into your Personal Bank.", "",
                        "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()), "", "&eClick to choose an amount.")
                .build());
        inv.setItem(13, new ItemBuilder(Material.HOPPER, 1)
                .name("&eWithdraw Coins")
                .lore("&7Move coins from your Bank", "&7back into your Purse.", "",
                        "&7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins()), "", "&eClick to choose an amount.")
                .build());

        List<String> historyLore = new ArrayList<String>();
        for (String line : bankLore(plugin, island)) historyLore.add(line);
        historyLore.add("");
        historyLore.add(ColorUtil.color("&eRecent Transfers"));
        if (island.getBankHistory().isEmpty()) historyLore.add(ColorUtil.color("&7No deposits or withdrawals yet."));
        else {
            int shown = 0;
            for (String entry : island.getBankHistory()) {
                if (shown++ >= 6) break;
                historyLore.add(ColorUtil.color("&7" + entry));
            }
        }
        historyLore.add("");
        historyLore.add(ColorUtil.color("&8Read-only transaction history."));
        inv.setItem(15, new ItemBuilder(Material.BOOK, 1).name("&6Bank Transaction History")
                .lore(historyLore).glow(true).build());
        inv.setItem(31, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").build());
        player.openInventory(inv);
    }

    public static void openBankTransfer(SoloSkyblockPlugin plugin, Player player, IslandData island, boolean deposit) {
        plugin.applyPendingBankInterest(player, island);
        MenuType type = deposit ? MenuType.BANK_DEPOSIT : MenuType.BANK_WITHDRAW;
        Inventory inv = Bukkit.createInventory(new MenuHolder(type, island), 27,
                ColorUtil.color(deposit ? "&8Deposit Coins" : "&8Withdraw Coins"));
        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 27; i++) inv.setItem(i, bg);
        double available = deposit
                ? Math.min(island.getCoins(), BankMath.remainingBankCapacity(island.getBankCoins()))
                : island.getBankCoins();
        String source = deposit ? "Purse" : "Bank";
        inv.setItem(11, new ItemBuilder(Material.GOLD_INGOT, 1).name("&e25%")
                .lore("&7Transfer 25% of the available " + source + " coins.",
                        "", "&7Amount: &6" + ColorUtil.formatCoins(BankMath.fractionAmount(available, 25.0))).build());
        inv.setItem(13, new ItemBuilder(Material.GOLD_BLOCK, 1).name("&e50%")
                .lore("&7Transfer 50% of the available " + source + " coins.",
                        "", "&7Amount: &6" + ColorUtil.formatCoins(BankMath.fractionAmount(available, 50.0))).build());
        inv.setItem(15, new ItemBuilder(deposit ? Material.CHEST : Material.HOPPER, 1)
                .name(deposit ? "&aDeposit All" : "&aWithdraw All")
                .lore("&7Transfer all available " + source + " coins.",
                        "", "&7Amount: &6" + ColorUtil.formatCoins(available)).build());
        inv.setItem(22, new ItemBuilder(Material.ARROW, 1).name("&aBack to Bank").build());
        inv.setItem(26, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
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
        MAIN, SETTINGS, BANK, BANK_DEPOSIT, BANK_WITHDRAW, MINIONS, RESET_CONFIRM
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
