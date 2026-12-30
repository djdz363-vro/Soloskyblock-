package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.economy.BankMath;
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
 * Handles /sbitem, /minion, and /coins commands.
 */
public class AdminCommand implements CommandExecutor {

    private final SoloSkyblockPlugin plugin;

    public AdminCommand(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase();
        if (name.equals("sbitem")) {
            return handleGiveItem(sender, args);
        }
        if (name.equals("minion")) {
            return handleGiveMinion(sender, args);
        }
        if (name.equals("coins")) {
            return handleCoins(sender, args);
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

    private boolean handleCoins(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("balance") || args[0].equalsIgnoreCase("bal")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Usage: /coins <balance|deposit|withdraw> [amount] | /coins <give|take|set> <amount> <player>");
                return true;
            }
            Player p = (Player) sender;
            IslandData data = plugin.getIslandManager().getOrCreateIsland(p);
            plugin.applyPendingBankInterest(p, data);
            p.sendMessage(ColorUtil.color("&6Purse: &e" + ColorUtil.formatCoins(data.getCoins())
                    + " coins &7| &6Bank: &e" + ColorUtil.formatCoins(data.getBankCoins()) + " coins"));
            return true;
        }
        String lowerAction = args[0].toLowerCase();
        if (lowerAction.equals("deposit") || lowerAction.equals("withdraw")) {
            return handleBankMove(sender, args, lowerAction.equals("deposit"));
        }
        if (!sender.hasPermission("soloskyblock.admin")) {
            sender.sendMessage(ColorUtil.color("&cYou do not have permission to modify coins."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ColorUtil.color("&eUsage: /coins <give|take|set> <amount> [player]"));
            return true;
        }
        String action = args[0].toLowerCase();
        double amount;
        try {
            amount = Math.max(0.0, Double.parseDouble(args[1]));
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
        if (action.equals("give") || action.equals("add")) {
            data.addCoins(amount);
            sender.sendMessage(ColorUtil.color("&aAdded &6" + ColorUtil.formatCoins(amount) + " coins &ato &f" + target.getName() + "&a."));
        } else if (action.equals("take") || action.equals("remove")) {
            data.setCoins(data.getCoins() - amount);
            sender.sendMessage(ColorUtil.color("&aRemoved &6" + ColorUtil.formatCoins(amount) + " coins &afrom &f" + target.getName() + "&a."));
        } else if (action.equals("set")) {
            data.setCoins(amount);
            sender.sendMessage(ColorUtil.color("&aSet &f" + target.getName() + "&a's purse to &6" + ColorUtil.formatCoins(amount) + " coins&a."));
        } else {
            sender.sendMessage(ColorUtil.color("&eUsage: /coins <balance|deposit|withdraw|give|take|set> [amount] [player]"));
            return true;
        }
        plugin.getIslandManager().save();
        return true;
    }

    private boolean handleBankMove(CommandSender sender, String[] args, boolean deposit) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Usage: /coins <deposit|withdraw> <amount|percent%|all>");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ColorUtil.color("&eUsage: /coins <" + (deposit ? "deposit" : "withdraw")
                    + "> <amount|25%|50%|all>"));
            return true;
        }
        Player p = (Player) sender;
        IslandData data = plugin.getIslandManager().getOrCreateIsland(p);
        plugin.applyPendingBankInterest(p, data);
        double source = deposit ? data.getCoins() : data.getBankCoins();
        double amount = BankMath.parseAmountToken(args[1], source);
        if (amount < 0) {
            sender.sendMessage(ColorUtil.color("&cInvalid amount. Use a number, a percent like &e50%&c, or &eall&c."));
            return true;
        }
        if (amount <= 0) {
            sender.sendMessage(ColorUtil.color(deposit
                    ? "&cYour Purse is empty - nothing to deposit."
                    : "&cYour Bank is empty - nothing to withdraw."));
            return true;
        }
        if (deposit) {
            data.setBankCoins(data.getBankCoins() + amount);
            data.setCoins(data.getCoins() - amount);
            sender.sendMessage(ColorUtil.color("&aDeposited &6" + ColorUtil.formatCoins(amount)
                    + " coins &ainto your Bank! &7Bank: &6" + ColorUtil.formatCoins(data.getBankCoins())));
        } else {
            data.addCoins(amount);
            data.setBankCoins(data.getBankCoins() - amount);
            sender.sendMessage(ColorUtil.color("&aWithdrew &6" + ColorUtil.formatCoins(amount)
                    + " coins &afrom your Bank! &7Bank: &6" + ColorUtil.formatCoins(data.getBankCoins())));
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
        if (!overflow.isEmpty()) {
            player.getWorld().dropItemNaturally(player.getLocation(), stack);
        }
    }
}
