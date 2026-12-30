# Custom Items & Minions Reference

## Personal Bank & Interest

Coins in the Bank are safe from void falls and earn interest over time:

- **Rate:** +1% of the bank balance per 20 real minutes (`gameplay.bank-interest-percent`, `gameplay.bank-interest-period-minutes` in `config.yml`).
- **Cap:** at most 25,000 coins per payout (`gameplay.bank-interest-max-coins`).
- **Offline:** interest keeps counting while you are away, up to 48 hours (`gameplay.bank-max-interest-hours`) — the same offline cap pattern as minions. Time beyond the cap earns nothing.
- **Payout:** interest is paid (and announced) on join, when you open the Bank GUI, and on `/coins balance` / `deposit` / `withdraw`. Partial periods keep their progress; nothing is double-paid after a restart.
- **Moving coins:** Bank GUI buttons (All / 50% / 25%) or `/coins deposit|withdraw <amount|50%|all>`. Amounts always clamp to what the Purse/Bank actually holds.
- **Migration:** islands saved before this system have no interest timestamp; their first load stamps "now", so old balances earn interest only from then on — never retroactively.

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

## Minion Types (`/minion <type> [1-11]`)

- `COBBLESTONE`
- `COAL`
- `IRON`
- `GOLD`
- `DIAMOND`
- `OAK`
- `WHEAT`
