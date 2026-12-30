package com.soloskyblock.player;

import com.soloskyblock.item.Reforge;
import com.soloskyblock.item.SkyblockItem;
import com.soloskyblock.item.SkyblockItemRegistry;
import com.soloskyblock.item.StatType;
import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Computed Hypixel Skyblock stats for a player from base stats, armor, held item, reforges, and buffs.
 */
public class PlayerStats {

    public int health = 100;
    public int defense = 0;
    public int strength = 0;
    public int damage = 5;
    public int critChance = 30;
    public int critDamage = 50;
    public int speed = 100;
    public int intelligence = 100;

    public static PlayerStats compute(Player player, SkyblockItemRegistry registry, int bonusSpeed) {
        PlayerStats stats = new PlayerStats();
        if (player == null) {
            return stats;
        }
        // Apply armor slots
        ItemStack[] armor = player.getInventory().getArmorContents();
        if (armor != null) {
            for (ItemStack piece : armor) {
                stats.addItem(piece, registry);
            }
        }
        // Apply held item
        stats.addItem(player.getItemInHand(), registry);

        // Apply temporary speed buffs
        stats.speed = Math.min(400, Math.max(20, stats.speed + bonusSpeed));
        return stats;
    }

    private void addItem(ItemStack item, SkyblockItemRegistry registry) {
        if (item == null) return;
        if (registry != null) {
            SkyblockItem def = registry.getDefinition(item);
            if (def != null) {
                for (java.util.Map.Entry<StatType, Integer> entry : def.getStats().entrySet()) {
                    applyStat(entry.getKey(), entry.getValue());
                }
            }
            Reforge reforge = Reforge.fromString(ItemTagUtil.getReforge(item));
            if (reforge != null) {
                for (java.util.Map.Entry<StatType, Integer> entry : reforge.getBonuses().entrySet()) {
                    applyStat(entry.getKey(), entry.getValue());
                }
            }
        }
        for (StatType type : StatType.values()) {
            String raw = ItemTagUtil.getTag(item, "admin_stat_" + type.name().toLowerCase(java.util.Locale.US));
            if (raw != null) {
                try {
                    applyStat(type, Integer.parseInt(raw));
                } catch (NumberFormatException ignored) { }
            }
        }
    }

    private void applyStat(StatType type, int value) {
        switch (type) {
            case HEALTH:
                health += value;
                break;
            case DEFENSE:
                defense += value;
                break;
            case STRENGTH:
                strength += value;
                break;
            case DAMAGE:
                damage += value;
                break;
            case CRIT_CHANCE:
                critChance = Math.min(100, critChance + value);
                break;
            case CRIT_DAMAGE:
                critDamage += value;
                break;
            case SPEED:
                speed += value;
                break;
            case INTELLIGENCE:
                intelligence += value;
                break;
        }
    }

    public int getMaxMana() {
        return Math.max(100, intelligence);
    }

    /**
     * Hypixel Skyblock damage reduction formula: Defense / (Defense + 100).
     */
    public double getDamageMultiplier() {
        if (defense <= 0) {
            return 1.0;
        }
        return 100.0 / (100.0 + defense);
    }
}
