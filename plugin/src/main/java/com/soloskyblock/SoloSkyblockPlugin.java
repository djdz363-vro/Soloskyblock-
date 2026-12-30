package com.soloskyblock;

import com.soloskyblock.command.AdminCommand;
import com.soloskyblock.command.IslandCommand;
import com.soloskyblock.command.SkyblockCommand;
import com.soloskyblock.command.TabCompleters;
import com.soloskyblock.gui.MenuListener;
import com.soloskyblock.island.IslandListener;
import com.soloskyblock.island.IslandManager;
import com.soloskyblock.island.VoidChunkGenerator;
import com.soloskyblock.item.ItemAbilityListener;
import com.soloskyblock.item.RecipeManager;
import com.soloskyblock.item.SkyblockItemRegistry;
import com.soloskyblock.minion.MinionListener;
import com.soloskyblock.economy.BankMath;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.minion.MinionManager;
import com.soloskyblock.player.PlayerListener;
import com.soloskyblock.player.PlayerManager;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Main entry point for SoloSkyblock — a Hypixel Skyblock-inspired Private Islands plugin
 * targeting Spigot / PaperSpigot / PandaSpigot 1.8.8 / 1.8.9 servers (Java 8+ bytecode).
 */
public class SoloSkyblockPlugin extends JavaPlugin {

    private static SoloSkyblockPlugin instance;

    private SkyblockItemRegistry itemRegistry;
    private IslandManager islandManager;
    private MinionManager minionManager;
    private RecipeManager recipeManager;
    private PlayerManager playerManager;
    private IslandListener islandListener;
    private BukkitTask autoSaveTask;
    private BukkitTask jerryProtectionTask;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        getLogger().info("Enabling SoloSkyblock v" + getDescription().getVersion()
                + " (NMS: " + (NmsUtil.getNmsVersion().isEmpty() ? "pure-bukkit" : NmsUtil.getNmsVersion()) + ")");

        // Initialize managers in dependency order
        this.itemRegistry = new SkyblockItemRegistry();
        this.islandManager = new IslandManager(this);
        this.minionManager = new MinionManager(this);
        this.playerManager = new PlayerManager(this);

        // Create/load dedicated void world
        this.islandManager.initWorld();

        // Load persisted islands and working minions (with offline catch-up)
        this.islandManager.load();
        this.minionManager.load();

        // Register custom stacked crafting recipes after item & minion managers are ready
        this.recipeManager = new RecipeManager(this);

        // Register listeners
        PluginManager pm = Bukkit.getPluginManager();
        this.islandListener = new IslandListener(this);
        pm.registerEvents(this.islandListener, this);
        pm.registerEvents(new MinionListener(this), this);
        pm.registerEvents(new ItemAbilityListener(this), this);
        pm.registerEvents(this.recipeManager, this);
        pm.registerEvents(new PlayerListener(this), this);
        pm.registerEvents(new MenuListener(this), this);

        // Register commands & tab completers
        TabCompleters completer = new TabCompleters(this);
        IslandCommand islandCmd = new IslandCommand(this);
        SkyblockCommand sbCmd = new SkyblockCommand(this);
        AdminCommand adminCmd = new AdminCommand(this);

        registerCommand("island", islandCmd, completer);
        registerCommand("sbmenu", sbCmd, null);
        registerCommand("craft", sbCmd, null);
        registerCommand("shop", sbCmd, null);
        registerCommand("reforge", sbCmd, null);
        registerCommand("sbitem", adminCmd, completer);
        registerCommand("minion", adminCmd, completer);
        registerCommand("coins", adminCmd, completer);

        // Start repeating tasks
        this.minionManager.startTask();
        this.playerManager.startTask();
        this.jerryProtectionTask = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            @Override
            public void run() {
                islandManager.recoverJerriesFromVoid();
            }
        }, 1L, 5L);

        long saveMinutes = Math.max(1L, getConfig().getLong("gameplay.auto-save-minutes", 5L));
        long saveTicks = saveMinutes * 60L * 20L;
        this.autoSaveTask = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            @Override
            public void run() {
                islandManager.save();
                minionManager.save();
            }
        }, saveTicks, saveTicks);

        getLogger().info("SoloSkyblock ready! Loaded " + islandManager.getAllIslands().size()
                + " islands, " + minionManager.getAllMinions().size()
                + " minions, and " + itemRegistry.getAllDefinitions().size() + " custom items.");
    }

    @Override
    public void onDisable() {
        if (autoSaveTask != null) {
            autoSaveTask.cancel();
            autoSaveTask = null;
        }
        if (jerryProtectionTask != null) {
            jerryProtectionTask.cancel();
            jerryProtectionTask = null;
        }
        if (playerManager != null) {
            playerManager.stopTask();
        }
        if (minionManager != null) {
            minionManager.stopTask();
            minionManager.save();
            minionManager.despawnAll();
        }
        if (islandManager != null) {
            islandManager.save();
        }
        getLogger().info("SoloSkyblock disabled cleanly.");
    }

    @Override
    public ChunkGenerator getDefaultWorldGenerator(String worldName, String id) {
        return new VoidChunkGenerator();
    }

    private void registerCommand(String name, org.bukkit.command.CommandExecutor executor, TabCompleters completer) {
        if (getCommand(name) != null) {
            getCommand(name).setExecutor(executor);
            if (completer != null) {
                getCommand(name).setTabCompleter(completer);
            }
        }
    }

    public static SoloSkyblockPlugin getInstance() {
        return instance;
    }

    public SkyblockItemRegistry getItemRegistry() {
        return itemRegistry;
    }

    public IslandManager getIslandManager() {
        return islandManager;
    }

    public MinionManager getMinionManager() {
        return minionManager;
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public IslandListener getIslandListener() {
        return islandListener;
    }

    /**
     * Pays out any bank interest accrued since the island's last payout
     * (online or offline, capped by config) and stamps the payout time.
     * Safe to call on every bank interaction: with no whole period elapsed
     * it changes nothing. Returns the interest paid (0 when none was due).
     */
    public double applyPendingBankInterest(Player player, IslandData island) {
        if (island == null) {
            return 0.0;
        }
        long periodMillis = Math.max(1L, getConfig().getLong("gameplay.bank-interest-period-minutes", 20L)) * 60L * 1000L;
        double ratePercent = getConfig().getDouble("gameplay.bank-interest-percent", 1.0);
        double capCoins = getConfig().getDouble("gameplay.bank-interest-max-coins", 25000.0);
        int maxHours = getConfig().getInt("gameplay.bank-max-interest-hours", 48);
        long now = System.currentTimeMillis();
        long last = island.getBankLastInterestMillis();
        if (last <= 0) {
            island.setBankLastInterestMillis(now);
            return 0.0;
        }
        double interest = BankMath.pendingInterest(island.getBankCoins(), last, now,
                periodMillis, ratePercent, capCoins, maxHours);
        island.setBankLastInterestMillis(BankMath.advanceInterestTimestamp(last, now, periodMillis, maxHours));
        if (interest > 0) {
            island.setBankCoins(island.getBankCoins() + interest);
            if (islandManager != null) {
                islandManager.save();
            }
            if (player != null) {
                player.sendMessage(ColorUtil.color("&aBank interest: &6+"
                        + ColorUtil.formatCoins(interest) + " coins&a!"));
                NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.4f);
            }
        }
        return interest;
    }
}
