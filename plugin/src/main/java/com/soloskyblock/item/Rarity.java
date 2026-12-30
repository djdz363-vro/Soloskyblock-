package com.soloskyblock.item;


import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;
/**
 * Hypixel Skyblock item rarities and color codes.
 */
public enum Rarity {
    COMMON("&f", "COMMON"),
    UNCOMMON("&a", "UNCOMMON"),
    RARE("&9", "RARE"),
    EPIC("&5", "EPIC"),
    LEGENDARY("&6", "LEGENDARY"),
    MYTHIC("&d", "MYTHIC"),
    SPECIAL("&c", "SPECIAL");

    private final String colorCode;
    private final String label;

    Rarity(String colorCode, String label) {
        this.colorCode = colorCode;
        this.label = label;
    }

    public String getColorCode() {
        return colorCode;
    }

    public String getLabel() {
        return label;
    }

    public String formatFooter(String category) {
        if (category == null || category.isEmpty()) {
            return colorCode + "&l" + label;
        }
        return colorCode + "&l" + label + " " + category.toUpperCase();
    }

    /**
     * Adds the default COMMON footer to generic vanilla items. Items registered
     * by SoloSkyblock keep the rarity explicitly defined by their item template.
     */
    public static ItemStack applyDefaultCommon(ItemStack item) {
        if (item == null || item.getType() == Material.AIR
                || ItemTagUtil.getSkyblockId(item) != null) {
            return item;
        }
        String current = ItemTagUtil.getTag(item, "sb_rarity");
        if (current != null && !current.isEmpty()) {
            return item;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        List<String> lore = meta.hasLore()
                ? new ArrayList<String>(meta.getLore()) : new ArrayList<String>();
        String footer = "\u00A7f\u00A7lCOMMON";
        if (lore.isEmpty() || !footer.equals(lore.get(lore.size() - 1))) {
            if (!lore.isEmpty() && !lore.get(lore.size() - 1).isEmpty()) {
                lore.add("");
            }
            lore.add(footer);
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        ItemTagUtil.setTag(item, "sb_rarity", "COMMON");
        return item;
    }

}
