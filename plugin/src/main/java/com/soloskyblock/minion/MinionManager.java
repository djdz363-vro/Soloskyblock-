package com.soloskyblock.minion;

import com.soloskyblock.util.SafeYaml;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import com.soloskyblock.util.RomanNumeral;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Manages working Hypixel Skyblock-style minions:
 * - Spawning/despawning mini ArmorStand avatars + holograms
 * - Ticking placement/mining animation across 5x5 layout
 * - Compactor / Super Compactor 3000 compression
 * - Budget Hopper overflow coin sales
 * - Offline progress calculation
 * - Persistence in data/minions.yml
 */
public class MinionManager {

    private final SoloSkyblockPlugin plugin;
    private final File dataFile;
    private final Random random = new Random();

    private final Map<UUID, MinionData> minions = new HashMap<UUID, MinionData>();
    private final Map<UUID, UUID> entityToMinion = new HashMap<UUID, UUID>();
    private BukkitTask tickTask;

    public MinionManager(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data/minions.yml");
    }

    public void startTask() {
        stopTask();
        // Run every 10 ticks (0.5s) for smooth animation & low overhead
        tickTask = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            @Override
            public void run() {
                tickAll();
            }
        }, 20L, 10L);
    }

    public void stopTask() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
    }

    public Collection<MinionData> getAllMinions() {
        return Collections.unmodifiableCollection(minions.values());
    }

    public MinionData getMinion(UUID id) {
        return minions.get(id);
    }

    public MinionData getMinionByEntity(UUID entityUuid) {
        UUID minionId = entityToMinion.get(entityUuid);
        return minionId == null ? null : minions.get(minionId);
    }

    public List<MinionData> getMinionsByOwner(UUID owner) {
        List<MinionData> result = new ArrayList<MinionData>();
        for (MinionData data : minions.values()) {
            if (data.getOwner().equals(owner)) {
                result.add(data);
            }
        }
        return result;
    }

    public int getMaxMinionSlots(UUID owner) {
        int base = plugin.getConfig().getInt("gameplay.base-minion-slots", 5);
        int max = plugin.getConfig().getInt("gameplay.max-minion-slots", 24);
        IslandData island = plugin.getIslandManager().getIsland(owner);
        int uniqueCrafts = island == null ? 1 : island.getCraftedMinions().size();
        return MinionMath.computeMinionSlots(uniqueCrafts, base, max);
    }

    public boolean canPlaceMore(UUID owner) {
        return getMinionsByOwner(owner).size() < getMaxMinionSlots(owner);
    }

    public MinionData spawnNewMinion(UUID owner, MinionType type, int tier, Location location) {
        Location centered = location.clone();
        centered.setX(centered.getBlockX() + 0.5);
        centered.setY(centered.getBlockY());
        centered.setZ(centered.getBlockZ() + 0.5);
        centered.setYaw(0.0f);
        centered.setPitch(0.0f);

        MinionData data = new MinionData(UUID.randomUUID(), owner, type, tier, centered);
        minions.put(data.getId(), data);

        IslandData island = plugin.getIslandManager().getIsland(owner);
        if (island != null) {
            island.recordCraftedMinion(type.name(), data.getTier());
        }

        spawnEntities(data);
        save();
        return data;
    }

    public void removeMinion(MinionData data) {
        if (data == null) {
            return;
        }
        despawnEntities(data);
        minions.remove(data.getId());
        save();
    }

    public void removeAllMinionsForOwner(UUID owner) {
        Iterator<Map.Entry<UUID, MinionData>> it = minions.entrySet().iterator();
        while (it.hasNext()) {
            MinionData data = it.next().getValue();
            if (data.getOwner().equals(owner)) {
                despawnEntities(data);
                it.remove();
            }
        }
        save();
    }

    public ItemStack createMinionItem(MinionType type, int tier) {
        int clamped = MinionMath.clampTier(tier);
        String roman = RomanNumeral.toRoman(clamped);
        double speed = type.getBaseActionSeconds(clamped);
        int storageSlots = MinionMath.getStorageSlots(clamped);

        return new ItemBuilder(type.getHeadBlock(), 1)
                .name("&9" + type.getDisplayName() + " Minion " + roman)
                .lore(
                        "&7Place this minion and it will start",
                        "&7generating and harvesting " + type.getDisplayName().toLowerCase() + "!",
                        "&7Minions also work when you are offline!",
                        "",
                        "&7Time Between Actions: &a" + formatActionTime(speed) + "s",
                        "&7Max Storage: &e" + (storageSlots * 64),
                        "",
                        "&9&lRARE MINION"
                )
                .glow(true)
                .tag("sb_id", "minion_" + type.name().toLowerCase())
                .tag("minion_type", type.name())
                .tag("minion_tier", String.valueOf(clamped))
                .build();
    }

    public void spawnAllLoaded() {
        for (MinionData data : minions.values()) {
            Location loc = data.getLocation();
            if (isChunkLoaded(loc)) {
                spawnEntities(data);
            }
        }
    }

    public void despawnAll() {
        for (MinionData data : minions.values()) {
            despawnEntities(data);
        }
        entityToMinion.clear();
    }

    public void spawnEntities(MinionData data) {
        if (data == null || data.getLocation() == null || data.getLocation().getWorld() == null) {
            return;
        }
        despawnEntities(data);
        Location loc = data.getLocation();
        Chunk chunk = loc.getChunk();
        if (!chunk.isLoaded()) {
            chunk.load();
        }
        // Clean up any stale minion armor stands at exact same coordinate
        for (Entity existing : loc.getWorld().getNearbyEntities(loc, 0.8, 2.2, 0.8)) {
            if (existing instanceof ArmorStand) {
                String n = existing.getCustomName();
                if (n != null && n.contains("MINION")) {
                    existing.remove();
                } else if (!((ArmorStand) existing).isVisible() && existing.isCustomNameVisible()) {
                    if (n != null && (n.startsWith("§a") || n.startsWith("§c") || n.startsWith("§e"))) {
                        existing.remove();
                    }
                }
            }
        }

        World world = loc.getWorld();

        // Mini ArmorStand avatar
        ArmorStand stand = (ArmorStand) world.spawnEntity(loc, EntityType.ARMOR_STAND);
        stand.setSmall(true);
        stand.setBasePlate(false);
        stand.setArms(true);
        stand.setGravity(false);
        stand.setCanPickupItems(false);
        stand.setRemoveWhenFarAway(false);
        stand.setHelmet(new ItemBuilder(data.getType().getHeadBlock(), 1).build());
        stand.setChestplate(new ItemBuilder(Material.LEATHER_CHESTPLATE, 1).leatherColor(data.getType().getArmorColor()).build());
        stand.setLeggings(new ItemBuilder(Material.LEATHER_LEGGINGS, 1).leatherColor(data.getType().getArmorColor()).build());
        stand.setBoots(new ItemBuilder(Material.LEATHER_BOOTS, 1).leatherColor(data.getType().getArmorColor()).build());
        stand.setItemInHand(new ItemStack(getToolForTier(data.getType(), data.getTier()), 1));
        stand.setRightArmPose(new EulerAngle(-0.4, 0.0, 0.0));
        data.setStandUuid(stand.getUniqueId());
        entityToMinion.put(stand.getUniqueId(), data.getId());

        // Floating name hologram
        String title = ColorUtil.color("&e&l" + data.getType().getDisplayName().toUpperCase()
                + " MINION &6" + RomanNumeral.toRoman(data.getTier()));
        ArmorStand holoName = spawnHoloLine(loc.clone().add(0.0, 1.48, 0.0), title);
        data.setHoloNameUuid(holoName.getUniqueId());
        entityToMinion.put(holoName.getUniqueId(), data.getId());

        // Floating status hologram
        ArmorStand holoStatus = spawnHoloLine(loc.clone().add(0.0, 1.22, 0.0), ColorUtil.color(data.getStatusText()));
        data.setHoloStatusUuid(holoStatus.getUniqueId());
        entityToMinion.put(holoStatus.getUniqueId(), data.getId());
    }

    public void updateHolograms(MinionData data) {
        if (data == null || data.getLocation() == null || data.getLocation().getWorld() == null) {
            return;
        }
        String title = ColorUtil.color("&e&l" + data.getType().getDisplayName().toUpperCase()
                + " MINION &6" + RomanNumeral.toRoman(data.getTier()));
        String status = ColorUtil.color(data.getStatusText());

        Entity nameEnt = findEntity(data.getLocation().getWorld(), data.getHoloNameUuid(), data.getLocation());
        if (nameEnt instanceof ArmorStand) {
            nameEnt.setCustomName(title);
        }
        Entity statusEnt = findEntity(data.getLocation().getWorld(), data.getHoloStatusUuid(), data.getLocation());
        if (statusEnt instanceof ArmorStand) {
            statusEnt.setCustomName(status);
        }
        Entity standEnt = findEntity(data.getLocation().getWorld(), data.getStandUuid(), data.getLocation());
        if (standEnt instanceof ArmorStand) {
            ((ArmorStand) standEnt).setItemInHand(new ItemStack(getToolForTier(data.getType(), data.getTier()), 1));
        }
    }

    public void despawnEntities(MinionData data) {
        if (data == null) {
            return;
        }
        Location loc = data.getLocation();
        if (loc != null && loc.getWorld() != null) {
            // Despawning is an intentional cleanup operation: load the minion
            // chunk so reset/pickup can always remove its tracked ArmorStands.
            if (!isChunkLoaded(loc)) {
                loc.getChunk().load();
            }
            removeEntityById(loc.getWorld(), data.getStandUuid(), loc);
            removeEntityById(loc.getWorld(), data.getHoloNameUuid(), loc);
            removeEntityById(loc.getWorld(), data.getHoloStatusUuid(), loc);
        }
        if (data.getStandUuid() != null) entityToMinion.remove(data.getStandUuid());
        if (data.getHoloNameUuid() != null) entityToMinion.remove(data.getHoloNameUuid());
        if (data.getHoloStatusUuid() != null) entityToMinion.remove(data.getHoloStatusUuid());
        data.setStandUuid(null);
        data.setHoloNameUuid(null);
        data.setHoloStatusUuid(null);
    }

    private ArmorStand spawnHoloLine(Location loc, String text) {
        ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setSmall(true);
        stand.setMarker(true);
        stand.setBasePlate(false);
        stand.setCustomName(text);
        stand.setCustomNameVisible(true);
        stand.setRemoveWhenFarAway(false);
        return stand;
    }

    private Entity findEntity(World world, UUID uuid, Location near) {
        if (uuid == null || world == null || near == null || !isChunkLoaded(near)) {
            return null;
        }
        for (Entity e : world.getNearbyEntities(near, 2.0, 3.0, 2.0)) {
            if (e.getUniqueId().equals(uuid)) {
                return e;
            }
        }
        return null;
    }

    private void removeEntityById(World world, UUID uuid, Location near) {
        Entity e = findEntity(world, uuid, near);
        if (e != null) {
            e.remove();
        }
    }

    private void tickAll() {
        long now = System.currentTimeMillis();
        for (MinionData data : minions.values()) {
            Location loc = data.getLocation();
            if (loc == null || loc.getWorld() == null) {
                continue;
            }
            Chunk chunk = loc.getChunk();
            if (!chunk.isLoaded()) {
                // The poll is a fallback if a platform unloads a chunk without
                // delivering the expected unload callback to this plugin.
                data.setChunkLoaded(false);
                continue;
            }
            // Safety net in case a platform misses a chunk-load callback: catch up
            // exactly once before resuming normal minion animation/actions.
            if (!data.isChunkLoaded()) {
                catchUpAfterChunkLoad(data, now);
                data.setChunkLoaded(true);
            }
            // Re-spawn visuals if missing
            if (data.getStandUuid() == null || findEntity(loc.getWorld(), data.getStandUuid(), loc) == null) {
                spawnEntities(data);
            }

            // Reset swinging arm gently on alternate ticks
            Entity standEnt = findEntity(loc.getWorld(), data.getStandUuid(), loc);
            if (standEnt instanceof ArmorStand && (data.getTickCounter() % 2 == 1)) {
                ((ArmorStand) standEnt).setRightArmPose(new EulerAngle(-0.4, 0.0, 0.0));
            }
            data.setTickCounter(data.getTickCounter() + 1);

            double actionMillis = data.getEffectiveActionSeconds() * 1000.0;
            if (now - data.getLastTickMillis() >= actionMillis) {
                data.setLastTickMillis(now);
                performAction(data, standEnt instanceof ArmorStand ? (ArmorStand) standEnt : null);
            }
        }
    }

    /**
     * Called after a minion's containing chunk has loaded. Progress accumulated
     * while the chunk was unloaded is calculated with the same time cap and
     * action-cycle math used when loading minions after a server restart.
     */
    public void handleChunkLoad(Chunk chunk) {
        if (chunk == null) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean changed = false;
        for (MinionData data : minions.values()) {
            if (!isInChunk(data, chunk) || data.isChunkLoaded()) {
                continue;
            }
            catchUpAfterChunkLoad(data, now);
            data.setChunkLoaded(true);
            changed = true;
        }
        if (changed) {
            save();
        }
    }

    /** Records an unload transition without advancing lastTickMillis. */
    public void handleChunkUnload(Chunk chunk) {
        if (chunk == null) {
            return;
        }
        for (MinionData data : minions.values()) {
            if (isInChunk(data, chunk)) {
                data.setChunkLoaded(false);
            }
        }
    }

    /**
     * Checks chunk state without obtaining a Chunk object, because getChunk()
     * may load an otherwise unloaded chunk as a side effect.
     */
    private boolean isChunkLoaded(Location location) {
        if (location == null || location.getWorld() == null) {
            return false;
        }
        return location.getWorld().isChunkLoaded(
                location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    private boolean isInChunk(MinionData data, Chunk chunk) {
        Location loc = data == null ? null : data.getLocation();
        return loc != null && loc.getWorld() != null
                && loc.getWorld().getUID().equals(chunk.getWorld().getUID())
                && (loc.getBlockX() >> 4) == chunk.getX()
                && (loc.getBlockZ() >> 4) == chunk.getZ();
    }

    private void catchUpAfterChunkLoad(MinionData data, long now) {
        long elapsed = Math.max(0L, now - data.getLastTickMillis());
        int maxOfflineHours = plugin.getConfig().getInt("gameplay.max-offline-hours", 48);
        int offlineProduced = MinionMath.computeOfflineItems(
                elapsed, data.getEffectiveActionSeconds(), maxOfflineHours);

        if (offlineProduced > 0) {
            int added = addResource(data, offlineProduced);
            data.setStatusText(added < offlineProduced ? "&cInventory Full!" : "&aWorking!");
            updateHolograms(data);
        }
        // Consume full offline cycles but preserve the unfinished portion of
        // the current two-action production cycle for the next active tick.
        data.setLastTickMillis(now - getOfflineCycleRemainderMillis(
                elapsed, data.getEffectiveActionSeconds(), maxOfflineHours));
    }

    private long getOfflineCycleRemainderMillis(long elapsedMillis, double actionSeconds, int maxOfflineHours) {
        long nonNegativeElapsed = Math.max(0L, elapsedMillis);
        long offlineCapMillis = Math.max(1L, maxOfflineHours) * 3600L * 1000L;
        long creditedElapsed = Math.min(nonNegativeElapsed, offlineCapMillis);
        long fullCycleMillis = Math.max(1L, (long) (actionSeconds * 2000.0));
        return creditedElapsed % fullCycleMillis;
    }

    @SuppressWarnings("deprecation")
    private final java.util.Map<MinionData, Location> lastBroken = new java.util.WeakHashMap<MinionData, Location>();

    private void performAction(MinionData data, ArmorStand stand) {
        Location center = data.getLocation();
        MinionType type = data.getType();
        int baseX = center.getBlockX();
        int baseY = center.getBlockY() - 1;
        int baseZ = center.getBlockZ();
        World world = center.getWorld();

        List<Block> placeTargets = new ArrayList<Block>();
        List<Block> harvestTargets = new ArrayList<Block>();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (type == MinionType.OAK) {
                    // Oak minions only use the designated outer tree spots. Validate
                    // the complete three-block column before planting or harvesting.
                    boolean treeSpot = (dx % 2 == 0 && dz % 2 == 0)
                            && (Math.abs(dx) == 2 || Math.abs(dz) == 2);
                    if (treeSpot) {
                        Block trunk = world.getBlockAt(baseX + dx, baseY + 1, baseZ + dz);
                        Block upperTrunk = world.getBlockAt(baseX + dx, baseY + 2, baseZ + dz);
                        Block canopy = world.getBlockAt(baseX + dx, baseY + 3, baseZ + dz);
                        if (trunk.getType() == Material.LOG
                                && upperTrunk.getType() == Material.LOG
                                && canopy.getType() == Material.LEAVES) {
                            harvestTargets.add(trunk);
                        } else if (trunk.getType() == Material.AIR
                                && upperTrunk.getType() == Material.AIR
                                && canopy.getType() == Material.AIR) {
                            placeTargets.add(trunk);
                        }
                    }
                } else if (type == MinionType.WHEAT) {
                    Block soil = world.getBlockAt(baseX + dx, baseY, baseZ + dz);
                    Block crop = world.getBlockAt(baseX + dx, baseY + 1, baseZ + dz);
                    if (crop.getType() == Material.CROPS) {
                        if (crop.getData() >= 7) {
                            harvestTargets.add(crop);
                        } else {
                            // Young crops (e.g. planted by the player) keep growing.
                            crop.setData((byte) Math.min(7, crop.getData() + 2), false);
                        }
                    } else if ((soil.getType() == Material.SOIL || soil.getType() == Material.DIRT
                            || soil.getType() == Material.GRASS) && crop.getType() == Material.AIR) {
                        placeTargets.add(crop);
                    }
                } else {
                    // Mining minions (Cobblestone, Coal, Iron, Gold, Diamond)
                    Block b = world.getBlockAt(baseX + dx, baseY, baseZ + dz);
                    if (b.getType() == Material.AIR) {
                        placeTargets.add(b);
                    } else if (b.getType() == type.getPlacedBlock()) {
                        harvestTargets.add(b);
                    }
                }
            }
        }

        // First priority: check if storage is full and no hopper can handle overflow
        if (isStorageFull(data) && MinionMath.getHopperSellRatio(data.getHopperItemId()) <= 0.0) {
            data.setStatusText("&cInventory Full!");
            updateHolograms(data);
            return;
        }

        // Alternate nicely: place if there are empty spots, otherwise harvest
        // Fill every empty spot first. Only a full layout gets broken, one block at
        // a time, and that spot is refilled on the next action (also if a player broke it).
        if (!placeTargets.isEmpty()) {
            Block target = placeTargets.get(random.nextInt(placeTargets.size()));
            faceAndSwing(stand, center, target.getLocation());
            if (type == MinionType.OAK) {
                target.setType(Material.LOG, false);
                world.getBlockAt(target.getX(), target.getY() + 1, target.getZ()).setType(Material.LOG, false);
                world.getBlockAt(target.getX(), target.getY() + 2, target.getZ()).setType(Material.LEAVES, false);
                NmsUtil.playSoundSafe(target.getLocation(), "DIG_WOOD", 0.35f, 1.0f);
            } else if (type == MinionType.WHEAT) {
                world.getBlockAt(target.getX(), target.getY() - 1, target.getZ()).setType(Material.SOIL, false);
                target.setTypeIdAndData(Material.CROPS.getId(), (byte) 7, false);
                NmsUtil.playSoundSafe(target.getLocation(), "DIG_GRASS", 0.35f, 1.2f);
            } else {
                target.setType(type.getPlacedBlock(), false);
                NmsUtil.playSoundSafe(target.getLocation(), "DIG_STONE", 0.3f, 0.9f);
            }
            data.setStatusText("&aWorking!");
            updateHolograms(data);
        } else if (!harvestTargets.isEmpty()) {
            // Choose a different block from the one broken last time.
            Location previous = lastBroken.get(data);
            if (harvestTargets.size() > 1 && previous != null) {
                for (int i = harvestTargets.size() - 1; i >= 0; i--) {
                    if (harvestTargets.get(i).getLocation().equals(previous)) harvestTargets.remove(i);
                }
            }
            Block target = harvestTargets.get(random.nextInt(harvestTargets.size()));
            lastBroken.put(data, target.getLocation());
            faceAndSwing(stand, center, target.getLocation());

            // Visual break effect
            world.playEffect(target.getLocation().add(0.5, 0.5, 0.5), Effect.STEP_SOUND, target.getTypeId());

            if (type == MinionType.OAK) {
                // Remove small minion tree trunk & top leaf
                target.setType(Material.AIR, false);
                Block above = world.getBlockAt(target.getX(), target.getY() + 1, target.getZ());
                if (above.getType() == Material.LOG) above.setType(Material.AIR, false);
                Block leaf = world.getBlockAt(target.getX(), target.getY() + 2, target.getZ());
                if (leaf.getType() == Material.LEAVES) leaf.setType(Material.AIR, false);
                NmsUtil.playSoundSafe(target.getLocation(), "DIG_WOOD", 0.45f, 0.9f);
            } else if (type == MinionType.WHEAT) {
                target.setType(Material.AIR, false);
                NmsUtil.playSoundSafe(target.getLocation(), "DIG_GRASS", 0.45f, 1.0f);
            } else {
                target.setType(Material.AIR, false);
                NmsUtil.playSoundSafe(target.getLocation(), "DIG_STONE", 0.4f, 1.0f);
            }

            addResource(data, 1);
            data.setStatusText("&aWorking!");
            updateHolograms(data);
        } else {
            // Even if player didn't build a textbook layout, still show clear helpful status
            // (and allow Oak/Wheat minions to keep working with a gentle fallback)
            if (type == MinionType.OAK || type == MinionType.WHEAT) {
                addResource(data, 1);
                data.setStatusText("&aWorking!");
            } else {
                data.setStatusText("&cBad layout!");
            }
            updateHolograms(data);
        }
    }

    private void faceAndSwing(ArmorStand stand, Location from, Location targetBlock) {
        if (stand == null) {
            return;
        }
        double dx = (targetBlock.getX() + 0.5) - from.getX();
        double dz = (targetBlock.getZ() + 0.5) - from.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        Location rotated = stand.getLocation();
        rotated.setYaw(yaw);
        stand.teleport(rotated);
        stand.setRightArmPose(new EulerAngle(-1.6, 0.0, 0.0));
    }

    public int addResource(MinionData data, int amount) {
        if (amount <= 0) {
            return 0;
        }
        int added = 0;
        MinionType type = data.getType();
        for (int i = 0; i < amount; i++) {
            ItemStack single = new ItemStack(type.getDropMaterial(), 1, (short) type.getDropData());
            boolean inserted = insertIntoStorage(data, single);
            if (!inserted) {
                // A batch can fill storage before all offline production is
                // processed. Compact now and retry before treating it as overflow.
                applyCompactors(data);
                inserted = insertIntoStorage(data, single);
            }
            if (inserted) {
                added++;
                data.incrementTotalResources(1);
            } else {
                double ratio = MinionMath.getHopperSellRatio(data.getHopperItemId());
                if (ratio > 0.0) {
                    data.addStoredCoins(type.getNpcSellPrice() * ratio);
                    data.incrementTotalResources(1);
                    added++;
                } else {
                    break;
                }
            }
        }
        applyCompactors(data);
        return added;
    }

    private boolean insertIntoStorage(MinionData data, ItemStack toInsert) {
        int maxSlots = data.getMaxStorageSlots();
        // Stack into existing matching slot first
        for (ItemStack existing : data.getStorage()) {
            if (existing != null && existing.isSimilar(toInsert) && existing.getAmount() < existing.getMaxStackSize()) {
                int space = existing.getMaxStackSize() - existing.getAmount();
                int move = Math.min(space, toInsert.getAmount());
                existing.setAmount(existing.getAmount() + move);
                toInsert.setAmount(toInsert.getAmount() - move);
                if (toInsert.getAmount() <= 0) {
                    return true;
                }
            }
        }
        if (data.getStorage().size() < maxSlots && toInsert.getAmount() > 0) {
            data.getStorage().add(toInsert.clone());
            return true;
        }
        return false;
    }

    public boolean isStorageFull(MinionData data) {
        if (data.getStorage().size() < data.getMaxStorageSlots()) {
            return false;
        }
        for (ItemStack stack : data.getStorage()) {
            if (stack != null && stack.getAmount() < stack.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }

    private void applyCompactors(MinionData data) {
        String upg = data.getUpgradeItemId();
        if (upg == null) {
            return;
        }
        MinionType type = data.getType();
        if ("compactor".equalsIgnoreCase(upg) && type.getCompactBlock() != null && type.getCompactRatio() > 0) {
            compactItems(data, type.getDropMaterial(), type.getDropData(), type.getCompactRatio(),
                    new ItemStack(type.getCompactBlock(), 1));
        } else if ("super_compactor_3000".equalsIgnoreCase(upg) && type.getEnchantedItemId() != null) {
            ItemStack enchanted = plugin.getItemRegistry().createItem(type.getEnchantedItemId(), 1);
            if (enchanted != null) {
                compactItems(data, type.getDropMaterial(), type.getDropData(), type.getEnchantedRatio(), enchanted);
            }
        }
    }

    private void compactItems(MinionData data, Material rawMat, int rawData, int ratio, ItemStack resultTemplate) {
        int totalRaw = 0;
        for (ItemStack stack : data.getStorage()) {
            if (stack != null && stack.getType() == rawMat && stack.getDurability() == rawData
                    && ItemTagUtil.getSkyblockId(stack) == null) {
                totalRaw += stack.getAmount();
            }
        }
        int craftCount = totalRaw / ratio;
        if (craftCount <= 0) {
            return;
        }
        int toRemove = craftCount * ratio;
        Iterator<ItemStack> it = data.getStorage().iterator();
        while (it.hasNext() && toRemove > 0) {
            ItemStack stack = it.next();
            if (stack != null && stack.getType() == rawMat && stack.getDurability() == rawData
                    && ItemTagUtil.getSkyblockId(stack) == null) {
                if (stack.getAmount() <= toRemove) {
                    toRemove -= stack.getAmount();
                    it.remove();
                } else {
                    stack.setAmount(stack.getAmount() - toRemove);
                    toRemove = 0;
                }
            }
        }
        for (int i = 0; i < craftCount; i++) {
            ItemStack compacted = resultTemplate.clone();
            if (!insertIntoStorage(data, compacted)) {
                // Compaction has already consumed raw resources. Retain the
                // output even when it temporarily exceeds the nominal slot cap.
                // collectAll() and pickup both process the complete storage list.
                data.getStorage().add(compacted);
            }
        }
    }

    public void collectAll(Player player, MinionData data) {
        int itemsCollected = 0;
        Iterator<ItemStack> it = data.getStorage().iterator();
        while (it.hasNext()) {
            ItemStack stack = it.next();
            if (stack == null || stack.getType() == Material.AIR) {
                it.remove();
                continue;
            }
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(stack.clone());
            int collectedNow;
            if (overflow.isEmpty()) {
                collectedNow = stack.getAmount();
                itemsCollected += stack.getAmount();
                it.remove();
            } else {
                ItemStack left = overflow.values().iterator().next();
                collectedNow = stack.getAmount() - left.getAmount();
                itemsCollected += collectedNow;
                stack.setAmount(left.getAmount());
                if (plugin.getProgressionManager() != null && collectedNow > 0) {
                    plugin.getProgressionManager().recordMinionCollect(player, stack, collectedNow);
                }
                break;
            }
            if (plugin.getProgressionManager() != null && collectedNow > 0) {
                plugin.getProgressionManager().recordMinionCollect(player, stack, collectedNow);
            }
        }

        double coins = data.getStoredCoins();
        if (coins > 0.0) {
            IslandData island = plugin.getIslandManager().getIsland(data.getOwner());
            if (island != null) {
                island.addCoins(coins);
                data.setStoredCoins(0.0);
                player.sendMessage(ColorUtil.color("&aCollected &6" + ColorUtil.formatCoins(coins) + " coins &afrom your minion's Hopper!"));
            }
        }

        if (itemsCollected > 0) {
            NmsUtil.playSoundSafe(player, "ITEM_PICKUP", 0.9f, 1.2f);
            data.setStatusText("&aWorking!");
            updateHolograms(data);
        } else if (coins <= 0.0) {
            player.sendMessage(ColorUtil.color("&cNothing to collect right now (or your inventory is full)!"));
            NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
        }
        save();
    }

    public boolean tryUpgrade(Player player, MinionData data) {
        if (data.getTier() >= MinionMath.MAX_TIER) {
            player.sendMessage(ColorUtil.color("&aThis minion is already at max Tier XI!"));
            return false;
        }
        int nextTier = data.getTier() + 1;
        MinionType type = data.getType();
        int needed = type.getUpgradeAmount(nextTier);
        boolean useEnchanted = type.upgradeUsesEnchanted(nextTier);

        int have = countUpgradeMaterial(player, type, useEnchanted);
        if (have < needed) {
            String matName = useEnchanted
                    ? "Enchanted " + type.getDisplayName()
                    : type.getDisplayName();
            player.sendMessage(ColorUtil.color("&cYou need &e" + needed + "x " + matName
                    + " &cto upgrade! (You have " + have + ")"));
            NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
            return false;
        }

        consumeUpgradeMaterial(player, type, useEnchanted, needed);
        data.setTier(nextTier);
        IslandData island = plugin.getIslandManager().getIsland(data.getOwner());
        if (island != null) {
            island.recordCraftedMinion(type.name(), nextTier);
        }
        updateHolograms(data);
        player.sendMessage(ColorUtil.color("&aYou upgraded your &e" + type.getDisplayName()
                + " Minion &ato Tier &6" + RomanNumeral.toRoman(nextTier) + "&a!"));
        NmsUtil.playSoundSafe(player, "LEVEL_UP", 1.0f, 1.2f);
        save();
        return true;
    }

    public int countUpgradeMaterial(Player player, MinionType type, boolean useEnchanted) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (matchesUpgradeMaterial(item, type, useEnchanted)) {
                count += item.getAmount();
            }
        }
        return count;
    }

    private void consumeUpgradeMaterial(Player player, MinionType type, boolean useEnchanted, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (matchesUpgradeMaterial(item, type, useEnchanted)) {
                if (item.getAmount() <= remaining) {
                    remaining -= item.getAmount();
                    contents[i] = null;
                } else {
                    item.setAmount(item.getAmount() - remaining);
                    remaining = 0;
                }
            }
        }
        player.getInventory().setContents(contents);
    }

    private boolean matchesUpgradeMaterial(ItemStack item, MinionType type, boolean useEnchanted) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        if (useEnchanted) {
            return type.getEnchantedItemId().equals(ItemTagUtil.getSkyblockId(item));
        }
        return item.getType() == type.getDropMaterial()
                && item.getDurability() == type.getDropData()
                && ItemTagUtil.getSkyblockId(item) == null;
    }

    public void pickUpMinion(Player player, MinionData data) {
        // Give stored items & coins first. collectAll retains anything that cannot fit.
        collectAll(player, data);
        if (!data.getStorage().isEmpty()) {
            player.sendMessage(ColorUtil.color(
                    "&cYour inventory is full! The minion still contains items. "
                            + "Make room and click Pickup Minion again."));
            return;
        }

        // Return installed fuel / upgrade / hopper
        giveBackIfPresent(player, data.getFuelItemId());
        giveBackIfPresent(player, data.getUpgradeItemId());
        giveBackIfPresent(player, data.getHopperItemId());

        // Give back the Minion item preserving its tier
        ItemStack minionItem = createMinionItem(data.getType(), data.getTier());
        giveOrDrop(player, minionItem);

        removeMinion(data);
        player.sendMessage(ColorUtil.color("&aYou picked up your &e" + data.getType().getDisplayName()
                + " Minion " + RomanNumeral.toRoman(data.getTier()) + "&a!"));
        NmsUtil.playSoundSafe(player, "ITEM_PICKUP", 1.0f, 0.9f);
    }

    private void giveBackIfPresent(Player player, String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return;
        }
        ItemStack item = "coal".equals(itemId)
                ? new ItemStack(Material.COAL, 1)
                : plugin.getItemRegistry().createItem(itemId, 1);
        if (item == null) {
            return;
        }
        giveOrDrop(player, item);
    }

    private void giveOrDrop(Player player, ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return;
        }
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
        for (ItemStack leftover : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    private Material getToolForTier(MinionType type, int tier) {
        if (type == MinionType.OAK) {
            if (tier >= 9) return Material.DIAMOND_AXE;
            if (tier >= 6) return Material.IRON_AXE;
            if (tier >= 3) return Material.STONE_AXE;
            return Material.WOOD_AXE;
        }
        if (type == MinionType.WHEAT) {
            if (tier >= 9) return Material.DIAMOND_HOE;
            if (tier >= 6) return Material.IRON_HOE;
            if (tier >= 3) return Material.STONE_HOE;
            return Material.WOOD_HOE;
        }
        if (tier >= 9) return Material.DIAMOND_PICKAXE;
        if (tier >= 6) return Material.IRON_PICKAXE;
        if (tier >= 3) return Material.STONE_PICKAXE;
        return type.getToolMaterial();
    }

    public static String formatActionTime(double seconds) {
        if (Math.abs(seconds - Math.rint(seconds)) < 0.05) {
            return String.valueOf((int) Math.rint(seconds));
        }
        return String.format(java.util.Locale.US, "%.1f", seconds);
    }

    public void load() {
        despawnAll();
        minions.clear();
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration cfg = SafeYaml.load(dataFile);
        ConfigurationSection section = cfg.getConfigurationSection("minions");
        if (section == null) {
            return;
        }
        int maxOfflineHours = plugin.getConfig().getInt("gameplay.max-offline-hours", 48);
        long now = System.currentTimeMillis();

        for (String key : section.getKeys(false)) {
            try {
                ConfigurationSection sec = section.getConfigurationSection(key);
                if (sec == null) continue;
                UUID id = UUID.fromString(key);
                UUID owner = UUID.fromString(sec.getString("owner"));
                MinionType type = MinionType.fromString(sec.getString("type"));
                if (type == null) continue;
                int tier = sec.getInt("tier", 1);
                String worldName = sec.getString("world", "soloskyblock_islands");
                World world = Bukkit.getWorld(worldName);
                if (world == null) continue;
                double x = sec.getDouble("x");
                double y = sec.getDouble("y");
                double z = sec.getDouble("z");

                MinionData data = new MinionData(id, owner, type, tier, new Location(world, x, y, z));
                data.setFuelItemId(sec.getString("fuel", null));
                data.setUpgradeItemId(sec.getString("upgrade", null));
                data.setHopperItemId(sec.getString("hopper", null));
                data.setStoredCoins(sec.getDouble("stored-coins", 0.0));
                data.setTotalResources(sec.getLong("total-resources", 0L));
                data.setLastTickMillis(sec.getLong("last-tick", now));

                List<?> items = sec.getList("storage");
                if (items != null) {
                    for (Object obj : items) {
                        if (obj instanceof ItemStack) {
                            data.getStorage().add((ItemStack) obj);
                        }
                    }
                }

                // Offline progress calculation!
                long elapsed = now - data.getLastTickMillis();
                int offlineProduced = MinionMath.computeOfflineItems(elapsed, data.getEffectiveActionSeconds(), maxOfflineHours);
                if (offlineProduced > 0) {
                    addResource(data, offlineProduced);
                }
                data.setLastTickMillis(now - getOfflineCycleRemainderMillis(
                        elapsed, data.getEffectiveActionSeconds(), maxOfflineHours));
                data.setChunkLoaded(isChunkLoaded(data.getLocation()));

                minions.put(id, data);
            } catch (Exception ex) {
                plugin.getLogger().warning("Failed to load minion " + key + ": " + ex.getMessage());
            }
        }
        spawnAllLoaded();
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (MinionData data : minions.values()) {
            String path = "minions." + data.getId().toString();
            Location loc = data.getLocation();
            cfg.set(path + ".owner", data.getOwner().toString());
            cfg.set(path + ".type", data.getType().name());
            cfg.set(path + ".tier", data.getTier());
            cfg.set(path + ".world", loc.getWorld() == null ? "soloskyblock_islands" : loc.getWorld().getName());
            cfg.set(path + ".x", loc.getX());
            cfg.set(path + ".y", loc.getY());
            cfg.set(path + ".z", loc.getZ());
            cfg.set(path + ".fuel", data.getFuelItemId());
            cfg.set(path + ".upgrade", data.getUpgradeItemId());
            cfg.set(path + ".hopper", data.getHopperItemId());
            cfg.set(path + ".stored-coins", data.getStoredCoins());
            cfg.set(path + ".total-resources", data.getTotalResources());
            cfg.set(path + ".last-tick", data.getLastTickMillis());
            cfg.set(path + ".storage", new ArrayList<ItemStack>(data.getStorage()));
        }
        try {
            File parent = dataFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            SafeYaml.save(cfg, dataFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save minions.yml: " + ex.getMessage());
        }
    }
}
