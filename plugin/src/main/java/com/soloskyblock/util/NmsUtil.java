package com.soloskyblock.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Safe reflection utilities for 1.8.8 / 1.8.9 servers (Spigot, PaperSpigot, TacoSpigot, PandaSpigot).
 * Falls back gracefully without throwing errors if a server fork uses a different package or API.
 */
public final class NmsUtil {

    private static final String NMS_VERSION;
    private static boolean actionBarSupported;
    private static Method getHandleMethod;
    private static Field playerConnectionField;
    private static Method sendPacketMethod;
    private static Method chatSerializerMethod;
    private static Constructor<?> chatPacketConstructor;
    private static boolean titleSupported;
    private static Constructor<?> titlePacketConstructor;
    private static Object titleEnumTitle;
    private static Object titleEnumSubtitle;
    private static Object titleEnumTimes;
    private static Constructor<?> titleTimesConstructor;

    private static boolean skullProfileSupported;
    private static Class<?> gameProfileClass;
    private static Constructor<?> gameProfileConstructor;
    private static Class<?> propertyClass;
    private static Constructor<?> propertyConstructor;
    private static Method getPropertiesMethod;
    private static Method propertiesPutMethod;

    static {
        String pkg = "";
        try {
            if (Bukkit.getServer() != null) {
                pkg = Bukkit.getServer().getClass().getPackage().getName();
            }
        } catch (Throwable ignored) {
        }
        String[] parts = pkg.split("\\.");
        NMS_VERSION = parts.length >= 4 ? parts[3] : "";
        initPackets();
        initSkullProfile();
    }

    private NmsUtil() {
    }

    private static Class<?> nmsClass(String name) throws ClassNotFoundException {
        return Class.forName("net.minecraft.server." + NMS_VERSION + "." + name);
    }

    private static Class<?> obcClass(String name) throws ClassNotFoundException {
        return Class.forName("org.bukkit.craftbukkit." + NMS_VERSION + "." + name);
    }

    private static void initPackets() {
        if (NMS_VERSION.isEmpty()) {
            return;
        }
        try {
            Class<?> craftPlayer = obcClass("entity.CraftPlayer");
            getHandleMethod = craftPlayer.getMethod("getHandle");

            Class<?> entityPlayer = nmsClass("EntityPlayer");
            playerConnectionField = entityPlayer.getField("playerConnection");

            Class<?> playerConnection = nmsClass("PlayerConnection");
            Class<?> packetClass = nmsClass("Packet");
            sendPacketMethod = playerConnection.getMethod("sendPacket", packetClass);

            Class<?> iChatBaseComponent = nmsClass("IChatBaseComponent");
            Class<?> chatSerializer = nmsClass("IChatBaseComponent$ChatSerializer");
            chatSerializerMethod = chatSerializer.getMethod("a", String.class);

            Class<?> chatPacket = nmsClass("PacketPlayOutChat");
            chatPacketConstructor = chatPacket.getConstructor(iChatBaseComponent, byte.class);
            actionBarSupported = true;
        } catch (Throwable ignored) {
            actionBarSupported = false;
        }

        try {
            Class<?> iChatBaseComponent = nmsClass("IChatBaseComponent");
            Class<?> titlePacket = nmsClass("PacketPlayOutTitle");
            Class<?> enumTitleAction = nmsClass("PacketPlayOutTitle$EnumTitleAction");
            titlePacketConstructor = titlePacket.getConstructor(enumTitleAction, iChatBaseComponent);
            titleTimesConstructor = titlePacket.getConstructor(int.class, int.class, int.class);
            titleEnumTitle = Enum.valueOf(enumTitleAction.asSubclass(Enum.class), "TITLE");
            titleEnumSubtitle = Enum.valueOf(enumTitleAction.asSubclass(Enum.class), "SUBTITLE");
            titleEnumTimes = Enum.valueOf(enumTitleAction.asSubclass(Enum.class), "TIMES");
            titleSupported = true;
        } catch (Throwable ignored) {
            titleSupported = false;
        }
    }

    private static void initSkullProfile() {
        try {
            gameProfileClass = Class.forName("com.mojang.authlib.GameProfile");
            gameProfileConstructor = gameProfileClass.getConstructor(UUID.class, String.class);
            propertyClass = Class.forName("com.mojang.authlib.properties.Property");
            propertyConstructor = propertyClass.getConstructor(String.class, String.class);
            getPropertiesMethod = gameProfileClass.getMethod("getProperties");
            Class<?> propertyMapClass = Class.forName("com.mojang.authlib.properties.PropertyMap");
            propertiesPutMethod = propertyMapClass.getMethod("put", Object.class, Object.class);
            skullProfileSupported = true;
        } catch (Throwable ignored) {
            skullProfileSupported = false;
        }
    }

    public static void sendActionBar(Player player, String message) {
        if (player == null || !player.isOnline() || !actionBarSupported) {
            return;
        }
        try {
            String json = "{\"text\":\"" + escapeJson(message) + "\"}";
            Object component = chatSerializerMethod.invoke(null, json);
            Object packet = chatPacketConstructor.newInstance(component, (byte) 2);
            Object handle = getHandleMethod.invoke(player);
            Object connection = playerConnectionField.get(handle);
            sendPacketMethod.invoke(connection, packet);
        } catch (Throwable ignored) {
        }
    }

    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        if (player == null || !player.isOnline()) {
            return;
        }
        if (!titleSupported) {
            if (title != null && !title.isEmpty()) {
                player.sendMessage(title);
            }
            if (subtitle != null && !subtitle.isEmpty()) {
                player.sendMessage(subtitle);
            }
            return;
        }
        try {
            Object handle = getHandleMethod.invoke(player);
            Object connection = playerConnectionField.get(handle);
            Object timesPacket = titleTimesConstructor.newInstance(fadeIn, stay, fadeOut);
            sendPacketMethod.invoke(connection, timesPacket);
            if (title != null) {
                Object titleComp = chatSerializerMethod.invoke(null, "{\"text\":\"" + escapeJson(title) + "\"}");
                sendPacketMethod.invoke(connection, titlePacketConstructor.newInstance(titleEnumTitle, titleComp));
            }
            if (subtitle != null) {
                Object subComp = chatSerializerMethod.invoke(null, "{\"text\":\"" + escapeJson(subtitle) + "\"}");
                sendPacketMethod.invoke(connection, titlePacketConstructor.newInstance(titleEnumSubtitle, subComp));
            }
        } catch (Throwable ignored) {
        }
    }

    public static void setUnbreakable(ItemMeta meta, boolean unbreakable) {
        if (meta == null) {
            return;
        }
        try {
            // Standard Spigot 1.8.8 API
            meta.spigot().setUnbreakable(unbreakable);
        } catch (Throwable ignored) {
            // Pure CraftBukkit fallback: ignore safely
        }
    }

    public static void applySkullTexture(SkullMeta meta, String base64Texture) {
        if (meta == null || base64Texture == null || base64Texture.isEmpty() || !skullProfileSupported) {
            return;
        }
        try {
            Object profile = gameProfileConstructor.newInstance(UUID.nameUUIDFromBytes(base64Texture.getBytes()), "SBHead");
            Object props = getPropertiesMethod.invoke(profile);
            Object property = propertyConstructor.newInstance("textures", base64Texture);
            propertiesPutMethod.invoke(props, "textures", property);
            Field profileField = meta.getClass().getDeclaredField("profile");
            profileField.setAccessible(true);
            profileField.set(meta, profile);
        } catch (Throwable ignored) {
        }
    }

    public static void playEffectSafe(Location loc, String effectName, int data) {
        if (loc == null || loc.getWorld() == null) {
            return;
        }
        try {
            org.bukkit.Effect effect = org.bukkit.Effect.valueOf(effectName);
            loc.getWorld().playEffect(loc, effect, data);
        } catch (Throwable ignored) {
        }
    }

    public static void playSoundSafe(Player player, String soundName, float volume, float pitch) {
        if (player == null) {
            return;
        }
        try {
            org.bukkit.Sound sound = org.bukkit.Sound.valueOf(soundName);
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (Throwable ignored) {
        }
    }

    public static void playSoundSafe(Location loc, String soundName, float volume, float pitch) {
        if (loc == null || loc.getWorld() == null) {
            return;
        }
        try {
            org.bukkit.Sound sound = org.bukkit.Sound.valueOf(soundName);
            loc.getWorld().playSound(loc, sound, volume, pitch);
        } catch (Throwable ignored) {
        }
    }

    public static String getNmsVersion() {
        return NMS_VERSION;
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
