package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.item.ReforgeGUI;
import com.soloskyblock.minion.MinionData;
import com.soloskyblock.minion.MinionGUI;
import com.soloskyblock.progression.SkillType;
import com.soloskyblock.progression.WarpCatalog;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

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
            ProgressionHolder ph = (ProgressionHolder) holder;
            if (ph.getScreen() == ProgressionHolder.Screen.STORAGE_PAGE) {
                // Storage slots 0-44 are real; the bottom navigation row is locked.
                if (slot >= 45 && slot < 54) {
                    event.setCancelled(true);
                }
            } else {
                event.setCancelled(true);
            }
            if (ph.getScreen() != ProgressionHolder.Screen.STORAGE_PAGE || (slot >= 45 && slot < 54)) {
                ProgressionMenuGUI.handleClick(plugin, player, ph, slot);
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof ProgressionHolder
                && ((ProgressionHolder) holder).getScreen() == ProgressionHolder.Screen.STORAGE_PAGE
                && event.getPlayer() instanceof Player) {
            StorageGUI.saveOpenPage(plugin, (Player) event.getPlayer(),
                    (ProgressionHolder) holder, event.getInventory());
        }
    }

    private void handleSkyblockMenu(Player player, SkyblockMenuGUI.MenuHolder holder, int slot) {
        IslandData island = holder.getIsland();
        if (!canAccessIsland(player, island)) {
            return;
        }
        switch (holder.getType()) {
            case MAIN:
                if (slot == 19) {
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
                    if (plugin.getProgressionManager().getData(player).getSkyblockLevel() >= 5) {
                        player.sendMessage(ColorUtil.color("&eWardrobe is not available yet in this phase."));
                    } else {
                        player.sendMessage(ColorUtil.color("&cWardrobe requires SkyBlock level 5!"));
                        NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
                    }
                } else if (slot == 33) {
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 38) {
                    player.sendMessage(ColorUtil.color("&cJerry's Workshop is a limited-time event and is not active on this server."));
                    NmsUtil.playSoundSafe(player, "NOTE_BASS", 0.8f, 0.7f);
                } else if (slot == 47) {
                    ProgressionMenuGUI.openFastTravel(plugin, player);
                } else if (slot == 48) {
                    ProgressionMenuGUI.openProfiles(plugin, player);
                } else if (slot == 49) {
                    player.closeInventory();
                } else if (slot == 50) {
                    ProgressionMenuGUI.openSettings(plugin, player);
                } else if (slot == 10) {
                    SkyblockMenuGUI.openMinionList(plugin, player, island);
                } else if (slot == 11) {
                    ShopGUI.open(plugin, player);
                } else if (slot == 12) {
                    ReforgeGUI.open(plugin, player);
                } else if (slot == 15) {
                    JerryGUI.open(plugin, player, island);
                } else if (slot == 16) {
                    player.closeInventory();
                    plugin.getIslandManager().teleportHome(player);
                } else if (slot == 26) {
                    SkyblockMenuGUI.openResetConfirm(player, island);
                } else if (slot == 45) {
                    SkyblockMenuGUI.openSettings(plugin, player, island);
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
                    SkyblockMenuGUI.open(plugin, player, island);
                }
                break;

            case BANK:
                if (slot == 11) {
                    double amt = island.getCoins();
                    if (amt > 0) {
                        island.setBankCoins(island.getBankCoins() + amt);
                        island.setCoins(0.0);
                        plugin.getIslandManager().save();
                        player.sendMessage(ColorUtil.color("&aDeposited &6" + ColorUtil.formatCoins(amt) + " coins &ainto your Bank!"));
                        NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.3f);
                    }
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 15) {
                    double amt = island.getBankCoins();
                    if (amt > 0) {
                        island.addCoins(amt);
                        island.setBankCoins(0.0);
                        plugin.getIslandManager().save();
                        player.sendMessage(ColorUtil.color("&aWithdrew &6" + ColorUtil.formatCoins(amt) + " coins &afrom your Bank!"));
                        NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.3f);
                    }
                    SkyblockMenuGUI.openBank(plugin, player, island);
                } else if (slot == 31) {
                    SkyblockMenuGUI.open(plugin, player, island);
                }
                break;

            case MINIONS:
                if (slot == 49) {
                    SkyblockMenuGUI.open(plugin, player, island);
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
                player.getInventory().addItem(egg);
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

    private void handleRecipeViewer(Player player, RecipeViewerGUI.RecipeHolder holder, int slot) {
        if (slot == RecipeViewerGUI.SLOT_PREV) {
            RecipeViewerGUI.open(plugin, player, holder.index - 1);
        } else if (slot == RecipeViewerGUI.SLOT_NEXT) {
            RecipeViewerGUI.open(plugin, player, holder.index + 1);
        } else if (slot == RecipeViewerGUI.SLOT_BACK) {
            IslandData island = plugin.getIslandManager().getOrCreateIsland(player);
            SkyblockMenuGUI.open(plugin, player, island);
        }
    }
}
