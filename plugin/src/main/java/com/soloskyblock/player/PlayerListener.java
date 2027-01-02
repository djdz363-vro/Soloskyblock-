package com.soloskyblock.player;

import java.util.Set;
import java.util.HashSet;

import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.combat.Combat;
import com.soloskyblock.combat.CombatMath;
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
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;

/**
 * Handles player join/quit lifecycle, Skyblock Defense mitigation, custom weapon damage scaling,
 * mob nameplate updates, and locking the Skyblock Menu star in slot 9.
 */
public class PlayerListener implements Listener {

    private final SoloSkyblockPlugin plugin;
    private final Set<ArmorStand> damageIndicators = new HashSet<ArmorStand>();

    public PlayerListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        plugin.getPlayerManager().giveSkyblockMenuStar(player);
        plugin.getProgressionManager().getData(player);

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
        plugin.getProgressionManager().save();
        plugin.getStorageManager().save();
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
                if (!Combat.isMagic()) {
                    // Hypixel-style: Strength multiplies the whole hit, +1% per point.
                    double base = Math.max(event.getDamage(), stats.damage * 0.1);
                    event.setDamage(base * CombatMath.strengthMultiplier(stats.strength));
                    if (CombatMath.isCrit(stats.critChance, Math.random() * 100.0)) {
                        event.setDamage(event.getDamage() * CombatMath.critMultiplier(stats.critDamage));
                        Combat.markCrit(event);
                    }
                }
                final Creature target = (Creature) event.getEntity();
                Bukkit.getScheduler().runTask(plugin, new Runnable() {
                    @Override
                    public void run() {
                        if (!target.isDead() && !target.hasMetadata("soloskyblock_damage_dummy")) {
                            IslandListener.updateMobNameplate(target);
                        }
                    }
                });
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMenuStarClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        boolean clickedStar = isMenuStar(event.getCurrentItem());
        boolean cursorIsStar = isMenuStar(event.getCursor());
        boolean hotbarSwapUsesStar = event.getClick() == ClickType.NUMBER_KEY
                && event.getHotbarButton() == 8
                && isMenuStar(player.getInventory().getItem(8));

        if (!clickedStar && !cursorIsStar && !hotbarSwapUsesStar) {
            return;
        }

        // Covers ordinary clicks, shift-clicks, cursor swaps, and number-key hotbar swaps.
        event.setCancelled(true);

        // Only a direct left/right click on the star opens the menu. Pressing Q or
        // attempting to move/swap the item simply gets blocked.
        if (clickedStar && (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT)) {
            IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
            com.soloskyblock.gui.SkyblockMenuGUI.open(plugin, player, island);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMenuStarDrag(InventoryDragEvent event) {
        if (isMenuStar(event.getOldCursor()) || isMenuStar(event.getCursor())) {
            event.setCancelled(true);
            return;
        }

        // Slot 8 is hotbar slot 9. Do not allow another stack to be dragged over it.
        int topSize = event.getView().getTopInventory().getSize();
        for (Integer rawSlot : event.getRawSlots()) {
            if (rawSlot != null && rawSlot >= topSize && event.getView().convertSlot(rawSlot) == 8) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMenuStarDrop(PlayerDropItemEvent event) {
        if (isMenuStar(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        final Player player = event.getEntity();

        // Keep the complete inventory on death when enabled. Clear the drop list
        // as a second safeguard for Spigot 1.8.8/1.8.9 server implementations.
        if (plugin.getConfig().getBoolean("gameplay.keep-inventory", true)) {
            event.setKeepInventory(true);
            event.getDrops().clear();
        } else {
            // Even with Keep Inventory disabled, the permanent menu button is never dropped.
            Iterator<ItemStack> drops = event.getDrops().iterator();
            while (drops.hasNext()) {
                if (isMenuStar(drops.next())) {
                    drops.remove();
                }
            }
        }

        // Spigot 1.8.8/1.8.9 exposes this API directly. Delay one tick so the
        // death event finishes before asking the server to process the respawn.
        if (plugin.getConfig().getBoolean("gameplay.instant-respawn", true)) {
            Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
                @Override
                public void run() {
                    if (player.isOnline() && player.isDead()) {
                        player.spigot().respawn();
                    }
                }
            }, 1L);
        }
    }

    /** Middle of the mob, on the side facing the player, scattered so hits do not overlap. */
    private Location indicatorLocation(LivingEntity target, Player player) {
        Location location = target.getLocation().clone();
        double dx = player.getLocation().getX() - location.getX();
        double dz = player.getLocation().getZ() - location.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 0.001) {
            dx /= length;
            dz /= length;
        }
        double side = (Math.random() - 0.5) * 0.8;
        // A marker stand draws its name about half a block above itself.
        double height = target.getEyeHeight() * 0.55 + (Math.random() - 0.5) * 0.4;
        return location.add(dx * 0.7 - dz * side, height, dz * 0.7 + dx * side);
    }

    @EventHandler
    public void onHunger(org.bukkit.event.entity.FoodLevelChangeEvent event) {
        event.setCancelled(true);
        if (event.getEntity() instanceof Player) ((Player) event.getEntity()).setFoodLevel(20);
    }

    /** Only the SkyBlock regeneration applies, not the vanilla food-based one. */
    @EventHandler
    public void onVanillaRegen(org.bukkit.event.entity.EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof Player && event.getRegainReason()
                == org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED) {
            event.setCancelled(true);
        }
    }

    /** Hypixel-style rainbow digits for critical hits. */
    private static String critText(String amount) {
        String[] colors = {"&f", "&e", "&6", "&c"};
        StringBuilder text = new StringBuilder("&f\u2727");
        for (int i = 0; i < amount.length(); i++) {
            text.append(colors[Math.min(colors.length - 1, i * colors.length / amount.length())])
                    .append(amount.charAt(i));
        }
        return text.append("&c\u2727").toString();
    }

    private boolean isMenuStar(ItemStack item) {
        return "skyblock_menu".equals(ItemTagUtil.getSkyblockId(item));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMobDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)
                || event.getEntity() instanceof Player
                || event.getEntity() instanceof ArmorStand) return;
        final double damage = Combat.shownDamage(event);
        final boolean crit = Combat.isCrit(event);
        if (damage <= 0.0) return;
        final Location displayLocation = indicatorLocation(
                (LivingEntity) event.getEntity(), (Player) event.getDamager());
        final String amount;
        double rounded = Math.round(damage * 10.0) / 10.0;
        if (Math.abs(rounded - Math.rint(rounded)) < 0.001) amount = String.valueOf((long)Math.rint(rounded));
        else amount = String.format(java.util.Locale.US,"%.1f",rounded);

        Bukkit.getScheduler().runTask(plugin,new Runnable(){
            @Override public void run(){
                ArmorStand indicator = (ArmorStand)displayLocation.getWorld()
                        .spawnEntity(displayLocation,EntityType.ARMOR_STAND);
                indicator.setVisible(false);
                indicator.setGravity(false);
                indicator.setSmall(true);
                indicator.setMarker(true);
                indicator.setBasePlate(false);
                indicator.setCustomName(ColorUtil.color(crit ? critText(String.valueOf(amount)) : "&7" + amount));
                indicator.setCustomNameVisible(true);
                indicator.setRemoveWhenFarAway(false);
                damageIndicators.add(indicator);
                Bukkit.getScheduler().runTaskLater(plugin,new Runnable(){
                    @Override public void run(){
                        if(indicator.isValid())indicator.remove();
                        damageIndicators.remove(indicator);
                    }
                },20L);
            }
        });
    }

    /**
     * Removes temporary floating damage ArmorStands during plugin shutdown.
     */
    public void removeDamageIndicators() {
        for (ArmorStand indicator : damageIndicators) {
            if (indicator != null && indicator.isValid()) {
                indicator.remove();
            }
        }
        damageIndicators.clear();
    }

}
