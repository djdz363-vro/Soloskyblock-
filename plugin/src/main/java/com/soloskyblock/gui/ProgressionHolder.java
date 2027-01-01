package com.soloskyblock.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Shared InventoryHolder for all new Phase 1 progression menus.
 */
public class ProgressionHolder implements InventoryHolder {

    public enum Screen {
        SKILLS, SKILL_DETAIL,
        COLLECTION, COLLECTION_CATEGORY,
        RECIPE_BOOK,
        LEVELING, QUESTS, CALENDAR,
        FAST_TRAVEL, BAGS, PETS, PROFILES,
        SETTINGS, PERSONAL_SETTINGS, ISLAND_MANAGEMENT,
        STORAGE, STORAGE_PAGE
    }

    private final Screen screen;
    private final String context;
    private final int page;
    private Inventory inventory;

    public ProgressionHolder(Screen screen) {
        this(screen, null, 0);
    }

    public ProgressionHolder(Screen screen, String context) {
        this(screen, context, 0);
    }

    public ProgressionHolder(Screen screen, String context, int page) {
        this.screen = screen;
        this.context = context;
        this.page = page;
    }

    public Screen getScreen() {
        return screen;
    }

    public String getContext() {
        return context;
    }

    public int getPage() {
        return page;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
