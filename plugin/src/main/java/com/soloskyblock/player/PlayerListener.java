package com.soloskyblock.player;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.island.IslandListener;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Handles player join/quit lifecycle, Skyblock Defense mitigation, custom weapon damage scaling,
 * mob nameplate updates, and locking the Skyblock Menu star in slot 9.
 */
public class PlayerListener implements Listener {

    private final SoloSkyblockPlugin plugin;

    public PlayerListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        plugin.getPlayerManager().giveSkyblockMenuStar(player);

        final boolean autoCreate = plugin.getConfig().getBoolean("gameplay.auto-create-on-join", true);
        final boolean isNew = autoCreate
                && plugin.getIslandManager().getIsland(player.getUniqueId()) == null;

        // Bank payouts and the scoreboard must still update when automatic island
        // teleport/creation is disabled in config.
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                if (autoCreate) {
                    plugin.getIslandManager().teleportHome(player);
                    if (isNew) {
                        player.sendMessage(ColorUtil.color(plugin.getConfig().getString(
                                "messages.welcome",
                                "&aWelcome to your Private Island! Use &e/is &aor right-click your &aSkyblock Menu&a."
                        )));
                    }
                }
                plugin.applyPendingBankInterest(player,
                        plugin.getIslandManager().getIsland(player.getUniqueId()));
                plugin.getPlayerManager().updateScoreboard(player);
            }
        }, 2L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getPlayerManager().clearPlayer(event.getPlayer().getUniqueId());
        plugin.getIslandManager().save();
        plugin.getMinionManager().save();
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        final Player player = event.getPlayer();
        IslandData island = plugin.getIslandManager().getIsland(player.getUniqueId());
        if (island != null && plugin.getIslandManager().getIslandWorld() != null) {
            event.setRespawnLocation(island.getSpawnLocation(plugin.getIslandManager().getIslandWorld()));
        }
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                if (player.isOnline()) {
                    plugin.getPlayerManager().giveSkyblockMenuStar(player);
                }
            }
        }, 2L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getEntity();
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
            plugin.getIslandListener().rescueFromVoid(player);
            return;
        }
        // Apply Skyblock Defense reduction
        PlayerStats stats = plugin.getPlayerManager().getStats(player);
        event.setDamage(event.getDamage() * stats.getDamageMultiplier());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttackMob(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player && event.getEntity() instanceof Creature) {
            Player player = (Player) event.getDamager();
            if (!plugin.getIslandManager().isJerry(event.getEntity())) {
                // Simple Skyblock-inspired weapon scaling
                PlayerStats stats = plugin.getPlayerManager().getStats(player);
                double bonus = (stats.damage * 0.1) + (stats.strength * 0.05);
                if (bonus > 1.0) {
                    event.setDamage(Math.max(event.getDamage(), bonus));
                }
                final Creature target = (Creature) event.getEntity();
                Bukkit.getScheduler().runTask(plugin, new Runnable() {
                    @Override
                    public void run() {
                        if (!target.isDead()) {
                            IslandListener.updateMobNameplate(target);
                        }
                    }
                });
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMenuStarClick(InventoryClickEvent event) {
        ItemStack current = event.getCurrentItem();
        if ("skyblock_menu".equals(ItemTagUtil.getSkyblockId(current))) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player) {
                Player player = (Player) event.getWhoClicked();
                IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
                com.soloskyblock.gui.SkyblockMenuGUI.open(plugin, player, island);
            }
        }
    }
}
