package com.soloskyblock.item;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.SkyblockMenuGUI;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Implements all working Hypixel Skyblock custom item abilities:
 * - AOTE (Instant Transmission)
 * - Hyperion (Wither Impact)
 * - Rogue Sword (Speed Boost)
 * - Aspect of the Jerry (Parley)
 * - Grappling Hook
 * - Jungle Axe / Treecapitator (Timber)
 * - Magical Water Bucket (infinite water)
 * - Plumber's Sponge (drain water)
 * - Builder's Wand (extend matching blocks)
 * - Day / Night Savers
 * - Skyblock Menu Nether Star
 */
public class ItemAbilityListener implements Listener {

    private final SoloSkyblockPlugin plugin;

    public ItemAbilityListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack hand = player.getItemInHand();
        String id = ItemTagUtil.getSkyblockId(hand);
        if (id == null) {
            return;
        }
        Action action = event.getAction();
        boolean isRightClick = (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK);
        if (!isRightClick) {
            return;
        }

        if ("skyblock_menu".equals(id)) {
            event.setCancelled(true);
            IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
            SkyblockMenuGUI.open(plugin, player, island);
            return;
        }

        if ("aote".equals(id)) {
            event.setCancelled(true);
            useAote(player);
        } else if ("hyperion".equals(id)) {
            event.setCancelled(true);
            useHyperion(player);
        } else if ("rogue_sword".equals(id)) {
            event.setCancelled(true);
            useRogueSword(player);
        } else if ("asotj".equals(id)) {
            event.setCancelled(true);
            useAspectOfTheJerry(player);
        } else if ("day_saver".equals(id)) {
            event.setCancelled(true);
            toggleIslandTime(player, "DAY", "&eIsland time locked to &6Permanent Day&e!");
        } else if ("night_saver".equals(id)) {
            event.setCancelled(true);
            toggleIslandTime(player, "NIGHT", "&9Island time locked to &bPermanent Night&9!");
        } else if ("plumbers_sponge".equals(id) && event.getClickedBlock() != null) {
            event.setCancelled(true);
            usePlumbersSponge(player, event.getClickedBlock().getRelative(event.getBlockFace()));
        } else if ("builders_wand".equals(id) && event.getClickedBlock() != null) {
            event.setCancelled(true);
            useBuildersWand(player, event.getClickedBlock(), event.getBlockFace());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMagicalBucket(PlayerBucketEmptyEvent event) {
        final Player player = event.getPlayer();
        ItemStack hand = player.getItemInHand();
        if (!"magical_water_bucket".equals(ItemTagUtil.getSkyblockId(hand))) {
            return;
        }
        final int slot = player.getInventory().getHeldItemSlot();
        final ItemStack infinite = hand.clone();
        infinite.setAmount(1);
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                player.getInventory().setItem(slot, infinite);
            }
        });
        NmsUtil.playSoundSafe(player, "SPLASH", 0.5f, 1.3f);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onGrapple(PlayerFishEvent event) {
        Player player = event.getPlayer();
        if (!"grappling_hook".equals(ItemTagUtil.getSkyblockId(player.getItemInHand()))) {
            return;
        }
        PlayerFishEvent.State state = event.getState();
        if (state == PlayerFishEvent.State.IN_GROUND || state == PlayerFishEvent.State.FAILED_ATTEMPT || state == PlayerFishEvent.State.CAUGHT_ENTITY) {
            if (!checkAndSetCooldown(player, "grappling_hook", 2000L, true)) {
                return;
            }
            Location hookLoc = event.getHook().getLocation();
            Location playerLoc = player.getLocation();
            Vector direction = hookLoc.toVector().subtract(playerLoc.toVector());
            direction.multiply(0.32);
            direction.setY(Math.max(0.45, Math.min(1.15, direction.getY() + 0.55)));
            if (direction.length() > 2.4) {
                direction.normalize().multiply(2.4);
            }
            player.setVelocity(direction);
            player.setFallDistance(0.0f);
            NmsUtil.playSoundSafe(player, "BAT_TAKEOFF", 0.8f, 1.4f);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTimberBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block start = event.getBlock();
        if (start.getType() != Material.LOG && start.getType() != Material.LOG_2) {
            return;
        }
        String id = ItemTagUtil.getSkyblockId(player.getItemInHand());
        int maxLogs;
        if ("jungle_axe".equals(id)) {
            maxLogs = 10;
        } else if ("treecapitator".equals(id)) {
            maxLogs = 35;
        } else {
            return;
        }
        if (!checkAndSetCooldown(player, "timber", 2000L, false)) {
            return;
        }
        IslandData island = plugin.getIslandManager().getIslandAt(start.getLocation());
        if (island != null && !island.getOwner().equals(player.getUniqueId()) && !player.hasPermission("soloskyblock.admin")) {
            return;
        }

        Queue<Block> queue = new ArrayDeque<Block>();
        Set<Block> visited = new HashSet<Block>();
        queue.add(start);
        visited.add(start);

        int broken = 0;
        while (!queue.isEmpty() && broken < maxLogs) {
            Block current = queue.poll();
            if (current.getType() == Material.LOG || current.getType() == Material.LOG_2) {
                if (!current.equals(start)) {
                    current.getWorld().playEffect(current.getLocation().add(0.5, 0.5, 0.5), Effect.STEP_SOUND, current.getTypeId());
                    current.breakNaturally(player.getItemInHand());
                }
                broken++;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            if (dx == 0 && dy == 0 && dz == 0) continue;
                            Block next = current.getRelative(dx, dy, dz);
                            if (!visited.contains(next) && (next.getType() == Material.LOG || next.getType() == Material.LOG_2)) {
                                visited.add(next);
                                queue.add(next);
                            }
                        }
                    }
                }
            }
        }
        if (broken > 1) {
            NmsUtil.playSoundSafe(start.getLocation(), "DIG_WOOD", 0.9f, 0.8f);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDropMenuStar(PlayerDropItemEvent event) {
        if ("skyblock_menu".equals(ItemTagUtil.getSkyblockId(event.getItemDrop().getItemStack()))) {
            event.setCancelled(true);
        }
    }

    private void useAote(Player player) {
        Location target = findSafeTeleport(player, 8);
        if (target == null) {
            player.sendMessage(ColorUtil.color("&cThere is no clear path ahead to teleport."));
            return;
        }
        if (!plugin.getPlayerManager().consumeMana(player, 50)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b50 Mana&7)"));
            return;
        }
        player.teleport(target);
        player.setFallDistance(0.0f);
        plugin.getPlayerManager().addSpeedBuff(player.getUniqueId(), 50, 3000L);
        NmsUtil.playSoundSafe(player, "ENDERMAN_TELEPORT", 0.85f, 1.0f);
        player.getWorld().playEffect(target, Effect.ENDER_SIGNAL, 0);
        plugin.getPlayerManager().sendAbilityActionBar(player, "Instant Transmission", 50);
    }

    private void useHyperion(Player player) {
        Location target = findSafeTeleport(player, 10);
        if (target == null) {
            player.sendMessage(ColorUtil.color("&cThere is no clear path ahead to teleport."));
            return;
        }
        if (!checkAndSetCooldown(player, "hyperion", 500L, false)) {
            return;
        }
        if (!plugin.getPlayerManager().consumeMana(player, 150)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b150 Mana&7)"));
            return;
        }
        player.teleport(target);
        player.setFallDistance(0.0f);

        // Wither Impact explosion visual + damage nearby monsters
        NmsUtil.playSoundSafe(target, "EXPLODE", 0.8f, 1.2f);
        NmsUtil.playSoundSafe(target, "ZOMBIE_REMEDY", 0.5f, 1.8f);
        target.getWorld().playEffect(target, Effect.EXPLOSION_LARGE, 0);

        double heal = Math.min(player.getMaxHealth(), player.getHealth() + 4.0);
        player.setHealth(heal);

        int hits = 0;
        for (Entity e : target.getWorld().getNearbyEntities(target, 6.0, 5.0, 6.0)) {
            if (e instanceof Creature && !plugin.getIslandManager().isJerry(e)) {
                LivingEntity le = (LivingEntity) e;
                le.damage(40.0, player);
                hits++;
            }
        }
        plugin.getPlayerManager().sendAbilityActionBar(player, "Wither Impact" + (hits > 0 ? " (" + hits + " hits)" : ""), 150);
    }

    private void useRogueSword(Player player) {
        if (!plugin.getPlayerManager().consumeMana(player, 50)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b50 Mana&7)"));
            return;
        }
        plugin.getPlayerManager().addSpeedBuff(player.getUniqueId(), 100, 30000L);
        NmsUtil.playSoundSafe(player, "NOTE_PLING", 0.8f, 1.8f);
        plugin.getPlayerManager().sendAbilityActionBar(player, "Speed Boost", 50);
    }

    private void useAspectOfTheJerry(Player player) {
        if (!checkAndSetCooldown(player, "asotj", 5000L, true)) {
            return;
        }
        NmsUtil.playSoundSafe(player, "VILLAGER_IDLE", 1.0f, 1.0f);
        player.sendMessage(ColorUtil.color("&aJerry approves of your swing."));
    }

    private void toggleIslandTime(Player player, String mode, String msg) {
        if (!checkAndSetCooldown(player, "time_saver", 1000L, false)) {
            return;
        }
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        if (mode.equalsIgnoreCase(island.getTimeMode())) {
            island.setTimeMode("CYCLE");
            player.sendMessage(ColorUtil.color("&eIsland time restored to &aNormal Cycle&e."));
        } else {
            island.setTimeMode(mode);
            player.sendMessage(ColorUtil.color(msg));
        }
        plugin.getIslandManager().applyTimeSetting(player, island);
        plugin.getIslandManager().save();
        NmsUtil.playSoundSafe(player, "NOTE_PLING", 0.8f, 1.4f);
    }

    private void usePlumbersSponge(Player player, Block origin) {
        if (!checkAndSetCooldown(player, "plumbers_sponge", 1000L, true)) {
            return;
        }
        IslandData island = plugin.getIslandManager().getIslandAt(origin.getLocation());
        if (island != null && !island.getOwner().equals(player.getUniqueId()) && !player.hasPermission("soloskyblock.admin")) {
            player.sendMessage(ColorUtil.color("&cYou can only use this on your own island!"));
            return;
        }
        int drained = 0;
        World world = origin.getWorld();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    Block b = world.getBlockAt(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (b.getType() == Material.WATER || b.getType() == Material.STATIONARY_WATER) {
                        b.setType(Material.AIR, false);
                        drained++;
                    }
                }
            }
        }
        if (drained > 0) {
            player.sendMessage(ColorUtil.color("&aDrained &b" + drained + " &awater blocks!"));
            NmsUtil.playSoundSafe(player, "SWIM", 0.8f, 1.4f);
        } else {
            player.sendMessage(ColorUtil.color("&7No water found nearby."));
        }
    }

    @SuppressWarnings("deprecation")
    private void useBuildersWand(Player player, Block clicked, BlockFace face) {
        IslandData island = plugin.getIslandManager().getIslandAt(clicked.getLocation());
        if (island == null || (!island.getOwner().equals(player.getUniqueId()) && !player.hasPermission("soloskyblock.admin"))) {
            player.sendMessage(ColorUtil.color("&cYou can only use Builder's Wand on your own island!"));
            return;
        }
        Material targetMat = clicked.getType();
        byte targetData = clicked.getData();
        if (!targetMat.isSolid() || targetMat == Material.BEDROCK || targetMat == Material.CHEST) {
            return;
        }

        // BFS across coplanar connected matching blocks whose adjacent face cell is AIR
        Queue<Block> queue = new ArrayDeque<Block>();
        Set<Block> visited = new HashSet<Block>();
        queue.add(clicked);
        visited.add(clicked);

        int maxPlace = 64;
        int placed = 0;
        BlockFace[] ortho = getOrthogonalFaces(face);

        while (!queue.isEmpty() && placed < maxPlace) {
            Block cur = queue.poll();
            Block dest = cur.getRelative(face);
            if (dest.getType() != Material.AIR) {
                continue;
            }
            if (!island.isWithinBounds(dest.getLocation(), plugin.getIslandManager().getIslandRadius())) {
                continue;
            }
            if (!consumeMaterialFromInventory(player, targetMat, targetData)) {
                break;
            }
            dest.setTypeIdAndData(targetMat.getId(), targetData, false);
            placed++;

            for (BlockFace dir : ortho) {
                Block next = cur.getRelative(dir);
                if (!visited.contains(next) && next.getType() == targetMat && next.getData() == targetData) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        if (placed > 0) {
            player.sendMessage(ColorUtil.color("&6Builder's Wand &8» &aPlaced &e" + placed + " &ablocks!"));
            NmsUtil.playSoundSafe(player, "DIG_STONE", 0.7f, 1.3f);
        } else {
            player.sendMessage(ColorUtil.color("&cYou don't have enough matching blocks in your inventory!"));
        }
    }

    private BlockFace[] getOrthogonalFaces(BlockFace face) {
        if (face == BlockFace.UP || face == BlockFace.DOWN) {
            return new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
        }
        if (face == BlockFace.NORTH || face == BlockFace.SOUTH) {
            return new BlockFace[]{BlockFace.UP, BlockFace.DOWN, BlockFace.EAST, BlockFace.WEST};
        }
        return new BlockFace[]{BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH};
    }

    private boolean consumeMaterialFromInventory(Player player, Material mat, byte data) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && item.getType() == mat && item.getDurability() == data
                    && ItemTagUtil.getSkyblockId(item) == null) {
                if (item.getAmount() <= 1) {
                    contents[i] = null;
                } else {
                    item.setAmount(item.getAmount() - 1);
                }
                player.getInventory().setContents(contents);
                return true;
            }
        }
        return false;
    }

    private Location findSafeTeleport(Player player, int maxBlocks) {
        Location start = player.getLocation().clone();
        Vector direction = start.getDirection().normalize();
        if (direction.lengthSquared() < 0.0001) {
            return null;
        }

        Location lastSafe = null;
        for (double distance = 0.10; distance <= maxBlocks; distance += 0.10) {
            Location candidate = start.clone().add(direction.clone().multiply(distance));
            if (!hasClearPlayerSpace(candidate)) {
                break;
            }
            lastSafe = candidate;
        }
        if (lastSafe == null || lastSafe.distanceSquared(start) < 0.09) {
            return null;
        }
        lastSafe.setYaw(start.getYaw());
        lastSafe.setPitch(start.getPitch());
        return lastSafe;
    }

    private boolean hasClearPlayerSpace(Location feetLocation) {
        World world = feetLocation.getWorld();
        if (world == null) {
            return false;
        }
        double[] horizontal = {-0.29, 0.29};
        double[] heights = {0.10, 0.90, 1.70};
        for (double xOffset : horizontal) {
            for (double zOffset : horizontal) {
                for (double height : heights) {
                    int x = (int) Math.floor(feetLocation.getX() + xOffset);
                    int y = (int) Math.floor(feetLocation.getY() + height);
                    int z = (int) Math.floor(feetLocation.getZ() + zOffset);
                    if (world.getBlockAt(x, y, z).getType().isSolid()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean checkAndSetCooldown(Player player, String key, long cooldownMs, boolean notify) {
        long now = System.currentTimeMillis();
        long last = plugin.getPlayerManager().getCooldown(player.getUniqueId(), key);
        long elapsed = now - last;
        if (elapsed < cooldownMs) {
            if (notify) {
                double rem = (cooldownMs - elapsed) / 1000.0;
                player.sendMessage(ColorUtil.color("&cAbility is on cooldown for &e"
                        + String.format(java.util.Locale.US, "%.1f", rem) + "s&c!"));
            }
            return false;
        }
        plugin.getPlayerManager().setCooldown(player.getUniqueId(), key, now);
        return true;
    }
}
