# SoloSkyblock (1.8.8 / 1.8.9)

A Hypixel Skyblock-inspired **Private Islands** plugin for **Minecraft 1.8.8 / 1.8.9** servers (Spigot, PaperSpigot, TacoSpigot, PandaSpigot, SportPaper, etc.).

Compiled with **Java 8 bytecode** (`--release 8`) against `org.spigotmc:spigot-api:1.8.8-R0.1-SNAPSHOT` so the built JAR runs cleanly across **Java 8, 11, 17, and 21** server runtimes.

## Features

- **Authentic Hypixel Skyblock Starter Island**
  - Dedicated void world (`soloskyblock_islands`) with spiral-grid island isolation (1024-block spacing, 161×161 buildable bounds).
  - Iconic main floating island with bedrock spawn anchor, rounded dirt/stone underside, exposed ores, and the classic oak tree.
  - Starter Chest containing Lava Bucket, 2× Ice, Oak Sapling, Wheat Seeds, Apples, Rookie Pickaxe, and an Island Guide book.
  - Working **Cobblestone Minion (Tier I)** pre-placed on a 5×5 cobblestone mining pad.
  - **Jerry** villager NPC with right-click menu (Move Jerry egg, Biome Selector, Island Settings, Shop).
  - Second **Portal Island** across a void gap with a glowing Hub Portal frame, natural pond with sugar cane, wheat patch, flowers, and ore pockets.
- **Working Minions System (Tiers I–XI)**
  - 7 minion types: `COBBLESTONE`, `COAL`, `IRON`, `GOLD`, `DIAMOND`, `OAK`, `WHEAT`.
  - Mini ArmorStand avatars with dyed leather armor, tool upgrades by tier, arm swing & rotation animations, and floating holograms.
  - Full 54-slot Minion GUI (Collect All, Upgrade in-place, Pick Up Minion, Info, Ideal Layout indicator).
  - Fuel slot (`Coal` +5%, `Enchanted Coal` +10%, `Enchanted Lava Bucket` +25%), Upgrade slot (`Compactor`, `Super Compactor 3000`), and Automated Shipping slot (`Budget Hopper`, sells overflow at 50% NPC value).
  - Offline resource generation on reload/restart (configurable cap, default 48h).
  - Persistent YAML storage in `plugins/SoloSkyblock/data/minions.yml` and `islands.yml`.
- **Custom Items, Reforges & Stacked Recipes**
  - Zero-NMS invisible lore metadata codec (`ItemTagUtil`) compatible with all 1.8.8/1.8.9 forks.
  - Authentic rarity colors, stat lines, abilities, and bold footers.
  - Iconic items: **Aspect of the End (AOTE)**, **Hyperion**, **Rogue Sword**, **Aspect of the Jerry**, **Grappling Hook**, **Jungle Axe**, **Treecapitator**, **Rookie Pickaxe**, **Stonk**, **Magical Water Bucket**, **Plumber's Sponge**, **Builder's Wand**, **Day/Night Savers**, **Move Jerry**, **Compactor**, **Super Compactor 3000**, **Budget Hopper**, **Enchanted Lava Bucket**, **Enchanted Materials**, **Farm Suit**, and **Lapis Armor**.
  - Classic Hypixel stacked crafting recipes (160× Enchanted cross pattern, 80× Minion I crafts, AOTE, upgrades) plus an in-game 3×3 **Recipe Viewer**.
  - Blacksmith **Reforge** GUI (`/reforge`) for custom swords and armor.
- **Skyblock HUD & Island Controls**
  - Action Bar HUD (`Health / Defense / Mana`) via safe 1.8.8 reflection (gracefully degrades if a fork differs).
  - Live Sidebar Scoreboard (Skyblock season/date/time, location, purse, bank, placed/max minions).
  - Skyblock defense mitigation formula, mana regeneration, dynamic speed stat, void rescue (returns to island spawn instead of killing you), and Skyblock mob health nameplates.

## Building

Requires Java 8+ and Maven 3.6+:

```bash
cd plugin
mvn clean package
```

Output JAR: `plugin/target/SoloSkyblock-1.0.0.jar`

Drop the JAR into your 1.8.8/1.8.9 server's `plugins/` folder and start the server.

## Commands

| Command | Description |
| --- | --- |
| `/is` (`/island`) | Teleport to your Private Island (auto-creates on first join) |
| `/is setspawn` | Set your island spawn point |
| `/is biome [name]` | Change your island biome (menu or direct name) |
| `/is jerry` | Open Jerry's menu |
| `/is border` | Show island boundary particles |
| `/is info` | Display island info, coordinates, biome, minions, and coins |
| `/is reset` | Reset your Private Island (with confirmation GUI) |
| `/sb` (`/sbmenu`, `/menu`) | Open the 54-slot Skyblock Menu |
| `/craft` | Open a portable 3×3 crafting table |
| `/shop` | Open the Island Merchant (buy supplies/items & sell resources) |
| `/reforge` | Open the Blacksmith Reforge GUI |
| `/skills [skill]` | Open the Your Skills menu (12 skills) |
| `/collection` (`/collections`) | Open the Collections menu (77 items, 6 categories) |
| `/recipes` (`/recipebook`) | Open the Recipe Book with real recipe-unlock progress |
| `/warp [name]` (`/warps`) | Open Fast Travel or warp (`/warp is` teleports to your island) |
| `/storage` (`/enderchest`, `/ec`) | Open the global Ender Chest (pages 1-3 working) |
| `/bags` | Open Your Bags menu |
| `/pets` | Open the Pets menu |
| `/profiles` | Open Profile Management |
| `/viewsettings` (`/settings`) | Open Skyblock Settings |
| `/quests` (`/questlog`) | Open the Quest Log |
| `/coins [balance\|give\|take\|set]` | View or manage purse/bank coins |
| `/sbitem <id> [amount] [player]` | Give a custom Skyblock item *(admin)* |
| `/minion <type> [tier] [player]` | Give a working Minion item *(admin)* |

## Phase 1 Progression Systems (Fakepixel-style)

- **Skyblock Menu layout** — upgraded to the observed 54-slot Fakepixel layout. Slot 13 shows all 22 profile stats, slots 19-33 and 47-50 hold the new menus, and the existing Minions, Island Merchant, Blacksmith Reforge, Jerry, Teleport, Reset and Island Settings buttons stay in slots 10, 11, 12, 15, 16, 26 and 45.
- **Skills (12)** — Farming, Mining, Combat, Foraging, Fishing, Enchanting, Alchemy, Runecrafting, Social, Carpentry, Dungeoneering, Taming. XP is stored per player in `data/progression.yml`. Level `L -> L+1` needs `base * (L + 1)^2` XP (`base = 50`, so Level 0 → 1 needs 50 XP); the base and rewards are configurable under `progression:` in `config.yml`.
  - Active XP hooks: crops (Farming), stone/ores (Mining), logs (Foraging), hostile mob kills (Combat), fishing catches (Fishing), crafting (Carpentry).
  - Skills without a gameplay source yet (Enchanting, Alchemy, Runecrafting, Social, Dungeoneering, Taming) start at 0 and are marked "XP hook: not available yet in this phase".
- **Collections (77 items in 6 categories)** — Farming 20, Mining 22, Combat 11, Foraging 6, Fishing 11, Boss 7. Item counts come from pickups, crafting results and minion collection. Tiers unlock at 10, 25, 50, 100, 200, 500, 1,000, 2,500 and 5,000 items. Boss entries are placeholders (no boss system yet).
- **Recipe Book** — keeps the existing recipe viewer. Tracks unlocks for the project's 32 real recipes (23 custom stacked recipes + 9 vanilla crafting recipes) when you craft them. The Fakepixel category counts (162/234/87/81/40/21/136/39/24) are shown only as reference targets; Trades is marked as not available yet.
- **SkyBlock Leveling (Classic Mode)** — XP from skill level-ups (+5), collection tier-ups (+4) and quest completion. Level `L` needs `100 * L^2` total XP.
- **Quest Log** — Skyblock Basics (break a log, craft a workbench, craft a wood pickaxe, talk to Jerry), First Harvest (10 crops), Mining Starter (10 stone/ore blocks), Minion Helper (collect 10 items from a minion). Rewards grant SkyBlock XP and coins once.
- **Calendar and Events** — deterministic 20-minute SkyBlock day. At install time the clock reads Early Autumn 20th, 1:30pm with Farming Contest as the next event. Also shown on the scoreboard.
- **Fast Travel** — all 13 scanned warps are listed. Only Private Island (`/warp is`) has a real destination; all other warps report that they are not available on this server yet.
- **Storage** — working per-player Ender Chest with 3 unlocked pages (45 slots each) saved in `data/storage.yml`. Pages 4-6 and Backpacks are clearly marked as locked / not available in this phase.
- **Bags** — Sack of Sacks, Fishing Bag, Potion Bag, Quiver, Accessory Bag (locked behind real collection tiers) and Time Pocket (not released). Bag storage itself is a placeholder in this phase.
- **Pets** — empty pet list, Pet Score 0 with the scanned reward tiers, plus stored Convert and Hide toggles. No fake pets.
- **Profiles** — shows the current profile, playtime and stats. Extra profiles and locked slots are marked as not available in this phase.
- **Settings** — Personal Settings (persistent scoreboard, action bar, hide pets, convert pet, paper icons toggles), Island Management, and Island Settings (existing GUI).
- **Persistence** — `plugins/SoloSkyblock/data/progression.yml` and `plugins/SoloSkyblock/data/storage.yml` use the same YAML style as islands and minions.

Known placeholders in this phase: Wardrobe storage, Jerry's Workshop event warp, Personal Bank collection requirement (bank stays open), Bags storage, Pets, extra Profiles, Trades, Island Browser, Backpacks, boss collections, and the 6 skills without XP hooks.

See [docs/ITEMS_AND_COMMANDS.md](docs/ITEMS_AND_COMMANDS.md) for the full list of item IDs and minion types.
