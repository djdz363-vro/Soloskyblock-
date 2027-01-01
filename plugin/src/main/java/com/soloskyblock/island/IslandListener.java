package com.soloskyblock.island;

import org.bukkit.event.player.PlayerBucketFillEvent;

import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.Bukkit;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.JerryGUI;
import com.soloskyblock.gui.SkyblockMenuGUI;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Handles island protection, void rescue, Jerry NPC interaction, Hub Portal interaction,
 * Move Jerry egg placement, mob spawning rules, and Skyblock mob health nameplates.
 */
public class IslandListener implements Listener {

    private final SoloSkyblockPlugin plugin;

    public IslandListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(block.getWorld())) {
            return;
        }
        if (block.getType() == Material.BEDROCK && !player.hasPermission("soloskyblock.admin")) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.color("&cYou cannot break your island's bedrock anchor!"));
            return;
        }
        if (!canModify(player, block.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.color("&cYou cannot break blocks outside your Private Island!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMoveJerryEgg(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack hand = player.getItemInHand();
        if (!"move_jerry".equals(ItemTagUtil.getSkyblockId(hand))) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.RIGHT_CLICK_AIR) {
            return;
        }
        // Spawn eggs are activated by PlayerInteractEvent. Cancel vanilla so
        // it cannot spawn a second, ordinary tradeable villager.
        event.setCancelled(true);
        if (action != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null
                || event.getBlockFace() != BlockFace.UP) {
            player.sendMessage(ColorUtil.color("&cUse the Move Jerry egg on the top of a block."));
            return;
        }
        Block clicked = event.getClickedBlock();
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(clicked.getWorld())) {
            player.sendMessage(ColorUtil.color("&cYou can only move Jerry on your Private Island."));
            return;
        }
        Block target = clicked.getRelative(BlockFace.UP);
        if (target.getType().isSolid() || target.getRelative(BlockFace.UP).getType().isSolid()) {
            player.sendMessage(ColorUtil.color("&cThere is not enough clear space for Jerry here."));
            return;
        }
        IslandData island = plugin.getIslandManager().getIslandAt(target.getLocation());
        if (island == null || (!island.getOwner().equals(player.getUniqueId())
                && !player.hasPermission("soloskyblock.admin"))) {
            player.sendMessage(ColorUtil.color("&cYou can only move Jerry on your own Private Island!"));
            return;
        }
        Location destination = target.getLocation().add(0.5, 0.0, 0.5);
        destination.setYaw(player.getLocation().getYaw() + 180.0f);
        if (!plugin.getIslandManager().moveJerry(island, destination)) {
            player.sendMessage(ColorUtil.color("&cJerry could not be moved to that location."));
            return;
        }
        consumeOneInHand(player, hand);
        player.sendMessage(ColorUtil.color("&aJerry moved to this spot!"));
        NmsUtil.playSoundSafe(player, "VILLAGER_YES", 1.0f, 1.0f);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(block.getWorld())) {
            return;
        }
        if (!canModify(player, block.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.color("&cYou cannot place blocks outside your Private Island!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        Location loc = event.getBlockClicked().getRelative(event.getBlockFace()).getLocation();
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(loc.getWorld())) {
            return;
        }
        if (!canModify(player, loc)) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.color("&cYou cannot use buckets outside your Private Island!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        Block clicked = event.getBlockClicked();
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (clicked == null || islandWorld == null || !islandWorld.equals(clicked.getWorld())) {
            return;
        }
        if (!canModify(player, clicked.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.color("&cYou cannot use buckets on another player's island!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onProtectedContainerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Block block = event.getClickedBlock();
        Material type = block.getType();
        if (type != Material.CHEST && type != Material.TRAPPED_CHEST
                && type != Material.FURNACE && type != Material.BURNING_FURNACE
                && type != Material.HOPPER && type != Material.DROPPER
                && type != Material.DISPENSER) {
            return;
        }
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(block.getWorld())) {
            return;
        }
        Player player = event.getPlayer();
        if (!canModify(player, block.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.color("&cYou cannot access containers on another player's island!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(final EntityExplodeEvent event) {
        final World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(event.getLocation().getWorld())) {
            return;
        }

        // Protect every island-world block, including portal frames/blocks,
        // minion pads, player builds, and starter-island terrain.
        event.blockList().clear();

        // Other explosive entities may still produce knockback even though
        // Jerry cannot take damage. Clear any residual velocity next tick.
        for (final Entity nearby : islandWorld.getNearbyEntities(event.getLocation(), 8.0, 8.0, 8.0)) {
            if (plugin.getIslandManager().isJerry(nearby)) {
                Bukkit.getScheduler().runTask(plugin, new Runnable() {
                    @Override
                    public void run() {
                        if (!nearby.isDead()) {
                            nearby.setVelocity(new org.bukkit.util.Vector(0.0, 0.0, 0.0));
                            nearby.setFallDistance(0.0f);
                        }
                    }
                });
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCreeperExplosionPrime(ExplosionPrimeEvent event) {
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (event.getEntity() instanceof Creeper && islandWorld != null
                && islandWorld.equals(event.getEntity().getWorld())) {
            // Cancel the detonation itself, not just block damage: this also
            // prevents blast damage and knockback to Jerry, minions, and players.
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEndermanChangeBlock(EntityChangeBlockEvent event) {
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (event.getEntity() instanceof Enderman && islandWorld != null
                && islandWorld.equals(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (to == null) {
            return;
        }
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(to.getWorld())) {
            return;
        }
        Player player = event.getPlayer();

        // Void rescue (never die in the void on Hypixel Skyblock!)
        if (to.getY() < plugin.getIslandManager().getVoidY()) {
            rescueFromVoid(player);
            return;
        }

        // Hub Portal block touch triggers Island Menu / Hub notice
        Block atBlock = to.getBlock();
        if (atBlock.getType() == Material.PORTAL) {
            long lastPortal = plugin.getPlayerManager().getCooldown(player.getUniqueId(), "portal_touch");
            if (System.currentTimeMillis() - lastPortal > 2500L) {
                plugin.getPlayerManager().setCooldown(player.getUniqueId(), "portal_touch", System.currentTimeMillis());
                IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
                player.setVelocity(player.getLocation().getDirection().multiply(-0.6).setY(0.2));
                player.sendMessage(ColorUtil.color("&d&lHUB PORTAL &8» &7Opening your Island Menu (this server hosts Private Islands only)."));
                NmsUtil.playSoundSafe(player, "PORTAL_TRAVEL", 0.35f, 1.4f);
                SkyblockMenuGUI.open(plugin, player, island);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld != null && islandWorld.equals(event.getPlayer().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onNetherMobPortal(EntityPortalEvent event) {
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (!(event.getEntity() instanceof Monster) || islandWorld == null) return;
        Location from = event.getFrom();
        Location to = event.getTo();
        if ((from != null && islandWorld.equals(from.getWorld()))
                || (to != null && islandWorld.equals(to.getWorld()))) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onNetherPortalMobSpawn(CreatureSpawnEvent event) {
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld != null && islandWorld.equals(event.getLocation().getWorld())
                && event.getEntity() instanceof Monster
                && event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NETHER_PORTAL) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJerryInteract(PlayerInteractEntityEvent event) {
        Entity entity = event.getRightClicked();
        if (!plugin.getIslandManager().isJerry(entity)) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        IslandData island = plugin.getIslandManager().getIslandAt(entity.getLocation());
        if (island == null) {
            player.sendMessage(ColorUtil.color("&cThis Jerry is not assigned to a Private Island."));
            return;
        }
        if (!island.getOwner().equals(player.getUniqueId())
                && !player.hasPermission("soloskyblock.admin")) {
            player.sendMessage(ColorUtil.color("&cYou can only use Jerry on your own Private Island!"));
            return;
        }
        NmsUtil.playSoundSafe(player, "VILLAGER_IDLE", 1.0f, 1.0f);
        plugin.getProgressionManager().advanceQuest(player, "skyblock_basics", "talk_jerry", 1);
        JerryGUI.open(plugin, player, island);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onJerryDamage(EntityDamageEvent event) {
        if (plugin.getIslandManager().isJerry(event.getEntity())) {
            event.setCancelled(true);
        }
    }
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJerryTarget(EntityTargetEvent event) {
        if (plugin.getIslandManager().isJerry(event.getTarget())) {
            // Prevent hostile and neutral mobs from acquiring Jerry as a target.
            event.setCancelled(true);
        }
    }


    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPvpCheck(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) {
            return;
        }
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld != null && islandWorld.equals(event.getEntity().getWorld())) {
            IslandData island = plugin.getIslandManager().getIslandAt(event.getEntity().getLocation());
            if (island == null || !island.isPvpEnabled()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMobSpawn(CreatureSpawnEvent event) {
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        if (islandWorld == null || !islandWorld.equals(event.getLocation().getWorld())) {
            return;
        }
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return;
        }
        IslandData island = plugin.getIslandManager().getIslandAt(event.getLocation());
        if (island != null && !island.isMobSpawning() && event.getEntity() instanceof Monster) {
            event.setCancelled(true);
            return;
        }
        if (event.getEntity() instanceof Creature && !(plugin.getIslandManager().isJerry(event.getEntity()))) {
            updateMobNameplate(event.getEntity());
        }
    }

    public static void updateMobNameplate(Entity entity) {
        if (!(entity instanceof Creature)) {
            return;
        }
        Creature mob = (Creature) entity;
        String typeName = formatEntityName(mob.getType().name());
        int maxHp = (int) Math.ceil(mob.getMaxHealth());
        int curHp = Math.max(0, (int) Math.ceil(mob.getHealth()));
        int level = (mob instanceof Monster) ? 1 : 1;
        String color = curHp > maxHp / 2 ? "&a" : (curHp > maxHp / 4 ? "&e" : "&c");
        mob.setCustomName(ColorUtil.color("&8[&7Lv" + level + "&8] &c" + typeName + " " + color + curHp + "&f/&a" + maxHp + "&c\u2764"));
        mob.setCustomNameVisible(true);
    }

    private static String formatEntityName(String enumName) {
        String[] parts = enumName.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) continue;
            if (i > 0) sb.append(' ');
            sb.append(Character.toUpperCase(parts[i].charAt(0))).append(parts[i].substring(1));
        }
        return sb.toString();
    }

    public void rescueFromVoid(Player player) {
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        World islandWorld = plugin.getIslandManager().getIslandWorld();
        Location spawn = island.getSpawnLocation(islandWorld);
        if (!plugin.getIslandManager().isSafeSpawnLocation(spawn)) {
            // A saved spawn may become unsafe after its support block is broken.
            // Restore the known starter bedrock spawn before applying any penalty.
            island.setSpawnOffsetX(0.5);
            island.setSpawnOffsetY(1.0);
            island.setSpawnOffsetZ(0.5);
            island.setSpawnYaw(0.0f);
            island.setSpawnPitch(0.0f);
            spawn = island.getSpawnLocation(islandWorld);
            plugin.getIslandManager().save();
        }
        player.setFallDistance(0.0f);
        player.teleport(spawn);
        NmsUtil.playSoundSafe(player, "ENDERMAN_TELEPORT", 0.8f, 0.7f);

        boolean loseCoins = plugin.getConfig().getBoolean("gameplay.void-coin-loss", true) && !island.isVoidSave();
        if (loseCoins && island.getCoins() >= 2.0) {
            double loss = Math.floor(island.getCoins() * 0.5);
            island.takeCoins(loss);
            player.sendMessage(ColorUtil.color("&cYou fell into the void and lost &6" + ColorUtil.formatCoins(loss) + " coins&c."));
            plugin.getIslandManager().save();
        } else {
            player.sendMessage(ColorUtil.color("&cYou fell into the void! &7(Returned to your island spawn)"));
        }
    }

    private boolean canModify(Player player, Location loc) {
        if (player.hasPermission("soloskyblock.admin")) {
            return true;
        }
        IslandData island = plugin.getIslandManager().getIslandAt(loc);
        return island != null && island.getOwner().equals(player.getUniqueId());
    }

    private void consumeOneInHand(Player player, ItemStack hand) {
        if (hand == null) return;
        if (hand.getAmount() <= 1) {
            player.setItemInHand(null);
        } else {
            hand.setAmount(hand.getAmount() - 1);
            player.setItemInHand(hand);
        }
    }
}
