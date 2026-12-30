package com.soloskyblock.command;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.economy.BankMath;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.gui.SkyblockMenuGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Player-facing Personal Bank command.
 *
 * /bank opens the bank interface. Optional subcommands provide quick balance,
 * deposit, and withdrawal actions similar to Hypixel SkyBlock.
 */
public class BankCommand implements CommandExecutor {

    private final SoloSkyblockPlugin plugin;

    public BankCommand(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }

        Player player = (Player) sender;
        if (args.length == 0) {
            openBank(player);
            return true;
        }

        String action = args[0].toLowerCase();
        if (action.equals("help")) {
            sendUsage(player);
            return true;
        }
        if (action.equals("balance") || action.equals("bal")) {
            showBalance(player);
            return true;
        }
        if (action.equals("deposit") || action.equals("withdraw")) {
            return handleTransfer(player, args, action.equals("deposit"));
        }

        sendUsage(player);
        return true;
    }

    private void openBank(Player player) {
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        SkyblockMenuGUI.openBank(plugin, player, island);
    }

    private void showBalance(Player player) {
        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
        plugin.applyPendingBankInterest(player, island);
        if (!validBalances(island)) {
            player.sendMessage(ColorUtil.color("&cYour coin data is invalid. Please contact an administrator."));
            return;
        }
        player.sendMessage(ColorUtil.color("&6Purse: &e" + ColorUtil.formatCoins(island.getCoins())
                + " coins &7| &6Bank: &e" + ColorUtil.formatCoins(island.getBankCoins())
                + " / " + ColorUtil.formatCoins(BankMath.MAX_BANK_BALANCE_COINS) + " coins"));
    }

    private boolean handleTransfer(Player player, String[] args, boolean deposit) {
        if (args.length != 2) {
            player.sendMessage(ColorUtil.color("&eUsage: /bank " + (deposit ? "deposit" : "withdraw")
                    + " <amount|percent%|all>"));
            return true;
        }

        IslandData island = plugin.getIslandManager().getOrCreateIsland(player);

        // Settle any matured interest before reading the balance used by this transaction.
        plugin.applyPendingBankInterest(player, island);
        if (!validBalances(island)) {
            player.sendMessage(ColorUtil.color("&cYour coin data is invalid. Please contact an administrator."));
            return true;
        }

        double available;
        if (deposit) {
            double capacity = BankMath.remainingBankCapacity(island.getBankCoins());
            if (capacity <= 0.0) {
                player.sendMessage(ColorUtil.color("&cYour Starter Bank is full (50,000,000 coins)."));
                return true;
            }
            available = Math.min(island.getCoins(), capacity);
        } else {
            available = island.getBankCoins();
        }

        if (!Double.isFinite(available) || available <= 0.0) {
            player.sendMessage(ColorUtil.color(deposit
                    ? "&cYour Purse is empty or your Bank has no available capacity."
                    : "&cYour Bank is empty - nothing to withdraw."));
            return true;
        }

        double amount = BankMath.parseAmountToken(args[1], available);
        if (amount < 0.0 || !Double.isFinite(amount)) {
            player.sendMessage(ColorUtil.color("&cInvalid amount. Use a number, K/M suffix, a percent like &e50%&c, or &eall&c."));
            return true;
        }
        if (amount <= 0.0) {
            player.sendMessage(ColorUtil.color("&cEnter an amount greater than zero."));
            return true;
        }

        if (!deposit && !Double.isFinite(island.getCoins() + amount)) {
            player.sendMessage(ColorUtil.color("&cYour Purse cannot safely hold that many coins."));
            return true;
        }

        if (deposit) {
            island.setBankCoins(island.getBankCoins() + amount);
            island.setCoins(island.getCoins() - amount);
            player.sendMessage(ColorUtil.color("&aDeposited &6" + ColorUtil.formatCoins(amount)
                    + " coins &ainto your Bank. &7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins())));
        } else {
            island.addCoins(amount);
            island.setBankCoins(island.getBankCoins() - amount);
            player.sendMessage(ColorUtil.color("&aWithdrew &6" + ColorUtil.formatCoins(amount)
                    + " coins &afrom your Bank. &7Bank: &6" + ColorUtil.formatCoins(island.getBankCoins())));
        }
        island.addBankHistoryEntry(new SimpleDateFormat("MMM d HH:mm", Locale.US).format(new Date())
                + " " + (deposit ? "Deposit +" : "Withdraw -") + ColorUtil.formatCoins(amount) + " coins");
        plugin.getIslandManager().save();
        return true;
    }

    private boolean validBalances(IslandData island) {
        return Double.isFinite(island.getCoins()) && island.getCoins() >= 0.0
                && Double.isFinite(island.getBankCoins()) && island.getBankCoins() >= 0.0;
    }

    private void sendUsage(Player player) {
        player.sendMessage(ColorUtil.color("&eBank commands:"));
        player.sendMessage(ColorUtil.color("&7/bank &f- Open your Personal Bank."));
        player.sendMessage(ColorUtil.color("&7/bank balance &f- View your Purse and Bank."));
        player.sendMessage(ColorUtil.color("&7/bank deposit <amount|percent%|all>"));
        player.sendMessage(ColorUtil.color("&7/bank withdraw <amount|percent%|all>"));
        player.sendMessage(ColorUtil.color("&7Amounts support K and M suffixes, e.g. 250k or 1.5m."));
    }
}
