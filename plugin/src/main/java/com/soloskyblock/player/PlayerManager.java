package com.soloskyblock.player;


import org.bukkit.scoreboard.Team;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages Skyblock player HUD (Action Bar + Sidebar Scoreboard), Mana, Speed buffs, and cooldowns.
 */
public class PlayerManager {

    private final SoloSkyblockPlugin plugin;
    private final Map<UUID, Double> manaMap = new HashMap<UUID, Double>();
    private final Map<UUID, Map<String, SpeedBuff>> speedBuffs = new HashMap<UUID, Map<String, SpeedBuff>>();
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<UUID, Map<String, Long>>();
    private final Map<UUID, String> abilityOverride = new HashMap<UUID, String>();
    private final Map<UUID, Long> abilityOverrideUntil = new HashMap<UUID, Long>();
    private final Map<UUID, Map<String, Long>> xpNoticeAmounts = new HashMap<UUID, Map<String, Long>>();
    private final Map<UUID, Long> xpNoticeUntil = new HashMap<UUID, Long>();
    private final Map<UUID, SidebarState> sidebarStates = new HashMap<UUID, SidebarState>();

    private BukkitTask hudTask;
    private long tickCounter = 0L;

    public PlayerManager(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    public void startTask() {
        stopTask();
        hudTask = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            @Override
            public void run() {
                tickPlayers();
            }
        }, 10L, 10L); // every 0.5 seconds
    }

    public void stopTask() {
        if (hudTask != null) {
            hudTask.cancel();
            hudTask = null;
        }
    }

    private void tickPlayers() {
        tickCounter++;
        boolean doActionBar = plugin.getConfig().getBoolean("gameplay.enable-action-bar", true);
        long now = System.currentTimeMillis();

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            com.soloskyblock.progression.SkyblockPlayerData pdata = plugin.getProgressionManager().getData(player);
            int bonusSpeed = getActiveSpeedBonus(uuid, now);
            PlayerStats stats = PlayerStats.compute(player, plugin.getItemRegistry(), bonusSpeed);

            // Sync movement speed (base 100 -> 0.2f walk speed)
            float targetWalk = Math.max(0.05f, Math.min(1.0f, 0.2f * (stats.speed / 100.0f)));
            if (Math.abs(player.getWalkSpeed() - targetWalk) > 0.005f) {
                player.setWalkSpeed(targetWalk);
            }

            // Regenerate 2% mana per second (1% per 0.5s tick)
            int maxMana = stats.getMaxMana();
            double mana = manaMap.containsKey(uuid) ? manaMap.get(uuid) : maxMana;
            mana = Math.min(maxMana, mana + Math.max(1.0, maxMana * 0.01));
            manaMap.put(uuid, mana);

            if (doActionBar && pdata.isActionBarEnabled()) {
                String xpNotice = getXpNotice(uuid, now);
                if (xpNotice != null) {
                    // Temporarily replace Health/Defense/Mana with the recent XP gain.
                    NmsUtil.sendActionBar(player, ColorUtil.color(xpNotice));
                } else {
                    int displayHp = (int) Math.round((player.getHealth() / Math.max(1.0, player.getMaxHealth())) * stats.health);
                    int displayMaxHp = stats.health;
                    String middle;
                    Long until = abilityOverrideUntil.get(uuid);
                    if (until != null && now < until && abilityOverride.containsKey(uuid)) {
                        middle = abilityOverride.get(uuid);
                    } else {
                        middle = "&a" + stats.defense + "\u2748 Defense";
                    }
                    String bar = ColorUtil.color("&c" + displayHp + "/" + displayMaxHp + "\u2764     "
                            + middle + "     &b" + ((int) Math.floor(mana)) + "/" + maxMana + "\u270E Mana");
                    NmsUtil.sendActionBar(player, bar);
                }
            }

            // Refresh Tab stats and the sidebar every second. updateScoreboard
            // also removes our sidebar objective when the global or personal toggle is off.
            if (tickCounter % 2 == 0) {
                updateScoreboard(player);
            }
        }
    }

    public void updateScoreboard(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        com.soloskyblock.progression.SkyblockPlayerData pdata =
                plugin.getProgressionManager().getData(player);
        boolean scoreboardEnabled = plugin.getConfig().getBoolean("gameplay.enable-scoreboard", true)
                && pdata.isScoreboardEnabled();
        if (!scoreboardEnabled) {
            hideSidebarScoreboard(player);
            updateTabListFor(player);
            return;
        }

        Scoreboard board = getOrCreateScoreboard(player);
        updateTabList(board);
        IslandData island = plugin.getIslandManager().getIsland(player.getUniqueId());
        if (island == null) {
            return;
        }

        Objective obj = board.getObjective("solosb");
        if (obj == null) {
            obj = board.registerNewObjective("solosb", "dummy");
            obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        }
        String sidebarTitle = ColorUtil.color("&e&lSKYBLOCK");
        if (!sidebarTitle.equals(obj.getDisplayName())) {
            obj.setDisplayName(sidebarTitle);
        }
        long now = System.currentTimeMillis();
        com.soloskyblock.progression.CalendarMath.SkyblockDate sbDate =
                com.soloskyblock.progression.CalendarMath.dateAt(now);
        String dateStr = sbDate.formatDate();
        String timeStr = sbDate.formatTime();
        com.soloskyblock.progression.SkyblockPlayerData pdata = plugin.getProgressionManager().getData(player);
        String objectiveText = plugin.getProgressionManager().getCurrentObjectiveText(pdata);
        int placed = plugin.getMinionManager().getMinionsByOwner(player.getUniqueId()).size();
        int maxSlots = plugin.getMinionManager().getMaxMinionSlots(player.getUniqueId());

        List<String> lines = new ArrayList<String>();
        lines.add("&7" + dateStr);
        lines.add("&7" + timeStr);
        lines.add("&7 \u23E3 &aYour Island");
        lines.add(" ");
        lines.add("&fPurse: &6" + ColorUtil.formatCoins(island.getCoins()));
        if (island.getBankCoins() > 0) lines.add("&fBank: &6" + ColorUtil.formatCompact(island.getBankCoins()));
        lines.add("  ");
        lines.add("&fMinions: &e" + placed + "&7/&e" + maxSlots);
        lines.add("&fObjective");
        lines.add("&e" + objectiveText);
        lines.add("   ");
        lines.add("&eSoloSkyblock");

        // Update only changed lines. Clearing/re-adding the complete sidebar
        // every second causes visible flicker and unnecessary scoreboard packets.
        Map<String, Integer> desired = new LinkedHashMap<String, Integer>();
        int score = lines.size();
        for (String raw : lines) {
            String colored = ColorUtil.color(raw);
            if (colored.length() > 40) colored = colored.substring(0, 40);
            desired.put(colored, score--);
        }

        UUID playerId = player.getUniqueId();
        SidebarState state = sidebarStates.get(playerId);
        if (state == null || state.scoreboard != board) {
            state = new SidebarState(board);
        }

        for (String oldEntry : state.lines.keySet()) {
            if (!desired.containsKey(oldEntry)) {
                board.resetScores(oldEntry);
            }
        }
        for (Map.Entry<String, Integer> entry : desired.entrySet()) {
            Integer oldScore = state.lines.get(entry.getKey());
            if (oldScore == null || oldScore.intValue() != entry.getValue().intValue()) {
                obj.getScore(entry.getKey()).setScore(entry.getValue());
            }
        }
        state.lines.clear();
        state.lines.putAll(desired);
        sidebarStates.put(playerId, state);
    }

    private void hideSidebarScoreboard(Player player) {
        if (player == null) {
            return;
        }
        Scoreboard board = player.getScoreboard();
        if (board == null) {
            return;
        }
        SidebarState state = sidebarStates.remove(player.getUniqueId());
        if (state != null && state.scoreboard == board) {
            for (String entry : state.lines.keySet()) {
                board.resetScores(entry);
            }
        }
        Objective objective = board.getObjective("solosb");
        if (objective != null) {
            objective.unregister();
        }
    }

    private Scoreboard getOrCreateScoreboard(Player player) {
        Scoreboard board = player.getScoreboard();
        if (board == null || board.equals(Bukkit.getScoreboardManager().getMainScoreboard())) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            player.setScoreboard(board);
        }
        return board;
    }

    private void updateTabListFor(Player viewer) {
        if (viewer != null && viewer.isOnline()) updateTabList(getOrCreateScoreboard(viewer));
    }

    private void updateTabList(Scoreboard board) {
        for (Player listed : Bukkit.getOnlinePlayers()) {
            PlayerStats stats = getStats(listed);
            int maxHealth = Math.max(1, stats.health);
            int currentHealth = (int)Math.round((listed.getHealth()
                    / Math.max(1.0, listed.getMaxHealth())) * maxHealth);
            int currentMana = getCurrentMana(listed);
            String id = listed.getUniqueId().toString().replace("-", "");
            String teamName = "ss" + id.substring(0,14);
            Team team = board.getTeam(teamName);
            if (team == null) team = board.registerNewTeam(teamName);
            team.setPrefix(limitTeamText(ColorUtil.color("&c"+formatTabStat(currentHealth)
                    + "\u2764 &a"+formatTabStat(stats.defense)+"\u2748")));
            team.setSuffix(limitTeamText(ColorUtil.color("&b"+formatTabStat(currentMana)
                    + "\u270E &e"+formatTabStat(stats.strength)+"\u2742")));
            if (!team.hasPlayer(listed)) team.addPlayer(listed);
        }
    }

    private String formatTabStat(int value) {
        if (value >= 10000 || value <= -10000) return (value / 1000) + "k";
        return String.valueOf(value);
    }

    private String limitTeamText(String value) {
        if (value.length() <= 16) return value;
        int end = 16;
        if (value.charAt(end - 1) == '\u00A7') end--;
        return value.substring(0,end);
    }

    public void giveSkyblockMenuStar(Player player) {
        if (player == null || !player.isOnline()
                || !plugin.getConfig().getBoolean("gameplay.give-skyblock-menu-star", true)) {
            return;
        }

        // Reuse an existing tagged star if one is already in the inventory.
        // Prefer slot 9, but recover a misplaced star instead of creating duplicates.
        ItemStack slotNine = player.getInventory().getItem(8);
        ItemStack star = isSkyblockMenuStar(slotNine) ? slotNine : null;
        if (star == null) {
            for (int slot = 0; slot < 36; slot++) {
                ItemStack candidate = player.getInventory().getItem(slot);
                if (isSkyblockMenuStar(candidate)) {
                    star = candidate.clone();
                    player.getInventory().setItem(slot, null);
                    break;
                }
            }
        }

        if (star == null) {
            star = plugin.getItemRegistry().createItem("skyblock_menu", 1);
        }
        if (star == null) {
            return;
        }

        // Remove extra copies of the permanent menu button.
        for (int slot = 0; slot < 36; slot++) {
            if (slot != 8 && isSkyblockMenuStar(player.getInventory().getItem(slot))) {
                player.getInventory().setItem(slot, null);
            }
        }

        // Never silently overwrite the player's existing hotbar slot 9 item.
        if (slotNine != null && !isSkyblockMenuStar(slotNine)) {
            boolean dropped = storeOrDropOutsideMenuSlot(player, slotNine);
            if (dropped) {
                player.sendMessage(ColorUtil.color(
                        "&eYour previous slot 9 item was dropped nearby because your inventory was full."));
            }
        }
        player.getInventory().setItem(8, star);
    }

    private boolean isSkyblockMenuStar(ItemStack item) {
        return "skyblock_menu".equals(ItemTagUtil.getSkyblockId(item));
    }

    private boolean storeOrDropOutsideMenuSlot(Player player, ItemStack item) {
        ItemStack remaining = item.clone();

        // First merge into compatible stacks without using reserved slot 9.
        for (int slot = 0; slot < 36 && remaining.getAmount() > 0; slot++) {
            if (slot == 8) {
                continue;
            }
            ItemStack existing = player.getInventory().getItem(slot);
            if (existing != null && existing.isSimilar(remaining)) {
                int space = existing.getMaxStackSize() - existing.getAmount();
                if (space > 0) {
                    int moved = Math.min(space, remaining.getAmount());
                    existing.setAmount(existing.getAmount() + moved);
                    remaining.setAmount(remaining.getAmount() - moved);
                    player.getInventory().setItem(slot, existing);
                }
            }
        }

        // Then use the first empty storage/hotbar slot other than slot 9.
        if (remaining.getAmount() > 0) {
            for (int slot = 0; slot < 36; slot++) {
                if (slot != 8 && player.getInventory().getItem(slot) == null) {
                    player.getInventory().setItem(slot, remaining);
                    return false;
                }
            }
            // The reserved menu slot must remain available even when the inventory is full.
            player.getWorld().dropItemNaturally(player.getLocation(), remaining);
            return true;
        }
        return false;
    }

    /**
     * Shows a short XP notification in the action bar. Multiple gains during the
     * same 1.4-second window are combined; the normal HP/Defense/Mana HUD then resumes.
     */
    public void showXpGain(Player player, String source, long amount) {
        if (player == null || !player.isOnline() || amount <= 0L) {
            return;
        }
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long until = xpNoticeUntil.get(uuid);
        Map<String, Long> amounts = xpNoticeAmounts.get(uuid);
        if (amounts == null || until == null || now >= until) {
            amounts = new LinkedHashMap<String, Long>();
            xpNoticeAmounts.put(uuid, amounts);
        }
        String key = source == null || source.trim().isEmpty() ? "SkyBlock" : source;
        Long previous = amounts.get(key);
        amounts.put(key, (previous == null ? 0L : previous) + amount);
        xpNoticeUntil.put(uuid, now + 1400L);
    }

    private String getXpNotice(UUID uuid, long now) {
        Long until = xpNoticeUntil.get(uuid);
        Map<String, Long> amounts = xpNoticeAmounts.get(uuid);
        if (until == null || amounts == null || now >= until || amounts.isEmpty()) {
            xpNoticeUntil.remove(uuid);
            xpNoticeAmounts.remove(uuid);
            return null;
        }
        if (amounts.size() == 1) {
            Map.Entry<String, Long> entry = amounts.entrySet().iterator().next();
            return "&a+" + ColorUtil.formatInt(entry.getValue()) + " " + entry.getKey() + " XP";
        }
        if (amounts.size() == 2) {
            StringBuilder text = new StringBuilder();
            int index = 0;
            for (Map.Entry<String, Long> entry : amounts.entrySet()) {
                if (index > 0) text.append(" &b");
                else text.append("&a");
                text.append("+").append(ColorUtil.formatInt(entry.getValue()))
                        .append(" ").append(entry.getKey()).append(" XP");
                index++;
            }
            return text.toString();
        }
        long total = 0L;
        for (Long value : amounts.values()) total += value;
        return "&a+" + ColorUtil.formatInt(total) + " XP Gained";
    }

    public boolean consumeMana(Player player, int amount) {
        UUID uuid = player.getUniqueId();
        PlayerStats stats = getStats(player);
        double current = manaMap.containsKey(uuid) ? manaMap.get(uuid) : stats.getMaxMana();
        if (current < amount) {
            return false;
        }
        manaMap.put(uuid, current - amount);
        return true;
    }

    public void refillMana(Player player) {
        if (player != null) manaMap.put(player.getUniqueId(), (double) getStats(player).getMaxMana());
    }

    /** Refunds mana when a teleport event cancels an already validated ability move. */
    public void refundMana(Player player, int amount) {
        if (player == null || amount <= 0) {
            return;
        }
        UUID uuid = player.getUniqueId();
        int maxMana = getStats(player).getMaxMana();
        double current = manaMap.containsKey(uuid) ? manaMap.get(uuid) : maxMana;
        manaMap.put(uuid, Math.min(maxMana, current + amount));
    }

    public int getCurrentMana(Player player) {
        if (player == null) return 0;
        int max = getStats(player).getMaxMana();
        double current = manaMap.containsKey(player.getUniqueId())
                ? manaMap.get(player.getUniqueId()) : max;
        return Math.max(0,Math.min(max,(int)Math.floor(current)));
    }

    public void sendAbilityActionBar(Player player, String abilityName, int manaCost) {
        abilityOverride.put(player.getUniqueId(), "&b-" + manaCost + " Mana (&6" + abilityName + "&b)");
        abilityOverrideUntil.put(player.getUniqueId(), System.currentTimeMillis() + 1800L);
    }

    public PlayerStats getStats(Player player) {
        return PlayerStats.compute(player, plugin.getItemRegistry(),
                getActiveSpeedBonus(player.getUniqueId(), System.currentTimeMillis()));
    }

    public void addSpeedBuff(UUID uuid, int amount, long durationMs) {
        // Preserve independent behavior for any future unnamed buff callers.
        addSpeedBuff(uuid, "transient-" + UUID.randomUUID().toString(), amount, durationMs);
    }

    public void addSpeedBuff(UUID uuid, String key, int amount, long durationMs) {
        if (uuid == null || key == null || key.isEmpty() || amount == 0 || durationMs <= 0L) {
            return;
        }
        Map<String, SpeedBuff> buffs = speedBuffs.get(uuid);
        if (buffs == null) {
            buffs = new HashMap<String, SpeedBuff>();
            speedBuffs.put(uuid, buffs);
        }
        // Reusing a key refreshes that ability's timer instead of stacking it.
        buffs.put(key, new SpeedBuff(amount, System.currentTimeMillis() + durationMs));
    }

    private int getActiveSpeedBonus(UUID uuid, long now) {
        Map<String, SpeedBuff> buffs = speedBuffs.get(uuid);
        if (buffs == null || buffs.isEmpty()) {
            return 0;
        }
        int total = 0;
        Iterator<Map.Entry<String, SpeedBuff>> it = buffs.entrySet().iterator();
        while (it.hasNext()) {
            SpeedBuff buff = it.next().getValue();
            if (now >= buff.expiresAt) {
                it.remove();
            } else {
                total += buff.amount;
            }
        }
        if (buffs.isEmpty()) {
            speedBuffs.remove(uuid);
        }
        return total;
    }

    public long getCooldown(UUID uuid, String key) {
        Map<String, Long> map = cooldowns.get(uuid);
        if (map == null || !map.containsKey(key)) {
            return 0L;
        }
        return map.get(key);
    }

    public void setCooldown(UUID uuid, String key, long timestamp) {
        Map<String, Long> map = cooldowns.get(uuid);
        if (map == null) {
            map = new HashMap<String, Long>();
            cooldowns.put(uuid, map);
        }
        map.put(key, timestamp);
    }

    public void clearPlayer(UUID uuid) {
        manaMap.remove(uuid);
        speedBuffs.remove(uuid);
        cooldowns.remove(uuid);
        abilityOverride.remove(uuid);
        abilityOverrideUntil.remove(uuid);
        xpNoticeAmounts.remove(uuid);
        xpNoticeUntil.remove(uuid);
        sidebarStates.remove(uuid);
    }

    private String getSkyblockDate(Player player) {
        long fullTime = player.getWorld().getFullTime();
        long day = (fullTime / 24000L) % 31L + 1;
        String suffix = "th";
        if (day % 10 == 1 && day != 11) suffix = "st";
        else if (day % 10 == 2 && day != 12) suffix = "nd";
        else if (day % 10 == 3 && day != 13) suffix = "rd";
        String[] seasons = {"Early Spring", "Spring", "Late Spring", "Early Summer", "Summer", "Late Summer",
                "Early Autumn", "Autumn", "Late Autumn", "Early Winter", "Winter", "Late Winter"};
        String season = seasons[(int) ((fullTime / (24000L * 31L)) % seasons.length)];
        return season + " " + day + suffix;
    }

    private String getSkyblockTime(Player player) {
        long t = player.getPlayerTime() % 24000L;
        if (t < 0) t += 24000L;
        int totalMinutes = (int) (((t + 6000L) % 24000L) * 1440L / 24000L);
        int hour = totalMinutes / 60;
        int min = (totalMinutes % 60) / 10 * 10;
        String ampm = hour >= 12 ? "pm" : "am";
        int h12 = hour % 12;
        if (h12 == 0) h12 = 12;
        boolean isDay = t < 12000L;
        String icon = isDay ? "&e\u2600" : "&b\u263D";
        return String.format("%d:%02d%s %s", h12, min, ampm, icon);
    }

    private static class SidebarState {
        final Scoreboard scoreboard;
        final Map<String, Integer> lines = new LinkedHashMap<String, Integer>();

        SidebarState(Scoreboard scoreboard) {
            this.scoreboard = scoreboard;
        }
    }

    private static class SpeedBuff {
        final int amount;
        final long expiresAt;

        SpeedBuff(int amount, long expiresAt) {
            this.amount = amount;
            this.expiresAt = expiresAt;
        }
    }
}
