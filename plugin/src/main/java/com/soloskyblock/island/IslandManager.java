package com.soloskyblock.island;

import org.bukkit.Material;
import com.soloskyblock.util.SafeYaml;

import java.util.ArrayList;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.minion.MinionType;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Manages the dedicated void world, island lifecycle, persistence, boundaries, and Jerry NPCs.
 */
public class IslandManager {

    public static final String JERRY_TAG = "§aJerry";
    public static final String PORTAL_HOLO_TITLE = ColorUtil.color("&b&lHUB PORTAL");
    public static final String PORTAL_HOLO_SUB = ColorUtil.color("&eIsland Warp & Menu");

    private final SoloSkyblockPlugin plugin;
    private final File dataFile;
    private World islandWorld;

    private final Map<UUID, IslandData> islands = new HashMap<UUID, IslandData>();
    private final Set<UUID> jerryUuids = new HashSet<UUID>();
    private int nextGridIndex = 0;

    private final int baseY;
    private final int gridSpacing;
    private final int islandRadius;
    private final int voidY;

    public IslandManager(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data/islands.yml");
        this.baseY = plugin.getConfig().getInt("world.island-y", 100);
        this.gridSpacing = plugin.getConfig().getInt("world.grid-spacing", 1024);
        this.islandRadius = plugin.getConfig().getInt("world.island-radius", 80);
        this.voidY = plugin.getConfig().getInt("world.void-y", 0);
    }

    public void initWorld() {
        String worldName = plugin.getConfig().getString("world.name", "soloskyblock_islands");
        World existing = Bukkit.getWorld(worldName);
        if (existing != null) {
            this.islandWorld = existing;
        } else {
            WorldCreator creator = new WorldCreator(worldName);
            creator.generator(new VoidChunkGenerator());
            creator.generateStructures(false);
            this.islandWorld = creator.createWorld();
        }
        if (this.islandWorld != null) {
            this.islandWorld.setSpawnLocation(0, baseY + 1, 0);
            this.islandWorld.setKeepSpawnInMemory(false);
            this.islandWorld.setGameRuleValue("keepInventory", "true");
            this.islandWorld.setGameRuleValue("doFireTick", "false");
            this.islandWorld.setGameRuleValue("mobGriefing", "false");
            this.islandWorld.setStorm(false);
            this.islandWorld.setThundering(false);
        }
    }

    public World getIslandWorld() {
        return islandWorld;
    }

    public int getBaseY() {
        return baseY;
    }

    public int getGridSpacing() {
        return gridSpacing;
    }

    public int getIslandRadius() {
        return islandRadius;
    }

    public int getVoidY() {
        return voidY;
    }

    public IslandData getIsland(UUID owner) {
        return islands.get(owner);
    }

    public Collection<IslandData> getAllIslands() {
        return Collections.unmodifiableCollection(islands.values());
    }

    public IslandData getIslandAt(Location location) {
        if (location == null || islandWorld == null || !islandWorld.equals(location.getWorld())) {
            return null;
        }
        int bx = location.getBlockX();
        int bz = location.getBlockZ();
        for (IslandData data : islands.values()) {
            if (IslandGrid.isWithinBounds(bx, bz, data.getCenterX(), data.getCenterZ(), islandRadius)) {
                return data;
            }
        }
        return null;
    }

    /**
     * Verifies that an island spawn has clear player space and a solid support
     * block no more than two blocks below the player's feet.
     */
    public boolean isSafeSpawnLocation(Location location) {
        if (location == null || location.getWorld() == null
                || islandWorld == null || !islandWorld.equals(location.getWorld())
                || getIslandAt(location) == null) {
            return false;
        }

        Material feet = location.getBlock().getType();
        Material head = location.getBlock().getRelative(0, 1, 0).getType();
        if (isSpawnHazard(feet) || isSpawnHazard(head) || head.isSolid()) {
            return false;
        }

        // A solid block at the feet coordinate (for example, a slab surface)
        // can itself provide support. Non-solid decorations such as flowers,
        // torches and carpets do not invalidate the spawn; check below them.
        if (feet.isSolid()) {
            return true;
        }

        for (int depth = 1; depth <= 2; depth++) {
            Material support = location.getWorld().getBlockAt(
                    location.getBlockX(), location.getBlockY() - depth, location.getBlockZ()).getType();
            if (support.isSolid() && !isSpawnHazard(support)) {
                return true;
            }
        }
        return false;
    }

    private boolean isSpawnHazard(Material material) {
        return material == Material.FIRE
                || material == Material.LAVA
                || material == Material.STATIONARY_LAVA;
    }

    public IslandData getOrCreateIsland(Player player) {
        IslandData existing = islands.get(player.getUniqueId());
        if (existing != null) {
            existing.setOwnerName(player.getName());
            ensureEntities(existing);
            return existing;
        }
        return createIsland(player);
    }

    public IslandData createIsland(Player player) {
        int index = nextGridIndex++;
        int[] center = IslandGrid.indexToCenter(index, gridSpacing);
        IslandData data = new IslandData(player.getUniqueId(), player.getName(), index, center[0], center[1], baseY);

        String defaultBiome = plugin.getConfig().getString("gameplay.default-biome", "PLAINS");
        try {
            data.setBiome(Biome.valueOf(defaultBiome.toUpperCase()));
        } catch (IllegalArgumentException ignored) {
            data.setBiome(Biome.PLAINS);
        }
        data.setCoins(plugin.getConfig().getDouble("gameplay.starting-coins", 0.0));
        data.recordCraftedMinion(MinionType.COBBLESTONE.name(), 1);

        islands.put(player.getUniqueId(), data);

        // Pre-load chunks covering both starter island and portal island
        preloadIslandChunks(data);
        IslandBuilder.buildStarterIsland(plugin, islandWorld, data);

        // Spawn Jerry NPC and Portal Hologram
        spawnJerry(data);
        spawnPortalHologram(data);

        // Place the starter working Cobblestone Minion (Tier I)
        if (plugin.getMinionManager() != null) {
            Location minionLoc = IslandBuilder.getStarterMinionLocation(data, islandWorld);
            plugin.getMinionManager().spawnNewMinion(player.getUniqueId(), MinionType.COBBLESTONE, 1, minionLoc);
        }

        save();
        return data;
    }

    public void resetIsland(Player player) {
        IslandData data = islands.get(player.getUniqueId());
        if (data == null) {
            createIsland(player);
            teleportHome(player);
            return;
        }

        // Close inventories/GUIs on the old island and remember visitors so
        // they can be returned to their own islands before the owner relocates.
        List<Player> visitors = new ArrayList<Player>();
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            IslandData viewerIsland = getIslandAt(viewer.getLocation());
            if (viewerIsland != null && viewerIsland.getOwner().equals(data.getOwner())) {
                viewer.closeInventory();
                if (!viewer.getUniqueId().equals(player.getUniqueId())) {
                    visitors.add(viewer);
                }
            }
        }

        // Remove tracked island entities while the IslandData still points to
        // the old location. Load the starter chunks so the portal holograms
        // can be found and removed as well.
        if (plugin.getMinionManager() != null) {
            plugin.getMinionManager().removeAllMinionsForOwner(player.getUniqueId());
        }
        preloadIslandChunks(data);
        removeJerry(data);
        removePortalHolograms(data);

        // Visitors must leave the old bounds before the IslandData is moved.
        for (Player visitor : visitors) {
            teleportHome(visitor);
        }

        // Allocate a never-before-used grid position. The old blocks and
        // non-managed entities remain behind; once relocated, that area no
        // longer maps to an owned island and normal protection denies access.
        int newIndex = nextGridIndex++;
        int[] newCenter = IslandGrid.indexToCenter(newIndex, gridSpacing);
        data.relocate(newIndex, newCenter[0], newCenter[1]);

        // The builder resets the default spawn and Jerry offsets relative to
        // the new center, then creates the clean starter island at that spot.
        preloadIslandChunks(data);
        IslandBuilder.buildStarterIsland(plugin, islandWorld, data);

        spawnJerry(data);
        spawnPortalHologram(data);
        if (plugin.getMinionManager() != null) {
            Location minionLoc = IslandBuilder.getStarterMinionLocation(data, islandWorld);
            plugin.getMinionManager().spawnNewMinion(player.getUniqueId(), MinionType.COBBLESTONE, 1, minionLoc);
        }

        data.setTimeMode("CYCLE");
        save();
        teleportHome(player);
        player.sendMessage(ColorUtil.color("&aYour Private Island has been reset!"));
        NmsUtil.playSoundSafe(player, "LEVEL_UP", 1.0f, 1.0f);
    }

    public void teleportHome(Player player) {
        IslandData data = getOrCreateIsland(player);
        if (islandWorld == null) {
            return;
        }
        preloadIslandChunks(data);
        Location spawn = data.getSpawnLocation(islandWorld);
        player.setFallDistance(0.0f);
        player.teleport(spawn);
        applyTimeSetting(player, data);
        ensureEntities(data);
        NmsUtil.sendTitle(player, ColorUtil.color("&a&lPRIVATE ISLAND"), ColorUtil.color("&7" + data.getOwnerDisplayName() + "'s Island"), 10, 40, 15);
    }

    public void applyTimeSetting(Player player, IslandData data) {
        if (player == null || data == null) {
            return;
        }
        String mode = data.getTimeMode();
        if ("DAY".equalsIgnoreCase(mode)) {
            player.setPlayerTime(6000L, false);
        } else if ("NIGHT".equalsIgnoreCase(mode)) {
            player.setPlayerTime(18000L, false);
        } else {
            player.resetPlayerTime();
        }
    }

    public void setIslandBiome(IslandData data, Biome biome) {
        if (data == null || biome == null || islandWorld == null) {
            return;
        }
        data.setBiome(biome);
        int cx = data.getCenterX();
        int cz = data.getCenterZ();
        int r = Math.min(islandRadius, 80);
        for (int x = cx - r; x <= cx + r; x += 2) {
            for (int z = cz - r; z <= cz + r; z += 2) {
                islandWorld.setBiome(x, z, biome);
                islandWorld.setBiome(x + 1, z, biome);
                islandWorld.setBiome(x, z + 1, biome);
                islandWorld.setBiome(x + 1, z + 1, biome);
            }
        }
        // Refresh visible chunks so player sees updated foliage color
        int minChunkX = (cx - 16) >> 4;
        int maxChunkX = (cx + 16) >> 4;
        int minChunkZ = (cz - 16) >> 4;
        int maxChunkZ = (cz + 48) >> 4;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                islandWorld.refreshChunk(chunkX, chunkZ);
            }
        }
        save();
    }

    public void spawnJerry(IslandData data) {
        if (islandWorld == null || data == null) {
            return;
        }
        removeJerry(data);
        Location loc = data.getJerryLocation(islandWorld);
        Chunk chunk = loc.getChunk();
        if (!chunk.isLoaded()) {
            chunk.load();
        }
        Villager jerry = (Villager) islandWorld.spawnEntity(loc, EntityType.VILLAGER);
        jerry.setProfession(Villager.Profession.FARMER);
        jerry.setAdult();
        jerry.setCustomName(JERRY_TAG);
        jerry.setCustomNameVisible(true);
        jerry.setRemoveWhenFarAway(false);
        jerry.setCanPickupItems(false);
        com.soloskyblock.util.NoAi.freeze(jerry);
        jerry.setVelocity(new org.bukkit.util.Vector(0.0, 0.0, 0.0));
        jerry.setFallDistance(0.0f);
        data.setJerryUuid(jerry.getUniqueId());
        jerryUuids.add(jerry.getUniqueId());
    }

    private boolean isMoveJerryClone(Entity entity) {
        if (!(entity instanceof Villager) || entity.getCustomName() == null) {
            return false;
        }
        String plainName = ChatColor.stripColor(entity.getCustomName());
        return plainName != null && "Move Jerry".equalsIgnoreCase(plainName);
    }

    private Villager findJerryForIsland(IslandData data) {
        if (data == null || islandWorld == null) {
            return null;
        }
        UUID trackedId = data.getJerryUuid();
        for (Entity entity : islandWorld.getEntities()) {
            if (entity instanceof Villager && trackedId != null
                    && trackedId.equals(entity.getUniqueId())) {
                return (Villager) entity;
            }
        }
        for (Entity entity : islandWorld.getEntities()) {
            boolean inIsland = IslandGrid.isWithinBounds(entity.getLocation().getBlockX(),
                    entity.getLocation().getBlockZ(), data.getCenterX(), data.getCenterZ(), islandRadius);
            if (inIsland && entity instanceof Villager
                    && (JERRY_TAG.equals(entity.getCustomName())
                            || jerryUuids.contains(entity.getUniqueId()))) {
                return (Villager) entity;
            }
        }
        return null;
    }

    private void removeDuplicateJerries(IslandData data, Villager keep) {
        if (data == null || islandWorld == null) {
            return;
        }
        for (Entity entity : new ArrayList<Entity>(islandWorld.getEntities())) {
            if (entity.getUniqueId().equals(keep.getUniqueId())) {
                continue;
            }
            boolean inIsland = IslandGrid.isWithinBounds(entity.getLocation().getBlockX(),
                    entity.getLocation().getBlockZ(), data.getCenterX(), data.getCenterZ(), islandRadius);
            if (inIsland && entity instanceof Villager
                    && (JERRY_TAG.equals(entity.getCustomName())
                            || jerryUuids.contains(entity.getUniqueId()) || isMoveJerryClone(entity))) {
                jerryUuids.remove(entity.getUniqueId());
                entity.remove();
            }
        }
    }

    /** Relocates the tracked Jerry instead of creating a second villager. */
    public boolean moveJerry(IslandData data, Location loc) {
        if (data == null || loc == null || islandWorld == null || loc.getWorld() == null
                || !islandWorld.equals(loc.getWorld())
                || !IslandGrid.isWithinBounds(loc.getBlockX(), loc.getBlockZ(),
                        data.getCenterX(), data.getCenterZ(), islandRadius)) {
            return false;
        }
        // Load the previous saved location first so the tracked entity can be found
        // even when the player has not kept that island chunk loaded.
        Location previousLocation = data.getJerryLocation(islandWorld);
        if (!previousLocation.getChunk().isLoaded()) {
            previousLocation.getChunk().load();
        }
        Villager jerry = findJerryForIsland(data);
        data.setJerryOffsetX(loc.getX() - data.getCenterX());
        data.setJerryOffsetY(loc.getY() - data.getBaseY());
        data.setJerryOffsetZ(loc.getZ() - data.getCenterZ());
        Location destination = data.getJerryLocation(islandWorld);
        if (!destination.getChunk().isLoaded()) {
            destination.getChunk().load();
        }
        if (jerry == null) {
            spawnJerry(data);
        } else {
            jerry.teleport(destination);
            jerry.setProfession(Villager.Profession.FARMER);
            jerry.setAdult();
            jerry.setCustomName(JERRY_TAG);
            jerry.setCustomNameVisible(true);
            jerry.setRemoveWhenFarAway(false);
            jerry.setCanPickupItems(false);
            jerry.setVelocity(new org.bukkit.util.Vector(0.0, 0.0, 0.0));
            jerry.setFallDistance(0.0f);
            data.setJerryUuid(jerry.getUniqueId());
            jerryUuids.add(jerry.getUniqueId());
            removeDuplicateJerries(data, jerry);
        }
        save();
        return true;
    }

    public void removeJerry(IslandData data) {
        if (data == null) {
            return;
        }
        UUID oldId = data.getJerryUuid();
        if (islandWorld != null) {
            Location savedJerryLocation = data.getJerryLocation(islandWorld);
            if (!savedJerryLocation.getChunk().isLoaded()) {
                savedJerryLocation.getChunk().load();
            }
            for (Entity entity : new ArrayList<Entity>(islandWorld.getEntities())) {
                boolean tracked = oldId != null && oldId.equals(entity.getUniqueId());
                boolean inIsland = IslandGrid.isWithinBounds(entity.getLocation().getBlockX(),
                        entity.getLocation().getBlockZ(), data.getCenterX(), data.getCenterZ(), islandRadius);
                boolean namedJerry = inIsland && entity instanceof Villager
                        && (JERRY_TAG.equals(entity.getCustomName())
                                || jerryUuids.contains(entity.getUniqueId()) || isMoveJerryClone(entity));
                if (tracked || namedJerry) {
                    jerryUuids.remove(entity.getUniqueId());
                    entity.remove();
                }
            }
        }
        if (oldId != null) {
            jerryUuids.remove(oldId);
        }
        data.setJerryUuid(null);
    }

    /**
     * Keeps Jerry safe from environmental damage and returns him to his saved
     * position if he falls below the island world's void threshold.
     * Called periodically by the plugin's main-thread safety task.
     */
    public void recoverJerriesFromVoid() {
        if (islandWorld == null) return;
        for (Entity entity : islandWorld.getEntities()) {
            if (!isJerry(entity)) continue;
            IslandData ownerIsland = null;
            UUID entityId = entity.getUniqueId();
            for (IslandData candidate : islands.values()) {
                if (entityId.equals(candidate.getJerryUuid())) {
                    ownerIsland = candidate;
                    break;
                }
            }
            if (ownerIsland == null) ownerIsland = getIslandAt(entity.getLocation());
            if (ownerIsland == null) continue;
            com.soloskyblock.util.NoAi.freeze(entity);
            entity.setFireTicks(0);
            entity.setFallDistance(0.0f);
            Location anchor = ownerIsland.getJerryLocation(islandWorld);
            if (entity.getLocation().distanceSquared(anchor) > 0.0025
                    || entity.getLocation().getY() < voidY) entity.teleport(anchor);
            entity.setVelocity(new org.bukkit.util.Vector(0.0, 0.0, 0.0));
        }
    }

    public boolean isJerry(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (jerryUuids.contains(entity.getUniqueId())) {
            return true;
        }
        return entity instanceof Villager && JERRY_TAG.equals(entity.getCustomName());
    }

    public void spawnPortalHologram(IslandData data) {
        if (islandWorld == null || data == null) {
            return;
        }
        removePortalHolograms(data);
        Location base = data.getPortalCenter(islandWorld).add(0.0, 3.6, 0.0);
        if (!base.getChunk().isLoaded()) {
            base.getChunk().load();
        }
        spawnHoloLine(base.clone().add(0, 0.28, 0), PORTAL_HOLO_TITLE);
        spawnHoloLine(base, PORTAL_HOLO_SUB);
    }

    private void spawnHoloLine(Location loc, String text) {
        ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setSmall(true);
        stand.setMarker(true);
        stand.setBasePlate(false);
        stand.setCustomName(text);
        stand.setCustomNameVisible(true);
        stand.setRemoveWhenFarAway(false);
    }

    public void removePortalHolograms(IslandData data) {
        if (islandWorld == null || data == null) {
            return;
        }
        Location center = data.getPortalCenter(islandWorld);
        if (!center.getChunk().isLoaded()) {
            return;
        }
        for (Entity entity : islandWorld.getNearbyEntities(center, 5.0, 8.0, 5.0)) {
            if (entity instanceof ArmorStand) {
                String name = entity.getCustomName();
                if (PORTAL_HOLO_TITLE.equals(name) || PORTAL_HOLO_SUB.equals(name)) {
                    entity.remove();
                }
            }
        }
    }

    public void ensureEntities(IslandData data) {
        if (islandWorld == null || data == null) {
            return;
        }
        Location jerryLoc = data.getJerryLocation(islandWorld);
        if (!jerryLoc.getChunk().isLoaded()) {
            jerryLoc.getChunk().load();
        }
        Villager jerry = findJerryForIsland(data);
        if (jerry == null) {
            spawnJerry(data);
        } else {
            data.setJerryUuid(jerry.getUniqueId());
            jerryUuids.add(jerry.getUniqueId());
            if (jerry.getLocation().distanceSquared(jerryLoc) > 0.0025) {
                jerry.teleport(jerryLoc);
            }
            jerry.setVelocity(new org.bukkit.util.Vector(0.0, 0.0, 0.0));
            jerry.setFallDistance(0.0f);
            removeDuplicateJerries(data, jerry);
        }

        // Keep portal hologram intact
        Location portal = data.getPortalCenter(islandWorld);
        if (portal.getChunk().isLoaded()) {
            boolean foundHolo = false;
            for (Entity e : islandWorld.getNearbyEntities(portal, 5.0, 8.0, 5.0)) {
                if (e instanceof ArmorStand && PORTAL_HOLO_TITLE.equals(e.getCustomName())) {
                    foundHolo = true;
                    break;
                }
            }
            if (!foundHolo) {
                spawnPortalHologram(data);
            }
        }
    }

    public void preloadIslandChunks(IslandData data) {
        if (islandWorld == null || data == null) {
            return;
        }
        int cx = data.getCenterX() >> 4;
        int cz = data.getCenterZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                Chunk c = islandWorld.getChunkAt(cx + dx, cz + dz);
                if (!c.isLoaded()) {
                    c.load(true);
                }
            }
        }
    }

    public void load() {
        islands.clear();
        jerryUuids.clear();
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration cfg = SafeYaml.load(dataFile);
        this.nextGridIndex = cfg.getInt("next-grid-index", 0);
        ConfigurationSection section = cfg.getConfigurationSection("islands");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            try {
                UUID owner = UUID.fromString(key);
                ConfigurationSection sec = section.getConfigurationSection(key);
                if (sec == null) continue;
                int index = sec.getInt("grid-index", 0);
                int centerX = sec.getInt("center-x", 0);
                int centerZ = sec.getInt("center-z", 0);
                int y = sec.getInt("base-y", baseY);
                String name = sec.getString("owner-name", "Player");

                IslandData data = new IslandData(owner, name, index, centerX, centerZ, y);
                data.setSpawnOffsetX(sec.getDouble("spawn.x", 0.5));
                data.setSpawnOffsetY(sec.getDouble("spawn.y", 1.0));
                data.setSpawnOffsetZ(sec.getDouble("spawn.z", 0.5));
                data.setSpawnYaw((float) sec.getDouble("spawn.yaw", 0.0));
                data.setSpawnPitch((float) sec.getDouble("spawn.pitch", 0.0));
                data.setJerryOffsetX(sec.getDouble("jerry.x", -2.5));
                data.setJerryOffsetY(sec.getDouble("jerry.y", 1.0));
                data.setJerryOffsetZ(sec.getDouble("jerry.z", 2.5));
                data.setPortalOffsetX(sec.getDouble("portal.x", 0.5));
                data.setPortalOffsetY(sec.getDouble("portal.y", 2.5));
                data.setPortalOffsetZ(sec.getDouble("portal.z", 22.5));
                String jerryId = sec.getString("jerry.uuid", null);
                if (jerryId != null && !jerryId.isEmpty()) {
                    UUID jUuid = UUID.fromString(jerryId);
                    data.setJerryUuid(jUuid);
                    jerryUuids.add(jUuid);
                }
                String biomeName = sec.getString("biome", "PLAINS");
                try {
                    data.setBiome(Biome.valueOf(biomeName));
                } catch (IllegalArgumentException ignored) {
                    data.setBiome(Biome.PLAINS);
                }
                data.setCoins(sec.getDouble("coins", 0.0));
                data.setBankCoins(sec.getDouble("bank-coins", 0.0));
                long bankLastInterest = sec.getLong("bank-last-interest", 0L);
                data.setBankLastInterestMillis(bankLastInterest > 0 ? bankLastInterest : System.currentTimeMillis());
                java.util.List<String> savedHistory = sec.getStringList("bank-history");
                for (int h = savedHistory.size() - 1; h >= 0; h--) data.addBankHistoryEntry(savedHistory.get(h));
                data.setTimeMode(sec.getString("settings.time-mode", "CYCLE"));
                data.setMobSpawning(sec.getBoolean("settings.mob-spawning", true));
                data.setPvpEnabled(sec.getBoolean("settings.pvp", false));
                data.setVoidSave(sec.getBoolean("settings.void-save", false));
                data.setAllowVisitors(sec.getBoolean("settings.allow-visitors", false));
                for (String entry : sec.getStringList("crafted-minions")) {
                    data.getCraftedMinions().add(entry);
                }
                islands.put(owner, data);
                if (index >= nextGridIndex) {
                    nextGridIndex = index + 1;
                }
            } catch (Exception ex) {
                plugin.getLogger().warning("Failed to load island entry " + key + ": " + ex.getMessage());
            }
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("next-grid-index", nextGridIndex);
        for (IslandData data : islands.values()) {
            String path = "islands." + data.getOwner().toString();
            cfg.set(path + ".owner-name", data.getOwnerName());
            cfg.set(path + ".grid-index", data.getGridIndex());
            cfg.set(path + ".center-x", data.getCenterX());
            cfg.set(path + ".center-z", data.getCenterZ());
            cfg.set(path + ".base-y", data.getBaseY());
            cfg.set(path + ".spawn.x", data.getSpawnOffsetX());
            cfg.set(path + ".spawn.y", data.getSpawnOffsetY());
            cfg.set(path + ".spawn.z", data.getSpawnOffsetZ());
            cfg.set(path + ".spawn.yaw", data.getSpawnYaw());
            cfg.set(path + ".spawn.pitch", data.getSpawnPitch());
            cfg.set(path + ".jerry.x", data.getJerryOffsetX());
            cfg.set(path + ".jerry.y", data.getJerryOffsetY());
            cfg.set(path + ".jerry.z", data.getJerryOffsetZ());
            cfg.set(path + ".portal.x", data.getPortalOffsetX());
            cfg.set(path + ".portal.y", data.getPortalOffsetY());
            cfg.set(path + ".portal.z", data.getPortalOffsetZ());
            cfg.set(path + ".jerry.uuid", data.getJerryUuid() == null ? "" : data.getJerryUuid().toString());
            cfg.set(path + ".biome", data.getBiome().name());
            cfg.set(path + ".coins", data.getCoins());
            cfg.set(path + ".bank-coins", data.getBankCoins());
            cfg.set(path + ".bank-last-interest", data.getBankLastInterestMillis());
            cfg.set(path + ".bank-history", new java.util.ArrayList<String>(data.getBankHistory()));
            cfg.set(path + ".settings.time-mode", data.getTimeMode());
            cfg.set(path + ".settings.mob-spawning", data.isMobSpawning());
            cfg.set(path + ".settings.pvp", data.isPvpEnabled());
            cfg.set(path + ".settings.void-save", data.isVoidSave());
            cfg.set(path + ".settings.allow-visitors", data.isAllowVisitors());
            cfg.set(path + ".crafted-minions", new java.util.ArrayList<String>(data.getCraftedMinions()));
        }
        try {
            File parent = dataFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            SafeYaml.save(cfg, dataFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save islands.yml: " + ex.getMessage());
        }
    }
}
