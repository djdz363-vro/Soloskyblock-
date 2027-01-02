package com.soloskyblock.util;

import com.soloskyblock.SoloSkyblockPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Asks for text with the vanilla sign editor, using a temporary sign in empty air. */
public final class SignInput implements Listener {

    public interface Callback {
        void accept(String text);
    }

    private static final class Request {
        Block block;
        Callback callback;
    }

    private final SoloSkyblockPlugin plugin;
    private final Map<UUID, Request> requests = new HashMap<UUID, Request>();

    public SignInput(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    /** Closes the current menu, then opens the sign. The first line is the answer. */
    public void ask(final Player player, final String label, final Callback callback) {
        remove(player.getUniqueId());
        player.closeInventory();
        Block block = null;
        for (int up = 3; up <= 20 && block == null; up++) {
            Block candidate = player.getLocation().getBlock().getRelative(0, up, 0);
            if (candidate.getY() < 255 && candidate.getType() == Material.AIR) block = candidate;
        }
        if (block == null) {
            player.sendMessage(ColorUtil.color("&cNo free space above you to open the sign."));
            return;
        }
        final Request request = new Request();
        request.block = block;
        request.callback = callback;
        requests.put(player.getUniqueId(), request);
        block.setType(Material.SIGN_POST, false);
        Sign sign = (Sign) block.getState();
        sign.setLine(1, "^^^^^^^^^^");
        sign.setLine(2, label);
        sign.update(true, false);

        final UUID id = player.getUniqueId();
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                if (requests.get(id) == request && player.isOnline()) open(player, request.block);
            }
        }, 3L);
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                if (requests.get(id) == request) remove(id);
            }
        }, 20L * 60L);
    }

    private void open(Player player, Block block) {
        try {
            String nms = "net.minecraft.server." + player.getClass().getName().split("\\.")[3];
            Object world = block.getWorld().getClass().getMethod("getHandle").invoke(block.getWorld());
            Class<?> positionClass = Class.forName(nms + ".BlockPosition");
            Object position = positionClass.getConstructor(int.class, int.class, int.class)
                    .newInstance(block.getX(), block.getY(), block.getZ());
            Object tile = world.getClass().getMethod("getTileEntity", positionClass).invoke(world, position);
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            handle.getClass().getMethod("openSign", Class.forName(nms + ".TileEntitySign")).invoke(handle, tile);
        } catch (Exception ex) {
            plugin.getLogger().warning("Could not open sign editor: " + ex);
            remove(player.getUniqueId());
            player.sendMessage(ColorUtil.color("&cCould not open the sign editor."));
        }
    }

    private void remove(UUID id) {
        Request request = requests.remove(id);
        if (request != null && request.block.getType() == Material.SIGN_POST) {
            request.block.setType(Material.AIR, false);
        }
    }

    public void removeAll() {
        for (UUID id : new ArrayList<UUID>(requests.keySet())) remove(id);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onSign(SignChangeEvent event) {
        final Player player = event.getPlayer();
        final Request request = requests.get(player.getUniqueId());
        if (request == null || !request.block.equals(event.getBlock())) return;
        final String text = event.getLine(0) == null ? "" : event.getLine(0).trim();
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                remove(player.getUniqueId());
                if (player.isOnline()) request.callback.accept(text);
            }
        });
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        for (Request request : requests.values()) {
            if (request.block.equals(event.getBlock())) event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remove(event.getPlayer().getUniqueId());
    }

    /** Reads 2500, -40, 10k, 2.5m or 1b. Returns NaN if it is not a number. */
    public static double parseNumber(String raw) {
        String value = raw.trim().toLowerCase(Locale.US).replace(",", "");
        double multiplier = 1.0;
        if (value.endsWith("k")) multiplier = 1.0e3;
        else if (value.endsWith("m")) multiplier = 1.0e6;
        else if (value.endsWith("b")) multiplier = 1.0e9;
        if (multiplier != 1.0) value = value.substring(0, value.length() - 1);
        try {
            double number = Double.parseDouble(value) * multiplier;
            return Double.isNaN(number) || Double.isInfinite(number) ? Double.NaN : number;
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }
}
