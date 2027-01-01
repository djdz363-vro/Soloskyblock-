package com.soloskyblock.item;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * Uses 1.8's relative-rotation teleport flags to preserve the player's camera.
 * The CraftBukkit PlayerConnection method fires PlayerTeleportEvent itself,
 * including plugin cancellation. If the NMS signature is unavailable, normal
 * Bukkit teleportation is used as a compatible fallback.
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

        try {
            // On CraftBukkit/Spigot 1.8 this method dispatches PlayerTeleportEvent
            // internally, so do not fire a second event here.
            move.invoke(connection, requested.getX(), requested.getY(), requested.getZ(),
                    0.0f, 0.0f, flags);
        } catch (Exception failedMove) {
            return false;
        }

        Location actual = player.getLocation();
        // A cancelled teleport leaves the server-side player at the old
        // position. Compare against the origin, not the destination: the
        // destination may be several blocks away.
        return actual.getWorld() == from.getWorld()
                && actual.distanceSquared(from) > 1.0E-4;
    }
}
