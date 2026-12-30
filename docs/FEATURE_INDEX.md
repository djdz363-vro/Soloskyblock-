# SoloSkyblock — Feature Index

> **Branch:** `wabi-test`  
> **Purpose:** Fast lookup of implemented features, their source files, configuration, commands, and known limitations.  
> **Last reviewed:** 2026-12-30  
> **Important:** This document describes `wabi-test`, not necessarily `main`. Update it whenever a feature is added, changed, removed, or its status changes.

This is a navigation index, not a replacement for source code. If a detail here conflicts with the implementation, the source code is authoritative.

## Project baseline

- Minecraft server API target: Spigot 1.8.8; intended compatibility with 1.8.8/1.8.9 forks.
- Java bytecode target: Java 8.
- Plugin main class: `com.soloskyblock.SoloSkyblockPlugin`.
- Main configuration: `plugin/src/main/resources/config.yml`.
- Command and permission declarations: `plugin/src/main/resources/plugin.yml`.
- Build: run `mvn clean package` from `plugin/`.
- Output: `plugin/target/SoloSkyblock-1.0.0.jar`.

## Feature index

| Feature | Main implementation locations | Entry point / how to access | Configuration |
|---|---|---|---|
| Private Islands, creation, teleport, reset, spawn and biome | `island/IslandManager.java`, `island/IslandData.java`, `island/IslandListener.java`, `command/IslandCommand.java` | `/is`, `/island` | `world.*`, `gameplay.auto-create-on-join`, `gameplay.default-biome` |
| Starter island and portal island generation | `island/IslandManager.java` and island generation helpers | Created with a player's island | `world.island-y`, `world.grid-spacing`, `world.island-radius` |
| Jerry NPC, menu, move egg and protection | `island/IslandManager.java`, `island/IslandListener.java`, `gui/JerryGUI.java`, `gui/MenuListener.java` | Right-click Jerry; Jerry options from the GUI | Jerry-related gameplay defaults and island settings |
| Minion placement, tiers, production and offline progress | `minion/MinionManager.java`, `minion/MinionData.java`, `minion/MinionListener.java` | Place a minion; `/minion <type> [tier] [player]` for admin give | `gameplay.base-minion-slots`, `gameplay.max-minion-slots`, `gameplay.max-offline-hours` |
| Minion GUI, fuel, upgrades, shipping and collection | `minion/MinionGUI.java`, `minion/MinionListener.java`, `gui/MenuListener.java` | Interact with a placed minion | Item and minion settings |
| Custom items and item metadata | `item/ItemRegistry.java`, `util/ItemTagUtil.java`, item ability/listener classes | Craft, obtain from menus, or `/sbitem <id> [amount] [player]` | Item definitions are in the item registry |
| Crafting recipes and Recipe Viewer | `recipe/RecipeManager.java`, `gui/RecipeViewerGUI.java`, `gui/MenuListener.java` | Craft normally; use the Recipe Viewer from the Skyblock Menu | Recipe definitions in code |
| Merchant shop and selling | `gui/ShopGUI.java`, `gui/MenuListener.java` | `/shop` or menu shortcut | Shop item/pricing definitions in code |
| Reforge | `gui/ReforgeGUI.java`, `gui/MenuListener.java` | `/reforge` or menu shortcut | Reforge definitions in code |
| Personal Bank, balance, deposits, withdrawals and interest | `command/BankCommand.java`, `economy/BankMath.java`, `gui/SkyblockMenuGUI.java`, `gui/MenuListener.java`, `SoloSkyblockPlugin.java` | `/bank`, `/bank balance`, `/bank deposit`, `/bank withdraw` | `gameplay.bank-*`, `gameplay.bank-starter-*` |
| Skyblock Menu and locked Nether Star | `gui/SkyblockMenuGUI.java`, `gui/MenuListener.java`, `player/PlayerManager.java`, `player/PlayerListener.java` | `/sb`, `/sbmenu`, `/menu`, or click slot 9 star | `gameplay.give-skyblock-menu-star` |
| Nether Star movement/drop protection | `player/PlayerListener.java`, `player/PlayerManager.java` | Automatic | No separate setting |
| Keep Inventory and instant respawn | `player/PlayerListener.java` | Automatic on death | `gameplay.keep-inventory`, `gameplay.instant-respawn` |
| Void rescue and void purse penalty | `island/IslandListener.java`, `player/PlayerListener.java` | Automatic when falling below the void threshold | `world.void-y`, `gameplay.void-coin-loss` |
| Action bar, scoreboard and player stats | `player/PlayerManager.java`, `player/PlayerStats.java`, `player/PlayerListener.java` | Automatic | `gameplay.enable-action-bar`, `gameplay.enable-scoreboard` |
| Island persistence and scheduled saving | `island/IslandManager.java`, `minion/MinionManager.java`, `SoloSkyblockPlugin.java` | Automatic | `gameplay.auto-save-minutes` |

Paths above are relative to `plugin/src/main/java/com/soloskyblock/`, unless otherwise stated.

## Commands

| Command | Purpose | Permission |
|---|---|---|
| `/is` (`/island`) | Private Island commands | `soloskyblock.player` |
| `/sb` (`/sbmenu`, `/menu`) | Open Skyblock Menu | `soloskyblock.player` |
| `/craft` | Portable crafting table | `soloskyblock.player` |
| `/shop` | Merchant | `soloskyblock.player` |
| `/reforge` | Blacksmith Reforge | `soloskyblock.player` |
| `/bank` | Personal Bank GUI | `soloskyblock.player` |
| `/bank balance` | Show Purse and Bank balances | `soloskyblock.player` |
| `/bank deposit <amount|percent%|all>` | Deposit coins; supports K/M suffixes | `soloskyblock.player` |
| `/bank withdraw <amount|percent%|all>` | Withdraw coins; supports K/M suffixes | `soloskyblock.player` |
| `/sbcoins <give|take|set> <amount> [player]` | Admin Purse management | `soloskyblock.admin` |
| `/sbitem <id> [amount] [player]` | Give custom item | `soloskyblock.admin` |
| `/minion <type> [tier] [player]` | Give minion item | `soloskyblock.admin` |

## Important current behavior

### Bank

- Starter account capacity: 50,000,000 coins.
- Interest period: 31 hours.
- Starter interest: 2% on the first 10,000,000 and 1% on the next 5,000,000, capped at 250,000 per period.
- Missed periods are processed sequentially with compounding.
- Interest is settled on join, when opening the Bank, and before command balance/transfer operations.
- Current implementation has one Starter tier; Bank upgrades, Museum bonuses, transaction history, co-op/personal separation, and access cooldown are not implemented.

### Death and respawn

- `gameplay.keep-inventory: true` preserves the player's inventory and clears death drops.
- `gameplay.instant-respawn: true` schedules Spigot's respawn call one tick after the death event.
- The normal respawn listener sets the player's island spawn and restores the menu star.
- These behaviors have been added to the branch but still require an in-game test on the target server.

### Skyblock Menu star

- Slot 9 is hotbar index 8.
- Direct left/right clicks open the menu.
- Click, shift-click, number-key swap, cursor swap, drag, and drop paths are guarded.
- Star is excluded from death drops.
- Existing slot-9 items are moved elsewhere or dropped nearby with a warning if the inventory is full.

### GUI item safety

- Custom menu drag actions are cancelled in the shared GUI listener.
- Minion inventory interactions have their own listener and should be checked when modifying GUI protections.
- When adding a new GUI, add its holder to the drag-protection logic and review click/shift-click/number-key paths too.

## Known limitations and test status

- No automated workflow or CI status was reported for the latest branch commits at the time this index was created.
- A successful Maven build and in-game test of the newest changes have not yet been confirmed.
- Test death/respawn behavior on the exact server fork in use. Keep Inventory and instant respawn must be tested together with island spawn restoration and the Nether Star.
- The Bank is a simplified Starter-tier implementation, not a complete reproduction of every Hypixel Bank feature.
- The portal frame currently provides a local interaction/notice rather than a real Hub server transfer.
- Any feature not explicitly listed as implemented above should be treated as unverified until its code and runtime behavior are checked.

## Maintenance rules for this file

Whenever a feature is changed:

1. Update the relevant feature row with its source entry points and config keys.
2. Update **Important current behavior** if player-visible behavior changes.
3. Add new limitations under **Known limitations and test status**.
4. Mark the feature as untested until a build or in-game test has actually passed; do not infer test success from a source-code review.
5. Keep this file specific to the branch named at the top. If the branch is renamed, update the branch label.
6. Do not treat this file as proof that code works. Use it to locate code quickly, then inspect only the relevant source files.
