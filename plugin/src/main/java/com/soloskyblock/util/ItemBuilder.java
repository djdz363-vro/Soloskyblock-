package com.soloskyblock.util;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fluent ItemStack builder compatible with Spigot/PaperSpigot 1.8.8/1.8.9.
 */
public class ItemBuilder {

    private final Material material;
    private int amount = 1;
    private short durability = 0;
    private String name;
    private final List<String> lore = new ArrayList<String>();
    private boolean glowing = false;
    private boolean unbreakable = false;
    private boolean hideAllFlags = true;
    private Color leatherColor;
    private String skullOwner;
    private String skullTexture;
    private final Map<String, String> tags = new LinkedHashMap<String, String>();

    public ItemBuilder(Material material) {
        this.material = material;
    }

    public ItemBuilder(Material material, int amount) {
        this.material = material;
        this.amount = Math.max(1, amount);
    }

    public ItemBuilder(Material material, int amount, int data) {
        this.material = material;
        this.amount = Math.max(1, amount);
        this.durability = (short) data;
    }

    public ItemBuilder amount(int amount) {
        this.amount = Math.max(1, amount);
        return this;
    }

    public ItemBuilder data(int data) {
        this.durability = (short) data;
        return this;
    }

    public ItemBuilder name(String name) {
        this.name = ColorUtil.color(name);
        return this;
    }

    public ItemBuilder lore(String... lines) {
        if (lines != null) {
            for (String line : lines) {
                this.lore.add(ColorUtil.color(line));
            }
        }
        return this;
    }

    public ItemBuilder lore(List<String> lines) {
        if (lines != null) {
            for (String line : lines) {
                this.lore.add(ColorUtil.color(line));
            }
        }
        return this;
    }

    public ItemBuilder clearLore() {
        this.lore.clear();
        return this;
    }

    public ItemBuilder glow(boolean glowing) {
        this.glowing = glowing;
        return this;
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        this.unbreakable = unbreakable;
        return this;
    }

    public ItemBuilder hideFlags(boolean hide) {
        this.hideAllFlags = hide;
        return this;
    }

    public ItemBuilder leatherColor(Color color) {
        this.leatherColor = color;
        return this;
    }

    public ItemBuilder skullOwner(String owner) {
        this.skullOwner = owner;
        return this;
    }

    public ItemBuilder skullTexture(String base64) {
        this.skullTexture = base64;
        return this;
    }

    public ItemBuilder tag(String key, String value) {
        if (key != null && value != null) {
            this.tags.put(key, value);
        }
        return this;
    }

    public ItemStack build() {
        ItemStack stack = new ItemStack(material, amount, durability);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (name != null) {
                meta.setDisplayName(name);
            }
            if (!lore.isEmpty()) {
                meta.setLore(new ArrayList<String>(lore));
            }
            if (glowing) {
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
            }
            if (unbreakable) {
                NmsUtil.setUnbreakable(meta, true);
            }
            if (hideAllFlags) {
                meta.addItemFlags(ItemFlag.values());
            }
            if (leatherColor != null && meta instanceof LeatherArmorMeta) {
                ((LeatherArmorMeta) meta).setColor(leatherColor);
            }
            if (meta instanceof SkullMeta) {
                SkullMeta skullMeta = (SkullMeta) meta;
                if (skullOwner != null && !skullOwner.isEmpty()) {
                    skullMeta.setOwner(skullOwner);
                }
                if (skullTexture != null && !skullTexture.isEmpty()) {
                    NmsUtil.applySkullTexture(skullMeta, skullTexture);
                }
            }
            stack.setItemMeta(meta);
        }
        if (!tags.isEmpty()) {
            ItemTagUtil.setTags(stack, tags);
        }
        return stack;
    }

    public static ItemStack glassPane(int colorData) {
        return new ItemBuilder(Material.STAINED_GLASS_PANE, 1, colorData)
                .name("&r")
                .build();
    }

    public static ItemStack button(Material material, int data, String name, String... lore) {
        return new ItemBuilder(material, 1, data)
                .name(name)
                .lore(Arrays.asList(lore))
                .build();
    }
}
