package com.soloskyblock.item;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Blacksmith-style Reforge GUI for Skyblock weapons and armor.
 */
public final class ReforgeGUI {

    public static final int SLOT_ANVIL = 22;
    public static final int SLOT_CLOSE = 40;
    private static final Random RANDOM = new Random();

    private ReforgeGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player) {
        ReforgeHolder holder = new ReforgeHolder();
        Inventory inv = Bukkit.createInventory(holder, 45, ColorUtil.color("&8Blacksmith Reforge"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 45; i++) {
            inv.setItem(i, bg);
        }

        ItemStack hand = player.getItemInHand();
        SkyblockItem def = plugin.getItemRegistry().getDefinition(hand);
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);

        if (def != null && def.isReforgeable()) {
            double cost = 1000.0;
            inv.setItem(13, hand.clone());
            inv.setItem(SLOT_ANVIL, new ItemBuilder(Material.ANVIL, 1)
                    .name("&aReforge Held Item")
                    .lore(
                            "&7Applies a random Hypixel Skyblock",
                            "&7reforge to your held item!",
                            "",
                            "&7Cost: &6" + ColorUtil.formatCoins(cost) + " coins",
                            "&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()),
                            "",
                            island.getCoins() >= cost ? "&eClick to reforge!" : "&cNot enough coins!"
                    )
                    .build());
        } else {
            inv.setItem(SLOT_ANVIL, new ItemBuilder(Material.BARRIER, 1)
                    .name("&cHold a Reforgeable Item")
                    .lore(
                            "&7Hold a custom Skyblock &eSword &7or",
                            "&eArmor Piece &7in your hand and",
                            "&7re-open &e/reforge&7!"
                    )
                    .build());
        }

        inv.setItem(SLOT_CLOSE, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        player.openInventory(inv);
    }

    public static void handleReforge(SoloSkyblockPlugin plugin, Player player) {
        ItemStack hand = player.getItemInHand();
        SkyblockItem def = plugin.getItemRegistry().getDefinition(hand);
        if (def == null || !def.isReforgeable()) {
            player.sendMessage(ColorUtil.color("&cHold a Skyblock Sword or Armor piece!"));
            return;
        }
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        double cost = 1000.0;
        if (!island.takeCoins(cost)) {
            player.sendMessage(ColorUtil.color("&cYou need &6" + ColorUtil.formatCoins(cost) + " coins &cto reforge!"));
            NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
            return;
        }

        List<Reforge> pool = new ArrayList<Reforge>();
        for (Reforge r : Reforge.values()) {
            if ((def.isWeapon() && r.isWeapon()) || (def.isArmor() && r.isArmor())) {
                pool.add(r);
            }
        }
        if (pool.isEmpty()) {
            return;
        }
        Reforge picked = pool.get(RANDOM.nextInt(pool.size()));
        ItemStack reforged = def.build(hand.getAmount(), picked);
        String oldId = ItemTagUtil.getSkyblockId(hand);
        // Rebuilding the item applies the new reforge stats/lore; preserve
        // any vanilla enchantments already on the original item as well.
        reforged.addUnsafeEnchantments(hand.getEnchantments());
        if (oldId != null) {
            ItemTagUtil.setTag(reforged, "sb_id", oldId);
        }
        player.setItemInHand(reforged);
        player.sendMessage(ColorUtil.color("&aYou reforged your " + def.getFormattedName()
                + " &ainto &9" + picked.getDisplayName() + " " + def.getDisplayName() + "&a!"));
        NmsUtil.playSoundSafe(player, "ANVIL_USE", 0.9f, 1.1f);
        plugin.getIslandManager().save();
        open(plugin, player);
    }

    public static class ReforgeHolder implements InventoryHolder {
        private Inventory inventory;

        public void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
