package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.progression.CalendarMath;
import com.soloskyblock.progression.CollectionCatalog;
import com.soloskyblock.progression.CollectionCategory;
import com.soloskyblock.progression.CollectionItem;
import com.soloskyblock.progression.CollectionMath;
import com.soloskyblock.progression.LevelingMath;
import com.soloskyblock.progression.PetsMath;
import com.soloskyblock.progression.QuestCatalog;
import com.soloskyblock.progression.SkillType;
import com.soloskyblock.progression.SkyblockPlayerData;
import com.soloskyblock.progression.WarpCatalog;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Phase 1 menus ported from the Fakepixel scan: Quest Log, SkyBlock Leveling,
 * Calendar and Events, Fast Travel, Bags, Pets, Profile Management, Settings,
 * Personal Settings and Island Management.
 */
public final class ProgressionMenuGUI {

    private static final int[] QUEST_SLOTS = {10, 11, 12, 13, 14, 15, 19, 20, 21};

    private ProgressionMenuGUI() {
    }

    private static ItemStack bg() {
        return ItemBuilder.glassPane(15);
    }

    private static void fill(Inventory inv) {
        ItemStack bg = bg();
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, bg);
        }
    }

    private static ItemStack back(String target) {
        return new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7" + target).build();
    }

    private static ItemStack close() {
        return new ItemBuilder(Material.BARRIER, 1).name("&cClose").build();
    }

    // ---- Quest Log ----

    public static void openQuests(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.QUESTS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Quest Log"));
        holder.setInventory(inv);
        fill(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        inv.setItem(4, new ItemBuilder(Material.BOOK_AND_QUILL, 1)
                .name("&aQuest Log")
                .lore("&7View your active quests,", "&7progress, and rewards.")
                .build());

        List<QuestCatalog.Quest> quests = QuestCatalog.getAll();
        for (int i = 0; i < quests.size() && i < QUEST_SLOTS.length; i++) {
            QuestCatalog.Quest quest = quests.get(i);
            boolean complete = data.hasQuestRewardClaimed(quest.getId());
            List<String> lore = new ArrayList<String>();
            for (QuestCatalog.Objective objective : quest.getObjectives()) {
                int progress = data.getQuestProgress(quest.getId(), objective.getId());
                boolean done = progress >= objective.getTarget();
                String line = (done ? " &a\u2714 " : " &c\u2716 ") + objective.getText();
                if (objective.getTarget() > 1) {
                    line += " &7(" + progress + "/" + objective.getTarget() + ")";
                }
                lore.add(line);
            }
            lore.add("");
            if (complete) {
                lore.add("&a&lCOMPLETED");
                lore.add("&7Reward claimed.");
            } else {
                lore.add("&7Reward: &b+" + quest.getRewardSkyblockXp() + " Skyblock XP&7, &6+"
                        + ColorUtil.formatCoins(quest.getRewardCoins()) + " Coins");
            }
            inv.setItem(QUEST_SLOTS[i], new ItemBuilder(Material.PAPER, 1)
                    .name((complete ? "&a" : "&e") + quest.getTitle())
                    .lore(lore)
                    .build());
        }

        inv.setItem(48, back("To Skyblock Menu"));
        inv.setItem(49, close());
        player.openInventory(inv);
    }

    // ---- SkyBlock Leveling ----

    public static void openLeveling(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.LEVELING);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.color("&8SkyBlock Leveling"));
        holder.setInventory(inv);
        fill(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        long xp = data.getSkyblockXp();
        int level = LevelingMath.levelForXp(xp);
        long into = LevelingMath.xpIntoLevel(xp);
        long needed = LevelingMath.xpForCurrentLevel(xp);
        int percent = LevelingMath.progressPercent(xp);

        inv.setItem(11, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aSkyBlock Leveling")
                .lore(
                        "&7Classic Mode",
                        "&7Your level: &e[" + level + "]",
                        "&7You have: &b" + ColorUtil.formatInt(xp) + " XP",
                        "",
                        "&7Progress: &f" + percent + "%",
                        "&7" + ColorUtil.formatInt(into) + "/" + ColorUtil.formatInt(needed) + " XP",
                        SkillsGUI.progressBar(percent),
                        "",
                        "&7Determine how far you've progressed in",
                        "&7SkyBlock and earn rewards from",
                        "&7completing unique tasks."
                )
                .build());

        int skillRewardXp = plugin.getConfig().getInt("progression.skyblock-xp-per-skill-level", 5);
        int collectionRewardXp = plugin.getConfig().getInt("progression.skyblock-xp-per-collection-tier", 4);
        inv.setItem(13, new ItemBuilder(Material.PAPER, 1)
                .name("&aXP Sources")
                .lore(
                        "&7Skill Level Up: &b+" + skillRewardXp + " Skyblock XP",
                        "&7Collection Tier Up: &b+" + collectionRewardXp + " Skyblock XP",
                        "&7Quest Completion: &bquest-specific reward",
                        "",
                        "&7Formula: level L needs 100 x L^2 total XP."
                )
                .build());

        inv.setItem(22, back("To Skyblock Menu"));
        player.openInventory(inv);
    }

    // ---- Calendar and Events ----

    public static void openCalendar(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.CALENDAR);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Calendar and Events"));
        holder.setInventory(inv);
        fill(inv);

        long now = System.currentTimeMillis();
        CalendarMath.SkyblockDate date = CalendarMath.dateAt(now);
        CalendarMath.ScheduledEvent active = CalendarMath.getActiveEvent(now);
        CalendarMath.ScheduledEvent next = CalendarMath.nextEvent(now);

        inv.setItem(4, new ItemBuilder(Material.WATCH, 1)
                .name("&aCalendar and Events")
                .lore(
                        "&7View the Skyblock Calendar,",
                        "&7upcoming events, and event rewards!",
                        "",
                        "&7Active event: " + (active == null ? "&fnone" : "&e" + active.event.name),
                        "&7Next Event: &e" + next.event.name,
                        "&7Starting in: &f" + CalendarMath.formatCountdown(next.millisUntilStart(now)),
                        "",
                        "&eClick a date entry for details!"
                )
                .build());

        inv.setItem(19, new ItemBuilder(Material.WATCH, 1)
                .name("&aSkyblock Date & Time")
                .lore(
                        "&7Date: &f" + date.formatDate(),
                        "&7Time: " + date.formatTime(),
                        "&7Year: &f" + date.year,
                        "&7Day of Year: &f" + (date.dayOfYear + 1) + "/372",
                        "",
                        "&7One Skyblock day lasts 20 real minutes."
                )
                .build());

        if (active == null) {
            inv.setItem(21, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 8)
                    .name("&7Active Event: &fnone")
                    .lore("&7No event is running right now.")
                    .build());
        } else {
            inv.setItem(21, new ItemBuilder(Material.NETHER_STAR, 1)
                    .name("&eActive Event: &a" + active.event.name)
                    .lore(
                            "&7" + active.event.description,
                            "&7Ends in: &f" + CalendarMath.formatCountdown(active.endMillis - now)
                    )
                    .build());
        }

        inv.setItem(23, new ItemBuilder(Material.WATCH, 1)
                .name("&aNext Event: &e" + next.event.name)
                .lore(
                        "&7" + next.event.description,
                        "&7Starting in: &f" + CalendarMath.formatCountdown(next.millisUntilStart(now)),
                        "&7Duration: &f" + next.event.durationHours + " Skyblock hour(s)"
                )
                .build());

        List<String> schedule = new ArrayList<String>();
        schedule.add("&7Recurring event timetable:");
        for (CalendarMath.RecurringEvent event : CalendarMath.EVENTS) {
            schedule.add("&8 - &e" + event.name + " &7(every " + event.periodDays + " days)");
        }
        schedule.add("");
        schedule.add("&7Events are computed from the Skyblock clock,");
        schedule.add("&7so they stay consistent across restarts.");
        inv.setItem(25, new ItemBuilder(Material.PAPER, 1)
                .name("&aEvent Timetable")
                .lore(schedule)
                .build());

        inv.setItem(48, back("To Skyblock Menu"));
        inv.setItem(49, close());
        player.openInventory(inv);
    }

    // ---- Fast Travel ----

    public static void openFastTravel(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.FAST_TRAVEL);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Fast Travel"));
        holder.setInventory(inv);
        fill(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        for (WarpCatalog.Warp warp : WarpCatalog.getAll()) {
            List<String> lore = new ArrayList<String>();
            lore.add("&7/warp " + warp.getCommandName());
            lore.add("&7" + warp.getDescription());
            if (warp.getMainSkill() != null) {
                lore.add("&7Main skill: &b" + warp.getMainSkill());
                lore.add("&7Island tier: &f" + warp.getIslandTier());
            }
            lore.add("");
            if (warp.isAvailable()) {
                lore.add("&aYou are here!");
                lore.add("&eClick to warp!");
            } else {
                lore.add("&cWarp not available on this server yet.");
            }
            inv.setItem(warp.getSlot(), new ItemBuilder(warp.getMaterial(), 1, warp.getData())
                    .skullOwner(warp.getDisplayName())
                    .name((warp.isAvailable() ? "&a" : "&c") + warp.getDisplayName())
                    .lore(lore)
                    .build());
        }

        inv.setItem(45, new ItemBuilder(Material.BLAZE_POWDER, 1)
                .name("&aIsland Browser")
                .lore(
                        "&7Check out the most popular islands in Skyblock!",
                        "&cIsland Browser is not available yet in this phase."
                )
                .build());

        inv.setItem(50, new ItemBuilder(Material.MAP, 1)
                .name("&aPaper Icons")
                .lore(
                        "&7Use paper icons, which may load this",
                        "&7menu faster on your computer.",
                        "&7Enabled: " + (data.isPaperIcons() ? "&aON" : "&cOFF"),
                        "",
                        "&eClick to toggle!"
                )
                .build());

        inv.setItem(48, back("To Skyblock Menu"));
        inv.setItem(53, close());
        player.openInventory(inv);
    }

    public static void handleWarpClick(SoloSkyblockPlugin plugin, Player player, WarpCatalog.Warp warp) {
        if (warp == null) {
            return;
        }
        if (warp.getId().equals("is")) {
            player.closeInventory();
            plugin.getIslandManager().teleportHome(player);
            NmsUtil.playSoundSafe(player, "ENDERMAN_TP", 0.8f, 1.2f);
            return;
        }
        player.sendMessage(ColorUtil.color("&cThat warp is not available on this server yet."));
    }

    // ---- Bags ----

    private static final class BagDef {
        final String name;
        final String[] description;
        final String collectionKey;
        final int requiredTier;
        final boolean released;

        BagDef(String name, String[] description, String collectionKey, int requiredTier, boolean released) {
            this.name = name;
            this.description = description;
            this.collectionKey = collectionKey;
            this.requiredTier = requiredTier;
            this.released = released;
        }
    }

    private static final BagDef[] BAGS = {
            new BagDef("Sack of Sacks", new String[]{"A sack which contains each sack.", "Sackception!"}, "clownfish", 4, true),
            new BagDef("Fishing Bag", new String[]{"A useful bag which can hold all", "type of fish, bait, and fishing loot!"}, "raw_fish", 3, true),
            new BagDef("Potion Bag", new String[]{"A handy bag for holding your", "Potions in."}, "nether_wart", 3, true),
            new BagDef("Quiver", new String[]{"A masterfully crafted Quiver which", "holds any kind of projectile you can", "think of!"}, "string", 3, true),
            new BagDef("Accessory Bag", new String[]{"A special bag which holds Talismans,", "Rings, Artifacts, and Orbs within it."}, "redstone", 2, true),
            new BagDef("Time Pocket", new String[]{"A bag which holds items that evolve", "over time. Time flows twice as fast", "in here!", "Not released yet!"}, null, 0, false)
    };

    private static final int[] BAG_SLOTS = {19, 20, 21, 23, 24, 25};

    public static void openBags(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.BAGS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Your Bags"));
        holder.setInventory(inv);
        fill(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        for (int i = 0; i < BAGS.length; i++) {
            BagDef bag = BAGS[i];
            List<String> lore = new ArrayList<String>();
            lore.add("&7" + bag.description[0]);
            for (int line = 1; line < bag.description.length; line++) {
                lore.add("&7" + bag.description[line]);
            }
            lore.add("");
            boolean unlocked = false;
            if (!bag.released) {
                lore.add("&cNot released yet!");
            } else {
                CollectionItem item = CollectionCatalog.getByKey(bag.collectionKey);
                String itemName = item == null ? bag.collectionKey : item.getDisplayName();
                int have = data.getCollectionTier(bag.collectionKey);
                unlocked = have >= bag.requiredTier;
                lore.add("&7Requires " + itemName + " Collection "
                        + CollectionMath.tierName(bag.requiredTier) + ".");
                lore.add("&7Your tier: &f" + CollectionMath.tierName(have));
                if (!unlocked) {
                    long count = data.getCollectionCount(bag.collectionKey);
                    lore.add("&7Progress: &e" + ColorUtil.formatInt(count) + "&7/&e"
                            + ColorUtil.formatInt(CollectionMath.thresholdForTier(bag.requiredTier)));
                }
                lore.add("");
                if (unlocked) {
                    lore.add("&aUnlocked!");
                    lore.add("&eBag storage is not available yet in this phase.");
                } else {
                    lore.add("&cLocked!");
                }
            }
            inv.setItem(BAG_SLOTS[i], new ItemBuilder(Material.INK_SACK, 1, unlocked ? 10 : 1)
                    .name((unlocked ? "&a" : "&c") + bag.name)
                    .lore(lore)
                    .build());
        }

        inv.setItem(48, back("To Skyblock Menu"));
        inv.setItem(49, close());
        player.openInventory(inv);
    }

    // ---- Pets ----

    public static void openPets(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.PETS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Pets"));
        holder.setInventory(inv);
        fill(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        inv.setItem(4, new ItemBuilder(Material.BONE, 1)
                .name("&aPets")
                .lore(
                        "&7View and manage all of your Pets.",
                        "&7Level up your pets faster by",
                        "&7gaining xp in their favourite skill!",
                        "",
                        "&7Selected pet: &fnone",
                        "&7Pet Score: &f0"
                )
                .build());

        inv.setItem(22, new ItemBuilder(Material.PAPER, 1)
                .name("&7No pets yet")
                .lore("&7Pet dropping and leveling are not", "&7available yet in this phase.")
                .build());

        List<String> scoreLore = new ArrayList<String>();
        scoreLore.add("&7Pet score is calculated based on");
        scoreLore.add("&7how many unique pets you have");
        scoreLore.add("&7and the rarity of these pets.");
        scoreLore.add("");
        for (int mf = 1; mf <= PetsMath.maxScoreRewardMagicFind(); mf++) {
            scoreLore.add("&7" + PetsMath.getThresholdForMagicFind(mf) + " Score: &b+" + mf + " Magic Find");
        }
        scoreLore.add("");
        scoreLore.add("&7Your Pet Score: &f0");
        inv.setItem(47, new ItemBuilder(Material.DIAMOND, 1)
                .name("&aPet Score Rewards")
                .lore(scoreLore)
                .build());

        inv.setItem(50, new ItemBuilder(Material.INK_SACK, 1)
                .name("&aConvert Pet to an Item")
                .lore(
                        "&7Enable this setting and click",
                        "&7any pet to convert it to an item.",
                        "",
                        "&7Currently: " + (data.isConvertPetToItem() ? "&aEnabled" : "&cDisabled"),
                        "",
                        "&eClick to toggle!"
                )
                .build());

        inv.setItem(51, new ItemBuilder(Material.STONE_BUTTON, 1)
                .name("&aHide Pets")
                .lore(
                        "&7Hide all pets which are little",
                        "&7heads from being visible in the world.",
                        "&7Pet effects remain active.",
                        "",
                        "&7Currently: " + (data.isHidePets() ? "&cPets hidden!" : "&aPets shown!"),
                        "&7Selected pet: &fnone",
                        "",
                        "&eClick to toggle!"
                )
                .build());

        inv.setItem(48, back("To Skyblock Menu"));
        inv.setItem(49, close());
        player.openInventory(inv);
    }

    // ---- Profiles ----

    public static void openProfiles(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.PROFILES);
        Inventory inv = Bukkit.createInventory(holder, 36, ColorUtil.color("&8Profiles Management"));
        holder.setInventory(inv);
        fillSmall36(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        int unlockedItems = CollectionGUI.countUnlockedItems(data);
        int total = CollectionCatalog.getTotalItems();
        int percent = total == 0 ? 0 : (unlockedItems * 100) / total;
        IslandData island = plugin.getIslandManager().getIsland(player.getUniqueId());
        double purse = island == null ? 0.0 : island.getCoins();
        long playedSeconds = Math.max(0L, (System.currentTimeMillis() - data.getCreatedAtMillis()) / 1000L);

        long base = plugin.getProgressionManager().getSkillBaseXp();
        int max = plugin.getProgressionManager().getSkillMaxLevel();
        inv.setItem(11, new ItemBuilder(Material.EMERALD_BLOCK, 1)
                .name("&eProfile: &a" + player.getName())
                .lore(
                        "&7Selected Slot",
                        "&7Taming: Level " + plugin.getProgressionManager().getSkillLevel(data, SkillType.TAMING),
                        "&7Farming: Level " + plugin.getProgressionManager().getSkillLevel(data, SkillType.FARMING),
                        "&7Enchanting: Level " + plugin.getProgressionManager().getSkillLevel(data, SkillType.ENCHANTING),
                        "&7Collection Unlocked: &f" + percent + "%",
                        "&f" + unlockedItems + "&7/&f" + total,
                        "&7Purse Coins: &6" + ColorUtil.formatCoins(purse),
                        "&7SkyBlock Level: &e" + data.getSkyblockLevel(),
                        "&7Time played: &f" + ColorUtil.formatDuration(playedSeconds),
                        "",
                        "&eMulti-profile management is not",
                        "&eavailable yet in this phase."
                )
                .build());

        inv.setItem(12, new ItemBuilder(Material.WOOD_BUTTON, 1)
                .name("&eEmpty profile slot")
                .lore(
                        "&7Available",
                        "&7Use this slot if you want to",
                        "&7start a new Skyblock adventure.",
                        "",
                        "&cCreating extra profiles is not",
                        "&cavailable yet in this phase."
                )
                .build());

        String[] tiers = {"[VIP]", "[MVP+]", "[ADMIN]"};
        for (int i = 0; i < tiers.length; i++) {
            inv.setItem(13 + i, new ItemBuilder(Material.BEDROCK, 1)
                    .name("&cLocked profile slot")
                    .lore(
                            "&7Unavailable",
                            "&7Requires: &c" + tiers[i],
                            "",
                            "&cNot available in this phase."
                    )
                    .build());
        }

        inv.setItem(30, back("To Skyblock Menu"));
        inv.setItem(31, close());
        player.openInventory(inv);
    }

    private static void fillSmall36(Inventory inv) {
        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, bg);
        }
    }

    // ---- Settings ----

    public static void openSettings(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.SETTINGS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Settings"));
        holder.setInventory(inv);
        fill(inv);

        inv.setItem(20, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aPersonal Settings")
                .lore(
                        "&7General settings related to",
                        "&7your experience.",
                        "",
                        "&eClick for settings!"
                )
                .build());
        inv.setItem(22, new ItemBuilder(Material.GRASS, 1)
                .name("&aIsland Management")
                .lore(
                        "&7View and manage island settings!",
                        "",
                        "&eClick to view!"
                )
                .build());
        inv.setItem(24, new ItemBuilder(Material.REDSTONE_COMPARATOR, 1)
                .name("&aIsland Settings")
                .lore(
                        "&7Edit Skyblock settings regarding",
                        "&7your island.",
                        "",
                        "&eClick for settings!"
                )
                .build());
        inv.setItem(49, back("To Skyblock Menu"));
        player.openInventory(inv);
    }

    public static void openPersonalSettings(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.PERSONAL_SETTINGS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Personal Settings"));
        holder.setInventory(inv);
        fill(inv);

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        inv.setItem(4, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aPersonal Settings")
                .lore("&7General settings related to", "&7your experience.")
                .build());

        inv.setItem(20, toggleIcon(Material.PAPER, "Scoreboard",
                "Show the Skyblock sidebar scoreboard.", data.isScoreboardEnabled()));
        inv.setItem(22, toggleIcon(Material.FEATHER, "Action Bar",
                "Show the Health / Defense / Mana action bar.", data.isActionBarEnabled()));
        inv.setItem(24, toggleIcon(Material.STONE_BUTTON, "Hide Pets",
                "No pets are spawned in this phase; this preference is saved for later.", data.isHidePets()));
        inv.setItem(26, toggleIcon(Material.INK_SACK, "Convert Pet to an Item",
                "Pet conversion is unavailable until pet gameplay exists.", data.isConvertPetToItem()));
        inv.setItem(28, toggleIcon(Material.MAP, "Paper Icons",
                "Use paper icons in menus (stored preference).", data.isPaperIcons()));

        inv.setItem(48, back("To Settings"));
        inv.setItem(49, close());
        player.openInventory(inv);
    }

    private static ItemStack toggleIcon(Material material, String name, String description, boolean enabled) {
        return new ItemBuilder(material, 1)
                .name("&a" + name + ": " + (enabled ? "&aON" : "&cOFF"))
                .lore(
                        "&7" + description,
                        "",
                        "&eClick to toggle!"
                )
                .build();
    }

    public static void openIslandManagement(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.ISLAND_MANAGEMENT);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Island Management"));
        holder.setInventory(inv);
        fill(inv);

        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        inv.setItem(4, new ItemBuilder(Material.GRASS, 1)
                .name("&aIsland Management")
                .lore(
                        "&7View and manage island settings!",
                        "",
                        "&7Owner: &a" + island.getOwnerDisplayName(),
                        "&7Biome: &b" + island.getBiome().name(),
                        "&7Time Mode: &6" + island.getTimeMode(),
                        "&7Mob Spawning: " + (island.isMobSpawning() ? "&aON" : "&cOFF"),
                        "&7PvP: " + (island.isPvpEnabled() ? "&aON" : "&cOFF")
                )
                .build());

        inv.setItem(19, new ItemBuilder(Material.REDSTONE_COMPARATOR, 1)
                .name("&aIsland Settings")
                .lore("&7Open the existing Island Settings menu.", "", "&eClick to open!")
                .build());
        inv.setItem(21, new ItemBuilder(Material.BED, 1)
                .name("&aTeleport to Island")
                .lore("&7Warp back to your Private Island spawn.", "", "&eClick to teleport!")
                .build());
        inv.setItem(23, new ItemBuilder(Material.TNT, 1)
                .name("&cReset Private Island")
                .lore("&7Opens the reset confirmation menu.", "", "&cClick to confirm!")
                .build());

        inv.setItem(48, back("To Settings"));
        inv.setItem(49, close());
        player.openInventory(inv);
    }

    // ---- Click handling ----

    public static void handleClick(SoloSkyblockPlugin plugin, Player player, ProgressionHolder holder, int slot) {
        ProgressionHolder.Screen screen = holder.getScreen();
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);

        switch (screen) {
            case SKILLS: {
                if (slot == 49) {
                    SkyblockMenuGUI.open(plugin, player, island);
                    return;
                }
                for (int i = 0; i < SkillsGUI.SKILL_SLOTS.length; i++) {
                    if (SkillsGUI.SKILL_SLOTS[i] == slot) {
                        SkillsGUI.openDetail(plugin, player, SkillType.values()[i]);
                        return;
                    }
                }
                break;
            }
            case SKILL_DETAIL: {
                if (slot == 22) {
                    SkillsGUI.open(plugin, player);
                }
                break;
            }
            case COLLECTION: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot == 50) {
                    SkyblockMenuGUI.openMinionList(plugin, player, island);
                } else {
                    for (int i = 0; i < CollectionGUI.CATEGORY_SLOTS.length; i++) {
                        if (CollectionGUI.CATEGORY_SLOTS[i] == slot) {
                            CollectionGUI.openCategory(plugin, player, CollectionCategory.values()[i]);
                            return;
                        }
                    }
                }
                break;
            }
            case COLLECTION_CATEGORY: {
                if (slot == 48) {
                    CollectionGUI.open(plugin, player);
                } else if (slot == 49) {
                    player.closeInventory();
                }
                break;
            }
            case RECIPE_BOOK: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot == 50) {
                    player.sendMessage(ColorUtil.color("&cTrades are not available yet in this phase."));
                } else {
                    for (int i = 0; i < RecipeBookGUI.CATEGORY_SLOTS.length; i++) {
                        if (RecipeBookGUI.CATEGORY_SLOTS[i] == slot) {
                            RecipeBookGUI.openCategory(plugin, player, com.soloskyblock.progression.RecipeCategory.values()[i]);
                            return;
                        }
                    }
                }
                break;
            }
            case LEVELING: {
                if (slot == 22) {
                    SkyblockMenuGUI.open(plugin, player, island);
                }
                break;
            }
            case QUESTS: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                } else {
                    for (int i = 0; i < QUEST_SLOTS.length && i < QuestCatalog.getAll().size(); i++) {
                        if (QUEST_SLOTS[i] == slot) {
                            QuestCatalog.Quest quest = QuestCatalog.getAll().get(i);
                            player.sendMessage(ColorUtil.color("&e&l" + quest.getTitle()));
                            for (QuestCatalog.Objective objective : quest.getObjectives()) {
                                int progress = data.getQuestProgress(quest.getId(), objective.getId());
                                boolean done = progress >= objective.getTarget();
                                String suffix = objective.getTarget() > 1 ? " &7(" + progress + "/" + objective.getTarget() + ")" : "";
                                player.sendMessage(ColorUtil.color((done ? " &a\u2714 " : " &c\u2716 ")
                                        + objective.getText() + suffix + " &8- &7" + objective.getHook()));
                            }
                            return;
                        }
                    }
                }
                break;
            }
            case CALENDAR: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                }
                break;
            }
            case FAST_TRAVEL: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 53) {
                    player.closeInventory();
                } else if (slot == 50) {
                    data.setPaperIcons(!data.isPaperIcons());
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    openFastTravel(plugin, player);
                } else if (slot == 45) {
                    player.sendMessage(ColorUtil.color("&cIsland Browser is not available yet in this phase."));
                } else {
                    WarpCatalog.Warp warp = WarpCatalog.getBySlot(slot);
                    if (warp != null) {
                        handleWarpClick(plugin, player, warp);
                    }
                }
                break;
            }
            case BAGS: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                } else {
                    for (int i = 0; i < BAG_SLOTS.length; i++) {
                        if (BAG_SLOTS[i] == slot) {
                            BagDef bag = BAGS[i];
                            if (!bag.released) {
                                player.sendMessage(ColorUtil.color("&c" + bag.name + " is not released yet."));
                            } else if (data.getCollectionTier(bag.collectionKey) < bag.requiredTier) {
                                player.sendMessage(ColorUtil.color("&cYou need "
                                        + CollectionMath.tierName(bag.requiredTier) + " of this collection to unlock the "
                                        + bag.name + "!"));
                            } else {
                                player.sendMessage(ColorUtil.color("&e" + bag.name
                                        + " storage is not available yet in this phase."));
                            }
                            return;
                        }
                    }
                }
                break;
            }
            case PETS: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot == 50) {
                    data.setConvertPetToItem(!data.isConvertPetToItem());
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    openPets(plugin, player);
                } else if (slot == 51) {
                    data.setHidePets(!data.isHidePets());
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    openPets(plugin, player);
                }
                break;
            }
            case PROFILES: {
                if (slot == 30) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 31) {
                    player.closeInventory();
                } else if (slot == 12) {
                    player.sendMessage(ColorUtil.color("&cCreating extra profiles is not available yet in this phase."));
                }
                break;
            }
            case SETTINGS: {
                if (slot == 20) {
                    openPersonalSettings(plugin, player);
                } else if (slot == 22) {
                    openIslandManagement(plugin, player);
                } else if (slot == 24) {
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 49) {
                    SkyblockMenuGUI.open(plugin, player, island);
                }
                break;
            }
            case PERSONAL_SETTINGS: {
                if (slot == 48) {
                    openSettings(plugin, player);
                    return;
                } else if (slot == 49) {
                    player.closeInventory();
                    return;
                }
                if (slot == 20) {
                    data.setScoreboardEnabled(!data.isScoreboardEnabled());
                } else if (slot == 22) {
                    data.setActionBarEnabled(!data.isActionBarEnabled());
                } else if (slot == 24) {
                    data.setHidePets(!data.isHidePets());
                } else if (slot == 26) {
                    data.setConvertPetToItem(!data.isConvertPetToItem());
                } else if (slot == 28) {
                    data.setPaperIcons(!data.isPaperIcons());
                } else {
                    return;
                }
                NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                openPersonalSettings(plugin, player);
                break;
            }
            case ISLAND_MANAGEMENT: {
                if (slot == 48) {
                    openSettings(plugin, player);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot == 19) {
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 21) {
                    player.closeInventory();
                    plugin.getIslandManager().teleportHome(player);
                } else if (slot == 23) {
                    SkyblockMenuGUI.openResetConfirm(player, island);
                }
                break;
            }
            case STORAGE: {
                if (slot == 48) {
                    SkyblockMenuGUI.open(plugin, player, island);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot >= 9 && slot <= 17) {
                    int page = slot - 8;
                    if (plugin.getStorageManager().isPageUnlocked(page)) {
                        StorageGUI.openPage(plugin, player, page);
                    } else {
                        player.sendMessage(ColorUtil.color("&cThis Ender Chest page is locked!"));
                    }
                }
                break;
            }
            case STORAGE_PAGE: {
                int page = holder.getPage();
                Inventory inv = holder.getInventory();
                if (slot == 45 && page > 1) {
                    plugin.getStorageManager().updatePage(player.getUniqueId(), page, inv);
                    StorageGUI.openPage(plugin, player, page - 1);
                } else if (slot == 53 && page < 3) {
                    plugin.getStorageManager().updatePage(player.getUniqueId(), page, inv);
                    StorageGUI.openPage(plugin, player, page + 1);
                } else if (slot == 48) {
                    plugin.getStorageManager().updatePage(player.getUniqueId(), page, inv);
                    StorageGUI.openMenu(plugin, player);
                } else if (slot == 49) {
                    plugin.getStorageManager().updatePage(player.getUniqueId(), page, inv);
                    player.closeInventory();
                }
                break;
            }
            default:
                break;
        }
    }
}
