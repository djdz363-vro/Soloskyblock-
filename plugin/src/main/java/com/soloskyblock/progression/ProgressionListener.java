package com.soloskyblock.progression;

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
        plugin.getProgressionManager().recordBlockBreak(event.getPlayer(), event.getBlock());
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
