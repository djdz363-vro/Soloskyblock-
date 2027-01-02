package com.soloskyblock.util;

import org.bukkit.entity.Entity;

/** Turns a mob's AI off on Spigot/Paper 1.8.8 (the 1.8 API has no setAI). */
public final class NoAi {
    private NoAi() {
    }

    public static void freeze(Entity entity) {
        try {
            Object handle = entity.getClass().getMethod("getHandle").invoke(entity);
            String nms = "net.minecraft.server." + entity.getClass().getName().split("\\.")[3];
            Class<?> tagClass = Class.forName(nms + ".NBTTagCompound");
            Object tag = tagClass.newInstance();
            handle.getClass().getMethod("c", tagClass).invoke(handle, tag);
            Object current = tagClass.getMethod("getByte", String.class).invoke(tag, "NoAI");
            if (((Byte) current).byteValue() == 1) return;
            tagClass.getMethod("setByte", String.class, byte.class).invoke(tag, "NoAI", (byte) 1);
            handle.getClass().getMethod("f", tagClass).invoke(handle, tag);
        } catch (Exception ex) {
            org.bukkit.Bukkit.getLogger().warning("Could not disable AI: " + ex);
        }
    }
}
