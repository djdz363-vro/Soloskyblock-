package com.soloskyblock.item;

import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Definition of a Hypixel Skyblock-style custom item with authentic lore formatting.
 */
public class SkyblockItem {

    private final String id;
    private final String displayName;
    private final Material material;
    private final int data;
    private final Rarity rarity;
    private final String category; // e.g. "SWORD", "PICKAXE", "AXE", "HELMET", ""
    private final Map<StatType, Integer> stats = new EnumMap<StatType, Integer>(StatType.class);
    private final List<String> extraLore = new ArrayList<String>();
    private final List<String> abilityLore = new ArrayList<String>();
    private boolean glowing;
    private boolean unbreakable = true;
    private Color leatherColor;
    private double npcSellPrice = 0.0;
    private final Map<Enchantment, Integer> vanillaEnchants = new java.util.LinkedHashMap<Enchantment, Integer>();

    public SkyblockItem(String id, String displayName, Material material, int data, Rarity rarity, String category) {
        this.id = id;
        this.displayName = displayName;
        this.material = material;
        this.data = data;
        this.rarity = rarity;
        this.category = category == null ? "" : category;
    }

    public SkyblockItem stat(StatType type, int value) {
        stats.put(type, value);
        return this;
    }

    public SkyblockItem lore(String... lines) {
        Collections.addAll(extraLore, lines);
        return this;
    }

    public SkyblockItem ability(String name, String trigger, int manaCost, int cooldownSeconds, String... lines) {
        abilityLore.add("&6Item Ability: " + name + " &e&l" + trigger);
        Collections.addAll(abilityLore, lines);
        if (manaCost > 0) {
            abilityLore.add("&8Mana Cost: &3" + manaCost);
        }
        if (cooldownSeconds > 0) {
            abilityLore.add("&8Cooldown: &a" + cooldownSeconds + "s");
        }
        return this;
    }

    public SkyblockItem glow(boolean glowing) {
        this.glowing = glowing;
        return this;
    }

    public SkyblockItem unbreakable(boolean unbreakable) {
        this.unbreakable = unbreakable;
        return this;
    }

    public SkyblockItem leatherColor(Color color) {
        this.leatherColor = color;
        return this;
    }

    public SkyblockItem sellPrice(double price) {
        this.npcSellPrice = price;
        return this;
    }

    public SkyblockItem enchant(Enchantment enchantment, int level) {
        this.vanillaEnchants.put(enchantment, level);
        return this;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getMaterial() {
        return material;
    }

    public int getData() {
        return data;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public String getCategory() {
        return category;
    }

    public Map<StatType, Integer> getStats() {
        return Collections.unmodifiableMap(stats);
    }

    public double getNpcSellPrice() {
        return npcSellPrice;
    }

    public boolean isReforgeable() {
        return isWeapon() || isArmor();
    }

    public boolean isWeapon() {
        return category.equalsIgnoreCase("SWORD");
    }

    public boolean isArmor() {
        return category.equalsIgnoreCase("HELMET")
                || category.equalsIgnoreCase("CHESTPLATE")
                || category.equalsIgnoreCase("LEGGINGS")
                || category.equalsIgnoreCase("BOOTS");
    }

    public ItemStack build(int amount) {
        return build(amount, null);
    }

    public ItemStack build(int amount, Reforge reforge) {
        String title = rarity.getColorCode() + (reforge != null ? reforge.getDisplayName() + " " : "") + displayName;
        List<String> loreLines = new ArrayList<String>();

        // Stats section
        if (!stats.isEmpty() || reforge != null) {
            for (StatType type : StatType.values()) {
                int base = stats.containsKey(type) ? stats.get(type) : 0;
                int bonus = (reforge != null && reforge.getBonuses().containsKey(type)) ? reforge.getBonuses().get(type) : 0;
                int total = base + bonus;
                if (total != 0) {
                    String line = type.formatLine(total);
                    if (bonus != 0) {
                        line += " &9(" + reforge.getDisplayName() + " +" + bonus + ")";
                    }
                    loreLines.add(line);
                }
            }
            loreLines.add("");
        }

        // Ability section
        if (!abilityLore.isEmpty()) {
            loreLines.addAll(abilityLore);
            loreLines.add("");
        }

        // Extra description lore
        if (!extraLore.isEmpty()) {
            loreLines.addAll(extraLore);
            loreLines.add("");
        }

        // Reforgeable note (authentic Hypixel detail)
        if (isReforgeable() && reforge == null) {
            loreLines.add("&8This item can be reforged!");
        }

        // Rarity footer
        loreLines.add(rarity.formatFooter(category));

        ItemBuilder builder = new ItemBuilder(material, Math.max(1, amount), data)
                .name(title)
                .lore(loreLines)
                .glow(glowing && vanillaEnchants.isEmpty())
                .unbreakable(unbreakable)
                .leatherColor(leatherColor)
                .tag("sb_id", id);

        if (reforge != null) {
            builder.tag("sb_reforge", reforge.name());
        }

        ItemStack stack = builder.build();
        if (!vanillaEnchants.isEmpty()) {
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                for (Map.Entry<Enchantment, Integer> e : vanillaEnchants.entrySet()) {
                    meta.addEnchant(e.getKey(), e.getValue(), true);
                }
                stack.setItemMeta(meta);
            }
        }
        return stack;
    }

    public String getFormattedName() {
        return ColorUtil.color(rarity.getColorCode() + displayName);
    }
}
