package com.soloskyblock.minion;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import com.soloskyblock.util.RomanNumeral;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * Handles placing Minion items, opening Minion GUIs, protecting ArmorStands, and Minion GUI interactions.
 */
public class MinionListener implements Listener {

    private final SoloSkyblockPlugin plugin;

    public MinionListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChunkUnload(ChunkUnloadEvent event) {
        plugin.getMinionManager().handleChunkUnload(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent event) {
        plugin.getMinionManager().handleChunkLoad(event.getChunk());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMinionPlace(BlockPlaceEvent event) {
        ItemStack hand = event.getItemInHand();
        String minionTypeStr = ItemTagUtil.getTag(hand, "minion_type");
        if (minionTypeStr == null) {
            return;
        }
        event.setCancelled(true);

        Player player = event.getPlayer();
        MinionType type = MinionType.fromString(minionTypeStr);
        if (type == null) {
            return;
        }
        int tier = 1;
        try {
            tier = Integer.parseInt(ItemTagUtil.getTag(hand, "minion_tier"));
        } catch (Exception ignored) {
        }

        Location placeLoc = event.getBlock().getLocation();
        IslandData island = plugin.getIslandManager().getIslandAt(placeLoc);
        if (island == null || (!island.getOwner().equals(player.getUniqueId()) && !player.hasPermission("soloskyblock.admin"))) {
            player.sendMessage(ColorUtil.color("&cYou can only place minions on your own Private Island!"));
            return;
        }

        if (!plugin.getMinionManager().canPlaceMore(island.getOwner()) && !player.hasPermission("soloskyblock.admin")) {
            int max = plugin.getMinionManager().getMaxMinionSlots(island.getOwner());
            player.sendMessage(ColorUtil.color("&cYou reached your maximum of &e" + max + " &cminions! Craft new minion tiers to unlock more slots."));
            return;
        }

        plugin.getMinionManager().spawnNewMinion(island.getOwner(), type, tier, placeLoc);
        if (hand.getAmount() <= 1) {
            player.setItemInHand(null);
        } else {
            hand.setAmount(hand.getAmount() - 1);
            player.setItemInHand(hand);
        }
        int placed = plugin.getMinionManager().getMinionsByOwner(island.getOwner()).size();
        int max = plugin.getMinionManager().getMaxMinionSlots(island.getOwner());
        player.sendMessage(ColorUtil.color("&aYou placed a &e" + type.getDisplayName() + " Minion "
                + RomanNumeral.toRoman(tier) + "&a! &7(" + placed + "/" + max + ")"));
        NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.9f, 1.2f);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteractArmorStand(PlayerInteractAtEntityEvent event) {
        Entity entity = event.getRightClicked();
        if (!(entity instanceof ArmorStand)) {
            return;
        }
        MinionData data = plugin.getMinionManager().getMinionByEntity(entity.getUniqueId());
        if (data == null) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (!data.getOwner().equals(player.getUniqueId()) && !player.hasPermission("soloskyblock.admin")) {
            player.sendMessage(ColorUtil.color("&cThis is not your minion!"));
            return;
        }
        NmsUtil.playSoundSafe(player, "CHEST_OPEN", 0.7f, 1.2f);
        MinionGUI.open(plugin, player, data);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        if (plugin.getMinionManager().getMinionByEntity(event.getRightClicked().getUniqueId()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onArmorStandDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof ArmorStand) {
            ArmorStand stand = (ArmorStand) event.getEntity();
            if (plugin.getMinionManager().getMinionByEntity(stand.getUniqueId()) != null) {
                event.setCancelled(true);
            } else if (!stand.isVisible() && stand.isCustomNameVisible()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onMinionGuiClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MinionGUI.MinionHolder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        MinionGUI.MinionHolder holder = (MinionGUI.MinionHolder) event.getInventory().getHolder();
        MinionData data = holder.getMinion();
        if (plugin.getMinionManager().getMinion(data.getId()) == null) {
            player.closeInventory();
            return;
        }

        int rawSlot = event.getRawSlot();
        if (rawSlot < 0) {
            return;
        }

        // Player clicked an item in their own inventory to insert Fuel / Hopper / Upgrade
        if (rawSlot >= event.getInventory().getSize()) {
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) {
                return;
            }
            if (tryInstallAccessory(event, player, data, clicked)) {
                MinionGUI.open(plugin, player, data);
            }
            return;
        }

        if (rawSlot == MinionGUI.SLOT_COLLECT_ALL) {
            plugin.getMinionManager().collectAll(player, data);
            MinionGUI.open(plugin, player, data);
        } else if (rawSlot == MinionGUI.SLOT_UPGRADE) {
            plugin.getMinionManager().tryUpgrade(player, data);
            MinionGUI.open(plugin, player, data);
        } else if (rawSlot == MinionGUI.SLOT_PICK_UP) {
            player.closeInventory();
            plugin.getMinionManager().pickUpMinion(player, data);
        } else if (rawSlot == MinionGUI.SLOT_CLOSE) {
            player.closeInventory();
        } else if (rawSlot == MinionGUI.SLOT_FUEL && data.getFuelItemId() != null) {
            returnAccessory(player, data.getFuelItemId());
            data.setFuelItemId(null);
            plugin.getMinionManager().save();
            MinionGUI.open(plugin, player, data);
        } else if (rawSlot == MinionGUI.SLOT_HOPPER && data.getHopperItemId() != null) {
            returnAccessory(player, data.getHopperItemId());
            data.setHopperItemId(null);
            plugin.getMinionManager().save();
            MinionGUI.open(plugin, player, data);
        } else if (rawSlot == MinionGUI.SLOT_MOD_UPGRADE && data.getUpgradeItemId() != null) {
            returnAccessory(player, data.getUpgradeItemId());
            data.setUpgradeItemId(null);
            plugin.getMinionManager().save();
            MinionGUI.open(plugin, player, data);
        }
    }

    private boolean tryInstallAccessory(InventoryClickEvent event, Player player, MinionData data, ItemStack clicked) {
        String sbId = ItemTagUtil.getSkyblockId(clicked);
        String resolvedFuel = null;
        if ("enchanted_lava_bucket".equals(sbId) || "enchanted_coal".equals(sbId)) {
            resolvedFuel = sbId;
        } else if (sbId == null && clicked.getType() == Material.COAL) {
            resolvedFuel = "coal";
        }
        if (resolvedFuel != null) {
            String previousFuel = data.getFuelItemId();
            if (!consumeOne(event, clicked)) {
                return false;
            }
            data.setFuelItemId(resolvedFuel);
            if (previousFuel != null) {
                returnAccessory(player, previousFuel);
            }
            player.sendMessage(ColorUtil.color("&aInstalled fuel into your minion!"));
            NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.9f, 1.3f);
            plugin.getMinionManager().save();
            return true;
        }

        if ("budget_hopper".equals(sbId)) {
            String previousHopper = data.getHopperItemId();
            if (!consumeOne(event, clicked)) {
                return false;
            }
            data.setHopperItemId(sbId);
            if (previousHopper != null) {
                returnAccessory(player, previousHopper);
            }
            player.sendMessage(ColorUtil.color("&aInstalled &eBudget Hopper &ainto your minion!"));
            NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.9f, 1.3f);
            plugin.getMinionManager().save();
            return true;
        }

        if ("compactor".equals(sbId) || "super_compactor_3000".equals(sbId)) {
            String previousUpgrade = data.getUpgradeItemId();
            if (!consumeOne(event, clicked)) {
                return false;
            }
            data.setUpgradeItemId(sbId);
            if (previousUpgrade != null) {
                returnAccessory(player, previousUpgrade);
            }
            player.sendMessage(ColorUtil.color("&aInstalled upgrade into your minion!"));
            NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.9f, 1.3f);
            plugin.getMinionManager().save();
            return true;
        }
        return false;
    }

    private void returnAccessory(Player player, String itemId) {
        ItemStack back = "coal".equals(itemId)
                ? new ItemStack(Material.COAL, 1)
                : plugin.getItemRegistry().createItem(itemId, 1);
        if (back != null) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(back);
            if (!overflow.isEmpty()) {
                for (ItemStack remaining : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), remaining);
                }
                player.sendMessage(ColorUtil.color(
                        "&eYour inventory was full, so the returned minion accessory was dropped nearby."));
            }
        }
    }

    /**
     * Consumes exactly one accessory from the slot clicked in the player's inventory.
     * Updating the event's current item avoids relying on a mutable ItemStack
     * reference whose slot may not be changed by the server implementation.
     */
    private boolean consumeOne(InventoryClickEvent event, ItemStack stack) {
        if (event == null || stack == null || stack.getType() == Material.AIR || stack.getAmount() <= 0) {
            return false;
        }
        if (stack.getAmount() == 1) {
            event.setCurrentItem(null);
        } else {
            ItemStack remaining = stack.clone();
            remaining.setAmount(stack.getAmount() - 1);
            event.setCurrentItem(remaining);
        }
        return true;
    }
}
