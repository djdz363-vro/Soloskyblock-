package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.progression.SkillMath;
import com.soloskyblock.progression.SkillType;
import com.soloskyblock.progression.SkyblockPlayerData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Your Skills menu (54 slots, layout from the Fakepixel scan) and skill detail view.
 */
public final class SkillsGUI {

    public static final int[] SKILL_SLOTS = {19, 20, 21, 22, 23, 24, 25, 29, 30, 31, 32, 33};

    private SkillsGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.SKILLS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Your Skills"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        long base = plugin.getProgressionManager().getSkillBaseXp();
        int max = plugin.getProgressionManager().getSkillMaxLevel();

        int totalLevel = 0;
        SkillType[] skills = SkillType.values();
        for (int i = 0; i < skills.length; i++) {
            SkillType skill = skills[i];
            int level = plugin.getProgressionManager().getSkillLevel(data, skill);
            totalLevel += level;
            long xp = data.getSkillXp(skill);
            inv.setItem(SKILL_SLOTS[i], buildSkillIcon(plugin, skill, xp, level, base, max));
        }
        int avg = skills.length == 0 ? 0 : totalLevel / skills.length;

        inv.setItem(4, new ItemBuilder(Material.DIAMOND_SWORD, 1)
                .name("&aYour Skills")
                .lore(
                        "&7View your Skill progression and",
                        "&7rewards.",
                        "",
                        "&f" + avg + " &7Skill Avg. (non-cosmetic)",
                        "",
                        "&eClick a skill to view details!"
                )
                .build());

        inv.setItem(49, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Skyblock Menu").build());
        player.openInventory(inv);
    }

    private static ItemStack buildSkillIcon(SoloSkyblockPlugin plugin, SkillType skill, long xp, int level, long base, int max) {
        int percent = SkillMath.progressPercent(xp, base, max);
        long into = SkillMath.xpIntoLevel(xp, base, max);
        long needed = SkillMath.xpForCurrentLevel(xp, base, max);

        List<String> lore = new ArrayList<String>();
        lore.add("&7" + skill.getDescription());
        lore.add("");
        if (level >= max) {
            lore.add("&aMAX LEVEL!");
        } else {
            lore.add("&7Progress to Level &e" + (level + 1) + "&7: &f" + percent + "%");
            lore.add("&7" + ColorUtil.formatInt(into) + "/" + ColorUtil.formatInt(needed));
            lore.add(progressBar(percent));
        }
        lore.add("");
        lore.add("&aLevel " + (level + 1) + " Rewards:");
        addImplementedSkillRewards(plugin, lore);
        lore.add("");
        if (!skill.hasXpHook()) {
            lore.add("&cXP hook: not available yet in this phase.");
        } else {
            lore.add("&7XP source: active");
        }
        lore.add("&eClick to view!");

        return new ItemBuilder(skill.getIcon(), 1, skill.getIconData())
                .name("&a" + skill.getDisplayName())
                .lore(lore)
                .build();
    }

    public static void openDetail(SoloSkyblockPlugin plugin, Player player, SkillType skill) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.SKILL_DETAIL, skill.name());
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.color("&8" + skill.getDisplayName() + " Skill"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, bg);
        }

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        long base = plugin.getProgressionManager().getSkillBaseXp();
        int max = plugin.getProgressionManager().getSkillMaxLevel();
        long xp = data.getSkillXp(skill);
        int level = plugin.getProgressionManager().getSkillLevel(data, skill);
        int percent = SkillMath.progressPercent(xp, base, max);

        inv.setItem(11, new ItemBuilder(skill.getIcon(), 1, skill.getIconData())
                .name("&a" + skill.getDisplayName() + " &7(Level " + level + ")")
                .lore(
                        "&7" + skill.getDescription(),
                        "",
                        "&7Total XP: &f" + ColorUtil.formatInt(xp),
                        "&7Level: &e" + level + "&7/&e" + max,
                        "&7Progress: &f" + percent + "%",
                        "&7" + ColorUtil.formatInt(SkillMath.xpIntoLevel(xp, base, max)) + "/"
                                + ColorUtil.formatInt(SkillMath.xpForCurrentLevel(xp, base, max)) + " XP",
                        "",
                        skill.hasXpHook() ? "&aXP hook: active" : "&cXP hook: not available yet in this phase."
                )
                .build());

        List<String> rewardLore = new ArrayList<String>();
        rewardLore.add("&7Level " + (level + 1) + " Rewards:");
        addImplementedSkillRewards(plugin, rewardLore);
        rewardLore.add("");
        rewardLore.add("&7Formula: &f" + ColorUtil.formatInt(base) + " x (level + 1)^2 XP");
        inv.setItem(13, new ItemBuilder(Material.PAPER, 1)
                .name("&aRewards")
                .lore(rewardLore)
                .build());

        inv.setItem(22, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Your Skills").build());
        player.openInventory(inv);
    }

    private static void addImplementedSkillRewards(SoloSkyblockPlugin plugin, List<String> lore) {
        int skyblockXp = plugin.getConfig().getInt("progression.skyblock-xp-per-skill-level", 5);
        double coins = plugin.getConfig().getDouble("progression.coins-per-skill-level", 25.0);
        lore.add("  &b+" + skyblockXp + " SkyBlock XP");
        lore.add("  &6+" + ColorUtil.formatCoins(coins) + " Coins");
        lore.add("  &8Stat bonuses and area unlocks are not implemented yet.");
    }

    public static String progressBar(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        int filled = clamped / 5;
        StringBuilder sb = new StringBuilder("&a");
        for (int i = 0; i < 20; i++) {
            if (i == filled) {
                sb.append("&7");
            }
            sb.append('\u2586');
        }
        return sb.toString();
    }
}
