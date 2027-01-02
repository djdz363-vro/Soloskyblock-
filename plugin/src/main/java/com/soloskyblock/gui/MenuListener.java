package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.economy.BankMath;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.item.ReforgeGUI;
import com.soloskyblock.minion.MinionData;
import com.soloskyblock.minion.MinionGUI;
import com.soloskyblock.minion.MinionGUI;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Centralized InventoryHolder-based GUI click router (zero fragile title string checks).
 */
public class MenuListener implements Listener {

    private final SoloSkyblockPlugin plugin;

    public MenuListener(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onGuiClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder == null || !(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (holder instanceof SkyblockMenuGUI.MenuHolder) {
            event.setCancelled(true);
            handleSkyblockMenu(player, (SkyblockMenuGUI.MenuHolder) holder, slot);
        } else if (holder instanceof JerryGUI.JerryHolder) {
            event.setCancelled(true);
            handleJerryMenu(player, (JerryGUI.JerryHolder) holder, slot);
        } else if (holder instanceof ShopGUI.ShopHolder) {
            event.setCancelled(true);
            handleShop(player, (ShopGUI.ShopHolder) holder, slot);
        } else if (holder instanceof RecipeViewerGUI.RecipeHolder) {
            event.setCancelled(true);
            handleRecipeViewer(player, (RecipeViewerGUI.RecipeHolder) holder, slot);
        } else if (holder instanceof ReforgeGUI.ReforgeHolder) {
            event.setCancelled(true);
            if (slot == ReforgeGUI.SLOT_ANVIL) {
                ReforgeGUI.handleReforge(plugin, player);
            } else if (slot == ReforgeGUI.SLOT_CLOSE) {
                player.closeInventory();
            }
        } else if (holder instanceof ProgressionHolder) {
            ProgressionHolder progressionHolder = (ProgressionHolder) holder;
            boolean storagePage = progressionHolder.getScreen() == ProgressionHolder.Screen.STORAGE_PAGE;
            // Storage page slots 0-44 are real inventory slots. Its navigation row is protected.
            if (!storagePage || (slot >= 45 && slot < 54)) {
                event.setCancelled(true);
            }
            ProgressionMenuGUI.handleClick(plugin, player, progressionHolder, slot);
        }
    }

    @EventHandler
    public void onProgressionInventoryClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof ProgressionHolder
                && ((ProgressionHolder) holder).getScreen() == ProgressionHolder.Screen.STORAGE_PAGE
                && event.getPlayer() instanceof Player) {
            StorageGUI.saveOpenPage(plugin, (Player) event.getPlayer(),
                    (ProgressionHolder) holder, event.getInventory());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGuiDrag(InventoryDragEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof ProgressionHolder) {
            ProgressionHolder progressionHolder = (ProgressionHolder) holder;
            if (progressionHolder.getScreen() != ProgressionHolder.Screen.STORAGE_PAGE) {
                event.setCancelled(true);
            } else {
                int topSize = event.getView().getTopInventory().getSize();
                for (Integer rawSlot : event.getRawSlots()) {
                    if (rawSlot != null && rawSlot >= 0 && rawSlot < topSize && rawSlot >= 45) {
                        event.setCancelled(true);
                        return;
                    }
                }
            }
            return;
        }
        if (holder instanceof SkyblockMenuGUI.MenuHolder
                || holder instanceof JerryGUI.JerryHolder
                || holder instanceof ShopGUI.ShopHolder
                || holder instanceof RecipeViewerGUI.RecipeHolder
                || holder instanceof ReforgeGUI.ReforgeHolder
                || holder instanceof MinionGUI.MinionHolder) {
            // Menu inventories are display/action surfaces, never storage.
            event.setCancelled(true);
        }
    }

    private void handleSkyblockMenu(Player player, SkyblockMenuGUI.MenuHolder holder, int slot) {
        IslandData island = holder.getIsland();
        if (!canAccessIsland(player, island)) {
            return;
        }
        switch (holder.getType()) {
            case MAIN:
                if (slot == 45) {
                    SkyblockMenuGUI.openIslandMenu(plugin, player, island);
                } else if (slot == 13) {
                    player.sendMessage(ColorUtil.color("&eYour SkyBlock Profile &7- use your profile item to review the stats shown in this menu."));
                } else if (slot == 19) {
                    SkillsGUI.open(plugin, player);
                } else if (slot == 20) {
                    CollectionGUI.open(plugin, player);
                } else if (slot == 21) {
                    RecipeBookGUI.open(plugin, player);
                } else if (slot == 22) {
                    ProgressionMenuGUI.openLeveling(plugin, player);
                } else if (slot == 23) {
                    ProgressionMenuGUI.openQuests(plugin, player);
                } else if (slot == 24) {
                    ProgressionMenuGUI.openCalendar(plugin, player);
                } else if (slot == 25) {
                    StorageGUI.openMenu(plugin, player);
                } else if (slot == 29) {
                    ProgressionMenuGUI.openBags(plugin, player);
                } else if (slot == 30) {
                    ProgressionMenuGUI.openPets(plugin, player);
                } else if (slot == 31) {
                    player.openWorkbench(null, true);
                } else if (slot == 32) {
                    player.sendMessage(ColorUtil.color("&cWardrobe storage is not available in this phase."));
                } else if (slot == 33) {
                    plugin.applyPendingBankInterest(player, island);
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 38) {
                    player.sendMessage(ColorUtil.color("&cJerry's Workshop event is not active on this server."));
                } else if (slot == 45) {
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 47) {
                    ProgressionMenuGUI.openFastTravel(plugin, player);
                } else if (slot == 48) {
                    ProgressionMenuGUI.openProfiles(plugin, player);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot == 50) {
                    ProgressionMenuGUI.openSettings(plugin, player);
                }
                break;

            case ISLAND:
                if (slot == 10) {
                    SkyblockMenuGUI.openMinionList(plugin, player, island);
                } else if (slot == 11) {
                    ShopGUI.open(plugin, player);
                } else if (slot == 12) {
                    ReforgeGUI.open(plugin, player);
                } else if (slot == 13) {
                    JerryGUI.open(plugin, player, island);
                } else if (slot == 14) {
                    player.closeInventory();
                    plugin.getIslandManager().teleportHome(player);
                } else if (slot == 15) {
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 16) {
                    SkyblockMenuGUI.openResetConfirm(player, island);
                } else if (slot == 31) {
                    SkyblockMenuGUI.open(plugin, player, island);
                }
                break;

            case SETTINGS:
                if (slot == 10) {
                    String cur = island.getTimeMode();
                    if ("CYCLE".equalsIgnoreCase(cur)) island.setTimeMode("DAY");
                    else if ("DAY".equalsIgnoreCase(cur)) island.setTimeMode("NIGHT");
                    else island.setTimeMode("CYCLE");
                    plugin.getIslandManager().applyTimeSetting(player, island);
                    plugin.getIslandManager().save();
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 12) {
                    island.setMobSpawning(!island.isMobSpawning());
                    plugin.getIslandManager().save();
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 14) {
                    island.setVoidSave(!island.isVoidSave());
                    plugin.getIslandManager().save();
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 16) {
                    island.setPvpEnabled(!island.isPvpEnabled());
                    plugin.getIslandManager().save();
                    NmsUtil.playSoundSafe(player, "CLICK", 0.7f, 1.2f);
                    SkyblockMenuGUI.openSettings(plugin, player, island);
                } else if (slot == 22) {
                    JerryGUI.openBiomes(player, island);
                } else if (slot == 31) {
                    SkyblockMenuGUI.openIslandMenu(plugin, player, island);
                }
                break;

            case BANK:
                plugin.applyPendingBankInterest(player, island);
                if (slot == 11) SkyblockMenuGUI.openBankTransfer(plugin, player, island, true);
                else if (slot == 13) SkyblockMenuGUI.openBankTransfer(plugin, player, island, false);
                else if (slot == 31) SkyblockMenuGUI.open(plugin, player, island);
                // Slot 15 is read-only history.
                break;

            case BANK_DEPOSIT:
                if (slot == 11) {
                    depositToBank(player, island, Math.min(island.getCoins(),
                            BankMath.remainingBankCapacity(island.getBankCoins())));
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 13) {
                    depositToBank(player, island, BankMath.fractionAmount(island.getCoins(), 25.0));
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 15) {
                    depositToBank(player, island, BankMath.fractionAmount(island.getCoins(), 50.0));
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 4) {
                    askBankAmount(player, island, true);
                } else if (slot == 22) SkyblockMenuGUI.openBank(plugin, player, island);
                else if (slot == 26) player.closeInventory();
                break;

            case BANK_WITHDRAW:
                if (slot == 11) {
                    withdrawFromBank(player, island, island.getBankCoins());
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 13) {
                    withdrawFromBank(player, island, BankMath.fractionAmount(island.getBankCoins(), 25.0));
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 15) {
                    withdrawFromBank(player, island, BankMath.fractionAmount(island.getBankCoins(), 50.0));
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 4) {
                    askBankAmount(player, island, false);
                } else if (slot == 22) SkyblockMenuGUI.openBank(plugin, player, island);
                else if (slot == 26) player.closeInventory();
                break;

            case MINIONS:
                if (slot == 49) {
                    SkyblockMenuGUI.openIslandMenu(plugin, player, island);
                } else if (holder.getMinionSlots().containsKey(slot)) {
                    MinionData m = holder.getMinionSlots().get(slot);
                    if (plugin.getMinionManager().getMinion(m.getId()) != null) {
                        MinionGUI.open(plugin, player, m);
                    }
                }
                break;

            case RESET_CONFIRM:
                if (slot == 11) {
                    player.closeInventory();
                    plugin.getIslandManager().resetIsland(player);
                } else if (slot == 15) {
                    SkyblockMenuGUI.open(plugin, player, island);
                }
                break;
        }
    }

    private void depositToBank(Player player, IslandData island, double requested) {
        if (!Double.isFinite(island.getCoins()) || island.getCoins() < 0.0
                || !Double.isFinite(island.getBankCoins()) || island.getBankCoins() < 0.0
                || !Double.isFinite(requested)) {
            player.sendMessage(ColorUtil.color("&cYour coin data is invalid. Please contact an administrator."));
            return;
        }
        double capacity = BankMath.remainingBankCapacity(island.getBankCoins());
        double available = Math.min(Math.max(0.0, island.getCoins()), capacity);
        double amt = Math.min(Math.max(0.0, requested), available);
        if (amt <= 0.0) {
            if (capacity <= 0.0) player.sendMessage(ColorUtil.color("&cYour Starter Bank is full (50,000,000 coins)."));
            else if (island.getCoins() <= 0.0) player.sendMessage(ColorUtil.color("&cYour Purse is empty - nothing to deposit."));
            else player.sendMessage(ColorUtil.color("&cThere is no available room for more coins in your Bank."));
            return;
        }
        island.setBankCoins(island.getBankCoins() + amt);
        island.setCoins(island.getCoins() - amt);
        island.addBankHistoryEntry(new SimpleDateFormat("MMM d HH:mm", Locale.US).format(new Date())
                + " Deposit +" + ColorUtil.formatCoins(amt) + " coins");
        plugin.getIslandManager().save();
        player.sendMessage(ColorUtil.color("&aDeposited &6" + ColorUtil.formatCoins(amt) + " coins &ainto your Bank!"));
        NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.3f);
    }

    private void withdrawFromBank(Player player, IslandData island, double requested) {
        if (!Double.isFinite(island.getCoins()) || island.getCoins() < 0.0
                || !Double.isFinite(island.getBankCoins()) || island.getBankCoins() < 0.0
                || !Double.isFinite(requested)) {
            player.sendMessage(ColorUtil.color("&cYour coin data is invalid. Please contact an administrator."));
            return;
        }
        double amt = Math.min(Math.max(0.0, requested), island.getBankCoins());
        if (amt > 0.0 && !Double.isFinite(island.getCoins() + amt)) {
            player.sendMessage(ColorUtil.color("&cYour Purse cannot safely hold that many coins."));
            return;
        }
        if (amt <= 0.0) return;
        island.addCoins(amt);
        island.setBankCoins(island.getBankCoins() - amt);
        island.addBankHistoryEntry(new SimpleDateFormat("MMM d HH:mm", Locale.US).format(new Date())
                + " Withdraw -" + ColorUtil.formatCoins(amt) + " coins");
        plugin.getIslandManager().save();
        player.sendMessage(ColorUtil.color("&aWithdrew &6" + ColorUtil.formatCoins(amt) + " coins &afrom your Bank!"));
        NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.3f);
    }

    private boolean canAccessIsland(Player player, IslandData island) {
        if (island != null && (island.getOwner().equals(player.getUniqueId())
                || player.hasPermission("soloskyblock.admin"))) {
            return true;
        }
        player.closeInventory();
        player.sendMessage(ColorUtil.color("&cYou cannot access another player's Private Island!"));
        return false;
    }

    private void handleJerryMenu(Player player, JerryGUI.JerryHolder holder, int slot) {
        IslandData island = holder.getIsland();
        if (!canAccessIsland(player, island)) {
            return;
        }
        if (holder.isBiomeView()) {
            if (slot == 31) {
                JerryGUI.open(plugin, player, island);
                return;
            }
            Biome picked = holder.getBiomeSlots().get(slot);
            if (picked != null) {
                plugin.getIslandManager().setIslandBiome(island, picked);
                player.sendMessage(ColorUtil.color("&aIsland biome changed to &b" + picked.name() + "&a!"));
                NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.2f);
                JerryGUI.openBiomes(player, island);
            }
            return;
        }

        if (slot == 10) {
            ItemStack egg = plugin.getItemRegistry().createItem("move_jerry", 1);
            if (egg != null) {
                Map<Integer, ItemStack> overflow = player.getInventory().addItem(egg);
                for (ItemStack remaining : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), remaining);
                }
                if (!overflow.isEmpty()) {
                    player.sendMessage(ColorUtil.color(
                            "&eYour inventory was full, so the Move Jerry egg was dropped nearby."));
                }
                player.sendMessage(ColorUtil.color("&aReceived a &eMove Jerry &aegg! Place it on your island to move Jerry."));
                NmsUtil.playSoundSafe(player, "VILLAGER_YES", 0.9f, 1.0f);
            }
            player.closeInventory();
        } else if (slot == 12) {
            JerryGUI.openBiomes(player, island);
        } else if (slot == 14) {
            SkyblockMenuGUI.openSettings(plugin, player, island);
        } else if (slot == 16) {
            ShopGUI.open(plugin, player);
        } else if (slot == 31) {
            player.closeInventory();
        }
    }

    private void handleShop(Player player, ShopGUI.ShopHolder holder, int slot) {
        if (slot == ShopGUI.SLOT_BACK) {
            SkyblockMenuGUI.open(plugin, player, holder.island);
        } else if (slot == ShopGUI.SLOT_SELL_ALL) {
            ShopGUI.sellAllResources(plugin, player);
        } else if (holder.offers.containsKey(slot)) {
            ShopGUI.buy(plugin, player, holder, slot);
        }
    }

    private void askBankAmount(final Player player, final IslandData island, final boolean deposit) {
        plugin.getSignInput().ask(player, deposit ? "Deposit amount" : "Withdraw amount",
                new com.soloskyblock.util.SignInput.Callback() {
                    @Override
                    public void accept(String text) {
                        plugin.applyPendingBankInterest(player, island);
                        double amount = com.soloskyblock.util.SignInput.parseNumber(text);
                        double available = deposit
                                ? Math.min(island.getCoins(), BankMath.remainingBankCapacity(island.getBankCoins()))
                                : island.getBankCoins();
                        if (Double.isNaN(amount) || amount <= 0.0) {
                            player.sendMessage(ColorUtil.color("&cEnter a number above zero."));
                        } else if (amount > available) {
                            player.sendMessage(ColorUtil.color("&cYou can only transfer up to &6"
                                    + ColorUtil.formatCoins(available) + " &ccoins."));
                        } else if (deposit) {
                            depositToBank(player, island, amount);
                        } else {
                            withdrawFromBank(player, island, amount);
                        }
                        SkyblockMenuGUI.openBank(plugin, player, island);
                    }
                });
    }

    private void handleRecipeViewer(Player player, RecipeViewerGUI.RecipeHolder holder, int slot) {
        if (slot == RecipeViewerGUI.SLOT_CLOSE) {
            player.closeInventory();
            return;
        }
        if (holder.getView() == RecipeViewerGUI.View.LIST) {
            if (slot == RecipeViewerGUI.SLOT_PREV) {
                RecipeViewerGUI.openCategory(plugin, player, holder.getCategory(), holder.getPage() - 1);
            } else if (slot == RecipeViewerGUI.SLOT_NEXT) {
                RecipeViewerGUI.openCategory(plugin, player, holder.getCategory(), holder.getPage() + 1);
            } else if (slot == RecipeViewerGUI.SLOT_BACK) {
                RecipeBookGUI.open(plugin, player);
            } else {
                RecipeViewerGUI.RecipeEntry entry = holder.getEntryAtSlot(slot);
                if (entry != null && entry.isLocked()) {
                    player.sendMessage(ColorUtil.color("&cThat recipe is locked and is not craftable yet."));
                } else if (entry != null) {
                    RecipeViewerGUI.openPreview(plugin, player, holder.getCategory(), holder.getPage(), entry.getIndex());
                }
            }
            return;
        }
        if (holder.getView() == RecipeViewerGUI.View.PREVIEW
                && slot == RecipeViewerGUI.SLOT_PREVIEW_BACK) {
            RecipeViewerGUI.openCategory(plugin, player, holder.getCategory(), holder.getPage());
        }
    }

}
