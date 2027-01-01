package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.gui.AdminGUI;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.minion.MinionMath;
import com.soloskyblock.minion.MinionType;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.RomanNumeral;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * Handles /sbitem, /minion, and /sbcoins commands.
 */
public class AdminCommand implements CommandExecutor {

    private final SoloSkyblockPlugin plugin;

    public AdminCommand(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase();
        if (name.equals("sbadmin")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("This command can only be used by a player.");
                return true;
            }
            if (!sender.hasPermission("soloskyblock.admin")) {
                sender.sendMessage(ColorUtil.color("&cYou do not have permission to use the admin menu."));
                return true;
            }
            AdminGUI.open((Player) sender);
            return true;
        }
        if (name.equals("sbitem")) {
            return handleGiveItem(sender, args);
        }
        if (name.equals("minion")) {
            return handleGiveMinion(sender, args);
        }
        if (name.equals("sbcoins")) {
            return handleAdminCoins(sender, args);
        }
        return false;
    }

    private boolean handleGiveItem(CommandSender sender, String[] args) {
        if (!sender.hasPermission("soloskyblock.admin")) {
            sender.sendMessage(ColorUtil.color("&cYou do not have permission to use this command."));
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(ColorUtil.color("&eUsage: /sbitem <item_id> [amount] [player]"));
            sender.sendMessage(ColorUtil.color("&7Items: &f" + String.join(", ", plugin.getItemRegistry().getAllIds())));
            return true;
        }
        String id = args[0].toLowerCase();
        int amount = 1;
        if (args.length >= 2) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[1])));
            } catch (NumberFormatException ignored) {
                sender.sendMessage(ColorUtil.color("&cInvalid amount."));
                return true;
            }
        }
        Player target = resolveTarget(sender, args.length >= 3 ? args[2] : null);
        if (target == null) {
            sender.sendMessage(ColorUtil.color("&cPlayer not found."));
            return true;
        }
        ItemStack stack = plugin.getItemRegistry().createItem(id, amount);
        if (stack == null) {
            sender.sendMessage(ColorUtil.color("&cUnknown Skyblock item: &f" + id));
            return true;
        }
        giveOrDrop(target, stack);
        sender.sendMessage(ColorUtil.color("&aGave &e" + amount + "x " + stack.getItemMeta().getDisplayName() + " &ato &f" + target.getName() + "&a."));
        return true;
    }

    private boolean handleGiveMinion(CommandSender sender, String[] args) {
        if (!sender.hasPermission("soloskyblock.admin")) {
            sender.sendMessage(ColorUtil.color("&cYou do not have permission to use this command."));
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(ColorUtil.color("&eUsage: /minion <type> [tier] [player]"));
            sender.sendMessage(ColorUtil.color("&7Types: &fCOBBLESTONE, COAL, IRON, GOLD, DIAMOND, OAK, WHEAT"));
            return true;
        }
        MinionType type = MinionType.fromString(args[0]);
        if (type == null) {
            sender.sendMessage(ColorUtil.color("&cUnknown minion type: &f" + args[0]));
            return true;
        }
        int tier = 1;
        if (args.length >= 2) {
            try {
                tier = MinionMath.clampTier(Integer.parseInt(args[1]));
            } catch (NumberFormatException ignored) {
                sender.sendMessage(ColorUtil.color("&cTier must be between 1 and 11."));
                return true;
            }
        }
        Player target = resolveTarget(sender, args.length >= 3 ? args[2] : null);
        if (target == null) {
            sender.sendMessage(ColorUtil.color("&cPlayer not found."));
            return true;
        }
        ItemStack item = plugin.getMinionManager().createMinionItem(type, tier);
        giveOrDrop(target, item);
        sender.sendMessage(ColorUtil.color("&aGave &9" + type.getDisplayName() + " Minion "
                + RomanNumeral.toRoman(tier) + " &ato &f" + target.getName() + "&a."));
        return true;
    }

    private boolean handleAdminCoins(CommandSender sender, String[] args) {
        if (!sender.hasPermission("soloskyblock.admin")) {
            sender.sendMessage(ColorUtil.color("&cYou do not have permission to modify coins."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ColorUtil.color("&eUsage: /sbcoins <give|take|set> <amount> [player]"));
            return true;
        }

        String action = args[0].toLowerCase();
        if (!action.equals("give") && !action.equals("add")
                && !action.equals("take") && !action.equals("remove") && !action.equals("set")) {
            sender.sendMessage(ColorUtil.color("&eUsage: /sbcoins <give|take|set> <amount> [player]"));
            return true;
        }

        double amount;
        try {
            amount = Double.parseDouble(args[1]);
            if (!Double.isFinite(amount) || amount < 0.0) {
                throw new NumberFormatException("Amount must be finite and non-negative");
            }
        } catch (NumberFormatException ex) {
            sender.sendMessage(ColorUtil.color("&cInvalid coin amount."));
            return true;
        }

        Player target = resolveTarget(sender, args.length >= 3 ? args[2] : null);
        if (target == null) {
            sender.sendMessage(ColorUtil.color("&cPlayer not found."));
            return true;
        }

        IslandData data = plugin.getIslandManager().getOrCreateIsland(target);
        double currentPurse = data.getCoins();
        if (!Double.isFinite(currentPurse) || currentPurse < 0.0) {
            sender.sendMessage(ColorUtil.color("&cThe target player's Purse balance is invalid."));
            return true;
        }
        if (action.equals("give") || action.equals("add")) {
            if (!Double.isFinite(currentPurse + amount)) {
                sender.sendMessage(ColorUtil.color("&cThat amount would overflow the target player's Purse."));
                return true;
            }
            data.setCoins(currentPurse + amount);
            sender.sendMessage(ColorUtil.color("&aAdded &6" + ColorUtil.formatCoins(amount)
                    + " coins &ato &f" + target.getName() + "&a."));
        } else if (action.equals("take") || action.equals("remove")) {
            data.setCoins(data.getCoins() - amount);
            sender.sendMessage(ColorUtil.color("&aRemoved &6" + ColorUtil.formatCoins(amount)
                    + " coins &afrom &f" + target.getName() + "&a."));
        } else {
            data.setCoins(amount);
            sender.sendMessage(ColorUtil.color("&aSet &f" + target.getName()
                    + "&a's purse to &6" + ColorUtil.formatCoins(amount) + " coins&a."));
        }
        plugin.getIslandManager().save();
        return true;
    }

    private Player resolveTarget(CommandSender sender, String name) {
        if (name != null) {
            return Bukkit.getPlayerExact(name);
        }
        return (sender instanceof Player) ? (Player) sender : null;
    }

    private void giveOrDrop(Player player, ItemStack stack) {
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(stack);
        for (ItemStack remaining : overflow.values()) {
            if (remaining != null && remaining.getAmount() > 0) {
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
            }
        }
    }
}
