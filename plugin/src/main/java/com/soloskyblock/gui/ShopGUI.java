package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.minion.MinionType;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Island Merchant Shop GUI for buying island supplies/Skyblock items and selling gathered resources.
 */
public final class ShopGUI {

    public static final int SLOT_SELL_ALL = 48;
    public static final int SLOT_BACK = 49;

    private ShopGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player) {
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        ShopHolder holder = new ShopHolder(island);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Island Merchant"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        // Row 1: Island essentials
        addOffer(inv, holder, 10, new ItemStack(Material.COBBLESTONE, 64), 96.0);
        addOffer(inv, holder, 11, new ItemStack(Material.DIRT, 64), 32.0);
        addOffer(inv, holder, 12, new ItemStack(Material.GRASS, 64), 64.0);
        addOffer(inv, holder, 13, new ItemStack(Material.ICE, 2), 20.0);
        addOffer(inv, holder, 14, new ItemStack(Material.LAVA_BUCKET, 1), 25.0);
        addOffer(inv, holder, 15, new ItemStack(Material.SAPLING, 4), 16.0);
        addOffer(inv, holder, 16, new ItemStack(Material.LOG, 32), 96.0);

        // Row 2: Custom utility items
        addSbOffer(plugin, inv, holder, 19, "magical_water_bucket", 100.0);
        addSbOffer(plugin, inv, holder, 20, "plumbers_sponge", 500.0);
        addSbOffer(plugin, inv, holder, 21, "grappling_hook", 400.0);
        addSbOffer(plugin, inv, holder, 22, "jungle_axe", 750.0);
        addSbOffer(plugin, inv, holder, 23, "stonk", 2500.0);
        addSbOffer(plugin, inv, holder, 24, "day_saver", 1000.0);
        addSbOffer(plugin, inv, holder, 25, "night_saver", 1000.0);

        // Row 3: Minion upgrades & iconic weapons
        addSbOffer(plugin, inv, holder, 28, "compactor", 500.0);
        addSbOffer(plugin, inv, holder, 29, "super_compactor_3000", 5000.0);
        addSbOffer(plugin, inv, holder, 30, "budget_hopper", 1500.0);
        addSbOffer(plugin, inv, holder, 31, "enchanted_lava_bucket", 7500.0);
        addSbOffer(plugin, inv, holder, 32, "rogue_sword", 100.0);
        addSbOffer(plugin, inv, holder, 33, "aote", 12000.0);
        addSbOffer(plugin, inv, holder, 34, "builders_wand", 15000.0);

        // Purse display
        inv.setItem(4, new ItemBuilder(Material.GOLD_INGOT, 1)
                .name("&6Your Purse: &e" + ColorUtil.formatCoins(island.getCoins()))
                .lore("&7Sell resources below to earn coins!")
                .build());

        inv.setItem(SLOT_SELL_ALL, new ItemBuilder(Material.EMERALD, 1)
                .name("&aSell Inventory Resources")
                .lore(
                        "&7Sells all Cobblestone, Coal, Iron,",
                        "&7Gold, Diamond, Oak Logs, Wheat,",
                        "&7and Enchanted materials in your bag!",
                        "",
                        "&eClick to sell all!"
                )
                .glow(true)
                .build());

        inv.setItem(SLOT_BACK, new ItemBuilder(Material.ARROW, 1).name("&aBack to Skyblock Menu").build());
        player.openInventory(inv);
    }

    private static void addOffer(Inventory inv, ShopHolder holder, int slot, ItemStack item, double price) {
        ItemStack display = item.clone();
        ItemMeta meta = display.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? new ArrayList<String>(meta.getLore()) : new ArrayList<String>();
            lore.add("");
            lore.add(ColorUtil.color("&7Cost: &6" + ColorUtil.formatCoins(price) + " coins"));
            lore.add(ColorUtil.color("&eClick to buy!"));
            meta.setLore(lore);
            display.setItemMeta(meta);
        }
        inv.setItem(slot, display);
        holder.offers.put(slot, new ShopOffer(item, price));
    }

    private static void addSbOffer(SoloSkyblockPlugin plugin, Inventory inv, ShopHolder holder, int slot, String sbId, double price) {
        ItemStack real = plugin.getItemRegistry().createItem(sbId, 1);
        if (real == null) {
            return;
        }
        addOffer(inv, holder, slot, real, price);
    }

    public static void buy(SoloSkyblockPlugin plugin, Player player, ShopHolder holder, int slot) {
        ShopOffer offer = holder.offers.get(slot);
        if (offer == null) {
            return;
        }
        IslandData island = holder.island;
        if (!island.takeCoins(offer.price)) {
            player.sendMessage(ColorUtil.color("&cYou need &6" + ColorUtil.formatCoins(offer.price) + " coins &cto buy this!"));
            NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
            return;
        }
        ItemStack toGive = offer.item.clone();
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(toGive);
        if (!overflow.isEmpty()) {
            for (ItemStack remaining : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
            }
            player.sendMessage(ColorUtil.color(
                    "&eYour inventory was full, so the purchased item was dropped nearby."));
        }
        player.sendMessage(ColorUtil.color("&aPurchased item for &6" + ColorUtil.formatCoins(offer.price) + " coins&a!"));
        NmsUtil.playSoundSafe(player, "NOTE_PLING", 0.8f, 1.5f);
        plugin.getIslandManager().save();
        open(plugin, player);
    }

    public static void sellAllResources(SoloSkyblockPlugin plugin, Player player) {
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        double total = 0.0;
        int itemsSold = 0;

        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            String sbId = ItemTagUtil.getSkyblockId(stack);
            double unitPrice = 0.0;
            if (sbId != null && sbId.startsWith("enchanted_")) {
                com.soloskyblock.item.SkyblockItem def = plugin.getItemRegistry().getDefinition(sbId);
                if (def != null) {
                    unitPrice = def.getNpcSellPrice();
                }
            } else if (sbId == null) {
                for (MinionType mt : MinionType.values()) {
                    if (stack.getType() == mt.getDropMaterial() && stack.getDurability() == mt.getDropData()) {
                        unitPrice = mt.getNpcSellPrice();
                        break;
                    }
                }
            }
            if (unitPrice > 0.0) {
                total += unitPrice * stack.getAmount();
                itemsSold += stack.getAmount();
                contents[i] = null;
            }
        }
        if (itemsSold == 0) {
            player.sendMessage(ColorUtil.color("&cNo sellable island resources found in your inventory!"));
            NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
            return;
        }
        player.getInventory().setContents(contents);
        island.addCoins(total);
        player.sendMessage(ColorUtil.color("&aSold &e" + itemsSold + " &aitems for &6" + ColorUtil.formatCoins(total) + " coins&a!"));
        NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.9f, 1.4f);
        plugin.getIslandManager().save();
        open(plugin, player);
    }

    public static class ShopOffer {
        public final ItemStack item;
        public final double price;

        public ShopOffer(ItemStack item, double price) {
            this.item = item;
            this.price = price;
        }
    }

    public static class ShopHolder implements InventoryHolder {
        public final IslandData island;
        public final Map<Integer, ShopOffer> offers = new HashMap<Integer, ShopOffer>();
        private Inventory inventory;

        public ShopHolder(IslandData island) {
            this.island = island;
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
