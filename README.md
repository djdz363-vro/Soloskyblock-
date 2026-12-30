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
- **Personal Bank with Interest**
  - **`/bank`** opens the Personal Bank GUI from anywhere; `/bank balance` shows your Purse and Bank balances.
  - Quick transfers: `/bank deposit <amount|percent%|all>` and `/bank withdraw <amount|percent%|all>`. Amounts also accept Hypixel-style `k` / `m` suffixes (for example, `250k` or `1.5m`).
  - Starter account storage is capped at **50,000,000 coins**. Deposits are limited to the available purse balance and remaining bank capacity.
  - Hypixel Starter interest: **2% on the first 10,000,000 bank coins plus 1% on the next 5,000,000**, capped at **250,000 coins per 31-hour season**. Missed seasons are processed sequentially with compounding; interest cannot push the balance above the Starter storage cap.
  - Interest is applied lazily on join, when opening the Bank, and before `/bank` balance or transfer operations. The default offline cap is disabled.
  - Existing `config.yml` files are migrated once to this interest model. This replica uses one Starter tier, anchors each island's timer independently, and does not implement Hypixel's bank upgrades, Museum bonuses, transaction history, or access cooldown.
- **Death & Respawn Rules**
  - Keep Inventory is enabled by default: players retain their items on death.
  - Instant respawn is enabled by default using the Spigot 1.8.8/1.8.9 respawn API; island respawn location and the locked Nether Star are restored.
  - Both behaviors can be toggled with `gameplay.keep-inventory` and `gameplay.instant-respawn` in `config.yml`.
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
| `/sb` (`/sbmenu`, `/menu`) | Open the Skyblock Menu |
| `/craft` | Open a portable 3×3 crafting table |
| `/shop` | Open the Island Merchant (buy supplies/items & sell resources) |
| `/reforge` | Open the Blacksmith Reforge GUI |
| `/bank` | Open the Personal Bank GUI |
| `/bank balance` | View purse and bank coins (pays pending interest first) |
| `/bank deposit <amount\|percent%\|all>` | Deposit coins; supports `k` / `m` suffixes |
| `/bank withdraw <amount\|percent%\|all>` | Withdraw coins; supports `k` / `m` suffixes |
| `/sbcoins <give\|take\|set> <amount> [player]` | Manage a player's purse *(admin)* |
| `/sbitem <id> [amount] [player]` | Give a custom Skyblock item *(admin)* |
| `/minion <type> [tier] [player]` | Give a working Minion item *(admin)* |

See [docs/ITEMS_AND_COMMANDS.md](docs/ITEMS_AND_COMMANDS.md) for the full list of item IDs and minion types.
