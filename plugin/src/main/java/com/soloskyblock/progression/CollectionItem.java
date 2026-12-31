package com.soloskyblock.progression;

import org.bukkit.Material;

/**
 * Definition of one collectable item in a collection category.
 */
public final class CollectionItem {

    private final String key;
    private final String displayName;
    private final CollectionCategory category;
    private final Material material;
    private final int data;
    private final boolean trackable;

    public CollectionItem(String key, String displayName, CollectionCategory category,
                          Material material, int data, boolean trackable) {
        this.key = key;
        this.displayName = displayName;
        this.category = category;
        this.material = material;
        this.data = data;
        this.trackable = trackable;
    }

    public String getKey() {
        return key;
    }

    public String getDisplayName() {
        return displayName;
    }

    public CollectionCategory getCategory() {
        return category;
    }

    public Material getMaterial() {
        return material;
    }

    public int getData() {
        return data;
    }

    /** False for placeholder entries (e.g. Boss collections) with no gameplay source yet. */
    public boolean isTrackable() {
        return trackable;
    }

    public String getItemLookupKey() {
        return material.name() + ":" + data;
    }
}
