package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.JerryGUI;
import com.soloskyblock.gui.SkyblockMenuGUI;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Handles /island (/is) commands for managing a player's Private Island.
 */
public class IslandCommand implements CommandExecutor {

    private final SoloSkyblockPlugin plugin;

    public IslandCommand(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        Player player = (Player) sender;
        if (args.length == 0 || args[0].equalsIgnoreCase("home") || args[0].equalsIgnoreCase("go") || args[0].equalsIgnoreCase("create")) {
            plugin.getIslandManager().teleportHome(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);

        if (sub.equals("reset")) {
            SkyblockMenuGUI.openResetConfirm(player, island);
            return true;
        }

        if (sub.equals("setspawn")) {
            Location loc = player.getLocation();
            if (!island.isWithinBounds(loc, plugin.getIslandManager().getIslandRadius())
                    || !plugin.getIslandManager().getIslandWorld().equals(loc.getWorld())) {
                player.sendMessage(ColorUtil.color("&cYou must stand on your own Private Island to set spawn!"));
                return true;
            }
            if (!plugin.getIslandManager().isSafeSpawnLocation(loc)) {
                player.sendMessage(ColorUtil.color(
                        "&cYour spawn needs clear space and a solid floor within 2 blocks below."));
                return true;
            }
            island.setSpawnOffsetX(loc.getX() - island.getCenterX());
            island.setSpawnOffsetY(loc.getY() - island.getBaseY());
            island.setSpawnOffsetZ(loc.getZ() - island.getCenterZ());
            island.setSpawnYaw(loc.getYaw());
            island.setSpawnPitch(loc.getPitch());
            plugin.getIslandManager().save();
            player.sendMessage(ColorUtil.color("&aIsland spawn updated to your current location!"));
            return true;
        }

        if (sub.equals("biome")) {
            if (args.length < 2) {
                JerryGUI.openBiomes(player, island);
                return true;
            }
            try {
                Biome biome = Biome.valueOf(args[1].toUpperCase());
                plugin.getIslandManager().setIslandBiome(island, biome);
                player.sendMessage(ColorUtil.color("&aIsland biome changed to &b" + biome.name() + "&a!"));
            } catch (IllegalArgumentException ex) {
                player.sendMessage(ColorUtil.color("&cUnknown biome! Try &e/is biome &cto pick from the menu."));
            }
            return true;
        }

        if (sub.equals("jerry")) {
            JerryGUI.open(plugin, player, island);
            return true;
        }

        if (sub.equals("border")) {
            showBorderParticles(player, island);
            int r = plugin.getIslandManager().getIslandRadius();
            player.sendMessage(ColorUtil.color("&eShowing your island border (&f" + (r * 2 + 1) + "x" + (r * 2 + 1) + "&e)."));
            return true;
        }

        if (sub.equals("info")) {
            int placed = plugin.getMinionManager().getMinionsByOwner(player.getUniqueId()).size();
            int max = plugin.getMinionManager().getMaxMinionSlots(player.getUniqueId());
            int r = plugin.getIslandManager().getIslandRadius();
            player.sendMessage(ColorUtil.color("&e&lPRIVATE ISLAND INFO"));
            player.sendMessage(ColorUtil.color("&7Owner: &a" + island.getOwnerDisplayName()));
            player.sendMessage(ColorUtil.color("&7Center: &f" + island.getCenterX() + ", " + island.getBaseY() + ", " + island.getCenterZ()));
            player.sendMessage(ColorUtil.color("&7Size: &f" + (r * 2 + 1) + "x" + (r * 2 + 1)));
            player.sendMessage(ColorUtil.color("&7Biome: &b" + island.getBiome().name()));
            player.sendMessage(ColorUtil.color("&7Time Mode: &6" + island.getTimeMode()));
            player.sendMessage(ColorUtil.color("&7Minions: &e" + placed + "&7/&e" + max));
            player.sendMessage(ColorUtil.color("&7Purse: &6" + ColorUtil.formatCoins(island.getCoins()) + " &7| Bank: &6" + ColorUtil.formatCoins(island.getBankCoins())));
            return true;
        }

        player.sendMessage(ColorUtil.color("&e&lISLAND COMMANDS"));
        player.sendMessage(ColorUtil.color("&e/is &7- Teleport to your Private Island"));
        player.sendMessage(ColorUtil.color("&e/is setspawn &7- Set your island spawn point"));
        player.sendMessage(ColorUtil.color("&e/is biome [name] &7- Change your island biome"));
        player.sendMessage(ColorUtil.color("&e/is jerry &7- Open Jerry's menu"));
        player.sendMessage(ColorUtil.color("&e/is border &7- Show island border particles"));
        player.sendMessage(ColorUtil.color("&e/is info &7- View island stats & info"));
        player.sendMessage(ColorUtil.color("&e/is reset &7- Reset your Private Island"));
        return true;
    }

    private void showBorderParticles(Player player, IslandData island) {
        World world = plugin.getIslandManager().getIslandWorld();
        if (world == null) return;
        int r = plugin.getIslandManager().getIslandRadius();
        int cx = island.getCenterX();
        int cz = island.getCenterZ();
        int y = player.getLocation().getBlockY();

        for (int i = -r; i <= r; i += 8) {
            world.playEffect(new Location(world, cx + i, y, cz - r), Effect.COLOURED_DUST, 0);
            world.playEffect(new Location(world, cx + i, y, cz + r), Effect.COLOURED_DUST, 0);
            world.playEffect(new Location(world, cx - r, y, cz + i), Effect.COLOURED_DUST, 0);
            world.playEffect(new Location(world, cx + r, y, cz + i), Effect.COLOURED_DUST, 0);
        }
    }
}
