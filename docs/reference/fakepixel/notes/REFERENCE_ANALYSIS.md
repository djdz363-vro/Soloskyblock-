# Fakepixel / Hypixel SkyBlock Reference Analysis

**Target branch:** `wabi-test`  
**Reference source:** user-provided Fakepixel server recordings and screenshots  
**Review set:** 19 MP4 videos (491.8 seconds total) and 20 JPG screenshots  
**Frame review:** eight evenly spaced representative frames extracted from each video, plus all 20 still screenshots. Original recordings remain available for closer inspection.

## 1. Executive conclusions

The reference set confirms that the progression systems belong in the existing 54-slot SkyBlock Menu, not in a second competing menu. The Fakepixel-style menu presents progression destinations as separate clickable items, while Wabi's existing mechanics are retained in other slots.

The useful systems to carry into Wabi are:

1. Skills with per-skill XP and level progress.
2. Collections, item counts and collection tiers.
3. SkyBlock XP and level progression with task/reward views.
4. Quest progress and rewards, limited to objectives backed by real Wabi gameplay.
5. A categorized Recipe Book that reports only real SoloSkyblock recipe unlocks.
6. Calendar/event presentation only where the schedule is actually defined.
7. A short-lived XP HUD notification, as separately requested by the project owner.

The reference also contains Storage, Bags, Pets, Fast Travel, Profiles, Wardrobe, Personal Bank and multiple settings screens. Their visible menus are useful design references, but a menu screenshot is not proof that SoloSkyblock has the server-side behavior required to support the feature. The analysis below calls out which parts are placeholders or need further backend work.

## 2. Main SkyBlock Menu

### Observed menu structure

The menu is a 54-slot inventory with a gray stained-glass-pane background, a title of `Skyblock Menu`, the player's inventory below it, and item tooltips that explain each destination and its command shortcut.

The reviewed Fakepixel/Buffy Phase 1 layout uses these core entries:

| Slot | Entry | Observed purpose |
|---:|---|---|
| 13 | Your SkyBlock Profile | Player profile and stat breakdown |
| 19 | Your Skills | Skill progression, XP and rewards |
| 20 | Collection | Collection categories and unlock progress |
| 21 | Recipe Book | Recipe categories and unlocked progress |
| 22 | SkyBlock Leveling | Overall SkyBlock XP, level and rewards |
| 23 | Quest Log | Active/completed objectives and rewards |
| 24 | Calendar and Events | Current/upcoming events and countdowns |
| 25 | Storage | Global item storage |
| 29 | Your Bags | Specialized bags |
| 30 | Pets | Pet inventory, pet progress and controls |
| 31 | Crafting Table | Opens a 3x3 crafting grid |
| 32 | Wardrobe | Locked until SkyBlock Level 5 in the reference |
| 33 | Personal Bank | Bank shortcut and balance |
| 38 | Jerry's Workshop warp | Limited-time event destination |
| 47 | Fast Travel | Visited/available destinations |
| 48 | Profile Management | Multiple SkyBlock profiles |
| 49 | Close | Closes the menu |
| 50 | Settings | General and personal settings |

The code accompanying the reference moves Wabi's existing shortcuts rather than deleting them:

| Slot | Existing Wabi feature preserved |
|---:|---|
| 10 | Island Minions |
| 11 | Island Merchant |
| 12 | Blacksmith Reforge |
| 15 | Jerry's Island Guide |
| 16 | Teleport to Island Spawn |
| 26 | Reset Private Island |
| 45 | Island Settings |

Personal Bank remains at slot 33. This is the critical anti-duplication rule: keep one main menu, keep one instance of each function, and update the click router with the same slot map as the displayed items. Do not overwrite Wabi's bank, island, minion, shop, reforge, Jerry, reset or protection handlers.

### Profile tooltip

The profile tooltip presents a broad set of combat and gathering stats. The screenshot shows health, defense, strength, speed, crit chance/damage, bonus attack speed, mining speed, sea-creature chance, magic find, pet luck, true defense, ferocity, vitality, mending, ability damage, mining/ore/farming/foraging fortune and fishing speed.

Wabi should only display values that are actually calculated by `PlayerStats` or an explicitly implemented progression bonus. Do not show invented non-zero stats just to fill the tooltip.

## 3. Skills and XP

### What the recordings show

The Your Skills screen is a 54-slot category GUI with a skill icon per entry. Hover text describes the skill, XP source, progress to the next level, XP count/bar and level rewards. The recordings open details for Farming, Mining, Fishing, Runecrafting and Dungeoneering.

Buffy's Phase 1 source defines 12 skills:
- Farming
- Mining
- Combat
- Foraging
- Fishing
- Enchanting
- Alchemy
- Runecrafting
- Social
- Carpentry
- Dungeoneering
- Taming

Six currently have real XP hooks in that source:
- Farming: crop breaks
- Mining: stone/ore breaks
- Combat: hostile mob kills
- Foraging: log breaks
- Fishing: caught fish
- Carpentry: crafting

The other six are shown as unavailable because their XP source is not implemented in that phase. Keep that distinction visible; do not award fabricated XP.

### Skill math and rewards

Buffy's source uses a configurable quadratic XP threshold: `base XP * (current level + 1)^2`, with a default base of 50. The actual gameplay level-up handler grants configurable SkyBlock XP and coins. Some skill tooltip text advertises stat bonuses or area access that the current reward handler does not actually apply. Those rewards must not be presented as functional until implemented.

### Wabi implementation direction

Preserve the existing PlayerStats, mana and HUD code. Port the progression data and event hooks as an additive integration, not by replacing PlayerManager or PlayerListener wholesale. Validate crop maturity/XP abuse and ensure custom recipes are recorded once (the custom RecipeManager cancels its own CraftItemEvent, so the vanilla crafting listener must ignore cancelled events).

## 4. Collections

The Collection screens show six categories with unlock percentages/counts and per-item collection tiers.

Buffy's catalog contains 77 entries:
- Farming: 20
- Mining: 22
- Combat: 11
- Foraging: 6
- Fishing: 11
- Boss: 7 (the Boss entries are placeholders in Phase 1)

Collection tier thresholds shown in the source are 10, 25, 50, 100, 200, 500, 1,000, 2,500 and 5,000. The detail screen shows collected count, current tier and amount needed for the next tier.

The source records collections from item pickups, crafting and minion collection. Collection tier-ups grant SkyBlock XP. Keep item-to-collection mapping explicit and verify that custom item IDs resolve correctly. Do not claim Boss collections are trackable while their catalog entries are marked non-trackable.

## 5. Recipe Book

The screenshots show a categorized Recipe Book, with category hover text and an unlocked count. The reference menu reports 642 recipes, but that is a Fakepixel reference total, not the number of recipes implemented by SoloSkyblock.

Wabi already has a working custom RecipeManager and recipe viewer. The integration should add category/unlock presentation around Wabi's real recipe definitions. Counts must be computed from recipes that exist and are genuinely unlocked in SoloSkyblock. Do not display a fake 0/642 as though the recipes were implemented.

Some categories/trades in the Phase 1 source are explicitly placeholders. Keep empty categories visibly unavailable rather than opening a dead menu.

## 6. SkyBlock Leveling

The SkyBlock Leveling screen shows an overall level, accumulated XP, progress toward the next level and level reward entries. The recording also shows level-up/reward interactions.

Buffy's Phase 1 math uses total XP thresholds of `100 * level^2`. Skill level-ups and quest/collection rewards add to this overall XP. Keep the overall SkyBlock level separate from individual skill levels.

## 7. Quest Log

The Quest Log uses item cards with progress, status and reward text. Hover details shown in the footage include example objectives such as Fairy Souls, Auction House, End Race and talking to the Carpenter. These examples demonstrate the visual language, but not all corresponding systems exist on Wabi.

The four Phase 1 quests actually represented in Buffy's code are:

- Skyblock Basics: break a log, craft a workbench, craft a wooden pickaxe, talk to Jerry.
- First Harvest: harvest 10 crops.
- Mining Starter: mine 10 stone/ore blocks.
- Minion Helper: collect 10 items from a minion.

Only show active objectives that have a real event hook. Unavailable Fakepixel quests should not be represented as completable in Wabi until their gameplay systems exist.

## 8. Calendar and Events

The Calendar and Events screen displays event cards with names, start information and a countdown to the next event. The recordings show rotating event examples. A Wabi implementation needs a defined schedule and a consistent time source; do not invent live or rotating events that the server cannot run.

## 9. Storage, Bags and Pets

### Storage

The Storage recording shows a global Ender Chest-style inventory with page navigation and locked-page feedback. Buffy Phase 1 claims pages 1-3 work. This is a distinct feature from the Personal Bank and must not overwrite bank deposits, withdrawals or balance handling.

Before enabling in Wabi, test storage close/reopen, page switching, item movement, disconnect/reconnect, server restart and protection against item duplication.

### Bags

The Bags screen shows specialized inventory categories, including a Sack of Sacks, Potion Bag and Quiver, with collection requirements in the hover text. A menu-only implementation is not sufficient: each bag needs a real inventory, unlock requirement, accepted-item rules and persistence. Do not enable bags that have no backend.

### Pets

The Pets screen shows pet entries, pet stats/XP, a selected-pet state, and controls such as converting a pet to an item and hiding pets. Buffy Phase 1 contains pet-related math and UI descriptions, not a complete pet ownership/equipment/leveling system. Treat this as reference-only until the backend exists.

## 10. Navigation, Profiles and Settings

### Fast Travel

The Fast Travel screen contains destination icons and hover text explaining skill unlock requirements. Some locations are gated by Combat, Fishing or other progression. Wabi currently has one real destination: the player's Private Island. Hub, Dungeon Hub, Park, Dwarven Mines, Crystal Hollows, Spider's Den, Deep Caverns, The End and Garden-style destinations require actual worlds or server-transfer infrastructure. Leave unsupported destinations locked.

The Jerry's Workshop entry is an event warp and was shown as unavailable in the reference recording.

### Profiles

Profile Management shows multiple profile slots and explains that each profile owns its own island, inventory and quest data. Correct profile support therefore requires isolated island/player/progression/storage persistence. A slot-selection GUI alone is not profile support. Do not allow switching to a profile until data isolation and migration are implemented.

### Settings

The recordings show a general Settings menu and a Personal Settings submenu, including profile viewer, hide players and inventory-full notifications. Buffy Phase 1 also contains toggles for scoreboard, action bar, hide pets, convert pet to item and paper icons. Only expose toggles which have a real handler and observable effect. Keep Wabi's existing Island Settings (time, mob spawning, void protection, PvP and biome) separate from personal client/player preferences.

## 11. Existing Wabi gameplay references

The clips include gameplay outside the new progression menus:
- Foraging clip: player chops logs; repeated chat feedback shows a Combat Skill Level IV item-use restriction. This is evidence of skill-gated item feedback, not a complete demonstration of Foraging XP notification.
- Combat clip: a named 10M-health dummy is hit and damage feedback is displayed. Preserve Wabi's existing admin dummy and damage display.
- Minion clip: a Cobblestone Minion I GUI shows info, upgrade, fuel, upgrade slot and collect-all controls. Keep Wabi's working MinionGUI and MinionListener; use this recording to compare slot layout and tooltips, not to replace minion logic.

## 12. XP notification behavior

The project owner requested a transient XP notification above the hotbar/XP bar: while XP is shown, the normal Health/Defense/Mana action-bar strip should temporarily disappear, then return automatically. Implement this as a timed HUD override in Wabi's existing PlayerManager, with a safe expiry so the normal HUD always restores. Repeated XP gains should not permanently suppress or overwrite the ordinary HUD.

Evidence distinction:
- The screenshot `003713` visibly shows chat-style messages for COLLECTION UNLOCKED, COLLECTION LEVEL UP and a +4 SkyBlock XP reward while Health and Mana remain visible.
- The supplied footage does not clearly capture the exact transient HP/Mana replacement described by the owner. Treat the timed replacement behavior as an explicit project requirement based on the owner's direct observation, not as independently verified by the supplied frame set.

## 13. Clip-by-clip index

Eight representative frames were sampled from each original recording. The frame contact sheets are under `../frames/videos/`.

| Recording | Duration | Reviewed content |
|---|---:|---|
| `Screen_Recording_20270101_002152.mp4` | 50.12s | Main SkyBlock Menu, profile tooltip, Leveling, Bags, Wardrobe, Profile Management |
| `Screen_Recording_20270101_002308.mp4` | 39.37s | Your Skills screen and individual skill tooltips (Farming, Mining, Fishing, Runecrafting, Dungeoneering) |
| `Screen_Recording_20270101_002404.mp4` | 24.44s | Collection categories and category/item browsing |
| `Screen_Recording_20270101_002450.mp4` | 35.83s | Recipe Book categories and unlock counts |
| `Screen_Recording_20270101_002748.mp4` | 31.37s | SkyBlock Leveling, level progress and reward interactions |
| `Screen_Recording_20270101_002839.mp4` | 31.16s | Quest Log, quest objectives, progress and hover details |
| `Screen_Recording_20270101_002922.mp4` | 42.86s | Calendar and Events, event cards and countdown information |
| `Screen_Recording_20270101_003017.mp4` | 3.97s | Short Calendar/menu navigation continuation |
| `Screen_Recording_20270101_003027.mp4` | 25.63s | Storage/Ender Chest, page access and locked-page tooltips |
| `Screen_Recording_20270101_003107.mp4` | 15.32s | Bags screen, specialized bag entries and unlock requirements |
| `Screen_Recording_20270101_003138.mp4` | 17.74s | Pets menu, pet detail tooltip and pet controls |
| `Screen_Recording_20270101_003206.mp4` | 17.34s | Crafting Table and quick-crafting slot restriction |
| `Screen_Recording_20270101_003239.mp4` | 18.17s | Fast Travel destinations and skill requirements |
| `Screen_Recording_20270101_003310.mp4` | 18.05s | Profile Management and locked/new profile slot states |
| `Screen_Recording_20270101_003339.mp4` | 27.56s | General Settings and Personal Settings toggles |
| `Screen_Recording_20270101_003429.mp4` | 18.60s | Island Management, island name and visitor/friend controls |
| `Screen_Recording_20270101_003543.mp4` | 16.91s | Foraging/log-breaking gameplay and skill-gated item-use feedback |
| `Screen_Recording_20270101_003620.mp4` | 23.90s | Combat test against named 10M-health dummy and damage feedback |
| `Screen_Recording_20270101_003728.mp4` | 33.42s | Cobblestone Minion I GUI, upgrade/fuel/collect controls |

## 14. Screenshot-by-screenshot index

The full-resolution originals are under `../screenshots/`; the contact sheets are under `../frames/screenshots/`.

| Screenshot | Content |
|---|---|
| `Screenshot_20270101-002042.jpg` | Main 54-slot SkyBlock Menu layout |
| `Screenshot_20270101-002058.jpg` | Your SkyBlock Profile tooltip and stat list |
| `Screenshot_20270101-002103.jpg` | Your Skills main-menu tooltip |
| `Screenshot_20270101-002111.jpg` | Collection main-menu tooltip and 0/77 progress |
| `Screenshot_20270101-002116.jpg` | Recipe Book tooltip and 0/642 reference count |
| `Screenshot_20270101-002129.jpg` | SkyBlock Leveling tooltip and level/XP summary |
| `Screenshot_20270101-002133.jpg` | Quest Log tooltip |
| `Screenshot_20270101-002137.jpg` | Calendar and Events tooltip, next-event countdown |
| `Screenshot_20270101-002644.jpg` | Storage tooltip |
| `Screenshot_20270101-002649.jpg` | Your Bags tooltip |
| `Screenshot_20270101-002653.jpg` | Pets tooltip |
| `Screenshot_20270101-002657.jpg` | Crafting Table tooltip |
| `Screenshot_20270101-002701.jpg` | Wardrobe lock and SkyBlock Level 5 requirement |
| `Screenshot_20270101-002705.jpg` | Personal Bank tooltip and Emerald Collection VI reference requirement |
| `Screenshot_20270101-002709.jpg` | Jerry's Workshop limited-time warp tooltip |
| `Screenshot_20270101-002713.jpg` | Fast Travel tooltip |
| `Screenshot_20270101-002717.jpg` | Profile Management tooltip and 1/2 profile display |
| `Screenshot_20270101-002721.jpg` | Close button |
| `Screenshot_20270101-002725.jpg` | Settings tooltip |
| `Screenshot_20270101-003713.jpg` | Collection unlocked/tier-up messages, Cobblestone Minion Recipes and +4 SkyBlock XP |

## 15. Implementation order for Wabi

1. Integrate progression data, XP hooks, collection counts, SkyBlock XP, level math and quests additively into current `wabi-test`.
2. Rebuild the single existing main-menu layout around the observed reference slot map, preserving all existing Wabi actions in their mapped positions. Keep the Personal Bank at slot 33.
3. Add the timed XP HUD override to the existing PlayerManager; ensure Health/Defense/Mana returns after the notification.
4. Present the real Wabi RecipeManager recipes through categorized/unlockable UI; never fake the 642 reference recipe count.
5. Integrate Calendar only with a real schedule.
6. Keep Bags, Pets, extra Profiles and non-island Fast Travel locked/clearly unavailable until their backend and persistence are real.
7. Update `docs/FEATURE_INDEX.md` for every implemented/changed feature and record build plus in-game test status.

## 16. Verification checklist

- Main menu: each visible item opens exactly one intended screen; all Wabi legacy functions still work.
- Skill XP: one correct award per eligible action; no XP for cancelled events; test each active source.
- Collection: item pickup/craft/minion collection counts are exact and tiers/rewards trigger once.
- Recipe unlocks: vanilla/custom crafts do not double-count; only real recipes appear as unlocked.
- Quests: objective increments are exact, reward cannot be claimed twice, and unavailable quest types stay locked.
- Persistence: disconnect/reconnect and full restart preserve progression.
- HUD: XP notification temporarily replaces the ordinary action bar, then HP/Defense/Mana returns; test rapid consecutive awards and disabled action bar settings.
- Main menu: Bank, Minions, Merchant, Reforge, Jerry, island teleport, reset and Island Settings all still work after slot reassignment.
- No changes to `main`.
