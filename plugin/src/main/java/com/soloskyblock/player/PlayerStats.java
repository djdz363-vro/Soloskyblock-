package com.soloskyblock.player;

import com.soloskyblock.item.Reforge;
import com.soloskyblock.item.SkyblockItem;
import com.soloskyblock.item.SkyblockItemRegistry;
import com.soloskyblock.item.StatType;
import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Computed Skyblock stats for a player from base stats, armor, held item, reforges, and buffs.
 * Base defaults match the Fakepixel scan profile: 100 Health, 0 Defense, 0 Strength, 100 Speed,
 * 40% Crit Chance, 0% Crit Damage, 0 Intelligence, 20% Sea Creature Chance, 8% Magic Find,
 * 100 Vitality, 100 Mending, all other extended stats 0.
 */
public class PlayerStats {

    public int health = 100;
    public int defense = 0;
    public int strength = 0;
    public int damage = 5;
    public int critChance = 40;
    public int critDamage = 0;
    public int speed = 100;
    public int intelligence = 0;

    // Extended stats from the Fakepixel scan
    public int bonusAttackSpeed = 0;
    public int miningSpeed = 0;
    public int seaCreatureChance = 20;
    public int magicFind = 8;
    public int petLuck = 0;
    public int trueDefense = 0;
    public int ferocity = 0;
    public int vitality = 100;
    public int mending = 100;
    public int abilityDamage = 0;
    public int miningFortune = 0;
    public int oreFortune = 0;
    public int farmingFortune = 0;
    public int foragingFortune = 0;
    public int fishingSpeed = 0;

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
        if (item == null || registry == null) {
            return;
        }
        SkyblockItem def = registry.getDefinition(item);
        if (def == null) {
            return;
        }
        for (java.util.Map.Entry<StatType, Integer> entry : def.getStats().entrySet()) {
            applyStat(entry.getKey(), entry.getValue());
        }
        Reforge reforge = Reforge.fromString(ItemTagUtil.getReforge(item));
        if (reforge != null) {
            for (java.util.Map.Entry<StatType, Integer> entry : reforge.getBonuses().entrySet()) {
                applyStat(entry.getKey(), entry.getValue());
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
