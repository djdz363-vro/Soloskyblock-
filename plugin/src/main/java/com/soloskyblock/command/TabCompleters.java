package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.JerryGUI;
import com.soloskyblock.minion.MinionType;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tab completion for SoloSkyblock commands.
 */
public class TabCompleters implements TabCompleter {

    private static final List<String> ISLAND_SUBS = Arrays.asList(
            "home", "create", "reset", "setspawn", "biome", "info", "border", "jerry", "help"
    );
    private static final List<String> BANK_SUBS = Arrays.asList("balance", "deposit", "withdraw", "help");
    private static final List<String> ADMIN_COINS_SUBS = Arrays.asList("give", "take", "set");

    private final SoloSkyblockPlugin plugin;

    public TabCompleters(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String name = command.getName().toLowerCase();
        if (name.equals("island")) {
            if (args.length == 1) {
                return filter(ISLAND_SUBS, args[0]);
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("biome")) {
                List<String> biomes = new ArrayList<String>();
                for (Biome b : JerryGUI.AVAILABLE_BIOMES) {
                    biomes.add(b.name());
                }
                return filter(biomes, args[1]);
            }
        } else if (name.equals("sbitem") && args.length == 1) {
            return filter(new ArrayList<String>(plugin.getItemRegistry().getAllIds()), args[0]);
        } else if (name.equals("minion")) {
            if (args.length == 1) {
                List<String> types = new ArrayList<String>();
                for (MinionType t : MinionType.values()) {
                    types.add(t.name());
                }
                return filter(types, args[0]);
            }
            if (args.length == 2) {
                return filter(Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11"), args[1]);
            }
        } else if (name.equals("warp") && args.length == 1) {
            return filter(Arrays.asList("is", "hub", "dungeon_hub", "barn", "park", "gold", "dwarven", "hollows", "spider", "deep", "end", "garden", "nether"), args[0]);
        } else if (name.equals("bank") && args.length == 1) {
            return filter(BANK_SUBS, args[0]);
        } else if (name.equals("sbcoins") && args.length == 1) {
            return filter(ADMIN_COINS_SUBS, args[0]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> candidates, String prefix) {
        String low = prefix == null ? "" : prefix.toLowerCase();
        List<String> matches = new ArrayList<String>();
        for (String c : candidates) {
            if (c.toLowerCase().startsWith(low)) {
                matches.add(c);
            }
        }
        return matches;
    }
}
