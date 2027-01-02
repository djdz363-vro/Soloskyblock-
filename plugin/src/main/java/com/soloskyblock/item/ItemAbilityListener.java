package com.soloskyblock.item;

import com.soloskyblock.combat.Combat;
import com.soloskyblock.combat.CombatMath;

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
import org.bukkit.entity.Monster;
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
            if (!prepareTeleportWeapon(event)) {
                return;
            }
            useAote(player);
        } else if ("aotv".equals(id)) {
            if (!prepareTeleportWeapon(event)) {
                return;
            }
            useAotv(player);
        } else if ("hyperion".equals(id)) {
            if (!prepareTeleportWeapon(event)) {
                return;
            }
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
            player.setVelocity(grappleVelocity(player, event.getHook().getLocation()));
            player.setFallDistance(0.0f);
            safeLanding.put(player.getUniqueId(), System.currentTimeMillis() + 10000L);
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
            if (island != null && !island.isWithinBounds(
                    current.getLocation(), plugin.getIslandManager().getIslandRadius())) {
                continue;
            }
            if (current.getType() == Material.LOG || current.getType() == Material.LOG_2) {
                if (!current.equals(start)) {
                    // Extra Timber Axe breaks do not fire a normal BlockBreakEvent,
                    // so record progression here before the block is removed.
                    // Placed resource blocks remain excluded by the same metadata
                    // guard used by ProgressionListener.
                    if (!current.hasMetadata("sb_placed")) {
                        plugin.getProgressionManager().recordBlockBreak(player, current);
                    }
                    current.getWorld().playEffect(current.getLocation().add(0.5, 0.5, 0.5), Effect.STEP_SOUND, current.getTypeId());
                    current.breakNaturally(player.getItemInHand());
                }
                broken++;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            if (dx == 0 && dy == 0 && dz == 0) continue;
                            Block next = current.getRelative(dx, dy, dz);
                            if (island != null && !island.isWithinBounds(
                                    next.getLocation(), plugin.getIslandManager().getIslandRadius())) {
                                continue;
                            }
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


    private final java.util.Map<java.util.UUID, Long> safeLanding = new java.util.HashMap<java.util.UUID, Long>();

    /** Arcs the player to the bobber: farther and higher hooks pull harder. */
    private Vector grappleVelocity(Player player, Location hook) {
        Vector offset = hook.toVector().subtract(player.getLocation().toVector());
        double distance = Math.max(1.0, offset.length());
        double x = offset.getX() / distance * (1.0 + 0.07 * distance);
        double z = offset.getZ() / distance * (1.0 + 0.07 * distance);
        double y = offset.getY() / distance * (1.0 + 0.03 * distance) + 0.04 * distance;
        double flat = Math.sqrt(x * x + z * z);
        if (flat > 3.0) {
            x *= 3.0 / flat;
            z *= 3.0 / flat;
        }
        // At least a hop, so ground friction does not eat the pull.
        return new Vector(x, Math.max(0.55, Math.min(2.2, y)), z);
    }

    @EventHandler(ignoreCancelled = true)
    public void onGrappleFall(org.bukkit.event.entity.EntityDamageEvent event) {
        if (event.getCause() != org.bukkit.event.entity.EntityDamageEvent.DamageCause.FALL) return;
        Long until = safeLanding.remove(event.getEntity().getUniqueId());
        if (until != null && System.currentTimeMillis() < until) event.setCancelled(true);
    }

    private void useAote(Player player) {
        useInstantTransmission(player, 8, 50, "Instant Transmission");
    }

    private void useAotv(Player player) {
        if (player.isSneaking()) {
            useEtherwarp(player);
        } else {
            useInstantTransmission(player, 9, 50, "Instant Transmission");
        }
    }

    /**
     * Shared AOTE/AOTV movement. Unlike the old vertical-ground search, the
     * transmission ray finds the furthest player-sized clear position along
     * the crosshair. A supporting floor is not required.
     */
    private void useInstantTransmission(Player player, int range, int manaCost, String abilityName) {
        Transmission.Spot spot = aim(player, range);
        if (spot == null) {
            player.sendMessage(ColorUtil.color("&cThere are blocks in the way!"));
            return;
        }
        if (!canTeleportTo(player, spot)) {
            player.sendMessage(ColorUtil.color("&cThat landing spot is on a private island."));
            return;
        }
        if (!plugin.getPlayerManager().consumeMana(player, manaCost)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b" + manaCost + " Mana&7)"));
            return;
        }
        if (!teleportToSpot(player, spot)) {
            plugin.getPlayerManager().refundMana(player, manaCost);
            player.sendMessage(ColorUtil.color("&cTeleportation was cancelled. No mana was consumed."));
            return;
        }

        plugin.getPlayerManager().addSpeedBuff(player.getUniqueId(), "aote", 50, 3000L);
        NmsUtil.playSoundSafe(player, "ENDERMAN_TELEPORT", 0.85f, 1.0f);
        player.getWorld().playEffect(player.getLocation(), Effect.ENDER_SIGNAL, 0);
        plugin.getPlayerManager().sendAbilityActionBar(player, abilityName, manaCost);
    }

    /**
     * Sneak-right-click AOTV Etherwarp. It targets the first safe solid block
     * touched by the ray (up to 57 blocks) and requires two clear body blocks.
     */
    private void useEtherwarp(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();
        Transmission.Spot spot = Transmission.etherwarp(grid(player.getWorld()),
                eye.getX(), eye.getY(), eye.getZ(),
                direction.getX(), direction.getY(), direction.getZ(), 57.0);
        if (spot == null) {
            player.sendMessage(ColorUtil.color("&cYou can't teleport there!"));
            return;
        }

        Block landingFloor = player.getWorld().getBlockAt(
                floor(spot.x), floor(spot.y) - 1, floor(spot.z));
        if (!isSafeTeleportFloor(landingFloor)) {
            player.sendMessage(ColorUtil.color("&cYou can't teleport there!"));
            return;
        }
        if (!canTeleportTo(player, spot)) {
            player.sendMessage(ColorUtil.color("&cThat landing spot is on a private island."));
            return;
        }
        if (!plugin.getPlayerManager().consumeMana(player, 180)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b180 Mana&7)"));
            return;
        }
        if (!teleportToSpot(player, spot)) {
            plugin.getPlayerManager().refundMana(player, 180);
            player.sendMessage(ColorUtil.color("&cTeleportation was cancelled. No mana was consumed."));
            return;
        }

        NmsUtil.playSoundSafe(player, "ENDERMAN_TELEPORT", 0.85f, 1.0f);
        player.getWorld().playEffect(player.getLocation(), Effect.ENDER_SIGNAL, 0);
        plugin.getPlayerManager().sendAbilityActionBar(player, "Ether Transmission", 180);
    }

    /**
     * Wither Impact remains usable even when there is no new teleport column
     * (for example, repeatedly aiming at the block directly beneath the player).
     * In that case the implosion is centred on the player's current position.
     */
    private void useHyperion(Player player) {
        if (!isCooldownReady(player, "hyperion", 50L, false) /* no cooldown; only stops a double click */) {
            return;
        }
        if (!plugin.getPlayerManager().consumeMana(player, 150)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b150 Mana&7)"));
            return;
        }
        plugin.getPlayerManager().setCooldown(
                player.getUniqueId(), "hyperion", System.currentTimeMillis());

        Location center = player.getLocation().clone();
        Transmission.Spot spot = aim(player, 10);
        if (spot != null) {
            if (!canTeleportTo(player, spot)) {
                player.sendMessage(ColorUtil.color("&cThat landing spot is on a private island."));
            } else if (teleportToSpot(player, spot)) {
                center = player.getLocation().clone();
            }
        }

        NmsUtil.playSoundSafe(center, "EXPLODE", 0.8f, 1.2f);
        NmsUtil.playSoundSafe(center, "ZOMBIE_REMEDY", 0.5f, 1.8f);
        center.getWorld().playEffect(center, Effect.EXPLOSION_LARGE, 0);

        double heal = Math.min(player.getMaxHealth(), player.getHealth() + 4.0);
        player.setHealth(heal);

        double magic = CombatMath.magic(40.0, plugin.getPlayerManager().getStats(player).intelligence);
        int hits = 0;
        for (Entity entity : center.getWorld().getNearbyEntities(center, 6.0, 5.0, 6.0)) {
            if (entity instanceof Monster && !plugin.getIslandManager().isJerry(entity)) {
                Combat.magicDamage((LivingEntity) entity, player, magic);
                hits++;
            }
        }
        plugin.getPlayerManager().sendAbilityActionBar(
                player, "Wither Impact" + (hits > 0 ? " (" + hits + " hits)" : ""), 150);
    }

    private void useRogueSword(Player player) {
        if (!plugin.getPlayerManager().consumeMana(player, 50)) {
            player.sendMessage(ColorUtil.color("&cNot enough mana! &7(Need &b50 Mana&7)"));
            return;
        }
        plugin.getPlayerManager().addSpeedBuff(player.getUniqueId(), "rogue", 100, 30000L);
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
        IslandData island = plugin.getIslandManager().getIslandAt(origin.getLocation());
        if (island == null || (!island.getOwner().equals(player.getUniqueId())
                && !player.hasPermission("soloskyblock.admin"))) {
            player.sendMessage(ColorUtil.color("&cYou can only use this on your own island!"));
            return;
        }
        if (!checkAndSetCooldown(player, "plumbers_sponge", 1000L, true)) {
            return;
        }
        int drained = 0;
        World world = origin.getWorld();
        int islandRadius = plugin.getIslandManager().getIslandRadius();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    Block b = world.getBlockAt(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if ((b.getType() == Material.WATER || b.getType() == Material.STATIONARY_WATER)
                            && island.isWithinBounds(b.getLocation(), islandRadius)) {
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


    private boolean prepareTeleportWeapon(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK
                && event.getClickedBlock() != null
                && !player.isSneaking()
                && isUsable(event.getClickedBlock().getType())) {
            return false;
        }
        event.setCancelled(true);
        // Bukkit 1.8 can deliver duplicate click paths for one physical input.
        // This short guard is separate from Hyperion's actual ability cooldown.
        return checkAndSetCooldown(player, "teleport_input", 50L, false);
    }

    private Transmission.Spot aim(Player player, int range) {
        Location feet = player.getLocation();
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();
        return Transmission.instant(grid(player.getWorld()),
                feet.getX(), feet.getY(), feet.getZ(),
                eye.getY() - feet.getY(),
                direction.getX(), direction.getY(), direction.getZ(), range);
    }

    private Transmission.Grid grid(final World world) {
        return new Transmission.Grid() {
            @Override
            public boolean passable(int x, int y, int z) {
                if (y < 0 || y >= world.getMaxHeight()
                        || !world.isChunkLoaded(x >> 4, z >> 4)) {
                    return false;
                }
                Material type = world.getBlockAt(x, y, z).getType();
                if (type == Material.WEB || type == Material.PORTAL
                        || type == Material.FIRE || type == Material.CACTUS
                        || type == Material.WATER || type == Material.STATIONARY_WATER
                        || type == Material.LAVA || type == Material.STATIONARY_LAVA) {
                    return false;
                }
                if (!type.isSolid()) {
                    return true;
                }
                switch (type) {
                    case SIGN_POST:
                    case WALL_SIGN:
                    case STANDING_BANNER:
                    case WALL_BANNER:
                    case STONE_PLATE:
                    case WOOD_PLATE:
                    case GOLD_PLATE:
                    case IRON_PLATE:
                        return true;
                    default:
                        return false;
                }
            }
        };
    }

    private boolean canTeleportTo(Player player, Transmission.Spot spot) {
        Location destination = new Location(player.getWorld(), spot.x, spot.y, spot.z);
        IslandData island = plugin.getIslandManager().getIslandAt(destination);
        return island == null
                || island.getOwner().equals(player.getUniqueId())
                || island.isAllowVisitors()
                || player.hasPermission("soloskyblock.admin");
    }

    private boolean teleportToSpot(Player player, Transmission.Spot spot) {
        if (player.isInsideVehicle()) {
            player.leaveVehicle();
        }
        if (!SmoothTeleport.teleport(player, spot.x, spot.y, spot.z)) {
            return false;
        }
        player.setFallDistance(0.0f);
        return true;
    }

    private boolean isUsable(Material type) {
        switch (type) {
            case CHEST:
            case TRAPPED_CHEST:
            case ENDER_CHEST:
            case WORKBENCH:
            case FURNACE:
            case BURNING_FURNACE:
            case HOPPER:
            case DROPPER:
            case DISPENSER:
            case ANVIL:
            case ENCHANTMENT_TABLE:
            case WOODEN_DOOR:
            case FENCE_GATE:
            case TRAP_DOOR:
            case LEVER:
            case STONE_BUTTON:
            case WOOD_BUTTON:
                return true;
            default:
                return false;
        }
    }

    private int floor(double value) {
        return (int) Math.floor(value);
    }

    private boolean isSafeTeleportFloor(Block block) {
        if (block == null || !block.getType().isSolid() || block.isLiquid()) {
            return false;
        }
        Material type = block.getType();
        // Legacy Material.isSolid() also includes fences, panes, signs, gates,
        // stairs, slabs and other partial collision shapes. They are not safe
        // full-height landing platforms for a player-sized teleport.
        switch (type) {
            case CACTUS:
            case FIRE:
            case LAVA:
            case STATIONARY_LAVA:
            case STEP:
            case WOOD_STEP:
            case STONE_SLAB2:
            case COBBLESTONE_STAIRS:
            case WOOD_STAIRS:
            case BRICK_STAIRS:
            case NETHER_BRICK_STAIRS:
            case SANDSTONE_STAIRS:
            case SPRUCE_WOOD_STAIRS:
            case BIRCH_WOOD_STAIRS:
            case JUNGLE_WOOD_STAIRS:
            case ACACIA_STAIRS:
            case DARK_OAK_STAIRS:
            case SMOOTH_STAIRS:
            case QUARTZ_STAIRS:
            case RED_SANDSTONE_STAIRS:
            case FENCE:
            case NETHER_FENCE:
            case IRON_FENCE:
            case COBBLE_WALL:
            case SPRUCE_FENCE:
            case BIRCH_FENCE:
            case JUNGLE_FENCE:
            case DARK_OAK_FENCE:
            case ACACIA_FENCE:
            case FENCE_GATE:
            case SPRUCE_FENCE_GATE:
            case BIRCH_FENCE_GATE:
            case JUNGLE_FENCE_GATE:
            case DARK_OAK_FENCE_GATE:
            case ACACIA_FENCE_GATE:
            case THIN_GLASS:
            case STAINED_GLASS_PANE:
            case SIGN_POST:
            case WALL_SIGN:
            case WOODEN_DOOR:
            case IRON_DOOR_BLOCK:
            case SPRUCE_DOOR:
            case BIRCH_DOOR:
            case JUNGLE_DOOR:
            case ACACIA_DOOR:
            case DARK_OAK_DOOR:
            case TRAP_DOOR:
            case IRON_TRAPDOOR:
            case STONE_PLATE:
            case GOLD_PLATE:
            case IRON_PLATE:
            case WOOD_PLATE:
            case DAYLIGHT_DETECTOR:
            case DAYLIGHT_DETECTOR_INVERTED:
            case CAKE_BLOCK:
            case BED_BLOCK:
            case SOIL:
            case CHEST:
            case TRAPPED_CHEST:
            case ENDER_CHEST:
            case HOPPER:
            case CAULDRON:
            case BREWING_STAND:
            case ENCHANTMENT_TABLE:
            case PISTON_EXTENSION:
            case PISTON_MOVING_PIECE:
                return false;
            default:
                return true;
        }
    }


    private boolean checkAndSetCooldown(Player player, String key, long cooldownMs, boolean notify) {
        if (!isCooldownReady(player, key, cooldownMs, notify)) {
            return false;
        }
        plugin.getPlayerManager().setCooldown(player.getUniqueId(), key, System.currentTimeMillis());
        return true;
    }

    private boolean isCooldownReady(Player player, String key, long cooldownMs, boolean notify) {
        long elapsed = System.currentTimeMillis()
                - plugin.getPlayerManager().getCooldown(player.getUniqueId(), key);
        if (elapsed >= cooldownMs) {
            return true;
        }
        if (notify) {
            double remaining = (cooldownMs - elapsed) / 1000.0;
            player.sendMessage(ColorUtil.color("&cAbility is on cooldown for &e"
                    + String.format(java.util.Locale.US, "%.1f", remaining) + "s&c!"));
        }
        return false;
    }
}
