package com.soloskyblock.progression;

import com.soloskyblock.util.SafeYaml;
import com.soloskyblock.SoloSkyblockPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent global Ender Chest storage (pages 1-3 unlocked) stored in data/storage.yml.
 * Each page has 45 usable item slots.
 */
public class StorageManager {

    public static final int UNLOCKED_PAGES = 3;
    public static final int TOTAL_PAGES = 6;
    public static final int PAGE_SIZE = 54;
    public static final int STORAGE_SLOTS = 45;

    private final SoloSkyblockPlugin plugin;
    private final File dataFile;
    private final Map<UUID, Map<Integer, ItemStack[]>> pages = new HashMap<UUID, Map<Integer, ItemStack[]>>();

    public StorageManager(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data/storage.yml");
        load();
    }

    public boolean isPageUnlocked(int page) {
        return page >= 1 && page <= UNLOCKED_PAGES;
    }

    public ItemStack[] getPage(UUID uuid, int page) {
        Map<Integer, ItemStack[]> playerPages = pages.get(uuid);
        if (playerPages != null) {
            ItemStack[] stored = playerPages.get(page);
            if (stored != null) {
                return stored;
            }
        }
        return new ItemStack[STORAGE_SLOTS];
    }

    /** Copies the 45 storage slots of an open page inventory into memory. */
    public void updatePage(UUID uuid, int page, Inventory inventory) {
        if (uuid == null || inventory == null || !isPageUnlocked(page)) {
            return;
        }
        ItemStack[] copy = new ItemStack[STORAGE_SLOTS];
        for (int i = 0; i < STORAGE_SLOTS && i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);
            copy[i] = item == null ? null : item.clone();
        }
        Map<Integer, ItemStack[]> playerPages = pages.get(uuid);
        if (playerPages == null) {
            playerPages = new HashMap<Integer, ItemStack[]>();
            pages.put(uuid, playerPages);
        }
        playerPages.put(page, copy);
    }

    public void load() {
        pages.clear();
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration cfg = SafeYaml.load(dataFile);
        ConfigurationSection players = cfg.getConfigurationSection("players");
        if (players == null) {
            return;
        }
        for (String key : players.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection sec = players.getConfigurationSection(key);
                if (sec == null) {
                    continue;
                }
                ConfigurationSection pagesSec = sec.getConfigurationSection("pages");
                if (pagesSec == null) {
                    continue;
                }
                for (String pageKey : pagesSec.getKeys(false)) {
                    int page;
                    try {
                        page = Integer.parseInt(pageKey);
                    } catch (NumberFormatException ignored) {
                        continue;
                    }
                    if (!isPageUnlocked(page)) {
                        continue;
                    }
                    ItemStack[] slots = new ItemStack[STORAGE_SLOTS];
                    List<?> list = pagesSec.getList(pageKey);
                    if (list != null) {
                        for (int i = 0; i < STORAGE_SLOTS && i < list.size(); i++) {
                            Object obj = list.get(i);
                            if (obj instanceof ItemStack) {
                                slots[i] = (ItemStack) obj;
                            }
                        }
                    }
                    Map<Integer, ItemStack[]> playerPages = pages.get(uuid);
                    if (playerPages == null) {
                        playerPages = new HashMap<Integer, ItemStack[]>();
                        pages.put(uuid, playerPages);
                    }
                    playerPages.put(page, slots);
                }
            } catch (Exception ex) {
                plugin.getLogger().warning("Failed to load storage for " + key + ": " + ex.getMessage());
            }
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, Map<Integer, ItemStack[]>> entry : pages.entrySet()) {
            for (Map.Entry<Integer, ItemStack[]> pageEntry : entry.getValue().entrySet()) {
                String path = "players." + entry.getKey().toString() + ".pages." + pageEntry.getKey();
                List<ItemStack> list = new ArrayList<ItemStack>();
                ItemStack[] slots = pageEntry.getValue();
                for (int i = 0; i < STORAGE_SLOTS; i++) {
                    list.add(slots != null && i < slots.length ? slots[i] : null);
                }
                cfg.set(path, list);
            }
        }
        try {
            File parent = dataFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            SafeYaml.save(cfg, dataFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save storage.yml: " + ex.getMessage());
        }
    }
}
