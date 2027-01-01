# Custom Items & Minions Reference

## Personal Bank & Interest

Use `/bank` to open the Personal Bank GUI from anywhere on the island server. Quick actions are also available:

- `/bank balance` — show Purse and Bank balances.
- `/bank deposit <amount|percent%|all>` — deposit coins.
- `/bank withdraw <amount|percent%|all>` — withdraw coins.
- Amounts accept `k` and `m` suffixes (for example `250k` or `1.5m`).
- `/sbcoins <give|take|set> <amount> [player]` — admin-only Purse adjustments.

### Starter account rules

- **Maximum balance:** 50,000,000 coins. Deposits are restricted to both the Purse balance and remaining account capacity. The GUI and command use the same limit.
- **Interest period:** every 31 real hours (1860 real minutes = one 3-month Hypixel season).
- **Interest brackets:** 2% on the first 10,000,000 bank coins, then 1% on the next 5,000,000. Coins above 15,000,000 do not increase the Starter interest payout.
- **Payout cap:** at most 250,000 coins per season.
- **Compounding:** missed seasons are calculated in sequence. Each season's credited interest becomes part of the balance used for the following season. The 50,000,000 storage cap also limits credited interest.
- **Offline:** interest continues while the player is away with no offline cap by default (`gameplay.bank-max-interest-hours: 0`). A positive value limits the elapsed time counted.
- **Payout timing:** interest is applied on join, when the Bank GUI opens, and before `/bank balance`, deposit, or withdrawal actions. This is a lazy payout, not a scheduled task at the precise season boundary.
- **Config migration:** servers whose `config.yml` predates this model are migrated once on startup using the `bank-interest-model: starter-v2` marker. After migration, owner-edited interest settings are retained.
- **Legacy balances:** islands saved before the Bank feature had no interest timestamp. Their first load stamps the current time, so old balances do not receive retroactive interest.

### Differences from Hypixel

This implementation currently provides the Starter account only. It does not implement bank account upgrades, Museum interest bonuses, transaction history, co-op/personal bank separation, or Hypixel's remote-access unlock/cooldown rules. Each island has its own 31-hour timer instead of sharing one server-wide season boundary.

## Death & Respawn Rules

- Keep Inventory is enabled by default (`gameplay.keep-inventory: true`): the player's inventory is retained and death drops are cleared.
- Instant respawn is enabled by default (`gameplay.instant-respawn: true`): the player is automatically respawned one server tick after the death event.
- Both options can be independently disabled in `plugins/SoloSkyblock/config.yml`.
- The existing island respawn location and Nether Star restoration continue to run through the normal respawn event.

## Weapons & Armor

| Item ID | Name | Rarity | Ability / Stats |
| --- | --- | --- | --- |
| `aote` | Aspect of the End | RARE | Instant Transmission (8-block raycast + vertical safe-landing check, 50 Speed for 3s, 50 Mana) |
| `aotv` | Aspect of the Void | EPIC | Diamond shovel; Instant Transmission (9-block raycast + vertical safe-landing check, 50 Speed for 3s, 50 Mana) |
| `hyperion` | Hyperion | MYTHIC | Wither Impact (10-block raycast + vertical safe-landing check, AoE damage + heal, 150 Mana) |
| `rogue_sword` | Rogue Sword | COMMON | Speed Boost (+100 Speed for 30s, 50 Mana) |
| `asotj` | Aspect of the Jerry | COMMON | Parley (villager sound) |
| `farm_suit_helmet` / `chestplate` / `leggings` / `boots` | Farm Suit | COMMON | Defense & Speed |
| `lapis_helmet` / `chestplate` / `leggings` / `boots` | Lapis Armor | UNCOMMON | Health, Defense & Intelligence |

Teleport abilities raycast from the player's eyes. The first solid block touched by the ray is used as the landing column; if the ray reaches its range limit without hitting a block, its endpoint column is used. A vertical check searches down for a safe full-block surface. The player's yaw and pitch are preserved. Slabs/stairs, fences, panes, signs, doors, gates, plates, liquids, hazards, obstructed headroom, and private islands without visitor access are rejected. A destination that resolves back to the player's current position is treated as a failed attempt. No mana, cooldown, healing, damage, or visuals are applied unless the player actually moves.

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
