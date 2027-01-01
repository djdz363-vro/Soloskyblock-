package com.soloskyblock.minion;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import com.soloskyblock.util.RomanNumeral;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/**
 * Hypixel Skyblock-style 54-slot Minion inventory GUI.
 */
public final class MinionGUI {

    // 15 storage slots arranged in a 3x5 rectangle inside the 54-slot GUI
    public static final int[] STORAGE_SLOTS = {
            21, 22, 23, 24, 25,
            30, 31, 32, 33, 34,
            39, 40, 41, 42, 43
    };

    public static final int SLOT_INFO = 4;
    public static final int SLOT_IDEAL_LAYOUT = 3;
    public static final int SLOT_UPGRADE = 5;
    public static final int SLOT_FUEL = 19;
    public static final int SLOT_HOPPER = 28;
    public static final int SLOT_MOD_UPGRADE = 37;
    public static final int SLOT_COLLECT_ALL = 48;
    public static final int SLOT_PICK_UP = 53;
    public static final int SLOT_CLOSE = 49;

    private MinionGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player, MinionData data) {
        if (data == null) {
            return;
        }
        String title = ColorUtil.color(data.getType().getDisplayName() + " Minion " + RomanNumeral.toRoman(data.getTier()));
        if (title.length() > 32) {
            title = title.substring(0, 32);
        }
        MinionHolder holder = new MinionHolder(data);
        Inventory inv = Bukkit.createInventory(holder, 54, title);
        holder.setInventory(inv);

        // Fill background with dark gray glass panes
        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        // Info head at top center
        double speed = data.getEffectiveActionSeconds();
        int bonusPct = (int) Math.round(MinionMath.getFuelSpeedBonus(data.getFuelItemId()) * 100.0);
        inv.setItem(SLOT_INFO, new ItemBuilder(data.getType().getHeadBlock(), 1)
                .name("&9" + data.getType().getDisplayName() + " Minion " + RomanNumeral.toRoman(data.getTier()))
                .lore(
                        "&7Status: " + data.getStatusText(),
                        "&7Time Between Actions: &a" + MinionManager.formatActionTime(speed) + "s"
                                + (bonusPct > 0 ? " &7(&a+" + bonusPct + "%&7)" : ""),
                        "&7Max Storage: &e" + (data.getMaxStorageSlots() * 64),
                        "&7Stored Slots: &e" + data.getStorage().size(),
                        "&7Resources Generated: &b" + ColorUtil.formatInt(data.getTotalResources()),
                        "",
                        "&7Hopper Coins: &6" + ColorUtil.formatCoins(data.getStoredCoins())
                )
                .glow(true)
                .build());

        // The operating plane is relative to the minion's own placement height.
        inv.setItem(SLOT_IDEAL_LAYOUT, new ItemBuilder(Material.REDSTONE_TORCH_ON, 1)
                .name("&aWork Area")
                .lore(
                        "&7The minion adapts to the height",
                        "&7where you place it. No fixed",
                        "&7world Y-level is required.",
                        "",
                        "&7Keep its nearby &e5x5 &7work area",
                        "&7clear so it can place and harvest.",
                        "",
                        "&7Works offline up to &e" + plugin.getConfig().getInt("gameplay.max-offline-hours", 48) + "h&7."
                )
                .build());

        // Upgrade Minion button
        if (data.getTier() >= MinionMath.MAX_TIER) {
            inv.setItem(SLOT_UPGRADE, new ItemBuilder(Material.GOLD_INGOT, 1)
                    .name("&aMax Tier Reached!")
                    .lore("&7This minion is already Tier &6XI&7.")
                    .glow(true)
                    .build());
        } else {
            int nextTier = data.getTier() + 1;
            int needed = data.getType().getUpgradeAmount(nextTier);
            boolean useEnch = data.getType().upgradeUsesEnchanted(nextTier);
            int have = plugin.getMinionManager().countUpgradeMaterial(player, data.getType(), useEnch);
            String matLabel = useEnch ? "Enchanted " + data.getType().getDisplayName() : data.getType().getDisplayName();
            double nextSpeed = data.getType().getBaseActionSeconds(nextTier);
            int nextSlots = MinionMath.getStorageSlots(nextTier);

            inv.setItem(SLOT_UPGRADE, new ItemBuilder(Material.DIAMOND, 1)
                    .name("&aNext Tier: &6" + RomanNumeral.toRoman(nextTier))
                    .lore(
                            "&7Time Between Actions: &8" + MinionManager.formatActionTime(data.getType().getBaseActionSeconds(data.getTier()))
                                    + "s &8\u279C &a" + MinionManager.formatActionTime(nextSpeed) + "s",
                            "&7Max Storage: &8" + (data.getMaxStorageSlots() * 64)
                                    + " &8\u279C &e" + (nextSlots * 64),
                            "",
                            "&7Cost: &e" + needed + "x " + matLabel,
                            "&7You have: " + (have >= needed ? "&a" : "&c") + have + "&7/&e" + needed,
                            "",
                            have >= needed ? "&eClick to upgrade!" : "&cNot enough resources!"
                    )
                    .build());
        }

        // Fuel slot
        if (data.getFuelItemId() != null) {
            ItemStack fuel = plugin.getItemRegistry().createItem(data.getFuelItemId(), 1);
            inv.setItem(SLOT_FUEL, fuel != null ? fuel : new ItemStack(Material.COAL));
        } else {
            inv.setItem(SLOT_FUEL, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 1)
                    .name("&aFuel")
                    .lore(
                            "&7Click with a Fuel item from your",
                            "&7inventory to boost minion speed!",
                            "",
                            "&7• Coal &a+5%",
                            "&7• Enchanted Coal &a+10%",
                            "&7• Enchanted Lava Bucket &a+25%"
                    )
                    .build());
        }

        // Automated Shipping / Budget Hopper slot
        if (data.getHopperItemId() != null) {
            ItemStack hopper = plugin.getItemRegistry().createItem(data.getHopperItemId(), 1);
            inv.setItem(SLOT_HOPPER, hopper != null ? hopper : new ItemStack(Material.HOPPER));
        } else {
            inv.setItem(SLOT_HOPPER, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 11)
                    .name("&aAutomated Shipping")
                    .lore(
                            "&7Add a &aBudget Hopper &7here to",
                            "&7automatically sell overflow items",
                            "&7at &e50% &7NPC sell value!"
                    )
                    .build());
        }

        // Upgrade slot (Compactor / Super Compactor 3000)
        if (data.getUpgradeItemId() != null) {
            ItemStack upg = plugin.getItemRegistry().createItem(data.getUpgradeItemId(), 1);
            inv.setItem(SLOT_MOD_UPGRADE, upg != null ? upg : new ItemStack(Material.DROPPER));
        } else {
            inv.setItem(SLOT_MOD_UPGRADE, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 4)
                    .name("&aUpgrade Slot")
                    .lore(
                            "&7Add a &aCompactor &7or",
                            "&9Super Compactor 3000 &7here to",
                            "&7auto-compress minion drops!"
                    )
                    .build());
        }

        // Storage slots (unlocked vs locked)
        int maxSlots = data.getMaxStorageSlots();
        for (int i = 0; i < STORAGE_SLOTS.length; i++) {
            int slot = STORAGE_SLOTS[i];
            if (i < data.getStorage().size() && data.getStorage().get(i) != null) {
                // A compactor may retain output beyond the normal capacity when
                // all slots are occupied. Show those retained items in otherwise
                // locked display slots; Collect All remains the retrieval action.
                inv.setItem(slot, data.getStorage().get(i).clone());
            } else if (i < maxSlots) {
                inv.setItem(slot, null);
            } else {
                inv.setItem(slot, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 0)
                        .name("&eStorage Unlocked at Higher Tier")
                        .lore("&7Upgrade this minion to unlock", "&7more storage space!")
                        .build());
            }
        }

        // Action buttons
        inv.setItem(SLOT_COLLECT_ALL, new ItemBuilder(Material.CHEST, 1)
                .name("&aCollect All")
                .lore(
                        "&7Click to collect all items and",
                        "&6" + ColorUtil.formatCoins(data.getStoredCoins()) + " coins &7from this minion!"
                )
                .build());

        inv.setItem(SLOT_CLOSE, new ItemBuilder(Material.BARRIER, 1)
                .name("&cClose")
                .build());

        inv.setItem(SLOT_PICK_UP, new ItemBuilder(Material.BEDROCK, 1)
                .name("&aPickup Minion")
                .lore(
                        "&7Click to pick up this minion and",
                        "&7receive all stored items and upgrades."
                )
                .build());

        player.openInventory(inv);
    }

    public static class MinionHolder implements InventoryHolder {
        private final MinionData minion;
        private Inventory inventory;

        public MinionHolder(MinionData minion) {
            this.minion = minion;
        }

        public MinionData getMinion() {
            return minion;
        }

        public void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
