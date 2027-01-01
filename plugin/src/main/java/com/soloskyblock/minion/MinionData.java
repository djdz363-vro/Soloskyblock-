package com.soloskyblock.minion;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Runtime and persisted state for a single placed Minion.
 */
public class MinionData {

    private final UUID id;
    private final UUID owner;
    private final MinionType type;
    private int tier;
    private final Location location;

    private final List<ItemStack> storage = new ArrayList<ItemStack>();
    private String fuelItemId;       // e.g. "enchanted_lava_bucket", "enchanted_coal", "coal"
    private String upgradeItemId;    // e.g. "compactor", "super_compactor_3000"
    private String hopperItemId;     // e.g. "budget_hopper"
    private double storedCoins = 0.0;
    private long totalResources = 0L;
    private long lastTickMillis;
    private transient boolean chunkLoaded;
    private String statusText = "§aWorking!";

    // Non-persisted runtime entity handles
    private transient UUID standUuid;
    private transient UUID holoNameUuid;
    private transient UUID holoStatusUuid;
    private transient int tickCounter = 0;

    public MinionData(UUID id, UUID owner, MinionType type, int tier, Location location) {
        this.id = id;
        this.owner = owner;
        this.type = type;
        this.tier = MinionMath.clampTier(tier);
        this.location = location;
        this.lastTickMillis = System.currentTimeMillis();
        this.chunkLoaded = location != null && location.getWorld() != null
                && location.getWorld().isChunkLoaded(
                        location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwner() {
        return owner;
    }

    public MinionType getType() {
        return type;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = MinionMath.clampTier(tier);
    }

    public Location getLocation() {
        return location;
    }

    public List<ItemStack> getStorage() {
        return storage;
    }

    public int getMaxStorageSlots() {
        return MinionMath.getStorageSlots(tier);
    }

    public String getFuelItemId() {
        return fuelItemId;
    }

    public void setFuelItemId(String fuelItemId) {
        this.fuelItemId = (fuelItemId == null || fuelItemId.isEmpty()) ? null : fuelItemId;
    }

    public String getUpgradeItemId() {
        return upgradeItemId;
    }

    public void setUpgradeItemId(String upgradeItemId) {
        this.upgradeItemId = (upgradeItemId == null || upgradeItemId.isEmpty()) ? null : upgradeItemId;
    }

    public String getHopperItemId() {
        return hopperItemId;
    }

    public void setHopperItemId(String hopperItemId) {
        this.hopperItemId = (hopperItemId == null || hopperItemId.isEmpty()) ? null : hopperItemId;
    }

    public double getStoredCoins() {
        return storedCoins;
    }

    public void setStoredCoins(double storedCoins) {
        this.storedCoins = Math.max(0.0, storedCoins);
    }

    public void addStoredCoins(double coins) {
        this.storedCoins = Math.max(0.0, this.storedCoins + coins);
    }

    public long getTotalResources() {
        return totalResources;
    }

    public void setTotalResources(long totalResources) {
        this.totalResources = Math.max(0L, totalResources);
    }

    public void incrementTotalResources(long amount) {
        this.totalResources += amount;
    }

    public long getLastTickMillis() {
        return lastTickMillis;
    }

    public void setLastTickMillis(long lastTickMillis) {
        this.lastTickMillis = lastTickMillis;
    }

    public boolean isChunkLoaded() {
        return chunkLoaded;
    }

    public void setChunkLoaded(boolean chunkLoaded) {
        this.chunkLoaded = chunkLoaded;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public UUID getStandUuid() {
        return standUuid;
    }

    public void setStandUuid(UUID standUuid) {
        this.standUuid = standUuid;
    }

    public UUID getHoloNameUuid() {
        return holoNameUuid;
    }

    public void setHoloNameUuid(UUID holoNameUuid) {
        this.holoNameUuid = holoNameUuid;
    }

    public UUID getHoloStatusUuid() {
        return holoStatusUuid;
    }

    public void setHoloStatusUuid(UUID holoStatusUuid) {
        this.holoStatusUuid = holoStatusUuid;
    }

    public int getTickCounter() {
        return tickCounter;
    }

    public void setTickCounter(int tickCounter) {
        this.tickCounter = tickCounter;
    }

    public double getEffectiveActionSeconds() {
        return MinionMath.getEffectiveActionSeconds(
                type.getBaseActionSeconds(tier),
                MinionMath.getFuelSpeedBonus(fuelItemId)
        );
    }
}
