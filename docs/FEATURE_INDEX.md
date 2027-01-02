# SoloSkyblock — Feature Index

> **Branch:** `wabi-test`  
> **Purpose:** Fast lookup of implemented features, their source files, configuration, commands, and known limitations.  
> **Last reviewed:** 2027-01-02  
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
| Private Islands, creation, teleport, reset, spawn and biome | `island/IslandManager.java`, `island/IslandData.java`, `island/IslandListener.java`, `island/IslandBuilder.java`, `command/IslandCommand.java` | `/is`, `/island` | `world.*`, `gameplay.auto-create-on-join`, `gameplay.default-biome`; reset relocates the owner's island record to a new grid position instead of clearing the old build volume. Old blocks/containers remain at the former coordinates and normal-player access is denied; user observed no ground item ejection during a filled-chest reset test on 2027-01-02. Visitor and old-area permission checks remain untested. |
| Starter island and portal island generation | `island/IslandManager.java` and island generation helpers | Created with a player's island | `world.island-y`, `world.grid-spacing`, `world.island-radius` |
| Jerry NPC, menu, move egg and protection | `island/IslandManager.java`, `island/IslandListener.java`, `gui/JerryGUI.java`, `gui/MenuListener.java`, `util/NoAi.java`, `SoloSkyblockPlugin.java` | Right-click Jerry; Jerry options from the GUI | Jerry AI is disabled and the saved-position recovery/protection scan runs once per second (20 ticks) |
| Minion placement, tiers, production and offline progress | `minion/MinionManager.java`, `minion/MinionData.java`, `minion/MinionListener.java`, `minion/MinionMath.java` | Place a minion; `/minion <type> [tier] [player]` for admin give | `gameplay.base-minion-slots`, `gameplay.max-minion-slots`, `gameplay.max-offline-hours`; loaded state is checked by chunk coordinates without loading inactive chunks. Wheat planting/harvesting and blocked-position handling, plus Oak blocked-position handling, were smoke-tested on 2027-01-02. Important: Oak/Wheat explicitly add one resource per action when no valid place/harvest targets exist; design decision pending. Offline/chunk/storage persistence is not verified.
| Minion GUI, fuel, upgrades, shipping and collection | `minion/MinionGUI.java`, `minion/MinionListener.java`, `minion/MinionManager.java`, `minion/MinionData.java`, `minion/MinionMath.java`, `gui/MenuListener.java` | Interact with a placed minion; use Collect All to retrieve all stored stacks | Accessory installation consumes one item from the clicked slot before replacing. Current fuel state stores only an item ID: Coal (+5%) and Enchanted Coal (+10%) currently have no duration and act as permanent fuels; Enchanted Lava Bucket (+25%) is intended to be unlimited. Finite Coal/Enchanted Coal fuel is requested; durations and offline-time policy remain unspecified. Compactors retain overflow output beyond nominal slots and expose it for collection |
| Admin testing tools, item browser, coins and stat equipment | `gui/AdminGUI.java`, `util/NoAi.java`, `combat/Combat.java`, `player/PlayerStats.java`, `player/PlayerManager.java`, `command/AdminCommand.java`, `item/Rarity.java`, `item/SkyblockItemRegistry.java` | `/sbadmin`: custom-item-only categorized browser and minion tiers; stat-item editor, coin presets/custom amount, flight, health/mana refill | `soloskyblock.admin` permission; Damage Dummy is a placeable custom item with a pickup menu. User reports the Admin GUI layout/basic operation matched expectations on 2027-01-02; detailed dummy/overflow cases are not fully verified |
| Combat scaling, critical hits and magic damage | `combat/Combat.java`, `combat/CombatMath.java`, `player/PlayerListener.java`, `item/ItemAbilityListener.java`, `gui/AdminGUI.java` | Automatic for player melee hits; Hyperion uses the magic-damage path | Non-magic hits use the greater of vanilla event damage and `Damage × 0.1`, then apply Strength as `1 + max(0, Strength)/100`; critical hits apply `1 + max(0, Crit Damage)/100`. Magic damage is exempt from the Strength multiplier. General combat was smoke-tested on 2027-01-02, but available stats were too low to validate high-stat scaling quantitatively |
| Custom items and item metadata | `item/ItemRegistry.java`, `util/ItemTagUtil.java`, `item/RecipeManager.java`, item ability/listener classes | Craft, obtain from menus, or `/sbitem <id> [amount] [player]` | Custom items are guarded from unintended vanilla placement, bucket use, furnace use and recipes; minion placement/custom recipes remain allowed (runtime verification pending) |
| Timber Axe / Jungle Axe / Treecapitator progression | `item/ItemAbilityListener.java`, `progression/ProgressionManager.java` | Break a connected log tree with a Jungle Axe or Treecapitator | Extra natural logs grant Foraging progression; player-placed logs are excluded; search stays within island bounds (runtime verification pending) |
| AOTE, AOTV and Hyperion teleport | `item/ItemAbilityListener.java`, `item/Transmission.java`, `item/SmoothTeleport.java`, `item/SkyblockItemRegistry.java`, `player/PlayerManager.java`, `combat/Combat.java`, `combat/CombatMath.java`, `item/TransmissionTest.java` | Right-click `aote`, `aotv` or `hyperion`; sneak + right-click AOTV for Etherwarp | Player-sized ray traversal: AOTE 8 blocks, AOTV 9 blocks, Hyperion 10 blocks; supports airborne movement, stops at collisions and preserves camera rotation; Hyperion uses 40 base magic damage scaled by Intelligence and bypasses melee scaling/critical hits. User smoke-tested smooth movement, reduced repeated failure messaging and repeated Hyperion casts on 2027-01-02. Full obstacle/landing/permission and failed-use mana matrix remains open |
| Crafting recipes and categorized Recipe Book | `item/RecipeManager.java`, `gui/RecipeViewerGUI.java`, `gui/MenuListener.java`, `item/SkyblockItemRegistry.java` | Browse categories; items without recipes appear as locked display entries | Recipe definitions in code |
| Merchant shop and selling | `gui/ShopGUI.java`, `gui/MenuListener.java` | `/shop` or menu shortcut | Current cobblestone and oak-log buy prices exceed their Sell All value; verify all offers after price changes |
| Reforge | `gui/ReforgeGUI.java`, `gui/MenuListener.java` | `/reforge` or menu shortcut | Reforge definitions in code |
| Personal Bank, balance, deposits, withdrawals, transaction history and interest | `command/BankCommand.java`, `economy/BankMath.java`, `island/IslandData.java`, `island/IslandManager.java`, `gui/SkyblockMenuGUI.java`, `gui/MenuListener.java`, `SoloSkyblockPlugin.java`, `util/SignInput.java` | `/bank`, `/bank balance`, `/bank deposit`, `/bank withdraw`; GUI supports all/25%/50%/custom transfers, with temporary sign input for custom amounts | `gameplay.bank-*`, `gameplay.bank-starter-*`; user reported sign editor and Bank custom input working as expected on 2027-01-02. Full capacity/interest/restart matrix remains open |
| Skyblock Menu and locked Nether Star | `gui/SkyblockMenuGUI.java`, `gui/MenuListener.java`, `player/PlayerManager.java`, `player/PlayerListener.java` | `/sb`, `/sbmenu`, `/menu`, or click slot 9 star; slot 45 opens Your Private Island submenu | `gameplay.give-skyblock-menu-star` |
| Nether Star movement/drop protection | `player/PlayerListener.java`, `player/PlayerManager.java` | Automatic | No separate setting |
| Keep Inventory and instant respawn | `player/PlayerListener.java` | Automatic on death | `gameplay.keep-inventory`, `gameplay.instant-respawn` |
| Void rescue and void purse penalty | `island/IslandManager.java`, `island/IslandListener.java`, `player/PlayerListener.java`, `command/IslandCommand.java` | Automatic below the void threshold; `/is setspawn` rejects head-level solids and lava/fire while allowing non-solid feet decorations over safe support | `world.void-y`, `gameplay.void-coin-loss`; unsafe saved spawns revert to the starter bedrock location |
| Action bar, sidebar scoreboard and Tab player stats | `player/PlayerManager.java`, `player/PlayerStats.java`, `player/PlayerListener.java` | Automatic; Tab lists online players with health, defense, mana and strength | `gameplay.enable-action-bar`, `gameplay.enable-scoreboard` (sidebar only) |
| Floating damage indicators and item rarity | `player/PlayerListener.java`, `combat/Combat.java`, `item/Rarity.java` | Floating damage text displays the final damage amount without a leading minus sign; critical hits are decorated with sparkle markers; capped dummy hits display their uncapped amount. Registered SkyBlock/admin items retain explicit rarity | Generic vanilla item drops keep their native metadata so identical stacks remain compatible |
| Island, minion, progression and storage persistence | `island/IslandManager.java`, `minion/MinionManager.java`, `progression/ProgressionManager.java`, `progression/StorageManager.java`, `util/SafeYaml.java`, `SoloSkyblockPlugin.java` | Automatic; malformed data disables the plugin without saving partial/empty state | `gameplay.auto-save-minutes`; each data file uses a `.tmp` write, `.bak` backup and replace move |
| Skills and skill XP | `progression/SkillType.java`, `progression/SkillMath.java`, `progression/ProgressionManager.java`, `progression/ProgressionListener.java`, `gui/SkillsGUI.java` | Main menu slot 19; `/skills [skill]` | `progression.skill-xp-base`, `progression.skill-max-level`, per-action XP values |
| Collections and tiers | `progression/CollectionCatalog.java`, `progression/CollectionMath.java`, `progression/ProgressionManager.java`, `gui/CollectionGUI.java` | Main menu slot 20; `/collection` | `progression.skyblock-xp-per-collection-tier` |
| SkyBlock XP, levels and quests | `progression/LevelingMath.java`, `progression/QuestCatalog.java`, `progression/SkyblockPlayerData.java`, `progression/ProgressionManager.java`, `gui/ProgressionMenuGUI.java` | Main menu slots 22-23; `/quests` | `progression.skyblock-xp-per-skill-level`, `progression.coins-per-skill-level` |
| Recipe unlock tracking | `progression/RecipeCatalog.java`, `progression/ProgressionManager.java`, `gui/RecipeBookGUI.java`, existing `item/RecipeManager.java` and `gui/RecipeViewerGUI.java` | Main menu slot 21; `/recipes` | Recipe definitions in code; reference counts are not implemented recipes |
| Calendar and recurring event schedule | `progression/CalendarMath.java`, `gui/ProgressionMenuGUI.java`, `player/PlayerManager.java` | Main menu slot 24 | Deterministic 20-minute SkyBlock day and recurring informational schedule |
| Global Ender Chest storage | `progression/StorageManager.java`, `gui/StorageGUI.java`, `gui/ProgressionHolder.java`, `SoloSkyblockPlugin.java` | Main menu slot 25; `/storage` | Three pages currently unlocked; open pages are flushed on shutdown; data in `plugins/SoloSkyblock/data/storage.yml` |
| Fakepixel-style main menu integration | `gui/SkyblockMenuGUI.java`, `gui/MenuListener.java`, `gui/ProgressionHolder.java` | Nether Star, `/sb`, `/menu` | Wabi's Bank remains in the main menu; Minions, Merchant, Reforge, Jerry, island teleport/reset and Island Settings are grouped under Your Private Island (slot 45) |

Paths above are relative to `plugin/src/main/java/com/soloskyblock/`, unless otherwise stated.

## Starter island alignment follow-up (2027-01-02)

- `IslandBuilder` places the functional starter chest inside the cave at `(centerX + 3, baseY - 6, centerZ + 31)` and sets it to face west.
- Jerry's saved relative location moves from the spawn island to `(2.5, 1.0, 27.5)` relative to the island anchor.
- The starter minion location is `(centerX - 3.5, baseY + 1.0, centerZ + 29.5)`.
- Four oak-log blocks are added above the grass at `(centerX - 3, baseY + 1..4, centerZ + 3)` to connect the grass to the scanned tree trunk.
- This affects islands created or rebuilt after this source update. Existing saved island blocks/locations are not automatically migrated; use a controlled new-island/reset test and confirm reset preservation before relying on the change.
- **Verification status:** source update only; fresh build and in-game checks of chest contents/orientation/location, Jerry location, tree connection, minion pad and portal alignment remain pending.
## Private Island submenu (2027-01-02)

- The main SkyBlock menu now places `Your Private Island` in slot 45. It opens a 36-slot submenu containing Minions (10), Merchant (11), Reforge (12), Jerry (13), island teleport (14), Island Settings (15), and Reset (16); slot 31 returns to the main SkyBlock menu.
- `MenuListener` routes Settings and Minions back to the Private Island submenu. The Merchant Back button and Reset confirmation's cancel button still return to the main SkyBlock menu; Jerry and Reforge screens retain their Close buttons.
- Main entry points: `gui/SkyblockMenuGUI.java` and `gui/MenuListener.java`. No new configuration keys.
- **Verification status:** Maven clean package passed (55 tests, no failures); user reports in-game testing on the test server. The exact click-by-click test scope was not recorded.

## Admin Item Browser and damage dummy update (2027-01-02)

- The five admin browser categories now list registered custom SkyBlock items only; vanilla-material entries are excluded, so some categories can be empty. Custom entries are rendered from their definitions and granted with `createItem()` so IDs and item metadata are preserved.
- Left-click grants one item; right-click grants 64. Overflow is dropped exactly once.
- Damage Dummy spawns with 2,048 health and AI disabled. The existing repeating task resets velocity and fall distance every tick; damage is capped at 1,000, restored to maximum health after a hit, and its uncapped value is retained for the floating damage display. Its name identifies it after restart; chunk load restores metadata, adult/non-villager state and NoAI. Combustion and fire/lava damage are blocked.
- `NoAi.freeze(Entity)` is implemented in `util/NoAi.java` using the 1.8.8 NMS `NoAI` tag. Jerry AI is also disabled; its existing periodic anchor and protection scan remains active.
- **Verification status:** the earlier menu/dummy patch built successfully and was installed; this follow-up dummy restoration change is source-updated and awaits a fresh build and targeted runtime verification.


## Commands\n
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

| `/skills [skill]` | View skill XP, level progress and skill details | `soloskyblock.player` |
| `/collection` | View collections and collection tiers | `soloskyblock.player` |
| `/recipes` | Open the progression Recipe Book overview and Wabi's live recipe viewer | `soloskyblock.player` |
| `/warp [destination]` | Open Fast Travel; Private Island warp is supported, other destinations remain unavailable | `soloskyblock.player` |
| `/storage` | Open global Ender Chest storage | `soloskyblock.player` |
| `/bags`, `/pets`, `/profiles`, `/viewsettings`, `/quests` | Open corresponding Phase 1 menus; entries marked unavailable remain placeholders | `soloskyblock.player` |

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

### Move Jerry

- The Move Jerry spawn egg is intercepted in `PlayerInteractEvent` before vanilla spawn egg activation.
- The existing tracked Jerry villager is teleported to the target location, retaining the NPC identity; duplicate tagged Jerries and legacy villagers still named `Move Jerry` in the same island are removed. The spawn egg is cancelled before vanilla can spawn a normal villager.
- The egg must be used on the top face of a block with two clear blocks above it.

### Scanned starter island layout

- New islands created after this update use the bundled plugin resource starter-island.schematic, exported by Block Scanner 0.1.1, instead of the former hand-built terrain, tree, minion-pad and portal-island geometry. IslandSchematicLoader reads legacy Alpha NBT Blocks and Data arrays and applies block metadata without physics updates.
- Source dimensions are 28 × 256 × 60, with 2,787 non-air blocks and one empty chest tile entity. The two landmasses and the intentional void gap between them are retained. The source file contains four torches, but the importer intentionally skips the one torch at source (15, 101, 17) on the grassy spawn island; the three portal-island torches are retained. The scan contains six log blocks; known missing tree logs are supplemented at the grassy-island tree trunk by `IslandBuilder`.
- Placement anchor: source grass-surface coordinate (14, 100, 14) maps to (island center X, configured island Y, island center Z); the captured bedrock at source (14, 98, 14) remains two blocks below that surface. The plugin adds the functional starter chest and item kit in the cave at `(centerX + 3, baseY - 6, centerZ + 31)`, facing west. Jerry's saved relative location is `(2.5, 1.0, 27.5)`; the starter Cobblestone Minion remains at its configured location.
- The portal hologram offset is stored per island. New scanned islands use portal center offset (-0.5, 3.0, 36.5); existing saved islands without these YAML keys retain their former portal offset (0.5, 2.5, 22.5), avoiding a surprise hologram relocation for players whose old island is not automatically rebuilt.
- plugin/pom.xml treats .schematic as a non-filtered binary resource so Maven resource filtering cannot alter the compressed NBT file.
- Verification status: source and resource added to wabi-test; runtime build/import has not yet been tested. Test a new island and an island reset on PaperSpigot 1.8.8 / Minecraft 1.8.9: spawn safety, portal and hologram alignment, Jerry, starter chest contents, starter minion support, the intentional inter-island gap, torch/log details, biome updates, and relog/restart persistence. Existing island terrain is not automatically migrated; new creations and resets use the scanned layout.

### Island reset and containers

- `IslandManager.resetIsland()` closes inventories opened by online players inside the old island, removes the owner's tracked minions/Jerry/portal holograms, and teleports online visitors to their own islands.
- Reset allocates the next persisted `IslandGrid` position and relocates the existing `IslandData` record. `IslandBuilder.buildStarterIsland()` then resets the spawn/Jerry offsets and creates the starter layout at the new center. The full-volume `IslandBuilder.clearArea()` scan is no longer called by reset.
- The former island's blocks, containers, inventories, and non-managed entities remain at their old coordinates. That area no longer maps to an owned island; the normal `IslandListener.canModify()` ownership check therefore denies non-admin block placement/breaking and protected-container access there. This abandoned-area behavior is intentional in the current relocation design.
- Player inventory, island progression/settings, purse/bank values and island ownership remain attached to the relocated record.
- Relocation is source-updated only. Test repeated reset/grid-index persistence, old minion/Jerry cleanup, visitors, locked old containers, the new starter island, relog and server restart on PaperSpigot 1.8.8.

### Minion chunk unload/reload progress

- Minion chunks record unload/load transitions through `MinionListener`; the runtime-only loaded marker is held in `MinionData`. `MinionManager` uses `World.isChunkLoaded(x >> 4, z >> 4)` for observational checks so polling does not itself load inactive chunks.
- When a minion's chunk becomes active, `MinionManager` uses `MinionMath.computeOfflineItems()` and the configured `gameplay.max-offline-hours` cap to catch up full production cycles once, then preserves the remainder of the current two-action cycle in `lastTickMillis`.
- The normal startup offline-progress path uses the same calculation. The tick loop also detects a loaded chunk whose marker is still false as a fallback.
- The chunk-reload implementation is code-reviewed but not yet tested in a running PaperSpigot 1.8.8 server. Verify storage-full behavior, hopper sales, fuel, repeated unload/reload, and restart scenarios.

- A compiler scan identified an undefined `chunk` variable in MinionManager's intentional despawn load path; the source now calls `loc.getChunk().load()`. This is a source correction only. A full Maven build and runtime chunk lifecycle tests remain pending.

- During multi-item offline production, `MinionManager.addResource()` now attempts the installed compactor immediately when storage insertion fails, retries the pending item, and retains the final end-of-batch compaction pass. This is source-updated only; verify long offline batches, compactor output merging, storage-full cases and Budget Hopper behavior on PaperSpigot 1.8.8.

### Skills, collections and progression

- Per-player progression is stored in `plugins/SoloSkyblock/data/progression.yml`.
- Active skill XP sources: mature crop harvests (Farming), stone/ore blocks (Mining), logs (Foraging), hostile monster kills (Combat), successful fishing catches (Fishing), and crafting (Carpentry).
- Enchanting, Alchemy, Runecrafting, Social, Dungeoneering and Taming are listed in the skill menu but have no gameplay XP source in this phase. Do not describe them as active.
- Skill XP uses the configurable quadratic threshold `base * (level + 1)^2`; default base is 50 and max level is 50.
- Skill level-ups award configurable SkyBlock XP and Purse coins. Collection tier-ups award SkyBlock XP. SkyBlock Leveling uses a separate overall XP total.
- Collection tracking currently covers the 77 catalog entries; the seven Boss entries are non-trackable placeholders.
- Four quests have event-backed objectives: Skyblock Basics, First Harvest, Mining Starter and Minion Helper. Quest rewards are marked complete before payout so the same objective cannot grant a reward twice.
- Custom stacked crafting is cancelled by `RecipeManager` and recorded there manually. Vanilla crafting is recorded by `ProgressionListener`; the two paths must not both award the same craft.
- Minion collection progress is based on the number of items actually inserted into the player's inventory, not the amount originally stored in the minion.
- Ground-item collection progress uses the pickup event's remaining stack count, so partial pickups only add the amount actually collected. ProgressionListener tags player-placed logs, mining blocks and whole-block crop resources (pumpkin, melon, sugar cane, cactus and mushrooms), while age-based crops (wheat, carrots, potatoes, nether wart and cocoa) remain eligible for mature-harvest Farming XP and First Harvest quest progress. Manually player-dropped items are tagged to prevent pickup credit. The placement metadata is runtime-only, and placed-block drops/container-origin item credit remains a known collection loophole.
- A short XP action-bar message temporarily replaces Health/Defense/Mana for about 1.4 seconds; the normal HUD returns automatically. Global and personal action-bar settings still apply.
- Calendar and event countdowns are deterministic/informational. This phase does not run event gameplay or spawn special event mobs.

### Storage and Phase 1 placeholders

- Global Ender Chest pages 1-3 have persistent storage in `plugins/SoloSkyblock/data/storage.yml`; pages 4-6 remain locked. Storage slots are 0-44; the bottom navigation row is protected.
- Bags, pet ownership/equipment/leveling, additional profile creation, Wardrobe storage and non-island Fast Travel destinations are not implemented. Their menu entries explain the current limitation and must not be treated as functional systems.
- Personal Settings can toggle the existing Action Bar and Scoreboard. Disabling the Scoreboard unregisters Wabi's sidebar objective while retaining the Tab stat teams. Pet-related settings have no visible gameplay effect until pet gameplay exists.
- Profile and menu tooltips display only stats actually computed by the current `PlayerStats`; additional Fakepixel stats are not fabricated.
- The Recipe Book reference target of 642 belongs to Fakepixel. SoloSkyblock unlock progress counts only the project's tracked recipes. The progression category overview routes into the existing Wabi recipe viewer; the category taxonomies are not identical.

### Tab list and damage feedback

- The Tab list retains all online players and adds current health, defense, mana, and strength around each player name.
- A short-lived invisible marker ArmorStand displays the damage amount above a mob hit by a player; the displayed amount has no leading minus sign.
- Dropped generic vanilla items default to COMMON; registered SkyBlock items retain their configured rarity.

### Combat, critical hits and magic damage

- Player melee damage uses the larger of the vanilla hit and `(Damage × 0.1) + (Strength × 0.05)`, then rolls `critChance` against a random value in `[0, 100)`. A critical hit multiplies the current event damage by `1 + critDamage / 100`.
- `Combat.isMagic()` suppresses the melee bonus and critical-hit roll while an ability applies magic damage. `Combat.magicDamage()` clears the target's no-damage ticks before applying the player-attributed hit.
- Hyperion's Wither Impact uses 40 base magic damage, scaled by `1 + max(0, Intelligence) / 100 × 0.3` (30% additional damage per 100 Intelligence). Critical hits use sparkle markers in the floating damage display.
- **Verification status:** formulas and event integration are source-updated; run a fresh Maven build and verify melee scaling, crit probability/multiplier, Hyperion at multiple Intelligence values, magic-hit damage without melee/crit modifiers, and displayed damage on PaperSpigot 1.8.8.
### AOTE / AOTV / Hyperion teleport
- `Transmission.instant()` follows the crosshair through passable blocks and returns the furthest player-sized position within the item's range. It checks the full 1.8-block player height and does not require a supporting floor, so AOTE and normal AOTV Instant Transmission work while airborne.
- AOTE remains 8 blocks / 50 mana; AOTV remains 9 blocks / 50 mana. Both retain the +50 Speed buff for 3 seconds. AOTV now supports sneak + right-click Etherwarp: the first safe solid block hit within 57 blocks is selected, with two clear body blocks required (180 mana).
- The grid treats unloaded chunks and world-height limits as non-passable, and rejects liquids, fire, cactus, webs and portals as traversal space. Destination checks continue to enforce private-island visitor permissions. Etherwarp additionally rejects unsafe partial-block/hazard landing surfaces.
- `SmoothTeleport` uses 1.8 relative rotation flags to preserve the camera. The CraftBukkit/Spigot NMS teleport routine dispatches `PlayerTeleportEvent` itself; the helper detects cancellation by verifying that the server-side player position changed. If the 1.8 NMS method is unavailable, normal Bukkit teleportation is used.
- Hyperion remains 10 blocks / 150 mana with its 500 ms cooldown, healing and hostile-mob damage. Its Wither Impact now still executes at the player's current position when no new teleport destination exists; this prevents repeated same-block/no-op targeting from aborting the entire ability. The short 50 ms interaction debounce only suppresses duplicate click events.
- Unit coverage: airborne open-space movement, collision stop-short behavior, no-op rejection, body collision, Etherwarp headroom and range. **Verification status:** Java 8 source compatibility and pure geometry smoke tests checked; full Maven build and PaperSpigot 1.8.8 in-game regression tests remain pending.
### Skyblock Menu star

- Slot 9 is hotbar index 8.
- Direct left/right clicks open the menu.
- Click, shift-click, number-key swap, cursor swap, drag, and drop paths are guarded.
- Star is excluded from death drops.
- Existing slot-9 items are moved elsewhere or dropped nearby with a warning if the inventory is full.

### Admin give command overflow

- `/sbitem` and `/minion` use `AdminCommand.giveOrDrop()`. Inventory insertion is followed by dropping only the uninserted overflow stacks, so the total delivered amount must equal the requested amount.
- The overflow fix is committed on `wabi-test`; full/partial inventory behavior still requires in-game verification.

### Admin testing tools

- `/sbadmin` opens the admin-only test menu.
- Damage Dummy spawns a high-health zombie; its nameplate reflects remaining HP, knockback velocity is reset every tick, and it drops no items or experience.
- Stat Item Studio creates tagged test equipment with a default COMMON rarity. Supported stats are Health, Defense, Strength, Damage, Crit Chance, Crit Damage, Speed, and Intelligence (maximum Mana). Left/right clicks adjust by 10; shift-click adjusts by 100.
- The Admin Item Browser is divided into categories and now lists registered custom SkyBlock items plus minion tiers rather than enumerating all vanilla Bukkit materials. Items are created from their registered definitions so custom IDs and metadata are retained. User reports the overall Admin GUI works as expected; item-by-item category coverage, exact grant amounts and overflow remain individually unverified.
- Give Coins offers 1K, 10K, 100K, and 1M presets, plus a custom chat amount accepting K/M/B suffixes. Coins are added to the player's Purse.
- Admin Flight toggles flight in Survival or Creative. Refill Health & Mana restores health and current maximum mana.
- Damage dummies are runtime-only entities and can be removed from the admin menu.

### GUI item safety

- Custom menu drag actions are cancelled in the shared GUI listener.
- Minion inventory interactions have their own listener and should be checked when modifying GUI protections.
- When adding a new GUI, add its holder to the drag-protection logic and review click/shift-click/number-key paths too.

- Removed unused private `PlayerManager.getSkyblockDate()` and `getSkyblockTime()` methods; the active sidebar already uses `CalendarMath`. This is dead-code cleanup only and should not change displayed date/time.
- Mob nameplate level is explicitly set to `1`; the previous Monster/non-Monster ternary returned `1` in both branches. No gameplay behavior changed.

### Builder's Wand

- `item/SkyblockItemRegistry.java` registers the Builder's Wand and currently describes a maximum of 64 blocks per click.
- `item/ItemAbilityListener.java`, `useBuildersWand()`, currently enforces a hard-coded 64-block placement cap. It searches connected matching blocks, consumes the matching material from the player's inventory, and checks island bounds before each placement.
- **Deferred user request (2027-01-02):** raise the cap to 400 blocks per click and update the item lore. The user explicitly asked not to implement this yet. No source change has been made.

## Known limitations and test status

- Floating damage ArmorStands are now tracked by PlayerListener, removed from the tracking set after their normal one-second lifetime, and force-removed on plugin shutdown. Source-reviewed only; stop/restart immediately after a mob hit and confirm no invisible stand remains.
- Sidebar scoreboards now diff each player's previous lines and scores, removing only stale entries and setting only changed scores. This avoids clearing/rebuilding the entire scoreboard each update. Source-reviewed only; verify no flicker, stale text or Tab-list regressions.
- Hyperion's Wither Impact damage loop now targets `Monster` entities only; passive animals and neutral creatures are excluded. Source-reviewed only; test hostile mobs, farm animals, villagers and Jerry.
- Jerry's global protection/recovery scan now runs every 20 ticks (once per second) instead of every tick. This reduces world-entity scans; verify the recovery interval is still fast enough and that Jerry remains safe from fire, void falls and knockback.
- Removed the global `ItemSpawnEvent` COMMON-lore rewrite so generic vanilla drops preserve native stack metadata; explicit rarity on registered SkyBlock/admin items remains. Source-reviewed only; verify identical vanilla drops merge and custom item rarity remains.
- Timber Axe extra logs now record Foraging progression before `breakNaturally()`, skip `sb_placed` logs and remain inside island bounds. Source-reviewed only; verify no duplicate XP for the starting block and no reward for placed logs.
- Reforge now copies the original item's vanilla enchantments onto the rebuilt item before replacing the held stack. Source-reviewed only; verify multiple enchantments/levels survive reforging.
- IslandListener now applies island ownership/admin checks to bucket filling and right-click access to chests, furnaces, hoppers, droppers and dispensers in the island world. Source-reviewed only; verify owner, visitor, admin and unrelated-world behavior with two players.
- Plumber's Sponge now requires an owned island/admin access and checks every water block against the authorized island bounds; outside-island and visitor use is rejected before cooldown. Source-reviewed only; test center/edge/outside cases.
- Speed buffs are keyed by ability (`aote`, `rogue`), so repeated casts refresh the same buff instead of stacking duplicates; distinct abilities still combine. Source-reviewed only; verify stat totals and independent expiries.
- Safe YAML persistence is implemented for islands, minions, progression and storage. Load failures abort plugin startup and the shutdown save guard prevents overwriting damaged files; backup recovery is manual from the sibling `.bak` file. This is source-reviewed only. Test corrupt syntax, backup rotation, filesystem replace fallback where available, and normal relog/restart persistence on the target server.
- Open Ender Chest pages are explicitly flushed during `onDisable()` before the final storage save. Source-reviewed only; test server stop with page open for both insertions and removals, then inspect for loss or duplication.
- Minion accessory installation now updates the clicked inventory slot directly through `InventoryClickEvent` and consumes the new accessory before returning the previously installed one. This is source-reviewed only; verify single-item and stacked fuel, hopper, compactor and Super Compactor installation/replacement on PaperSpigot 1.8.8.
- Oak Minions now plant only on designated outer tree spots with three AIR blocks and harvest only their exact LOG/LOG/LEAVES tree shape. Source-reviewed only; verify nearby chests, log walls and mixed player-built columns remain untouched.
- Picking up a minion now returns normal coal fuel as vanilla `COAL` instead of looking it up as a custom item. Source-reviewed only; verify exact returned quantities for normal and custom accessories.

- **Minion fuel duration — known limitation / requested fix (2027-01-02):** `MinionListener` consumes one Coal or Enchanted Coal from the player's inventory when installed, but `MinionData` stores only a fuel ID and `MinionMath` applies a constant speed bonus (+5% Coal, +10% Enchanted Coal) without a timer. Consequently these fuels remain active indefinitely, like the intended unlimited Enchanted Lava Bucket (+25%). The user requested finite Coal/Enchanted Coal fuel. Implement only after durations and offline/chunk-unloaded countdown policy are specified. Relevant files: `minion/MinionListener.java`, `minion/MinionData.java`, `minion/MinionManager.java`, `minion/MinionMath.java`, `minion/MinionGUI.java`.
- Compactor output that cannot fit in nominal minion storage is retained in the storage list, shown in otherwise locked GUI slots where available, and included by Collect All/pickup. The info item reports stored slots. Source-reviewed only; verify over-capacity output persistence and exact retrieval.
- ProgressionListener tags player-placed resource blocks and suppresses XP/quest credit when they are broken; manually player-dropped items are tagged to prevent re-pickup collection credit. Source-reviewed only; runtime metadata is lost on restart, and collection from placed-block drops/chest-origin items remains open.
- `RecipeManager` now protects tagged custom items from accidental vanilla placement, enchanted-lava bucket emptying, furnace smelting/burning and 2x2/3x3 vanilla crafting, while allowing registered custom recipes and minion placement. Source-reviewed only; test each path on Spigot/Paper 1.8.8.
- `/is setspawn` now rejects positions without clear head/feet space and a solid support block within two blocks. Void rescue resets an unsafe saved spawn to the starter bedrock location before teleporting and charging the configured penalty. Source-reviewed only; test broken support and repeated rescues.
- Minion chunk-state checks in `MinionManager` and `MinionData` now use non-loading world coordinate checks, including constructor initialization. Source-reviewed only; verify inactive chunks are not repeatedly loaded and intentional entity cleanup still loads when required.
- Startup and chunk-reload catch-up now preserve the capped elapsed-time remainder of a minion's two-action production cycle. Source-reviewed only; verify partial cycles accumulate without double counting across repeated reloads and restarts.
- Shop arbitrage prices were raised to 96 coins for 64 cobblestone and 32 oak logs. The source sell rates are 1 coin per cobblestone and 2 coins per oak log. This is source-reviewed only; verify buy/sell purse deltas in game and review any future Sell All offers against their NPC value.
- No automated workflow or CI status was reported for the latest branch commits at the time this index was created.
- Phase 1 progression integration on `wabi-test` is newly added and still requires a clean Maven build plus in-game verification on PaperSpigot 1.8.8.
- Verify XP rates and crop maturity, collection counts, minion partial-collection amounts, custom/vanilla recipe unlocks, quest rewards, and save/reload before balancing.
- Verify the XP action-bar override with rapid repeated XP gains, disabled HUD settings, player reconnect and server restart.
- Raycast teleport changes for AOTE/AOTV/Hyperion have code-review coverage only; in-game verification of targeting, landing clearance, view preservation, private-island restrictions, and failure costs is still required.
- The current Calendar event schedule is informational only; event gameplay and rewards are not implemented.
- Bags, Pets, multi-profile support, Wardrobe storage, Jerry's Workshop transfer and non-island warps remain unavailable.
- A successful Maven build and in-game test of the newest changes have not yet been confirmed.
- Test death/respawn behavior on the exact server fork in use. Keep Inventory and instant respawn must be tested together with island spawn restoration and the Nether Star.
- The Bank is a simplified Starter-tier implementation, not a complete reproduction of every Hypixel Bank feature.
- The portal frame currently provides a local interaction/notice rather than a real Hub server transfer.
- Nether portal travel for hostile mobs into/out of the private-island world and Nether-portal mob spawns there are cancelled.
- Jerry has AI disabled through `util/NoAi.java` and is pinned to the saved Move-Jerry location by the periodic safety scan; test moving him repeatedly and verify exactly one Jerry remains. A legacy duplicate whose nameplate has already changed from `Move Jerry` to a generic villager name cannot be identified safely from its name alone.
- AOTE/Hyperion path checks need in-game testing against walls, ceilings, diagonal corners, and different viewing angles.
- Verify Tab prefix/suffix rendering with multiple players on PaperSpigot 1.8.8; the legacy 1.8 scoreboard limit is 16 characters for each prefix and suffix.
- Floating damage indicators and COMMON rarity on generic drops require in-game verification.
- Bank transfers are persisted and shown read-only in the Bank history item lore.
- The categorized Recipe Book lists registered custom items without crafting recipes as locked display entries; those entries are not craftable.
- Admin tools and new GUI changes require a fresh build and in-game test on PaperSpigot 1.8.8.
- Any feature not explicitly listed as implemented above should be treated as unverified until its code and runtime behavior are checked.

## Maintenance rules for this file

Whenever a feature is changed:

1. Update the relevant feature row with its source entry points and config keys.
2. Update **Important current behavior** if player-visible behavior changes.
3. Add new limitations under **Known limitations and test status**.
4. Mark the feature as untested until a build or in-game test has actually passed; do not infer test success from a source-code review.
5. Keep this file specific to the branch named at the top. If the branch is renamed, update the branch label.
6. Do not treat this file as proof that code works. Use it to locate code quickly, then inspect only the relevant source files.

## Latest build verification

- A local `mvn clean package` on commit `fc158260e416c7893029689ce6370d62186c82a2` exposed an extra closing brace in `island/IslandManager.java` immediately after `isSpawnHazard()`. It prematurely closed the class and caused cascading compiler errors.
- The extra brace was removed in a follow-up source commit. No island logic was changed by that syntax correction.
- **Build status:** rerun `mvn clean package` from `plugin/` on the corrected branch head. A successful build has not yet been confirmed; do not install a JAR until Maven reports `BUILD SUCCESS`.

- The next clean build then exposed a duplicate local `pdata` declaration in `PlayerManager.updateScoreboard(Player)`. The redundant declaration was removed; the method reuses the already loaded player data. Rebuild is pending.

- The next build exposed `STONE_BRICK_STAIRS`, which is not a Material constant in the targeted Spigot 1.8.8 API. That case was removed because the same legacy block is already covered by `SMOOTH_STAIRS`. Rebuild is pending.

- A subsequent build compiled all main sources but failed while compiling the tests: `LevelingMathTest` expected fifteen PlayerStats fields that are not implemented by the current `PlayerStats` class/`StatType` enum, and several expected defaults were incorrect. The stale test was narrowed to the currently implemented stats and their declared defaults; no gameplay stats were added. Rerun `mvn clean package` to verify tests and packaging.


## Temporary Paper 1.8.8 test server (GitHub Codespaces)

- This is an optional, disposable test environment, not a production host and not part of the plugin JAR. It runs PaperSpigot 1.8.8 build 445 with the plugin built from the checked-out branch.
- Files: `.devcontainer/devcontainer.json`, `scripts/setup-codespace-server.sh`, `scripts/start-codespace-server.sh`, `scripts/stop-codespace-server.sh`, and `server/README.md`.
- Create a Codespace from the `wabi-test` branch. The post-create setup installs Java 8/Maven support and the Playit agent, runs `mvn clean package`, verifies the official Paper 1.8.8 build SHA-256, leaves `eula=false`, and copies the resulting plugin JAR into the ignored `server/plugins/` directory. The owner must read and explicitly accept the Minecraft EULA before starting the server.
- After the owner accepts the EULA, the start script launches the server and Playit agent in separate tmux sessions. Server port: TCP 25565. The server uses online authentication and a whitelist; the operator must whitelist the intended Minecraft Java username before joining.
- The Playit tunnel is created and claimed by the account owner through the Playit dashboard. Only the Minecraft Java preset/free endpoint is required; do not choose custom TCP or any paid add-on.
- Server binaries, world data, plugin data, logs, whitelist and server configuration are ignored by Git and stay inside the Codespace. Do not commit them.
- Build target: Java 8 bytecode; runtime: Java 8; test server: PaperSpigot 1.8.8 build 445. The Codespace must be stopped after the test session. See `server/README.md` for the startup, connection, whitelist, update and shutdown steps.


## Admin input, bank, recipe, combat, grappling and minion update (2027-01-02)

Source update from the supplied `notes-update.patch`, applied to `wabi-test`. This section records implementation; runtime verification is still pending.

- **Temporary sign input:** added `util/SignInput.java`, registered and cleaned up by `SoloSkyblockPlugin`. It uses a temporary sign above the player to collect a line of text, supports commas and `k`/`m`/`b` suffixes, times out unanswered requests, and removes temporary signs on completion, quit, or plugin shutdown. Used by the admin stat editor and custom bank transfers.
- **Admin tools:** redesigned the admin menu and categorized item browser. The browser now draws from registered custom SkyBlock item definitions and minion tiers I–XI; it no longer enumerates the entire vanilla Bukkit material list. Right-click gives the item's maximum stack size. The stat editor accepts typed numeric values (clamped to -10,000..10,000). The Damage Dummy is now a single-use custom item: right-click to place it, then right-click the dummy to open its pickup menu.
- **Bank transfers:** the transfer menu now exposes Deposit All / Withdraw All, 25%, 50%, and custom amount input. Custom amounts are validated against purse balance, bank capacity, or bank balance before the transfer.
- **Recipe navigation:** recipe categories in the Recipe Book open their corresponding recipe lists directly. The recipe list and preview screens have revised back/close controls and page labels. Recipe entries are now sourced from the registered recipe manager and catalog mapping; confirm in-game that all intended recipes remain visible, especially entries that previously appeared as locked definitions.
- **Combat and player survival:** Strength now multiplies the full non-magic hit by `1 + max(0, Strength)/100`. Critical damage keeps the existing `1 + max(0, Crit Damage)/100` multiplier. Hunger is disabled, vanilla satiated regeneration is cancelled, and SkyBlock health regeneration is applied every four ticks (two seconds) using the current maximum-health-based formula in `PlayerManager`. Critical damage indicators use colored digits and revised positioning.
- **Grappling hook / teleport:** grappling-hook velocity now scales with hook distance and height, and a fall event within the ten-second safe-landing window is cancelled. AOTE no longer sends the old “blocks in the way” message after its resolver returns. Hyperion's click gate was reduced from 500 ms to 50 ms; verify repeated activation and mana behavior in-game.
- **Minion crops:** Wheat minions accept SOIL, DIRT, or GRASS under empty crop positions, till the block to SOIL, plant mature crops, and clear harvested crops to AIR. Minions fill empty crop positions before harvesting and avoid selecting the same last-broken position on consecutive harvest actions when alternatives exist.

**Source entry points:**

- `plugin/src/main/java/com/soloskyblock/SoloSkyblockPlugin.java`
- `plugin/src/main/java/com/soloskyblock/util/SignInput.java`
- `plugin/src/main/java/com/soloskyblock/gui/AdminGUI.java`
- `plugin/src/main/java/com/soloskyblock/gui/MenuListener.java`
- `plugin/src/main/java/com/soloskyblock/gui/RecipeBookGUI.java`
- `plugin/src/main/java/com/soloskyblock/gui/RecipeViewerGUI.java`
- `plugin/src/main/java/com/soloskyblock/gui/SkyblockMenuGUI.java`
- `plugin/src/main/java/com/soloskyblock/combat/CombatMath.java`
- `plugin/src/main/java/com/soloskyblock/player/PlayerListener.java`
- `plugin/src/main/java/com/soloskyblock/player/PlayerManager.java`
- `plugin/src/main/java/com/soloskyblock/item/ItemAbilityListener.java`
- `plugin/src/main/java/com/soloskyblock/item/SkyblockItemRegistry.java`
- `plugin/src/main/java/com/soloskyblock/minion/MinionManager.java`

**Verification status:** source patch applied and blob hashes matched the supplied patch. Maven build, PaperSpigot 1.8.8 startup, and all listed in-game regressions remain pending for this update. Do not treat this entry as proof of runtime success.


## Runtime regression results — 2027-01-02

Local environment: PaperSpigot 1.8.8 build 445, Java 21, plugin built from
`wabi-test` commit `31a2d6b`. Maven `clean package` completed successfully:
55 tests, 0 failures, 0 errors, 0 skipped. The installed plugin enabled and
reported 2 islands, 2 minions and 37 custom items loaded.

User-reported smoke-test results:
- Admin GUI layout/basic operation: passed.
- Temporary sign input and Bank custom input: passed.
- General combat: passed at the available stat levels; higher-stat Strength/
  critical scaling has not been quantitatively tested.
- Teleport: smooth movement, less repetitive failure messaging, and repeated
  Hyperion casts: passed. The full obstacle, failed-use mana, and permission
  matrix remains untested.
- Wheat minion: tilling SOIL/DIRT/GRASS, planting mature crops, harvesting,
  and not breaking occupied crop positions: passed.
- Oak minion: blocked planting columns are not overwritten; available positions
  are used. When no valid positions remain, the minion still generates logs.
- Island reset with filled chests: no ground item ejection observed.
- Jerry reset/recovery: reported working.
- Ender Chest shutdown/recovery, minion storage, and offline compactor tests:
  not performed; do not mark them verified.
- Visitor access and old-island protection: deferred / not tested.

### Oak/Wheat no-target fallback

`MinionManager.performAction()` explicitly calls `addResource(data, 1)` for
Oak and Wheat minions when both place-target and harvest-target lists are empty.
This explains resource generation while every planting position is blocked or
otherwise invalid. Treat this as current designed fallback behavior pending a
product decision; do not classify it as an unintended block placement or
harvesting regression.

