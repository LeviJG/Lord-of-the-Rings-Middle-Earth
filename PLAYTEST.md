# LOTR port — play-test guide

How to check each system of the port in game, filled in by the Track E units of
`PORT_PLAN.md` as they finish. Each section has the system's **automatic tests** (the game
tests) and its **play test**: setup, steps, what should happen, and where the original
behaved differently from vanilla. Deliberate differences from the original are in
PORT_PLAN's *Divergence register*; a play test never reports one of those as a bug.

## Running the game tests

The tests live in `src/gametest` and are never in the released jar; `./gradlew build` does
not run them.

```bash
./gradlew runGameTest
```

Starts a test server, runs every server test and stops. The summary is at the end of the
output; the full results are in `build/run/gameTest/report.xml`, which also lists each
test's id. To run only some tests, give their ids (`*` matches anything):

```bash
./gradlew runGameTest -PgametestFilter='lotr-gametest:*'
```

```bash
./gradlew runClientGameTest
```

Starts a test client and runs the client tests. Screenshots go to
`build/run/clientGameTest/screenshots`.

After a run, tell Claude which one failed (or just "tests ran"); it reads the report and
the logs in `build/run/gameTest/logs` and `build/run/clientGameTest/logs`.

"runGameTest failed" from Gradle means at least one test failed, not that the run broke.
Expected noise in the logs: the missing `server.properties` and `eula.txt` of the fresh test
server, the test client's "Illegal option value 0 for Anisotropic Filtering" (Fabric's test
client resetting every option to its default), and Realms and narrator errors.

## Reporting a play-test problem

Say which section and step, what happened, and play on until the game is closed so the
Prism log (`26.2 test env`) holds it. Crashes are read from its `crash-reports`.

---

## E1 Bootstrap and registration
Automatic tests (`LOTRRegistryGameTests`):
- `everyItemInACreativeTab` — every LOTR tab builds without a duplicate, and every LOTR item
  is in a tab, but for those the original kept out (the bone block, the Utumno return portal
  and entrance bricks, goran, the mechanised rail, the dyed feather, the crops).
- `damageTypesBypassArmour` — the plant and poisoned-drink damage types exist and bypass
  armour.

Play test:
- Start the game: the log shows "LOTR factions initialized: 29 factions loaded." and no LOTR
  errors; the main menu is the mod's.
- Open the creative inventory: ten LOTR tabs, in the original's order (Blocks, Utilities,
  Decorations, Food, Materials, Misc, Tools, Combat, Story, Spawning).
- Walk through a thistle or nettles: they hurt half a heart while you move, with no slowdown and no
  knockback; standing still does not hurt. In boots and leggings they do not hurt. Mobs are only
  hurt by thistles when sprinting, and not by nettles. A Mordor thorn: a heart, armour or not, no knockback.

## E2 Config and options
Automatic tests (`LOTRConfigGameTests`):
- `everyOriginalOptionHasItsDefault` — the original's options (86 of 92; the six the port
  dropped are in PORT_PLAN's register) are in `lotr.cfg`, each in its category with its
  type and default.
- `configFileKeepsTheOriginalLayout` — a Forge 1.7.10 `lotr.cfg` reads and writes back:
  quoted names, a bad value falling back to the default, options the mod does not ask for
  (the old `dimension` ids) kept.
- `enchantingTableRefusedWithMessage` — with vanilla enchanting off, the enchanting table
  does not open and the one-time message is sent.

Play test:
- Setup: copy a `lotr.cfg` from the original mod into `config/` (or use the port's own).
- Start the game, open Mod Menu → the mod → configure: five category buttons (dimension
  only when the file has one), each option with its note and default as a tooltip. Turn
  "Natural blocks" off and press Done: grass and dirt stop being rotated at once. The file
  keeps your values and its layout after a restart.
- In a survival world, right-click an enchanting table ("Enchanting: Vanilla System" is off
  by default): it does not open, and the first time a parchment message says why. Turn
  the option on, rejoin: it opens.
- "Enable Potion Brewing" off: a brewing stand does not open. "Enable Villager trading"
  off: villagers do not trade.
- Options screen (L menu → Options): six toggles — Friendly Fire, Hired Unit Death
  Messages, Show Alignment, Show Map Location, Conquest Kills, Feminine Rank Override — each
  flips and stays flipped after a rejoin; the tooltip explains both settings.
- "Enchanting: Auto-remove vanilla enchants" on (a server option): an enchanted sword in
  a survival inventory loses its enchantments within three seconds; a fishing rod keeps
  them, an enchanted book keeps its stored ones (as in the original), and creative is
  untouched.

## E3 Mixins
Automatic tests:
- `LOTRMixinGameTests.everyMixinApplies` — every common mixin finds its target in 26.2 (a
  mixin audit; any required injection that misses fails it).
- `LOTRMixinGameTests.fencesJoinFencesAndWalls` — a wooden fence joins a nether brick
  fence and a wall; the wall joins back.
- `LOTRClientGameTests` (client) — the same audit with the client mixins.

Play test (with Sodium and Mod Menu, as the "26.2 test env" has them):
- The game starts and a Middle-earth world loads with no mixin errors in the log.
- Middle-earth's colours under Sodium: walk from the Shire into a biome variant (a forest
  or flowery patch) — the grass and leaves shift with it, not only at biome borders; at a
  river far north the water is a cold dark blue, far south a lighter warm blue.
- Fences: an oak fence beside a nether brick fence joins it; any fence joins a wall.
- Fast travel: start one, then stand still pressing against a wall — the countdown runs
  on; take a step — it stops. Mounted, pressing a movement key stops it.
- With a music pack (a .zip in `.minecraft/lotrmusic`), its tracks play (the sound library reads them from the pack).

## E4 Blocks
Automatic tests (`LOTRBlockGameTests`):
- `everyBlockLootTableExists` — every LOTR block that names a loot table has one.
- `modFuelsBurn` — the mod's own fuels burn as long as the original's (Durnor, its block,
  mallorn stick and tools, sugar cane, reeds, corn stalks, saplings).
- `buildingBlocksKeepTheirStrength` — sample building blocks have the original's
  hardness, blast resistance and sound (bricks, ores, storage blocks, clay tile, white sand,
  coral reef, planks).
- `decorationBlocksKeepTheirStrength` — leaves, saplings, the grapevine post, the
  Ungoliant web and rope likewise.
- `utilityBlocksKeepTheirStrength` — gates, a forge, a bed, the mechanised rail and the
  elven portal likewise.
- `gateOpensAsOne` — one panel opens the whole gate; a panel turned the other way does not.

Play test:
- Furnace: a Durnor burns 600 ticks (smelts 3 items), a Block of Durnor 6000 (30), a
  mallorn pickaxe 200 (1), sugar cane, reeds or a corn stalk 100 (half an item).
- Break a mug or goblet holding a drink: it drops with the drink. A barrel with a brew,
  a kebab stand with meat: each drops itself with its contents. In creative: nothing.
  A carved sign drops nothing.
- `/give @s lotr:flax_crop`: the item shows the young flax, not the missing-model cube.
- In Fangorn near an Ent, chop a log (survival): the Ent attacks and Fangorn alignment
  drops by 1; a rotten log or a beam does not anger it.
- In a Dorwinion vineyard with guards, break ripe grapes or the post under them: the
  guards turn on you.
- Hoe mud or mud grass: it becomes mud farmland.
- Building blocks (E4a): white sand breaks as fast as sand and sounds like it; a coral reef
  drops 1–2 coral and a little XP (Silk Touch: the reef). Ores need their tier (tin and
  Morgul iron a stone pickaxe, mithril and gems iron) and drop gems or crystals with
  Fortune bonuses. Dwarven gold, silver and mithril bricks, the mithril block, drystone and
  daub join their borders when placed side by side.
- Lay Withered Moss on Mordor rock: the rock's sides turn mossy; take the moss away and they
  turn back. "Mossy Mordor Rock" is still in creative as a block of its own.
- Decoration blocks (E4b): break banana leaves — a banana sapling about one time in nine
  (date palm one in fifteen, other leaves one in twenty), fruit leaves now and then their
  fruit; Mordor grass, thorns and moss drop nothing without shears; an ice stalactite only
  with Silk Touch; walking through Ungoliant's web sounds like a cobweb.
- Behaviour (E4e): build a 3×2 gate and right-click one panel — all open, with the gate
  sound (stone gates their own); a redstone signal opens it, and taking it away closes it;
  a gate in hand or a drawn bow does not toggle it. A faction table opens only at +1
  alignment, else puffs smoke. Eat a pie in six bites; break one whole to get it back. Hang a
  chandelier under a fence, a bottom slab or an orc chain; break the support and it falls.

## E5 Block entities and menus
Automatic tests (`LOTRBlockEntityGameTests`):
- `dwarvenForgeMakesDwarvenSteel` — iron over coal in a dwarven forge lane gives dwarven
  steel after one 200-tick smelt.
- `hobbitOvenCooksOnlyFood` — the hobbit oven cooks beef in 400 ticks and leaves raw iron.

Play test:
- Forges: in each, iron over coal (orc: Uruk steel; dwarven: dwarven steel; elven: elven
  steel), copper over tin in any (2 bronze), iron over gold nuggets in the alloy forge
  (gilded iron); four lanes finish together; an orc forge chars logs and spoils meat.
- Hobbit oven: nine foods cook together in 20 seconds; ore will not go in.
- Unsmeltery: an unworn iron sword gives back one or two ingots, fewer when worn; a worn-out tool
  nothing.
- Millstone (powered): stone to cobble, cobble to gravel (three in four), bricks to cracked
  bricks.
- Barrel: a brew strengthens every ten minutes to potent, waits ten more, then is full;
  Stop Brewing ends a strength early.
- Menus: every LOTR screen's inventory sits where the slots are drawn; shift-click moves
  items into the right slots. A pouch used on a chest minecart opens both.

## E6 Items
Automatic tests (`LOTRRangedWeaponGameTests`):
- `meleeHitStopsBowDraw` — a zombie's blow stops a player's bow draw.
- `missileHitKeepsBowDraw` — a thrown missile does not.

Automatic tests (`LOTRItemGameTests`):
- `weaponsAndArmourKeepTheOriginalsFigures` — a mithril sword 9, a Mordor battleaxe 8.5
  and dagger 3.5 attack damage; a Mordor chestplate 6 armour, its helmet 2.
- `foodKeepsTheOriginalsFigures` — lembas and the mallorn nut heal and fill as they did.
- `toolMaterialKeepsTheOriginalsFigures` — the Mordor tool material.

Play test (ranged weapons, the draw interruption):
- Setup: survival, a bow and arrows (then a LOTR crossbow with bolts, a blowgun with darts).
- Steps: let a zombie or an orc reach you while you hold the draw.
- Expected: each melee hit drops the draw (the bow lowers; keep holding to draw again). An
  arrow or other missile hitting you does not. The original did this; vanilla does not.

Play test (the rest):
- Weapon tooltips: a mithril sword reads 9 attack damage, a Mordor battleaxe 8.5, a dagger
  3.5 with 2.5 reach; armour pieces their points (Mordor: 2, 6, 5, 2).
- Food: lembas fills the whole bar; maggoty bread sometimes gives Hunger.
- Bows: an elven bow draws faster (16 ticks) and hits harder than a mallorn bow.
- Cauldron: wash a dyed pipe, pouch, leather hat or a poisoned dagger; dip an empty mug to
  fill it with water. Use an empty mug on a cow or zebra: a mug of milk.
- Right-click a block with a glass or water bottle: it is set down as a vessel.
- Command horn: blow a halt horn — hired units halt and the horn turns to ready.

## E7 Recipes and crafting tables
Automatic tests (`LOTRRecipeGameTests`):
- `everyFactionTableHasRecipes` — every faction table has recipes once the data loads.

Play test:
- At +1 alignment, open each faction table: its recipe book lists the faction's gear and
  blocks; shared ones appear on each table that shared them (Orc gear on every Orc
  table, Haradric bricks on Near Harad, Umbar and the Gulf, galvorn on every elven table).
- A recipe is crafted only on its own table: Gondorian armour does not craft on a vanilla
  table or the Rohirric one.
- Crafting on a table for the first time earns its achievement; so do bronze, a saddle
  and an orc bomb.
- Vanilla horse armour: iron, gold or diamonds around leather on a vanilla table.

## E8 Modifiers and enchanting
Automatic tests (`LOTRModifierGameTests`):
- `banesComeWithTheirBlades` — a barrow blade comes Wightbane, Sting Spiderbane.
- `randomRollsKeepToTheirWeights` — a thousand rolls on a Gondor sword never give a bane,
  special or skilful modifier.

Play test:
- Craft a dozen of one sword: about two in three come with a modifier ("Keen", "Crooked",
  ...), some with two; the tooltip shows each and its effect.
- LOTR anvil: repair, rename, reforge (once every two seconds), combine two modified items;
  an item with three vanilla enchantments costs more to rename than one with one.
- With vanilla enchanting off (the default), kill a mob in Middle-earth or Utumno: no
  experience orbs.
- With "Enchanting: Auto-remove vanilla enchants" on, pick up an enchanted sword: it
  arrives plain.
- Kill enough orcs with a blade: it becomes Orcbane.

## E9 Player data, saved data and networking
Automatic tests (`LOTRPlayerDataGameTests`):
- `attachmentsKeepTheOriginalsKeys` — each attachment saves under the original's key, reads it
  back, and still reads the port's earlier saves.
- `fellowshipActionsNeedTheOwner` — a stranger cannot rename, disband, transfer or change a
  fellowship; its owner can.

In game:
- An existing world from before this change: alignment, pledge, achievements, shield, rank
  option, conquest-kills option and banned-structures flag are all still there.
- Quit and rejoin, then die and respawn, then go through a portal: the fellowships, custom
  waypoints, mini-quests and alignment screens show the same as before.
- In creative, right-click an NPC respawner, change a setting and save, then destroy it from its
  screen: both work. (A survival player never sees the screen.)
- Light a Beacon of Gondor near another, quit to the title screen, open a different world: no
  lag or chunk loading at the first world's beacon spots.

## E10 Factions and alignment
Automatic tests (`LOTRFactionGameTests`):
- `relationsFollowDefaultsAndOverrides` — the original's default relations, the fixed ones, and
  a `/facRelations`-style override taking effect both ways round until reset.
- `bonusesFollowThePledge` — half bonuses at the pledge level unpledged, whole once pledged, and
  the pledged faction's mortal enemy kept at zero.
- `breakingAPledgeCostsAlignment` — unpledging Gondor at 1000 drops it to 200 and blocks a new
  pledge.

In game:
- Kill an orc near Minas Tirith: Gondor and its friends gain, the popup shows each figure;
  kill one far from any Gondor zone: Gondor gains less or nothing.
- Pledge to a faction, kill one of its own people: a warning; a second within a day breaks the
  pledge, with the penalty popup in front of you and the cooldown on the factions screen.
- `/facRelations set HOBBIT BREE ENEMY`: Bree guards turn on a Shire-aligned player at once,
  in singleplayer and on a server; `/facRelations reset` puts it back.
- Hold positive alignment with Gondor and Mordor: both drain by 5 every 50 seconds, with the
  drain icon.
- An old world: the factions screen still shows its kill and trade counts, and each region opens
  on the faction last viewed there.

## E11 Time, date and environment
Automatic tests (`LOTRTimeGameTests`):
- `shireReckoningCountsTheDays` — day 0 is 22 Halimath 1401, each next day steps on (and back)
  within its month, before 1401 too, and Overlithe comes only in leap years.

In game also: `/lotrDate set -30`, then `/lotrDate get` and the red book: no "0" day of any month.
- `drunkenSpeechKeepsToItsChance` — no change at no chance, nothing left at certainty.

In game:
- Sleep or wait out a Middle-earth day: the date on screen turns over once per 48000-tick day.
- Drink until nauseous and chat: letters drop and *hic*s appear, more the longer the nausea.
- Raise alcohol tolerance with drinks, stay online a day: it falls by one (the drink screen's
  chance of nausea creeps back up).
- Swim in Mirkwood's corrupted water or the Morgul Vale's: the curses land (Mordor's friends
  spared in Morgul); stand under the Near Harad sun unprotected: now and then a burn and the
  burn overlay.
- Set the computer's date to 1 January and play in Middle-earth: fireworks now and then.

## E12 NPC core
Automatic tests (`LOTRNPCGameTests`):
- `hobbitSpawnsNamedAndLives` — a hobbit spawns named and lives.
- `orcTargetsItsFoes` — a Mordor orc takes the nearer of two Gondor soldiers, and a player only
  below zero with Mordor.

In game:
- Walk into a Mordor camp with negative Mordor alignment: the orcs come for you, spread over
  you and nearby allies rather than all on one; with Mordor alignment above zero they leave
  you be.
- Stand among many NPCs of warring factions (a battle near a Gondor-Mordor border): no drop in
  tick rate compared with before.
- A hired unit with a command sword: point at a group of enemies and the units split their
  targets between them.
## E13 NPCs by faction
Automatic tests (`LOTRNPCGameTests`):
- `npcsKeepTheOriginalsStats` — a Mordor orc's 20 health, a Gondor soldier's 0.75 accuracy, the
  mountain troll chieftain's 8 rock damage, and wargs' health rolled within 20 to 32.

In game:
- Visit one settlement or camp of each region (the Shire, Bree, Rivendell, Erebor, Minas Tirith,
  Edoras, Mordor, Isengard, Umbar, the Far Harad jungle, Rhûn): its people spawn dressed and
  armed, speak, trade or hire as before, and fight with their own weapons (archers keep their
  distance, bombardiers run in with lit bombs).
- Fight a warg pack and a spider nest: the sizes and health vary from one to the next.
## E14 Animals and mounts
Automatic tests (`LOTRAnimalGameTests`):
- `animalsKeepTheOriginalsStats` — a horse's 20 health, the boar's and elk's 3 attack damage,
  the rhino's 4.

In game:
- Tame and ride a horse, a pony, a camel, an elk, a boar and a rhino: each saddles, the camel
  and Shire pony carry a chest, the hostile ones fight back when struck.
- Milk an aurochs or a zebra into a mug or bucket; kill a lion for its rug; feed and tame a
  wolf with the mod's bones.
- Birds, butterflies, crocodiles and midges spawn in their biomes and behave as before.
## E15 Other entities
Automatic tests (`LOTREntityGameTests`):
- `galvornTurnsArrows` — full galvorn takes no arrow damage and wears instead; three pieces do
  not stop it.

In game:
- Throw a fire pot, a plate, a pebble, a conker, a mystery web and an exploding termite; shoot a
  crossbow bolt and a poisoned arrow: each flies, hits and breaks or drops as before.
- Gandalf's staff fireball, a mountain troll's thrown rock, a marsh wraith's ball, the Mallorn
  Ent's leaf bomb and the snow troll's snowball reach and hurt their targets.
- Lay a lion, bear, giraffe or wargskin rug; place a boss trophy; ride a barrel boat; break a
  treasure pile and watch it fall.
## E16 Spawning and invasions
Automatic tests (`LOTRSpawningGameTests`):
- `shireSpawnsItsHobbits` — the Shire's lists always give an entry, hobbits above all.
- `dampingShrinksTheCap` — the cap falls per extra player, to the stationary point, never below 1.

In game:
- Walk through several biomes: each has its own people and animals, none spawning within 24
  blocks of you, and the numbers level off rather than climbing.
- Stay near a border at war: invasions arrive with their warbands and the invasion bar; blow a
  warhorn to call one.
- Wait in Middle-earth: bandits, travelling traders, Gollum near the High Pass and the Grey
  Wanderer turn up in time.
- `/spawnDamping` on a server with several players lowers the numbers.
## E17 Dimension, terrain and world types
Automatic tests (`LOTRWorldGameTests`):
- `layersFollowTheMap` — Hobbiton lies in the Shire whatever the seed, and one seed gives the same
  biomes and variants twice. The test server has no Middle-earth level, so real generation is
  only checked here in game.

In game:
- New "Middle-earth" world: you start there; new "M.E. Classic" world: random biomes, no control
  zones. The red book map matches the land you walk through.
- Spawning: NPCs still appear by variant, e.g. forest variants and lakes keep to their own lists,
  as before.
- Die far from a bed in Middle-earth (over 5000 blocks), far from spawn with no bed (over 2000):
  you come back 500 to 1500 blocks from where you fell, on the surface. Die in Utumno: back by its
  entrance in Middle-earth.
## E18 Biomes
Automatic tests (`LOTRWorldGameTests`):
- `biomesAreFoundByHolder` — every Middle-earth biome is found from its registry holder; vanilla
  plains is not one of them.

In game:
- Travel the map (the Shire, Lothlórien, Mirkwood, Rohan, Gondor, Mordor, Near Harad, the Far
  Harad jungle, Rhûn, Forodwaith): each has its heights, colours, trees, flowers and people; F3
  names the biome and variant.
- Bone meal on grass grows that biome's own grasses and flowers.
- Variants (scrubland, wasteland, dunes, forests, orchards) show their surface and plants.
- Villages appear in their own biomes; lakes and rivers are left out near mountains and fixed
  settlements.
## E19 Features and mapgen
Automatic tests (`LOTRWorldGameTests`):
- `featuresAnswer` — every tree type builds a generator; a waypoint and Mount Doom count as map
  features, the far ocean does not.

In game:
- Trees of each kind in their biomes (mallorns in Lothlórien, Mirk oaks in Mirkwood, baobabs in Far
  Harad); saplings grow them, vanilla's too.
- Reeds in shallow still water; bushes, flowers, yams and ores where they belong.
- Caves and ravines cut through the land, with more ravines in Gorgoroth; dwarven mines and the
  Tauredain pyramid appear; roads link the waypoints, with no random lakes on them.
- Chunk generation feels no slower than before.
## E20 Structures and villages
Automatic tests:
- `LOTRStructureGameTests.everyStructureBuilds` — all 332 non-village spawner entries build without
  throwing, most standing.
- `LOTRPlayerDataGameTests.newPlayerSavesWithoutProblems` — a fresh player's data saves whole.

In game:
- Make a new player in a new world, set no alignment, quit and rejoin: options such as the map
  toggles are kept, and the log has no "Failed to encode" line.
- Spawn the Gulf Tower with its spawner, and a Gulf Harad town: towers stand, with their trapdoors.
- Spawn one village of each people with its spawner: buildings, chests, banners and people as in the
  B17 pass (village builds are not in the automatic test).
## E21 Portals and Utumno
Automatic tests (`LOTRWorldGameTests`):
- `utumnoLevelsFollowTheirBases` — ice, obsidian and fire each from their base up.

In game (the test server has neither dimension):
- Throw a gold ring into fire in the overworld: a blast, and the Ring portal three blocks above; go
  through and back, once only per world.
- With Lothlórien or High Elf alignment, drop elanor or niphredil on a valid frame: an elven portal;
  with Mordor, Angmar or Dol Guldur alignment, bones: a Morgul portal. Stand in one until it takes you.
- Utumno's entrance takes you to the ice level's top corridor; its brick breaks only with the Pickaxe of
  the Underworld, and not between levels; water freezes on ice and boils on fire; ice and water
  buckets vanish on fire with a hiss; dying there returns you by the entrance, 40 to 80 blocks off.
- Kill fifteen servants by an altar: it becomes the way out.
## E22 Map, waypoints, fast travel and conquest
Automatic tests (`LOTRMapGameTests`):
- `fastTravelArrives` — the player lands at the waypoint, the clock restarts, the journey is counted.
- `waitShrinksWithUse` — the longest wait at first, shorter after each journey.

In game:
- Open the map: waypoints by region, roads, your position, other players per the settings; labels and
  sepia toggles.
- Fast travel with a horse, a hired unit and a leashed animal: all come along, you are put back on
  the mount, the journey screen shows; moving cancels the countdown, being hunted refuses it.
- Make, rename, share and delete a custom waypoint, and travel to one; it is refused below the
  config's minimum height and on banner-protected land.
- Conquest: kills raise a zone's strength on the Table of Command's map; `/conquest` works; a
  conquered zone opens its waypoints and spawns conquest NPCs.
## E23 Quests, mini-quests and fellowships
Automatic tests (`LOTRNPCGameTests`):
- `hobbitsOfferQuestsThatSave` — a hobbit's quests are valid and come back whole from a save.

In game:
- Take, track, complete and delete mini-quests of each kind (collect, kill, kill by faction, pickpocket,
  bounty); rewards, alignment and the red book's records follow. Quit and rejoin mid-quest.
- The Grey Wanderer's welcome quest through its stages: the map, the factions screen, the pouches.
- Fellowships: create, invite, accept, reject, rename, set icon, toggle PvP and map sharing, transfer,
  remove, leave, disband, each from the screen, with a second player; messages reach the right people.
- Bounties: kill a faction's people in its land 25 times: a bounty notice, and a bounty quest offered.
## E24 Achievements, titles, shields and capes
Automatic tests (`LOTRAchievementGameTests`):
- `achievementsAreEarnedOnce` — earned once, counted once.
- `titlesFollowAlignment` — a title needs its alignment, and is taken away on falling below.

In game:
- Enter new biomes: their achievements pop up, and the region's waypoints unlock. Carry a pouch, ten
  crafting tables, 128 bolts: each earns once.
- Choose a title and a colour: it shows before your name in chat; lose the alignment: told so, and it goes.
- Wear a shield you qualify for: others see it; one you do not qualify for is refused.
- NPC capes show on those who wore them; place each banner type.
## E25 Commands
Automatic tests (`LOTRCommandGameTests`):
- `everyCommandIsRegistered` — the original's commands by name, and the `/fchat` alias.
- `fchatRedirectsToFmsg`.

In game:
- `/banStructures`, `/allowStructures` and `/opHideMap` work for those permitted, on a dedicated server and on LAN
  (the original had them on a dedicated server only; kept on LAN by the user).
- `/fchat bind "Name"`, then `/fchat hello`: the fellowship hears it; `/fmsg unbind` with nothing bound is
  harmless.
- As an op, try each once: `/alignment`, `/alignmentsee`, `/facRelations`, `/alignmentZones`, `/conquest`,
  `/invasion`, `/lotrEnchant`, `/lotrAchievement`, `/lotrDate`, `/lotr_time`, `/lotrWaypoints`, `/wpCooldown`,
  `/fastTravelClock`, `/pledgeCooldown`, `/spawnDamping`, `/strTimelapse`, `/fellowship`. As a non-op, each is refused.
## E26 Screens
Automatic test (`LOTRClientGameTests`): a real Middle-earth world, and all nine Red Book screens drawn, with
screenshots in `build/run/clientGameTest/screenshots`.

In game:
- Every container: crafting tables, forge, oven, millstone, barrel, unsmeltery, anvil, pouch, chest with pouch,
  cracker, coin exchange: shift-click, close and reopen.
- NPC screens: talk, trade, hire, a hired unit's commands, the warrior's and farmer's inventories, a
  mini-quest offer, mount inventory; the banner, beacon, sign, branding iron and horn screens; the respawner.
- Main menu: the map pans; Mod Menu opens; the config screen saves.
## E27 HUD, keys and the client tick
Automatic: the mixin audit (`LOTRClientGameTests`).

In game:
- Draw a Mordor bow, a blowgun and a crossbow: the view narrows as with a vanilla bow; holding a loaded
  crossbow stays narrowed; switching away restores it.
- L opens the menu; the arrow keys cycle the alignment bar; M and F act in the map only.
- Alignment bar: gains and losses tick, the drain icon, the rank name, hide option. Compass, date on a new day,
  mini-quest tracker, invasion bar, banner repossess message.
- Misty Mountains mist above y 72; a barrow wight near darkens the view; looking at the sun glares; frost and burn
  overlays; F3 shows biome and variant.
## E28 Rendering
Automatic: every entity set out and drawn in a real Middle-earth world, with a screenshot; no crash, no missing
texture.

In game:
- Walk among each people's NPCs close up: skins, armour, held items, capes, scales; horses and wargs with riders;
  the big ones (trolls, Ents, Balrog, mumakil if any) fill their hitboxes.
- Connected-texture blocks, gates, banners, trophies, rugs, kebab stands, plates, mugs in the world and in the hand.
- Sky, moon phases, fog, clouds, northern lights in the far north, rain and sandstorm-free deserts; with Sodium too.
## E29 Particles, sounds and music
Automatic: every particle type of the mod's makes a particle in a real Middle-earth world, the glow in its
tints (`LOTRClientGameTests`).

In game:
- Elven torch and high-elven chandelier: a soft turquoise glow rising and fading (it was white end-rod sparks).
  The four mallorn torches: the same glow in silver, blue, gold and green (they were dust). Elven portal: the
  glow shooting upward.
- Gandalf's white staff: the ring of flame is the mod's blue, not soul fire.
- Dead Marshes: lights, faces in the water. Mirkwood and Morgul water bubbling; spray at waterfalls.
- Ambience on: a sea's sound and waves on a coast; whispers on the Barrow-downs and in Dol Guldur; wind high up,
  lower in rain. Off in the options: all of those stop, and "New weather" off brings vanilla's rain back.
- Music pack in `.minecraft/lotrmusic`: a region's track by day, night and in caves; vanilla music silent in
  Middle-earth; "Display music track" shows the title. The jazz elf stops other music.

---

## Playthrough paths (E30)
Survival, in a new Middle-earth world, one path at a time; note anything that stops the path.

### First steps
Arrive in Middle-earth: the mod's menu on L, the map on M, the first
achievements. Punch a tree, make a tool, kill something, eat the mod's food, sleep; day and season on the compass.
Find a hobbit: talk, read its speech. A bandit steals from you; orcs at night in a hostile biome.

### Alignment economy
Kill a faction's enemies until the alignment bar shows a rank. Buy a little from a trader with coins, sell them
something back. Reach pledge alignment, pledge from the factions page, feel the
penalties and the kill bonus; break the pledge and wait out the cooldown. Hire a unit: its faction table recipe,
orders from the unit's screen, its rank-gated gear. Use the faction crafting table only once its alignment is met.

### Travel
Unlock a waypoint by walking there; fast travel from the map and see the journey screen, cost and cooldown. Make a
custom waypoint, share it with a fellowship. Mount a horse, then a warg or a boar.
Go through a Ring portal both ways with a gold ring, and an elven and a Morgul one if you can.

### War
Take a banner, protect a place with it, and let a second player or a low-alignment NPC test it. Blow a warhorn and
beat the invasion; see the invasion bar. Conquest: kill in a zone and see its strength rise on the Table of
Command's map; `/conquest` as an op. Build a war party, order it with the command sword. Set off an orc bomb
and open and close a fortress gate.

### Quests and fellowships
Take a mini-quest from a hobbit and from a faction captain: collect, kill, and bounty kinds. Finish, fail by
killing the quest-giver, and lose alignment for it. Claim a reward; read the tracker. Make a fellowship, invite,
chat with `/fchat`, promote, hit a member with friendly fire off, share a waypoint, leave and disband.

### Utumno and the endgame
Find the Utumno entrance in the far north, go down through the ice, obsidian and fire levels: rules there,
mobs and the altars of Utumno, the Balrog; the return portal. Gather mithril and make its gear; a boss trophy.
Then the menu: achievements and shields earned, and the title you chose showing in chat.
