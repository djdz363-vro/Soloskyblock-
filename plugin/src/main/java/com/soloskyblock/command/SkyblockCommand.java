package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.ShopGUI;
import com.soloskyblock.gui.SkyblockMenuGUI;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.item.ReforgeGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Handles /sbmenu, /craft, /shop, and /reforge commands.
 */
public class SkyblockCommand implements CommandExecutor {

    private final SoloSkyblockPlugin plugin;

    public SkyblockCommand(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        Player player = (Player) sender;
        String name = command.getName().toLowerCase();

        if (name.equals("sbmenu")) {
            IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
            SkyblockMenuGUI.open(plugin, player, island);
        } else if (name.equals("craft")) {
            player.openWorkbench(null, true);
        } else if (name.equals("shop")) {
            ShopGUI.open(plugin, player);
        } else if (name.equals("reforge")) {
            ReforgeGUI.open(plugin, player);
        }
        return true;
    }
}
