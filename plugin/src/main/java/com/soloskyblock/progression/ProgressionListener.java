package com.soloskyblock.progression;

import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.block.Block;
import org.bukkit.Material;
import com.soloskyblock.SoloSkyblockPlugin;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Gameplay XP / collection / quest hooks for the progression systems.
 */
public class ProgressionListener implements Listener {

    private final SoloSkyblockPlugin plugin;

    public ProgressionListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.hasMetadata("sb_placed")) {
            block.removeMetadata("sb_placed", plugin);
            return;
        }
        plugin.getProgressionManager().recordBlockBreak(event.getPlayer(), block);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Material type = event.getBlockPlaced().getType();
        if (type == Material.LOG || type == Material.LOG_2
                || ProgressionManager.isMiningBlock(type)
                // Age-based crops must remain eligible for mature-harvest XP.
                // Whole-block resource crops are still protected from placement farming.
                || type == Material.PUMPKIN || type == Material.MELON_BLOCK
                || type == Material.SUGAR_CANE_BLOCK || type == Material.CACTUS
                || type == Material.BROWN_MUSHROOM || type == Material.RED_MUSHROOM) {
            event.getBlockPlaced().setMetadata("sb_placed", new FixedMetadataValue(plugin, true));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        // Do not award another collection increment when a player picks up
        // the same item they manually dropped.
        event.getItemDrop().setMetadata("sb_dropped", new FixedMetadataValue(plugin, true));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();
        if (killer == null) {
            return;
        }
        plugin.getProgressionManager().recordMobKill(killer, entity);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            plugin.getProgressionManager().recordFish(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(PlayerPickupItemEvent event) {
        Item item = event.getItem();
        if (item.hasMetadata("sb_dropped")) {
            return;
        }
        ItemStack stack = item.getItemStack();
        if (stack != null) {
            int pickedUp = Math.max(0, stack.getAmount() - event.getRemaining());
            if (pickedUp > 0) {
                plugin.getProgressionManager().recordPickup(event.getPlayer(), stack, pickedUp);
            }
        }
    }

    /**
     * Handles vanilla crafts. Custom stacked recipes are cancelled by RecipeManager and
     * recorded there instead, so this listener ignores cancelled events.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        ItemStack result = event.getRecipe() != null ? event.getRecipe().getResult() : event.getCurrentItem();
        if (result == null || result.getType() == org.bukkit.Material.AIR) {
            return;
        }
        plugin.getProgressionManager().recordCraft((Player) event.getWhoClicked(), result, null);
    }
}
