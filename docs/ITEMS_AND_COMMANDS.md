# Custom Items & Minions Reference

## Weapons & Armor

| Item ID | Name | Rarity | Ability / Stats |
| --- | --- | --- | --- |
| `aote` | Aspect of the End | RARE | Instant Transmission (8-block teleport + 50 Speed for 3s, 50 Mana) |
| `hyperion` | Hyperion | MYTHIC | Wither Impact (10-block blink, AoE damage + heal, 150 Mana) |
| `rogue_sword` | Rogue Sword | COMMON | Speed Boost (+100 Speed for 30s, 50 Mana) |
| `asotj` | Aspect of the Jerry | COMMON | Parley (villager sound) |
| `farm_suit_helmet` / `chestplate` / `leggings` / `boots` | Farm Suit | COMMON | Defense & Speed |
| `lapis_helmet` / `chestplate` / `leggings` / `boots` | Lapis Armor | UNCOMMON | Health, Defense & Intelligence |

## Tools & Island Utilities

| Item ID | Name | Rarity | Ability |
| --- | --- | --- | --- |
| `grappling_hook` | Grappling Hook | UNCOMMON | Launches forward (2s cooldown) |
| `jungle_axe` | Jungle Axe | UNCOMMON | Breaks up to 10 connected logs (2s cooldown) |
| `treecapitator` | Treecapitator | EPIC | Breaks up to 35 connected logs (2s cooldown) |
| `rookie_pickaxe` | Rookie Pickaxe | COMMON | Starter Efficiency I pickaxe |
| `stonk` | Stonk | EPIC | Efficiency VI gold pickaxe |
| `magical_water_bucket` | Magical Water Bucket | COMMON | Infinite water bucket |
| `plumbers_sponge` | Plumber's Sponge | UNCOMMON | Drains water in 5-block radius |
| `builders_wand` | Builder's Wand | LEGENDARY | Extends matching adjacent block face (up to 64 blocks) |
| `day_saver` | Day Saver | RARE | Toggle permanent Day |
| `night_saver` | Night Saver | RARE | Toggle permanent Night |
| `move_jerry` | Move Jerry | COMMON | Relocates Jerry on your island |
| `skyblock_menu` | Skyblock Menu | COMMON | Locked Nether Star in hotbar slot 9 |

## Minion Upgrades, Fuel & Enchanted Materials

| Item ID | Name | Effect |
| --- | --- | --- |
| `compactor` | Compactor | Auto-compacts 9 raw items into block form |
| `super_compactor_3000` | Super Compactor 3000 | Auto-compacts 160 raw items into Enchanted form |
| `budget_hopper` | Budget Hopper | Auto-sells overflow at 50% NPC sell value |
| `enchanted_lava_bucket` | Enchanted Lava Bucket | Permanent +25% minion speed |
| `enchanted_cobblestone` | Enchanted Cobblestone | 160× Cobblestone (cross of 32) |
| `enchanted_coal` | Enchanted Coal | 160× Coal (also +10% minion fuel) |
| `enchanted_iron` | Enchanted Iron | 160× Iron Ingot |
| `enchanted_gold` | Enchanted Gold | 160× Gold Ingot |
| `enchanted_diamond` | Enchanted Diamond | 160× Diamond |
| `enchanted_oak_wood` | Enchanted Oak Wood | 160× Oak Wood |
| `enchanted_hay_bale` | Enchanted Hay Bale | 160× Wheat |

## Phase 1 Commands & Systems

| Command | Description |
| --- | --- |
| `/skills [skill]` | Skills menu / skill detail |
| `/collection` | Collections menu (77 items, 6 categories) |
| `/recipes` | Recipe Book with real unlock tracking (32 project recipes) |
| `/warp [name]` | Fast Travel menu or warp (`is` works; others not available yet) |
| `/storage` | Global Ender Chest, pages 1-3 |
| `/bags` | Bags menu (collection requirements) |
| `/pets` | Pets menu (empty list, score 0, toggles) |
| `/profiles` | Profile Management |
| `/viewsettings` | Settings (Personal, Island Management, Island Settings) |
| `/quests` | Quest Log |

Data files: `data/progression.yml` (skills, collections, recipe unlocks, SkyBlock XP, quests, settings) and `data/storage.yml` (Ender Chest pages).

Placeholders (clearly marked in-game): Wardrobe, Jerry's Workshop warp, Bags storage, Pets, extra Profiles, Trades, Island Browser, Backpacks, boss collections, and XP hooks for Enchanting, Alchemy, Runecrafting, Social, Dungeoneering and Taming.

## Minion Types (`/minion <type> [1-11]`)

- `COBBLESTONE`
- `COAL`
- `IRON`
- `GOLD`
- `DIAMOND`
- `OAK`
- `WHEAT`
