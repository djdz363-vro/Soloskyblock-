package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.CollectionGUI;
import com.soloskyblock.gui.ProgressionMenuGUI;
import com.soloskyblock.gui.RecipeBookGUI;
import com.soloskyblock.gui.ShopGUI;
import com.soloskyblock.gui.SkillsGUI;
import com.soloskyblock.gui.SkyblockMenuGUI;
import com.soloskyblock.gui.StorageGUI;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.item.ReforgeGUI;
import com.soloskyblock.progression.SkillType;
import com.soloskyblock.progression.WarpCatalog;
import com.soloskyblock.util.ColorUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Existing convenience commands plus Phase 1 progression screens. */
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
        } else if (name.equals("skills")) {
            if (args.length > 0) {
                SkillType skill = SkillType.fromString(args[0]);
                if (skill == null) {
                    player.sendMessage(ColorUtil.color("&cUnknown skill. Usage: /skills [skill]"));
                } else {
                    SkillsGUI.openDetail(plugin, player, skill);
                }
            } else {
                SkillsGUI.open(plugin, player);
            }
        } else if (name.equals("collection")) {
            CollectionGUI.open(plugin, player);
        } else if (name.equals("recipes")) {
            RecipeBookGUI.open(plugin, player);
        } else if (name.equals("warp")) {
            if (args.length == 0) {
                ProgressionMenuGUI.openFastTravel(plugin, player);
                return true;
            }
            WarpCatalog.Warp warp = WarpCatalog.resolve(args[0]);
            if (warp == null) {
                player.sendMessage(ColorUtil.color("&cUnknown warp: &f" + args[0]));
                player.sendMessage(ColorUtil.color("&7Use /warp to browse available destinations."));
            } else if ("is".equals(warp.getId())) {
                plugin.getIslandManager().teleportHome(player);
            } else if (!warp.isAvailable()) {
                player.sendMessage(ColorUtil.color("&cWarp not unlocked! &7" + warp.getDisplayName()
                        + " is not available on this server yet."));
            } else {
                player.sendMessage(ColorUtil.color("&cNo world/server destination is configured for that warp yet."));
            }
        } else if (name.equals("storage")) {
            StorageGUI.openMenu(plugin, player);
        } else if (name.equals("bags")) {
            ProgressionMenuGUI.openBags(plugin, player);
        } else if (name.equals("pets")) {
            ProgressionMenuGUI.openPets(plugin, player);
        } else if (name.equals("profiles")) {
            ProgressionMenuGUI.openProfiles(plugin, player);
        } else if (name.equals("viewsettings")) {
            ProgressionMenuGUI.openSettings(plugin, player);
        } else if (name.equals("quests")) {
            ProgressionMenuGUI.openQuests(plugin, player);
        }
        return true;
    }
}
