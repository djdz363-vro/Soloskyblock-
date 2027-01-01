package com.soloskyblock.island;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Persisted data model for a player's Private Island.
 */
public class IslandData {

    private final UUID owner;
    private String ownerName;
    private int gridIndex;
    private int centerX;
    private int centerZ;
    private final int baseY;

    // Spawn coordinates relative to (centerX, baseY, centerZ)
    private double spawnOffsetX = 0.5;
    private double spawnOffsetY = 1.0;
    private double spawnOffsetZ = 0.5;
    private float spawnYaw = 0.0f; // Faces +Z toward the Hub Portal Island
    private float spawnPitch = 0.0f;

    // Jerry NPC position relative to (centerX, baseY, centerZ)
    private double jerryOffsetX = -2.5;
    private double jerryOffsetY = 1.0;
    private double jerryOffsetZ = 2.5;
    private UUID jerryUuid;

    // Portal hologram position relative to (centerX, baseY, centerZ).
    // Defaults preserve the older procedural layout for already-saved islands.
    private double portalOffsetX = 0.5;
    private double portalOffsetY = 2.5;
    private double portalOffsetZ = 22.5;

    private Biome biome = Biome.PLAINS;
    private double coins = 0.0;
    private double bankCoins = 0.0;
    // Epoch millis of the last bank interest payout (0 = not stamped yet)
    private long bankLastInterestMillis = 0L;
    private final List<String> bankHistory = new ArrayList<String>();

    // Island settings
    private String timeMode = "CYCLE"; // CYCLE, DAY, NIGHT
    private boolean mobSpawning = true;
    private boolean pvpEnabled = false;
    private boolean voidSave = false; // If true, void fall never loses purse coins
    private boolean allowVisitors = false;

    // Unique minion tier crafts (e.g. "COBBLESTONE:1", "COBBLESTONE:2") for bonus minion slots
    private final Set<String> craftedMinions = new HashSet<String>();

    public IslandData(UUID owner, String ownerName, int gridIndex, int centerX, int centerZ, int baseY) {
        this.owner = owner;
        this.ownerName = ownerName;
        this.gridIndex = gridIndex;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.baseY = baseY;
    }

    public UUID getOwner() {
        return owner;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    /**
     * Moves this island record to a newly allocated grid position.
     * All other owner progression/settings remain attached to this record.
     */
    public void relocate(int gridIndex, int centerX, int centerZ) {
        this.gridIndex = gridIndex;
        this.centerX = centerX;
        this.centerZ = centerZ;
    }

    public int getGridIndex() {
        return gridIndex;
    }

    public int getCenterX() {
        return centerX;
    }

    public int getCenterZ() {
        return centerZ;
    }

    public int getBaseY() {
        return baseY;
    }

    public double getSpawnOffsetX() {
        return spawnOffsetX;
    }

    public void setSpawnOffsetX(double spawnOffsetX) {
        this.spawnOffsetX = spawnOffsetX;
    }

    public double getSpawnOffsetY() {
        return spawnOffsetY;
    }

    public void setSpawnOffsetY(double spawnOffsetY) {
        this.spawnOffsetY = spawnOffsetY;
    }

    public double getSpawnOffsetZ() {
        return spawnOffsetZ;
    }

    public void setSpawnOffsetZ(double spawnOffsetZ) {
        this.spawnOffsetZ = spawnOffsetZ;
    }

    public float getSpawnYaw() {
        return spawnYaw;
    }

    public void setSpawnYaw(float spawnYaw) {
        this.spawnYaw = spawnYaw;
    }

    public float getSpawnPitch() {
        return spawnPitch;
    }

    public void setSpawnPitch(float spawnPitch) {
        this.spawnPitch = spawnPitch;
    }

    public Location getSpawnLocation(World world) {
        return new Location(world, centerX + spawnOffsetX, baseY + spawnOffsetY, centerZ + spawnOffsetZ, spawnYaw, spawnPitch);
    }

    public Location getJerryLocation(World world) {
        return new Location(world, centerX + jerryOffsetX, baseY + jerryOffsetY, centerZ + jerryOffsetZ, -135.0f, 0.0f);
    }

    public double getJerryOffsetX() {
        return jerryOffsetX;
    }

    public void setJerryOffsetX(double jerryOffsetX) {
        this.jerryOffsetX = jerryOffsetX;
    }

    public double getJerryOffsetY() {
        return jerryOffsetY;
    }

    public void setJerryOffsetY(double jerryOffsetY) {
        this.jerryOffsetY = jerryOffsetY;
    }

    public double getJerryOffsetZ() {
        return jerryOffsetZ;
    }

    public void setJerryOffsetZ(double jerryOffsetZ) {
        this.jerryOffsetZ = jerryOffsetZ;
    }

    public UUID getJerryUuid() {
        return jerryUuid;
    }

    public void setJerryUuid(UUID jerryUuid) {
        this.jerryUuid = jerryUuid;
    }

    public Biome getBiome() {
        return biome;
    }

    public void setBiome(Biome biome) {
        this.biome = biome == null ? Biome.PLAINS : biome;
    }

    public double getCoins() {
        return coins;
    }

    public void setCoins(double coins) {
        this.coins = Math.max(0.0, coins);
    }

    public void addCoins(double amount) {
        this.coins = Math.max(0.0, this.coins + amount);
    }

    public boolean takeCoins(double amount) {
        if (amount < 0 || this.coins < amount) {
            return false;
        }
        this.coins -= amount;
        return true;
    }

    public double getBankCoins() {
        return bankCoins;
    }

    public void setBankCoins(double bankCoins) {
        this.bankCoins = Math.max(0.0, bankCoins);
    }

    public long getBankLastInterestMillis() {
        return bankLastInterestMillis;
    }

    public void setBankLastInterestMillis(long bankLastInterestMillis) {
        this.bankLastInterestMillis = Math.max(0L, bankLastInterestMillis);
    }

    public List<String> getBankHistory() {
        return Collections.unmodifiableList(bankHistory);
    }

    public void addBankHistoryEntry(String entry) {
        if (entry == null || entry.trim().isEmpty()) return;
        bankHistory.add(0, entry);
        while (bankHistory.size() > 8) bankHistory.remove(bankHistory.size() - 1);
    }

    public String getTimeMode() {
        return timeMode;
    }

    public void setTimeMode(String timeMode) {
        this.timeMode = timeMode == null ? "CYCLE" : timeMode;
    }

    public boolean isMobSpawning() {
        return mobSpawning;
    }

    public void setMobSpawning(boolean mobSpawning) {
        this.mobSpawning = mobSpawning;
    }

    public boolean isPvpEnabled() {
        return pvpEnabled;
    }

    public void setPvpEnabled(boolean pvpEnabled) {
        this.pvpEnabled = pvpEnabled;
    }

    public boolean isVoidSave() {
        return voidSave;
    }

    public void setVoidSave(boolean voidSave) {
        this.voidSave = voidSave;
    }

    public boolean isAllowVisitors() {
        return allowVisitors;
    }

    public void setAllowVisitors(boolean allowVisitors) {
        this.allowVisitors = allowVisitors;
    }

    public Set<String> getCraftedMinions() {
        return craftedMinions;
    }

    public void recordCraftedMinion(String typeName, int tier) {
        craftedMinions.add(typeName.toUpperCase() + ":" + tier);
    }

    public boolean isWithinBounds(Location loc, int radius) {
        if (loc == null || loc.getWorld() == null) {
            return false;
        }
        return IslandGrid.isWithinBounds(loc.getBlockX(), loc.getBlockZ(), centerX, centerZ, radius);
    }

    public double getPortalOffsetX() {
        return portalOffsetX;
    }

    public void setPortalOffsetX(double portalOffsetX) {
        this.portalOffsetX = portalOffsetX;
    }

    public double getPortalOffsetY() {
        return portalOffsetY;
    }

    public void setPortalOffsetY(double portalOffsetY) {
        this.portalOffsetY = portalOffsetY;
    }

    public double getPortalOffsetZ() {
        return portalOffsetZ;
    }

    public void setPortalOffsetZ(double portalOffsetZ) {
        this.portalOffsetZ = portalOffsetZ;
    }

    public Location getPortalCenter(World world) {
        return new Location(world, centerX + portalOffsetX, baseY + portalOffsetY,
                centerZ + portalOffsetZ);
    }

    public String getOwnerDisplayName() {
        if (ownerName != null && !ownerName.isEmpty()) {
            return ownerName;
        }
        if (Bukkit.getPlayer(owner) != null) {
            return Bukkit.getPlayer(owner).getName();
        }
        return "Player";
    }
}
