package com.soloskyblock;

import org.bukkit.inventory.Inventory;
import com.soloskyblock.gui.StorageGUI;
import com.soloskyblock.gui.ProgressionHolder;
import com.soloskyblock.command.AdminCommand;
import com.soloskyblock.command.BankCommand;
import com.soloskyblock.command.IslandCommand;
import com.soloskyblock.command.SkyblockCommand;
import com.soloskyblock.command.TabCompleters;
import com.soloskyblock.gui.MenuListener;
import com.soloskyblock.gui.AdminGUI;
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
import com.soloskyblock.progression.ProgressionListener;
import com.soloskyblock.progression.ProgressionManager;
import com.soloskyblock.progression.StorageManager;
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
    private ProgressionManager progressionManager;
    private StorageManager storageManager;
    private IslandListener islandListener;
    private PlayerListener playerListener;
    private BukkitTask autoSaveTask;
    private BukkitTask jerryProtectionTask;
    private boolean dataLoaded;

    private com.soloskyblock.util.SignInput signInput;

    public com.soloskyblock.util.SignInput getSignInput() {
        return signInput;
    }

    @Override
    public void onEnable() {
        signInput = new com.soloskyblock.util.SignInput(this);
        getServer().getPluginManager().registerEvents(signInput, this);
        instance = this;
        saveDefaultConfig();
        migrateBankInterestConfig();

        getLogger().info("Enabling SoloSkyblock v" + getDescription().getVersion()
                + " (NMS: " + (NmsUtil.getNmsVersion().isEmpty() ? "pure-bukkit" : NmsUtil.getNmsVersion()) + ")");

        // Initialize managers and load every persisted data file before enabling gameplay.
        // Strict SafeYaml failures abort startup so damaged files are never overwritten.
        try {
            this.itemRegistry = new SkyblockItemRegistry();
            this.islandManager = new IslandManager(this);
            this.minionManager = new MinionManager(this);
            this.playerManager = new PlayerManager(this);
            this.progressionManager = new ProgressionManager(this);
            this.storageManager = new StorageManager(this);

            // Create/load dedicated void world and persistent island/minion state.
            this.islandManager.initWorld();
            this.islandManager.load();
            this.minionManager.load();

            // All four persistent stores loaded successfully.
            this.dataLoaded = true;
        } catch (RuntimeException ex) {
            this.dataLoaded = false;
            getLogger().log(java.util.logging.Level.SEVERE,
                    "SoloSkyblock could not load persistent data safely. The plugin will be disabled without saving data. "
                            + "Check the error above and restore the affected .bak file if available.", ex);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Register custom stacked crafting recipes after item & minion managers are ready
        this.recipeManager = new RecipeManager(this);

        // Register listeners
        PluginManager pm = Bukkit.getPluginManager();
        this.islandListener = new IslandListener(this);
        pm.registerEvents(this.islandListener, this);
        pm.registerEvents(new MinionListener(this), this);
        pm.registerEvents(new ItemAbilityListener(this), this);
        pm.registerEvents(this.recipeManager, this);
        this.playerListener = new PlayerListener(this);
        pm.registerEvents(this.playerListener, this);
        pm.registerEvents(new ProgressionListener(this), this);
        pm.registerEvents(new MenuListener(this), this);
        pm.registerEvents(new AdminGUI(this), this);

        // Register commands & tab completers
        TabCompleters completer = new TabCompleters(this);
        IslandCommand islandCmd = new IslandCommand(this);
        SkyblockCommand sbCmd = new SkyblockCommand(this);
        AdminCommand adminCmd = new AdminCommand(this);
        BankCommand bankCmd = new BankCommand(this);

        registerCommand("island", islandCmd, completer);
        registerCommand("sbmenu", sbCmd, null);
        registerCommand("craft", sbCmd, null);
        registerCommand("shop", sbCmd, null);
        registerCommand("reforge", sbCmd, null);
        registerCommand("skills", sbCmd, null);
        registerCommand("collection", sbCmd, null);
        registerCommand("recipes", sbCmd, null);
        registerCommand("warp", sbCmd, completer);
        registerCommand("storage", sbCmd, null);
        registerCommand("bags", sbCmd, null);
        registerCommand("pets", sbCmd, null);
        registerCommand("profiles", sbCmd, null);
        registerCommand("viewsettings", sbCmd, null);
        registerCommand("quests", sbCmd, null);
        registerCommand("sbitem", adminCmd, completer);
        registerCommand("minion", adminCmd, completer);
        registerCommand("bank", bankCmd, completer);
        registerCommand("sbcoins", adminCmd, completer);
        registerCommand("sbadmin", adminCmd, null);

        // Start repeating tasks
        this.minionManager.startTask();
        this.playerManager.startTask();
        this.jerryProtectionTask = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            @Override
            public void run() {
                islandManager.recoverJerriesFromVoid();
            }
        }, 20L, 20L);

        long saveMinutes = Math.max(1L, getConfig().getLong("gameplay.auto-save-minutes", 5L));
        long saveTicks = saveMinutes * 60L * 20L;
        this.autoSaveTask = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            @Override
            public void run() {
                islandManager.save();
                minionManager.save();
                progressionManager.save();
                storageManager.save();
            }
        }, saveTicks, saveTicks);

        getLogger().info("SoloSkyblock ready! Loaded " + islandManager.getAllIslands().size()
                + " islands, " + minionManager.getAllMinions().size()
                + " minions, and " + itemRegistry.getAllDefinitions().size() + " custom items.");
    }

    @Override
    public void onDisable() {
        if (signInput != null) signInput.removeAll();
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
        if (playerListener != null) {
            playerListener.removeDamageIndicators();
        }
        if (minionManager != null) {
            minionManager.stopTask();
            if (dataLoaded) {
                minionManager.save();
            }
            minionManager.despawnAll();
        }
        if (dataLoaded) {
            if (islandManager != null) {
                islandManager.save();
            }
            if (progressionManager != null) {
                progressionManager.save();
            }
            if (storageManager != null) {
                // A page is normally persisted by InventoryCloseEvent. Server
                // shutdown may happen while a page remains open, so flush it now.
                for (Player online : Bukkit.getOnlinePlayers()) {
                    Inventory top = online.getOpenInventory().getTopInventory();
                    if (top.getHolder() instanceof ProgressionHolder) {
                        ProgressionHolder holder = (ProgressionHolder) top.getHolder();
                        if (holder.getScreen() == ProgressionHolder.Screen.STORAGE_PAGE) {
                            StorageGUI.saveOpenPage(this, online, holder, top);
                            online.closeInventory();
                        }
                    }
                }
                storageManager.save();
            }
        } else {
            getLogger().severe("Persistent data loading did not complete; skipped all data saves to protect existing files.");
        }
        getLogger().info("SoloSkyblock disabled.");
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

    public ProgressionManager getProgressionManager() {
        return progressionManager;
    }

    public StorageManager getStorageManager() {
        return storageManager;
    }

    public IslandListener getIslandListener() {
        return islandListener;
    }

    /**
     * One-time upgrade of the Personal Bank interest model in an existing
     * server config.yml. Bundled defaults never overwrite a config file the
     * server already has, so without this a jar update would keep paying the
     * old flat 1% every 20 minutes forever. When the {@code starter-v2}
     * marker is absent, replace the old flat-rate keys with the Hypixel
     * Starter model (31-hour season payout: 2% on the first 10,000,000 bank
     * coins, 1% on the next 5,000,000, max 250,000 per payout, no offline
     * cap) and save. Servers already carrying the marker keep whatever
     * values the owner edits afterwards.
     */
    private void migrateBankInterestConfig() {
        if ("starter-v2".equals(getConfig().getString("gameplay.bank-interest-model", ""))) {
            return;
        }
        getLogger().info("Migrating Personal Bank interest to the Hypixel Starter model "
                + "(31h season payout, 2% first 10M + 1% next 5M, max 250,000 per payout). "
                + "Old flat-rate keys in config.yml are replaced once; edit the bank-interest-* "
                + "keys afterwards to retune.");
        getConfig().set("gameplay.bank-interest-model", "starter-v2");
        getConfig().set("gameplay.bank-interest-period-minutes", 1860);
        getConfig().set("gameplay.bank-starter-first-percent", 2.0);
        getConfig().set("gameplay.bank-starter-first-limit-coins", 10000000);
        getConfig().set("gameplay.bank-starter-second-percent", 1.0);
        getConfig().set("gameplay.bank-starter-second-tranche-coins", 5000000);
        getConfig().set("gameplay.bank-interest-max-coins-per-period", 250000);
        getConfig().set("gameplay.bank-max-interest-hours", 0);
        getConfig().set("gameplay.bank-interest-percent", null);
        getConfig().set("gameplay.bank-interest-max-coins", null);
        saveConfig();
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
        long periodMillis = Math.max(1L, getConfig().getLong("gameplay.bank-interest-period-minutes", BankMath.PERIOD_MINUTES)) * 60L * 1000L;
        double firstPercent = getConfig().getDouble("gameplay.bank-starter-first-percent", BankMath.FIRST_TRANCHE_PERCENT);
        double firstLimit = getConfig().getDouble("gameplay.bank-starter-first-limit-coins", BankMath.FIRST_TRANCHE_LIMIT_COINS);
        double secondPercent = getConfig().getDouble("gameplay.bank-starter-second-percent", BankMath.SECOND_TRANCHE_PERCENT);
        double secondTranche = getConfig().getDouble("gameplay.bank-starter-second-tranche-coins", BankMath.SECOND_TRANCHE_COINS);
        double capPerPeriod = getConfig().getDouble("gameplay.bank-interest-max-coins-per-period", BankMath.MAX_INTEREST_PER_PERIOD);
        int maxHours = getConfig().getInt("gameplay.bank-max-interest-hours", 0);
        long now = System.currentTimeMillis();
        long last = island.getBankLastInterestMillis();
        if (last <= 0) {
            island.setBankLastInterestMillis(now);
            return 0.0;
        }
        double interest = BankMath.pendingInterest(island.getBankCoins(), last, now, periodMillis,
                firstPercent, firstLimit, secondPercent, secondTranche, capPerPeriod, maxHours);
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
