package com.soloskyblock.item;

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
}
