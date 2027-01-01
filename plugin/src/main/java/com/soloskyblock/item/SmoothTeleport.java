package com.soloskyblock.item;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * Uses 1.8's relative-rotation teleport flags to preserve the player's camera.
 * A Bukkit PlayerTeleportEvent is fired first so protection plugins can cancel
 * the move. If the expected 1.8 NMS method is unavailable, normal Bukkit
 * teleportation is used as a compatible fallback.
 */
final class SmoothTeleport {
    private SmoothTeleport() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static boolean teleport(Player player, double x, double y, double z) {
        Location from = player.getLocation();
        Location requested = new Location(
                from.getWorld(), x, y, z, from.getYaw(), from.getPitch());

        Object connection;
        Method move;
        Set<Object> flags = new HashSet<Object>();
        try {
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            connection = handle.getClass().getField("playerConnection").get(handle);
            Class flagType = Class.forName(handle.getClass().getPackage().getName()
                    + ".PacketPlayOutPosition$EnumPlayerTeleportFlags");
            flags.add(Enum.valueOf(flagType, "Y_ROT"));
            flags.add(Enum.valueOf(flagType, "X_ROT"));
            move = connection.getClass().getMethod("a", double.class, double.class,
                    double.class, float.class, float.class, Set.class);
        } catch (Exception unsupportedNms) {
            return player.teleport(requested);
        }

        PlayerTeleportEvent event = new PlayerTeleportEvent(player, from, requested);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        Location destination = event.getTo();
        if (destination == null || destination.getWorld() != from.getWorld()) {
            return false;
        }
        // Do not silently bypass a plugin that intentionally changed the target
        // or camera orientation; the caller will refund the ability mana.
        if (destination.distanceSquared(requested) > 1.0E-8
                || Math.abs(destination.getYaw() - requested.getYaw()) > 1.0E-4
                || Math.abs(destination.getPitch() - requested.getPitch()) > 1.0E-4) {
            return false;
        }

        try {
            move.invoke(connection, destination.getX(), destination.getY(), destination.getZ(),
                    0.0f, 0.0f, flags);
        } catch (Exception failedMove) {
            return false;
        }

        Location actual = player.getLocation();
        return actual.getWorld() == destination.getWorld()
                && actual.distanceSquared(destination) <= 1.0E-4;
    }
}
