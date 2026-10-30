# LOTR Port — Master Work Plan

This file is the single source of truth for the multi-session effort to audit,
fix, clean up and finish the Fabric 26.2 port of the 1.7.10 LOTR mod. It is
written so any fresh chat can pick up one work unit without the history of the
others.

## Parity tooling

Removed in C6 (2026-10-17): the `tools/` scripts and the `docs/parity/` ledgers
served Tracks A and B and are gone. Their findings live in the *Result* lines
below; mentions of them there are history.

## How to use this file across chats

1. Start a new chat with: **"Read PORT_PLAN.md and do work unit `<ID>`."**
2. The chat reads the "Standing rules" below, then only the files its unit names.
3. At the end of the unit the chat:
   - ticks the unit's box and fills in its **Result** line (one or two sentences),
   - appends any new findings to the **Findings backlog** at the bottom (don't fix
     them in the same unit unless the unit says so),
   - does **not** commit — the user makes all commits themselves. Leave changes
     in the working tree and say what is ready to commit.
4. If a context window runs out mid-unit, the next chat reads the unit's
   **Result** / partial notes and continues. Units are sized to fit comfortably in
   one chat; split one into `a`/`b` here if it doesn't.

## Standing rules (apply to every unit)

- `old mod/src/main/java/lotr/` is the specification. Mirror its logic; a
  divergence is a bug by default — subject to the modern-vanilla rule below. Check the registration site in
  `old mod/.../common/LOTRMod.java` before claiming a block/item diverges.
- **Modern vanilla wins over inherited 1.7.10 values.** The port targets
  Minecraft 26.2, so values must respect the mod *and* sit naturally beside
  today's vanilla. Before "restoring" an old value, ask where it came from:
  - **The mod's own decision** (it chose a number or behaviour vanilla never
    had): port the original. Examples: Utumno brick's `Float.MAX_VALUE` blast
    resistance; wooden bars being wood rather than metal; the LOTR stone slabs'
    fixed hardness.
  - **Inherited from 1.7.10 vanilla** (the mod copied a vanilla block's
    numbers, extended a vanilla class, or got the value from a 1.7.10 vanilla
    mechanism) **and vanilla has changed it since**: use the current 26.2
    vanilla value. Example: a custom dirt whose hardness matched 1.7.10 dirt
    should now match 26.2 dirt, not 1.7.10 dirt. Likewise 1.7.10 `BlockWall`
    copied one block's strength for all sixteen wall kinds; modern walls copy
    their own base, so the port follows modern walls.
  - If the old value equals both 1.7.10 and 26.2 vanilla, there is nothing to
    decide. If it is unclear which case applies, note it in the backlog and let
    the user decide rather than guessing.
  Record in the unit's Result which values were kept modern under this rule, so
  they are not later "fixed" back.
- Fix exactly what a unit describes. Suspected knock-ons go to the Findings
  backlog, not into the diff. Improvements are *suggested*, not applied.
- Porting an item/block includes its systems: creative tab, tags, recipes, loot,
  modifiers (`LOTRModifiers`), dispenser behaviour, lang, model.
- Be exhaustive within a unit: compare every class and behaviour it covers,
  not a sample. A unit may take several sessions; split it into sub-units
  (B5a, B5b...) here, finish each fully, and tick the parent last.
- Faction crafting tables are built exactly like today's vanilla crafting
  table (wood, 2.5, axe, burnable, fuel), whatever Material the original used
  (user decision). Only the Morgul table's glow is kept from the original.
- Textures: never edit pixels; do copy/rename PNGs from `old mod/.../textures/`.
- Don't alter vanilla recipes; faction recipes stay on faction tables.
- Intentionally excluded (never list as missing): `lotr:Gravel`, armour stand,
  other vanilla duplicates. (Pouches were excluded until the user asked for
  them after D14b; see "Pouches" under D14.)
- No ritual final `./gradlew build`; compile mid-change only to settle an API
  question. The user builds and tests in game.

- **Track what cannot be ported.** Anything an audit finds that cannot be
  ported yet goes on the *Deferred-port tracker* (below Track D), under the
  unit that unblocks it, and not only in the unit's *Result* or a code
  comment.

## Snapshot of where the port stands (2026-09-23)

| Area (old package) | Old classes | Port status |
|---|---|---|
| Blocks (`common/block`) | 311 | ~1434 block lang keys vs 1330 old (flattening) — **largely done** |
| Items (`common/item`) | 132 | ~858 item lang keys vs 914 old — **largely done**, gaps to audit |
| Tile entities | 38 | 21 ported (the elven/dwarven/orc/alloy forge variants appear to be merged into one `LOTRForgeBlockEntity`; confirm in B5); missing: bookshelf, flower pot, mob spawner, spawner chest, portals, gulduril, corrupt mallorn, ithildin sign |
| Recipes / crafting tables | 18 | Ported (faction shaped/shapeless/transmute, brewing, millstone, pipe dye, poison) |
| Enchant / modifiers | 22 | `LOTRModifiers` + mixin — ported, needs audit |
| Factions / alignment | 9 | 11 classes, alignment attachment, command — ported core |
| Dispenser behaviours | 14 | Only generic projectile behaviours registered; conker, mystery web, orc bomb, rhun fire jar, spear, termite, throwing axe, spawn egg not verified |
| Projectiles | 19 | 11 ported; missing spear, fish hook/fishing, smoke ring, thrown termite (the thrown rock and troll snowball since D9n-b, the marsh wraith ball since D9p, the mallorn leaf bomb since D9q) |
| Item entities (rugs, banners, barrel, portal, falling treasure, trader respawn) | 16 | Only stone troll & boss trophy |
| NPCs + AI (`entity/npc`, `entity/ai`) | 444 + 56 | **Not started** |
| Animals (`entity/animal`) | 37 | **Not started** |
| Dimension / biomes / genlayer / features / structures / villages / mapgen | ~620 | **Not started** (`LOTRDimension` is a deliberately reduced stub) |
| Spawning / invasions | 10 | `LOTRInvasions` only |
| Player data, quests, fellowships, titles, capes, shields, achievements, waypoints/fast travel, map | ~60 + GUIs | **Not started** (only alignment + alcohol tolerance persisted) |
| Networking | 137 | 5 payloads |
| GUIs | 85 | 10 screens + faction screen |
| Client fx / particles / sounds | 35 | Minimal |
| Commands | 25 | 1 (`alignment`) |
| Config | 2 + `LOTRConfig` | None |

Total port: ~46k lines of Java across 280 files.

---

## Track A — Parity ledger (do first; everything else keys off it)

- [x] **A1 Item/block ledger.** Write a script (keep it in `tools/`) that maps
  every `public static Block|Item` in old `LOTRMod.java` (plus metadata subtypes
  from each block's `getSubBlocks`/names array and the old `en_US.lang`) to the
  port's registry ID, producing `docs/parity/items_blocks.csv` with columns
  `old_field, old_meta, old_lang_name, new_id, status(ported|missing|excluded|merged), notes`.
  Match by English display name first (lang files on both sides) — name-based
  field matching is unreliable because the port uses faction-first names
  (`gondor_chestplate` vs `bodyGondor`). *Result:* `tools/parity_items_blocks.py`
  (+ hand rows in `tools/parity_overrides.csv`) → `docs/parity/items_blocks.csv`,
  `docs/parity/port_only.csv`. 2,324 old entries: **2,204 ported**, 39 merged
  (double slabs, bare berry bushes, powered rail), 6 excluded, **43 `vanilla?`**
  (vanilla doors/gates/trapdoors, copper, rabbit, iron horse armour, red
  sandstone set, stone-brick walls… — awaiting the user's confirmation that they
  count as vanilla duplicates), **32 missing**: stalactites/stalagmites ×6,
  fallen leaves ×4, spawner chests ×3, elven/morgul/utumno/utumno-return portals,
  coral reef, goran, marsh lights, rhûn fire, bookshelf storage, utumno entrance
  brick, carved black Gondor brick; items: 4 rugs, branding iron, dyed feather,
  NPC respawner, structure spawner. 96 port-only IDs (lang sub-keys, wall
  banners, extra blocks) — skim for renames the matcher missed.
- [x] **A2 Systems ledger.** Same idea for non-item systems: one row per old
  class under `old mod/src/main/java/lotr/` → port class or `missing`/`excluded`.
  Output `docs/parity/classes.csv`. *Result:* `tools/parity_classes.py`
  (overrides: `tools/parity_class_overrides.csv`). Statuses:
  ported (name match), absorbed (all backed items ported), referenced (old
  class named in a port comment — confirm in the B unit), base (abstract),
  missing. Of 2,502 old classes (211 ported, 280 absorbed, 106 referenced, 99 abstract, 1,793 missing), blocks are ~95% ported/absorbed; items ~85%;
  enchant 14/22 referenced (the remaining 8 — MeleeReach, ProtectionFall/Fire/
  Mithril/Ranged, RangedKnockback, WeaponSpecial, Combining — are probably
  folded into `LOTRModifiers`; verify in B11); recipes 7/18 (dye/feather/
  turban/party-hat/armour-dye/banner/treasure-pile/vessel recipe classes not
  found — check `LOTRTranscribedRecipes` in B6); dispensers 6/14; tile
  entities 23/38 (alloy/elven/orc forge variants unmatched — confirm merge in
  B5); commands 1/25; network 6/137; everything under world/, npc, ai, animal,
  quest, fellowship, fx, sound is missing. The name heuristic has false positives
  (e.g. `LOTRModelBanner` → `LOTRBannerModel` is right, but check "ported" rows
  with several candidates).
- [x] **A3 Asset ledger.** List old textures/sounds/lang keys with no counterpart
  in `src/main/resources`, and port assets that nothing references (orphans).
  *Result:* `tools/parity_assets.py` (hash-matched, since copies are
  byte-identical) → `docs/parity/assets_old.csv`, `assets_orphans.csv`,
  `lang_missing.csv`. Item textures: 1,129 ported / 93 missing; block textures:
  1,574 / 102. The missing ones are mostly expected (pouches, armour stand,
  vanilla duplicates, `_fast` leaves which modern MC doesn't need, bed item icons,
  rugs), but see backlog for the ones that point at missing features. All mob,
  cape, shield, sky, weather, map, gui/npc/quest textures and all mob/ambient
  sounds are unported (they belong to Track D). 11 port files are unreferenced
  (CTM sprites excluded since they are named at runtime). 3,723 old lang lines
  have no text match; they cluster in achievements, waypoints, entity names,
  structures, GUI, titles, biomes, shields, commands — again Track D.

## Track B — Audit & bug-fix of ported areas

Each unit: read the old classes, read the port classes, list divergences in
the unit's Result, fix the confirmed ones, backlog the rest. Test notes should
say what the user should check in game.

- [x] **B1 Registration & bootstrap.** `LOTRMod`, `LOTRModClient`, init order,
  `MOD_ID` (contains spaces — only used for the logger? confirm), fabric.mod.json
  metadata (empty authors/description), access widener, mixin config. *Result:*
  No behaviour bugs found; nothing changed. Registration happens in static
  initialisers, so `init()` order only decides class-load order and is safe
  (`LOTRMillstoneRecipes.createRecipes()` loads `LOTRItems` before
  `LOTRItems.init()` is reached — harmless, though untidy). `MOD_ID` is only the
  logger name. Access widener entries (PrimedTnt owner, ThrownTrident loyalty/
  foil) are all used and documented. Compared against old `LOTRMod.load()`/
  `preload`/`onServerStarting`: fire info and harvest levels moved to B2
  (backlog), commands/speech/lore/achievements/titles/dimension belong to
  Track D, `onMissingMappings` is 1.7.10 world migration and does not apply.
  Suggestions for the user are in the backlog under [B1].
- [x] **B2 Blocks — building sets** (stone/brick/slab/stair/wall/pillar, CTM
  rendering in `client/render/ctm`, woods/leaves/saplings/beams/fences). Check
  hardness, resistance, tool tags, flammability, loot, map colour, sounds against
  old `LOTRMod.java` values. *Result:* New `tools/audit_block_props.py`
  replays 1.7.10's setHardness/setResistance/setStepSound arithmetic per block
  and compares it with `LOTRBlocks` → `docs/parity/block_props.csv`
  (891 match; doors, trapdoors, glass, panes, buttons, pressure plates and
  ladders the script can't parse were checked by hand and match). Fixed:
  (1) the 108 stone slabs of `slabSingle`…`slabSingle14` now use hardness 2 /
  resistance 6 / stone sound via `registerStoneSlab` (they copied their base
  block's 1.5); (2) wood bars are 2 / 3 / wood, axe, no tool needed, and reed
  bars 0.5 / grass / no tool (both were metal bars, 5 / 6, pickaxe);
  (3) Utumno bricks and pillars (and so their slabs/stairs/walls) have
  `Float.MAX_VALUE` blast resistance as in the original — the port's comment
  claiming the original never called setResistance was wrong; (4) fire spread: added wood bars, reed bars, double flowers,
  Mordor moss, daub, thatch/reed slabs and stairs, and removed it from reeds,
  corn, grapevine and riverweed, which the original never set on fire;
  (5) dirt/sand/gravel slabs cut from vanilla blocks are now shovel-mineable
  instead of pickaxe. All other harvest levels match `setHarvestLevel`. Map
  colours follow material as in 1.7.10. Tag changes are datagen output: re-run
  datagen. Kept modern under the modern-vanilla rule: walls copy their own
  base block (1.7.10 `BlockWall` copied one block for all sixteen kinds, which
  would have made the white sandstone wall 1.5 / 6); the audit script skips
  those walls. The stone slabs' 2 / 6 and thatch's 60/20 fire values also
  equal modern vanilla (stone slabs, hay). In game: break a Gondor brick slab (slightly slower), blow up Utumno
  brick with TNT (should survive), light thatch stairs, break wood bars by hand.
- [x] **B3 Blocks — plants & farming** (crops, corn, grapevine, berry bush,
  hanging fruit, reeds, riverweed, morgul shroom, farmland, sapling growth into
  LOTR trees — trees need Track D features, note stubs). *Result:* Fixed, all against the original classes:
  crops — the four vanilla-shaped loot tables (leek, lettuce, turnip, yam)
  used 1.7.10's 8/15 bonus chance, now 26.2's 4/7 (modern-vanilla rule);
  lettuce renders as a cross (`getRenderType` 1) instead of `#`; ripe pipeweed
  crop and wild pipeweed smoke again (`LOTRPlantBlock.pipeweedSmoke`).
  Corn — may also be planted on dirt/grass/sand beside water (Forge's Beach
  plant rule), and a stalk that grows a segment still gets its ear roll that
  tick. Grapevine — seeds are a new `LOTRGrapeSeedsItem` that only plants onto
  a bare post with farmland at most three blocks below (they placed a vine
  anywhere); ripening uses `getGrowthFactor` (farmland 3x3, 1 in 80/growth+1,
  was a flat 1/12); harvest drops are `getVineDrops` exactly; a player
  breaking a vine leaves the post (`removedByPlayer`); a post may stand on a
  vine; the post is hardness 2 / wood / solid / axe (was an instabreak
  walk-through plant); hoes till dirt, grass, path and mud under a grapevine
  (`LOTRBlockGrapevine.hoeing`), and mud now needs air or a vine above like
  vanilla soil (it tilled under anything). Berry bush — fast growth only on
  farmland in light 9+, otherwise light/2000 on any soil (grass used the fast
  branch). Hanging fruit blast resistance 0.6 (1.7.10's `setResistance(1)`).
  Mud farmland turns to mud, not dirt, when a block is set on it (scheduled
  tick path). Waste block (from B2) — new `LOTRWasteBlock`: soul-sand collision
  and 0.4 slow (modern soul sand, which 1.7.10's behaviour matched),
  infiniburn on top, and eight random per-face texture models from the
  original's `_var0..7` sprites (copied, not edited). Matches already:
  morgul shroom spreading, riverweed, crop seeds, berry-bush harvest/loot,
  hanging fruit support. Kept modern: grape ripening uses today's crop light
  test (`getRawBrightness(pos, 0)`), not 1.7.10's block-above test. Re-run
  datagen (models, tags). In game: plant grape seeds on a post over farmland,
  hoe under a post, bone-meal lettuce, stand on waste block, light fire on it.
- [x] **B4 Blocks — functional** (gates, dwarven/ithildin doors, dart trap,
  orc bomb, quagmire, rope, chains, mechanised rail, beacon, table of command,
  utumno return portal, khamul's fire, treasure piles, troll totem). *Result:* Fixed:
  (1) Blast resistance converted from 1.7.10's `setResistance` (x3/5) where
  the port had copied the raw number: gates (wood 3, stone/metal/dwarven door
  6), barrel 3, beacon 3, chandeliers 1.2, kebab stand 0.6, weapon rack 0.6,
  forges/unsmeltery/dart trap 4, troll totem 12 (it also had NO hardness at
  all and broke instantly — now 5, pickaxe). Quagmire hardness 1 (comment
  claimed the original never set one). Ungoliant web hardness 2, orc chain
  metal sound, mud dirt path 0.5/gravel — the mod's own values. Termite mound
  stone sound. (2) [Superseded in B5 by the user: all faction tables now
  match the vanilla crafting table.] (3) Block-entity drops: in
  26.2 `affectNeighborsAfterRemoval` runs AFTER the block entity is removed
  (checked in LevelChunk bytecode), so the kebab stand and weapon rack lost
  their contents when broken; their drops now happen in
  `preRemoveSideEffects`. The forge/oven/unsmeltery/dart trap drop code there
  was dead (Container block entities drop by themselves) and was removed with
  its wrong comments. (4) Rope retracts with anything but rope in hand, into the
  player's inventory. (5) Khamûl's fire: original tick rate (2 + 0..9, the
  comment claimed 30) and it now burns LOTR stone and gates as the original's
  Material.rock/clay test did. (6) Treasure piles fall instead of breaking when
  undermined, and can be placed over air. (7) Table of command is pickaxe-
  mineable (it required a tool but had none, so never dropped). (8) Particles:
  new `LOTRParticles` (morgul portal/water, white and quendite smoke) with
  client classes in `client/particle`, and `LOTRBlockParticles` + a
  `Block.animateTick` mixin hook for plain blocks: Mordor rock smoke, hearth
  smoke over fire, Morgul table flames, Dol Guldur table and corrupt mallorn
  sparks, Morgul flower, quendite grass. (9) Corn restored to 3 high (user),
  bone meal only grows the second segment as in the original. Checked and
  matching: gate flood fill/redstone/culling, dwarven and ithildin doors (break
  handling lives in the block entity), orc bomb, orc chain (climbable),
  mechanised rail, beacon, table of command zoom, Utumno return blocks.
  `tools/audit_block_props.py` now also reads literal `.strength()`/`.sound()`
  in registrations and helper bodies; its remaining 21 rows are known and
  expected: crop/vine/riverweed sounds kept modern (rule), wood crafting tables
  and grapevines (parser can't follow a ternary / else-branch). Re-run datagen.
  In game: break a kebab stand with meat and a weapon rack with a sword, light Khamûl's fire on Gondor brick, drop a
  treasure pile off a ledge, retract a hithlain rope holding a sword.
- [x] **B5 Block entities & menus** (barrel/brewing, forge, unsmeltery, hobbit
  oven, millstone, dale cracker, chest, mug, plate, kebab stand, weapon rack,
  animal/ent jar). Check tick logic, fuel/recipe tables, NBT/component
  persistence across save/reload, hopper interaction, comparator output,
  slot shift-click rules. *Result:* Split:
  - [x] **B5a Forges and unsmeltery.** *Result:* Tick loop, alloy pairs, special
    smelts and material filter already matched. Fixed: both are now
    `BaseContainerBlockEntity` (an anvil-named forge/unsmeltery keeps its name;
    it was never set or saved) and `WorldlyContainer` with
    `getAccessibleSlotsFromSide`'s rules (fuel from the sides; inputs from the
    top, emptiest lane first; outputs and fuel below, fuel only giving up an
    empty bucket) — hoppers could previously fill the alloy slots and pull
    inputs out. Hoppers may only insert what `canMachineInsertInput` allowed
    (things with a smelting result — not alloy-only ingots) and fuel. GUI slots
    are plain `Slot`s as in the original (anything by hand); shift-click routes
    as `transferStackInSlot` did. Forges pay smelting XP again (vanilla's
    result slot only pays `AbstractFurnaceBlockEntity`): furnace-recipe XP, or
    `addSmeltingXPForItem`'s 0.7/0.8/1.0 for the alloys and mithril, stored per
    forge and paid when outputs are taken. Forges puff `useLargeSmoke`'s six
    corner clouds. Unsmeltery counts materials recursively through sub-recipes
    (iron blocks = 9 ingots each), refuses burnable block items, output slot is
    take-only with no XP (`LOTRSlotUnsmeltResult`). Screens and the rocking
    renderer match. Kept: the crackle sound is today's vanilla furnace effect,
    which the original's copied 1.7.10 furnace effect becomes under the
    modern-vanilla rule; forge lava sparks are a port addition, unsmeltery keeps the largest recipe count rather than the
    first found (modern recipe order is not the original's).
  - [x] **B5b Barrel, brewing, mugs/vessels.** *Result:* No bugs found; nothing
    changed. Checked against `LOTRTileEntityBarrel`, `LOTRBlockBarrel`,
    `LOTRItemBarrel`, `LOTRContainerBarrel`, `LOTRSlotBarrel(Result)`,
    `LOTRGuiBarrel`, `LOTRPacketBrewingButton`, `LOTRBrewingRecipes` (all 29
    recipes, and the `bone`/`apple` ore groups exactly), `LOTRTileEntityMug`,
    `LOTRBlockMug` and its six vessel subclasses (sizes and sounds),
    `LOTRRenderMug` (every meniscus/liquid number). Modes, 12000-tick strength
    steps, stop-early strength, start consuming one of each (buckets back),
    tap filling and emptying, poisoning, creative-break flag, item keeping its
    brew, hopper sides (the original's quirk of accepting ingredients while
    brewing is kept), GUI fill/bubbles/button, mug take/fill/drink/poison, rain
    filling, drops. Port additions noted: the button packet also checks
    `stillValid`. Needs other systems: floating barrel entity placed on water
    (D4). (`brewDrinkInBarrel`: D7c.)
  - [x] **B5c Hobbit oven, millstone, kebab stand.** *Result:* Hobbit oven —
    cooking logic matched; fixed the same gaps as the forge: now
    `BaseContainerBlockEntity` (name kept) + `WorldlyContainer` (hopper
    sides; hoppers insert only food-cookable inputs and fuel, as
    `isItemValidForSlot`), plain GUI slots, original shift-click routing,
    cooking XP paid from its `SlotFurnace` outputs, pickaxe + tool needed
    (Material.rock). Millstone — logic, 25 cracked-brick pairs and hopper
    sides matched; input slot made plain with original shift-click, pickaxe +
    tool needed (Material.rock). Barrel (B5b) given the axe tag
    (Material.wood). Kebab stand — cooking/fuel-from-below/spin matched;
    fixed: it drops as one item holding its meat (`KEBAB_DATA`, tooltip
    "N meat"/"Cooked", placing restores it with the fire out,
    pick-block keeps it, creative break drops nothing) instead of spilling the
    meat; it no longer needs a block beneath it (the original never checked);
    holding meat at a full spit does nothing instead of taking a piece.
    Screens matched. (`cookKebab` and `smeltObsidianShard`: D7c.)
  - [x] **B5d Dale cracker, chest, plate, weapon rack, animal jar, ent jar.**
    *Result:* Chests (vanilla `ChestBlock` base, so lid/hopper/comparator
    are modern vanilla) — added tool tags from each chest's Material: stone and
    Ancient Haradric need a pickaxe, lebethron casket and mallorn box are axe,
    reed basket none. Plate — matched. Weapon rack — matched; clicking a
    block's underside places a floor rack again (the original's
    `onBlockPlaced`); its tighter selection boxes are a documented port choice.
    Ent jar — matched; shovel tag (Material.clay); the "bucket needs a full
    jar" rule is a documented fix of the original's water duplication.
    Animal jar — the held jar/cage releases its creature two blocks ahead on
    right-click in the air (`onItemRightClick`; the port had no release on the
    item), and a placed jar no longer lets it out on click (the original had no
    such interaction); bird cages hang anywhere (`canBlockStay` true), the
    butterfly jar still needs a floor; catch/release sound is the original's
    "random.pop" (was the chicken egg sound). Dale cracker — matched (closing
    returns unsealed contents to the inventory, the modern convention, where
    the original dropped them). Needs other systems (D8): jar occupant
    bobbing/turning/sounds and the Lórien butterfly's light 7; catching needs
    the LOTR birds/butterflies. (`catchButterfly`: D7c.)
  - [x] **B5e Dart trap, beacon, table of command, troll totem, banner, carved
    sign, dwarven door block entities.** *Result:* Dart trap — debug code and
    a doubled launch sound (1002 played twice) removed. Beacon, table of
    command, banner — matched (the banner BE stores nothing; owner and
    protection data arrive with banner territory, D). Troll totem — jaw
    animation, sync and summon geometry match; the summon raises the
    Hill-troll Chieftain (D9q). Stale
    `docs/TODO-*.md` references (troll totem, table of command) repointed to
    Track D. Carved sign — lines, 15-char cap, one-time edit by the carver,
    NBT keys match. Open (not changed): 26.2's renderer `getViewDistance()`
    takes no block entity, so the ithildin sign draws to 40 blocks like the
    plain one (original 32). Dwarven door — matched, including dissolve on
    break (`preRemoveSideEffects`). Two knowing divergences: the original's
    `getGlowBrightness` read the base BE at (doorPosX, baseY, baseZ) — a typo
    for doorBaseX — the port reads the base; and `replacementGlowTicks` (keeps
    the glow when 1.7.10 swapped the tile entity on open/close) is not needed:
    `LevelChunk.setBlockState` removes the block entity only when the block
    itself changes (checked in the 26.2 bytecode), and the gate toggles
    `OPEN` on the same block, so the door keeps its block entity and glow.
- [x] **B6 Crafting tables & recipes.** Every faction table opens, filters to
  the right recipes; `LOTRTranscribedRecipes` (1731 lines) vs old
  `lotr/common/recipe/LOTRRecipes.java`; recipe book categories. *Result:* Split:
  - [x] **B6a Tables, menu, recipe types.** All 27 tables' factions match the
    `LOTRBlock*Table` subclasses (Dol Amroth→Gondor, Gulf/Umbar→Near Harad,
    Rivendell→High Elf, Moredain→Morwaith, Rhûn→Rhudel). Per-table recipe
    types reproduce the per-table lists (`addRecipeTo` groups = `Groups`);
    no vanilla recipes at faction tables, no faction recipes at the vanilla
    table — as the original. Fixed: the alignment failure used an invented
    `container.lotr.crafting.alignmentTooLow` message (key removed) — now
    `notifyAlignmentNotHighEnough` (`chat.lotr.insufficientAlignment`), plus
    the original's eight smoke puffs on the table top (sent from the server,
    which holds the alignment). Fixed: faction recipes reported vanilla
    `CRAFTING_*` book categories, so once unlocked they showed in the
    inventory and vanilla table recipe books where they cannot be crafted;
    they now use a registered `lotr:faction_crafting` category no tab shows
    (the original had no recipe book). They still unlock, which
    `limitedCrafting` needs. Menu, shift-click, 8-block reach mirror vanilla
    `CraftingMenu`; the faction screen has no recipe book, as in 1.7.10.
    The pouch recipe at every table came with the pouches (after D14b). Open: unlock
    toasts still fire for faction recipes (`showNotification`); duplicate
    helpers `LOTRAlignmentMessages` vs `LOTRAlignmentValues` (Track C).
  - [x] **B6b Standard recipes** and **B6c Faction recipe lists** — done
    together by the new `tools/parity_recipes.py` → `docs/parity/recipes.csv`
    (+ `recipes_port_only.csv`). It parses every recipe statement in
    `LOTRRecipes.java` (loops expanded, `continue` skips honoured, `addRecipeTo`
    groups fanned out, banner types and noted metas resolved) and matches on
    (table, result), then on count, ingredients (LOTRMod ids + ore-dictionary
    names → port tags) and pattern shape. Result: 2,084 present and matching;
    0 missing; 6 blocked on unported results (Carved Black Gondor Brick ×2,
    Branding Iron ×3, LOTR diamond horse armour); 60 excluded by the vanilla
    recipe rule / vanilla duplicates. The 34 "manual" rows are B6d's special
    classes and helpers, plus charcoal (vanilla `logs_that_burn` holds all 39
    LOTR logs, 0.15 XP as the original), fallen leaves (not ported) and
    poisoned arrows/bolts (checked: all nine orc + Near Harad tables, same
    shape). Smelting XP checked against `createSmeltingRecipes`. Fixed: three
    ore-dictionary recipes for vanilla results were never transcribed —
    arrows from `#lotr:arrow_tips` (flint or any horn) + `#lotr:sticks` +
    `#lotr:feathers`, and mossy cobblestone / mossy stone bricks from willow
    or Mirkwood vines (LOTR vines only, as the saddle recipes do). Stale
    "NOT here" header in `LOTRTranscribedRecipes` rewritten. Re-run datagen.
    **Open, for the user:**
    (1) DONE (user: follow the old mod). Ported Carved Black Gondor Brick
    (`brick4/6` → `carved_black_gondor_brick`, 1.5 / 6, texture copied from
    `brick4_blackGondorCarved.png`); the Gondorian and Dol Amroth tables now
    make it from Númenórean brick, and `carved_black_umbar_brick` is Umbar's
    only, as in the original. Ledger override updated.
    (2) DONE (user: a separate item). `lotr:diamond_horse_armor`
    (`horseArmorDiamond`): 14 protection (the original's chest + legs of
    diamond, 8 + 6, above vanilla's 11), repaired with diamonds, Combat tab
    before the Gondor barding as registered; the recipe now makes it. ART: the
    original borrowed 1.7.10 vanilla's diamond barding art through
    `setTemplateItem`, and no copy of that art is in the repo or on this
    machine, so `models/item/diamond_horse_armor.json` and
    `equipment/diamond_horse.json` point at vanilla's current files until the
    old PNGs are supplied.
    (3) The original's copper-core compass and clock (iron/gold around
    copper) are excluded — copper is vanilla now, so they are vanilla-only
    recreations; say if they should count as LOTR additions.
    (4) [Retracted] Cracked-brick smelting is NOT a port addition: the
    original's `LOTRMillstoneRecipes.addCrackedBricks` registers every
    millstone cracking as a furnace recipe too (0.1 XP). Kept.
    (5) Clean-up (Track C): 37 recipes exist twice with identical content,
    once from datagen and once hand-written (mostly smelting — the cracked
    bricks, ores, dried reeds — plus `mud_slab` and the three shish kebabs);
    the hand-written `scorched_stone_from_blue_rock` (all six rocks) also
    overlaps the six generated per-rock ones. The recipe book lists each twice.
  - [x] **B6d Special recipe classes.** Pipe dye (`LOTRSmokingPipeDyeRecipe`)
    — fixed: it copied the whole pipe; the original builds a fresh pipe that
    keeps only its wear. Poison drinks — matched. Poison weapons — present as
    faction transmutes (B6b). Treasure piles — every combination the two item
    forms (1-layer carpet, 8-layer block) can express is present (8 carpets →
    block, block alone → 4 ingots, 2×2 ingots → 8 carpets); the intermediate
    heights are the documented item-metadata divergence. Vessels — all 13
    drinks × 12 vessels, bases keep their vessel. Ent jar — B5. Armour dyes —
    only ever covered cloth armour, i.e. vanilla leather; modern vanilla's.
    Fixed, dyes: none of the eight LOTR dyeables could be dyed (26.2 dyeing
    needs a `crafting_dye` recipe per item; `#minecraft:dyeable` alone does
    nothing). Added: leather hat and party hat at any table
    (`misc/*_dyed.json`); Harad turban/robe/leggings/shoes at the Near Harad,
    Umbar and Gulf tables and the kaftan pieces at Rhûn (new
    `LOTRFactionDyeRecipe`, `lotr:faction_crafting_dye`, wrapping vanilla
    `DyeRecipe` as the original's `LOTRRecipeHaradRobesDye(material)` was
    faction-locked). Dye ingredient `#c:dyes` so LOTR dyes work, as
    `LOTRItemDye.isItemDye` allowed. Removed the default white `DYED_COLOR`
    on all eight items: vanilla's blend includes an existing colour, so the
    first dye would have come out pastel (the original skipped undyed items);
    the equipment layers already render undyed as white via
    `color_when_undyed`. Added the eight to `#minecraft:cauldron_can_remove_dye`
    (the original's cauldron washing in `LOTREventHandler`).
    Blocked: feather dye and hat-feather recipes (`featherDyed` not ported;
    a feathered hat also could not be re-dyed); turban gold ornament (no
    ornament state on the port's turban); banner protection copy/clear
    (`LOTRRecipesBanners`, needs banner protection — D). Pouch recipes came
    with the pouches (after D14b). Open for B7/B10: the original's cauldron also washed pipe smoke
    colour and turned poisoned weapons back into plain ones; dyed-robe item
    icons are not tinted (B9).
- [x] **B7 Weapons & tools** (`LOTRToolMaterials` 1457 lines, axes, spears,
  daggers, poisoned variants, hammers/knockback, reach, throwing axes, tridents,
  balrog whip, sauron mace, gandalf staff). *Result:* Split:
  - [x] **B7a Tool materials** vs `LOTRMaterial`. All 55 materials with a tool
    half match on uses, speed, damage, enchantability and harvest level
    (renamed: ROHAN→ROHIRRIC, UMBAR→UMBARIC, HIGH_ELVEN→LINDON,
    NEAR_HARAD→COAST_SOUTHRON, MOREDAIN*→MORWAITH*, MALLORN_MACE→
    CHARRED_MALLORN, TAUREDAIN→TAURETHRIM, DORWINION_ELF→DORWINION_ELVEN);
    the nine unmatched (Dorwinion, Dunlending, Galvorn, Harnedor, Lamedon,
    Pinnath Gelin, Ranger Ithilien, Rhûn gold, Rohan marshal) are armour-only.
    Fixed: `setCraftingItems(tool, armour)` gave tools the first item only,
    but six port tags were shared by tool and armour material and held both —
    mithril tools took mithril mail, Ranger/Corsair/half-troll/Morwaith/
    Taurethrim tools their armour item. Split into `repairs_*_tools` (tool
    item) and new `repairs_*_armor` (armour item); Ranger's tool material now
    uses a new `repairs_ranger_tools` (iron). `setManFlesh` is only read by
    `LOTREntityMan`'s drops — D.
  - [x] **B7b Weapon registration.** All 200 original melee weapons
    (`LOTRItemSword` and subclasses) checked by script against class,
    material and damage: all match (damage args give the original's
    `lotrWeaponDamage` as the 26.2 total, the file's stated convention).
    Tools (axe/pickaxe/shovel/hoe) follow the same convention consistently.
    Not ported: poisoned Dorwinion elven and Gundabad Uruk daggers.
  - [x] **B7c Class speed/reach/knockback** vs `LOTRWeaponStats` (factors over
    the sword's vanilla 1.6/s and 3 blocks, as the port's polearms already
    did). Fixed: battleaxe 1.0 → 1.2 (all 20). User decision: dagger keeps 2.0/s
    and 2.5 blocks, hammer 0.85/s (port's own figures, not the factors). Rewrote the comments that claimed 1.7.10 had no
    melee speed or knockback (it had `LOTRWeaponStats`). Polearm, long
    polearm, pike, lance and knockback all matched.
    **User decision: keep both as they are.** The spear uses 26.2's vanilla spear component
    (charge/lunge, stab period 0.95 s → 1.05/s) rather than the original's
    1.333/s and 4.5-block reach; the trident is vanilla's throwable trident
    (Loyalty/Riptide/Channeling, 1.1/s, 3-block reach) where the original's
    was a polearm (1.067/s, 4.5 reach) that could not be thrown and fished
    instead (`LOTRFishing`).
  - [x] **B7d Special weapons.** Balrog whip — the lash (16-block sweep, 1
    damage + 5 s fire to all it clips, fire trail from 4 blocks out that stops
    at the first gap), 7 damage, 1000 uses, Flame of Udûn repair, 4.5 reach:
    matched. Fixed: it was enchantable at Utumno's 12 (`sword()`); the
    original's `getItemEnchantability` was 0, now no enchantable component.
    Sauron's mace (8 damage, 1500 uses, 40-tick wind-up, 12×8 slam, 2
    durability) and both Gandalf staves (grey 4 / 1000, white 8 / 1500 and
    the fireball at 1.5 / 1.0) — matched. Command sword — 1 damage,
    unenchantable, undamageable; the command itself needs hired NPCs (D).
    Orc skull staff — repaired with heads only, as `getIsRepairable`.
    Chisels — matched (carvable = pickaxe/axe-mineable solid blocks for the
    rock/wood/iron materials). Mattocks — pickaxe + axe tag; plants and vines
    are instabreak or already axe-mineable. Poisoned daggers — poison
    `(1 + 2·difficulty) + rand` seconds, matched. Blocked on D: elven-blade
    glow near orcs (`setIsElvenBlade`), NPC-faction exemption on Sauron's
    mace. Blocked on B11: fire modifier / projectile modifiers on thrown
    axes, the whip's `checkIncompatibleModifiers` (fire, chill).
    Deliberate port choices, documented in code, left as they are: throwing
    axe velocity 2.0 (original 3.0, damage scaled to match), trident-throw
    sound (original `random.bow`), faster tumble. 1.7.10 sword blocking is
    gone from modern vanilla.
- [x] **B8 Ranged** (bows, crossbows + bolts, blowgun + darts, sling, pebbles,
  fire pots, poisoned arrows, dispenser behaviours for all of these). *Result:*
  Bows — all 17 match on draw time, speed factor and material (launch
  `charge*2*1.5` = vanilla's `power*3`). User decision: bows (and
  the blowgun) draw like vanilla — the original's 65% MIN_BOW_DRAW_AMOUNT is
  not reproduced. Fixed: the Ranger bow's repair
  tag pointed at the (now leather-only) Ranger armour tag after B7a's split,
  now iron + string as `RANGER`'s tool half. Crossbows — bolts only, material
  speed factor, bolt base 4 (twice an arrow), 1200-tick ground life: matched;
  vanilla draw and sounds are the user's recorded choice. Poisoned arrows,
  bolts, darts — standard poison, matched. Blowgun — 5-tick draw, dart speed
  ×1 damage, reeds, unenchantable: matched. Sling (250, leather, slung pebble
  2 damage) and pebbles (1.0 speed, 0.04 gravity, water skipping): matched;
  the snowball throw sound in place of `random.bow` is a documented choice
  (the sling copies the pebble's). Fire pot (3 direct / 1 splash in 3, 2–4
  +2–4 s fire, detonates a Khamûl's fire jar): matched. Fixed: its smash
  sound was the decorated pot's; now the plate break sound
  (`soundTypePlate`), as the original. `hitBirdFirePot` achievement — D.
  Dispensers: bolts, pebbles, darts, poisoned arrows/bolts, fire pots and
  plates were there. Added: conker, mystery web and exploding termite
  (`LOTRThrownMiscItem` is now a ProjectileItem, 1.1 / 6.0 as
  BehaviorProjectileDispense), the five throwing axes (loosed pick-up-able,
  1.1 / 6.0), the six orc bombs (a lit bomb in front, normal fuse — the
  original's `fuse += damage*10` wrote vanilla TNT's unused field) and
  Khamûl's fire jar (placed in front without detonating, via a restored
  `explodeOnPlace` switch; otherwise dropped) — new
  `LOTRDispenserBehaviours`. Not applicable: spear (vanilla spear, the user's
  choice, has no thrown entity), spawn eggs (no entities yet).
  Also fixed (B7 scope, found here): the Morgul blade's wither — onLivingHurt
  gave anything hit by a MORGUL-material weapon 8 s of wither; new
  `LOTRMorgulBladeItem`. For B9: a full Morgul armour set wore down the
  attacker's weapon to 90% of its remaining durability per hit (same
  handler) — not ported.
- [x] **B9 Armour** (materials, equipment models in `assets/lotr/equipment`,
  `LOTRArmorRenderers`, horse/warg/elk/boar/rhino armour — mounts don't exist
  yet, record which are inert). *Result:* Materials — every armour material
  checked by script against `LOTRMaterial` (durability `round(uses*0.06)`,
  `round(base*protection*25)` per piece, enchantability): all match, variants
  included (winged/champion/berserker/warlord helmets, cloak, jackets,
  chieftain = MOREDAIN_LION_ARMOR); Ancient Harad, Barrow, Bladorthin and
  Moredain bronze had no armour. Pieces — all 235 original `LOTRItemArmor`
  pieces ported with the right material and slot. Horse armour — all 13 give
  chest + legs as `damageReduceAmount` did; warg (3), elk, boar (2) and rhino
  armour are inert items until those mounts exist (D). Equipment assets — all
  88 exist with every texture they name. Fixed: Wood-elven Scout armour also
  took elven steel (tool half merged in); now leather only. Fixed (user): bone
  armour is repaired as in the original — not at a vanilla anvil (BONE had no
  crafting item), only at the LOTR anvil with bones. Fixed, full-set effects
  (none were ported; new `LOTRArmourSets` + a `LivingEntity.tick` inject):
  full galvorn turns arrows, bolts and darts (a player's armour takes
  max(1, dmg/4) wear instead); full Morgul rots a melee attacker's weapon to
  90% of its remaining durability; full Wood-elven Scout +30% movement speed
  (operation 2), re-checked every 10 ticks. Special models: the original's 36
  `LOTRArmorModels` entries are now all covered. Added: Black Uruk helmet
  (`LOTRBlackUrukHelmetModel`), the Dol Amroth swan chestplate with its two
  twelve-feather wings animated off age and walk (`LOTRSwanChestplateModel`;
  the original drove them off the mount's stride when riding — no mounts
  yet), and the leather hat, party hat and Harad turban tinted by their dye
  (`LOTRDyedHeadModel`; the turban's gold ornament waits on an ornament state,
  the hat's feather on `featherDyed`). The Harad robe, leggings and shoes need
  no model of their own — `LOTRModelHaradRobes` was the standard armour biped
  (plus an NPC-only chest), which the dyeable equipment layer already draws.
  Plates worn on the head were already handled by `LOTRPlateHeadRenderer`
  (the plate geometry on the crown, following head yaw only); the held-food
  pile on it is not reproduced.
  Fixed: dyed-item icons were untinted — `minecraft:dye` tints on the eight
  dyeables (leather hat undyed 0x684A36, the rest white); the leather hat's
  equipment `color_when_undyed` was white, now the original's brown. These
  are visual and want an in-game check.
- [x] **B10 Food, drink & vessels** (`LOTRVessel`, mugs/goblets/horns, drink
  strength/alcohol tolerance/drunk camera, poison drinks, placeable foods,
  plates). *Result:* Food — all 58 foods (`LOTRItemFood`, berries, stews, seed
  foods, hanging fruit, kebab, man flesh) match on nutrition and saturation;
  maggoty bread and yam's 40% hunger, wildberries' 3–6 s poison, stews one to
  a stack returning the bowl, the kebab's one-in-a-hundred line, and the
  wolf-food tag (every `canWolfEat` food) all match. Drinks — all 46 full
  `LOTRItemMug`s checked by script (food/brewable/alcoholicity, drink stats,
  effects and durations, damage, cures): all match; `onEaten` (strength and
  food-strength tables, alcohol chance with tolerance ×0.99^n, nausea length
  and tolerance gain, appetite rule), the Morgul draught, Tauredain cure,
  Athelas brew and termite tequila specials, and the drunk camera match.
  Poisoned drinks (killing poison 15 s, 1 damage every `5 >> level` ticks,
  poisoner-only visibility, water bottles count) and the bottle of poison
  match. Vessels — the twelve, their empty items, placeability and blocks,
  and dipping an empty vessel in a water source: match (extraPrice → trade,
  D). Placeable foods — sizes, 2/0.1 (marchpane 3/0.3), six bites, drop only
  uneaten, needs a solid top: match; the vanilla cake replacement is dropped
  (vanilla rule). Thrown plates (1.5, 0.02, 1 damage, shatters glass 5×5×5):
  match (banner protection — D). Achievements (drinkSkull, getDrunk, …) — D.
  Fixed, smoking pipe: it started a draw with no pipeweed (the original only
  began one with pipeweed or in creative); there was no puff sound (added
  `lotr:item.puff`, `puff.ogg` copied); and the smoke was a particle
  stand-in — ported `LOTREntitySmokeRing` as `LOTRSmokeRingEntity` (0.1 speed,
  weightless, 300-tick life, out on impact or in water) with
  `LOTRSmokeRingRenderer`: a camera-facing puff from the mod's
  `particles.png` (copied) tinted by the dye and growing as it fades, or for
  magic smoke the untextured little ship (`LOTRSmokeShipModel`).
  Fixed, cauldron washing (the rest of LOTREventHandler's, new
  `LOTRCauldronWashing`, `Dispatcher.put` access-widened): a dyed pipe's
  smoke washes back to plain, and poisoned daggers and the moon chisel
  (LOTRRecipePoisonWeapon.poisonedToInput) wash back to the plain item, each
  using a level of water and keeping the stack's wear and enchantments.
- [x] **B11 Modifier system** (`LOTRModifiers`, `LOTRModifiableItem`,
  enchantment/projectile mixins, smith's scroll, anvil behaviour) vs
  `lotr/common/enchant`. *Result:* Split:
  - [x] **B11a Modifier table.** Every rollable `LOTREnchantment` (strong,
    weak, durable, melee speed/slow, reach/unreach, knockback, tool speed/slow,
    silk, looting, protect/weak, protect fire/fall/ranged, ranged
    strong/weak/knockback) matches on value, weight, skilful flag and item
    kinds (`LOTREnchantmentType` per class). Spider- and wightbane present.
    Missing, all weight 0 (never rolled): elf/orc/dwarf/warg/troll/wraith
    banes (need those entities — D); `protectMithril`, `fire`, `chill`,
    `headhunting`, which were only ever put on at the LOTR anvil (below).
  - [x] **B11b Effects and rolling.** `applyRandom` matches
    `applyRandomEnchantments` (0/1/2 draws at 35/55/10%, skilful 20/65/15%,
    `getSkilfulWeight`, tools' ÷3 weighting, incompatibility pruning,
    wightbane on the barrow blades — the only BARROW swords — and spiderbane
    on Sting). Every calc (damage, speed, reach, knockback, tool speed,
    looting, silk, bane, protection, fire/fall/ranged protection, max fire
    protection, durability negation, ranged damage/knockback) matches its
    `calc*` and is wired (attributes, or the enchantment-helper, projectile,
    player, block and living-entity mixins). Rolling on player inventories and
    mob equipment as `onEntityUpdate` did. Ancient items' wraithbane — D.
  - [x] **B11c LOTR anvil** (user: a replica anvil block with the custom
    screen, vanilla's anvil untouched). New `lotr:anvil` (`LOTRAnvilBlock`:
    vanilla's anvil block — falls, faces, vanilla model and sounds — never
    wears; recipe: a vanilla anvil converts to it and back, a port choice),
    `LOTRAnvilMenu` + `LOTRAnvilScreen` (the original's `gui/anvil.png`,
    copied) and `LOTRAnvilRenamePayload`; reforge and engrave go through
    `clickMenuButton`. Transcribed from `LOTRContainerAnvil`'s block path:
    material costs (not XP) with the item's `LOTRRepairCost`; repair by
    quarters; combining two of a kind (+12%); smith's scrolls and the four
    special items (Flame of Udûn → Infernal, which also burns the poison off a
    dagger; Chill of Daedelos → Chilling; Headhunter's Trophy →
    Headhunting; Book of True-silver → True) with the three-modifier limit
    that banes and specials bypass; value-modifier costs; vanilla
    enchantments combined on the enchantingVanilla path with 26.2's anvil
    costs and compatibility (the original shipped with vanilla enchanting off
    and stripped them); reforge (full repair, skilled re-roll keeping banes,
    2 s apart, the slot flash); engrave ownership (`LOTRItemOwnership`, three
    previous owners, the tooltip lines); renaming, coloured by a gem (durnor,
    topaz, amethyst, sapphire, ruby, amber, diamond, opal, emerald) or
    washed with flint; string items' costs ×3; the extra repair materials
    (string, iron, paper, planks for Morwaith wood, mallorn planks, a
    mallorn log for the charred mace, bones for bone armour — as the original:
    bone armour mends only here, never at a vanilla anvil).
    Waiting on D: the scrap trader's mischief and half prices, achievements.
    (The smith NPCs' trader anvil came with G1.)
  - [x] **B11d Special modifiers, earned banes, fixes.** Added to the table:
    True (`protectMithril`, mithril armour only, +4 protection vs melee from a
    weapon of base reach ≥1.3), Infernal, Chilling, Headhunting (not on the
    Balrog whip for the first two; Headhunting goes with another special but
    not with a bane), each modifier's `getValueModifier`, reforge
    persistence and anvil-limit bypass. Effects (`LOTRModifierSpecials`):
    melee Infernal sets targets burning 8 s (Fire Aspect II) with the
    INFERNAL flame spray; launchers and throwing axes hand their specials to
    the projectile (entity tags) and Infernal ones loose burning shots;
    Chilling gives Slowness II 5 s with a new `lotr:chill` particle
    (`LOTREntityChillFX`) — the FROST screen overlay is not ported;
    Headhunting makes a slain player drop their head. Earned banes
    (`onKillEntity`): 100–250 kills of spiders/undead with a weapon that can
    take it earns Spiderbane/Wightbane, announced to the server. Fixed:
    re-applying modifiers built on the previous application (a reforge or
    earned bane would have doubled the damage bonus and read "Keen Keen …");
    they now rebuild from the item's defaults. The smith's scroll tooltip
    now reads "Keen: +0.5 melee damage" as the original's.
- [x] **B12 Factions & alignment** (`common/fac`, attachment persistence and
  sync on login/respawn/dimension change, alignment bar, faction screen,
  `LOTRAlignmentCommand`, control zones). *Result:*
  - [x] **B12a Faction definitions.** `LOTRFaction` enum line, all 91 control
    zones (waypoint coordinates checked), ranks, relations defaults,
    `LOTRControlZone`, `LOTRMapRegion`: match apart from API renames.
    `isAprilFools` date check implemented. Fixed in `LOTRAlignmentValues`:
    the pledge penalty used a made-up key (`pledgeBroken`) and forced the
    sign. It now takes the value as passed, with key `breakPledge`. Added
    `createMiniquestBonus`, `notifyMiniQuestsNeeded`, `formatConqForDisplay`,
    `parseDisplayedAlign`, and the 12 missing `lotr.alignment.*` and
    `chat.lotr.requireMiniQuest` lang keys. Deferred to Track D: dimension
    check (`isFactionDimension` returns true), NPC-influence control-zone
    check, rank achievements and titles (flags only), and the `Bonuses` NPC
    kill values. Relation overrides are not yet saved or synced (B12b).
  - [x] **B12b Alignment data, persistence, sync.** Checked against
    `LOTRPlayerData`'s alignment and pledge code. Fixes:
    - `setAlignment` now uses the original's `isPlayableAlignmentFaction`
      check, and auto-breaks a pledge the new alignment no longer allows.
    - The alignment attachment syncs to all tracking players, as
      `sendAlignmentToAllPlayersInWorld` did (it was target-only).
    - Pledging was client-only: the faction screen set the pledge locally
      and the server never saw it. Added `LOTRPledgeSetPayload`
      (`LOTRPacketPledgeSet`: pledge only if `canPledgeTo` and
      `canMakeNewPledge`; null unpledges).
    - Ported the pledge lifecycle into a new persistent `LOTRPledgeCooldowns`
      attachment, saved under the original's keys:
      - `revokePledgeFaction`: 30–180 min break cooldown, alignment drops two
        ranks or to half the pledge level, unpledge sound, chat message.
      - `setPledgeBreakCooldown`, with `LOTRBrokenPledgePayload` sent on the
        original's schedule and a client store.
      - `onPledgeKill`: a day's kill cooldown.
      - `handlePledgeCooldowns` and `runAlignmentDraining` (every 1000 ticks,
        −5 per mortal-enemy pair). Drain is always on; the original's config
        defaulted on.
    - Pledge sound on pledging; `event/pledge` and `event/unpledge` oggs copied
      over, plus 5 lang keys.
    - The pledge button now also respects the break cooldown and refreshes
      every tick.
    Deferred:
    - B12c: the drain HUD notice (`LOTRPacketAlignDrain`), the alignment
      bonus popup (`sendAlignmentBonusPacket`, and with it the position
      arguments to `addAlignment`), relation-override save/load and sync
      (nothing can set an override until `/factionrelations` exists), and
      the fem-rank option.
    - Track D: conquest bonuses and `forcedBonusFactions`, alignment
      achievements, `onPledgeKill` callers (NPC kills).
  - [x] **B12c** Alignment command, `/facRelations`, alignment bar,
    bonus popup, drain notice, faction screen unpledge.
    - [x] **Commands.** `/alignment` rewritten to the original:
      `<set|add> <faction|all> <amount> [player]`, op level 2, set bounded
      ±10000, add refused if any faction would pass the bounds, lang messages
      broadcast to ops. Removed the port-only `get` and `list` subcommands.
      Added `/facRelations set|reset` and `/alignmentZones enable|disable`,
      plus 11 `commands.lotr.*` lang keys (`%d` became `%s`, since modern
      translation has no `%d`).
    - [x] **World state.** New `LOTRLevelData` SavedData (`lotr:level_data`)
      saves `AlignmentZones` and the relation `Overrides` (the original's
      `faction_relations.dat` keys). Clients get both on join and on every
      change (`LOTRAlignmentZonesPayload`, `LOTRFactionRelationsPayload`).
      `controlZonesEnabled` now reads the flag instead of returning true.
      `LOTRClientPledgeState` renamed to `LOTRClientFactionState` and now
      holds all three client-side copies.
    - [x] **Unpledge.** The faction screen's pledge button reads "Break
      Pledge" on the pledged faction. A first press shows the original's
      `unpledgeDesc1/2` warning; a second sends `LOTRPledgeSetPayload(null)`.
      Lang corrected to the original: "Pledge Service", "Pledged!".
    - **Deferred (user: the HUD comes in a later release, after entities and
      structures):** the HUD alignment bar and `LOTRAlignmentTicker`, the
      drain notice, the floating gain/loss popup (`LOTREntityAlignmentBonus`),
      and the rest of `LOTRGuiFactions`.
  - [x] **B12d Faction data, bounties.** Nothing portable yet, so deferred
    whole to Track D. Every writer of `LOTRFactionData` (NPC kills, enemy
    kills, trades, hires, mini-quests, conquest, conquest horn) and of
    `LOTRFactionBounties` (`recordNewKill` on an NPC death) needs NPCs, and
    the readers are the bounty mini-quests and the faction GUI. Port both
    with the NPC death handler. Save keys to keep: per faction `NPCKill`,
    `EnemyKill`, `Trades`, `Hired`, `MiniQuests`, `Conquest`, `ConquestHorn`;
    bounties per faction, per player UUID, with kill records.
- [x] **B13 Entities ported so far** (projectiles, boss trophy, stone troll,
  exploding termite, mystery web, plate entity) + their renderers. *Result:*
  - [x] **B13a Stone troll, boss trophy, plate.** Stone troll: the pickaxe
    test listed the six vanilla pickaxes, but the original took any
    `ItemPickaxe`, so LOTR pickaxes chipped cobblestone instead of prising
    the statue out; it now uses `#minecraft:pickaxes`. Both it and the
    trophy lacked `func_145771_j` (pushed out of blocks), now
    `moveTowardsClosestSpace`. The trophy's default facing was north; the
    original defaults to 0 (south). Everything else matched: health, damage
    rules, drops, particles, sounds, physics, despawn, save keys, and the
    plate's glass-shattering, spin and water skipping. Still unported:
    banner protection and the statue achievement (Track D).
  - [x] **B13b Orc bomb, termite, mystery web, conker, fireball.**
    - **Mystery web** did something the original never did: it placed a
      cobweb. The original's `onImpact` returns on hitting the thrower. One
      time in four it tries a small Mirkwood spider (Track D). Otherwise it
      pops out one pick of `MIRKWOOD_LOOT`, or one time in 500 a stack of
      64 melon slices, with a 10-tick pickup delay, plus the pop sound.
      Ported, with a new `LOTRChestContents` holding the pool (all 40
      entries, `mithrilBook` = `BOOK_OF_TRUE_SILVER`) and `fillInventory`'s
      single pick:
      - Pouch roll: its smith's-scroll branch via the new
        `LOTRModifiers.randomTemplate` (`getRandomCommonTemplate`); the
        pouch branch itself came with the pouches (after D14b).
      - Damage up to three quarters, stack cap, and random modifiers,
        skilful 1 in 5.
      - Lore books are not ported.
    - **Gandalf's fireball:** the explosion effect was 40 soul-fire flames.
      The original's is a single firework-overlay flash tinted (0.33, 1, 1),
      now vanilla's `FLASH` with that colour. Damage (10 direct, 10 − 0.5 ×
      distance within 6), High-Elf vulnerability, 200-tick life and sound
      all matched.
    - **Orc bomb** matched: fuse 40 + 20 × strength, blast (strength + 1) × 4,
      fire, its own physics, fuse-from-explosion. Every non-NPC source set
      `droppedByPlayer`, so all port bombs break terrain, as they should.
    - **Exploding termite** (strength-2 explosion) and **conker** (1 damage,
      drops the chestnut, which is the port's `conker`) matched. The smoke
      ring was ported and checked in B9.
  - [x] **B13c Bolt, dart, poisoned arrow, pebble, fire pot, throwing axe,
    trident.** Entity classes diffed against the originals and
    `LOTREntityProjectileBase`. One fix: the **dart** lacked
    `getKnockbackFactor` 0.5; the motion change its hit causes is now
    halved. The blowgun has no vanilla counterpart, so this is the mod's own
    mechanic. Everything else matched, or follows a recorded decision:
    - Bolt: 2 × 2 damage factor, poison; draw and sounds vanilla (user).
    - Poisoned arrow: standard poison.
    - Pebble: 1 thrown / 2 slung, 0.04 gravity, water skip, drops itself.
    - Fire pot: 3 direct / 1 splash in 3, 2–4 + 2–4 s fire, fire-jar
      detonation, plate sound, shards and flames.
    - Throwing axe: spin period 5, vanilla gravity, 2.0 speed (user); 6000 /
      1200 ground ticks, pickup wear, knockback modifiers.
    - Trident: vanilla's.
    Track D: the fire pot's bird achievement.
  - [x] **Tracker sweep (with B13).** Every deferral from B3 onwards, and every
    "NOT ported" code comment, is now on the Deferred-port tracker. The sweep
    found:
    - **Anvil name colour:** Edhelvir (dark aqua) and Gulduril (dark green)
      were missing from `LOTRAnvilMenu.nameColour`; both extend
      `LOTRItemWithAnvilNameColor`. Added (a B11 gap).
    - **Ancient items** (`LOTRItemAncientItem`) were plain items waiting on
      chest pools. Ported as `LOTRAncientItem` with the six `ANCIENT_*` pools
      in `LOTRChestContents` (orc/Mordor 100, the four elven 25 each, Gondor,
      Arnor and Dwarven 50 each). Wraithbane roll and achievement are
      tracked.
    - **Stale comments** removed or rewritten, their gaps now closed:
      `LOTRSmithsScrollItem`, `LOTRThrowingAxeItem`, `LOTRModifiers`,
      `LOTRBalrogWhipItem`, the Edhelvir and Gulduril item classes, and
      `LOTRItems` (special items, gem colours, whip repair, smoking pipe,
      ancient items).
  - [x] **B13d Renderers.** Each checked against its `LOTRRender*`.
    - **Gandalf's fireball** was a 2× thrown item sprite. The original is a
      camera-facing, full-bright 1×1 sprite cycling through cells 24–27 of
      `particles.png`, a frame every 5 ticks. Now `LOTRGandalfFireballRenderer`.
    - **Crossbow bolt:** the poisoned bolt read
      `crossbow_bolt_poisoned.png`, which is not in the old mod; it is a
      generated crop of the original sheet's lower row. Now both bolts read
      the original `crossbow_bolt.png`, the poisoned one through a copy of
      `ArrowModel` with texture offsets 10 px down (`yOffset * 10`). The
      generated PNG was deleted (user).
    - **Gandalf's fireball item removed** (user): `gandalf_fireball` had no
      original counterpart and existed only to give the projectile a sprite.
      The entity is now a plain `ThrowableProjectile` (caster, eye height
      −0.1). The item, its model, item definition, lang key and its generated,
      animated texture are gone.
    - **Stone troll and boss trophy** had shadows (0.8 / 0.5). The originals
      left `Render.shadowSize` at 0. Removed.
    - **Matched:**
      - Orc bomb: vanilla `TntRenderer`, the same swell and flash formula,
        drawn from the bomb's block state.
      - Plate, poisoned arrow (vanilla arrow, own texture), smoke ring.
      - The `RenderSnowball` ones: pebble, web, termite, conker, fire pot.
      - Trophy geometry.
    - **Reported, not changed** (hand-tuned earlier; the user decides):
      - Throwing axe: the original stands a stuck axe upright (−90° roll,
        +0.75) and draws a flying one 0.5 higher; the port lays a stuck axe
        along its flight line.
      - Dart: now 0.6 blocks as the original (user), `SCALE` 1.2 on the GROUND
        model.
- [x] **B14 Networking & client/server split.** All payloads validate input
  server-side (sign edit, beacon edit, horn mode, brewing button); no client
  classes referenced from `src/main`. *Result:* No `net.minecraft.client` or
  Fabric client API in `src/main`; clientbound receivers live in the client
  source set (`LOTRClientFactionState`, the sign editor). Each serverbound
  handler compared with its original packet:
  - **Beacon edit** checked distance only. The original accepts an edit only
    from a player on the beacon's `editingPlayers` list, added when they
    open the dialog (`openGui 50` → `addEditingPlayer`) and released by the
    edit. Now: `LOTRBeaconBlock.useWithoutItem` registers the player
    server-side (`useItemOn` falls through with `TRY_WITH_EMPTY_HAND`; the
    client's `UseBlockCallback` still sends the use packet), and the handler
    requires and releases it. The list is not saved and alive-checked, as
    the original.
  - **Anvil rename:** the original handler ignored names over 30 characters
    (the box takes 40) and cleared on blank. Now the same.
  - **Horn:** the port set the mode on a horn in either hand, whatever its
    mode. Both original packets (`LOTRPacketHornSelect`,
    `LOTRPacketItemSquadron`) act on the main-hand item only, and the mode is
    only chosen for a plain horn (damage 0 = `Mode.SELECT`). Now so, and the
    selection screen opens for the main hand only.
  - **Matched:** sign edit (distance, carver, 15 allowed chars or "!?"),
    brewing button (open barrel menu), pledge set (B12b).
- [x] **B15 Creative tabs, lang, tags.** Every registered item in exactly the
  right tab in old order; no missing/duplicate lang keys; tag files match usage.
  *Result:*
  - **Removed the "LOTR (All, temporary)" tab** (user: debugging scaffolding):
    its key, registration, lang key and the header comment that called it
    scaffolding. Nothing depended on it.
  - **Membership, checked at runtime:** a throwaway datagen provider bound
    item components and built every LOTR tab (now removed, datagen output
    unchanged).
    - Every item is in exactly one tab, except 10 in none, all correct:
      crops, mechanised rail and Utumno portal pieces (`setCreativeTab(null)`
      in the original), and the bone block (vanilla duplicate).
    - **Right tab:** compared against each original item's tab (explicit
      `setCreativeTab` on its `LOTRMod` line, else its class or superclass).
      2,120 match. The rest are variant stacks, blocks whose separate item
      carries the tab (beds, cakes), gate factories, and placed-only blocks,
      each confirmed by hand.
    - Mud farmland is in Blocks although 1.7.10 farmland had no tab. That was
      inherited from vanilla, and modern vanilla lists farmland, so it stays.
  - **Lang:** no duplicate keys. Every item has a name (the troll statue by
    outfit, `.0`–`.2`, as the original). The 82 keys without an item are all
    item-less blocks (wall torches and banners, placed mugs, signs, fire) or
    shared tooltip keys.
  - **Tags:** every `lotr:` id in 183 tag files exists, and every code
    `TagKey` has a file except `lotr:is_fangorn` (biome, empty until D10). The
    11 cube/gate/door blocks with no blockstate file are modelled by the
    connected-border plugin, so that is correct.
  - **Parity ledger fix:** `redClayBall` was name-matched to the `red_clay`
    block; `tools/parity_overrides.csv` now maps it to `red_clay_ball`.
  - Found out of scope, logged in the findings backlog: 703 mechanical
    recipes still generate under the mod-id namespace, 49 possibly
    duplicating `lotr` ones [B15→B6].
- [x] **B16 NPCs and mobs** (user, after the GUI unit: "go through the npcs
  and mobs and find bugs, clean up the code and make necessary
  adjustments"). Every NPC and mob against its 1.7.10 class -- attributes,
  size, AI and its priorities, targeting, equipment, drops, speech, sounds,
  alignment, spawning hooks, interaction, saving -- and its renderer; stale
  and noisy comments cleaned as found. Sub-units:
  - [x] **B16a NPC core**: `LOTRNPCEntity`, `LOTRNPCRideableEntity`,
    `LOTRNPCMount`, the shared NPC pieces in `entity/npc/*.java`, and the
    entity-level helpers in `entity/*.java`. *Result:* Fixed:
    - **XP:** the 4–6 base now lives in `LOTRNPCEntity` (17 per-faction
      copies removed); wargs, huorns, skeletal and marsh wraiths, Gandalf,
      Gollum, Saruman and Nurn slaves had dropped none.
    - **Mob basics:** NPCs cannot be leashed (wargs and spiders still when
      tame), their living sound is every 200 ticks, and a name tag or
      dispensed armour no longer makes one persistent (`func_110163_bv`).
    - **Spawn rules** (`getCanSpawnHere` → `checkSpawnRules`): creatures of
      the dark need darkness (26.2's monster light test, modern-vanilla
      rule), and no NPC spawns where a banner protects the land against it
      or a respawner blocks its faction (`liftBannerRestrictions` added).
      Respawners and the trader respawn coin go through it; the coin also
      spawns its trader unmounted, as the original.
    - **Respawners** count their kinds' subclasses too (a Gondorian man's
      counts the soldiers), as `isAssignableFrom` did.
    - **Traders:** the respawn coin, the kidnap home and the
      `TraderShouldRespawn` default are for traders and hirers only, not
      mercenaries; one trader in 10,000 is called Noah; a dispensed spawn
      egg's NPC is kept for good too.
    - **Kills** (`LOTRNPCKillEvents`): kill credit (fire, falls) counts; a
      hired unit's kill earns its player the bonus if within 64 blocks;
      killing a hired unit its player set on you costs nothing; your own
      hired units (and others while you still stand well) no longer turn on
      you; `addAlignment` takes forced bonus factions.
    - **Boss jump attack** removes blocks silently, each drop falling with
      a chance of resistance/100, as the original.
    - Chill particle is `lotr:chill`; Halloween pumpkins and Christmas hats
      on NPCs' heads (client only); "Tbh" on every line on April Fools';
      NPC spear-with-backup check works for the mod's spears.
    - Clean-up: stale `canReEquipHired(EquipmentSlot, …)` overloads and
      stale javadoc removed, fully qualified names and import blocks tidied,
      `isHalloween`/`isNewYearsDay` moved to `LOTRMod`.
    Matched: family info, item store, names and speech banks (byte-identical),
    foods, attributes, attack rules, scarecrows, target concealment, man
    flesh, bartenders and smiths. `hire/` and `trade/` were checked in G1–G2.
    Kept: siblings are told apart by `equals` (the original compared UUIDs
    with `==`). The April Fools speech bank and every NPC named Gandalf on
    the first of April were restored (user).
  - [x] **B16b AI goals** (`entity/ai`): all 45 against the original's 56
    (the rest: the horse goals, carried by the rider's goals through
    `LOTRNPCMount`; the MF mate, vanilla breeding; the rabbit's, dropped with
    it; the Balrog's and Sauron's, D15). *Result:* Fixed:
    - **Water:** an NPC that keeps out of water (`setAvoidsWater(true)`,
      water malus -1) now wades in when burning, as the original's panic
      goal let it.
    - **Tick rate:** 26.2 ticks a running goal only every other tick unless
      it asks otherwise; 14 goals with timers (the bandits' chase, Gollum's
      fishing and following, hired units following, lions' chase, marriage
      and mating, ...) ran at half speed. All now tick every tick, as 1.7.10.
    - **Targeting:** goals without sight checks (wargs, orcs and half-trolls
      after rabbits; hired units taking up their player's fights) no longer
      need the target in view; a tamed mount, or one a player rides, picks
      no targets.
    - **Farmhands** farm corn again (the corn stalk was a Crop seed).
    - The Hobbit Bounder's ruffian hunting waits only on the Shire (D10).
    Matched: the rest. Kept: goals look for something to start every 2
    ticks (26.2), where 1.7.10 looked every 3, so chance-per-check goals
    (eating, drinking, a lion's chase, orc skirmishes) start a third again
    as often.
  - [x] **B16c Animals** (`entity/animal`): all 33 against the original's
    37 (the rest: the rabbit and fish, vanilla duplicates; the ambient and
    animal spawn checks, D12). *Result:* Fixed:
    - **NPC mounts** are saddled again (`setBelongsToNPC` saddled them).
    - **Horse armour** fits only the horse: the pony and zebra could wear
      none (`func_110259_cr`), though `isValid` named them.
    - **Lion and lioness rugs** drop again (the drop was never ported).
    - **The mod's bones** count as bones everywhere the original's ore
      name "bone" did: the crow's thieving, the Troll totem and spider
      feeding (`lotr:bones`, where `c:bones` had only the vanilla bone),
      and wolves -- fed and tamed with them again (`LOTRInteractEvents`).
    - **Songbirds** steal every Crop seed (stem seeds, corn, grape seeds),
      not only crop-block seeds.
    - **Milking** a cow, aurochs or zebra into an empty mug or other vessel
      fills it with milk again (`LOTRInteractEvents`).
    - **The Shire pony** carries a chest again, as the camel does
      (`LOTRChestedHorseEntity`, user: "Yes"): the original's pony was a
      donkey on the server; not drawn, as the original's client horse drew
      none. rideShirePony is earned again.
    Matched: the rest.
  - [x] **B16d Men of the West**: hobbits, Bree, Rangers, Gondor (and fiefs),
    Rohan, Dale, Dorwinion, Dunland. *Result:* hobbits, Bree, Rangers and
    Gondor side by side; every class's attributes, speech banks, trade and
    hire thresholds, riding, shields, capes, AI parameters, spawn equipment,
    drops and overridden methods checked against the original by script.
    Matched, apart from a misplaced doc comment (the hobbit farmer). The
    biome pulls and natural spawn checks remain with the biomes (D10).
  - [x] **B16e Elves, dwarves, Ents and Huorns**. *Result:* the same checks;
    Matched. The Galadhrim trader's departing leaves never showed in the
    original either (it was dead before the check ran); the Dwarves' family
    interaction is in the NPC base; the Huorns' collisions and widened
    render range, the Mallorn Ent's weapon shield, spawn freeze and leaf
    healings sent to new watchers are all there. The pull of Fangorn and the
    Old Forest stays with the biomes (D10).
  - [x] **B16f Orcs, trolls, wargs, spiders, wraiths**: the orc base, Mordor,
    Isengard, Gundabad, Angmar, Dol Guldur, trolls and half-trolls.
    *Result:* the same checks; Matched. The trolls' fixed armour values are
    attributes, the warg's is its armour's body-slot modifier; its random
    colour, leash only when tamed and the saddle and armour sounds are
    there; the marsh wraith ignores water and webs; the steel ingots and
    warg rugs drop through `getOrcSteelDrop` and `LOTRWargType.rug`.
  - [x] **B16g South and East**: Harad (Near Harad, Umbar, Gulf, Nomads,
    Harnedor, corsairs), Far Harad, Rhûn. *Result:* the same checks;
    Matched (the corsairs' shaking coins out of their kills is
    `lootsExtraCoins` in the NPC base).
  - [x] **B16h Characters** (Gandalf, Gollum, Saruman, the boss NPCs...).
    *Result:* the same checks; Matched: Saruman's garbled name, the boss
    trophies, the Chieftain's armour levels. (The scrap trader's Utumno side:
    D15b.)
  - [x] **B16i Renderers and models** of all of the above. *Result:* every
    one of the 437 entity types has a renderer; the original's 132 renderer
    classes are all covered (merged into families: mounts, rugs, trolls,
    spiders...), but for the Utumno ones (the Balrog, Sauron, the tormented
    elf, the Utumno troll and ice spider: D15) and the vanilla duplicates
    (fish, rabbit). Every texture the original's renderers name is in the
    port, renamed; every scale, shadow and offset figure in them appears in
    the port's renderers. `LOTRSwingHandler` (the attack-cooldown swing
    animation) gives way to vanilla's attack speed, as the weapons do; the
    falling fire jar and coin pile are vanilla falling blocks. Tracked: the
    Dead Marshes' faces and the corrupted biomes' water effects (D10).
  - [x] **B16 names** (user, at 0.4.0: "In an audit, make sure the names
    match. If they don't rename them."). Renamed to the original's:
    - **Entity ids**, to the names the original registered them under
      (which sometimes differed from its class names): `arrow_poison`,
      `thrown_fire_pot`, `thrown_termite`, `boar`, `warg_rug`,
      `hobbit_shirriff` (the Bounder) and `hobbit_shirriff_chief` (the
      Shirriff), `dorwinion_merchant`, `dol_guldur_chieftain`,
      `near_harad_drinks_trader`/`_food_`/`_plants_`/`_minerals_trader` (the
      Southron brewer, butcher, florist and miner), `rohirrim`, `kine_araw`
      -- with their spawn eggs, lang keys, loot tables and tags.
    - **Entity classes**: `LOTRBarrelEntity`, `LOTRThrownTermiteEntity`,
      `LOTRArrowPoisonedEntity`, `LOTRRugBaseEntity`,
      `LOTRSpiderBaseEntity`.
    - **Textures**: `elk/elk/`, `kine_araw/`, `spider/spider_*.png`.
    - **Display names**: Troll Statue, Craban, Fire Pot, Gandalf Fireball.
    - **Items and blocks** (user: "Display names only" -- the port's modern
      ids stay): every display name back to the original's en_US.lang text,
      ~220 of them -- "X Wood Planks/Stairs/Slab/Beam", the fruit "X Wood"
      logs, the stone buttons' and pressure plates' bare "Button" and
      "Pressure Plate", "Mithril Ingot", "Red Clay" -- and the spawn eggs as
      the original named them, "Spawn <creature>".
    Port-only, no original name: the thrown trident, the command-sword
    marker, the alignment-bonus popup, `LOTRChestedHorseEntity`.
  - [x] **Spears' tags**: the 29 spears (vanilla's spear component, B7c)
    moved from `#minecraft:swords` and `enchantable/sweeping` to
    `#minecraft:spears`, so they enchant as vanilla's spears do (Lunge, no
    Sweeping Edge); the longspears stay polearms.

- [x] **B17 Structures and villages** (user: "go through all the buildings
  and double check that they are built with the correct blocks, correct
  loot tables, correct entity spawns, etc. and that they are not missing
  blocks"). Every structure the spawner can place, against its 1.7.10
  generator: 343 classes pair with an original, plus 14 village layouts and
  75 `.strscan` scans.
  *Result:* code audit done, then the user's pass in game, spawning each
  structure with its spawner, finished 2026-10-17. Started 2026-10-16: the in-game checklist is
  the artifact "B17 Structure Pass" (https://claude.ai/artifact/Ty4nuRkBz6qG7PgyfMScdJ),
  all 379 spawner entries with their `/give` commands; the user marks each right,
  problem (with a note) or skip, in its database collection `checks` (one document
  per structure id: `status`, `note`), which Claude reads back to fix the problems.

  **Tools** (removed in C6): `structure_diff.py` diffed each port class
  against its original with the references respelled the original's way;
  `structure_blocks.py` checked every (block, metadata) against
  `lotr/legacy_blocks.tsv`.

  **Checklist, per structure** (as applied):
  1. **Transcription:** `structure_diff.py --essential` clean, or every
     remaining hunk an API change.
  2. **Blocks and metadata:** `structure_blocks.py` clean; variants checked
     against the original classes' name arrays.
  3. **Missing blocks:** nothing resolves to air; nothing is broken before
     its support is placed; nothing burns out, falls or decays afterwards.
  4. **Chests:** pools entry for entry against the original's table.
  5. **Entities, banners, signs, plates, mugs, barrels:** the same calls
     with the same arguments (transcription), through helpers checked
     against the original's.

  **Sub-units:**
  - [x] **B17a Foundation.** *Result:*
    - **Results.**
      - Both tools written.
      - Every block a structure or scan names resolves: 514 blocks, no
        unknown field, no uncovered metadata.
      - The table's variant order was checked against the original
        classes' name arrays (402 rows; the 9 that differ in wording are
        the original's own renames, e.g. black Gondor brick → Númenórean).
      - All 75 scans are byte-identical to the original's.
      - The 77 ported chest pools match the original entry for entry.
    - **Fixed in `LOTRLegacyBlocks`** (the original's blocks as states):
      - **Doors:** 1.7.10 kept a door's facing and open state in the
        bottom half and its hinge in the top, so a lone top half (meta 8)
        read as facing east, and the shape pass turned the whole door
        east. The halves are now joined as they are placed (`joinHalves`).
      - **Double plants:** the top half takes the bottom's kind. The mod's
        double flowers and the orc torch (top = meta 1) had no top half at
        all, so both halves broke; every orc torch in every structure
        vanished.
      - **Skulls:** `minecraft:skull` flattens to a placeholder (its kind
        was its block entity's), so every structure skull placed air. It is
        now a skeleton's skull, on the floor at 1 and on a wall facing 2-5.
      - **Treasure piles:** metadata is their height less one; every pile
        was one layer high.
      - **Leaves:** 4 ("never decays") was dropped by the block-state
        fixers, so hedges and other structure leaves decayed.
    - **World floor** (found in the user's superflat test world, where the
      windmill and tavern lost their whole ground floor):
      - Every "fill down to the ground" loop stopped at y 0, 1.7.10's
        world floor (`getY(..) >= 0`, 323 places). It now stops at
        `world.getMinY()`, so structures below y 0 are complete.
      - The older-base structures' world-height bounds (`j >= 0`,
        `< 256`) became the world's own.
      - Village paths still look no lower than y 62, as the original's did
        (so a superflat village has none, in both).
    - **Fixed in `LOTRStructureBase2` and `LOTRStructureBase`:**
      - **Default facing:** a chest, furnace, oven or forge set at metadata
        0 faces away from a solid neighbour, south by default, as its
        `onBlockAdded` chose; it had been fixed north. In the older base
        this applies at any metadata, as the original never set it again
        there.
      - **Armour stands** faced backwards. `LOTRRenderArmorStand` drew
        metadata 0 facing north, i.e. yaw 180 + 90 × metadata.
      - **Placement flags:** with `notifyChanges` off, blocks are set with
        `UPDATE_KNOWN_SHAPE`, as 1.7.10's flag 2 told no neighbour. The
        same goes for grass-to-dirt, banners and village paths.
      - **Shape pass:** it now only joins and turns blocks. It no longer
        breaks one that modern rules say cannot stand, since 1.7.10 never
        looked again.
      - **Stairs** are set back straight (user: as the original had them).
      - **Scans** place through `setBlockAndMetadata`, as the original's
        did. Their second pass takes 1.7.10's see-through materials:
        carpets, snow, replaceable plants and liquids no longer go down
        before what they stand on.
    - **Fixed in `LOTRChestContents`:**
      - A roll larger than a stack is that many single items, each in its
        own slot (`ChestGenHooks.generateStacks`); it had been cut to one
        stack.
      - The ruined house's drinks come in any vessel.
    - **Fixed in the tables:** `legacy_items.tsv` gave the silver coin
      metadata 1/10/100 (its values) where the original's is 0/1/2, and
      lacked the branding iron.
    - **Permanent fire:** the hearth, the sulfur block, and the fire and
      burning Utumno bricks join the `infiniburn` tags (`isFireSource`).
      The Utumno bricks also kept fire beside them alive on every face,
      which is not reproduced.
    - **Matched:**
      - every `place*` helper, `spawnNPCAndSetHome`, item frames, banners
        and rugs;
      - the respawner's spawn loop;
      - `fillInventory` (pouches and lore books aside, deliberately).
  - [x] **B17b-m, every people** (Shire, Bree, Rangers and ruins, elves,
    dwarves and Dale, Rohan, Gondor and its fiefs, Mordor and the orcs,
    Dunland, Near Harad, Rhûn, Far Harad, and every village layout).
    *Result:*
    - `structure_diff.py --essential` leaves only API changes in all 343
      pairs: tree and biome hooks that wait on D10, entity creation,
      `isOpaque`, block tests, and the village layout's restructured path
      and slab code (equivalent).
    - Chest pools, NPC kinds and counts, respawner settings, banners,
      signs, plates, mugs, barrels and armour all go through the same
      calls with the same arguments.
    - Shire: the farm's animals use the Shire's creature weights. Hobbit
      couples' rings in the helmet slot stay hidden, as `RenderBiped` drew
      only blocks there.
  - [x] **Fixed after B17 (user report: the blue dwarf house's weapon rack
    faced the wrong way when built facing north):** structures turn their
    blocks with `BlockState.rotate`, and the mug, weapon rack and barrel --
    `BaseEntityBlock`s, whose `rotate` does nothing -- never turned, in
    every rotated structure. They (and the carved sign) now turn and mirror
    their FACING, as the original's rotateMeta turned them (one
    `rotateRight` a step, `Rotation.CLOCKWISE_90`). Every other block that
    faces somewhere has its own `rotate` or a vanilla parent's.
  - [x] **B17n Scans and oddments:** the 75 scans are identical, the Ticket
    Booth and the older-base structures pair and are clean. The Gondor
    smithy's four absolute-coordinate metadata calls are still left out,
    as D11 decided.

## Track C — Code clean-up (behaviour-neutral only)

Run these after the relevant B unit so a refactor never hides a bug fix.

- [x] **C1 Imports.** 179 files use fully qualified `net.blueskiez77...` names
  inline (e.g. `LOTRMod.onInitialize`). Replace with imports. Pure mechanical.
  *Result:* By script: every inline `net.blueskiez77...Class` outside string
  literals and `//` comments became an import, same-package references need
  none, and no simple name clashed. 17 files had any left (80 references).
  Also moved `LOTRMillstoneRecipes.createRecipes()` after `LOTRItems.init()`,
  the B1 note (it worked either way, as the item fields are static). Compiles.
- [x] **C2 Split the giant registries.** `LOTRBlocks` (3218 lines), `LOTRItems`
  (2837), `LOTRCreativeTabs` (1314), `LOTRToolMaterials` (1457) → split by theme
  (e.g. `LOTRBuildingBlocks`, `LOTRWoodBlocks`, `LOTRFactionItems`), keeping IDs
  and registration order identical. *Suggest-first — confirm the split scheme
  with the user before doing it.* *Result (user: by creative tab):*
  - **Items:** 812 fields assigned by the tab each item appears in.
    `LOTRCombatItems` (496), `LOTRFoodItems` (125), `LOTRMaterialItems` (68),
    `LOTRToolItems` (63), `LOTRMiscItems` (47), `LOTRStoryItems` (7).
    `LOTRItems` keeps the six early items registered first on purpose
    (mithril, pipeweed, kebab, troll statue, the two trophies), `register`,
    and the shared builders and constants (now package-private).
  - **Blocks:** 1,429 fields. `LOTRBuildingBlocks` (830),
    `LOTRDecorationBlocks` (343), `LOTRUtilityBlocks` (212), `LOTRFoodBlocks`
    (26), `LOTRMiscBlocks` (12), `LOTRCombatBlocks` (7). Item-less blocks go
    with the block before them, e.g. wall banners with banners. `LOTRBlocks`
    keeps the family lists, maps, sound types and builders. The four mid-file
    `static` blocks and `ALL_CARVED_SIGNS` moved with the blocks they read;
    the file-final pass (leaves↔saplings, `NOT_SMALL_FLOWERS`) now runs in
    `LOTRBlocks.init()` after the six classes load.
  - Each part is loaded by its parent's `init()`, in first-appearance order;
    comments travelled with their fields. All references across the code
    were rewritten (83 files).
  - **Checks:** compiles; no init cycle (every cross-class read in a field
    initialiser points at `LOTRBuildingBlocks`, which loads first, and
    `LOTRBlocks` reads no moved block at class-init); datagen output
    identical except the entry order inside `mineable/pickaxe.json`; every
    creative tab identical in contents and order (runtime audit, before and
    after).
  - Not split: `LOTRToolMaterials` (materials don't sort by tab) and
    `LOTRCreativeTabs` (it is the tab definitions).
- [x] **C3 Datagen coverage.** Move hand-written JSON (models, loot, tags,
  recipes) into the datagen providers where they already exist, or document why
  a file is hand-written. Delete generated duplicates. *Result:*
  - **Duplicates:** no path exists in both `src/main/resources` and
    `src/main/generated`, and every model is referenced.
  - **Moved into datagen, each verified equal to the file it replaced, then
    deleted (and removed from git):**
    - 660 flat items: 1,320 files, each item's definition plus its flat
      model. New `LOTRFlatItemModels` lists them as vanilla's
      ItemModelGenerators does (492 flat, 168 handheld).
    - All 18 hand-written loot tables, into `LOTRBlockLootProvider`:
      plates and fruit blocks (single item), seven cakes and pies (self
      only at `bites=0`), flax and pipe-weed (vanilla crop shape), lettuce,
      leek, turnip and yam (the potato shape without the poisonous potato).
      The only differences are `random_sequence`, which no generated table
      carries, and the order of AND-ed conditions.
  - **Documented as hand-written:** `docs/hand_written_resources.md`, with the
    reason for each remaining group (custom blockstates and models, pull and
    in-hand item models, equipment layer data, hand-picked tags, special
    recipe types, dynamic registries).
  - **Recipes moved (user):** 790 of the 952 ordinary hand-written recipes
    are now generated by new `LOTRMovedRecipes`, called from
    `LOTRTranscribedRecipes`. Each keeps its id and its recipe-book category:
    the helpers take a one-shot `in(RecipeCategory)`, since their derived
    category would have put all 478 equipment recipes under misc. All 790
    are identical to the JSON they replaced; that JSON is deleted and removed
    from git. They gain recipe-book unlock advancements like every other
    generated recipe. Parity unchanged: 2,089 present, 0 missing. Still
    hand-written: 126 drinks (result components), 36 with ingredient
    alternatives, and 55 special types.
  - **Fixed (user report):** the lettuce had no item definition at all, in
    either tree or in git history, so its inventory icon never rendered. It
    is now a generated flat item. It was the only registered item without
    one (the `*_crop` block items are tabless).
- [x] **C4 Dead code & orphans.** Unused classes/methods/assets from A3.
  *Result:* `parity_assets.py` rerun: 11 orphans.
  - **Deleted (and removed from git):**
    - `block/marzipan_chocolate.png`: a stray copy of the original's unused
      blocks texture; the chocolate marzipan is an item with its own.
    - The five vanilla door item textures (acacia, birch, dark oak, jungle,
      spruce), which have no LOTR item.
    - `textures/block/textures.txt`: a saved colour `ls` listing committed
      by accident.
  - **Kept, false positives:** `entity/troll/outfit_0..2`, built as
    `"outfit_" + i`.
  - **Kept, a render gap (reported):** `reeds_lower` and `dried_reeds_lower`.
    The original drew the lowest stalk segment, the one on solid ground,
    with them; the redesigned reeds (B3) only have `top`/`mid` states.
  - **Code:** every Java class is referenced, and no private or package
    method is uncalled. The one class nothing uses, `LOTRKeyBindings`, is
    entirely commented out (since the 26.2 upgrade commit). It is the only
    way to open the factions screen, so it is kept and tracked (D16).
- [x] **C5 Comment hygiene.** Keep "old class ↔ new class" mapping comments,
  remove stale ones.
- [x] **C6 Clean-up after B17** (user, 2026-10-17: "removing unneeded tools and
  outdated comments"). *Result:* `tools/` (the parity, audit and structure
  scripts with their override CSVs), `docs/parity/*.csv` and `.claude/tmp/`'s
  jar and tarball removed from disk and index; `.claude/tmp/` and
  `__pycache__/` git-ignored. Comments: references to the scripts dropped;
  "not ported" notes the code had since disproved rewritten (capes, shields,
  hired icons, wight darkening, elven blade glow, the Utumno sacrifice, Gollum
  spawning, fishing, rugs); unit tags and notes to the user removed;
  "this used to..." histories cut to what the code does now; eleven comments
  whose lines were lost in the datagen providers, `LOTRBlocks` and
  `LOTRBuildingBlocks` rewritten whole (the crop "no loot table" fragment was
  also false and is gone).

## Track D — Continue porting (baseline feature parity)

Ordered by dependency. Each bullet is one or more units; split as needed. *Result:*
  - **Stale "not ported" claims fixed, now true:**
    - Bow and crossbow: the ranged modifier family is ported (B11).
    - Fire pot: plays `BLOCK_PLATE_BREAK`; the sound claim is gone.
    - Coast Southron repair tag: the port has a bronze ingot.
    - Combat tab: the tools are left out because they sit in the tools
      tab, not because they are "not ported".
  - **Wrong names fixed:** `LOTREntityThrownTermite` (was
    `…ExplodingTermite`), `LOTRItemBanner` / `LOTREntityBanner` (was a
    nonexistent `LOTRBlockBanner`), and the three minecart mixins (was
    `LOTRMinecartMixin`, plus a doubled "powered").
  - The broken fragment heading `LOTRItems` is replaced by a class comment
    describing it after C2.
  - **Checked and left as correct:** the remaining "not ported" / "waits on
    NPCs" notes (all on the tracker), the NBT key names the original used
    (`LOTRRepairCost`, `LOTREnchantProgress`, `LOTRBarrelData`,
    `LOTRKebabData`, `LOTRCrossbowAmmo`…), and every "Track D" pointer. No
    TODO/FIXME remains.
- [x] **D1 Remaining items/blocks** from A1 `missing` rows, batched by faction
  (≈10–30 items per unit), with all their systems.
  - Remaining `missing` rows (31) after Tracks A–C: most need other systems
    and are listed under their D unit on the tracker:
    - portals and the Utumno entrance (D15: done);
    - spawner chests and bookshelf storage (D2);
    - rugs (D4);
    - branding iron, NPC respawner, spawn eggs (D9);
    - structure spawner (D11);
    - ~~coral reef (D10)~~ -- `LOTRCoralReefBlock` (`lotr:coral_reef`): rock with one
      of five corals drawn in the water above it, picked by position; coral
      drops with Fortune, itself with Silk Touch, 0-2 experience; scrapes
      what walks on it but sea creatures. Placed by the oceans' coral
      generator.
  - [x] **D1a Stalactites.** `LOTRBlockStalactite` → `LOTRStalactiteBlock`,
    six blocks: `stalactite`, `stalagmite`, `ice_*` and `obsidian_*`.
    - Taken from the model block: hardness, resistance, sound, tool and
      texture; friction left at 0.6, as the original did not copy it.
    - Needs a sturdy face above or below, both to be placed and to stay;
      broken with its drop when that goes.
    - Landing on a stalagmite deals `2 × fall + 1` *instead of* fall damage.
    - A stalactite under pickaxe-mineable rock drips (Material.rock).
    - Shape: `renderStalactite`'s 16 tapering layers, as two hand-written
      template models with datagen children, also the item.
    - Drops: stone and obsidian drop themselves, packed ice only to silk
      touch. All pickaxe; obsidian needs diamond.
    - Decorations tab; lang; parity overrides. Cave generation → D10.
  - [x] **D1b Fallen leaves.** `LOTRBlockFallenLeaves` → `LOTRFallenLeavesBlock`
    and `LOTRFallenLeavesItem`, one block per leaf: `fallen_<leaf>` for
    vanilla's six and all 38 LOTR leaves, 44 blocks.
    - Material.vine behaviour: hardness 0.2, grass sound, no collision, 2 px
      tall, replaceable, lit by lava, broken by pistons.
    - Sits on a sturdy top or a water source, never inside a liquid; placed
      on water like a lily pad; gone, without drops, when unsupported.
    - Named "Fallen %s" after its leaf; shears-only drop.
    - Recipe: 3 leaves in a row make 6, LOTR leaves only (the original loop
      skipped vanilla's). Decorations tab.
    - Look: `LOTRFallenLeavesModel` transcribes `renderFallenLeaves` (fancy),
      with the original position seed: 6–10 pieces, 2–6 px, random crop,
      angle and place, 0.7 shade, no AO. Supplied by
      `LOTRFallenLeavesPlugin` in place of a blockstate. Vanilla's six take
      their leaf's tint (foliage, or the birch and evergreen constants), and
      their items are tinted the way vanilla tints the leaf item.
    - The fast-graphics flat slab is not ported, as 26.2 has no such toggle
      for block models. Generation under trees → D10.
  - [x] **D1c Dyed feather and the hat's feather.** Everything that used
    `LOTRItemFeatherDyed`:
    - **The item:** `feather_dyed`, stack 1, no tab (the original set none).
      Vanilla's feather sprite tinted by `DYED_COLOR`, white undyed.
    - **Feather dye** (`LOTRRecipeFeatherDye`): vanilla `crafting_dye`, whose
      blend is the same and which transmutes onto the result. Target
      `#lotr:dyeable_feathers` (new tag: the "feather" ore name plus a dyed
      feather).
    - **Hat feather** (`LOTRRecipeLeatherHatFeather`): new
      `lotr:leather_hat_feather`. One featherless hat and one feather, plain
      or dyed, nothing else; the colour goes in new `HAT_FEATHER`.
    - **Hat dye** (`LOTRRecipeLeatherHatDye`): now `lotr:leather_hat_dye`, a
      `DyeRecipe` that refuses a feathered hat, as the original did.
    - **Hat item:** `LOTRLeatherHatItem`, with the "Dyed" / "Feathered"
      tooltip. Its inventory icon adds the original's `leatherHat_feather`
      overlay (copied) when feathered, tinted by new item tint source
      `lotr:hat_feather`.
    - **Worn:** the feather is drawn on the hat with `LOTRModelLeatherHat`'s
      transforms, as the dyed-feather item in its colour.
    - **Cauldron** (LOTREventHandler): a hat washes its dye and its feather's
      (back to white) if either is dyed; a dyed feather via
      `#cauldron_can_remove_dye`.
    - **Dale cracker:** its second hat entry is the white-feathered hat again.
    - The feathered hats of Shirriff chiefs and Bree captains come with those
      NPCs (D9).
  - [x] **D1d Marsh lights, Goran.**
    - **Marsh lights** (`LOTRBlockMarshLights` → `LOTRMarshLightsBlock`,
      `marsh_lights`): invisible, no collision, no outline, no drop, and no
      item (the original's had no icon). Needs water beneath, gone without
      it. Emits the corpse-lights two ticks in three, half a block down: a
      marsh flame one time in three, a marsh light otherwise.
    - **Two new particles,** `marsh_flame` and `marsh_light`
      (`LOTRMarshParticle`). Both are `EntityFlameFX` underneath: vanilla
      FlameParticle's shrink, self-light and movement, 40–59 ticks. The
      light uses sheet cell 49, vanilla's `lava` sprite, tinted pale grey
      and moving as spawned. Both are vanilla sprites, so no new art.
    - **Goran** (`LOTRBlockGoran` → `LOTRGoranBlock`, `goran` "Goran" and
      `goran_rock` "Cargoran", textures copied): the developers' joke block,
      no tab, instabreak, stone sound, a pickaxe to keep it. Used by a
      server operator, it fills every loaded air block within 32 with water.
  - **D1 status:** 18 `missing` rows remain, every one on the deferred-port
    tracker under the system it needs.
- [x] **D2 Missing tile entities**: bookshelf storage, flower pot, spawner
  chest, mob spawner, gulduril, corrupt mallorn, ithildin carved sign.
  - Excluded (user): bookshelf storage (`LOTRBlockBookshelfStorage`,
    `LOTRTileEntityBookshelf`, container and GUI) -- unless rebuilt on modern
    bookshelves -- and the flower pot (`LOTRBlockFlowerPot`,
    `LOTRTileEntityFlowerPot`).
  - Deferred: corrupt mallorn (spawns Ents in Fangorn: D9/D10), mob
    spawner and spawner chests (NPCs: D9/D12), the portals (D15: done). The armour
    stand is a vanilla duplicate.
  - **Gulduril glow: not ported (user).** `LOTRTileEntityGulduril` /
    `LOTRRenderGuldurilGlow` drew a drifting glow around gulduril blocks and
    bricks; the user replaced it with an animated texture instead. (It was
    briefly ported in D2a and then removed.)
- [x] **D3 Missing projectiles & dispenser behaviours**: spear, thrown rock,
  thrown termite, troll snowball, smoke ring (pipe), mallorn leaf bomb, marsh
  wraith ball, fishing. *Result:* nothing portable on its own.
  - **Already covered:** the spear is vanilla's (user decision); "thrown
    termite" is `LOTREntityThrownTermite`, ported as the exploding termite
    (B13); the smoke ring (B9); dispensers (B8).
  - **Tracked with their throwers (D9):** ~~mallorn leaf bomb (mallorn Ent)~~ — D9q.
    (The thrown rock and troll snowball came with the mountain and snow
    trolls, D9n-b; the marsh-wraith ball with the marsh wraith, D9p.)
  - **Tracked for the dimension (D10):** `LOTREntityFishHook`, which the
    event handler swapped in for vanilla's hook inside Middle-earth.
- [x] **D4 Decorative entities**: rugs (wargskin/bear/lion/giraffe), banners as
  entities + banner protection, barrel entity, falling treasure.
  - **Rugs → D8.** `LOTRModelBearRug`/`LionRug`/`WargskinRug`/`GiraffeRug`
    lay the animals' own models flat, and rugs only drop from those animals,
    so they come with the animal models there. The Decorations-tab note
    already says so.
  - [x] **D4a Floating barrel** (`LOTREntityBarrel` → `LOTRBarrelBoatEntity`).
    - The original was 1.7.10's EntityBoat with a barrel drawn in, so it is
      a 26.2 `Boat` now, keeping what is the mod's own:
      - one rider;
      - five-eighths of a boat's top speed (speedMultiplier 0.04–0.25
        against the boat's 0.07–0.40). 26.2's paddling is private, so while
        ridden the horizontal speed is scaled by 0.943 a tick, which in
        water caps it at that ratio;
      - it bumps only other barrels;
      - broken, it drops the barrel it was placed from, contents included.
    - The item's `use` sets it afloat on still water, square to the player
      (onItemRightClick).
    - `LOTRBarrelBoatRenderer`: the barrel item at 1.5×, half a block up,
      rocking when struck, no shadow.
    - Pick-block gives a plain barrel (26.2's boat `getPickResult` is final).
    - The two stale "not ported" comments are fixed.
  - [x] **D4c Banner protection** (user: banners stay blocks, as B5e made
    them; the banner screen comes with them). `common/banner/`:
    - `LOTRBannerProtection`: the permissions, the filters (any banner,
      faction, NPC, player, player with message, thrown), the 8/16/32 ranges
      of bronze, silver and gold, `isProtected` over the level's loaded
      banners, and the warning cooldown.
    - `LOTRBannerBlockEntity` carries all of `LOTREntityBanner`'s protection
      (saved as its `ProtectData`, carried by the item as `LOTRBannerData`
      custom data and copied by the loot tables); only a standing banner
      protects. Owner on placement (a creative player sneaking keeps the
      carried one), the owner's screen on right-click, explosions shrugged
      off while protecting, the self-protection rules for breaking it.
    - `LOTRBannerItem`: +1 alignment and no overlap with another banner's
      land to place a protecting one; the "Carries protection data" line.
    - `LOTRBannerEvents` (block break, use by permission, putting out fire,
      hanging and protectable entities, buckets), `LOTRPistonBaseBlockMixin`,
      `LOTRMobSpawnMixin`; Khamûl's fire, the balrog whip, the plate;
      `LOTRBannerProtectable` on the stone troll, boss trophies and rugs.
    - The packets (`LOTRBannerDataPayload`, `LOTRBannerEditPayload`,
      `LOTRBannerNamePayloads`) and `LOTRBannerScreen`; the F3 protection
      box and permitted silhouettes (`LOTRDebugRendererMixin`, a green
      gizmo where the original drew the banner model in green).
    - The copy/clear recipe (`LOTRBannerProtectionRecipe`), structures'
      standing and wall banners (with structure protection and ranges).
    - Fixed (user): the original reloaded whitelist entries by their place
      in the saved list, not their slot, shifting names up past any gap.
    - Not ported: the TNT/minecart filters, whose explosion check the
      original had switched off; the Thaumcraft golem hook.
  - [x] **D4b Falling treasure** (`LOTREntityFallingTreasure` →
    `LOTRFallingTreasureEntity`, a FallingBlockEntity subclass, `blockState`
    access-widened).
    - The pile already fell through vanilla's falling block, which on
      landing in a part-full pile dropped a single item, losing the other
      layers.
    - Now, as the original: it pours into the pile it lands in up to a full
      block, sets any left over on top, and drops the rest a coin item per
      layer. Moving pistons are waited out; it is dropped after 100 ticks
      out of the world, or 600 in any case. Vanilla's falling-block renderer
      draws it.
- [x] **D5 Player data foundation**: port `LOTRPlayerData`/`LOTRLevelData` as
  Fabric attachments + SavedData (alignment already partly there — unify),
  with sync packets. Prerequisite for everything below.
  *Result (user): per-system attachments, not one unified object.* Each
  system gets its own Fabric attachment (persistent, synced where the client
  needs it, copyOnDeath) when it is ported, keeping the original's NBT keys;
  nothing is ported ahead of its users. Already in place:
  - `alignment_data`: `AlignmentMap`, `PledgeFac`, `HideAlignment`;
  - `pledge_cooldowns`: `PledgeKillCD`, `PledgeBreakCD`,
    `PledgeBreakCDStart`, `BrokenPledgeFac`;
  - `LOTRAlcoholTolerance`: `Alcohol`;
  - `LOTRLevelData`: `AlignmentZones` and the faction-relation overrides.

  Where each remaining `LOTRPlayerData` field goes:
  - **D7 titles, shields, achievements:** `playerTitle`, `femRankOverride`,
    `shield`, `achievements`, `takenAlignmentRewards`.
  - **D9 NPCs / hired units:** `factionDataMap` (`LOTRFactionData`),
    `hiredDeathMessages`, `uuidToMount`/`uuidToMountTime`, `bountiesPlaced`.
  - **D10 dimension:** `deathPoint`/`deathDim`, `lastBiome`, ~~`teleportedME`~~ (D10k-a),
    `structuresBanned`, `hasPre35Alignments`, `chosenUnwantedAlignments`.
  - **D12 invasions/sieges:** `siegeActiveTime`, `conquestKills`.
  - **D13 map, waypoints, fast travel:** `viewingFaction`,
    `prevRegionFactions`, `hideOnMap`, `adminHideMap`, `showWaypoints`,
    `showCustomWaypoints`, `showHiddenSharedWaypoints`, `lastWaypoint`,
    `ftSinceTick`, `targetFTWaypoint`, `ticksUntilFT`, `unlockedFTRegions`,
    custom and shared waypoints with their use counts, `cwpShared*`,
    `nextCwpID`.
  - **D14 quests, fellowships:** `miniQuests`, `miniQuestsCompleted`,
    `completedMiniquestCount`, `completedBountyQuests`,
    `trackingMiniQuestID`, `questData`, `fellowshipIDs`, invites,
    `chatBoundFellowshipID`, `friendlyFire`.
  - **D16 GUIs:** `sentMessageTypes`.
  - **Bookkeeping, not ported:** `playerUUID`, `needsSave`, `pdTick`,
    `lastOnlineTime` (bookkeeping the attachment API does itself).
  - **`LOTRLevelData`:** portal positions (D15a: done); `gollumSpawned` (D9);
    waypoint cooldowns (D13); `conquestRate`, `difficulty` lock and the
    `clientside_thisServer_*` mirrors (D6 config).
- [x] **D6 Config** (`LOTRConfig`, client options). *Result:* `common/config/`:
  - `LOTRConfigFile` reads and writes `config/lotr.cfg` in Forge 1.7.10's own
    layout (categories and properties in name order, `B:"Name"=value`,
    comments with `[default: ...]`), so the original's file carries over;
    anything it does not ask for (the `dimension` category) is kept.
  - `LOTRConfig`: all 92 options, with the original's categories, names,
    defaults and comments (generated from its `load()`), the toggles and
    setters, and the side-aware accessors.
  - `LOTRConfigSync`: the login packet's config half (feast mode, fellowship
    creation and size, both enchanting systems, strict titles, waypoint
    floor) into the client's `clientside_thisServer_*` fields.
  - Wired into what is ported: orc skirmishes; unit levelling; LOTR
    enchanting (trades, chest and cracker loot, ancient items, player and mob
    rolls); hired-unit kills and banes; trader kidnap; alignment drain;
    immersive speech and its chat log; the elven blade glow; vanilla
    enchanting (enchanting table, vanilla anvil and LOTR anvil books);
    auto-removing vanilla enchantments; potion brewing; villager trading;
    hunger changes and feast mode (`LOTRFoodDataMixin`, `LOTRPlayerMixin`);
    fire spread (`LOTRFireBlockMixin`) and lightning grief
    (`LOTRLightningBoltMixin`).
  - Default kept from the original: vanilla enchanting OFF (the port's anvil
    had always taken the enabled path).
  - Every other option waits on its system, listed on the tracker.
- [x] **D7 Titles, capes, shields, achievements.** Titles and shields are
  done; there are no player capes in the original (`LOTRCapes` is the NPCs',
  done in D9). Achievements: the original's own system (user), D7c.
  - [x] **D7a Titles** (`common/title`): `LOTRTitle` (the original's starter and
    alignment titles, and the rank titles each
    `makeTitle` rank now creates, feminine forms too); `LOTRPlayerTitles`
    (`lotr:player_title`, the original's `PlayerTitle`/`PlayerTitleColor`,
    sent to its player; a title no longer earned is taken with
    `chat.lotr.loseTitle`); "[Title] " before the speaker's name in chat
    (`LOTRServerGamePacketListenerMixin`, with "Enable Titles");
    `LOTRTitlesScreen` (LOTRGuiTitles) from the LOTR menu; a feminine rank
    title makes ranks feminine (`useFeminineRanks`). The colours are the
    sixteen chat colours (26.2's `TextColor`), saved by their code number.
  - [x] **D7b Shields** (`common/shield`): `LOTRShields` (the alignment and achievable ones, with their
    textures); `LOTRPlayerShields` (`lotr:shield`, seen by every player);
    `LOTRShieldsScreen` (LOTRGuiShields, its figure a picture-in-picture,
    `LOTRShieldPreviewRenderer`); `LOTRShieldLayer` wears it on the back or
    the left arm (players and NPCs, `npcShield` on the 38 NPCs that bore
    one). As decided with the user, since 26.2's swords cannot block: a
    vanilla shield carried by a player who has chosen a LOTR shield is
    drawn as that shield (`lotr:shield_design`, `LOTRShieldDesignRenderer`,
    the vanilla shield's item model overridden) and blocks as vanilla's,
    and then none is worn on the back or arm.
  - Not ported (user): the exclusive titles and shields (and
    `ExclusiveGroup`, the player-details web lookup that granted them).
  - Waiting on the achievements: the achievement titles, and the
    achievement shields' terms (no one may wear them until then).
  - [x] **D7c Achievements** (`common/achievement`): `LOTRAchievement` (all
    492 of the original's, by category, with the rank achievements each
    `makeAchievement` rank creates, their titles and shields);
    `LOTRPlayerAchievements` (`lotr:achievements`, kept through death, synced;
    the popup, the server-wide announcement, the travel10-50 counts, and the
    per-tick checks: pouch, crafting tables, bolts, hundreds, full armour
    sets); `LOTRAchievementsScreen` from the LOTR menu and
    `LOTRAchievementToast`; `/lotrAchievement`; fellowships led, 1 + one per
    20 earned. Award sites: `LOTRAchievementEvents` (crafting tables and
    crafting, smelting, pickups, rare ores, remains, banana) with
    `LOTRResultSlotMixin`/`LOTRFurnaceResultSlotMixin`, and every other site
    in the class that triggers it. Ported with it: the Morgul shroom eaten
    from the hand (`LOTRMorgulShroomItem`) and the gold Ent-draught waking a
    hired Huorn from a sapling, both missing until now (user: kept, as the
    original's). New means, at the user's asking ("give them new
    triggers"), where the port keeps vanilla's rabbit, spears and trident:
    attackRabbit (hurting a rabbit among crops), useSpearFromFar (a kill
    with a spear's charge while riding; its description changed to match),
    hitByOrcSpear (an orc's spear blow on a mithril chestplate) and
    useDunlendingTrident (killing a fish with it, in hand or thrown).
    What cannot be earned yet is on the tracker.
- [x] **D8 Animals & mounts** (`entity/animal`): horses, wargs, elk, boars,
  rhinos, camels, etc. — makes mount armour functional. Split into batches
  (wargs are NPCs and belong to D9):
  - [x] **D8a Shared base + deer.** `LOTRAnimalMF` (mates only with the
    other sex), client `LOTRRandomSkins` (skin picked from the UUID, still
    hashed by the original path so each animal keeps its skin),
    `LOTREntityLootProvider` (dropFewItems becomes loot tables), and
    `lotr:deer` with its model, renderer, sounds and skins. Spawn eggs
    (`LOTRSpawnEggItem`, `LOTRSpawnItems`, the spawning tab) came with it.
  - [x] **D8b Grazers:** dik-dik, aurochs, kine of Araw, gemsbok, white
    oryx, flamingo, each with sounds, skins, loot table and spawn egg. New
    shared AI: `LOTRAttackOnCollideGoal` (the creature half of
    LOTREntityAIAttackOnCollide; the NPC half waits for D9) and
    `LOTRAvoidWithChanceGoal`. Babies drawn as the original drew them (the
    aurochs calf keeps a full-size head). The aurochs and kine are
    AbstractCows, so modern vanilla's cow tasks and milking stand in for
    1.7.10's EntityCow. The rabbit is dropped (user: vanilla duplicate).
  - [x] **D8c Predators:** lion and lioness (`LOTRLionBaseEntity`,
    `LOTRLionChaseGoal`, the "ticket lion" easter egg with
    `LOTRLionOldModel`), bear (three colours; Wojtek), and the lion and bear
    rugs (`LOTRRugEntity`, `LOTRRugItem`, `LOTRRugRenderer`; five rug items
    in the Decorations tab). The rug chance is in code (`LOTRRugDrops`)
    because 1 in (30 - 5 x looting) is not a linear loot-table chance. The
    original's age-driven task swapping (with its never-updated prevIsChild)
    is expressed as goals gated on age and anger.
  - [x] **D8d Horse base and mounts:** `LOTRHorseEntity` (extends vanilla
    `Horse`: coats, saddle, barding, taming, inventory) with the original's
    own breeding (own kind, own breeding item, the parent-range stat formula
    and per-mount clamps), spawn-stat adjustments, hostile mounts (elk, boar,
    rhino), the water lift, and the fork's sprint charge (kept by the user;
    silent, as its sounds never existed). Mounts: horse, Shire pony, elk,
    camel (chest, carpets), zebra (milkable), giraffe (and its rug), wild
    boar, rhino (the original's charge). **User: every LOTR equine uses
    1.7.10's horse model and coats** (`LOTRLegacyHorseModel`, 1.7.10's
    horse sheets copied from the 1.7.10 jar), because the LOTR barding and
    the zebra are painted for it. Elk, boar and rhino barding are now body
    armour for their mount (`registerMountArmor`), drawn by
    `LOTRMountRenderer` from `textures/entity/mount_armor/`. Mount speeds are
    read from position change: a player's mount moves on the client now.
  - [x] **D8e Hostile creatures:** jungle and desert scorpions (three sizes,
    poison sting, milked for a bottle of poison), crocodile (hunts in the
    dark, swims at its prey, snaps), exploding termite. Scorpions and termite
    are in `minecraft:arthropod` (`LOTREntityTypeTagProvider`) for 1.7.10's
    ARTHROPOD attribute.
  - [x] **D8f Ambient:** butterfly (four kinds; the Lórien one glows and
    trails a mallorn torch's light), midges (swarms that breed and follow
    players), swan (violent or timid by UUID, hisses, pecks), and the
    thieving birds -- songbird, crow, magpie, Far Harad bird, with gorcrow,
    crebain and seagull (`LOTRValuableItems`, `LOTRScarecrows`). The bird
    cage and butterfly jar tags now hold the LOTR creatures instead of the
    vanilla stand-ins. The fish is dropped (user: vanilla duplicate).
  - Natural spawning (`LOTRAnimalSpawnConditions`, `LOTRAmbientSpawnChecks`)
    waits for the biomes (D10) and spawning (D12). Until then the animals
    are summoned with `/summon`.
- [x] **D9 NPC core**: `LOTREntityNPC` base, AI goals (`entity/ai`), hiring,
  trading, speech banks, NPC renderers/models. Then factions one per unit
  (Hobbits → Bree → Rohan → Gondor → Elves → Dwarves → Orcs/Mordor → Harad →
  Rhûn …).
  Split (444 NPC classes, ~5,000 lines of AI). GUI work -- the trade, hire
  and hired-unit screens -- stays with D16 (user: GUI later), so hiring and
  trading land as data and logic first:
  - [x] **D9a NPC base:** `LOTREntityNPC` (attributes incl. the NPC attack
    and accuracy attributes, attack modes, `LOTRInventoryNPCItems`, drops
    and coin drops, drunkenness, eating, kill alignment and bonuses, target
    selection by faction, speech on right-click with the speech banks and
    `LOTRNames`, gender/family basics), the shared AI goals it needs, and
    the humanoid renderer (`LOTRRenderBiped`, `LOTRModelBiped`, held items,
    armour, combinatorial skins). Proven on the first faction: Hobbits.
    Done: `LOTRNPCEntity`, `LOTRManEntity` (man-flesh drop), `LOTRHobbitEntity`
    (egg, lang, skins); `LOTRFamilyInfo`, `LOTRInventoryNPCItems`,
    `LOTRNPCAttributes`, `LOTRSpeech`/`LOTRNames`/`LOTRDrunkenSpeech` with the
    text banks, `LOTRFoods` (HOBBIT, HOBBIT_DRINK), the HOBBIT_HOLE_STUDY and
    LARDER pools; goals for burning panic, hurt-by and faction targeting,
    eat/drink/smoke, marry/mate/follow parent and spouse, avoid evil player,
    hobbit child following a good player; kill alignment and ally
    retaliation (`LOTRNPCKillEvents`); client speech over the head or in chat
    (`LOTRSpeechClient`); `LOTRBipedModel`, `LOTRHobbitModel`,
    `LOTRBipedRenderer`, `LOTRHobbitRenderer`. The Shire's other hobbits:
    bartender (with its trader outfit), bounder (dagger and sling,
    `LOTRRangedAttackGoal`), shirriff, orcharder, farmer, farmhand. What
    waits is on the tracker.
  - [x] **D9b Hiring and trading (logic):** `LOTRHiredNPCInfo`,
    `LOTRTraderNPCInfo`, unit/trade tables; screens with D16.
    Done: trades (`trade/`: `LOTRTradeable`, `LOTRTradeEntry`,
    `LOTRTradeEntries` with the Shire pools, `LOTRTraderNPCInfo`,
    `LOTRTradeSellResult`), the trader's respawner
    (`LOTRTraderRespawnEntity` and renderer), the coin in a trader's hand,
    `LOTRCoins`; hiring (`hire/`: `LOTRHiredNPCInfo`, `LOTRUnitTradeable`,
    `LOTRUnitTradeEntries` for the shirriff and farmer, `LOTRUnitTradeEntry`,
    pledge types, `LOTRInventoryNPC`); the hired goals (following, remaining
    still, both hiring-player target goals, `LOTRFarmGoal`); the hired-info
    packet; the command horn's and sword's orders; `LOTRAttackRules` in full
    with friendly fire (`LOTRPlayerNPCOptions`); NPC drops' previous owner;
    the arm poses of `setupHeldItem`; the trade sound.
  - [x] **D9c NPC mounts and wargs:** `LOTRNPCMount`, `LOTRNPCRideable`,
    the mount AI tracked in D8, the three wargs (and their armour and rug).
    Done: `LOTRNPCMount` (horses and rideable NPCs), NPCs spawning on and
    riding mounts (the Bounder's pony), mounted speeds and reach, hired
    units with mounts; `LOTRNPCRideableEntity` (taming by riding,
    `LOTRUntamedPanicGoal`, player steering); the wargs of Mordor, Isengard,
    Gundabad and Angmar and the three bombardiers
    (`LOTRWargBombardierAttackGoal`), their model, renderer, glowing eyes,
    saddle and barding (the warg armour now works), sounds and eggs; the
    seven wargskin rugs; the NPC half of `LOTRAttackOnCollideGoal`; the
    NPC attack sound; scorpions, crocodiles and termites hunting NPCs.
    - Later fixes (user): a mounted NPC charges at its mount's own speed,
      a vanilla horse's pace, not the original's horse attack speed (1.7 or
      2.0 times) -- confirmed again after B16a; NPC riders sit at the original's height on the animal
      mounts; a galloping mount's ram pushes a player only on a blow that
      lands (1.7.10 sent a player's motion only when struck).
  - [x] **D9d onward, one faction per unit:** ~~Bree~~, ~~Rohan~~, ~~Gondor and its fiefs~~, ~~Elves~~, ~~Dwarves~~, ~~Orcs/Mordor~~, ~~Isengard/Dunland~~, ~~Near Harad~~ (done)
    → ~~Rhûn~~ → ~~Far Harad~~; then ~~trolls~~, ~~spiders~~ (the Utumno ice spider: D15c), ~~ents/huorns~~ (the Mallorn Ent with the bosses), ~~wraiths~~, ~~bosses~~
    and characters (~~Gandalf, Saruman, Gollum~~; the Balrog and the tormented elf: D15c).
    - [x] **D9d-a Bree-land:** all twenty Bree NPCs (`npc/bree/`): the
      Bree-man base (`LOTRBreeManEntity`, with the original's goal layout
      and its attack/hiring/avoid hooks, Peter Jackson and
      `LOTRBreeEatGoal`), guard, banner bearer, captain ("Sherriff"),
      blacksmith, innkeeper, farmer, farmhand, the market traders (baker,
      butcher, brewer, mason, lumberman, florist), the Bree-hobbit and its
      innkeeper and four market traders.
      - Systems: `LOTRFoods.BREE`/`BREE_DRINK`; the Bree name banks in
        `LOTRNames`; the `BREE_HOUSE` drop pool; all eighteen Bree trade
        pools, with the brewer's barrels (`LOTRTradeEntryBarrel` as a
        `barrel(...)` entry: a full, finished barrel of the drink at
        strength 2 or 3); the captain's and farmer's unit lists; spawn eggs
        (colours as registered, IDs 385–406), lang, skins and outfits
        copied from `mob/bree` and `mob/hobbit`.
      - **Banner bearers (shared, first used here):** `LOTRBannerBearer`,
        the nearby-banner count every ten ticks (`updateNearbyBanners`,
        which feeds the damage, protection and healing that already read
        it), a hired bearer keeping with its fellow units
        (`LOTRFollowHiringPlayerGoal`), the banner raised in the left hand
        (`LOTRBipedRenderer`), and the unit's "Banner" info line.
      - Client: `LOTRHumanModel` (LOTRModelHuman) and
        `LOTRBreeManRenderer` (skins by sex, a woman's headwear one in
        four, trader outfits); Bree-hobbits use the hobbit renderer.
      - Also: `LOTRSmith` (LOTRTradeable.Smith) marks the blacksmith for the
        trade screen's anvil button (D16).
      - Divergences kept from the original, deliberately: the innkeepers'
        last drop case gives a Bree *food* at a drink's strength (a no-op on
        food), so it is a plain food; the florist's "dandelion" is the
        yellow flower at damage 8, i.e. a dandelion.
    - [x] **D9d-b Ruffians:** `LOTRBreeRuffianEntity` (Ruffian faction,
      Isengard influence; anger spreading to ruffians within up to 24
      blocks, with speech; targeting nauseous players; avoiding Bree
      guards; silver coins and a 1-in-5 skull cup; Dunlending or Bree
      names; hats), `LOTRRuffianBruteEntity` (30 health),
      `LOTRRuffianSpyEntity` (one theft, then flight; drops its loot).
      - The theft AI, shared with the not-yet-ported `LOTREntityBandit`:
        `LOTRBandit` (IBandit), `LOTRBanditStealGoal`,
        `LOTRBanditFleeGoal`. "Armour" is anything giving armour points;
        "sword or tool" is a weapon or tool component minus hoes and shears
        (not tools in 1.7.10). `LOTRValuableItems` now exposes its coin,
        ring, gem and tool-material checks.
      - Bree-men and hobbits keep 8 blocks from brutes; renderer
        `LOTRBreeManRenderer.ruffian` (ruffian skins, a hood one in three);
        eggs (IDs 392–393), lang (with `chat.lotr.ruffianSteal`), textures.
    - [x] **D9e Rohan:** eighteen NPCs (`npc/rohan/`): the Rohan man
      ("Name of the Rohirrim", a `getNPCFormattedName` hook on
      `LOTRNPCEntity`), Rohirrim warrior (one in three mounted on a horse in
      Rohirric barding; sword or battleaxe, a lance one in four when
      mounted, a spear with the other weapon as backup one in four),
      bowman, marshal, shieldmaiden, banner bearer, meadhost, blacksmith,
      farmer, farmhand, stablemaster, and the market traders (baker, brewer,
      builder, butcher, fishmonger, lumberman, orcharder).
      - Systems: `LOTRFoods.ROHAN`/`ROHAN_DRINK`, `getRohirricName`,
        `ROHAN_HOUSE`, all twenty-two Rohan trade pools (brewer's barrels
        included), the marshal's and farmer's unit lists (mounted units in
        Rohirric barding), eggs at their original IDs, lang, skins and
        outfits (`mob/rohan`), `LOTRRohirrimRenderer`.
      - Killing a horse near Rohirrim sets them on the player, with the
        `avengeHorse` speech and a −1 Rohan penalty (LOTREventHandler, now in
        `LOTRNPCKillEvents`).
      - Shared, new: `npcArrowAttack` on `LOTRNPCEntity` (which is now the
        `RangedAttackMob` the original's base class was) -- the bow's launch
        speed and modifiers, the NPC's ranged accuracy, poisoned arrows at
        the NPC's chance; the spread per point of accuracy is today's
        vanilla's. Banner bearers never spawn mounted
        (`canBannerBearerSpawnRiding`, which nothing sets).
      - The Rohan barrow wraith is a skeletal wraith and comes with the
        wraiths.
    - [x] **D9f-a Gondor:** twenty NPCs (`npc/gondor/`): the Gondor man
      ("Name of Gondor"), levyman (militia in dyed leather and a gambeson,
      seeking enemies even out of sight), soldier (one in six mounted in
      Gondorian barding; warhammer, sword or pike, lance mounted one in
      three, spear with backup one in five), archer, captain, banner
      bearer, Tower Guard, the renegade (Near Harad's, armed as Umbar),
      bartender, blacksmith, farmer, farmhand and the market traders
      (baker, brewer, butcher, fishmonger, florist, greengrocer, lumberman,
      mason).
      - Systems: `LOTRFoods.GONDOR`/`GONDOR_DRINK`, `getGondorName`,
        `GONDOR_HOUSE`, all twenty-four Gondor trade pools (brewer's barrels
        included), the captain's unit list (the Tower Guard pledge-only,
        mounted soldiers barded) and the farmer's, eggs at their original
        IDs, lang, skins and outfits (`mob/gondor`, the renegade's hood from
        `mob/nearHarad`), `LOTRGondorManRenderer` (random common outfits
        and headwear, trader outfits, the renegade's hood).
    - [x] **D9f-b Gondor's fiefs:** twenty-six NPCs (`npc/gondor/`):
      Dol Amroth's man-at-arms, archer, swan knight, captain and banner
      bearer (all in the swan knights' skins, `LOTRGondorManRenderer.swanKnight`,
      mounts in Dol Amroth barding); Lossarnach's axeman (battleaxe up close,
      thrown Lossarnach axes at 16 blocks), captain and banner bearer;
      Pelargir's marine, commander and banner bearer; Pinnath Gelin's
      soldier, captain and banner bearer; the Blackroot Vale's soldier,
      bowman (24 blocks, accuracy 0.5), bowlord and banner bearer;
      Lebennin's levyman, levymaster and banner bearer; Lamedon's warrior
      (Lamedon barding), archer, captain, banner bearer and hillman.
      - All seven captains' unit lists (swan knights pledge-only, Dol
        Amroth's mounted men-at-arms barded half the time), eggs at their
        original IDs, lang, swan knight skins. The fief soldiers keep the
        Gondor soldier's mounted/spear rolls underneath their own gear, as
        the original's `super.onSpawnWithEgg` left them.
      - The Ithilien rangers go with the Rangers of the North (shared
        `LOTRRenderRanger`); the ruins wraith with the wraiths.
    - [x] **D9g-a Elves: the base and Lothlórien.** `LOTRElfEntity`
      (LOTREntityElf: 30 health, poison-proof, blade and bow switching,
      elf bones, arrows, lembas to a player, male war cry and idle speech --
      `lotr:elf.male.attack`/`.say`, sounds copied -- Sindarin or Quenya
      names; the jazz elf: its "BoopBoopBaDoop" flag, solo, spin, colours,
      skins, outfit and "Jazz-elf" name). Lothlórien: elf, warrior, lord,
      banner bearer, warden (all but invisible and silent while stalking a
      new target), smith and trader.
      - Shared, new: `LOTRTravellingTrader` / `LOTRTravellingTraderInfo`
        (a day's visit with an escort, announced, warned and ended; saved
        as "DespawnTime" and "Escorts"), wired into `LOTRNPCEntity`;
        `getEntityClassName` on `LOTRNPCEntity`; `LOTRElfModel` (ears,
        chest, tall hair, jazz-solo arms) and `LOTRElfRenderer` (skins by
        people and sex, jazz, cloaked traders and smiths, the unseen warden,
        April Fools).
      - Systems: `LOTRFoods.ELF`/`ELF_DRINK`, the Sindarin/Quenya name
        generators, `ELF_HOUSE`, the Galadhrim trader's and smith's pools,
        `ELF_LORD` (wardens, warriors and banner bearers for anyone pledged
        to an elven people), eggs at their original IDs, lang (with the
        travelling trader's arrival and departure), skins and cloaks.
      - Kept from vanilla 26.2's renderer: an unseen warden's armour and held
        items are hidden rather than drawn at 5% opacity.
      - Elves bowing (user: keep it): to friendly players of the
        bowing-elves group within eight blocks, the pose in `LOTRBipedModel`.
        The original read the group from its authors' player-details web
        service; here it is the player tag `lotr.bowing_elves`
        (`/tag <player> add lotr.bowing_elves`).
    - [x] **D9g-b High Elves:** `LOTRHighElfBaseEntity` (the High Elf
      faction, miruvor to a player) and, for Lindon and Rivendell alike, the
      elf, warrior (bow at 24 blocks), lord ("Rivendell Captain"), banner
      bearer and smith, with Rivendell's travelling trader (the Rivendell
      Wanderer). `HIGH_ELVEN_HALL` and `RIVENDELL_HALL` drop pools, both
      smiths' pools and the trader's (its "planks" at damage 9 are beech),
      `HIGH_ELF_LORD` and `RIVENDELL_LORD`, eggs at their original IDs,
      lang, High Elf skins and cloaks.
    - [x] **D9g-c Wood-elves:** elf (bow only, Sindarin names, red wine to a
      player), scout (vanishes to somewhere 6-16 blocks off when pressed,
      with `lotr:elf.woodElf_teleport`, copied), warrior (on elk in
      Wood-elven barding), captain, banner bearer and smith.
      `LOTRWoodElfTargetGoal` (LOTREntityAINearestAttackableTargetWoodElf:
      no trust below the first rank, and at 0 or above a one-in-(20 x
      alignment) chance of being set upon), with an `addTargetTasks` variant
      taking a people's own player goal. `LOTRFoods.WOOD_ELF_DRINK`,
      `WOOD_ELF_HOUSE`, the smith's pools, `WOOD_ELF_CAPTAIN`, eggs at their
      original IDs, lang, skins and cloak. The scout armour's speed boost was
      already ported with the armour (`LOTRArmourSets`).
    - [x] **D9g-d Dorwinion, men and elves** (one faction): the Dorwinman
      (runs from fights; "Name of Dorwinion"), Vintner Guard (grape alert,
      "GrapeAlert"), its captain, banner bearer and crossbower, vinehand
      (red or white grapes), vinekeeper, travelling merchant; the Dorwinion
      elf (blade only), Warrior, Archer and Captain of Bladorthin, banner
      bearer, Vintner-elf (wine of every strength, a wine in hand) and elf
      merchant.
      - Shared, new: `npcCrossbowAttack` on `LOTRNPCEntity` (the vanilla
        crossbow shot sound, as the port's crossbows use);
        `LOTRNPCEntity.shouldTraderRespawn()`, which the trader respawner
        now reads as the original did, so a travelling trader or vinekeeper
        brought back once is not brought back again (the Galadhrim and
        Rivendell traders now say no too); `LOTRFoods.getRandomBrewableDrink`;
        fixed-strength drink trade entries.
      - Systems: `LOTRFoods.DORWINION`/`DORWINION_DRINK`, `getDorwinionName`,
        `DORWINION_HOUSE` (its "reeds" are vanilla's sugar cane), the
        vintner's, vinekeeper's and merchants' pools (barrels included),
        `DORWINION_CAPTAIN`, `DORWINION_ELF_CAPTAIN`, `DORWINION_VINEKEEPER`,
        eggs at their original IDs, lang, `LOTRDorwinionManRenderer` (skins,
        one in two in an outfit), Dorwinion elf skins and the vintner's cloak.
    - [x] **D9h Dwarves** (`npc/dwarf/`, 17 NPCs): `LOTRDwarfEntity`
      (Durin's Folk, "Name son/daughter of Father"; marries at +200 with the
      dwarven ring, up to three children; one in three spawned by hand or
      hired a woman, one in twenty spawned by hand a child; dwarf attack,
      hurt and kill sounds, a woman's pitch x1.4; bones, larder and hall
      drops, and a player's rare drop of iron, steel, gold or silver nuggets
      or the Book of True-silver; legacy "DwarfName"), warrior (spear with
      backup one in six, bare-headed one in ten), axe-thrower (dwarven
      throwing axes at 12 blocks), commander, banner bearer (silver-trimmed),
      miner (mine-corridor haul, mithril nugget), smith, Iron Hills
      merchant; the same eight for the Blue Mountains (`LOTRBlueDwarfEntity`,
      marrying only their own; the smith is `LOTRBlueMountainsSmithEntity`);
      and the wicked dwarf (Mordor's; trades at +100 with Mordor, Angmar or
      Rhûn).
      - Systems: `LOTRFoods.DWARF`/`BLUE_DWARF`/`DWARF_DRINK`, `getDwarfName`
        and the child's name, `DWARF_HOUSE_LARDER`, `BLUE_DWARF_HOUSE_LARDER`,
        `DWARVEN_TOWER`, `BLUE_MOUNTAINS_STRONGHOLD`, `DWARVEN_MINE_CORRIDOR`,
        all fourteen trade pools (barrels of dwarven ale included),
        `DWARF_COMMANDER`/`BLUE_DWARF_COMMANDER` (dwarf-pledged, boars in
        dwarven barding), the dwarf sounds, Dwarfbane (`BANE_DWARF` on the
        new `lotr:dwarves` tag), eggs at their original IDs, lang,
        `LOTRDwarfModel` (widened body and legs, beard hood, child sizing)
        and `LOTRDwarfRenderer` (13/16 size, skins per people and sex, ring,
        the commanders' and merchants' cloaks, the smiths' apron, the wicked
        dwarves' skins and apron).
      - Follow-ups: Elfbane and Wargbane (`BANE_ELF`, `BANE_WARG` on the new
        `lotr:elves` and `lotr:wargs` tags), now their NPCs exist. Every
        later elf, dwarf or warg type must join its tag. The Hobbit
        orcharder's `shouldTraderRespawn()` now says no, as the original's.
    - [x] **D9i-a Orcs: the base and Mordor** (`npc/orc/`, `npc/mordor/`, 12
      NPCs). `LOTROrcEntity`: weak orcs slowed under the day sky and their
      armour at 3/4; skirmishing (`LOTROrcSkirmishGoal`, with its jeers);
      Mordor's wary player targeting (`LOTROrcTargetGoal`); fleeing lit orc
      bombs (`LOTRAvoidOrcBombGoal`) and, outside Mordor, players at -500
      (`LOTROrcAvoidGoodPlayerGoal`); flesh, bone, maggoty bread and the
      rare orc draught or steel; orc sounds; "OrcName". The Mordor orc,
      archer, bombardier (`LOTROrcPlaceBombGoal`, the bomb shown in its left
      hand through `LOTRNPCEntity.getHeldItemLeft`), trader, commander, the
      Mordor, Minas Morgul and Nan Ungol banner bearers, and the Black Uruk,
      archer, captain and banner bearer.
      - Systems: `LOTRFoods.ORC`/`ORC_DRINK`, `getOrcName`, `ORC_TENT`,
        `BLACK_URUK_FORT`, the trader's pools, `MORDOR_ORC_MERCENARY_CAPTAIN`
        and `BLACK_URUK_CAPTAIN`, Orcbane (`lotr:orcs`), hobbits fleeing orcs,
        eggs at their original IDs, lang, `LOTROrcModel` and `LOTROrcRenderer`
        (orc and Black Uruk skins, 0.85 for weak orcs, glowing eyes).
      - The orc bomb's `droppedByHiredUnit`/`droppedTargetingPlayer` rule
        (B13b) is now ported: an NPC's bomb breaks terrain only if hired or
        aimed at a player, and then only with mobGriefing.
      - Moved on: the slaver (with the Nurn slaves) and the spider keeper
        (with the Mordor spiders).
    - [x] **D9i-b Orcs: Gundabad and Angmar** (`npc/gundabad/`, `npc/angmar/`,
      13 NPCs). Gundabad's orc (armed and armoured from 45 scavenged weapons,
      seven spears and eight sets of gear; one time in 4000 "Such Wealth"),
      archer (a crossbow one time in four, else an orc bow or bow), scrounger
      (trades at +50), banner bearer, Uruk, Uruk archer and chieftain (an
      Uruk); Angmar's orc, archer, bombardier, trader, chieftain and banner
      bearer.
      - Systems: `GUNDABAD_TENT`, `ANGMAR_TENT`, both traders' pools,
        `GUNDABAD_ORC_MERCENARY_CAPTAIN`, `ANGMAR_ORC_MERCENARY_CAPTAIN` (its
        trolls wait on the trolls), the `lotr:orcs` tag, eggs at their
        original IDs, lang, `LOTROrcRenderer`.
      - Wired up now that orcs exist: hobbits flee wargs; wargs spawn with an
        orc rider one time in three (Mordor and Angmar ones then barded half
        the time; Uruk wargs got theirs in D9j-a); orcs hunt rabbits (vanilla's,
        as the wargs do); and the elven blades glow near orcs
        (`LOTRElvenBladeItemModel`, `lotr:elven_blade`: the glowing
        texture, unshaded, four glints, within 24 blocks -- Sting 40 -- and
        only in the hand). The elven daggers' and Sting's models moved from
        datagen to hand-written resources for it.
    - [x] **D9i-c Orcs: Dol Guldur, and the spiders** (`npc/dolguldur/`,
      `npc/spider/`). Dol Guldur's orc (riding a Mirkwood spider when sent
      out mounted), archer, trader, chieftain and banner bearer.
      `LOTRSpiderEntity` (LOTREntitySpiderBase): size 0-3 setting health,
      speed, bite and scale; slowness or poison venom by difficulty, immune
      to its own; leaping, wall-climbing (a ridden one five seconds at a
      time), no fall damage, not held by cobwebs but held by quagmire;
      rideable and tameable at +50, mends on bones, poison drawn into a glass
      bottle; string and eyes. The Mirkwood spider (size 0-2, half venomous,
      mystery webs) and the Mordor spider (size 1-3, poisonous, one in three
      with an orc rider). The Mordor spider keeper, riding a size-3 spider.
      - Systems: `DOL_GULDUR_TENT`, the trader's pools, `DOL_GULDUR_CAPTAIN`
        (its Mirk-trolls wait on the trolls) and `MORDOR_ORC_SPIDER_KEEPER`,
        the orcs and arthropod tags, eggs at their original IDs, lang,
        `LOTRSpiderModel` and `LOTRSpiderRenderer` (skins by venom, two sets
        of glowing eyes -- `LOTRGlowingEyes` is now keyed per eye set).
      - Wired up: the mystery web's small spider; the quagmire holding
        spiders; hobbits fleeing spiders.
      Isengard's orcs go with Isengard/Dunland; Utumno's with Utumno.
    - [x] **D9i-d Angmar's hillmen** (`npc/angmar/`): the Rhudaur hillman
      (man or woman, Rhudaur names, scavenged wood/stone/iron/bronze arms, a
      spear one time in eight, house goods), warrior (Angmar arms, Angmar,
      bone or fur armour), axe-thrower (iron or bronze throwing axes at 12
      blocks), chieftain and banner bearer (Rhudaur's banner).
      - Systems: `LOTRFoods.RHUDAUR`/`RHUDAUR_DRINK`, `getRhudaurName`,
        `ANGMAR_HILLMAN_HOUSE`, `ANGMAR_HILLMAN_CHIEFTAIN` (Angmar wargs,
        the armed hillmen's barded three times in ten), eggs at their
        original IDs, lang, `LOTRAngmarHillmanRenderer` (skins by sex, the
        plain hillman's outfits).
    - [x] **D9j-a Isengard** (`npc/isengard/`): the snaga (scavenged gear,
      orc steel, Uruk tents) and archer (a plain bow); the Uruk-hai (26
      health, speed 0.22, no skirmishing, deeper voice, Uruk steel),
      crossbower, sapper (does not flee bombs; places his at 1.5, then
      charges at 2.0), berserker (x1.15 in box and drawing, 30 health, +2
      damage, furs and berserker gear), trader, chieftain and banner bearer.
      - Systems: `URUK_TENT`, the trader's pools, `URUK_HAI_MERCENARY_CAPTAIN`
        (berserkers pledge-only), the orcs tag, eggs at their original IDs,
        lang, Uruk skins and the berserker's scale in `LOTROrcRenderer`,
        `LOTROrcEntity.avoidsOrcBombs`/`getPlaceBombSpeed` hooks.
      - Wired up: Uruk wargs spawning with snaga riders.
    - [x] **D9j-b Dunland** (`npc/dunland/`): the Dunlending (man or woman,
      club/trident/stone arms, a fur hat one time in four, drunkard speech,
      "DunlendingName"; one in 10000 riding an Uruk warg bombardier with an
      orc bomb for a hat), warrior, bowman, axe-thrower, berserker (30
      health, +2 damage, fur and bone, own skins), warlord, bartender (a
      `LOTRBartender`, "%s's Tavern", his own drops) and banner bearer.
      - Systems: `LOTRFoods.DUNLENDING`/`DUNLENDING_DRINK`, `DUNLENDING_HOUSE`,
        the bartender's pools (vanilla rabbit stew), `DUNLENDING_WARLORD`,
        eggs at their original IDs, lang, `LOTRDunlendingRenderer` (skins by
        sex and berserker, outfits and the bartender's apron for the plain
        Dunlending's renderer only, the bomb rider's floating bomb and half-
        block lift).
    - [x] **D9k-a Near Harad: the base and the Southron coast** (`npc/harad/`,
      19 NPCs). `LOTRNearHaradrimBaseEntity` (men or women; seek no one out
      -- the warriors do; "HaradrimName"; Harad turbans dyed through
      DYED_COLOR). The coast Southron (coast names, Southron food and drink,
      horses in coast Southron barding), warrior (bronze or Umbaric arms,
      turbans of five colours), archer, warlord (his own skin), banner
      bearer, champion (always mounted), blacksmith, the Merchant of Harad
      (travelling, escorted by Southrons), bartender, farmer (a plain turban:
      the original's colour went to a tag the turban never read) and nine
      bazaar traders (random-hued turbans).
      - Systems: `LOTRFoods.SOUTHRON`/`SOUTHRON_DRINK`, the coast, Harnennor,
        Umbar and nomad name functions, `NEAR_HARAD_HOUSE`, the blacksmith's,
        merchant's, bartender's and every `HARAD_*` market pool (which the
        other Harad peoples share), `NEAR_HARADRIM_WARLORD`, eggs at their
        original IDs, lang, `LOTRNearHaradrimRenderer` (skins by sex,
        warriors', the warlord's; trader outfits).
    - [x] **D9k-b Umbar and the Corsairs** (`npc/harad/`, 21 NPCs): the
      Umbarian ("Name of Umbar"), soldier (one in six mounted), archer,
      captain, banner bearer, bartender, blacksmith, farmer and nine market
      traders; the Corsair (blade and Harad bow by turns, looting coins,
      Corsair chests), his captain and slaver; and the Harad slave (Gondor,
      Near Harad, Morwaith or Taurethrim by birth, of that faction, farming
      for hire, only set upon by Near Harad's enemies).
      - Systems: `LOTRFoods.CORSAIR`/`CORSAIR_DRINK`/`HARAD_SLAVE`,
        `getMoredainName`/`getTauredainName`, the `CORSAIR` chest (coins in
        their three denominations), `UMBAR_BLACKSMITH`/`UMBAR_MASON` pools,
        `UMBAR_CAPTAIN`, `CORSAIR_CAPTAIN` (with the "Corsair" unit note --
        `LOTRUnitTradeEntry.setExtraInfo`) and `CORSAIR_SLAVER` (slaves as
        farmers), eggs at their original IDs, lang, the Corsairs' Harnedor
        skins and Umbar soldiers' warrior skins in `LOTRNearHaradrimRenderer`,
        `LOTRHaradSlaveRenderer`.
    - [x] **D9k-c Harnedor** (`npc/harad/`, 17 NPCs): the Harnedhrim ("Name
      of Harnennor"; unlike the rest of Near Harad, every one seeks out its
      enemies), warrior (Haradric bronze, turbans or Harnennor helmets, one in
      eight mounted), archer, warlord, banner bearer, bartender, bronzesmith,
      farmer (who also hires out farmhands), farmhand, and the market -- baker,
      brewer, butcher, fishmonger, huntsman (in leather, spear and fur),
      lumberman, stonemason and miner, the last three with bronze tools.
      - Systems: `LOTRFoods.HARNEDOR`/`HARNEDOR_DRINK`, `HARNENNOR_HOUSE`,
        the bartender's, bronzesmith's and `HARAD_HUNTER_*` pools,
        `HARNEDOR_WARLORD` and `HARNEDOR_FARMER`, eggs at their original IDs,
        lang, the Harnedor skins, warriors' skins and outfits (half the time,
        with no chestplate) in `LOTRNearHaradrimRenderer`.
    - [x] **D9k-d The nomads** (`npc/harad/`, 10 NPCs): the Harad nomad
      (a turban one time in four), the Nomad Guard (Haradric bronze, nomad
      armour, turban or nomad cap, one in eight riding out), archer,
      chieftain, banner bearer, armourer, merchant (travelling, in full dyed
      robes, with a nomad escort), and the bazaar stonemason, brewer and
      miner. Nomads ride camels, chested and carpeted.
      - Systems: `LOTRFoods.NOMAD`/`NOMAD_DRINK`, `NOMAD_TENT`, the
        armourer's and merchant's pools, `NOMAD_WARLORD` (camel-mounted
        units), `LOTRCamelEntity.setNomadChestAndCarpet`, eggs at their
        original IDs, lang, the nomad skins and hats (half the time, with an
        empty head slot) in `LOTRNearHaradrimRenderer`.
    - [x] **D9k-e The Gulf of Harad** (`npc/harad/`, 17 NPCs): the Gulfing
      (who, like the Harnedhrim, seeks out its enemies), warrior (Gulfen
      armour, a khopesh two times in three, one in ten mounted), archer,
      warlord, banner bearer, blacksmith (drops iron), bartender (skull cup),
      farmer (no farmhands), and the bazaar -- stonemason, butcher, brewer,
      fishmonger, baker, miner, goldsmith, lumberman and huntsman (in gemsbok
      hide, with a lion fur).
      - Systems: `LOTRFoods.GULF_HARAD`/`GULF_HARAD_DRINK`, `GULF_HOUSE`,
        `getGulfHaradName`, the blacksmith's, bartender's, huntsman's,
        baker's and lumberman's pools, `GULF_WARLORD`, eggs at their original
        IDs, lang, the Harnedor skins and outfits for the Gulf in
        `LOTRNearHaradrimRenderer`.
      - Fixed along the way: the Harnedor, Southron and Umbar traders the
        original makes male-only (butchers, masons, lumbermen, huntsman,
        miner) now are; the Harnedor and Umbar blacksmiths no longer wear
        the blacksmith's outfit, which the original gave only to the Near
        Harad blacksmith.
      The bandits (`LOTREntityBandit`, `LOTREntityBanditHarad`) go with the
      spawning (D12), the pyramid wraiths with the wraiths.
  - [x] **D9l Rhûn** (`npc/rhun/`, 20 NPCs): the Easterling (Rhûnic, iron or
    bronze dagger; drunkards' speech), the Clansman (levyman: any weapon to
    hand, leather or bronze piece by piece, a kaftan half the time), warrior
    (full Rhûnic armour, one in six mounted), archer, fire-thrower (fire pots
    at range, a dagger up close or against a burning target), Golden
    Easterling (25 health, gold armour, Rhûnic barding), warlord, banner
    bearer, blacksmith (drops iron or gilded iron), bartender, farmer (hires
    farmhands), farmhand, and the market -- lumberman, stonemason, butcher,
    brewer, fishmonger, baker, huntsman and goldsmith, most in kaftans of
    their trade's colour.
    - Systems: `LOTRFoods.RHUN`/`RHUN_DRINK`, `EASTERLING_HOUSE`,
      `getRhunicName`, the eleven `RHUN_*` trade pairs (the farmer's without
      the branding iron), `EASTERLING_WARLORD` (pledge-only Golden
      Easterlings, their horses barded) and `EASTERLING_FARMER`, eggs at
      their original IDs, lang, `LOTREasterlingRenderer` (skins and the
      blacksmith's outfit).
  - [x] **D9m Far Harad**, one people per unit:
    - [x] **D9m-a The Moredain** (`npc/farharad/`, 7 NPCs): the Morwaith
      ("Name of the Morwaith"; every one seeks out its enemies, on a zebra
      when mounted), warrior (Moredain weapons four times in five, a
      Moredain spear as well one in three, the helmet one in three, one in
      ten mounted), banner bearer, chieftain (lion-skin armour, battleaxe),
      huntsman, hutmaker, and the mercenary (fights and is hired for Near
      Harad, 20 coins, in Near Harad armour and a turban).
      - Systems: `LOTRFoods.MOREDAIN`/`MOREDAIN_DRINK`, `MOREDAIN_HUT`, the
        huntsman's and hutmaker's pools, `MOREDAIN_CHIEFTAIN` (zebra-mounted
        warriors), `LOTRMercenary` (its hire screens stay with D16, and
        `isTrader`/`isCivilianNPC` now count it), eggs at their original
        IDs, lang, `LOTRMoredainRenderer` (skins, outfits one in three with
        no chestplate).
      - Fixed along the way: the Harnedor and Gulf traders, bartenders,
        farmers and smiths went looking for enemies, as their people do;
        the original's `addTargetTasks(false)` is back. `isCivilianNPC`
        now also excludes unit traders, as the original did.
    - [x] **D9m-b The Tauredain** (`npc/farharad/`, 9 NPCs): the Taurethrim
      ("Name of the Taurethrim"; kind words only to the friendly and
      aligned), warrior (Taurethrim armour, the helmet four in five, a
      spear as well one in five), blowgunner (darts at 16 blocks, sees 24,
      drops darts), banner bearer, chieftain (+200), shaman (+100, poisoned
      dagger and poison), smith (drops obsidian shards), farmer (hires
      farmhands) and farmhand (potatoes unhired). The pyramid wraith goes
      with the wraiths.
      - Systems: `LOTRFoods.TAUREDAIN`/`TAUREDAIN_DRINK`, `TAUREDAIN_HOUSE`,
        the shaman's, smith's and farmer's pools, `TAUREDAIN_CHIEFTAIN` and
        `TAUREDAIN_FARMER`, eggs at their original IDs, lang,
        `LOTRTauredainRenderer` (skins, outfits one in three with no
        chestplate, the shaman's outfit always).
    - [x] **D9m-c The half-trolls** (`npc/halftroll/`, 5 NPCs): the
      half-troll (35 health, hits for 6, sees 24, hunts rabbits, spawns in
      darkness, a mohawk and horns at random, an orc's name; hired, it wears
      only half-troll armour), warrior (half-troll armour, one in twelve on
      a rhino, half of those barded), banner bearer, warlord (40 health,
      +200) and scavenger (+50, still seeks out enemies, never respawns).
      - Systems: `LOTRFoods.HALF_TROLL`/`HALF_TROLL_DRINK`, the scavenger's
        pools, `HALF_TROLL_WARLORD` (barded rhinos half the time), the
        `halfTroll.*` sounds, `canReEquipHired` on the NPC (for the hired
        inventory screen, D16), eggs at their original IDs, lang,
        `LOTRHalfTrollModel` and `LOTRHalfTrollRenderer` (skins, mohawk and
        horns, the half-troll armour textures on a half-troll, the
        scavenger's outfit in place of a helmet).
  - [x] **D9n The trolls**, in parts:
    - [x] **D9n-a Trolls, Olog-hai and Mirk-trolls** (`npc/troll/`): the
      troll (60 health, armour 8, hits for 5 and flings, half knockback;
      burns under the open sky by day and runs for shelter
      (`LOTRTrollFleeSunGoal`), turning to stone after 300 ticks; lets be
      those at +100 and attacks those at 0 or better only now and then
      (`LOTRTrollTargetGoal`); one in ten two-headed; tickled with feathers
      by friends at +100 it sniffs and sneezes slime), the Olog-hai (x1.25,
      80, armour 15, hits for 7 with a hammer-blow that strikes all about,
      sun-proof) and the Mirk-troll (x1.2, 70, armour 12, hits for 6 and
      poisons, sun-proof).
      - Systems: `troll.*` sounds, troll names, `lotr.hiredNPC.trollStone`,
        `LOTRNPCEntity.getWalkTargetValue` (getBlockPathWeight: creatures of
        the dark prefer the dark -- the orcs, wargs, spiders and half-trolls
        too), `canReEquipHired` refused, the Olog-hai in the Mordor and
        Black Uruk captains' lists, the troll in Angmar's and the
        Mirk-troll in Dol Guldur's, eggs at their original IDs, lang,
        `LOTRTrollLivingModel` (hurt head, two heads, the four weapons, the
        walk's sway, sniffing, the throwing pose) and `LOTRTrollRenderer`
        (skins, outfits or armour, weapons, the Shrek and Drek colours, the
        sneeze's shaking, speech), with speech drawing shared through
        `LOTRNPCSpeechRendering`.
    - [x] **D9n-b Hill-trolls and snow-trolls** (`npc/troll/`): the
      Hill-troll (`LOTREntityMountainTroll`: x1.6, 70, hits for 7; within
      twelve blocks it fights, further off it hurls rocks for its thrown
      rock damage, 5; crumbles in the sun; may leave a troll totem part)
      and the snow-troll (x0.8, 40, frost-proof; slowing blows, snowballs
      that hit for 3; bursts into snow in the sun; fur and snowballs).
      The mountain-troll chieftain goes with the bosses, the Utumno trolls
      with Utumno.
      - Systems: `LOTRThrownRockEntity` (four blocks across, smashing into
        stone and cobblestone, a totem's rock bringing a troll) and its
        renderer, `LOTRTrollSnowballEntity`, the `large_stone` particle
        (LOTREntityLargeBlockFX), `LOTRNPCAttributes.THROWN_ROCK_DAMAGE`,
        `troll.rockSmash`, the Hill-troll in Angmar's captain's list (120,
        +350, pledge only), eggs, lang, and the renderer's spiked clubs, the
        Hill-troll's raised rock, and the snow-troll's skin-drawn outfit.
  - [x] **D9o Ents and huorns** (`npc/ent/`): the tree base (`LOTRTreeEntity`:
    oak, beech or birch; poison-proof; a third of any damage but fire or an
    axe by hand; half knockback; never turns on another tree; logs and
    sticks), the Ent (100, hits for 7 and throws back; heals corrupt
    mallorns within 24 blocks when not fighting (`LOTREntHealSaplingGoal`);
    blinks; two to five extra crowns for half of them; may leave an
    Ent-draught), the Huorn and the Dark Huorn (60, hits for 4; a tree at
    rest, unshoved, awake when struck or busy; stirs to hunt rarely
    (`LOTRHuornTargetGoal`, throttling both its player and its NPC
    targeting, as the original's one class did); never drowns). The Mallorn
    Ent goes with the bosses.
    - Systems: `LOTRCorruptMallornBlock` (the `ent_kills` count, 0-2) and
      `LOTRCorruptMallornBlockEntity`, `addTargetTasks` taking a faction
      goal too, `ent.step`, Ent names, eggs, lang, `LOTREntModel` (the
      extra crowns, eyelids, pained brows, the healing lean) and
      `LOTREntRenderer` (bark by tree, glowing eyes, speech),
      `LOTRHuornModel` and `LOTRHuornRenderer` (the tree drawn in its own
      log and leaf blocks, the oak's leaves in the biome's foliage colour,
      the face while awake, set square on its block while asleep).
  - [x] **D9p Wraiths and wights** (`npc/wraith/`): the skeletal wraiths
    (`LOTRSkeletalWraithEntity`: 24, fireproof, undead, hostile to all,
    keep from the sun and burn in it save for a helmet, smoke, bones and
    no rares) -- of the Gondor ruins, the Rohan barrows, the Harad pyramids
    (30; the scorpions let them be) and the Taurethrim pyramids, each in
    their people's arms and armour; the Barrow-wight (50, sees 40, a blow
    that slows, weakens and withers, Morgul sparks, grave-goods, rares,
    its quarry synced); and the marsh wraith (fades in and out, hovers
    above the mire, casts `LOTRMarshWraithBallEntity` at its mark from
    twelve blocks, touched only by Wraithbane, leaves when its mark has
    been five seconds out of the water).
    - Systems: Trollbane (trolls and half-trolls, `lotr:trolls`) and
      Wraithbane (`lotr:marsh_wraiths`, earned by no kill) in
      `LOTRModifier`, the ancient items' one-in-four Wraithbane, the
      `minecraft:undead` tag (for Smite and Wightbane), `BARROW_DOWNS` and
      `MARSH_REMAINS`, the `wight.*` and `wraith.*` sounds, eggs, lang,
      `LOTRSkeletalWraithModel`/`Renderer` (the zombie arms on the
      skeleton sheet, at full size), `LOTRBarrowWightModel`/`Renderer`
      (legless, bobbing, swelling and fading as it dies),
      `LOTRMarshWraithModel`/`Renderer` (the fades) and
      `LOTRMarshWraithBallRenderer`.
- [x] **D9q Bosses** (`LOTRBoss`, `LOTRBossInfo`, `LOTRBossJumpAttackGoal`):
    - [x] Hill-troll Chieftain (`LOTRMountainTrollChieftainEntity`): x2, 50
      health, armour 12, hits and throws for 8; rises from the ground over
      five seconds, untouchable, and leaps clear; three coats of armour
      (health x2 and a full heal per coat, x1.5 speed with none, then
      smoking); non-player damage capped at 1; leaps, troll-bringing rocks
      and draining nearby trolls scale with its hurt and lost armour; ten
      seconds of thrashing as it turns to stone. Drops the troll leavings,
      bones, 50-100+ silver coins, `TROLL_HOARD`, its trophy and sometimes
      Gondolin gear; +50, 100 XP, no totem part. No egg, as in the original.
      - Systems: the boss bar (ServerBossEvent), jump attacks,
        `mtc_spawn`/`mtc_armor`/`mtc_heal` particles, the renderer's helmet
        and chestplate coats (`mountain_troll_chieftain_armor.png`) and
        spawn sink, the troll totem now summoning it, lang.
    - [x] Mallorn Ent (`LOTRMallornEntEntity`): an Ent x1.5, 300 health,
      hits for 8 at 12 blocks, leaf bombs (6) further off; rises over 150
      ticks, untouchable, and leaps clear; non-player damage capped at 1 and
      non-tree-felling damage halved; the first time it is brought to
      nothing its weapon shield rises (full heal; then only fire hurts it,
      and only while it burns); leaps, leaf healings (five at once, from
      leaves within 16) and summoned Ents/Huorns scale with its hurt; its
      crown's branches fall away with its health; puts out fires within 12
      as it dies. Drops mallorn logs and sticks, an Ent's drops, its trophy
      and sometimes the charred mallorn mace; +50, 100 XP. No egg.
      - Systems: the third Ent slain beside a corrupt mallorn now calls it
        up (`LOTRCorruptMallornBlock.summonEntBoss`, with its "summon" and
        "shield" speech), `LOTRMallornLeafBombEntity` (no model, a ring of
        leaf fragments), the heal and summon packets
        (`LOTRMallornEntHealPayload`, `LOTRMallornEntSummonPayload`) and
        their client ends, the `mallorn_ent_spawn`, `mallorn_ent_jump_smash`
        and `mallorn_ent_heal` particles and the summon arc
        (`LOTRMallornEntSummonParticle`), the `ent.mallorn.leafAttack` and
        `.summonEnt` sounds, `LOTRMallornEntRenderer` (mallorn skin, x1.5,
        spawn sink, full-bright scrolling shield overlay), lang.
      - Leaf healings save `healTime` as "Time" and read it as "healTime",
        so a reloaded healing comes back spent, as in the original.
- [x] **D9t Dale** (`npc/dale/`, missed by D9 and found at D11): the man of
    Dale (20, Dalish names, dagger or axe, Dale foods and drinks, "Name of
    Dale"), levyman (militia in dyed leather and a Dale gambeson), soldier
    (Dale armour, sword/battleaxe/pitchfork, one in six with a spear first,
    one in eight mounted in Dale barding), archer (Dale bow, 16 blocks),
    captain (+100, `DALE_CAPTAIN`), the Dale and Esgaroth banner bearers,
    blacksmith (+50), baker (his bakery, rolling pin and bread) and the
    travelling merchant (feathered hat, a man of Dale for escort).
    `DALE_BLACKSMITH/BAKER/MERCHANT_BUY/SELL`, `DALE_HOUSE`,
    `LOTRDaleManRenderer` (soldiers' skins for levymen and soldiers, the
    blacksmith's and baker's aprons), eggs, lang.
- [x] **D9s Rangers and Dúnedain** (`npc/ranger/`, missed by D9d-D9r and
    found when the ranger structures needed them): the Dúnadan (20, Gondorian
    names, dagger or axe, seeks out its people's enemies, wanders anywhere at
    20, iron-barded mounts, Ranger foods and drinks) and blacksmith (+50,
    `DUNEDAIN_BLACKSMITH_BUY/SELL`); the ranger base (always a man, 25, quick,
    Ranger armour, dagger and bow at 20 blocks, hiding on a new target --
    silent, drawn at 0.15 opacity, dropped from any creature's targeting --
    until a second without one, struck, striking or mounted); the Ranger of
    the North (captain +300 with `RANGER_NORTH_CAPTAIN`, banner bearer) and
    of Ithilien (Gondor's; captain with `RANGER_ITHILIEN_CAPTAIN`, banner
    bearer). `LOTRDunedainRenderer` (Dúnedain and Ithilien skins, the
    blacksmith's outfit). Wired up with them: the Bree ruffians keeping 12
    blocks from Rangers, and LOTREventHandler.onLivingSetAttackTarget
    (`LOTRTargetConcealment`, `LOTRMobMixin`): no creature can target a
    hiding Ranger, a sneaking Galadhrim warden, a Huorn at rest, or a player
    in the full Galadhrim cloak who has not just struck it and is 8+ blocks
    off -- the warden, Huorn and cloak halves had never been ported.
    - A hiding ranger's armour and held items are not drawn at all: the
      port's armour and item layers cannot be faded as the original's were.
- [x] **D9r Characters** (`npc/character/`):
    - [x] **D9r-a Gandalf and Saruman.** The Grey Wanderer (`LOTRGandalfEntity`):
      30 health, sees 40, unhurt by all but creative players and never a
      free target; grey staff, Glamdring drawn to fight with the staff in
      his other hand; hunts Saruman; magic-smoke pipe
      (`LOTRGandalfSmokeGoal`); arrives and departs with a speech to every
      player within 64, a pop and a puff; departs when the tracker lets his
      time lapse and he is not fighting. Saruman (`LOTRSarumanEntity`): the
      original's joke -- eats logs, grunts like an orc ten times a second,
      flings everything within 24 away (players by a sizeless explosion
      packet, bang included), conjures vanilla rabbits and stacks them on his
      head, a hundred random characters for a name, rendered twitching in
      cycling colours; may drop bones.
      - Systems: `LOTRGreyWandererTracker` (active wanderers and their
        3600-tick time, counted down each server tick, saved in
        `LOTRLevelData` as "GreyWanderers"/"GWSpawnTick"),
        `LOTRGandalfRenderer` (skin, wizard hat `LOTRWizardHatModel` and
        cloak unless helmeted/chestplated, Father Christmas at Christmas,
        name 0.75 higher unless speaking), `LOTRSarumanRenderer`,
        `LOTRFoods.SARUMAN`, eggs, lang ("Grey Wanderer").
    - [x] **D9r-b Gollum** (`LOTRGollumEntity`, a `LOTRCharacter` and so
      never despawned): 30 health, 0.6 by 1.2; runs from orcs, elves and harm
      with his arms over his head (`LOTRGollumAvoidEntityGoal`,
      `LOTRGollumPanicGoal`); tamed by twenty raw fish (then 1.5-1.75x as
      many for the next tamer), announced to all; his owner cannot hurt him,
      feeds him fish or meat, and tells him to stay (`LOTRGollumRemainStillGoal`,
      rocking in place) or follow (`LOTRGollumFollowOwnerGoal`, teleporting
      when 16 blocks behind with no path); he fishes for them
      (`LOTRGollumFishingGoal`: 4-12 cod, rests 3000/600 ticks) and drops the
      catch at their feet; gollums at unowned players within 80; his owned
      death is told to all; drops his 27-slot pack.
      - Systems: `LOTRCharacter` (persistence in `LOTRNPCEntity`),
        `LOTRLevelData.gollumSpawned` ("GollumSpawned"), `gollum.*` sounds,
        `LOTRGollumModel`, `LOTRGollumRenderer` (0.85, fish in his mouth,
        name 0.5 higher unless speaking), `chat.lotr.tameGollum`, egg, lang.
- [x] **GUI Screens and HUD** (user: after structures, before world gen; the
  GUI items on the D16 tracker below are worked through here). One sub-unit
  per group, each with its menus, packets and the systems the screen drives:
  - [x] **G1 Trading**: `LOTRGuiTrade`/`LOTRContainerTrade` (buy and sell,
    coins, `LOTRPacketTraderInfo`, the smith's anvil button),
    `LOTRGuiTradeInteract`/`LOTRGuiUnitTradeInteract`/
    `LOTRGuiTradeUnitTradeInteract` (the talk/trade/hire choice), the coin
    exchange (`LOTRGuiCoinExchange`), and the NPC keeping still while a screen
    is open.
    Result: a right click on a trader who will deal with the player (the
    event handler's branch, ahead of talking) opens `LOTRTradeInteractScreen`
    -- Talk, Trade, Exchange Coins, and Smith for a `LOTRSmith` -- through
    `LOTRTradePayloads.OpenInteract`; its buttons send `Interact` (the
    original's actions 0-3). `LOTRTradeMenu` (buy row restocking at once,
    coins taken; sell row for show; offers row handed back on close; sell as
    menu button 0; shift-click buys again while affordable, as 1.7.10's retry
    did) and `LOTRTradeScreen` (prices, half-size when wide, lock shading,
    sell total; `gui/npc/trade.png` copied). `LOTRTraderNPCInfo` sends the
    trades on opening, after each trade and when availability changes, and
    a refresh restocks open screens. `LOTRCoinExchangeMenu`/`Screen`
    (`gui/coin_exchange.png` copied). The smith's anvil is `LOTRAnvilMenu`'s
    trader half (menu `lotr:smith`): no material slot, coin costs priced
    from the smith's sell trades or pool (a dwarf prices mithril at 200),
    and two smith's scrolls of a kind combine (`LOTRModifierCombining`).
    Traders stand still (and their mounts) while one of the three is open.
    The Hire button of a trader who also sells units waits on G2.
  - [x] **G2a Hiring** (G2 split): `LOTRGuiUnitTradeInteract`,
    `LOTRGuiTradeUnitTradeInteract`'s Hire button, `LOTRGuiMercenaryInteract`,
    `LOTRGuiHireBase` (`LOTRGuiUnitTrade`, `LOTRGuiMercenaryHire`),
    `LOTRContainerUnitTrade`, `LOTRPacketUnitTraderInteract`/
    `MercenaryInteract`/`BuyUnit`, `LOTRMercenaryTradeEntry`.
    Result: right-clicking opens Talk/Hire for a hirer (gui 20), Talk/Trade/
    Exchange plus Hire for a trader who hires too (24), and Talk/Hire for a
    mercenary no one has (58), in the event handler's order.
    `LOTRUnitTradeScreen`: the unit (and its mount) following the mouse,
    name, price, alignment, pledge with its terms on hover, the extra-info
    icon, the company box, the arrows and Hire (`unit_trade.png`,
    `unit_trade_buttons.png`, `alignment.png` copied; 54 unit-name and
    pledge lang keys added). The client cannot equip a unit any more
    (`initCreatureForHire` needs the server), so the server rolls each unit
    and mount on opening and sends them saved as the menu's opening data. A
    mercenary hires himself where he stands and the screen closes. Hirers
    keep still while the screen is open.
    The warhorn reward slot waits on invasions (D12, tracked).
  - [x] **G2b Hired units**: `LOTRGuiHiredInteract`,
    `LOTRGuiHiredWarrior`/`Farmer`/`Dismiss` and their inventories,
    squadrons (`LOTRGuiSquadronItem`), and their packets.
    Result: right-clicking one's own unit (gui 21) offers Talk (only if it has
    something to say), Command and Dismiss (which asks first and names a
    mount or rider of the player's going too). Command opens the warrior's
    two pages (overview: health, status, level with its XP bar, kills, and
    its inventory; options: guard mode and range, teleport, company) or the
    farmer's (status, farming mode and range, company, inventory). The
    warrior's inventory takes the player's armour, melee weapon and a
    bombardier's bomb, keeping the unit's own in the new
    `LOTRInventoryHiredReplacedItems` (saved, dropped on death, the bomb hook
    in `LOTROrcPlaceBombGoal`); `canReEquipHired` refuses for wights, wargs,
    Gollum, trolls, marsh wraiths, spiders and Ents/Huorns, and limits
    half-trolls to half-troll armour. The farmer's holds seeds, harvest and
    bone meal. `LOTRHiredNPCInfo.sendClientPacket` (LOTRPacketHiredGui) keeps
    the screens current; a unit keeps still while its screen is open
    (`isGuiOpen`). At a table of command, the command sword or horn in hand
    opens the squadron naming screen. Textures `hired.png`,
    `hired_warrior.png`, `hired_farmer.png`, `widgets.png`,
    `squadron_item.png` and the melee and bomb slot icons copied; 36 lang keys.
    The command sword's marker stays with the fx (D16, tracked).
  - [x] **G2c Mounts**: the mount inventory (`LOTRGuiNPCMountInventory`,
    `LOTRGuiMountInventory`, saddling and barding wargs) and its packets.
    Result: `LOTRNPCRideableEntity.openGUI` opens `LOTRNPCMountInventoryMenu`
    (saddle and barding over the warg's SADDLE/BODY equipment, laid out on
    vanilla's horse screen) for a tame warg no one else rides: on
    sneak-right-click, on using a saddle on an unsaddled one, and on the
    inventory key while riding it (`HasCustomInventoryScreen`, in place of
    LOTRPacketMountOpenInv and the GuiInventory intercept).
    `isMountArmorValid` reads the barding's `Equippable` allowed mounts.
    `LOTRGuiMountInventory` needed nothing: the port's horse is a vanilla
    `Horse`, so vanilla's horse screen serves it. Also fixed: the event
    handler's NPC branches (trade, hire, mercenary, own hired unit) now run in
    `LOTRNPCEntity.interact`, before every subclass's `mobInteract`; a hired
    warg or spider never reached them.
  - [x] **G3a The LOTR menu, options and messages**: the menu key (L),
    `LOTRGuiMenu`, `LOTRGuiMenuBase`, `LOTRGuiOptions`, `LOTRGuiMessage` and
    the one-time notices.
    Result: L opens `LOTRMenuScreen` (eight icons off `menu_icons.png`, each
    with its key; the menu key reopens the last screen opened from it).
    Factions opens the port's `LOTRScreenFactions` until G3b; Options opens
    `LOTROptionsScreen` (Friendly Fire, Hired Unit Death Messages, Show
    Alignment, Feminine Rank Override, with the original's two-setting
    tooltips; `LOTRMenuPayloads.SetOption`). The NPC options now sync to
    their player, and the feminine-rank override is a new attachment
    (`LOTRRankOptions`). `LOTRGuiMessageTypes` remembers which one-time
    messages were sent and shows `LOTRMessageScreen` (parchment, red-book
    Dismiss after a moment, the drain icons): friendly fire (from
    `LOTRAttackRules`), the disabled enchanting table and alignment drain.
    `LOTRGuiButtonLeftRight` is shared as `LOTRLeftRightButton`.
    Textures `menu_icons.png`, `message.png`, `quest/red_book.png` copied;
    37 lang keys; the key is "Menu" in category "LOTR" as in 1.7.10.
  - [x] **G3b Factions**: the full `LOTRGuiFactions` (replacing
    `LOTRScreenFactions`), `LOTRGuiAlignmentChoices`, and the in-game config
    screen.
    Result: `LOTRFactionsScreen` -- the alignment bar, subtitle, the region's
    faction bar (dragged or wheeled) and region button; the front page
    (alignment, rank, the pledge-lock icon, kills/trades/hires/mini-quests,
    the pledge ring and "Pledged"), ranks, allies and enemies (scrolling,
    colours contrasted against the page); pledging and unpledging with their
    explanations, the enemies in the way and the break-cooldown bar; the
    war-crimes icon. `/alignmentsee <player>` opens it on another online
    player's alignments. New player systems it needed: `LOTRFactionData`
    (per-faction kills, enemy kills, trades, hires, kept and synced; counted
    in `LOTRNPCKillEvents`, `LOTRTraderNPCInfo.onTrade`,
    `LOTRHiredNPCInfo.hireUnit`) and `LOTRViewingFaction` (viewing faction
    and last viewed per region, kept, synced, set from the client by
    `ClientInfo`). Shared for G4: `LOTRAlignmentTicker` and
    `LOTRAlignmentBarRenderer`. Also shared now: `LOTRRedBookButton`,
    `LOTRScrollPane`. Textures `factions.png`, `factions_full.png`; 31 lang
    keys. `LOTRScreenFactions` removed.
    Not ported: `LOTRGuiAlignmentChoices` (a one-time choice for players
    with alignment from before the original's Update 35; no port save can
    have such a player).
    Later (user: all the unblocked UI):
    - The in-game config screen, `LOTRConfigScreen`: each category, its
      options as toggles and numbers with their notes; Done saves and
      reloads. It opens from Mod Menu's config button (compile-only, 20.0.3).
    - `/alignmentsee` for an offline player: their saved alignments, read
      from the attachment in their player file.
  - [x] **G4a Alignment HUD** (G4 split): the alignment bar and
    `LOTRAlignmentTicker`, the drain notice, the floating alignment popups.
    Result: `LOTRAlignmentHud` (a Fabric HUD element) draws the viewing
    faction's bar at the top, sliding in and out a frame at a time as the
    original did (out while a screen other than a message, the player list
    or the debug screen is up), with the config offsets and the drain icon
    for ten seconds after `LOTRAlignmentHudPayloads.AlignDrain`.
    `LOTRPlayerAlignments.addAlignment` now takes the spot the change was
    earned and sends `AlignmentBonus`; the client spawns the never-saved
    `LOTRAlignmentBonusEntity` there, drawn by `LOTRAlignmentBonusRenderer`
    (which faction to show by the original's rules, icon and bordered text
    seen through walls, fading in its last quarter). Kills, the Rohan horse,
    marriage and the pledge-break penalty (two blocks along the player's
    sight) pass their spots. Every world counts as Middle-earth for the bar
    until D10.
  - [x] **G4b Over heads**: alignment above other players, hired units'
    icons and health bars.
    Result: `LOTROverheadRendering`, drawn for every renderer through
    `LOTREntityRendererMixin` (read off the entity into a field
    `LOTREntityRenderStateMixin` adds to every render state, drawn as the
    renderer finishes). Over one's own hired unit -- from the biped, warg
    and spider renderers at +0.5, trolls +1.0, Huorns +3.5, raised above any
    speech, none for a mount carrying an NPC -- its company's name, its held
    item (its level while the viewer sneaks) and its health bar with its
    mount's; over Gollum, his master's health bar for him; over another
    player (not sneaking, not invisible, not hiding it), the icon and their
    alignment with the faction one views. All see-through, within 64 blocks,
    not with the HUD hidden, with the config switches.
  - [x] **G4c The rest of the HUD**: the on-screen compass, the melee attack
    meter, the FROST overlay, recipe unlock toasts.
    Result: the compass (`LOTRCompassRenderer`, a picture-in-picture renderer
    drawing `LOTRModelCompass` with the Ring Portal's ring and writing --
    `compass.png`, `portal.png`, `portal_writing.png` copied) in the top
    right with the coordinates beneath, by the config, hidden under a screen
    or the debug screen. `LOTREnvironmentOverlayHud`: the frost overlay
    (gradients and `frost_overlay.png`, four seconds) and the burn overlay
    (`burn_overlay.png`, two), sent by `EnvironmentOverlay`; the chilling
    modifier now frosts a struck player's screen. Faction recipes no longer
    raise the recipe-book toast (their `CommonInfo` is set to no
    notification). The melee attack meter is dropped from the mod (user,
    G4c), and so is its config option "Melee attack meter".
  - [x] **G5 The rest that has its system**: the NPC respawner screen, the
    mob spawner screen, Gollum's inventory, the bookshelf, the custom main
    menu, and anything left on the D16 tracker that does not wait on a later
    unit.
    Result: `LOTRNPCRespawnerScreen` (a creative player's right-click; kinds
    by entity id, ranges, cap, enemy blocking, home range, mounts, interval,
    player range; Destroy; `LOTRRespawnerPayloads`; the shared
    `LOTRIntSlider`); the respawner no longer breaks when struck, as in the
    original. Gollum's pack (`LOTRGollumMenu`/`Screen`, sneak-use by his
    master; `gollum.png`). The command sword's falling marker
    (`LOTRSwordCommandMarkerEntity`, client-only). A creative operator's
    clock on a hired unit names its owner. The worn plate's food pile and
    `LOTRPlateFallingInfo` (the pile lagging behind a jump), sharing
    `LOTRPlateRenderer.submitFood`. Reeds' lowest segment on solid ground
    takes `_lower` (a `lower` state on `LOTRReedBlock`; reeds already
    placed take it at their next neighbour update).
    Not here: the mob spawner screen -- the LOTR spawner was dropped as a
    vanilla duplicate (D2), and vanilla's has none; the bookshelf
    (excluded, user); the custom main menu, whose background is the map
    following a waypoint route (D13, tracked).
  - Left for their units: the map, fast travel and waypoints (D13);
    fellowships, the red book and mini-quests (D14); achievements, titles and
    shields and their notifications (D7, done); the branding iron (its item).
- [x] **D10 Dimension & world gen**: Middle-earth dimension, biome registry
  from `world/biome` + variants, genlayer → map-image-driven biome source,
  features (trees for saplings!), ores, `world/feature`. Large; plan it in its
  own session first and add sub-units here. **Comes after D11 and the GUIs
  (user: structures and UI before world gen).** Decided (user):
  - the dimension is 0-255 with sea level 62, as the original, so
    `LOTRChunkProvider`'s terrain ports exactly;
  - until the ring portal (D15), an op-only command travels to and from
    Middle-earth;
  - the "Middle-earth Classic" world type is ported later, as a late D10
    sub-unit, once the map-driven world works.

  **Plan** (2026-10-09, user: "Everything is on the table now ... You may
  start porting world gen and advancements when you need to"). The
  original: `LOTRWorldProviderMiddleEarth` / `LOTRWorldChunkManager` (the
  genlayer stack over `map/map.png`, one pixel 128 blocks, origin 810,730;
  biome variants from four more layers) / `LOTRChunkProvider` (1.7.10 octave
  noise, a 13x13 weighted sample of biome heights, roads and mountains
  flattening or raising it, then each biome's surface, caves, ravines,
  dwarven mines, Tauredain pyramids) and `populate` (lakes, the biome's
  decorator, animals, snow and ice). In 26.2: a datapack dimension
  (`lotr:middle_earth`, 0-255, sea level 62) whose chunk generator
  (`LOTRChunkGenerator`) runs the original's terrain and decoration itself
  and whose biome source reads the genlayers; the biomes as datapack JSON
  (hand-kept, written from the original's data by a script, since datagen
  launches the game) carrying temperature, rain and colours, the behaviour
  staying in Java (`LOTRBiome`). The 1.7.10 noise generators are ported
  exactly (`LOTRNoiseGeneratorOctaves`/`Improved`; the simplex Perlin on
  vanilla's `SimplexNoise` with a legacy random, the same algorithm).
  - [x] **D10a Terrain foundation**. *Result:* `common/world/noise`
    (1.7.10's octave noise exactly, its y-cell caching quirk included; the
    simplex Perlin on vanilla's `SimplexNoise`), `common/world/genlayer`
    (every layer but the Classic ones, D10k; `LOTRGenLayers` per thread),
    `LOTRWorldChunkManager`, `LOTRChunkGenerator` (generateTerrain,
    initializeHeightNoise, replaceBlocksForBiome, in fillFromNoise),
    `LOTRBiomeSource`, `LOTRWorldGen` (registration; the seed given as the
    level loads), `LOTRBiome` (with `generateBiomeTerrain`),
    `LOTRBiomeDecorator`'s settings, the variants, `LOTRTreeType` (types
    only; their trees D10d), `LOTRWorldGenBoulder`, `LOTRBiomes` (all 169
    from initBiomes, Utumno's D15). Every biome class exists with its
    original superclass; their constructors' data lines (blocks, variants,
    trees, decorator numbers, colours) and one-line overrides are ported,
    the rest of each (spawn lists, structures, ores, flowers, overrides
    such as Mordor's surface) is D10f, marked in each class. Data:
    `dimension/middle_earth.json`, `dimension_type/middle_earth.json`
    (0-255), 169 `worldgen/biome` JSONs, `biome.lotr.*` names from the
    original's lang. (`/lotrTravel [players]`, the op's way to and from
    Middle-earth until the Ring portal, went with D15.) The structures' `isSurfaceStatic` now also takes the
    biome's top and filler, as the original's did.
    **Fixed:** the source's zoom layer clamped every value to 0-255, which
    left random rivers out entirely and every place the first of its
    biome's variants; values now pass through, as the mod's layers meant.
    Kept: `LOTRGenLayerZoomVoronoi`'s first-cell read
    (`variants[k3 + xSizeZoom]`, where vanilla's is `(k3 + 1) * xSizeZoom`).
  - [x] **D10b Map features in the terrain**. *Result:* `LOTRMountains`
    (all 39, Mount Doom's lava crater), `LOTRFixedStructures` (the spawn,
    Utumno entrance and Mordor cherry tree points, `hasMapFeatures` from
    the config, the mountain-near and structure-near rules: a fixed
    structure or waypoint within 256 blocks, a road within 32),
    `LOTRRoadGenerator` (roads four deep by the biome's road type and
    repair, slabs on downslopes, bridges over water with edges, fences and
    pillars, flowers and hedges beside the flowered roads), all wired into
    `LOTRChunkGenerator` (roads flatten the noise, mountains raise it, lava
    fills the crater) and `LOTRWorldChunkManager` (no variant by a
    mountain, no random lake or river by a structure);
    `LOTRIsengardWallsStructure` and `LOTRRammasEchorStructure` (built by
    Nan Curunír's and the Pelennor's decorate, D10e/f; the Isengard
    ladders' `dz` from `centreX` kept as the original has it);
    `LOTRBiomeVariantStorage` (a chunk attachment, saved and synced to the
    players watching, as the original's chunk data and
    `LOTRPacketBiomeVariantsWatch`); `LOTRBiome`'s road and bridge types
    and its flower lists (`registerPlainsFlowers` and the rest). The
    Middle-earth Classic world type's lack of map features waits on D10k.
  - [x] **D10c Carvers and populate**. *Result:* `common/world/mapgen`:
    `LOTRMapGenBase` (1.7.10's MapGenBase seeding, eight chunks round),
    `LOTRMapGenCaves` (through the land's own blocks and water only, lava
    under y 10, one cave in five may break the surface but never under a
    road or village, the floor regrassed where it does; the dig a block
    above its row kept, as the original's index runs) and
    `LOTRMapGenRavine` (on 1.7.10's ravine roll; Gorgoroth riven with
    twenty tries a chunk, lava up to y 60 there), both carved into the
    chunk's terrain after its surface as provideChunk did;
    `LOTRWorldGenLakes` (1.7.10's WorldGenLakes, vanilla's LakeFeature
    being deprecated: lava lakes walled in stone, water lakes grassing
    their sunlit shores and freezing in the cold); populate in
    `applyBiomeDecoration` with the original's seeding -- a lake one chunk
    in four below y 60, a lava lake one in eight, then snow and ice over
    the chunk offset by eight (the vanilla biome's freezing and snowing,
    which are 1.7.10's, and the LOTR biome's snow line). The Mordor and
    Far Harad jungle shells' conditional lines (`isGorgoroth`, `isMuddy`)
    restored, which D10a's script had made unconditional. Waiting: the
    oceans' and tundra's own freezing and snow (LOTRWorldProvider, D10i);
    the decorator's place in populate (D10e), the mines' and pyramids'
    (D10h), the animals' (D12).
  - [x] **D10d Trees and features** (`world/feature`). *Result:* all 55 of
    the original's feature classes (`LOTRWorldGen*`, its names kept) on
    `LOTRFeature` (1.7.10's WorldGenerator/WorldGenAbstractTree calls on
    26.2 states; the leaves a feature places get their distance from the
    nearest log afterwards, as vanilla's TreeFeature does, today's leaves
    decaying by it), transliterated by script and finished by hand;
    `LOTRTreeType` with all 111 factories -- the mod's trees, its 1.7.10
    vanilla trees as today's vanilla configured trees (swamp oak, spruce,
    pine, mega spruce and pine, jungle, mega jungle, acacia, dark oak; the
    cloud forest's 30-high jungle giant on vanilla's mega jungle placer),
    the extreme mallorn and the mirk, red and green oaks on their D11
    structure ports, wrapped for their leaves. Saplings grow
    (`LOTRSaplingGrowth`, every sapling's growTree: 5 x 5 great mallorns
    on quendite grass, party trees, mallorn boughs from a cross, 2 x 2 to
    5 x 5 redwoods and dragonbloods, the large kinds one in ten), vanilla's
    six old saplings too, as LOTRVanillaSaplings grew them
    (`LOTRSaplingBlockMixin`). Structures' `placeTree`/`placeBiomeTree`
    grow their trees. Added with them: `TROLL_HOARD_ETTENMOORS` (the troll
    totem pieces in one Ettenmoors hoard in five), Mordor's
    `isSurfaceMordorBlock`. The structure bases are generators too.
  - [x] **D10e The decorator** (`LOTRBiomeDecorator.decorate`). *Result:*
    `decorate` whole, in the original's order and draws, called from
    `applyBiomeDecoration` with the biome at the chunk's corner plus
    sixteen: the default soils, ores and gems (`addDefaultOres`), the
    variant's own decoration (orchards), cobwebs and stalactites,
    quagmire, sand (white where set) and clay, surface gravel, the random
    structures (their per-chunk seed, none by a road or within 32 blocks
    of the origin), the three fixed easter eggs, trees (the variant's
    factor and trees, the biome's increase chance, the clusters), water
    willows, fallen leaves and bushes, logs, vines, flowers and double
    flowers, grasses and double grasses (`LOTRBiome.getRandomGrass` and
    the generator pickers), dead bushes, lily pads, mushrooms, cane,
    reeds and dried reeds, corn, cacti, melons, pumpkins, berry bushes,
    athelas, water and lava springs (Mordor's 50), orc dungeons, troll
    hoards and the variants' boulders. 1.7.10's own small generators the
    decorators used (WorldGenMinable, Flowers, TallGrass, DoublePlant,
    Reed, Pumpkin, Melon, Waterlily, Vines, Cactus, DeadBush) are
    `LOTRVanillaWorldGens`, as they placed. The marsh hut (map 1419, 1134,
    `LOTRMarshHutStructure`) and Gruk's house (989, 528,
    `LOTRGrukHouseStructure`) ported; the Ticket Booth placed at its spot.
    With the biomes in place, structures now use them: `isBiome` (the
    original's instanceof, subclasses included), `setBiomeTop`/`Filler`,
    and the biome's flowers and grasses for `plantFlower`,
    `plantTallGrass` and flower pots. *Divergences:* wild pumpkins are
    today's plain pumpkin (1.7.10's faced pumpkin is today's carved one;
    its facing draw is kept); the marsh hut's donkey is vanilla's and can
    be ridden (the original's was the mod's horse, unmountable); the
    easter eggs' animals have the most health today's attribute allows,
    not 1.0E8; Gruk's door sign reads "chlebový", which the original had
    garbled by a wrong encoding. *Changed with D10h:* the decoration runs
    as 1.7.10's populate ran, not in the chunk generator's feature step
    (`LOTRChunkPopulator`): a chunk is decorated once it and its
    neighbours east, south and south-east are loaded, in the level itself
    on the server's thread, a flag kept with the chunk once done. The
    feature step can write only one chunk out and crashes on reading
    further, which the original's structures do; the generators kept
    state as they worked, too (they are synchronized as well, in case).
  - [x] **D10f The biomes**, all 165 classes whole, converted from the
    original's sources by script and finished by hand: their blocks,
    variants, decorator settings, ores, random structures, villages and
    fixed settlements, flowers, colours, NPC and animal spawn lists
    (`LOTRSpawnList`, `LOTRBiomeSpawnList`, `LOTRSpawnEntry` -- the
    original's rabbit and fish, vanilla duplicates, are vanilla's rabbit and
    cod), invasions (`LOTRBiomeInvasionSpawns`), bandits, travelling
    traders, music regions (`LOTRMusicRegion`, data), achievements,
    waypoint regions, custom decoration and the 50 biomes' own terrain
    passes. The terrain passes swapped the biome's top and filler fields
    about the shared pass; that is now a pass with them given
    (`generateBiomeTerrain(.., top, filler)`, `generateMountainTerrain` too),
    and the two that changed shared state while decorating or laying
    terrain have hooks instead (Kanuka's `isPodzolEnabled`, Near Harad's
    `getGrassPerChunk`). Added for them: the eight structures only the
    biomes placed (small stone ruins, Gondor ruins with their two chest
    pools, Angmar hillman village, Near Harad desert camp, Dale village,
    Dorwinion camp, Moredain village and camp); `getRandomFlower` by
    variant again (Eriador's lavender, the roads' flowers); the decorator's
    `genTree` and biome's `getTreeGen`; the flower pots', biome
    flowers' and village paths' biome lookups. (Utumno's biome and the
    Forodwaith Utumno entrance: D15b; its lists: D15c.) The Tundra's grass colour
    and the savannah's F3 line (D10g); spawning by these lists (D12);
    conquest's effect on the lists (D12).
  - [x] **D10g Client**. *Result* (`client/world`):
    - Colours (`LOTRBiomeColoursClient`, `LOTRClientLevelTintMixin`): grass
      and leaves of the colour map at the biome's climate raised by the
      variant there (the biome's temperature, not 1.7.10's height-cooled
      one, as today's grass takes it), or the biome's own; the tundra's
      patchy browns; the water of every biome without its own colour shading
      north to south by the viewer's latitude, as the original's did, chunks
      drawn from then on taking it.
    - The air (`LOTREnvironmentClient`, `LOTREnvironmentProbeMixin`,
      `LOTRAtmosphericFogMixin`): the fog and clouds tinted by the viewer's
      biome (the original's blend range was only the viewer's own column at
      any usual render distance); the sky black while the scrap trader
      misbehaves; foggy biomes' close fog, and the fog thickening in rain
      ("New weather"), in the Misty Mountains' mist and near a wight, which
      greys the Barrow-downs' sky, clouds and fog (the Balrog's with
      Utumno). Today's fog is the base: the original's thickenings act on
      it as far as the render distance reaches. The sun's glare ("Sun
      flare"), the mountains' mist and a hunting wight's darkness on the
      screen.
    - The sky (`LOTRSkyRenderer`, `LOTRSkyRendererMixin`, "LOTR sky"): the
      mod's sun with its sunrise glow, the eight-phase moon by the Shire
      calendar, red in a lunar eclipse, a starry skybox from `sky/night`
      taken at dusk, Eärendil at dusk and dawn, none where a biome has no
      sky; the sunrise fan greener. Today's sky colour, disc and fan.
    - The clouds (`LOTRCloudRenderer`, "Cloud range"): two drifting sheets
      of the clouds texture, the day's wind and thickness, thinning at the
      range's edge (the original's fog there).
    - The aurora (`LOTRAuroraRenderer`, "Aurora"): the original's curtains,
      nights, colours and Utumno's red, drawn at the end of the sky brought
      in a twentieth of the way (it looks the same, and stays within reach).
    - Weather (`LOTRWeatherClient`, `LOTRWeatherEffectRendererMixin`): the
      mod's rain and snow ("New weather"), ash over Mordor (not Nurn or the
      Morgul Vale), Dagorlad and the Far Harad volcano, sandstorms over dry
      sand or gravel, snow everywhere at Christmas.
    - Sound and spray (`LOTRAmbienceClient`, `LOTRClientLevelSoundMixin`):
      the mod's rain and thunder, wind high up (lower in rain and
      sandstorms), the sea along the coasts with its waves (`lotr:wave`),
      the wights' and haunted lands' noises; Mirkwood's and the Morgul
      Vale's bubbles (`lotr:mirkwood_water`), the dead in the Dead Marshes'
      water (`LOTRDeadMarshFaceParticle`), spray where falling water meets
      still.
    - The F3 lines (`LOTRDebugEntryBiomeMixin`): the biome, its id and map
      colour, the variant and the chunks held, the savannah's HaradPopulated.
    - Also: XP orbs removed in Middle-earth without vanilla enchanting; the
      Rohan and Dor-en-Ernil horses (after D13d).
  - [x] **D10h Structures in the world**. *Result:* villages found and
    built as the original's were (`LOTRVillageGen`: fixed settlements at
    their waypoints, the grid, the position caches, the road, mountain and
    fixed-structure clearances, the biome and variant checks,
    `generateInChunk`), the ground flattened under flat villages in the
    terrain pass (`checkForVillages`, the world given by seed and chunk
    manager, there being no level yet), variants kept off fixed villages;
    the biomes' random structures and villages placed by the decorator; the
    dwarven mines and Tauredain pyramids as 1.7.10's MapGenStructures
    (`world/mapgen/structure`: its bounding box, component, start and map
    gen, the starts kept with the level; `LOTRMapGenDwarvenMine` and
    `LOTRMapGenTauredainPyramid` with their pieces), built in populate;
    the mines' chests filled as vanilla's chest filler filled them
    (`fillInventoryPlain`: no pouches, lore or modifiers, as the original).
  - [x] **D10i The dimension's rules** (all but the portal spawn point, which is D15's): ~~the day length and moon
    phases~~ (`data/lotr/world_clock/middle_earth.json`, `timeline/day.json`,
    `timeline/moon.json`: Middle-earth's own clock, LOTRTime, with a 48000-tick
    day -- vanilla's day timeline doubled, the 1.7.10 curve over
    LOTRTime.DAY_LENGTH -- and a moon phase a day over eight days, as the
    Shire date counted them, the slime chance with it; sleeping and /time
    work on it as on the overworld's; a world's date and clock may stand at
    different points of the eight, where the original took the phase from
    the date itself); ~~respawning in Middle-earth (the
    `MER*` config)~~ (`LOTRMiddleEarthRespawn`, `LOTRServerPlayerRespawnMixin`:
    who dies in Middle-earth comes back there -- at a bed there, else the
    spawn point -- moved 500-1500 blocks from where they fell when that is
    over the threshold away; Utumno's dead with D15), the portal spawn
    point (D15a: the Ring portal's place). (The lunar eclipse: D10g; the loading screen on
    entering: D13c.)
  - [x] **D10j The tracker's D10 items** (biome achievements, the biome
    pulls in NPC wandering, natural spawn checks, ImmuneToHeat, ...). *Result:*
    each people's pull to its lands and natural spawn rule as the original's
    (`LOTRNPCEntity.homeBiomePull`, `isAboveSeaOnTopBlock`, the elves'
    `canElfSpawnHere`, the dwarves' `canDwarfSpawnHere`, the orcs' dwarven
    top-block rule, the Ents', the Nurn slaves', the Ithilien rangers'); the
    trolls untroubled by the sun where hostiles walk by day; bounders hunting
    ruffians in the Shire; the Galadhrim defending mallorn and the Vintner
    Guards their vineyards; the corrupt mallorn calling Ents; the orc
    dungeons' orcs from the biome; the biome achievements, climbMistyMountains,
    enterMiddleEarth, growBaobab, rideGiraffeShire, rideBarrelMirkwood; the
    alignment HUD and compass only in Middle-earth (the biome name above
    it), the date only there; the quests' biome given; the Shire date turning
    with Middle-earth's own day; isFactionDimension. (Fast-travel regions
    unlocked by land: D13a; bounty help: after D13d.)
  - [x] **D10k-a The Middle-earth world type** (user: "select world type as
    Middle Earth, same as the og mod"). *Result:* "Middle-earth" among the
    world types at world creation (`data/lotr/worldgen/world_preset/middle_earth.json`,
    tagged `minecraft:normal`), its note "Spawn directly into Middle-earth"
    on the World Type button (`LOTRCreateWorldTabMixin`, as vanilla notes
    amplified). The overworld is vanilla's, as it was; each player is sent
    is made in Middle-earth, by its spawn point (`LOTRPrepareSpawnTaskMixin`:
    the original made them in the overworld and sent them on at login; here
    nothing of the overworld is ever loaded for them). A player saved in the
    overworld goes on once their client has loaded it (moved during the
    login itself, the overworld's chunks and creatures still in flight
    landed in the client's Middle-earth as blocks and mobs only it had)
    (`LOTRWorldTypeMiddleEarth`, `lotr:teleported_me`, the original's
    TeleportedME). 26.2 saves a world's dimensions but not its type's name, so
    the overworld's biome source is a pass-through wrapper
    (`LOTRWorldTypeBiomeSource`, `lotr:middle_earth_world_type`) that marks it.
    (With the Ring portal, D15a: such an arrival marks the Middle-earth
    portal made, so none is built.)
  - [x] **D10k-b Middle-earth Classic** world type. *Result:* "M.E. Classic"
    among the world types (`world_preset/middle_earth_classic.json`: the
    Middle-earth type's overworld, and Middle-earth's generator with
    `"classic": true`), spawning straight into Middle-earth like it; its
    biomes from the classic layers (`LOTRGenLayerClassicOcean`,
    `LOTRGenLayerClassicRemoveOcean` -- land at the middle, where one starts --
    and `LOTRGenLayerClassicBiomes`, the major biomes at random); and as the
    original, no map features (roads, mountains, fixed places), no fixed
    settlements, no areas of influence, and no map in the LOTR menu
    (`LOTRWorldGen.classic`, sent to a client as it joins). Conquest's own
    check comes with conquest.
- [x] **D11 Structures & villages** (`structure`, `structure2`, `village`,
  mapgen dwarven mines/tpyr). Ported before D10 (user): each structure is
  built and tested through the structure spawner item, as the original's
  could be; placing them in generated terrain comes with D10.
  Scope: 327 `structure2` classes (~53k lines), 30 older `structure` classes
  (~8k), 14 village generators (~4k), 75 `.strscan` scans, and the
  `LOTRStructures` registry (341 entries, each a structure-spawner subtype).
  - [x] **D11a Foundation.**
    - `LOTRLegacyBlocks`: the original's (block, metadata) pairs as port
      `BlockState`s -- built from `docs/parity/items_blocks.csv` for the
      mod's blocks and 1.7.10's ids for vanilla's, with per-shape metadata
      decoders (stairs, slabs, logs and pillars, doors, trapdoors, fence
      gates, torches, ladders, signs, beds, chests and furnaces, crops,
      colours). Every structure goes through it, so it is proven first.
    - `LOTRStructureBase2` (`LOTRWorldGenStructureBase2`): rotation, the
      bounding box, surface checks, block aliases, restriction flags, and
      the `place*` helpers (chests and their pools, barrels, mugs, plates,
      weapon racks, kebab stands, flower pots, signs, skulls, spawners,
      rugs, animal jars, the Ithildin door, leashes, armour -- on vanilla's
      armour stand, the mod's being a vanilla duplicate).
    - The `.strscan` loader (`LOTRStructureScan`) and `generateStrScan`.
    - The NPC respawner entity (`LOTREntityNPCRespawner`), which most
      inhabited structures place.
    - `LOTRStructures` and the structure spawner item: one item carrying
      the structure id, drawn in its two tint colours (the village kind
      with its own icon), a one-second cooldown, the `item.structureSpawner`
      sound, the "structures banned" level flag and per-player ban, and the
      spawn tab listing.
    - Proven on the hobbit structures (ids 1-8).
    - As built: `LOTRLegacyBlocks` (`lotr/legacy_blocks.tsv`, generated
      from the parity table with each old field's unlocalized name for the
      scans; 1.7.10's blocks through BlockStateData and the data fixers;
      orientation borrowed from the vanilla block of the same shape, with
      the mod's gate, mugs and weapon racks read directly) and
      `LOTRLegacyItems` (`lotr/legacy_items.tsv`; 1.7.10's items through
      ItemStackTheFlatteningFix and the fixers). `LOTRStructureBase2` turns
      only the kinds of block the original turned (`rotateMeta`), sets
      blocks without neighbour updates as the original did, then gives
      every block it set its shape from its neighbours so fences, walls
      and panes join (stairs stay straight, B17a). `LOTRStructureBase` is the older, unrotated
      base. `LOTRStructureScan` reads the 75 scans from
      `data/lotr/strscan/`. `LOTRNPCRespawnerEntity` and the
      `npc_respawner` item (creative); `LOTRStructures`;
      `LOTRStructureSpawnerItem` (one item, `lotr:structure_id`, tinted and
      switched to the village icon in its items json by
      `lotr:structure_spawner` and `lotr:village_structure`); the ban flag
      (`LOTRLevelData` "StructuresBanned"), the per-player ban attachment,
      /banStructures and /allowStructures; `LOTRChestContents.Pool` now
      carries the original's item counts and `fillChest`; `LOTRFoods`'s
      plate and placeable-drink pickers; the structure names in lang
      (`lotr.structure.<Name>`); the spawn tab lists the spawners and takes
      the Ent's egg as its icon again.
    - The structures themselves are transliterated from the original by a
      script (block and item references, entities, math) and finished by
      hand.
    - [x] The spawner chests (`LOTRSpawnerChests`): each is placed as the
      chest it looked like, with its creature kept as a block-entity
      attachment; opened (it lets the creature out instead of opening) or
      broken by a player, out it comes, a pyramid wraith with four desert
      scorpions and lightning. One broken by anything but a player keeps it.
  - [x] **D11b Older structures** (`structure/`, `LOTRWorldGenStructureBase`)
    that the registry still lists, alongside the faction that owns them
    (ported with each group in D11c; every registry entry now has its structure).
  - [x] **D11c onward, one group per unit, in the NPC order:** Shire
    (done in D11a: hole, tavern, picnic bench, windmill, farm, hay bales,
    house, burrow), ~~Bree~~ (ids 20-39, 42-43), ~~Rangers, Barrow-downs and
    the ruins~~ (ids 80-93, 95, with the camp, tent and stone-ruin bases); ~~the elves (High Elves,
    Rivendell, Galadhrim, Wood-elves, Dorwinion)~~ (ids 60-71, 200-204, 280-282, 700-706; with them
    the Gondor structure base and bath, and three tree generators the elves build in -- the
    extreme mallorn, the mirk-oak and the web of Ungoliant -- on the older base, ready for D10); ~~dwarves and Dale~~ (ids 50-52, 240-245, 260-265); ~~Rohan~~ (ids 300-322, 351; with Gondor's barn, which Rohan's is built on);
    ~~Gondor and its fiefs~~ (ids 400-433, 450, 452, 500-562; the town trees and Ithilien hideout oak grow since D10d; the Smithy's four absolute-coordinate metadata calls, which only ever touched bedrock near the world origin, are left out with a note); ~~Mordor, Dol Guldur, Uruks, Angmar, Gundabad and
    the half-trolls~~ (ids 120-123, 140-145, 160-162, 220-225, 350-354, 600-605, 650-651, 670, 1700-1701; with them the Mordor orc slaver and the Nurn slaves the slaver tower and Nurn farms need; the orc dungeon's orcs from the biome's spawn list wait on D10 and it spawns its Gundabad fallback until then); ~~Dunland~~ (ids 380-383); ~~Near Harad (Southron, Umbar, Corsairs,
    Harnedor, nomads, Gulf)~~ (ids 1000-1263; the town trees and the Corsair cove's palm grow since D10d, and the town flowers wait on the biomes' flowers, as elsewhere); ~~Rhûn~~ (ids 750-777; the village farms' orchard trees grow since D10d); ~~Far Harad (Moredain, Tauredain)~~ (ids 1500-1559; with the original's maze generator for the Tauredain pyramid; the village trees grow since D10d); ~~the hidden Ticket Booth~~ (id 1994, on the Easterling town base; placed at its fixed spot on the map, map image 1583, 2527, since D10e).
  - [x] **D11 villages** (`village/`, `LOTRVillageGen` and the twelve
    peoples'), each spawnable from its structure-spawner subtype.
    *Result:* `common/world/village/`: `LOTRVillageGen` (layout, the
    rotation and relative/world coordinates, the seeded random per village
    and per spot, paths with their slab steps, each structure built on the
    surface above 62) and `LocationInfo`; the eleven generators (Bree,
    Dúnedain, Gondor and its fiefs, Rohan, Rhûn, Harnedor, Southron, Umbar,
    nomads, Gulf, Tauredain); the 47 village spawners (`registerVillage`,
    turned to face the player); `LOTRRoadType` (`common/world/map/`) for the
    paths; the twenty walls, palisades, fences and gates only villages place,
    and `LOTRNPCRespawnerStructure`. The Gondor villages' biome road is
    Dor-en-Ernil's own or Gondor's mixed one. Village buildings get the same
    shape pass as spawned structures.
  - Left for D10: placing any of it in generated terrain (biome decorators'
    structure chances, fixed structures, the village position caches), the
    dwarven mines and Tauredain pyramids (`mapgen`), and conquest.
  - Banners among the structures are placed since D4c.
- [x] **D12 NPC spawning, invasions, spawn damping** (extend `LOTRInvasions`). *Result:*
  `LOTRSpawnerNPCs`, `LOTRSpawnerAnimals` (with the world-generation packs), the creature kinds
  and their caps (`LOTRCreatureType`; the LOTRAmbient kind counted by `LOTRAmbientCreature` and
  vanilla's rabbit, which despawns when the LOTR spawner made it), `LOTRSpawnDamping` and
  /spawnDamping; vanilla's natural spawning off in Middle-earth; `LOTREventSpawner`: travelling
  traders, bandits, invasions, Gollum, the Grey Wanderer; `LOTRInvasionSpawnerEntity`, its bar
  and spinning icon, /invasion, defeatInvasion; the warhorns (`LOTRWarhornItem`, the captains'
  reward slot, the pyramids' chest pools). Waiting: conquest (with D14's conquest work).
- [x] **D13 Map & waypoints / fast travel** (map GUI, `world/map`; its two
  keys, Map Teleport M and Fast Travel F, are registered already in
  `LOTRKeyBindings` for the map screen to read). Waits
  on D10: the map places the player, waypoints and travel by Middle-earth's
  own coordinates, which mean nothing until its dimension exists. (The
  waypoints and roads as data, and the map drawing, came with the main
  menu.)
  - [x] **D13a Waypoints and fast travel.** *Result:* `LOTRAbstractWaypoint`
    (with the map's lock states); `LOTRWaypoint` unlocked by region and
    alignment (`hasPlayerUnlocked`, `isCompatibleAlignment`), its region
    unlocked on entering one of its lands (runAchievementChecks);
    `LOTRPlayerWaypoints` (`lotr:waypoints`: "UnlockedFTRegions", "WPUses",
    "LastWP", synced to the player); `LOTRFastTravel` (`lotr:fast_travel`:
    "FTSince", "MountUUID", "MountUUIDTime", "LastOnlineTime"): the clock
    and its updates every quarter second, the wait by uses and distance
    (getWaypointFTTime), the request (LOTRPacketFastTravel: unlocked, the
    wait passed, not under attack, not in bed), the ten-second countdown and
    its messages, stopped by walking, jumping or moving on foot
    (`LOTRServerGamePacketListenerMixin`) or a bandit's theft, the bounce
    through the client, the journey with the mount (ridden again half a
    second later), following hired units, Gollum, pets and led animals, the
    offline clock on multiplayer servers; the cooldowns in the level data
    ("WpCdMax", "WpCdMin"); /wpCooldown, /fastTravelClock, /lotrWaypoints;
    the client's clock and cooldowns (`LOTRClientFastTravel`). Waiting:
    conquest's unlocking of enemy waypoints (with conquest).
  - [x] **D13b Custom waypoints.** *Result:* `LOTRCustomWaypoint` (made where
    the player stands, renamed, deleted, shared with fellowships, a safe
    landing found when its spot has changed); `LOTRCustomWaypoints`, kept
    for the whole world like the fellowships, since sharing reads fellows
    who may be away ("CustomWaypoints", "NextCWPID", "CWPUses",
    "CWPSharedUnlocked", "CWPSharedHidden", "CWPSharedUses" per player): five
    and one per five achievements, the config's lowest height, banner
    protection's refusal sent to the map; a fellow's shared waypoints
    unlocked within a thousand blocks, hideable; sharing worked out from the
    fellowships when sent rather than cached (the original's copies);
    leaving a fellowship unshares one's waypoints from it; the optional
    log (`lotr_cwp_logs`); the client's copy (`LOTRClientCustomWaypoints`).
    Fixed: the original's server let one waypoint past the limit (<=).
  - [x] **D13c The map renderer.** *Result:* `client/map/LOTRMapRenderer`
    (LOTRGuiRendererMap and LOTRGuiMap's drawing: the map clipped to its
    image, Meneltarma under the sea until `enterMeneltarma`, the overlay,
    the sepia and OSRS oceans, roads and their names, waypoints by kind and
    lock with their names and fading, `LOTRMapLabels`, vignettes, the
    smoothed sprites), used by the main menu; the loading screen on
    entering Middle-earth (`LOTRLevelLoadingScreenMixin`, LOTRGuiDownloadTerrain);
    the journey (`LOTRFastTravelScreen`, LOTRGuiFastTravel, with the
    `lotr:event.fast_travel` sound and the fastTravel speech bank), opened by
    the server's `ScreenPayload`. The original made no sepia image (its
    generation was commented out), so the sepia map is the map on a sepia
    sea, as it was. (Utumno's loading screen: D15b.)
  - [x] **D13d The map screen.** *Result:* `LOTRMapScreen` (LOTRGuiMap):
    fullscreen or windowed, dragged, moved by the movement and arrow keys,
    zoomed by wheel or widget; roads, players' faces (the server's
    `LOTRMapPlayerData.LocationsPayload` each second: those not hiding, fellows
    in a fellowship showing members, all to an operator in creative, never an
    `/opHideMap` operator to a non-operator, `forceMapLocations`), the
    mini-quest givers, waypoints and labels; the selected waypoint's fast
    travel (F) or what it waits on; the biome and coordinates under the
    pointer and the operators' teleport there (M, `TeleportPayload`, run as
    /tp); the custom waypoint overlays (create, rename, delete, share with
    fellowships and unshare, hide and unhide shared ones, banner
    protection's refusal); the widgets and their tooltips; the toggles kept
    by the server (`lotr:map_options`: "HideOnMap", "AdminHideMap", "ShowWP",
    "ShowCWP", "ShowHiddenSWP"); the areas of influence from the factions
    screen, and the faction's map on its front page; the Options screen's
    Show Map Location; the menu's map icon and the welcome quest's map stage
    (`VIEW_MAP`); the Fertile Valley's Shamiir lore ("CommemorateEmpressShamiir"
    in the level data, sent on joining). Divergences: the operator question
    for the teleport line (LOTRPacketIsOpRequest) is asked at most once a
    tick rather than every frame; the toggles travel in their own packet
    rather than with LOTRPacketClientInfo. Waiting: the conquest grid and the
    conquest unlocking of enemy waypoints (with conquest).
  - [x] **Bounty help** (after D13d). *Result:* `LOTRNPCQuestInfo.interact`
    as the original's: with nothing else to say, one time in three, an NPC
    whose kind has bounty-help speech (`getBountyHelpSpeechDir` on the 37
    classes that had it; the wicked dwarf none) tells a player hunting one of
    its people's bounties where the target was last seen -- the biome, or the
    waypoint last travelled to (`_bountyHelp_biome` / `_bountyHelp_wp`). The
    ruffian spy answers for any faction's bounty, paid with coins, gold,
    silver, a gem or a ring in hand, one of which he takes.
    `LOTRLastKnownLocation`: the Middle-earth biome a player was last in
    (`lotr:last_biome`, "LastBiome", looked at every five seconds), and for an
    absent target both are read from their player file.
- [x] **D14 Quests, fellowships, mini-quests, Grey Wanderer.** Everything
  unblocked is done; conquest, the Grey Wanderer's natural arrival, and the
  quest and fellowship features that use the map wait on D10/D12/D13
  (tracked). Split:
  - [x] **D14a Fellowships** (`common/fellowship`, user: "do what is
    unblocked in D14"):
    - `LOTRFellowship` (saved by the original's keys) and `LOTRFellowships`,
      one saved-data file for the world (`lotr:fellowships`) holding every
      fellowship, each player's invitations and their /fmsg binding. These
      were LOTRPlayerData fields, but a fellowship's members and invitees
      are usually offline, which per-player attachments cannot reach; each
      player's fellowships follow from the fellowships' member lists.
    - Every rule of LOTRPlayerData's fellowship methods: create (the
      config switch; one led fellowship, `getMaxLeadingFellowships`'s
      +1 per 20 achievements, D7c), invite / accept (the size limit,
      DISBANDED / TOO_LARGE / NONEXISTENT answers) / reject, leave,
      disband, remove, transfer, op/deop, rename, icon from the hand, the
      PVP / hired-FF / map-show toggles, each with its notification (chat
      and a corner toast, `LOTRFellowshipToast`).
    - Packets (`LOTRFellowshipPayloads`): a fellowship is sent whole to its
      online members when it changes, in place of the original's partial
      updates; members' names, and titles (an absent player's from their
      player file); the client's copy is `LOTRClientFellowships`.
    - `LOTRFellowshipsScreen` (LOTRGuiFellowships) from the LOTR menu;
      `/fellowship` (admins) and `/fmsg` (`LOTRFellowshipCommands`), names
      in quotes; fellows' PVP and hired-unit friendly fire
      (`LOTRAttackRules`; the original's siege mode, only ever set by other
      mods' messages, is never on); banners' fellowship whitelist lines;
      beacons given to a fellowship (its id, "BeaconFellowship") telling its
      members when lit or quenched -- the port's earlier
      `BeaconFellowshipName` text is no longer read; a fellow's alignment
      shown even when hidden and fellows' health bars; a title change shown
      to fellows.
    - (Members shown on the map and custom waypoints shared to a
      fellowship: D13b/D13d.)
  - [x] **D14b Mini-quests** (`common/quest`, user: "Go ahead with D14b"):
    - `LOTRMiniQuest` and its kinds -- collect, kill entity / faction,
      pickpocket (`IPickpocketable`, the Bree-men and Bree-hobbits with
      `BREE_PICKPOCKET`), bounty (`LOTRFactionBounties`, `lotr:faction_bounties`)
      and the Grey Wanderer's welcome -- saved by the original's keys
      (items by codec, a kill kind by its entity id); `MiniQuestSelector`.
      The retrieve quest is left out: the original never registered it.
    - `LOTRMiniQuestFactory`: all 38 groups and their 1,037 quests,
      generated from the original's (items through the legacy tables,
      1.7.10's vanilla items by hand), their lore, reward and hiring
      overrides and speech groups. Divergence (surfaced): the original
      meant a quest's kind to be picked by weight (collect 10, pickpocket
      6, kill 8, bounty 4) but its loop never stopped, so the last kind in
      its map always won; the port picks by weight. Kept as the original
      had it: the nomads' "camel carpets" ask for white carpet (the colour
      was passed as the stack size). The corsairs' chests-of-loot quest and
      the 1-in-10 reward pouch came with the pouches (below).
    - Each player's quests (`LOTRMiniQuests`, saved data
      `lotr:miniquests`, as quests fail and bounties land while their
      players are away): in hand, done, the count done, bounties done,
      the quest followed, the factions newly bountying them (told on their
      next tick); packets for each change, a full sync on joining.
    - NPCs (`LOTRNPCQuestInfo`, saved as "MQOffer", "MQOfferTime",
      "MQSpecificOffers", "ActiveQuestPlayers"): an offer one tick in 20000
      (the Gondor renegade at +50 and the Rohan shieldmaiden at +150, one
      in 4000), held a day; interaction (a quest elsewhere that wants this
      NPC, its quest in hand, its offer, or "too many"); the quest failing
      at its death; the NPC kept from despawning and standing still while
      read; the offer marker sent to watchers; orcs not skirmishing while
      someone is on their quest; every quest-giving NPC's `createMiniQuest`
      (the Dúnedain's 1-in-8 Arnor relic, the Gondor soldier's 1-in-8
      renegade hunt; the wicked dwarf none); the ruffians' Isengard colour;
      Gandalf's welcome offered to a player who has never had it.
    - Stolen goods refused by coins, the coin exchange and traders, with
      their tooltip; the pickpocket, pickpocket-fail and angry particles;
      kills counted for quests, and a slain player's bounty quests; the
      faction screen's quest counts (`LOTRFactionData.completeMiniQuest`).
    - Client: `LOTRClientMiniQuests`; the offer screen
      (`LOTRMiniQuestOfferScreen`, the NPC's talking head through
      `LOTRNPCHeadRenderer`); the red book (`LOTRRedBookItem`,
      `LOTRRedBookScreen`, `LOTRTextBody`); the tracker
      (`LOTRMiniQuestTrackerHud`); the red book and offer marks over NPCs
      (`LOTRNPCQuestRendering`); the menu key opening the factions while
      the welcome asks for them; the four alignment-cycling keys (arrow
      keys), and the events of opening the factions and cycling.
    - Divergences (surfaced): `LOTRTextBody` counts every part's lines (the
      original counted only the last part's, so the diary never scrolled);
      a player newly in sight of an NPC is always told whether it offers
      them a quest.
    - Also fixed on the way: the falling leaves were cut from
      `misc/particles.png`; the original drew them from `particles2.png`.
    - Since done: the biome a quest was given in and the Shire calendar's
      daily advance (D10j); the bounty help (after D13d). Not ported:
      mini-quests paused during a siege, which nothing starts. (The quest
      achievements: D7c.)
  - [x] **Pouches** (user, after D14b: "Port the pouches and drop chances";
    they had been excluded):
    - `LOTRPouchItem`: three items for the three sizes (9, 18, 27 slots;
      legacy `pouch` 0-2), one to a stack. Goods in vanilla's container
      contents (hidden from the tooltip, which counts used slots), colour in
      vanilla's dyed colour (the original's brown undyed), name in the
      custom name. Washed in a cauldron (`#cauldron_can_remove_dye`).
    - `LOTRPouchMenu` / `LOTRPouchScreen` (renamed as typed, the pouch held
      fast while open, no pouch in a pouch); used on a chest, the mod's
      chests, the ender chest (nothing solid on it) or a chest minecart:
      `LOTRChestWithPouchMenu` / `LOTRChestWithPouchScreen` (not a spawner
      chest still holding its creature); the open-pouch icon
      (`lotr:pouch_open`).
    - Picked-up goods go first into pouches already holding the like
      (`LOTRItemEntityMixin`); the restock button on container screens
      (`LOTRPouchRestockButton`, top left on the anvils', beside the barrel's).
    - `LOTRPouchRecipe`: combining pouches (up to a large one's slots, goods
      kept) and dyeing, anywhere; at every faction table (`faction_pouch`,
      27 tables) a single pouch takes the faction's colour.
    - Drop chances: a player's NPC kill, 1 in 60, leaves its drops in a
      random pouch (6/3/1 in 10 small/medium/large, half in the faction's
      colour), its inventories' goods never pouched; chest pools with
      pouches, 1 in 50 a random pouch (before the 1 in 50 scroll); a
      mini-quest reward, 1 in 10, in a pouch (lore books and scrolls too);
      the Grey Wanderer's three small pouches at the welcome's thirteenth
      stage, once per player ("Pouches"); the corsairs' "collectChests"
      asks for 3-5 small pouches. Bandits steal pouches after weapons and
      tools; the Near Harad and nomad merchants hold a small one; the Dale
      cracker refuses them.
    - Divergence (surfaced): dye colours are today's vanilla dye colours,
      not 1.7.10's fleece colours.
    - Waiting: the fishing treasure's pouches (20/10/5, with the
      Middle-earth fish hook, D3/D10). (`getPouch`: D7c.)
- [x] **D15 Portals**: elven/morgul/utumno portals, Utumno dimension.
  - [x] **D15a The Ring portal and the built portals.** *Result:* a gold ring
    burning in the overworld near a player (once in a world) blasts out the
    Ring portal (`LOTRPortalEntity`, "portal"; `LOTRPortalRenderer`, its
    ring and writing), which grows for six seconds and takes whoever touches
    it -- and, grown, any creature -- between the overworld and Middle-earth
    (`LOTRTeleporter`: into Middle-earth at (0, 0), where the first comer
    raises its twin and fixes Middle-earth's spawn point; out at the
    overworld portal's place). The elven portal (an elanor or niphredil
    dropped into a quendite-ringed pool by a friend of Lothlórien or the High
    Elves) and the Morgul portal (a bone into a gulduril-pillared lava pit by
    a servant of Mordor, Angmar or Dol Guldur): `LOTRElvenPortalBlock`,
    `LOTRMorgulPortalBlock`, `LOTRPortalBlockEntity` (gone when its portal is
    broken), `LOTRPortalTeleporter` (to the nearest such portal in 128 blocks,
    else one built), their renderers (the end portal's drawing over the
    elven textures; the Morgul glow), the burning of the unfriendly, the
    achievements, the screen overlays and trigger sound (`LOTRPortalsClient`),
    `enablePortals`. Level data `MadePortal`, `MadeMiddlePortal`,
    `OverworldX/Y/Z`. The world type's first sending marks the Middle-earth
    portal made. `/lotrTravel` is gone.
    - Divergences (surfaced): a built portal's wait is the nether portal's
      (the game rules; 80 ticks, as 1.7.10's); the standing-portal search
      uses points of interest (`lotr:elven_portal`, `lotr:morgul_portal`),
      not a block-by-block scan, and the original's cache of found portals
      is left out; the client is not sent the Ring portal's place
      (`LOTRPacketPortalPos`), which in 1.7.10 only pointed the client's
      compass, since 26.2's compass does not follow a mod dimension's spawn.
    - As this fork's original: the Ring portal takes a player across at a
      touch, even while growing (its 100-tick wait was left commented out),
      and its overlay shows only while one stands in it.
  - [x] **D15b Utumno.** *Result:* the dimension `lotr:utumno`
    (`dimension_type/utumno.json`: no sky or sky light, a ceiling, fixed
    time, beds exploding; one biome, `lotr:utumno`, `LOTRUtumnoBiome`),
    built by `LOTRUtumnoChunkGenerator` from `LOTRUtumnoLevel.generateTerrain`
    (the three levels and their corridors, as the original wrote them, each
    column's x and z the other way about) and `LOTRMapGenCavesUtumno`, and
    decorated by `LOTRChunkPopulator` (shafts, pits, bridges, stairs,
    pillars, altars, barred fires, stalactites, skulls); its NPC spawning
    while a player is there (the lists: D15c). The entrance in the
    Forodwaith (`LOTRUtumnoEntranceStructure`, `utumno_brick_entrance`,
    `LOTRUtumnoPortalBlock` with its block entity and renderer, the
    warning message); `LOTRUtumnoTeleporter`; the return portal
    (`LOTRUtumnoReturnPortalBlock`, its column of light and renderer, the
    altars fed by kills with their particles, `lotr:utumno_kill`, the
    `leaveUtumno` achievement); `LOTRUtumno`: water freezing on the ice
    level and boiling on the fire level (ice set down and buckets emptied
    there too), the brick mined only with the Pickaxe of the Underworld and
    not between the levels, `disableEnderChestsUtumno`, no bane progress;
    the keys (`LOTRUtumnoKeyItem`) cutting the stair down; the drops;
    respawning in Middle-earth by the entrance; the enter achievements; the
    scrap trader's Utumno side; the dimension in `LOTRDimension`, factions,
    the menu's title and the factions screen. Client (`LOTRUtumnoClient`):
    the fog in each level's colour, brightening down the fire level, and
    thick; the camera rolling over in the return portal and the player held
    in it; the loading screen; the ambience.
    - Fixed (surfaced): the original's per-tick freezing and boiling of
      water near players had been moved into the Utumno portal's collision,
      where it ran once, in Middle-earth, at the arrival's coordinates; it
      is back in the tick, in Utumno. The keys and their parts stack to
      one, as the original's item did (they stacked to 64).
    - Divergences (surfaced): Utumno's light curve (1.7.10's
      brightness-to-the-fourth table) is today's darkest ambient light
      instead; the fire level's fog brightening is applied to the fog
      colour rather than after vanilla's final adjustments; Utumno has no
      F3 biome line of the mod's own.
  - [x] **D15c Utumno's creatures.** *Result* (`npc/utumno/`): the Utumno
    orc and orc archer (man-sized, Utumno arms and armour, deeper-voiced,
    one in five with an Elvish name), the four Utumno wargs (40 strong,
    never ridden by players, ridden by Utumno's orcs; the ice warg's bite
    frosts the sight and slows, the fire warg burns and sets alight), the
    ice spider (four sizes, slowing venom, frost), the Utumno troll (x1.5,
    hitting for 7, shattering in the sun) and snow-troll, the tormented elf
    (silent, Utumno arms, glowing eyes), and the Balrog (`LOTRBalrogEntity`:
    300 strong and healing, hurling what it strikes, wreathed in fire that
    spreads about it and burns through Utumno's softer rock, charging from
    afar, `LOTRBalrogChargeGoal`; its fires go out at its death; coal and
    the Flame of Udûn; `LOTRBalrogModel`/`LOTRBalrogRenderer` with its
    sliding fire, bright skin and the "Balrog Wings" option). Their spawn
    lists (each level's and the guests'), spawn eggs, names, kill
    achievements, the orc/warg/troll/elf/arthropod tags (banes), Gandalf
    hunting Balrogs, and the fog closing in near a Balrog.
    - Divergence (surfaced): the Balrog's held weapon is drawn in today's
      third-person hand pose after the original's own arm offsets; its bright
      skin is drawn translucent at full light.

- [x] **D16 Remaining GUIs, commands, particles/fx, sounds, drunken speech.**
  - [x] **The mod's music** (`LOTRMusic`, `LOTRMusicTicker`, `LOTRMusicTrack`,
    `LOTRRegionTrackPool`/`LOTRTrackSorter`, `LOTRTrackRegionInfo`,
    `LOTRMusicCategory`): `client/sound`. Music packs (.zip with "music.json",
    tracks in "assets/lotrmusic") read from ".minecraft/lotrmusic" as the resources
    load, the readme written there from `assets/lotr/music/readme.txt` (copied); a
    track of the player's region and subregion (the biome's `getBiomeMusic`), by
    day, night or underground, after the config's intervals, the menu's on the menu;
    vanilla's music silenced in Middle-earth and Utumno while there are tracks, and
    on the menu while there are menu tracks (`LOTRMusicManagerMixin`); "Display music
    track" fades the title and authors in the corner ("lotr.music.nowPlaying" added).
    Port: each track is a sound of its own streamed from its pack
    (`LOTRSoundBufferLibraryMixin`), not a registered sound in a resource domain, so
    a pack's filenames need not be valid ids.
  - [x] **Inventory coin counts** (LOTRGuiHandler, `displayCoinCounts`):
    `client/gui/LOTRCoinCountDisplay` -- beside each inventory of a container screen,
    level with its top row, a silver coin and its coins' worth (stolen ones too,
    `LOTRCoins.getContainerValue`) on a fading shadow; not crafting results, the coin
    exchange's slots, or creative tabs but the inventory. Kept modern: placed from the
    screen's own left edge (`leftPos`), which 26.2 no longer moves for potion effects.
  - [x] **Commands** (`LOTRMiscCommands`): `/pledgeCooldown`, `/lotrEnchant`
    (the modifiers; `add`/`remove`/`clear`, suggesting what fits the held
    item), `/lotrDate get|set|add` (the new date shown to everyone fading in
    and out, `LOTRDateHud`, which is also where the client now hears the
    date at all). Not ported: `/lotr_summon` (only offered the 1.7.10 entity
    names to `/summon`, which today takes `lotr:` ids itself) and
    `/strscan` (the authors' scan recorder, in 1.7.10 block ids). Since:
    `/invasion`, `/spawnDamping` (D12), `/conquest` (D17a), and `/lotr_time`
    (LOTRCommandTime: Middle-earth's clock, `lotr:middle_earth`, set to day, night or
    a tick count, or advanced, wherever it is run; vanilla's /time sets the clock of
    the dimension it is run in, as LOTRCommandTimeVanilla kept /time off Middle-earth). (`/opHideMap`, `/fastTravelClock`,
    `/wpCooldown`, `/lotrWaypoints`: D13.)

- [x] **D17 Conquest** (user, 2026-10-11: next after Track W). The original's
  `LOTRConquestGrid`/`LOTRConquestZone` and everything waiting on them.
  - [x] **D17a Server core**: the zones (8 map pixels a side, the strengths
    decaying after an hour's grace) kept as `SavedData` under the original's
    keys; `ConqRate` in the level data and `/conquest`; conquest from kills
    (`onConquestKill`, radial over 3.5 zones, cleansing an enemy's first) and
    from a defeated invasion (`givePureConquestBonus`); the faction data's
    `Conquest`; the "Conquest Kills" option (`ConquestKills`); spawning by
    conquest (`getEffectiveConquestStrength`); enemy waypoints unlocked by
    conquest; the conquest notification and the alignment popup's conquest line.
    *Result:* `world/map/LOTRConquestZone` and `LOTRConquestGrid` (the SavedData
    "lotr:conquest_zones", each zone under "X", "Z", "Time", "<faction>_str"; the
    `conquest_kills` attachment; the notification payload), `LOTRConquestCommand`,
    `LOTRLevelData` "ConqRate", `LOTRPlayerAlignments.addAlignment`/
    `givePureConquestBonus`, `LOTRInvasionSpawnerEntity.endInvasion`,
    `LOTRBiomeSpawnList.getEffectiveConquestStrength`, `LOTRWaypoint` (500 conquest
    opens an enemy waypoint in land the faction's conquest counts in), the Options
    button, `client/LOTRConquestToast`, and the map's "You can unlock it through
    conquest" line. Divergence: the client learns its conquest-opened waypoints from
    the server (`conquest_waypoints`, every two seconds) -- in 1.7.10 a client away
    from the server read empty zones and showed them locked.
  - [x] **D17b Conquest map**: the grid sent on request
    (`LOTRPacketConquestGrid`/`GridRequest`), the map screen's conquest view
    (`setConquestGrid`, the Table of Command opening it), `factionConquest`,
    `mapLabelsConquest`.
    *Result:* `LOTRConquestGrid` `GridRequestPayload`/`GridPayload` (only the zones
    where the faction still holds strength, as the original sent) and
    `OpenMapPayload`; `sendConquestGridTo` earns `factionConquest` for one's own
    faction; `LOTRTableOfCommandBlock` opens it (right-click, not sneaking, with
    conquest on); `client/map/LOTRClientConquest`; `LOTRMapScreen.setConquestGrid`
    (the 400x240 sepia map in the faction-tinted frame, `map/conquest.png` copied
    from the original; the zones red by strength against the strongest in view,
    striped where they only aid allies, grey where they do nothing; the zone under
    the mouse ringed with its strength; the strength key; the title; the region
    button and faction scroll bar; the waiting, unpledged and need-rank messages;
    its own labels toggle, `mapLabelsConquest`).
  - [x] **D17c The Table of Command's map and squadron screens** (with D16).
    *Result:* the squadron screen was already in (G2, `LOTRSquadronItemScreen`);
    `client/render/LOTRTableOfCommandRenderer` draws the map on the table's top
    (LOTRRenderCommandTable: 400 map pixels across times two to the table's zoom,
    centred on the table and kept within the map, the overlay, the compass, the red
    and black edges, Meneltarma sunk until seen). Its map on the inventory item is
    tracked under D16.

## Track E — Whole-mod audit: every system checked, fixed, verified and cleaned

(Planned 2026-10-27, revised the same day at the user's request: "The audit must cover
all systems. It must also give me a way to check the systems for bugs and verify that it
works. The audit should also cleanup the code that it is working on to make it more human
readable. It should correct the comments in the code as well.")

Tracks B and C audited the port package by package as it grew; Track E audits the
finished port **system by system**, every system, and leaves behind for each one
(1) the fixes, (2) a way to check it — GameTests the user runs plus a play-test list —
and (3) code that a person can read, with comments that are true.

### How every E unit runs (the unit procedure)
1. **Read first**: the standing rules, the *Divergence register* (E0b) and the unit's rows
   in the *Hub map* (E0c) — the methods of the original's central classes
   (`LOTREventHandler`, the tick handlers, `LOTRPlayerData`, ...) that belong to this system.
2. **Audit, exhaustively**: every original class, method and data file of the system
   against its port counterpart — conditions, numbers, order, side (client/server), NBT
   keys, names (lang, registry ids) — plus the hub-map rows. Static comparisons may use
   throw-away scripts in the scratchpad (the `tools/` folder stays gone, C6).
3. **Fix** every divergence and bug found in the system. What cannot be ported yet goes on
   the Deferred-port tracker; what belongs to another system goes to that unit's
   *Findings* line in the backlog.
4. **Readability pass** over every file the unit audited (behaviour-neutral, see the rules
   below). The user asked for this, so within Track E it is applied, not only suggested.
5. **Comment pass** over the same files: every comment checked against the code as it now
   stands — wrong ones corrected, stale or noisy ones (debugging narrative, notes to the
   user, claims a fix disproved, rationale repeated across files) removed; ones naming the
   original class/method mirrored, a modern-API constraint, or a register entry kept.
   Public classes get a short header naming the original class(es) they port.
6. **Optimization pass** (user, 2026-10-29) over the same files: what runs often (tick and
   event handlers, spawning, world gen, rendering, block-entity ticks, packets) made cheaper
   without changing behaviour -- no per-tick allocation or registry/world scans that a cached
   value or a narrower query replaces, no work repeated each call that can be done once,
   payloads sending only what the client reads. Old saves are not a constraint: 1.7.10 worlds
   will never load in the port, so no migration code or legacy fallbacks that make the code
   more complicated or slower.
7. **Verification**: add the system's GameTests (E0d) and
   its section to `PLAYTEST.md` (E0e).
8. **Result line**: fixes (with the original's behaviour), new register entries, values
   kept modern, the checks added, files given the readability and optimization passes, and
   what the user should run and play. The user's play-test reports come back as `E<n>-fix` sub-units.

### Readability rules (behaviour-neutral)
- Allowed: clear names for locals, fields, parameters and private/port-internal methods;
  breaking long methods into named steps; early returns over deep nesting; named constants
  for magic numbers (named after the original's field where it had one); removing dead
  branches, unused code and duplicated blocks inside the system; ordering members
  consistently (constants, fields, constructor, public, private).
- Never changed by a readability pass: registry ids, NBT/save keys, lang keys, packet ids,
  class names following the `LOTRXEntity` rule, the order of random draws (world gen,
  structures, loot, spawning), anything another system calls without updating the callers
  in the same unit.
- Cross-file restructuring (new shared base classes, moving code between systems) is
  *suggest-first*: proposed in the Result, done only on the user's yes.
- Each unit's Result separates fix files from readability-only files, so the user can
  review them apart.

### Divergence register (E0b)
Every deliberate difference from the original that is already decided. E units read the
lines for their system and never "fix" one back; a new deliberate divergence is added
here with who decided. Kinds: **user** (the user's decision), **rule** (a standing rule:
modern vanilla over inherited 1.7.10 values, vanilla weapon handling, names), **port**
(the port's own choice, surfaced to the user in a *Result* and left standing).
Format: what — original → port — kind — where.

**Whole mod**
- Vanilla duplicates not ported (`lotr:Gravel`, armour stand, copper, red sandstone,
  vanilla-wood doors and gates, LOTR rabbit and fish, flower pot, bookshelf storage) —
  user — CLAUDE.md, D2, D8.
- Melee attack meter and its options "Melee attack meter" and `enableAttackCooldown`
  dropped, neither written to `lotr.cfg` (old files keep them untouched); vanilla's attack
  cooldown stands in — user (G4c; the cooldown option 2026-10-29, E2) — `common/config`.
- Exclusive titles and shields (players the authors named) not ported — user —
  `LOTRTitle`, `LOTRShields`.
- Gulduril glow not ported (the user's animated texture replaces it) — user — D2.
- Display names are the original's `en_US.lang`; item and block ids stay the port's
  modern ids; entity ids are the original's — user (B16 names).
- Recipes in one namespace, `lotr` — user (B15→B6).
- Achievements are the original's own system, not advancements — user (D7).
- The mod's display name is "Lord of the Rings - Middle Earth" (the original's `mcmod.info`:
  "The Lord of the Rings Mod") — user (2026-10-27, E1: "Keep my current name") —
  `fabric.mod.json`.
- Per-system attachments instead of one `LOTRPlayerData` — user (D5).
- Faction recipes raise no recipe-book toast — port (G4) — faction recipe `CommonInfo`.

**Config (E2)**
- `checkUpdates`, `updateLangFiles` kept as options that do nothing — user (2026-10-11).
- `preventMessageExploit`, `fixRenderDistance` not ported (1.7.10 problems gone today) —
  port (D16); with `dropMutton` and `playerDataClearingInterval`, no longer written to
  `lotr.cfg` either (old files keep them untouched) — user (2026-10-29, E2: "Remove them
  all").
- `dropMutton` not ported; sheep drop vanilla mutton and the mod's mutton smelting is
  gone — user.
- `playerDataClearingInterval` not ported (the attachments keep no cache of offline
  players' data) — port (D16). `fixMobSpawning` stays in `lotr.cfg`, read by nothing, as
  in the original.
- `LOTRConfigBiomeID` (`lotrbiomeids.cfg`) and the `dimension` category not ported: they
  set 1.7.10's numeric biome and dimension ids, which 26.2's named ones do not have — port.
- The brewing stand and villager-trading switches act on the server only; the original
  also cancelled the click on the client, by the client's own config — port (E2).

**Mixins (E3)**
- Fences of every kind join each other (the original's `instanceof BlockFence`), where 26.2
  keeps wooden and nether brick apart — the mod's rule kept (E3).
- Each mixin is the port's means for a coremod patch or Forge event 26.2 and Fabric API have
  no hook for; `LOTRSodiumColorCacheMixin` is the port's own, for Sodium — port (E3).

**Blocks (E4)**
- Inherited 1.7.10 vanilla values follow 26.2 (walls copy their own base; crop, vine and
  riverweed sounds; custom dirts) — rule (B2, B3).
- Faction crafting tables built like vanilla's (wood, 2.5, axe, burnable, fuel); only
  the Morgul table keeps its glow — user (B5).
- Corn 3 high — user (B3).
- Composting values are the port's own (1.7.10 had no composter); reeds, corn,
  grapevine and riverweed compost at 0.65 — user (B2, accepted).
- Khamûl's fire jar breaks no blocks and chains jars within 3 explicitly (original's
  blast broke blocks) — port (B4) — `LOTRKhamulsFireJarBlock`.
- Khamûl's fire has an age ceiling and generations — port (B4).
- Beacon adds lava sparks and a steady smoke column — port (B4).
- Gates and troll totems refuse pistons (original pushable) — port (B4).
- Open full-block Dwarven doors let light through; Dwarven doors take the facing of a
  door they are placed against — port (B4) — `LOTRDwarvenDoorBlock`.
- Weapon racks: tighter selection boxes — port (B5d) — `LOTRWeaponRackBlock`; stack to
  64 — port — `LOTRDecorationBlocks`.
- Millstone has no FACING property — port — `LOTRMillstoneBlock`.
- Mallorn and other `colorMultiplier 0xFFFFFF` leaves not biome-tinted — port (as the
  original's look) — `LOTRBlocks`, `LOTRBuildingBlocks`.
- Soil, clay and mire drop without a tool (1.7.10 shovel level 0) — rule — `LOTRBlocks`.
- Beams take only the axe — port — `LOTRBlockTagProvider`.
- "Mossy Mordor Rock" (`mordor_moss_rock`) is a block of the port's own, kept beside the
  original's mossy look of Mordor rock under Withered Moss — user (2026-10-29, E4a).
- Leaves drop vanilla's occasional stick beside their saplings and fruit (1.7.10 leaves
  dropped none); the LOTR double flowers step like grass and the Ungoliant web like a
  cobweb (1.7.10 left both at stone) — rule (E4b).
- LOTR fence gates burn like vanilla 26.2's wooden ones (5/20); the original gave its
  `BlockFenceGate` subclasses no fire info — rule (E4a).
- Wild pumpkins are today's plain pumpkin (1.7.10's faced pumpkin is the carved one) —
  rule (D10).

**Block entities (E5)**
- Dwarven door glow reads the base block entity (the original's coordinate typo) and has
  no `replacementGlowTicks` — port (B5).
- Ithildin sign draws to 40 blocks like the plain one (original 32) — rule (B5).
- Chests are vanilla `ChestBlock`s (lid, hopper, comparator modern) — rule (B5d).
- Troll totem readiness not saved (derived) — port — `LOTRTrollTotemBlockEntity`.
- The forge menu is not a furnace menu — port (API) — `LOTRForgeMenu`, `LOTRForgeScreen`.
- Kebab stand meat drops rather than staying in the item — port (B4→D).

**Items (E6)**
- Bows, crossbows, blowgun draw like vanilla (no 65% `MIN_BOW_DRAW_AMOUNT`); bolt draw
  and sounds vanilla — user (B8) — `LOTRBowItem`, `LOTRCrossbowItem`.
- Spears are 26.2's vanilla spear (charge/lunge, 1.05/s) and are not thrown, by players
  or NPCs; the trident is vanilla's throwable trident (no LOTR fishing) — user (B7c) —
  `LOTRTridentItem`, `LOTRAttackOnCollideGoal`, the warrior NPCs.
- Daggers 2.0/s and 2.5 blocks, hammers 0.85/s (port figures, not `LOTRWeaponStats`
  factors) — user (B7c) — `LOTRItems`.
- Throwing axe: velocity 2.0 (original 3.0, damage scaled), trident-throw sound — user
  (B13); no attributes — port — `LOTRItems`, `LOTRThrowingAxeEntity`.
- Melee weapons deal the original's `lotrWeaponDamage` in all, the player's base 1
  included: one point less than 1.7.10, where that base came on top -- as vanilla's own
  swords lost one in 1.9 (1.7.10's `ItemSword` was 4 + material, today's 3 +) — rule (B7,
  recorded E6) — `LOTRCombatItems`, `LOTRItems.spear/polearm/dagger`.
- The command horn is 26.2's goat horn (`InstrumentItem`): the order goes out as it is
  blown, then a cooldown; the original was held 40 ticks (the bow pose) and gave the order
  at the end, so letting go early called it off — user (2026-10-29, E6: "Keep the port").
- Vanilla leaves keep vanilla's sapling odds and apples (the original's replacements gave
  jungle 1 in 30, dark oak 1 in 12, and oak no apple), and a broken whole cake drops
  nothing as vanilla's (the original's placeable-food cake dropped itself) — user
  (2026-10-29, E6: "Keep the port").
- Crossbow bolts and darts kept out of `#minecraft:arrows`; poisoned arrows likewise —
  port — `LOTRCrossbowBoltItem`, `LOTRDartItem`, `LOTRPoisonedArrowItem`.
- Melee damage, speed, reach, knockback and armour tooltip lines are vanilla's attribute
  lines — rule (Whole-mod audit) — `client/LOTRWeaponStatsTooltip`.
- 1.7.10 sword blocking gone — rule (B7).
- Gandalf's fireball item removed (no original counterpart) — user (B13).
- Armour dyes only on what modern vanilla dyes; bone armour repaired only at the LOTR
  anvil with bones — user (B9).
- LOTR horse armour goes on LOTR horses only; vanilla leather horse armour not drawn on
  them — user (D8d, 2026-10-12).
- Pouch dye colours are today's dye colours — port (D14).
- Treasure piles: intermediate heights only as carpet (1 layer) and block (8) — port
  (B6, item metadata).
- Command sword useless as a weapon — port (as the original) — `LOTRCommandSwordItem`.
- Diamond horse armour is a separate item (`lotr:diamond_horse_armor`) — user (B6).

**Recipes and enchanting (E7, E8)**
- Vanilla recipes never altered except the config-driven `removeGoldenAppleRecipes` /
  `removeDiamondArmorRecipes` (override copies loaded while the option is off) — user.
- Carved Black Gondor Brick from Númenórean brick at the Gondorian and Dol Amroth tables
  — user (B6).
- LOTR anvil is a separate replica block; the vanilla anvil converts to it and back by
  recipe — user (B11c), the recipe port.
- Strength keeps the mod's change; Weakness is modern vanilla's — user/rule (D6) —
  `LOTREffects`.

**Player data and networking (E9)**
- No migration of 1.7.10 data: 1.7.10 worlds never load in the port, so no legacy formats
  are read (e.g. the 3.5 `Chosen35Align`/`Pre35Align` alignment migration) — user
  (2026-10-29) — the whole mod.
- The NPC respawner's edit packet needs creative for its destroy too — anyone → creative
  players — user (2026-10-29, E9) — `LOTRMenuNetworking`.

**Blocks (E4)**
- `lotr:ivy`, `lotr:red_ivy`: textures only, no block → two climbable vines — user (2026-10-30, kept) — `LOTRBlocks`.

- Thistle and nettles: 0.25 damage, thistle only when sprinting → 1.0 damage while moving, walking players hurt by thistles too, no slowdown as in the original; boots and leggings still spare the damage — user (2026-10-30) — `LOTRPlantBlock`.

- Plant and poison-drink damage in `no_knockback` (26.2 pushes at random for source-less damage, 1.7.10 did not) — user (2026-10-30).

**Client (E27)**
- "Natural blocks": 26.2's own random variants of grass, dirt and sand are pinned to one, so off is plain as in the original and on is the original's turning alone (`LOTRNaturalBlockModel`; both shown by screenshot in `LOTRClientGameTests`; user's report, 2026-10-30). Not a divergence from the original, but the vanilla look is gone with it off.
- The bow's narrowing of the view is timed by the draw the port's weapon has (vanilla's crossbow 25 ticks, not
  the original's 50) — rule, vanilla weapon handling (E27) — `LOTRAbstractClientPlayerMixin`.

**Structures (E20)**
- The Gulf Tower's `TRAPDOOR` alias is given (`trapdoorBlock`) — the original's class left it out and
  threw — port, a fix (E20) — `LOTRGulfTowerStructure`.

**Time and environment (E11)**
- A drunk player's garbled text: plain chat → also `/say`, `/me` and `/msg`, which 26.2 sends
  through the same chat decorator — port (E11) — `LOTRDrunkenSpeech`.
- `ShireReckoning.Date.decrement`: the original passed a day 0 of each month counting back
  (dates before 22 Halimath 1401, reached by `/lotrDate`) → goes from the 1st to the last month's
  last day — user (2026-10-29, E11).

**Factions, NPCs, animals (E10, E12–E14)**
- A mounted NPC charges at its mount's own speed (vanilla horse pace) — user (D9) —
  `LOTRAttackOnCollideGoal`, `LOTRRangedAttackGoal`, `LOTRNPCAttributes`.
- Galloping ram pushes a player only on a blow that lands — port (D9).
- Elves bowing to the `lotr.bowing_elves` tag (the original read a web service) — user —
  `LOTRElfEntity`.
- Traders whose pool had rabbit stew sell vanilla `Items.RABBIT_STEW` — user (D9d).
- Innkeepers' last drop is a plain food; the florist's dandelion — port, as the original
  (D9d).
- April Fools speech bank and Gandalf names restored — user (B16).
- Shire pony carries a chest — user (B16) — `LOTRChestedHorseEntity`.
- LOTR horses drawn as horses (not the original's donkey-on-client quirk) — user —
  `LOTRMountRenderers`.
- Aurochs and kine use modern vanilla cow tasks and milking — rule (D8).
- An unseen warden's armour is hidden rather than drawn at 5% — rule (D9).
- Orc daylight Resistance at amplifier -1 not ported — port — `LOTROrcEntity`.
- Mini-quest kind picked by weight (the original's loop always took the last) — port
  (D14b).
- Quest text body counts every part's lines; a player newly in sight is always told
  about quests — port (D14).
- Achievements given new triggers where the port keeps vanilla's rabbit, spear and
  trident (attackRabbit, useSpearFromFar ...) — user (D7c).
- Siege mode (never set by the mod) not ported — port — `LOTRPlayerAchievements`.
- Banner protection: the TNT/minecart filters (switched off in the original) and the
  Thaumcraft hook not ported; whitelist reload by slot — user/port (D4c).
- Easter-egg animals have the most health today's attributes allow; the marsh hut's
  donkey is vanilla's and rideable — rule (D10).

**World (E17–E21)**
- Middle-earth spans -64 to 320, the original's terrain in 0-256 with deepslate below —
  user (Track W).
- The generator follows 26.2's chunk steps; structures are planned in STRUCTURE_STARTS;
  decoration runs per chunk with anything grid-aligned offset to match — user (Track W).
- Built portal wait is the nether portal's (80 ticks); portal search uses points of
  interest without the original's cache; the client is not sent the Ring portal's place
  — port (D15a).
- Utumno's light is today's darkest ambient light; the fire level's fog brightening is
  on the fog colour; no F3 biome line — port (D15b).
- Balrog: held weapon in today's third-person pose; bright skin drawn translucent at
  full light — port (D15c).
- Explosions cancelled in Middle-earth and Utumno as the original — user (2026-10-23).

**Map and travel (E22)**
- The operator question for the map's teleport line is asked at most once a tick;
  toggles travel in their own packet — port (D13).
- Conquest-opened waypoints are sent by the server every two seconds — port (D17a).
- Road dots and waypoint icons drawn smoothed to screen pixels; Mod Menu's button as the
  right half of Realms — user (D16).

**Commands (E25)**
- `/banStructures`, `/allowStructures`, `/opHideMap`: dedicated server only → on every server, so they work on LAN — user (2026-10-30) — `LOTRStructureSpawning`, `LOTRMapPlayerData`.
- `/lotr_summon` not ported (26.2's `/summon` takes the ids) — port — `LOTRMiscCommands`.

- The hotbar name: modifier prefixes are in the item's name (`ITEM_NAME`), so the hotbar
  shows "Keen Bronze Sword" as the original's `lotr_fixHighlightedItemName` did.
  `LOTRPacketCancelItemHighlight` (stop the name popping up again when only a bane's kill
  count changed) is not needed: 26.2's `Hud.tick` re-shows the name only when the item or
  its name changes, and the kill count lives in custom data — rule (2026-10-27).


**Settled 2026-10-27** (were left open for the user): a melee hit stops a player's draw again,
as the original's `LOTREventHandler.onLivingHurt` did (`LOTRPacketStopItemUse`): bows (vanilla's
too), crossbows, blowguns, spears and throwing axes, when the attacker strikes directly, not
with a missile — the mod's own rule, since neither 1.7.10's nor 26.2's vanilla stops a draw on
a hit (user: "Add in the bow interruption"; `common/item/LOTRRangedWeapons`, which also holds
`isRangedWeapon` for the gate); `LOTRAlcoholTolerance` saves under the
original's `Alcohol` key, still reading the bare number earlier saves wrote (user); sulfur ore
smelts by one recipe again, `smelting/material/sulfur` (the original had one;
`LOTRTranscribedRecipes`' `sulfur_from_smelting` was the duplicate, as the transcription
leaves the other ore smeltings that already had a JSON to `LOTRMovedRecipes`) (user: "Pick the
proper copy").

### Hub map (E0c)
The original's central classes, method by method, assigned to the unit that audits them
(a method serving several systems is listed under each, with the part in brackets).
Achievement triggers are audited by the system that fires them.

- **E1 bootstrap**: `LOTREventHandler()` (registration, the timelapse hook);
  `LOTRCommonProxy` / `LOTRClientProxy` `onPreload`, `onLoad`, `onPostload`, `isClient`,
  `isSingleplayer`, `isPaused`, `getClientPlayer`, `getClientWorld`, `testReflection`;
  `LOTRReflection` / `LOTRReflectionClient` `testAll`, `logFailure`, `remapMethodNames`,
  `getPrivateMethod`, `setFinalField`, `unlockFinalField` (each other reflection method
  goes with its system below).
- **`LOTRMod` itself** (added at E1): `preload`, `load`, `postload` and `onServerStarting`
  step by step — each step is audited by the unit named: the config and biome ids (E2), the
  tick and event handlers and packets (E9), the world types (E17), the vanilla blocks and
  items it replaced (`LOTRBlockLeavesVanilla1/2` E4, `LOTRBlockFenceVanilla` E4, the cake as
  `LOTRBlockPlaceableFood` E6, `LOTRItemPotion` and `LOTRItemGlassBottle` placing a vessel
  E6), the creative tab icons (E1), the recipes and `LOTRMaterial.setCraftingItems` (E7),
  fire spread and harvest levels (E4), the tile entities (E5), the dimensions (E17), the
  speech, name, lore and scan banks (E12, E20), the brewing, ent-draught and millstone
  recipes (E5), `LOTREnchantmentCombining` (E8), `LOTRChatEvents` (the achievement hover
  event, E24), the achievements and titles (E24), faction properties (E10), invasion lists
  (E16), structures (E20), roads (E22), mini-quests (E23), the biomes' water colour
  conversion in `postload` (E28), the music handler (E29), and the commands with the
  `/time` and `/msg` replacements (E25). Not ported, nothing to do: `onMissingMappings`
  (1.7.10 id remapping), the HerdCraft check, `LOTRLog.findLogger`, `testReflection`.
  The static helpers: `canDropLoot`, `canGrief`, `canSpawnMobs`, `doDayCycle`,
  `doFireTick` (game rules, each with its caller's unit), `canNPCAttackEntity`,
  `canPlayerAttackEntity`, `getNPCFaction`, `getDamagingPlayerIncludingUnits` (E12),
  `selectLivingExceptCreativePlayers`, `selectNonCreativePlayers` (E12),
  `dropContainerItems` (E5), `getTrueTopBlock` (E17), `transferEntityToDimension` (E21),
  `isOpaque`, `isOreNameEqual` (tags, each caller's unit), the holiday checks
  `isAprilFools`, `isChristmas`, `isHalloween`, `isNewYearsDay` (E1, ported).
- **E2 config**: `LOTREventHandler.onConfigChanged`; all of `LOTRConfig`
  (`setupAndLoad`, `load`, `setupCategories`, `makeCategory`, `getConfigElements`, and
  the getters with their systems' units checking where they are read).
- **E3 mixins**: every port mixin traced back to the method it carries in this map.
- **E4 blocks**: `LOTREventHandler.onBlockBreak` (rotten wood, the Ent and Huorn anger in
  Fangorn, grapes defended by Dorwinion guards), `onBlockBreaking` (Utumno blocks need the
  Utumno pickaxe), `onHarvestCheck`, `getBlockDrops`, `onUseHoe` (grapevine, mud
  farmland), `onUseBonemeal` (LOTR saplings, biome grasses, growBaobab),
  `onSaplingGrow`, `getBurnTime` (fuel values), `onBlockInteract` (gates, tables,
  barrels, kebab stand, weapon rack, plates, placeable food, mugs, ent jar, mechanised
  rail); `LOTRReflection.canPistonPushBlock`, `getCropItem`, `getStemFruitBlock`;
  `LOTRCommonProxy` render ids (`get*RenderID`, with E28) and `placeFlowerInPot`
  (excluded).
- **E5 block entities**: `onBlockInteract` (plate food, the barrel and mug filling),
  `onCrafting`/`onSmelting` (table and smelting achievements), `onMinecartInteract`
  (pouch on chest minecart), `LOTRCommonProxy.usePouchOnChest`, `getServerGuiElement`
  and `getClientGuiElement` (each container id, with E26), `packGuiIDWithSlot`,
  `unpackSlot`, `testForSlotPackedGuiID`.
- **E6 items**: `onBlockInteract` (removing pipe, pouch and hat dye; poison removal),
  `onItemPickup` (pouch auto-fill, athelas, clover, kine araw horn), `onItemUseFinish`
  (poisoned drinks), `onArrowNock`, `onItemUseStop` (bows and crossbows),
  `onFillBucket`, `onEntityInteract` (milk into a mug from a zebra or cow, dyeing),
  `fillMugFromCauldron`; `LOTRReflection.getHorseArmorTextures`, `isBadEffect`;
  `LOTRCommonProxy.cancelItemHighlight`.
- **E7 recipes**: `onCrafting` (recipe side effects); `LOTRConfig` recipe removals.
- **E8 modifiers**: `dechant`, `onAnvilUpdate`, `onBreakingSpeed`, `onLivingHurt`
  (fire and chill modifiers, `LOTRPacketWeaponFX`), `onLivingDeath`
  (`LOTREnchantmentHelper.onKillEntity`), `onLivingUpdate`
  (`LOTREnchantmentHelper.onEntityUpdate`, `autoRemoveVanillaEnchantments`),
  `onEntityJoinWorld` and `onItemPickup` (vanilla enchantments off);
  `LOTRCommonProxy.renderCustomPotionEffect`; `LOTRConfig.isEnchantingEnabled`,
  `isLOTREnchantingEnabled`.
- **E9 player data and networking**: all of `LOTRPlayerData` not listed under another
  unit — `load`, `save`, `markDirty`, `needsSave`, `isTimerAutosaveTick`, `onUpdate` (the
  dispatcher), `sendPlayerData`, `sendOptionsPacket`, `sendMessageIfNotReceived`,
  `getPlayer`, `getOtherPlayer`, `getPlayerUUID`, `updateLastOnlineTime`,
  `getCurrentOnlineTime`, the option getters/setters (`FriendlyFire`,
  `HideAlignment`, `HideMapLocation`, `FemRankOverride`, `EnableHiredDeathMessages`,
  `EnableConquestKills`, `TeleportedME`) and `getDeathPoint`/`setDeathPoint`/
  `DeathDimension`; all of `LOTRLevelData` not listed under another unit (`load`,
  `loadData`, `save`, `saveData`, `saveAndClearData`, `saveAndClearUnusedPlayerData`,
  `destroyAllPlayerData`, `anyDataNeedsSave`, `markDirty`, `getData`, `getLOTRDat`,
  `getLOTRPlayerDat`, `getOrCreateLOTRDir`, `loadNBTFromFile`, `saveNBTToFile`,
  `sendLoginPacket`, `sendPlayerData`, `getSavedDifficulty`/`setSavedDifficulty`,
  `isDifficultyLocked`/`setDifficultyLocked`, `getHMSTime_*`); `LOTRPlayerQuestData`
  `load`, `save`, `markDirty`, `onUpdate`; `LOTREventHandler.onPlayerLogin` (the sends),
  `onPlayerChangedDimension`, `onStartTrackingEntity` (`LOTRPacketEntityUUID`),
  `onWorldSave`, `onWorldUnload`; `LOTRTickHandlerServer.onWorldTick` (loading on first
  tick, saving on change and every 600 ticks, clearing unused player data);
  `LOTRNetHandlerPlayServer` (`processInput`, `processPlayer`, `processUseEntity`,
  `processPlayerDigging`, `processPlayerBlockPlacement`, `setBlockReach`, `update`,
  `updateAttackTime`) and `LOTRTickHandlerServer.onPlayerTick` (installing it);
  `LOTRCommonProxy.sendClientsideGUI`, `getClientGuiElement`; `LOTRClientProxy.
  sendClientInfoPacket`, `doesClientChunkExist`; `LOTRGuiHandler.getDifficultyButton`,
  `LOTRCommonProxy.setClientDifficulty`.
- **E10 factions and alignment**: `LOTRPlayerData` `getAlignment`, `setAlignment`,
  `addAlignment`, `addAlignmentFromCommand`, `setAlignmentFromCommand`,
  `checkAlignmentAchievements`, `getFactionData`, `updateFactionData`, the pledge methods
  (`getPledgeFaction`, `setPledgeFaction`, `isPledgedTo`, `hasPledgeAlignment`,
  `canPledgeTo`, `canMakeNewPledge`, `revokePledgeFaction`, `getBrokenPledgeFaction`,
  `setBrokenPledgeFaction`, `getPledgeBreakCooldown*`, `handlePledgeCooldowns`,
  `doesFactionPreventPledge`, `getFactionsPreventingPledgeTo`, `onPledgeKill`,
  `getPledgeEnemyAlignmentLimit`, `isPledgeEnemyAlignmentLimited`,
  `checkBonusForPledgeEnemyLimit`), `doFactionsDrain`, `runAlignmentDraining`,
  `chooseUnwantedAlignments`, `send35AlignmentChoice`, `sendAlignmentBonusPacket`,
  `getViewingFaction`/`setViewingFaction`, `getRegionLastViewedFaction`/
  `setRegionLastViewedFaction`, `updateRegionAndViewingFaction`, `useFeminineRanks`,
  `getStructuresBanned`/`setStructuresBanned`, `placeBountyFor`, `handleBounties`,
  `addCompletedBountyQuest`, `getCompletedBountyQuests`; `LOTRLevelData`
  `enableAlignmentZones`, `setEnableAlignmentZones`, `sendAlignmentToAllPlayersInWorld`,
  `sendAllAlignmentsInWorldToPlayer`, `isPlayerBannedForStructures`,
  `setPlayerBannedForStructures`, `structuresBanned`, `setStructuresBanned`,
  `getBannedStructurePlayersUsernames`; `LOTREventHandler.onLivingDeath` (alignment,
  bounties, Rohan horse rule), `onBlockInteract`, `onEntityInteract`,
  `onEntityAttackedByPlayer`, `onFillBucket`, `onBlockBreak` and `onEntitySpawnAttempt`
  (banner protection), `getiFilter`, `getUsernameWithoutWebservice`;
  `LOTRTickHandlerServer.onWorldTick` (`LOTRBannerProtection.updateWarningCooldowns`,
  faction relations and bounties load/save); `LOTRCommonProxy.displayAlignDrain`,
  `displayAlignmentChoice`, `displayAlignmentSee`, `displayBannerGui`,
  `validateBannerUsername`, `spawnAlignmentBonus`.
- **E11 time and environment**: `LOTREventHandler.onServerChat` (drunken speech),
  `onLivingUpdate` (`applyMirkwoodCorruptionEffects`, `applyMorgulValeCursesToEntities`,
  `applyMorgulValeEffectsIfApplicable`, `handleEntityFireDamageEffects`: Near Harad heat),
  `onLivingHurt` (frost damage); `LOTRPlayerData.getAlcoholTolerance`,
  `setAlcoholTolerance`, `decreaseAlcoholTolerance`; `LOTRTickHandlerServer.onWorldTick`
  (`LOTRTime.update`/load/save, `LOTRDate.update`, New Year fireworks);
  `LOTRTickHandlerClient.updateDate`, `onBurnDamage`, `onFrostDamage`;
  `LOTRCommonProxy.displayNewDate`, `showBurnOverlay`, `showFrostOverlay`.
- **E12 NPC core**: `LOTREventHandler.onEntityJoinWorld` (NPC target tasks against
  registered NPCs), `onLivingSetAttackTarget` (rangers, wardens, huorns hiding),
  `onLivingAttacked` (`canPlayerAttackEntity`, `canNPCAttackEntity`, hired friendly
  fire), `onEntityInteract` (trading, unit trading, hiring, mercenaries, branding iron,
  villager trading option), `cancelAttackEvent`; `LOTRPlayerData.handleMounting`,
  `setUUIDToMount`; `LOTRCommonProxy.openHiredNPCGui`, `clientReceiveSpeech`;
  `LOTRTickHandlerClient.onRenderWorldLast` (NPC speech bubbles), `onClientTick`
  (`LOTRSpeechClient.update`, scrap-trader misbehaviour), `onPlayerTick`
  (`LOTRMountFunctions.sendControlToServer`); `LOTRNetHandlerPlayServer.
  processMountControl`.
- **E13 NPCs by faction**: `LOTREventHandler.onLivingUpdate`
  (`spawnHobbitBoundersIfConditionsMet`, `spawnMarshWraithIfConditionsMet`),
  `onLivingDeath` (hire/kill achievements: warg bombardier, Olog-hai, orcs while drunk),
  `onLivingAttacked` (orc spear on a mithril-clad player).
- **E14 animals**: `LOTREventHandler.onEntityInteract` (zebra milk);
  `LOTRReflection.getHorseInv`, `setupHorseInv`, `getHorseJumpStrength`.
- **E15 other entities**: `onLivingAttacked` (bolts, darts, spears), `onEntityJoinWorld`
  (`LOTREntityFishHook`, excluded with the fishing), `onStartTrackingEntity` (banners),
  `onMinecartUpdate`; `LOTRReflection.getFishHookBobTime`, `isFishHookInGround`
  (fishing: register).
- **E16 spawning**: `onEntitySpawnAttempt`; `LOTRTickHandlerServer.onWorldTick`
  (`LOTRSpawnerNPCs.performSpawning`, `LOTREventSpawner.performSpawning`, the Utumno
  spawning, `LOTRGreyWandererTracker.updateCooldowns`); `LOTRLevelData.gollumSpawned`,
  `setGollumSpawned`; `LOTRCommonProxy.handleInvasionWatch`.
- **E17 dimension and world types**: `onPlayerLogin` (Middle-earth world type start),
  `onPlayerRespawn` (Middle-earth respawning: the `MER*` thresholds, Utumno);
  `onChunkDataLoad`, `onChunkDataSave`, `onChunkStartWatching`, `onChunkStopWatching`,
  `onWorldUnload` (biome variants); `LOTRTickHandlerServer.onWorldTick` (world info
  replacement, `LOTRBiomeVariantStorage.performCleanup`); `LOTRReflection.setWorldInfo`;
  `LOTRTickHandlerClient.onWorldLoad`.
- **E18 biomes**: `onUseBonemeal` (biome grasses and flowers), `onLivingUpdate` (the
  Dead Marshes and Mirkwood checks in their biomes); `LOTRTickHandlerClient.onClientTick`
  (`LOTRBiome.updateWaterColor`).
- **E19 features**: `onSaplingGrow` (`LOTRVanillaSaplings.growTree`).
- **E20 structures**: `LOTREventHandler()` (timelapse), `onWorldTick`
  (`LOTRItemStructureSpawner.lastStructureSpawnTick`).
- **E21 portals and Utumno**: `onBlockBreaking`, `onBlockPlace` and `onFillBucket`
  (Utumno's fire level evaporating water), `onPlayerRespawn` (Utumno);
  `LOTRTickHandlerServer.onPlayerTick` (the Ring portal from a gold ring thrown in the
  overworld, the elven and Morgul portals from thrown items, standing in a portal),
  `updatePlayerInPortal`; `LOTRLevelData.markMiddleEarthPortalLocation`,
  `markOverworldPortalLocation`, `setMadePortal`, `setMadeMiddleEarthPortal`;
  `LOTRTickHandlerClient.updatePlayerInPortal`, `onClientTick` (`LOTRBiomeGenUtumno.
  updateFogColor`); `LOTRCommonProxy.setInPortal`, `setInElvenPortal`,
  `setInMorgulPortal`, `setInUtumnoReturnPortal`, `setUtumnoReturnPortalCoords`.
- **E22 map, waypoints, fast travel, conquest**: `LOTRPlayerData` `getAllAvailableWaypoints`,
  `isFTRegionUnlocked`, `unlockFTRegion`, `lockFTRegion`, `canFastTravel`,
  `fastTravelTo`, `fastTravelEntity`, `cancelFastTravel`, `handleFastTravel`,
  `getTargetFTWaypoint`/`setTargetFTWaypoint`, `getTicksUntilFT`/`setTicksUntilFT`,
  `getTimeSinceFT`/`setTimeSinceFT`/`setTimeSinceFTWithUpdate`, `getWaypointFTTime`,
  `getWPUseCount`/`setWPUseCount`/`incrementWPUseCount`,
  `updateFastTravelClockFromLastOnlineTime`, `sendFTPacket`, `sendFTBouncePacket`,
  `receiveFTBouncePacket`, `getLastKnownWaypoint`, `getLastKnownBiome`, all custom
  waypoint methods (`addCustomWaypoint*`, `removeCustomWaypoint*`, `renameCustomWaypoint*`,
  `getCustomWaypoints`, `getCustomWaypointByID`, `getMaxCustomWaypoints`, `getNextCwpID`,
  `incrementNextCwpID`, the shared ones: `addOrUpdateSharedCustomWaypoint`,
  `addSharedCustomWaypointsFrom*`, `checkCustomWaypointsSharedBy`,
  `checkCustomWaypointsSharedFromFellowships`, `checkIfStillWaypointSharerForFellowship`,
  `customWaypointAddSharedFellowship*`, `customWaypointRemoveSharedFellowship*`,
  `getSharedCustomWaypointByID`, `hasAnyWaypointsSharedToFellowship`,
  `hideOrUnhideSharedCustomWaypoint`, `removeSharedCustomWaypoint`,
  `renameSharedCustomWaypoint`, `unlockSharedCustomWaypoint(s)`,
  `unshareFellowshipFromOwnCustomWaypoints`, `CWPSharedKey`), `showWaypoints`,
  `showCustomWaypoints`, `showHiddenSharedWaypoints` and their setters,
  `getAdminHideMap`/`setAdminHideMap`, `checkBiomeAndAdminHideMap`,
  `givePureConquestBonus`; `LOTRLevelData` `getWaypointCooldownMax`/`Min`,
  `setWaypointCooldown`, `getConquestRate`/`setConquestRate`,
  `sendPlayerLocationsToPlayer`; `LOTRTickHandlerServer.onWorldTick` (player locations
  every 20 ticks, `LOTRConquestGrid` load/save/update); `LOTRCommonProxy`
  `addMapPlayerLocation`, `clearMapPlayerLocations`, `displayFTScreen`, `setMapIsOp`,
  `setMapCWPProtectionMessage`, `setWaypointModes`, `receiveConquestGrid`,
  `queueConquestNotification`; `LOTRTickHandlerClient.drawConquestText`;
  `LOTRConfig.getCustomWaypointMinY`, `toggleMapLabels`, `toggleMapLabelsConquest`,
  `toggleSepia`.
- **E23 quests and fellowships**: `LOTRPlayerData` mini-quest methods (`addMiniQuest`,
  `addMiniQuestCompleted`, `completeMiniQuest`, `removeMiniQuest`, `updateMiniQuest`,
  `getMiniQuests`, `getActiveMiniQuests`, `getMiniQuestsCompleted`,
  `getCompletedMiniQuestsTotal`, `getMiniQuestForID`, `getMiniQuestsForEntity*`,
  `getMiniQuestsForFaction`, `hasActiveOrCompleteMQType`, `hasAnyGWQuest`,
  `selectMiniQuests`, `distributeMQEvent`, `getTrackingMiniQuest`,
  `setTrackingMiniQuest(ID)`, `handleTrackingMiniQuest`, `sendMiniQuestPacket`,
  `getQuestData`), fellowship methods (`createFellowship`, `disbandFellowship`,
  `renameFellowship`, `transferFellowship`, `leaveFellowship`, `invitePlayerToFellowship`,
  `acceptFellowshipInvite`, `rejectFellowshipInvite`, `addFellowship`,
  `addFellowshipInvite`, `removeFellowship`, `removePlayerFromFellowship`,
  `updateFellowship`, `setFellowshipAdmin`, `setFellowshipIcon`,
  `setFellowshipPreventPVP`, `setFellowshipPreventHiredFF`,
  `setFellowshipShowMapLocations`, `getFellowships`, `getFellowshipIDs`,
  `getFellowshipByName`, `anyMatchingFellowshipNames`, `listAllFellowshipNames`,
  `listAllLeadingFellowshipNames`, `getMaxLeadingFellowships`, `canCreateFellowships`,
  `getChatBoundFellowship(ID)` and setters, the client copies `addOrUpdateClientFellowship*`,
  `removeClientFellowship*`, `getClientFellowship*`, and the `send*Fellowship*Packet`s);
  `LOTRPlayerQuestData.getGivenFirstPouches`/`setGivenFirstPouches`;
  `LOTREventHandler.onLivingDeath` (mini-quest kills), `onServerChat` (fellowship
  chat); `LOTRTickHandlerServer.onWorldTick` (fellowship data load/save/clear);
  `LOTRCommonProxy.displayMiniquestOffer`, `setTrackedQuest`,
  `displayFellowshipAcceptInvitationResult`, `queueFellowshipNotification`;
  `LOTRConfig.getFellowshipMaxSize`, `isFellowshipCreationEnabled`.
- **E24 achievements, titles, shields, capes**: `LOTRPlayerData` `addAchievement`,
  `removeAchievement`, `hasAchievement`, `getAchievements`, `getEarnedAchievements`,
  `runAchievementChecks`, `checkSiegeAndRunAchievements`, `isSiegeActive`/
  `setSiegeActive`/`decreaseSiegeActiveTime` (register), `sendAchievementPacket`,
  `sendAchievementRemovePacket`, `isPlayerWearingFull`, `getPlayerTitle`/`setPlayerTitle`,
  `handlePlayerTitle`, `getShield`/`setShield`; `LOTRLevelData.getPlayerTitleWithOfflineCache`,
  `sendShieldToAllPlayersInWorld`, `sendAllShieldsInWorldToPlayer`;
  `LOTREventHandler.onServerChat` (titles), `onLivingDeath` (kill achievements: spear from
  afar, butterfly); `LOTRCommonProxy.queueAchievement`;
  `LOTRConfig.areStrictFactionTitleRequirementsEnabled`.
- **E25 commands**: `LOTRReflection.removeCommand`; every `LOTRCommand*` class.
- **E26 screens**: `LOTRGuiHandler` (`onGuiOpen`, `preInitGui`, `postInitGui`,
  `preDrawScreen`, `postDrawScreen`, `postActionPerformed`, `addPouchRestockButton`);
  `LOTRCommonProxy.getClientGuiElement`, `displayMessage`; `LOTRReflectionClient`
  `getGuiLeft`, `getGuiTop`, `getGuiXSize`, `getCreativeTabIndex`, `hasGuiPotionEffects`;
  `LOTRTickHandlerClient.onClientTick` (`LOTRGuiMenu.resetLastMenuScreen`, the main
  menu world-time reset, `LOTRVersionChecker`).
- **E27 HUD, keys, client tick**: `LOTRKeyHandler` (`KeyInputEvent`, `MouseInputEvent`,
  `update`); `LOTRTickHandlerClient` `onClientTick` (the timers: mist, wight look and
  near, Balrog near, banner repossess, alignment ticker, attack timing (register)),
  `onPreRenderGameOverlay`, `onPostRenderGameOverlay`, `renderAlignment`,
  `renderAlignmentBar`, `renderAlignmentDrain`, `drawAlignmentText`, `drawBorderedText`,
  `drawTexturedModalRect`, `renderOverlay`, `renderOverlayWithVerticalGradients`,
  `isBossActive`, `isGamePaused`, `getWightLookFactor`, `onRenderTick` (highlighted item
  name), `onRenderDebugText`, `onFOVUpdate`, `getItemTooltip` (with E6/E8);
  `LOTRReflectionClient` `getHighlightedItemStack`, `getHighlightedItemTicks`,
  `setHighlightedItemTicks`, `getFOVModifier`, `getHandFOV`, `setHandFOV`,
  `getColorCodes`, `getFormattingColor`.
- **E28 rendering**: `LOTRTickHandlerClient.onRenderFog`, `onFogColors`, `onClientTick`
  (`LOTRCloudRenderer`, `LOTRRenderNorthernLights.update`, leaves graphics level, the
  mob spawner renderer, camera roll), `onRenderWorldLast` (northern lights);
  `LOTRReflectionClient.getCameraRoll`, `setCameraRoll`; `LOTRClientProxy.getAlphaInt`,
  `renderEnchantmentEffect`; the `get*RenderID` methods.
- **E29 particles and sound**: `LOTRTickHandlerClient.spawnEnvironmentFX`, the music
  track tick; `LOTRCommonProxy.spawnParticle`; `LOTRReflection.getHoverEventMappings`
  (chat, with E11).
- **Excluded or register**: `LOTRCommonProxy.placeFlowerInPot`, `getFlowerPotRenderID`
  (flower pot), the fishing reflection, `LOTRAttackTiming` (melee meter),
  `LOTRInterModComms.update` (other 1.7.10 mods).

### E0 — Foundation (do first)
- [x] **E0a Clean start.** The user commits the current working tree. Read the Prism
  `latest.log` and `crash-reports/` and record anything the mod logs or causes. *Result:*
  `latest.log` (2026-10-23) holds nothing from the mod: its only warnings are YACL's
  refmap, Sodium's driver workaround and the narrator. Of the crash reports, the mod's are
  all fixed since: the Ithildin door atlas, the duplicate treasure pile in a tab, the
  `protectWeak1` id (September); the hobbit farm's carved pumpkin, the hobbit house's
  surface check and the tavern's sign (2026-10-10/11, world gen, now guarded in
  `LOTRStructureBase2`); Mod Menu's `ModsScreen` in the main menu (2026-10-17, f0afc90).
  The server crash of 2026-10-10 09:28 (`DistanceManager.removePlayer`, `chunkPlayers` null)
  has no mod frame and has not come back; E9/E17 keep an eye on teleports and respawning.
  The earlier working-tree changes were still uncommitted when E0 ran (HEAD f0afc90).
- [x] **E0b Divergence register.** A section in this file listing every deliberate
  divergence already decided: the *Result* lines' "kept modern" values, the code's
  "Not ported (user)" / "Divergence:" comments, the World-gen decisions, CLAUDE.md's
  exclusions. One line each: what, original vs port, who decided, where. Later units read
  it and never "fix" an entry back; new ones are added with who decided. *Result:* the
  *Divergence register* above, from every unit's *Result*, the backlog, the World-gen
  decisions, CLAUDE.md and the code's own "Not ported"/"deliberate"/"(user)" comments,
  grouped by E unit, with four questions still open for the user at its end.
- [x] **E0c Hub map.** Every method of `LOTREventHandler` (45 subscribers),
  `LOTRTickHandlerServer`, `LOTRTickHandlerClient`, `LOTRPlayerData`, `LOTRLevelData`,
  `LOTRPlayerQuestData`, `LOTRNetHandlerPlayServer`, `LOTRKeyHandler`, `LOTRGuiHandler`,
  `LOTRCommonProxy`/`LOTRClientProxy`, `LOTRReflection*` and `LOTRConfig`/`LOTROptions`
  assigned to the E unit of the system it serves, in a table here (method → unit → port
  location if known). This is how cross-system behaviour gets audited by its system.
  *Result:* the *Hub map* above: all 61 `LOTREventHandler` methods (45 subscribers and
  their helpers), the server and client tick handlers broken into their jobs, the 241
  `LOTRPlayerData` methods, `LOTRLevelData`, `LOTRPlayerQuestData`,
  `LOTRNetHandlerPlayServer`, `LOTRKeyHandler`, `LOTRGuiHandler`, both proxies, both
  reflection classes and `LOTRConfig`, grouped under E1-E29 by the system each serves (a
  method serving several is listed under each, its part in brackets). Port locations are
  left to the units, which find them while auditing.
- [x] **E0d GameTest suite** (user, 2026-10-27: "We will use it"). Set up Fabric's
  GameTest (`fabric-gametest-api-v1`, already in `fabric-api`) through Loom's test
  configuration: a separate `gametest` source set (never in the released jar), the
  `fabric-gametest` entrypoint, the server run `runGameTest` and the client run
  `runClientGameTest` (`fabric-client-gametest-api-v1`), and a JUnit report file Claude can
  read. One test class per system (`LOTR<System>GameTests`), test areas from empty or
  structure-template arenas. Two kinds of test:
  *invariants* (every registered block has loot, model, lang, creative tab; every recipe's
  ingredients exist; every spawn list names a registered entity; every save round trip
  returns what went in) and *behaviour* (spawn each NPC and tick it; NPCs of enemy
  factions fight; place and break each block with its tool; craft on each table; run each
  machine to its output; save and reload each block entity; place each structure). Client
  game tests cover screens, models, textures, renderers and lang (no missing-texture or
  raw-key results; screenshots where a picture is the check).
  **Claude never runs the tests** (they launch Minecraft): the user runs
  `./gradlew runGameTest` / `runClientGameTest` and Claude reads the report and the
  failures. E0d itself proves the frame with one invariant test and one behaviour test.
  *Result:* `build.gradle` `fabricApi.configureTests` (Loom 1.18.4: the `gametest` source
  set on top of main and client, the mod `lotr-gametest`, `runGameTest`,
  `runClientGameTest`); the report written to `build/run/gameTest/report.xml`;
  `-PgametestFilter=<ids>` passed on as `fabric-api.gametest.filter`; and `check` no longer
  depends on `runGameTest` (Loom wires it in, which would have made `build` launch the
  game). `src/gametest`: `fabric.mod.json` (the `fabric-gametest` and
  `fabric-client-gametest` entrypoints), `LOTRGameTestReport` (collects every problem an
  invariant test finds, lists 25), `LOTRBlockGameTests.everyBlockLootTableExists`
  (invariant), `LOTRNPCGameTests.hobbitSpawnsNamedAndLives` (behaviour: a named hobbit
  alive after 40 ticks), `client/LOTRClientGameTests` (the mod's main menu opens; a
  screenshot). Test methods are public, non-static, void, taking a `GameTestHelper`; each
  test class goes in the entrypoint list. Compiles; not run (the user runs them). The
  EULA is not accepted on the user's behalf (`eula` stays off), which only matters if a
  client test later starts a dedicated server. First run (user, 2026-10-27): the client
  test passed; `hobbitSpawnsNamedAndLives` timed out at the default 20 ticks against its
  40-tick wait (fixed: `maxTicks` 60); `everyBlockLootTableExists` found 16 blocks with no
  loot table (backlog, E4/E5). The main-menu screenshot now waits 40 ticks for the fade.
- [x] **E0e `PLAYTEST.md`.** The play-test guide, one section per system, filled by the
  units: setup (commands, items, where to go), steps, expected result, and how the
  original behaved where it differs from vanilla. Ends with the end-to-end playthrough
  paths E30 writes. *Result:* `PLAYTEST.md`: running the tests and reading the results,
  reporting a problem, one section per unit E1-E29 (the three tests so far listed under
  E4, E12 and E26), and the playthrough paths' place for E30.

### Core
- [x] **E1 Bootstrap and registration**: `LOTRMod`, `LOTRModClient`, init order,
  registries, `LOTRCreativeTabs`, `LOTRSounds`, `LOTRParticles`, `LOTREffects`,
  `LOTRDamageTypes`, tags, `fabric.mod.json`. *Result:* the original's `preload`, `load`,
  `postload` and `onServerStarting` traced step by step; each step is ported or given to
  the unit that owns it (the *Hub map*'s new `LOTRMod` entry), as are its static helpers.
  Checked and matching: init order (items before the millstone recipes, blocks before the
  legacy tables and world gen, payload types on both sides before any handler), the ten
  tabs, the sound events (the seven original names not registered are unused by its code
  (`aurochs.death`: the aurochs died with `aurochs.hurt`, as the port does; `misc.heyguys`),
  vanilla's crossbow sounds by rule, and the excluded rabbit), the two damage types
  (armour-bypassing through the tag; `LOTRDamage.frost` was never dealt by anything, only
  tested, so it is not ported), `LOTREffects`. Kept modern (rule): `plant_hurt`'s 0.1
  exhaustion (1.7.10's `setDamageBypassesArmor` zeroed hunger; today's thorny blocks, cactus
  and berry bush, take 0.1). Readability: inline qualified names made imports in `LOTRMod`,
  `LOTRModClient` and `LOTRCreativeTabs`. Comments: the tabs' header (it still said only the
  first tab was ported), the tab-order note and a comment above the wrong method; the
  sounds' header ("the four names the gate used") and its horn note; a debugging story in
  the beacon hook; `MOD_ID` documented as the logger's name only. Game tests:
  `LOTRRegistryGameTests` (`everyItemInACreativeTab`, `damageTypesBypassArmour`).
  The display name stays the port's (user; register). Done at the user's word: the fifteen
  projectile and the plate dispenser registrations moved from `LOTRMod` into
  `LOTRDispenserBehaviours.init` (same place in the start-up order), and
  `LOTRModClient.onInitializeClient` split into twelve named steps (models and particles,
  tooltips, block colours, block-entity renderers, entity renderers and layers, GUI
  renderers, screen hooks, the horn screen, the client systems, menu screens, payload
  receivers, the beacon screen); every statement kept, checked by script, and the order of
  everything that shares an event or draws a HUD layer unchanged. First run (user): the tab
  test listed eleven items the original also gave no tab (the six crops, goran and Cargoran,
  the mechanised rail, the dyed feather, the Utumno entrance brick); they join its kept-out
  list.
- [x] **E2 Config and options**: `common/config` against `LOTRConfig`, `LOTROptions`,
  `LOTRConfigBiomeID` — every option exists, has the original's default, and is read
  where the original read it. *Result (2026-10-29):* all 92 of the original's
  `config.get` calls checked: 86 are read with the original's category, name, type,
  default and comment ("Melee attack meter" was dropped with the meter, G4c; at the
  user's word on 2026-10-29, "Enable Attack Cooldown?" with it, and the 1.7.10
  workarounds "Mutton Drops", "Fix render distance", "Fix /msg exploit" and "Playerdata
  clearing interval"); each one's
  readers traced from the original's classes to the port's (every option is read by its
  system but the ones the register lists), `onConfigChanged` is the config screen's save
  and `load()`, the login sync carries the original's seven values, and `LOTROptions`'
  six ids match the Options screen and `SetOption`. `LOTRConfigBiomeID` set numeric biome
  ids: nothing to port (register).
  **Fix:** the enchanting table refused the click on the client too (`LOTRConfigRules`);
  a client-side FAIL never reaches the server in Fabric, so the one-time "enchanting is
  disabled" message could never be sent. Now refused on the server only, as
  `onPlayerInteract`'s `!world.isRemote`.
  **Readability** (behaviour-neutral): `LOTRConfig` -- the header rewritten (it said
  options still waited on their systems; it now lists the ones nothing reads), the unused `MIN_PLAYER_DATA_CLEARING_INTERVAL` removed, the timelapse
  interval's clamp back after its read; `LOTRConfigFile` -- imports for the qualified
  names, `options()` no longer creates an empty category it is asked about, its comments
  say name order (not "the file's order"); `LOTRConfigRules` -- the header names the
  original handlers; `LOTRMenuNetworking.CONQUEST` renamed `CONQUEST_KILLS`
  (`LOTROptions`' name) and the ids marked as `LOTROptions`.
  **Checks:** `LOTRConfigGameTests` (`everyOriginalOptionHasItsDefault`,
  `configFileKeepsTheOriginalLayout`, `enchantingTableRefusedWithMessage`); PLAYTEST E2.
  To E8: `onItemPickup`'s dechant (backlog).
- [x] **E3 Mixins**: all 33 common and 25 client mixins — each justified (what original
  behaviour it carries, why no Fabric event does), targets still right for 26.2, no
  conflict with Sodium or Mod Menu. *Result (2026-10-29):* every mixin traced to the
  original method it carries (each header names it) and checked against it; none has a
  Fabric API event in its place (no event for despawn, block place, bone meal growth,
  sapling growth, fire spread, exhaustion, fish loot, chat names, tints, fog, sky, clouds,
  weather or the loading screen); all apply in 26.2 (the game test server and the user's
  play). Sodium 0.9.2's mixins read from the jar: its cloud `@Overwrite` (`buildMesh`) is
  below the port's `render` cancel; its `Biome` overwrites, camera, sky and entity-culling
  hooks touch other methods. Mod Menu has none on these classes.
  **Fixes:** (1) Under Sodium, Middle-earth's tints were lost in the world: Sodium's chunk
  builder reads biome colours through its own `LevelColorCache`, never
  `ClientLevel.calculateBlockTint`, so grass and leaves lost their variant colours and the
  biomes' own, and water its north-to-south shade. New `@Pseudo`
  `LOTRSodiumColorCacheMixin` gives Sodium's cache the same `LOTRBiomeColoursClient`
  colours; `LOTRClientMixinPlugin` adds it only when Sodium is loaded, so Mixin never warns
  about the missing class without it (seen in the first client test run). (2) Fences joined walls but not fences of another kind;
  the original's `canConnectFenceTo` took any `BlockFence` (`LOTRFenceBlockMixin`).
  (3) Fast travel was stopped by a movement key while standing still on foot; the
  original's `processInput` was the riding-steer packet, so only a mounted player's keys
  counted, and on foot only a change of position (`LOTRServerGamePacketListenerMixin`).
  **Readability** (behaviour-neutral): `LOTRSoundBufferLibraryMixin` `@Redirect` →
  `@WrapOperation` (chains with other mods' hooks instead of clashing);
  `LOTRProjectileWeaponItemMixin`, `LOTREnvironmentProbeMixin`, `LOTRLevelLoadingScreenMixin`
  qualified names imported, the loading screen's fade named `UTUMNO_FADE_TICKS` and its
  members ordered; headers for `LOTREntityRenderStateMixin` and the two halves of
  `LOTRPlayerMixin`.
  **Checks:** `LOTRMixinGameTests` (`everyMixinApplies`, `fencesJoinFencesAndWalls`), the
  client audit in `LOTRClientGameTests`; PLAYTEST E3.

### Blocks and items
- [x] **E4 Blocks** (`common/block`, 86 classes, the six block registries): split by
  registry — E4a building, E4b decoration, E4c utility, E4d food, misc and combat blocks.
  Properties (hardness, resistance, tool, sound, light, flammability), shapes, states,
  behaviour, loot, models, CTM. *Result (2026-10-29):* done through its sub-units below:
  fixes to white sand, the coral reef, banana and date palm leaves, the Ungoliant web's
  sound, the mod's item fuels, the sixteen loot-less blocks and the crop item models; the
  mossy Mordor rock look restored beside the port's block (user); ivy and red ivy await the
  user (backlog).
  - [x] **E4a Building blocks** (`LOTRBuildingBlocks`): properties against each original
    block's class and `LOTRMod` setters, loot, models, CTM. *Result (2026-10-29):* all 832
    entries checked by script: each port block found through its display name (the
    original's `tile.lotr:<name>.<meta>`), the original's hardness, blast resistance
    (1.7.10's `setResistance` x 3 / 5, raised to the hardness), sound, light and harvest
    level replayed from its class chain and `LOTRMod`'s setters, and compared; stairs, slabs
    and walls copy their base (register). Everything matched but two: **white sand** was
    hardness 0.6 with gravel's sound (`LOTRBlockSand`: 0.5, sand; `registerFalling` now
    takes the sound and map colour) and the **coral reef** blast resistance 5 (its
    `setResistance(5)` is 3). Per-meta lights (`getLightValue`: glowing dwarven brick 15,
    Edhelvir, Durnor and gulduril blocks, the burning/glowing Utumno bricks 12) match. Loot:
    the ores' and gems' items, counts, Fortune (vanilla's `ore_drops` is 1.7.10's formula),
    Silk Touch and XP, coral, red clay and obsidian gravel all as the original. Fire info as
    `LOTRMod.load`'s loop. CTM: the original's connected blocks (dwarven gold, silver and
    mithril bricks, the mithril block, cobblebrick, daub; gates in E4c) are the port's;
    `LOTRConnectedBorderTypes`' comment listed them as still to come and promised plates and
    birdcages, which never connected -- corrected. **Checks:**
    `LOTRBlockGameTests.buildingBlocksKeepTheirStrength`. **To the user:** "Mossy Mordor
    Rock" (backlog).
  - [x] **E4b Decoration blocks** (`LOTRDecorationBlocks`). *Result (2026-10-29):* all 352
    entries by the E4a script (fences, stalactites and the banners -- entities in the original --
    copy or stand apart), then by hand: leaves 0.2 and grass (vanilla `BlockLeaves` set them),
    saplings and flowers 0 and grass, the hithlain rope's light 5, double torches lit only at
    the top, the bare grapevine post 2.0 / 3 (its `setResistance(5)`), chandeliers 14, bird
    cages and treasure piles as the original. Loot: saplings at vanilla's table (1.7.10's
    `calcFortuneModifiedDropChance` gives the same 1/20, 1/16, 1/12, 1/10), the fruit drops
    and their odds, shears-only Mordor plants, fallen leaves and moss, the thistle always
    itself, tall grass seeds as vanilla, ice stalactites only by Silk Touch, corn and berry
    bushes with their crop. **Fixes:** banana leaves dropped their sapling one in 20 and date
    palm one in 20 -- the original's `getSaplingChance` gave 9 and 15 (`LOTRBlockLootProvider`
    and the two generated tables); the Ungoliant web stepped like stone (no sound set, as
    1.7.10's cobweb) -- now 26.2's cobweb sound (rule). **Checks:**
    `LOTRBlockGameTests.decorationBlocksKeepTheirStrength`. **To the user:** ivy and red ivy
    (backlog).
  - [x] **E4c Utility blocks** (`LOTRUtilityBlocks`; the crafting tables, gates, doors,
    rails, crops, signs). *Result (2026-10-29):* all 219 entries by the E4a script and by
    hand -- no fix needed. Doors and trapdoors 3.0 wood, forges 4.0 (lit 13), the hobbit oven
    3.5, the beacon 0 / 3 (lit 15), gates by `LOTRBlockGate.createWooden` 4 / 3,
    `createMetal` and `createStone` 4 / 6 and the dwarven gate 4 / 6, beds 0.2 wood, the
    mechanised rail 0.7 metal, troll totems, dart traps, chests, the millstone, orc chain,
    Ent jar and Table of Command, the elven and Morgul portals (unbreakable, glass, light 13)
    and the Utumno portal pieces (unbreakable) all as the original; the crafting tables'
    wood sound is the user's (B5, register). Loot: doors from the lower half, beds from the
    foot, crops their produce when ripe or their seed, with 3 + Fortune seed tries at 8 in 15
    (1.7.10's `BlockCrops`); carved signs nothing (E4f). **Checks:**
    `LOTRBlockGameTests.utilityBlocksKeepTheirStrength`.
  - [x] **E4d Food, misc and combat blocks** (`LOTRFoodBlocks`, the rest). *Result
    (2026-10-29):* all 45 entries (26 food, 12 misc, 7 combat) by hand -- no fix needed.
    Placeable food 0.5 cloth, hanging fruit 0 / 0.6 wood, plates instant with their own
    sounds, the barrel 3 / 3, the eleven vessels with `LOTRBlockMug`'s subclasses' sizes and
    sounds (goblets metal or wood, glass and bottle glass, skull cup and horns stone, clay
    mug stone), Khamûl's fire jar (`LOTRBlockRhunFireJar`) 0.5 stone, the orc bombs 3 / 0
    metal; the rock buttons and pressure plates copy their rock. Loot: E4f's
    `noLootTable` vessels and barrel.
  - [x] **E4e Block behaviour classes** — each `LOTR*Block` class against its `LOTRBlock*`
    original (use, ticks, shapes, states; `onBlockInteract`'s gates, tables, kebab stand,
    weapon rack, plates, placeable food, mugs, ent jar, mechanised rail), with the
    readability and comment pass. *Result (2026-10-29):* by hand -- the gate (flood fill
    sixteen deep in the gate's plane, matching facings and state; redstone only when powered
    or a power source changed; the stone or wooden sound pair by material; the ranged-weapon
    and gate-in-hand exceptions; shapes, seams and placement), the faction crafting tables
    (alignment 1, else smoke and the message), the weapon rack, placeable food (six bites,
    whole drop only uneaten, a solid floor), the Ent jar (draught, bowls, Fangorn brewing,
    water by bucket and vessel), the chandelier (`canSupportCenter` takes what
    `canBlockStay` listed) -- then by script, every original class's behaviour overrides
    (`onBlockActivated`, `updateTick`, `randomDisplayTick`, `onEntityCollidedWithBlock`,
    `onNeighborBlockChange`, `canBlockStay`, `onBlockAdded`, `breakBlock`, `onBlockPlacedBy`,
    the redstone ones, ...) matched to the 26.2 method on its port class; each gap traced to
    a vanilla superclass (chests, forges, the oven, farmland, double plants), a block entity
    (`preRemoveSideEffects` drops the plate's food, the rack's weapon, the millstone's
    contents; the dwarven door clears its other parts), `LOTRBlockParticles` (the corrupt
    mallorn's Morgul sparks) or a register rule (waste as soul sand). No behaviour fix.
    **Readability:** qualified names imported in fifteen classes (`LOTRKhamulsFireBlock`,
    `LOTRKhamulsFireJarBlock`, `LOTRBlocks`, `LOTRAnimalJarBlock`, `LOTRGrapevineBlock`,
    `LOTRUtilityBlocks`, `LOTRSaplingGrowth`, `LOTRBuildingBlocks`, `LOTRWeaponRackBlock`,
    `LOTRRopeBlock`, `LOTRPortalBlock`, `LOTROrcBombBlock`, `LOTRMudGrassBlock`,
    `LOTRMillstoneBlock`, `LOTRBedBlock`); `LOTRChandelierBlock` given its header.
    **Checks:** `LOTRBlockGameTests.gateOpensAsOne`.
  - [x] **E4f The hub's block handlers** (2026-10-29): `onBlockBreak` (trees' anger and
    the Fangorn penalty in `LOTRTreeDefence`; rotten logs and beams exempt as in the
    original, whose `isWood` was `BlockLog` only; grapes and the vines under them in
    `LOTRDorwinionGuardEntity.initVineyardDefence`), `onBlockBreaking` (E3's mixin),
    `onUseHoe` (mud and mud grass to mud farmland, under a grapevine too), `onUseBonemeal`
    and `onSaplingGrow` (E3's mixins), `canPistonPushBlock` (E3) -- all as the original.
    `onHarvestCheck`/`getBlockDrops` (shears take cobwebs whole) are vanilla in 26.2.
    **Fix:** `getBurnTime`'s own fuels were missing -- Durnor 600, Block of Durnor 6000,
    the mallorn stick 100, the mallorn tools and sword 200, sugar cane, reeds, dried reeds
    and corn stalks 100 -- now in `LOTRBlockBehaviours.fuel` (the block fuels there already
    matched). **Backlog done:** the sixteen blocks without a loot table are
    `noLootTable()` (vessels, barrel and kebab stands drop through their block entities;
    the carved signs dropped nothing), and the crop items have models. **Checks:**
    `LOTRBlockGameTests.modFuelsBurn`; `everyBlockLootTableExists` should now pass.
- [x] **E5 Block entities and menus** (`common/blockentity`, `common/inventory`, their
  screens and renderers): E5a forges, unsmeltery, millstone, barrel/brewing, kegs; E5b
  chests, beacons, traps, signs, spawners and the rest. *Result (2026-10-29):* no behaviour
  fix needed. **E5a:** the forge's tick is `LOTRTileEntityForgeBase.updateEntity` step for
  step (burn down, refuel when out and something can smelt, one shared timer, every lane at
  200), the four forges' alloys and special smelts as `LOTRTileEntityOrcForge`, `Dwarven`,
  `Elven` and `AlloyForge` (the orc forge's spoiling takes today's `#wolf_food`, fish too --
  rule), the unsmeltery's yield (80%, by wear, then 70-100%, from the item's own recipes) and
  400 ticks, the millstone's 200 ticks and its recipe list (the 25 cracked pairs among them),
  the barrel's 12000-tick strengths with the extra wait at potent before full, and the
  hobbit oven's nine lanes at 400 cooking only what comes out as food, pipe-weed or dried
  reeds. **E5b:** the dart trap, kebab stand, beacon, Ent jar and troll totem keep the
  original's figures; every menu lays the player's inventory where its container did (the
  forge at 151, the anvil 116, ...); the pouch beside a chest minecart is
  `LOTRPouchNetworking`; the mob spawner (a vanilla duplicate, D2) and the spawner chests
  (`LOTRSpawnerChests`) are accounted for. Save keys differ from the original's in places
  (vanilla's container helper, modern field names): nothing to carry over, as no 1.7.10
  world opens in 26.2. **Readability:** qualified names imported in `LOTRBeaconBlockEntity`,
  `LOTRBlockEntities`, `LOTRForgeBlockEntity`, `LOTRHobbitOvenBlockEntity`,
  `LOTRUnsmelteryBlockEntity`, `LOTRAnvilMenu`, `LOTRPouchMenu`; `LOTRCraftingMenu` names
  `LOTRContainerCraftingTable`. **Checks:** `LOTRBlockEntityGameTests`
  (`dwarvenForgeMakesDwarvenSteel`, `hobbitOvenCooksOnlyFood`).
- [x] **E6 Items** (`common/item`, the six item registries): E6a materials and misc,
  E6b food, drink and vessels (`LOTRFoods`, `LOTRPotionChanges`), E6c melee weapons and
  tools (`LOTRToolMaterials`), E6d ranged weapons, ammunition and dispenser behaviour,
  E6e armour and equipment models, E6f story items (Red Book, lore books, pouches,
  coins, banners, the Ring). *Result (2026-10-29):* by script against `LOTRMod` and
  `LOTRMaterial`: every food's heal and saturation (`LOTRItemFood`, the stews, berries,
  kebab, man-flesh, maggoty bread's hunger 20 s at 40%); all 44 tool materials (uses,
  speed, damage, harvest level, enchantability; eleven under the port's faction names --
  Morwaith for Moredain, Lindon for High Elven, ...); every armour material and its
  variants against `toArmorMaterial` (durability round(uses x 0.06), points
  round(protectionBase x protection x 25)); all 169 melee weapons, each dealing the
  original's `lotrWeaponDamage` in all (register); the bows' draw times and damage factors,
  the crossbows' materials and the sling. The hub's item handlers: cauldron washing (pipe,
  hat and feather, robes, pouches, poisoned daggers, the moon chisel) and mug filling
  (`LOTRCauldronWashing`), milking into a vessel from a cow, aurochs or zebra
  (`LOTRInteractEvents`), poisoned drinks on the drink's consumable (`LOTRPoisonedDrinks`),
  the pouch on pickup (E3) and on a chest minecart (E5); the bottle and potion set down as
  vessels (`LOTRVanillaVessels`); the oak fence's joins (E3's fence mixin). Item behaviour
  overrides matched by script to 26.2 methods, each gap a vanilla component (food and
  drink use time and animation), the weapon rule (bows, crossbows, spears, trident) or
  the dropped sword block. No behaviour fix. **Readability:** qualified names imported in
  eighteen item classes; `LOTRToolMaterials`' header said the armour half was still to be
  ported (it is in the same file) -- corrected. **Checks:** `LOTRItemGameTests`
  (`weaponsAndArmourKeepTheOriginalsFigures`, `foodKeepsTheOriginalsFigures`,
  `toolMaterialKeepsTheOriginalsFigures`). The command horn, the vanilla leaves and the
  cake stay the port's (user, register).
- [x] **E7 Recipes and crafting tables** (`common/recipe`, data recipes, the faction
  tables, transcribed recipes, the config-driven removals). *Result (2026-10-29):* no fix
  needed. By script: every one of the original's 1533 crafted or smelted outputs has a
  recipe in the port, but the vanilla duplicates (vanilla-wood doors, gates and trapdoors,
  copper, red sandstone, the armour stand, mutton, rabbit, vanilla stone stairs and walls)
  and `uncraftableUnsmeltingRecipes` (the Utumno, Gondolin, Arnor, Black Numenorean, barrow
  and Taurethrim gold gear, the blacksmith hammer: unsmelting only, never crafted); and per
  faction table, no original recipe is missing from its table -- the shared lists
  (`commonOrcRecipes`, `commonElfRecipes`, ... in `LOTRCraftingTable.Groups`) spread as the
  original's, checked by hand for the moon-chisel, kaftans and Dalish crackers. The
  iron, gold and diamond horse armour, the dirt and jungle-mud paths are there.
  `onCrafting`'s side effects (each table's achievement, saddle, bronze, apple crumble,
  rabbit stew, salted flesh, mithril-trimmed brick, orc bombs, the Utumno keys) are
  `LOTRAchievementEvents.onCrafting`; the config removals were E2's. **Readability:**
  `LOTRBrewingRecipes`' qualified name imported; `LOTRFactionCraftingRecipe` names the
  original lists. **Checks:** `LOTRRecipeGameTests.everyFactionTableHasRecipes`.
- [x] **E8 Modifiers and enchanting** (`common/enchant`, `LOTRModifiers`, anvil, the
  weapon-stats tooltip). *Result (2026-10-29):* all 57 of `LOTREnchantment`'s modifiers by
  script (value, roll weight, skilful) -- match. The random roll (`applyRandomEnchantments`:
  65% one, 10% two, 80/15 when skilful; weight x 100, `getSkilfulWeight`'s ^0.3 and x 0.15,
  a third for non-tool modifiers on a tool, incompatibles struck after each draw, the
  barrow blades' Wightbane and Sting's Spiderbane first), the durability saves and the
  speed, reach, tool and ranged factors as the original. The anvil's figures (the 2-second
  reforge cooldown, a quarter of durability per material, the combine bonus) as
  `LOTRContainerAnvil`, vanilla enchantments priced by 26.2's `getAnvilCost` (1.7.10's
  weight table, 1/2/4/8). **Fixes:** (1) the anvil priced each vanilla enchantment on the
  input 1 + level x cost; the original's `++numEnchants` made it 1, 2, 3, ... (by its place in
  the list) -- now so (`LOTRAnvilMenu`). (2) Without vanilla enchanting, XP orbs were removed
  only in Middle-earth; `onEntityJoinWorld` tested `LOTRWorldProvider`, Utumno's too -- now
  both (`LOTRModifiers`). (3) The E2 finding: a picked-up stack loses its vanilla
  enchantments at once with "Enchanting: Auto-remove vanilla enchants", as `onItemPickup`
  did (`LOTRItemEntityMixin`). **Readability:** `LOTRModifiers`' qualified names imported.
  **Checks:** `LOTRModifierGameTests` (`banesComeWithTheirBlades`,
  `randomRollsKeepToTheirWeights`).

### Player and world state
- [x] **E9 Player data, saved data and networking**: every `LOTRPlayerData` field → its
  attachment (key, default, `copyOnDeath`, sync), `LOTRLevelData`, the `SavedData`s,
  all 27 payload classes (direction, validation, audience); what the client knows after
  login, respawn, dimension change, fast travel and a server restart; static per-player or
  per-world state cleared on logout / level unload (`LOTRFastTravel.PENDING`,
  `LOTRPortals.PLAYERS_IN_*_PORTALS`, `LOTRWorldTypeMiddleEarth.AWAITING_LOAD`,
  `LOTRBeaconBlockEntity.LOADED`, ...). Split E9a–c as needed. *Result (2026-10-29):*
  **E9a, player data:** all 64 of `LOTRPlayerData`'s keys mapped to an attachment, a
  `SavedData` or a reason. Not kept: the death point (the respawn uses the position at
  death), `TakenAlignmentRewards` (never read in the original), `Chosen35Align`/`Pre35Align`
  (the 1.7.10 3.5 migration); the chat-bound fellowship and invites live in `LOTRFellowships`,
  `QuestData.Pouches` is "Pouches" in `LOTRMiniQuests`. **Fixes:** seven attachments saved a
  bare value or a port-made record instead of the original's key -- now `FemRankOverride`,
  `ConquestKills`, `TeleportedME`, `StructuresBanned`, `Shield`, `Achievements`,
  `SentMessageTypes` (`Message`/`Sent` entries) and alignment's `AlignmentMap`
  (`Faction`/`AlignF`), `PledgeFac`, `HideAlignment`; each still reads the port's earlier
  form (`Codec.withAlternative`; alignment's fallback corrected in E20, as its first form broke saving empty data) until release (user, 2026-10-29; marked `TODO(release)`, E32). **E9b, level data:** `LOTRLevelData`'s keys all present but
  `SavedDifficulty`/`DifficultyLock`, which 26.2's `level.dat` holds. **E9c, networking:** the
  46 serverbound receivers (the original's 55 packets; the four fellowship toggles are one
  `Do`, the anvil, coin exchange, cracker and trade buttons go through vanilla
  `clickMenuButton`, mount control through vanilla rider input, `AlignmentChoices` was the
  3.5 migration) check what the original checked: op for the map teleport, the hiring player
  for unit commands, owner or admin in `LOTRFellowships`, the open menu for anvil, barrel,
  pouch and unit trade, the held item for horn, sword and branding iron, the carver for signs,
  the editor for beacons, `canPlayerEditBanner`. The port is stricter in two places (a
  64-block reach for banners, a blank fellowship rename refused). **Fix (user, 2026-10-29):**
  `LOTRPacketEditNPCRespawner` took the destroy from anyone who sent a respawner's entity id
  (only the settings needed creative), so a modified client could break every loaded
  respawner; now the whole packet needs creative, as the screen does (`LOTRMenuNetworking`,
  register entry). The client caches
  (fellowships, waypoints, quests, map locations, invasion HUD, speech, fast-travel timer)
  clear on disconnect, and the server sends them again on join; synced attachments follow
  respawn and dimension changes. **Fix:** `LOTRBeaconBlockEntity.LOADED` was never cleared,
  so a second world opened in the same game inherited the first's beacon positions and the
  spread looked their block entities up -- now cleared on server stop (`LOTRBlockEntities`).
  The other statics prune themselves (`PENDING` on disconnect, the portal maps and
  `AWAITING_LOAD` once their player is gone, the spawner tick maps per dimension).
  **Readability:** `LOTRPackets`' handlers no longer hand themselves to the server thread
  (Fabric already runs them there; the comment saying otherwise removed), its header and
  qualified names; `LOTRBannerNetworking`'s name request looks the banner up once.
  **Checks:** `LOTRPlayerDataGameTests` (`attachmentsKeepTheOriginalsKeys`,
  `fellowshipActionsNeedTheOwner`).
- [x] **E10 Factions and alignment** (`common/fac`): factions, ranks, relations,
  pledging, alignment gain and loss everywhere it happens, alignment zones,
  `LOTRBannerProtection`, the alignment commands. *Result (2026-10-29):* checked by script
  against the original: all 481 statements of `LOTRFaction.initAllProperties` (relations,
  ranks, titles, achievements, control zones -- the port's inlined zone coordinates resolved
  against `LOTRWaypoint`) in the same order, the 24 achievement categories, and all 191 NPC
  kill bonuses (`LOTRAlignmentValues.Bonuses` against each entity's `getAlignmentBonus`). By
  reading: every `LOTRFaction`, `LOTRFactionRank`, `LOTRControlZone`, `LOTRAlignmentValues`,
  `LOTRFactionBounties` and `LOTRFactionRelations` method; `LOTRPlayerData`'s alignment,
  pledge, drain and cooldown methods (`LOTRPlayerAlignments`); every place alignment is given
  (kills and the hired-unit and self-defence rules, the Rohan horse, Fangorn trees, the
  vineyard, pickpocketing, marriage, mini-quests, bounties, invasions, `/alignment`,
  `/facRelations`); banner protection's check and hooks. **Fixes:** (1) faction data saved as
  a faction-keyed map and the region views as a region-keyed map; now `LOTRPlayerData`'s
  `FactionData` list (`Faction` beside `NPCKill`, `EnemyKill`, ...) and `PrevRegionFactions`
  list (`Region`/`Faction`), the earlier forms still read until release (`TODO(release)`,
  E32). (2) In singleplayer the client's relations handler cleared and refilled the very
  `HashMap` the server thread was reading; the overrides are now an immutable snapshot
  swapped whole (`LOTRFactionRelations.setOverrides`). `addAlignment` reads the pledge once
  before the kill's bonus loop where the original read its field each time -- the same
  result, as the loop cannot break the pledge. **Optimization:**
  `getRelations` (asked on every NPC's target search) allocated a pair and did two hash
  lookups per call -- now a table by ordinals, rebuilt on any change; the playable-faction
  list is built once; the alignment and conquest number formats are kept per thread instead
  of made per call (the HUD formats every frame). **Readability:** `LOTRFactionRelations`
  header, its maps private; a stale comment (the broken-pledge popup "not yet" ported) and a
  misplaced doc comment in `LOTRPlayerAlignments` fixed; qualified names imported in
  `LOTRPlayerAlignments`, `LOTRFactionRank`, `LOTRRankOptions`, `LOTRNPCKillEvents`.
  **Checks:** `LOTRFactionGameTests` (`relationsFollowDefaultsAndOverrides`,
  `bonusesFollowThePledge`, `breakingAPledgeCostsAlignment`); `FactionData` and
  `PrevRegionFactions` added to `attachmentsKeepTheOriginalsKeys`.
- [x] **E11 Time, date and environment**: `LOTRDate`, `LOTRTime`, the day/night clock,
  New Year, `LOTRDrunkenSpeech`, `LOTRChatEvents`, region effects (Mirkwood corruption,
  Morgul Vale, burn and frost). *Result (2026-10-29):* audited against `LOTRDate`,
  `LOTRTime`, `LOTRDrunkenSpeech`, `LOTRChatEvents`, `LOTREventHandler.onServerChat` /
  `onLivingUpdate` / `onLivingHurt` and `LOTRTickHandlerServer.onWorldTick`. The Shire
  Reckoning (months, leap years, day names, the day turning with Middle-earth's 48000-tick
  clock, kept in `LOTRLevelData` and sent to every player), the clock's timelines (day markers
  and the eight-day moon, doubled), New Year's fireworks, drunken chat and titles in chat, and
  the Mirkwood, Morgul Vale (twice over, as the original) and Near Harad effects all match.
  `LOTRTime`'s own counters are 26.2's world clock (D10); the seasons' grass colours and
  `shouldOakUseBiomeColor` were never called in the original, and its frost-damage hook
  checked a damage source nothing dealt -- none ported. `LOTRChatEvents`' achievement hover
  is `LOTRAchievement.getAchievementChatComponent`. **Fix:** `decreaseAlcoholTolerance` was
  never ported -- tolerance now falls a point for every day (24000 ticks) online
  (`LOTRAlcoholTolerance`). **Fix (user, 2026-10-29):** the original's `Date.decrement`
  stepped back a month only below day 0, so dates before 22 Halimath 1401 passed a day 0 of
  every month; now it goes from the 1st to the previous month's last day. **Optimization:** the region effects ran for every living thing
  every tick in every dimension; they now stop at once outside Middle-earth, test for the
  Shire before rolling the bounders' chance, and search for a nearby marsh wraith only after
  the block test that (as in the original) never passes, instead of before it, on every
  entity in the Dead Marshes every tick. **Register:** drunken `/say` and `/msg`; the day 0 fix. **Checks:** `LOTRTimeGameTests` (`shireReckoningCountsTheDays`,
  `drunkenSpeechKeepsToItsChance`).

### Creatures
- [x] **E12 NPC core** (`common/entity` base classes, `entity/ai` 47 goals, `npc/hire`,
  `npc/trade`, speech, names, drops, respawning, `LOTRSquadrons`): E12a base NPC and AI,
  E12b hiring and units, E12c trading and coins, E12d speech, names and lore. *Result
  (2026-10-29):* B16a/b (all 45 goals against the original's 56, the NPC base, family,
  names and speech byte-identical) and G1–G2 (`hire/`, `trade/`) had audited these line by
  line; E12 re-checked what they did not: **E12a** `LOTREntityNPC` against `LOTRNPCEntity`
  method by method under its 26.2 names (hurt, damage, melee -- the original's Sharpness
  counted twice, at 0.75 in the weapon's figure and whole again, as here -- kills, targets,
  despawning, experience, falls, the update, home-keeping, the open-screen halt) and every
  save key (all present); every unmatched original goal accounted for (merged, the excluded
  rabbit's, or Sauron's, never registered); the hub rows: target concealment (rangers,
  wardens, resting huorns, the hithlain cloak) and the kill and interact handlers (E10).
  **E12b–d** the hired-unit and trader ticks. **Optimization:** the NPC target search, run by
  every NPC every other tick, did a line-of-sight raycast on each player in range before the
  alignment test that rules most out -- now after it; and choosing among candidates re-ran an
  8-block entity search on every comparison of its sort (2(n-1) searches a choice, and
  n log n for a command sword's order) -- now one search for all the candidates
  (`LOTRNearestAttackableTargetGoal.bestTarget`, the same choice). **Checks:**
  `LOTRNPCGameTests.orcTargetsItsFoes` (the nearer of two Gondor soldiers; a player only below
  zero with Mordor).
- [x] **E13 NPCs by faction** (`entity/npc/*`, 458 classes): E13a Hobbits, Bree, Rangers,
  Dale; E13b Elves, Ents; E13c Dwarves; E13d Gondor, Rohan, Dorwinion, Dunland; E13e
  Mordor, Isengard, Gundabad, Angmar, Dol Guldur, orcs, half-trolls; E13f trolls, wargs,
  spiders, wraiths; E13g Near Harad, Umbar, the Gulf; E13h Far Harad; E13i Rhûn;
  E13j characters and bosses. Stats, equipment, AI set-up, spawning rules, trades,
  drops, speech, renderers and models. *Result (2026-10-29):* B16d–i had checked every class
  by script (attributes, speech banks, trade and hire thresholds, riding, shields, capes, AI
  parameters, spawn equipment, drops, renderers and textures); E13 re-ran the checks over
  the port as it now stands, D15's Utumno creatures included: all 454 of the original's
  `LOTREntities` registrations are registered under their names or accounted for (the
  rabbit, fish and fish hook excluded; banners as block entities; the spear and falling
  fire jar as vanilla's); every NPC's effective attributes, the inheritance chain resolved
  on both sides, match -- those the original rolled or scaled (wargs, spiders, birds,
  scorpions) set the same way at creation, the mounted attack speeds, the Balrog's charge
  and the chieftain's rocks as LOTR attributes; every attack goal's speed, interval and range
  matches (the bombardiers' through the orc base). The hub row, hitByOrcSpear, is the
  melee spear's (register, D7c). **Optimization:** the faction classes' own ticks search
  for entities only on timers or rare events (drunk speech, a trader's departure, family
  goals), as the original -- nothing to change. **Checks:**
  `LOTRNPCGameTests.npcsKeepTheOriginalsStats` (a Mordor orc's health, a Gondor soldier's
  accuracy, the chieftain's rock damage, a warg's rolled health).
- [x] **E14 Animals and mounts** (`entity/animal`, 37 classes, their renderers). *Result
  (2026-10-29):* B16c had checked all 33 against the original's 37 line by line (the rabbit
  and fish excluded; its fixes: NPC mounts saddled, horse armour on the horse only, rugs,
  bones, songbirds, milking, the Shire pony's chest) and B16i the renderers; E14 re-ran the
  checks: both trees have 37 files in `entity/animal`, the original's classes all accounted for;
  every effective attribute matches -- the hostile mounts' attack damage
  (`createHostileAttributes`: boar and elk 3, rhino 4), the elk's, boar's and rhino's health
  and speed changes at spawn, the birds' and butterflies' rolled speeds and the scorpion's
  by its size set the same way at creation; the hub rows (zebra milk, `LOTRInteractEvents`;
  the horse inventory and jump strength, vanilla's own now). **Optimization:** the animals'
  ticks search for entities only on timers (the crocodile, the midges), as the original --
  nothing to change. **Checks:** `LOTRAnimalGameTests.animalsKeepTheOriginalsStats`.
- [x] **E15 Other entities**: projectiles, item entities (banners, rugs, falling
  treasure, barrels, trophies), the invasion spawner, portal and fx entities. *Result
  (2026-10-29):* every class of the original's `entity/projectile`, `entity/item` and the
  entity package has its port class (banners and the wall banner as block entities, the spear
  and fishing excluded as vanilla's, the falling fire jar a falling block); each pair's
  numbers compared by script, and every one the port lacks read in the original: data-watcher
  slots, sizes now given at registration, degree conversions, vanilla's own arrow life,
  gravity and pickup sound, the barrel's copy of the 1.7.10 boat (the port's barrel is
  26.2's boat), the trader respawn's bounding-box trick and the falling treasure's 256-block
  world -- and the throw speeds all present (fire pot 1.2, Gandalf's fireball 1.5, the mystery
  web 0.5; the rock's 0.75 overwritten by its aim, as in the original). The hub rows: the full
  galvorn set turning arrows, bolts and darts (`LOTRArmourSets`); `onMinecartUpdate` is
  empty in the original; banners start tracking as block entities. **Optimization:** the one
  portal and the stone trolls (vanilla's despawn check) aside, no entity here searches others
  each tick -- nothing to change. **Checks:** `LOTREntityGameTests.galvornTurnsArrows`.
- [x] **E16 Spawning and invasions** (`world/spawning`, `LOTRSpawnDamping`, invasions,
  warhorns, conquest-driven spawning, the Grey Wanderer tracker, event spawners).
  *Result (2026-10-30):* read line by line against the original: `LOTRSpawnerNPCs`,
  `LOTRSpawnDamping`'s cap, `LOTRGreyWandererTracker`, `LOTRBiomeSpawnList`'s entry choice. By
  script: all 91 spawn lists entry for entry, all 158 invasion entries in order and the
  icons; `LOTRSpawnerAnimals`, `LOTREventSpawner` (Gollum and the Grey Wanderer's arrival
  now in it), `LOTRTravellingTraderSpawner`, `LOTRInvasions` and the invasion spawner by their
  numbers only, with D12 and B-track audits behind them. `canCreatureSpawn` needs no port of
  its own (its one override, the slab, already fails the solid-top test). The natural spawner
  clears persistence after `finalizeSpawn` where the original cleared it before
  `onSpawnWithEgg`: harmless, as only bosses and characters start persistent and none of
  them copies it to a rider. `LOTRSpawnDamping` saves a type-to-damping map rather than the
  original's `Damping` list of `Type`/`Damp` (world data, not player data; left, and not worth
  a fallback). No bugs found. **Optimization:** `getRandomSpawnEntry` (three groups in up to
  196 chunks a cycle) built two HashMaps a call -- now arrays by position, same choices and
  same random draws. **Checks:** `LOTRSpawningGameTests` (`shireSpawnsItsHobbits`,
  `dampingShrinksTheCap`).

### World
- [x] **E17 Dimension, terrain and world types** (`LOTRDimension`, `LOTRChunkGenerator`,
  `LOTRChunkTerrain`, the biome source, `world/genlayer`, `world/noise`, both world types,
  respawn): against `LOTRChunkProvider`, `LOTRWorldChunkManager`, `LOTRWorldProvider*`.
  *Result (2026-10-30):* Track W's review and decisions stand. Read against the original: the
  whole genlayer stack (`LOTRGenLayerWorld.createWorld`, every layer, order and seed, the 1954
  world salt, classic's branch), `LOTRWorldChunkManager`'s variant choice, the respawn rules
  (the MER thresholds, Utumno's return, `getTrueTopBlock`). By number: `LOTRChunkProvider`
  against the generator and terrain, every genlayer class, `LOTRDimension`, the teleporter,
  the world types (nothing but colour masks and ids unmatched); the provider's sky and fog
  are `client/world` (D10g). The hub rows: the chunk data, watch and unload events and
  `performCleanup` are the `biome_variants` attachment's own, kept and sent with its chunk;
  world info replacement is 26.2's world clock. **Fix and optimization:** the original's
  `getBiomeVariantAt` read a loaded chunk's stored variants and only fell back to the layers;
  `LOTRWorldChunkManager.getBiomeVariantAt` always ran the layers, five voronoi-zoomed layers
  and the fixed-structure checks for one block. World generation needs that, but the NPC spawner
  called it for each of up to 588 groups a cycle: it now reads the chunk
  (`LOTRBiomeVariantStorage.getBiomeVariantAt`), the same variants as the generator stores
  `getBiomeVariants`' own results, and the method's false comment is corrected. **Checks:**
  `LOTRWorldGameTests.layersFollowTheMap` (the test server has no Middle-earth level, so the
  layers alone: Hobbiton in the Shire under two seeds, one seed the same twice).
- [x] **E18 Biomes** (`world/biome`, 182 classes): E18a the north and west, E18b
  Rhovanion and the east, E18c Gondor, Mordor and the south-west, E18d Harad and the far
  south, E18e variants and special biomes. Heights, colours, surface, decoration,
  spawn lists, music and ambience. *Result (2026-10-30):* D10f had converted the biomes whole;
  E18 re-checked by script: all 179 of the original's classes have their port class; every
  class's numbers compared, count by count, and the 28 that differ read (API helpers, the
  1.7.10 height 256 and 0-255 masks, structure placement's seeds gone to `LOTRLegacyStructure`
  by Track W's decision, the vanilla rabbit); all 169 registrations in `LOTRBiomes` match on
  temperature, rainfall, heights, colour, name and flags. Read: the Scrubland and Wasteland
  variants, the Tundra, Bushland, Lothlorien, Semi-Desert and Utumno biomes' differences; a
  village's `(String) null` biome is filled in by `LOTRBiome` (`setVillageBiome`). Hub rows:
  bonemeal's grasses and flowers (`LOTRBiomeBoneMeal`), the water colour
  (`LOTRBiomeColoursClient`); the Dead Marshes and Mirkwood checks, E11. Not read line by line:
  the other biomes' decoration code, which the numbers and D10f vouch for. No bugs found.
  **Optimization:** `LOTRBiomes.of`, asked in every living thing's tick, reads a registry holder's
  key directly, without `unwrapKey`'s two Optionals. **Checks:**
  `LOTRWorldGameTests.biomesAreFoundByHolder`.
- [x] **E19 Features and mapgen** (`world/feature`, `world/mapgen`: trees, plants, ores,
  caves, ravines, dwarven mines, roads, rivers, `LOTRDecoration`). *Result (2026-10-30):* all
  74 of the original's classes accounted for (the Mallorn Extreme, Mirk Oak and Web of
  Ungoliant in `structure/feature`, as Track W placed them). By script: each class's numbers,
  and the 11 that differ read; all 65 roads, waypoints and order; all 110 `LOTRTreeType` entries, vanilla's own shapes
  through 26.2's tree features (rule), the Mirk Oaks and Mallorn Extreme as structure trees. Read: Bushes,
  Yams, the flower features, the ravine with Gorgoroth's extra ones, and Reeds, whose standing
  column on the bed is the port's standing design; `onSaplingGrow` is
  `LOTRSaplingGrowth`. Not read line by line: the other features and `LOTRDecoration`, which
  has no one original class (`populate`, Track W). No bugs found. **Optimization:**
  `structureNear` and the mountain checks, asked for terrain cells across every chunk, cloned
  `values()` each call (several hundred waypoints); now cached arrays. **Checks:**
  `LOTRWorldGameTests.featuresAnswer`.
- [x] **E20 Structures and villages** (`world/structure`, `world/village`, the legacy
  structure planning, chest contents): split by faction as in B17. *Result (2026-10-30):* B17's
  transcription diff, block and chest checks and the user's pass in game stand. E20 re-ran the
  regression by script: all 373 of the original's classes accounted for, each class's numbers
  compared and the 10 that differ read (armour stands as entities, a Gondor Smithy's
  `setBlockMetadataWithNotify` that in the original hit the bedrock by the world's origin, the
  world's new floor). Hub rows: the timelapse (`LOTRStructureTimelapse`), the spawner's cooldown
  (`LOTRStructureSpawning`). **New check:** `LOTRStructureGameTests.everyStructureBuilds` builds all
  332 non-village spawner entries in the test world (330 stand, none throws). It found:
  **Fix 1:** `gulf_tower.strscan` uses a `TRAPDOOR` alias that `LOTRWorldGenGulfTower` never
  gave, so the tower threw, as the original's would, from its spawner and from Gulf Harad towns'
  generation; the alias is now given its `trapdoorBlock` (register). **Fix 2, a bug of E9a's own:**
  `LOTRAlignmentData.CODEC`'s `validate`, there to spot earlier saves, also ran on saving and
  failed on empty alignment data, which lost a player's whole `fabric:attachments`; it now chooses
  on reading by the earlier keys, and `LOTRPlayerDataGameTests.newPlayerSavesWithoutProblems`
  saves a fresh player. **Found, not changed:** a wild warg's or spider's rider is added in
  `finalizeSpawn` and again by `addFreshEntityWithPassengers`, which vanilla refuses with a logged
  "UUID of added entity already exists": log noise only. **Optimization:** nothing needed; block
  lookup is cached by block and metadata, planning runs once a chunk. Not covered by the test:
  villages built whole.
- [x] **E21 Portals and Utumno** (`LOTRPortals`, the teleporters, `LOTRUtumno*`, the
  Utumno generator and levels). *Result (2026-10-30):* read against the original: the Ring portal
  from a burning gold ring, the elven and Morgul portals from thrown items and the wait in them
  (`onPlayerTick`, `updatePlayerInPortal`), `LOTRTeleporterUtumno` both ways, Utumno's rules
  (mining with the Pickaxe of the Underworld, ice and buckets on the fire level, water freezing and
  boiling) and that each is wired to its mixin. By number: the teleporters, levels and Utumno's
  generator, nothing unmatched but 1.7.10's portal cache (`% 100`, `- 600`), which 26.2's POIs
  replace. No bugs found. **Optimization:** `LOTRUtumnoLevel.forY` no longer clones `values()` a call.
  **Checks:** `LOTRWorldGameTests.utumnoLevelsFollowTheirBases`; the test server has neither
  Utumno nor Middle-earth, so the rules and teleports themselves are checked in game.

### Progression and social
- [x] **E22 Map, waypoints, fast travel and conquest** (`world/map`, `client/map`, the
  map screen, roads on the map, custom waypoints, conquest). *Result (2026-10-30):* by script:
  all 274 waypoints (region, faction, coordinates, order); each `world/map` class's numbers, the
  few unmatched read (a tag type, the 1.7.10 world height, a spawn fallback). Read against the
  original: the whole of fast travel (the clock, the wait's formula, the countdown, the bounce, who
  comes along, the mount, the offline tick), the custom waypoint logger (`LOTRCustomWaypoints`). Not
  re-read this time, D13 and D17 having audited them: the shared custom waypoint methods, conquest's
  logic (numbers only), `client/map` and the map screen. No bugs found. **Optimization:** nothing needed:
  the map's and conquest's costly work is on timers, and fast travel's attachment, though set every
  tick, is not synced. **Checks:** `LOTRMapGameTests` (`fastTravelArrives`, `waitShrinksWithUse`).
- [x] **E23 Quests, mini-quests and fellowships** (`common/quest`, `common/fellowship`,
  their screens, the Grey Wanderer). *Result (2026-10-30):* by script: all 1039 `addQuest` entries
  of `LOTRMiniQuestFactory` by faction, kind, name, counts and reward factor, in order; all 326
  items it names by string are registered (one misspelt would silently be air); each quest and
  fellowship class's numbers, the unmatched read (the Welcome quest's stage constants, NBT tag types,
  fx and a hat's colour written in hex); `LOTRMiniQuestRetrieve` stays out, never registered in the
  original. Read: the per-tick update (`handleTrackingMiniQuest`, `handleBounties`); E9 checked
  the fellowship permissions, E11 the Grey Wanderer's tracker, E16 its arrival. Not re-read: each quest
  type's logic, the fellowship methods beyond their checks, and the screens (D14, D13-era audits,
  E26). No bugs found. **Optimization:** nothing needed: a player's active quests are few and their
  searches rare. **Checks:** `LOTRNPCGameTests.hobbitsOfferQuestsThatSave`.
- [x] **E24 Achievements, titles, shields and capes** (`common/achievement`,
  `common/title`, `common/shield`, capes, `common/banner`). *Result (2026-10-30):* by script: all 492
  achievements (category, id, name, flags, ally and enemy lists) and each used somewhere in both trees;
  all 232 titles the port keeps with their terms, the 12 others being the excluded exclusive ones; the
  38 shields kept with their terms, the 19 others exclusive; all 42 banner types in `bannerID` order.
  Read: `runAchievementChecks`, `handlePlayerTitle`, `canPlayerUse`; the man flesh list; banner
  protection was E10's. Not re-read: capes on each NPC (B16's check of them stands) and `LOTRAchievementEvents`'
  separate triggers beyond their presence. No bugs found. **Optimization:** `runAchievementChecks` scanned
  the whole inventory and built a set every tick for every player, for three achievements; it now stops
  once all three are earned. **Checks:** `LOTRAchievementGameTests` (`achievementsAreEarnedOnce`,
  `titlesFollowAlignment`).
- [x] **E25 Commands** (`common/command`, 5 classes, against the original's 25: each
  original command ported, merged, or in the register). *Result (2026-10-30):* each of the 25 accounted
  for: 21 ported, under the original's names and permission levels (2, and 3 for `/fellowship`, ban and
  allow; `/fmsg` open to all); `/lotr_summon` in the register; `/msg`'s fix went with
  `preventMessageExploit` (user, E2); `/time`'s, as 26.2's sets only its own dimension's clock (D-record);
  `LOTRCommandStrScan` was never registered in the original. Message keys compared: only the `.usage`
  lines Brigadier does without and a 1.7.10 NBT error are gone. **Fixes:** (1) the original registers
  `/banStructures`, `/allowStructures` and `/opHideMap` on a dedicated server only; the port had them
  everywhere; made the same, then back on every server so they work on LAN (user, 2026-10-30; see the register). (2) `/fchat`, `/fmsg`'s alias, was missing. Kept better than the original:
  `/fmsg unbind` with nothing bound, which threw a null there. Read: `/fmsg`, `/alignment`, `/facRelations`;
  the rest by keys, names and levels only (their D-units read them). **Optimization:** not applicable,
  commands being one-off. **Checks:** `LOTRCommandGameTests` (`everyCommandIsRegistered`,
  `fchatRedirectsToFmsg`).

### Client
- [x] **E26 Screens** (`client/gui`, 57 classes, against 87): E26a the main menu and the
  Red Book menus, E26b container screens, E26c NPC screens (trade, hire, quests),
  E26d the rest. *Result (2026-10-30):* the original's 86 classes accounted for (its buttons and
  widgets are in their screens; bookshelf and armour stand excluded; the alignment choices were the 3.5
  migration). By script: every `lotr.*` translation key the original's client uses is used by the port,
  or built at run time (the respawner's) or in the register (the weapon tooltip's lines); each
  screen's numbers (what is unmatched is GL constants, colours in hex and layout worked out otherwise).
  **New check, the first real run of Middle-earth under test:** `LOTRClientGameTests` makes a world
  with the Middle-earth preset, is sent there, generates the land, finds the variants the chunks keep
  equal to the layers' (E17's open point) and opens and draws all nine Red Book screens, with a screenshot
  of each (`build/run/clientGameTest/screenshots`); looked at: the Shire, the HUD, the map and the factions
  page are right. Not checked by a test: container and NPC screens, which need their block or NPC; their
  layouts rest on the D-units and the user's play. No bugs found. **Optimization:** nothing found in
  screens, drawn only while open.
- [x] **E27 HUD, keys and the client tick** (`client/hud`, the key bindings,
  `LOTRTickHandlerClient`'s overlays, alignment display, FOV and fog hooks). *Result (2026-10-30):* read
  `onClientTick`, the overlay hooks and the key handler against the port's `hud` and `world` classes: the
  timers (mist from 72 up to 80 ticks, wights within 32, the Balrog within 24, the sun's glare, the rain
  factor) keep their figures, the keys and defaults as the original (the arrows and L, M, F), F3's biome
  lines by `addBiomeF3Info`. **Fix:** `onFOVUpdate` was never ported, and vanilla's narrowing tests for
  `Items.BOW` alone, so no mod bow, blowgun or crossbow narrowed the view: now
  `LOTRAbstractClientPlayerMixin`, by draw progress squared at 0.15, and fully while a loaded crossbow is
  held, as the original; by the weapon's own draw time, as the draw is vanilla's (register). Not
  re-read: each overlay's drawing (D16, and the arrival screenshot of E26). **Optimization:** nothing
  needed; two searches a client tick (wights, Balrog), as the original. **Checks:** the mixin audit in
  `LOTRClientGameTests`; the zoom is for the eye, in `PLAYTEST.md`.
- [x] **E28 Rendering** (`client/render`, `client/model`, `client/render/npc`, CTM):
  E28a entity renderers and models, E28b block-entity and item renderers,
  E28c `client/world` (sky, fog, clouds, aurora, weather). *Result (2026-10-30):* B16i (every entity's
  renderer, texture, scale and shadow) and D10g (`client/world`) stand. **New check:** `LOTRClientGameTests`
  now sets out every entity of the mod's in the Middle-earth world, without AI, in view from above, so
  each renderer really runs: no crash and no missing-texture line in the log, screenshot looked at. By script:
  every `textures/...` path the code names exists (but vanilla's own), and every model's textures but the
  connected-border `ctm_255`s, made at run time. Not checked: how each entity looks (the screenshot is far too
  small for that; the user's eye and B16i). No bugs found. **Optimization:** left to E31's profiles; a
  static guess at rendering is not worth the risk.
- [x] **E29 Particles, sounds and music** (`client/particle`, `client/sound`, `LOTRMusic`,
  ambience). *Result (2026-10-30):* `LOTRMusicTicker` and `LOTRAmbienceClient` (wights, spooky biomes,
  wind, sea and waves, spawnEnvironmentFX) match the original line for line. sounds.json has 94 of the
  original's 101 events: `rabbit.*` excluded, `item.crossbow`/`crossbowLoad` by the vanilla-weapon rule,
  `aurochs.death` and `misc.heyguys` unused by the original; every file is there, none orphaned. **Fixed
  two stand-ins:** the elven glow (`LOTREntityElvenGlowFX`: elven torches, the high-elven chandelier, the
  elven portal) was vanilla's white end rod and the mallorn torches' coloured glow was dust; both are now
  `LOTRParticles.ELVEN_GLOW` (`LOTRElvenGlowParticle`): flame's motion, three times its life, half a block
  across, turquoise or the torch's colour, fading at 0.02 alpha a tick. The original's UVs (0.25-0.5,
  0.125-0.375) are the 1.7.10 sheet's firework flash, checked against the 1.7.10 jar, so it uses vanilla's
  `flash` sprite. Gandalf's staff's ring was soul fire; it is now `BLUE_FLAME`, cell 48 of the mod's own
  `misc/particles.png` (`LOTREntityBlueFlameFX`), cut by the atlas. Test: `particlesHaveProviders` in
  `LOTRClientGameTests`; PLAYTEST section.

### Across the whole mod
- [x] **E15-fix Warg riders added twice** (2026-10-30, user-asked): `LOTRWargEntity.finalizeSpawn` added its rider
  to the world, then `addFreshEntityWithPassengers` added it again, logging a duplicate-UUID warning. The rider now
  only sits on the warg and enters with it; the spawn paths that could carry a warg (`LOTRSpawnerChests`,
  `LOTRNPCEntity`'s mount, `LOTRUnitTradeEntry`) add passengers too. `LOTRMordorSpiderEntity` had the same double
  add and the same fix (`LOTRMordorOrcSpiderKeeperEntity` adds its spider with passengers). Tests: `wargRidersSpawnWithTheirWarg`, `spiderRidersSpawnWithTheirSpider`.
- [ ] **E30 Playthrough paths and play-test round.** With every system checked, trace
  the playthrough end to end (first steps; alignment economy; travel; war; quests and
  fellowships; Utumno and the endgame), add those paths to `PLAYTEST.md`, and work the
  user's reports into `E<n>-fix` units. *Result (2026-10-30, open):* the six paths are in `PLAYTEST.md`;
  unticked until the user's round has been played and its reports worked in.
- [ ] **E31 Performance** (behaviour-neutral): from spark profiles the user records in the
  test instance (flying through new land; a loaded village or war camp; an invasion):
  server ticks (the ~80 tick registrations, the 93 entity searches), world generation
  (keeping every random draw in order), client rendering, memory and start-up loading.
  Static review alone only proposes. *Result:*
- [ ] **E32 Datagen, resources and release**: generated files match their providers
  (checked by script, datagen can't run), no orphan or missing assets or lang keys, log
  quiet on a clean start, `fabric.mod.json` dependency ranges, the full GameTest suite
  passing, the snapshot table at the top of this file and CLAUDE.md's "Where things stand"
  brought up to date. **Before releasing 1.0.0 (user, 2026-10-30), not this version:** remove every `TODO(release)`
  (`grep -rn "TODO(release)" src`): the fallbacks that still read the port's own earlier
  saves of nine attachments (E9a: `LOTRRankOptions`, `LOTRConquestGrid`,
  `LOTRWorldTypeMiddleEarth`, `LOTRStructureSpawning`, `LOTRAlcoholTolerance`,
  `LOTRPlayerShields`, `LOTRPlayerAchievements`, `LOTRGuiMessageTypes`, `LOTRAlignmentData`'s
  `PORT_CODEC`; E10: `LOTRFactionData`, `LOTRViewingFaction`), each `Codec.withAlternative` down to its first codec, and their checks in
  `LOTRPlayerDataGameTests`. Kept until then so the user's test worlds keep their data. Each player's file is
  converted the first time it saves after loading (`withAlternative` writes with its first
  codec), so log every test world's players in once before removing them.
  *Result (2026-10-30, open):* new `LOTRResourceGameTests`: every registered item, block and entity has its
  name, item model and block states (those built by the plugins are listed in it). **Fixed:** the full
  treasure piles' items showed a raw key (`item.lotr.treasure_*`), and the Ring Portal and Trader Respawn
  had no name (the original's used). Scripts: every `translatable` key exists, every sound file and
  particle list resolves, model parents resolve, no orphan sounds. 469 textures look unreferenced but are
  all named by code (CTM, numbered skins, door glows, shields, horses), except `entity/half_troll/half_troll_1`
  and `_2`, copied from the original's folder and used by neither. A clean client start logs no warning from
  the mod. `fabric.mod.json`: `fabricloader >=0.19.3`, `fabric-api *`, `minecraft 26.2`, `java >=25`.
  Server suite 52 of 52, client test passes. Left open: generated files were compared by these resource
  checks, not line by line against every provider (no script can run the providers without datagen; the
  user can run datagen and read the diff); the `TODO(release)` removal, kept until 1.0.0 (user, 2026-10-30);
  the snapshot table goes with the release.

**Order:** E0a–e first. Then any order — the sections above are a suggestion (core,
blocks and items, state, creatures, world, progression, client) — finishing each unit
fully before the next. E30 needs E1–E29; E31 and E32 come last.

## World-gen decisions (Track W, done 2026-10-11)

The world-gen review is done. Its user decisions stand, so they are not "fixed" back:
- Middle-earth takes today's overworld height, -64 to 320 (`LOTRChunkGenerator.MIN_Y`/`WORLD_HEIGHT`):
  the original's terrain keeps its 0-256 heights, deepslate below over a bedrock floor at -64.
- The generator follows 26.2's chunk steps (NOISE `generateTerrain`, SURFACE `replaceBlocksForBiome`,
  CARVERS the caves and ravines), with provideChunk's random seeds.
- Structures are today's (`structure/legacy/LOTRLegacyStructure`, planned in STRUCTURE_STARTS into
  `LOTRBlueprint`), and decoration (`LOTRDecoration`) runs populate in FEATURES over each chunk's own
  square: the populate corner is 8 blocks back of the original's, so anything aligned to the chunk
  grid (the orchard's tree row) is offset to match.

---

## Deferred-port tracker

Everything an audit found that **could not be ported yet**, grouped by the
Track D unit that unblocks it. When a unit below is started, work through its
list here as part of it. Format: what (original class/method) → where it goes
in the port [found in]. Tick an entry and note where it landed once it is
ported. Anything newly found unportable during an audit is added here, not
only to the unit's *Result*.

### D1 — remaining items
- [x] Poisoned Dorwinion elven dagger and poisoned Gundabad Uruk dagger (not
  registered) → `LOTRItems` [B7b] -- both registered in `LOTRCombatItems`
- [x] `featherDyed` and the leather hat's feather: dye recipe, hat-feather
  recipes, the feathered-hat overlay (`leatherHat_feather`), and the Dale
  cracker's leather hat with a white feather → `LOTRDyedHeadModel`,
  `LOTRDaleCrackerItem` [B6d, B9] -- done in D1c
- [x] ~~Harad turban gold ornament and kaftan overlays [A3, B9]~~ — after B16a: the ornament (gold nugget at the Near Harad, Umbar and Gulf tables; on the brow and the icon; worn by the merchants, bazaar traders and Harad bandits), and the kaftan's undyed overlay, worn and on the icon
- [x] ~~Coin value system (the three coin items as one currency) [LOTRItems]~~ — `LOTRCoins`, with trading (G1)
- [x] ~~Lore books (`LOTRLore`): also the 1-in-20 lore roll in chest pools
  (`MIRKWOOD_LOOT` carries Woodland Realm and Dol Guldur lore) →
  `LOTRChestContents.pick` [B13b]~~ — `common/LOTRLore` reads the 114 books
  from `assets/lotr/lore`. Each pool's `setLore` is `Pool.withLore` (48
  pools), rolled in `fill`/`pick` as the original's, with NPC drops at three
  quarters the chance (no rarer than 1 in 8). The mini-quest lore reward
  waits on D14.
- [x] ~~Fallen leaves' recipes and fire [B6b]~~ — the recipes came with D1b; their fire info (30/60, as leaves) after B16a

### D4 — decorative entities and banners
- [x] Banner protection (`LOTRBannerProtection`), then its checks in:
  Khamûl's fire `isBannered` (`LOTRKhamulsFireBlock`), the balrog whip's lash
  (`LOTRBalrogWhipItem`), the plate's glass smashing (`LOTRPlateEntity`),
  `LOTRBannerProtectable` on the stone troll, boss trophy and rugs
  (`LOTRRugEntity`), the banner block
  entity's owner/protection data, and the banner copy/clear recipes
  (`LOTRRecipesBanners`) [B4, B5e, B6d, B7d, B13a] -- D4c
- [x] Floating barrel entity: `LOTRItemBarrel.onItemRightClick` puts a
  rideable barrel on water → `LOTRBarrelItem` [B5b] -- D4a
- [x] ~~Banner protection waiting on other units [D4c] (fellowships on a
  banner's whitelist: D14a; the `bannerProtect` achievement: D7c): NPCs' `getCanSpawnHere` refusing
  protected land, the invasion spawner's and conquest horn's checks (D12);
  (custom waypoints in protected land: D13b).~~ — found ported (`LOTRNPCEntity.checkSpawnRules`,
  `LOTRInvasionSpawnerEntity.canInvasionSpawnHere`, `LOTRWarhornItem`, `LOTRCustomWaypoints`)

### D5/D6 — player data, config
- [x] Config options waiting on their systems (all read into `LOTRConfig`
  already) [D6] -- all settled by D17/D16/D11 (2026-10-11):
  - (D10 is done: `middleEarthRespawning` and the `MER*` values (D10i),
    `generateMapFeatures` (D10b), `generateFixedSettlements` (D10h), the XP
    orbs removed in Middle-earth without vanilla enchanting and the
    environment options (D10g). The `dimension` category set the 1.7.10
    dimensions' numeric ids, which 26.2's named dimensions do not have.)
  - (`naturalBlocks` is done: `LOTRNaturalBlockModel`, each listed face
    turned as the chunk is drawn, as the option says; `snowyStone` too:
    `LOTRSnowyStoneModel`. Both redraw the chunks when changed in the
    config screen.)
  - (D11's are done: `strTimelapse`/`strTimelapseInterval` and `/strTimelapse` -- `LOTRStructureTimelapse`, the spawned structure's code on its own thread as the original's, each world call handed to the server's thread, sleeping after each block.)
  - (D12 is done. `fixMobSpawning` was read by nothing in the original.)
  - (Conquest is done: `enableConquest` (D17a), `mapLabelsConquest` (D17b); D14's others are done.)
  - (D15 is done: `enablePortals` (D15a), `disableEnderChestsUtumno` and
    Utumno's kills not counting towards banes (D15b), `balrogWings` (D15c).)
  - (D16 is done: the ENCHANTING message (`LOTRConfigRules`), the config screen
    (`LOTRConfigScreen`), `drunkMessages` (`LOTRDrunkenSpeech.init`, chat decorated
    by the server, being signed), `displayCoinCounts` and the music options.)
    Kept as options that do nothing yet (user, 2026-10-11): `checkUpdates` (the
    original's version check against its own site) and `updateLangFiles` (its lang
    file update helper). Not ported: `preventMessageExploit` (26.2's `/msg` already
    refuses selectors to non-operators, the 1.7.10 exploit it closed) and
    `fixRenderDistance` (a 1.7.10 crash above 16 chunks, gone today). Not ported: `enableAttackCooldown`
    (off by default; its LOTRAttackTiming went with the melee meter the user
    dropped, G4c, and today's attack cooldown stands in) and
    `playerDataClearingInterval` (bookkeeping the attachments do
    themselves). (The other GUI options are
    read: the alignment, map, compass, hired-unit, quest-tracker and
    fellow health-bar ones.)
  - Not ported (user): `dropMutton` -- 26.2's sheep drop vanilla mutton, and
    the mod's own mutton smelting recipe is removed too.
  - (`removeGoldenAppleRecipes`/`removeDiamondArmorRecipes` are done,
    user: "The recipes should be ported": the vanilla recipes overridden by
    copies that load only while the option is off, `lotr:config`
    condition, `LOTRConfigRecipeCondition`.)
- [x] ~~`LOTREntityRegistry`: other mods' NPCs given LOTR factions and
  targeting from `config/LOTR_EntityRegistry.txt` [D6]~~
  - `common/entity/LOTREntityRegistry`: the file is written with its
    explanation if missing. Creatures are named by entity id
    (`modid:name`) where the original took 1.7.10's `modid.Name`. The
    original's own example (a LOTR orc) was one its rules refuse, so the
    port's example is a vanilla pillager.
  - `factionOf` reads it; registered target-seekers get the LOTR target
    goals on load; kills pay the configured bonus.
  - The Mordor thorn now spares Mordor's own, a hook that was waiting on
    the NPCs.
- [x] ~~Feminine rank option (`setFemRankOverride`, `useFeminineRanks`) [B12a/b]~~ — G3a (`LOTRRankOptions`); from a feminine title waits on titles (D7)
- [x] ~~Viewing faction per dimension region [B12c]~~ — G3a (`LOTRViewingFaction`)
- [x] ~~The rest of `LOTRClassTransformer`/`LOTRReplacedMethods`' vanilla
  patches, never audited as a unit [D6]~~ — all 27 patched classes audited.
  - **Already ported** (mixins): fire spread, hunger, lightning grief,
    feast mode, pistons and banners, the enchantment hooks, fire protection,
    minecart rails, the banner spawn check.
  - **Modern vanilla does it now:** the anvil's collision box, the
    cauldron's biome-tinted water, coarse dirt, the pumpkin face, trapdoors
    without support, pressure plates on fences, ridden-mount movement
    packets, the horse-jump key, the lightning render distance, the
    grass/lava tick optimisations, armour points (the modifiers' attributes)
    and melee-only looting (the weapon's own).
  - **Not applicable:** FML's mob spawn packet.
  - **Ported now:**
    - Fences and walls join each other (`LOTRFenceBlockMixin`,
      `LOTRWallBlockMixin`).
    - Mud grass ticks: it dies to mud and spreads grass onto dirt and mud
      grass onto mud, and the grass block spreads onto mud too
      (`LOTRMudGrassBlock`, `LOTRSpreadingSnowyBlockMixin`). It takes bone
      meal as grass does.
    - Snowy stone sides with "Snowy stone" (`LOTRSnowyStoneModel`, the
      original's `stone_snow` sprite).
    - The natural-block table's random rotation, for its full blocks.
  - **Not ported:** the natural-block rotation of the sandstone stairs,
    walls and slabs and the dirt/sand/gravel slabs. They turned only top
    and bottom, which an oriented blockstate cannot.
  - **Potions** (user: what the original copied from old vanilla follows
    modern vanilla):
    - Weakness was 1.7.10 vanilla's own, so it is modern vanilla's.
    - Strength was the mod's change (130% to 50% of attack damage a level,
      multiplied), so it is kept (`LOTREffects.init`).
  - The animal spawner (`LOTRSpawnerAnimals`) is D12.

### D7 — achievements and titles
- [x] ~~Every achievement whose trigger exists is wired (D7c): the kill, trade, buy/sell, hire,
  marry and talk achievements on their NPCs; quest groups, bounties, pickpocketing and the Grey
  Wanderer; crafting tables and crafting/smelting/pickups (`LOTRAchievementEvents`, the result-slot
  mixins); blocks (beacon, banana, kebab, grapes, remains, ores, Dwarven door); items (drinks, foods,
  pipe, jar, cracker, ancient item, Ent-draughts, banner); the anvil, unsmeltery, millstone, barrel
  and selling; banes; bosses; mounts (camel, warg); rank achievements and pledging~~
- [x] ~~Biome achievements (`enter*`, `climbMistyMountains`), `growBaobab` (tree growth),
  `rideGiraffeShire`, `rideBarrelMirkwood` → D10~~ -- D10j: `LOTRPlayerAchievements.runAchievementChecks` (lands, enterMiddleEarth, climbMistyMountains), `LOTRBoneMealItemMixin`, the giraffe's and barrel's ticks
- [x] ~~`factionConquest` → the conquest map~~ — D17b (`fishRing`: the Middle-earth fishing, after D10g; `defeatInvasion`: D12)
- [x] ~~Utumno: `killBalrog`, `killTormentedElf`, `killUtumnoOrc/Troll/Warg` → D15c~~ — D15c
  (`useElvenPortal`, `useMorgulPortal`: D15a; `enterUtumno*`, `leaveUtumno`: D15b;
  `wearFullUtumno`, `craftUtumnoKey` were already in)
- [x] ~~A boss's kill achievement reaches only those of its damagers who are online (the original
  could write an offline player's data)~~ — kept for them until they join (`LOTRPlayerAchievements.addAchievement(server, uuid, ..)`, SavedData "lotr:pending_achievements", added quietly as the original's offline write)
### D8 — animals and mounts
- [x] ~~Swan chestplate wings driven by the mount's stride when riding [B9]~~ — after B16a
- [x] ~~Rohirric marshal helmet plume sway [B9]~~ — after B16a (the walk state was in the armour renderer's render state all along)
- [x] ~~Animal jar: occupant bobbing/turning/sounds, the Lórien butterfly's
  light 7, and AnimalJarUpdater (a caged bird never perches) [B5d]~~
  - The jar's block entity keeps the live occupant and ticks it: age, the
    jar hook (`LOTRAnimalJarUpdater`, which the bird implements), ambient
    sounds, and a new heading 1 in 200 ticks, eased in on the client.
  - The occupant is drawn at the jar's height less half its own, bobbing,
    unscaled; a butterfly faces the viewer.
  - The jar has a `lit` state: 7 with a Lórien butterfly inside.
  - The jar items draw their creature too (`LOTRAnimalJarSpecialRenderer`).
- [x] ~~The fire pot's hitBirdFirePot achievement (a bird hit in flight);
  the bird cage tag is done [B13c, D8f]~~ — D7c
- [x] ~~Creatures' kinds by biome (butterfly: Mirkwood, Lórien, jungle; bird:
  Far Harad) and the Midgewater swarms → D10 (midges' shootDownMidges:
  D7c) [D8f]~~ -- D12 (finalizeSpawn/tick by biome)
- [x] ~~LOTR rabbit~~ -- user: dropped as a vanilla duplicate (and with it
  `LOTREntityAIRabbitEatCrops` and the attackRabbit achievement) [D8b]
- [x] ~~LOTR fish~~ -- user: dropped as a vanilla duplicate [D8f]
- [x] ~~Dik-dik's `LOTRAmbientSpawnChecks` and the bear's
  `LOTRAnimalSpawnConditions` (trees per chunk in the biome variant) → with
  natural spawning (D10/D12) [D8b, D8c]~~ -- D12
- [x] ~~NPC spear throwing in `LOTRAttackOnCollideGoal`~~ -- not ported:
  spears keep 26.2's mechanics (user), and 26.2's spears are not thrown
  [D8b, D9c]
- [x] ~~The scorpions' spawner flag and
  depth/pyramid spawn rules, the desert scorpion's ImmuneToHeat, and the
  crocodile's water search and Far Harad swamp light rule → D10-D12 [D8e]~~ -- D12 (the spawner flag is the SPAWNER spawn reason; pyramidSpawned was never set)
- [x] Mount achievements: rideCamel and rideShirePony done (D7c, B16c);
  rideGiraffeShire on the D7 list; the Rohan and Dor-en-Ernil horse boosts, the camel's ImmuneToHeat, the
  Shire check → D10 [D8d] -- done: rideGiraffeShire (D10j), the Rohan and Dor-en-Ernil horses (after D13d), the camel's ImmuneToHeat, the Shire check
- [x] ~~Vanilla leather horse armour has no 1.7.10-layout sheet, so it is not
  drawn on LOTR horses [D8d]. (LOTR barding no longer goes on vanilla horses
  at all -- user: LOTR horses only.)~~ — left as is (user, 2026-10-12)
- [x] Spawn eggs (`LOTRItemSpawnEgg`): user said to do them as the original
  did -- 1.7.10's shared egg and spots textures (copied from the 1.7.10
  client jar), tinted with each creature's two registerCreature colours.
  One `<creature>_spawn_egg` item per creature in `LOTRSpawnItems` and the
  new "LOTR Spawning" tab; add each egg with its creature [D8a]

### D9 — NPCs
- [x] ~~NPC projectiles: `LOTREntityMallornLeafBomb` (mallorn Ent) [D3]~~ — D9q
- [x] ~~Corrupt mallorn's tile entity's ticking: in Fangorn, one tick in forty,
  spawns an Ent within 20 if none is within 24 (`LOTRTileEntityCorruptMallorn`),
  with the biomes (D10). The block entity itself exists since D9o, for the
  Ents to find [D2]~~ -- D10j (`LOTRCorruptMallornBlockEntity.serverTick`)
- [x] ~~The third Ent slain by a player beside a corrupt mallorn summoning the
  Mallorn Ent (`LOTRBlockCorruptMallorn.summonEntBoss`); until then the count
  stops at two, with the bosses [D9o]~~ — D9q
- [x] ~~`LOTRFactionData`'s conquest stats (`Conquest`, `ConquestHorn`), with conquest [B12d]~~ — D17a (`addConquest`) (the other stats, the bounties and kill records: G3, D14b)
- [x] Alignment from kills: every NPC's kill value
  (`LOTRAlignmentValues.Bonuses`), checked per NPC in B16d–h [B12a/b]
  (forced bonus factions and `onPledgeKill`: B16a) -- done: each NPC's kill value (B16d-h)
- [x] NPC-influence check in control zones (`LOTRFaction` control-zone
  multiplier) [B12a] -- done: `getControlZoneAlignmentMultiplier` in the alignment gains
- [x] ~~Mountain troll chieftain: the troll totem summons a CHICKEN stand-in
  (`LOTRTrollTotemBlock`) [B5e]~~ — summons the chieftain (D9q)
- [x] ~~Orders and summons: command sword, command horn, NPC respawner item
  [B7d, LOTRItems]~~ — all three ported (B7d, G2b, G5)
- [x] ~~The warhorn (`LOTRItemConquestHorn`, "Warhorn"), which calls an
  invasion, with invasions (D12) [B7d]~~ -- D12 (`LOTRWarhornItem`)
- [x] Gandalf: ~~his natural arrival 4 to 16 blocks from a player every two
  minutes while no Grey Wanderer is abroad
  (`LOTRGreyWandererTracker.performSpawning`, from LOTREventSpawner in the
  Middle-earth dimension) [D12]~~ (D12), and ~~his hunting of Balrogs with
  Utumno [D15c] [D9r-a]~~ (D15c) (his welcome mini-quest and the renewal of his time
  when he offers it: D14b) — all found ported (`LOTRGandalfEntity`, `LOTRMiniQuestWelcome`)
- [x] ~~Gollum: natural spawning within 128 of the High Pass waypoint
  (`LOTRGollumSpawner`, with the Middle-earth dimension and waypoints)
  [D12, D13] (`tameGollum`: D7c) [D9r-b] (his pack's screen
  and health bar: G4b/G5)~~ -- D12 (`LOTREventSpawner.performGollumSpawning`)
- [x] ~~Structures (D11) until the biomes (D10): a structure's biome top and
  filler blocks are grass and dirt; its flowers and grass are vanilla's
  dandelion, poppy and grass (the original's outside its biomes); a biome's
  own trees (`placeBiomeTree`, e.g. the hobbit hole's Shire tree) grow
  nothing; and natural generation's biome checks (`isBiome`) match nothing
  [D11a]~~ -- D10d (trees), D10e
- [x] Structures' banners (`placeBanner`, `placeWallBanner`) place nothing
  until the banner entities (D14) [D11a] -- D4c
- [x] ~~Structures' flower pots hold only plants vanilla can pot; the mod's own
  plants need their potted forms (the original's pot was its own block) [D11a]~~
  - `LOTRPottedPlants`: a vanilla-style potted form of every plant the
    original's pot took (each `LOTRBlockFlower`, so the flowers, herbs,
    clovers and all the saplings; 73), so vanilla's pot takes them and
    structures plant them.
  - Each is a potted cross. The clovers' own model is raised into the pot
    and grass-tinted, and the Shire heather is a smaller cross, as
    `LOTRRenderBlocks` drew it.
- [x] ~~NPCs D9 missed, found at D11: Dale's nine and the Esgaroth banner
  bearer (D9t); the scrap trader with his anvil's half prices and mischief
  [D9, G1]~~ — the scrap trader after B16a
- [x] ~~The scrap trader's Utumno side (fading away, no trading, unhurt; the
  `utumno` speech bank), with D15 [after B16a]~~ — D15b (the sky going black while he misbehaves: D10g)
- [x] ~~His rare client-side misbehaving (`scrapTraderMisbehaveTick`)~~ --
  `LOTRScrapTraderMisbehaviour`, the lightmap put out
  (`LOTRLightmapRenderStateExtractorMixin`), his towering ring of copies in
  `LOTRScrapTraderRenderer`, which also hides him from the screenshot key
  as the original did
- [x] ~~Dale's warhorn (`LOTRInvasions.DALE`, D12), Dale's pull and spawn check
  (D10), the merchant's travelling-trader spawning (D12) [D9t]~~ -- D12/D10j
- [x] ~~Structures' trees (`LOTRTreeType...generate`, `placeTree`) grow
  nothing until the tree features (D10) [D11c]~~ -- D10d (`placeTree`,
  `placeBiomeTree`)
- [x] ~~The Rangers of the North's warhorn (`LOTRInvasions.RANGER_NORTH`) and
  the Ithilien captain's (`GONDOR_ITHILIEN`), with D12 (their and the
  Dúnedain's mini-quests: D14b); the Dúnedain's natural
  spawn check and Ithilien's pull on its rangers (D10) [D9s]~~ -- D12/D10j (the mini-quests: D14b)
- [x] ~~NPC faction checks: Sauron's mace, Gandalf's fireball, the elven rope
  [B7, B10, B13b]~~ — after B16a
- [x] ~~Termite mound spawning termites [B4]~~ — after B16a (the quagmire and spiders: D9i-c)
- [x] ~~Hobbits flee trolls and woken huorns (12 blocks) [D9a]~~ — done after B16a
- [x] ~~Drinking near a friendly bartender makes an NPC drunk: `LOTRBartender`
  on every innkeeper and bartender [D9a]~~ — all eleven have it (B16a)
- [x] ~~The shirriff's warhorn (`LOTRInvasions.HOBBIT`), with invasions (D12)
  [D9a]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The Bree captain's warhorn (`LOTRInvasions.BREE`), with invasions
  (D12) [D9d]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The Rohirrim marshal's warhorn (`LOTRInvasions.ROHAN`: warriors 10,
  bowmen 5), with D12 [D9e]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The Gondorian captain's warhorn (`LOTRInvasions.GONDOR`), with D12 [D9f]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~Vintner Guards defending Dorwinion's vineyards
  (`LOTREntityDorwinionGuard.defendGrapevines`: warnings, attacks, guards
  called in and the `VINEYARD_STEAL_PENALTY` for picking grapes there), with
  the vineyard biome variant (D10) [D9g]~~ -- D10j (`LOTRDorwinionGuardEntity.defendGrapevines`)
- [x] ~~Dorwinion's warhorns (`LOTRInvasions.DORWINION`, `DORWINION_ELF`),
  with D12 [D9g]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The travelling traders' spawner (`LOTRTravellingTraderSpawner`, which
  calls `startTraderVisiting`), with D12; until then a travelling trader
  never leaves [D9g]~~ -- D12 (`LOTRTravellingTraderSpawner`)
- [x] ~~Galadhrim warriors called out against a player felling mallorn in
  Lothlórien (`LOTRBlockWood.removedByPlayer`, "defendTrees"), with the
  biomes (D10) [D9g]~~ -- D10j (`LOTRGaladhrimWarriorEntity.defendTrees`)
- [x] ~~The elf lords' warhorns (`LOTRInvasions.GALADHRIM`, `HIGH_ELF_LINDON`,
  `HIGH_ELF_RIVENDELL`, `WOOD_ELF`), with D12 [D9g]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The fief captains' warhorns (`GONDOR_DOL_AMROTH`, `_LOSSARNACH`,
  `_PELARGIR`, `_PINNATH_GELIN`, `_BLACKROOT`, `_LEBENNIN`, `_LAMEDON`),
  with D12 [D9f]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The branding iron in the Gondor and Harad farmers' buy pools [D9f]~~ — after B16a
- [x] The hireNurnSlave achievement (the slaver's branding iron: after
  B16a); the Nurn slaves' pull towards the Nurn biome
  while unfree (getBlockPathWeight +20), with the biomes (D10) [D9i, D11c] -- done (the slaver's branding iron, the Nurn pull: D10j)
- [x] ~~The Mordor orc commander's and Black Uruk captain's warhorns
  (`LOTRInvasions.MORDOR`, `MORDOR_BLACK_URUK`), with D12 [D9i]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] ~~The dwarven biomes' top-block rule, and the biomes where hostiles walk
  by day (no daylight slowness there, and no darkness needed to spawn), with
  the biomes (D10) [D9i] (spawning in darkness: B16a)~~ -- D10j/D12 (`LOTROrcEntity.checkSpawnRules`, `LOTRBiome.isDwarvenBiome`)
- [x] Orc achievements: `killMordorOrc`, `killBlackUruk`, `tradeOrcTrader`,
  `tradeOrcCaptain`, `tradeBlackUrukCaptain`, `killBombardier`,
  `hitByOrcSpear`; the Black Uruk shield (`ALIGNMENT_BLACK_URUK`) [D9i] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] ~~The hired bombardier's bomb slot in the hired-warrior inventory [D9i]~~ — G2b
- [x] ~~The Gundabad and Angmar chieftains' warhorns (`LOTRInvasions.GUNDABAD`,
  `ANGMAR`), with D12 [D9i]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] Gundabad and Angmar achievements: `killGundabadOrc`, `killGundabadUruk`,
  `killAngmarOrc`, `tradeGundabadTrader`, `tradeGundabadCaptain`,
  `tradeAngmarTrader`, `tradeAngmarCaptain`; the Gundabad shield
  (`ALIGNMENT_GUNDABAD`) [D9i] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] ~~The Dol Guldur chieftain's and spider keeper's warhorns
  (`LOTRInvasions.DOL_GULDUR`, `MORDOR_NAN_UNGOL`), with D12 [D9i]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] Dol Guldur and spider achievements: `killDolGuldurOrc`,
  `tradeDolGuldurTrader`, `tradeDolGuldurCaptain`, `tradeOrcSpiderKeeper`,
  `killMirkwoodSpider`, `killMordorSpider` [D9i] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] ~~The spider climbing meter on the HUD [D9i]~~ — after B16a
- [x] ~~The Rhudaur hillman chieftain's warhorn (`LOTRInvasions.ANGMAR_HILLMEN`),
  with D12~~; `killAngmarHillman`, `tradeAngmarHillmanChieftain`; the Angmar
  shield (`ALIGNMENT_ANGMAR`) on warriors; mini-quests; ~~spawning above y 62
  on the top block (D10)~~ [D9i] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] Isengard: ~~the Uruk chieftain's warhorn (`LOTRInvasions.URUK_HAI`, D12)~~;
  `killIsengardSnaga`, `killUrukHai`, `tradeUrukTrader`, `tradeUrukCaptain`,
  and `raidUrukCamp` (killing an Uruk near an Uruk NPC respawner, with the
  respawner item); the Uruk-hai shield (`ALIGNMENT_URUK_HAI`) [D9j] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] Dunland: ~~the warlord's warhorn (`LOTRInvasions.DUNLAND`, D12)~~;
  `killDunlending`, `tradeDunlendingWarlord`, `tradeDunlendingBartender`; the
  Dunland shield (`ALIGNMENT_DUNLAND`) [D9j] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] Near Harad coast: ~~the warlord's warhorn (`LOTRInvasions.NEAR_HARAD_COAST`,
  D12)~~; `killNearHaradrim`, `tradeNearHaradWarlord`,
  `tradeNearHaradBlacksmith`, `tradeNearHaradMerchant`, `tradeHaradBartender`,
  `tradeHaradFarmer`, `tradeBazaarTrader`; the Near Harad shield
  (`ALIGNMENT_NEAR_HARAD`); mini-quests; ~~spawning (D10)~~ [D9k] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] Umbar and the Corsairs: ~~the captains' warhorns (`NEAR_HARAD_UMBAR`,
  `NEAR_HARAD_CORSAIR`, D12)~~; the Umbar and
  Corsair shields; `tradeUmbarCaptain`, `tradeUmbarBlacksmith`,
  `tradeCorsairCaptain`, `hireHaradSlave` [D9k] (the branding iron in the
  slaver's hand and the Corsair chest: after B16a) -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] Harnedor: ~~the warlord's warhorn (`NEAR_HARAD_HARNEDOR`, D12)~~;
  the Harnedor shield; `tradeHarnedorWarlord`, `tradeHarnedorBlacksmith`,
  `hireHarnedorFarmer` [D9k] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] The Gulf: ~~the warlord's warhorn (`NEAR_HARAD_GULF`, D12)~~; the Gulf shield (`ALIGNMENT_GULF`);
  `tradeGulfWarlord`, `tradeGulfBlacksmith`, `tradeHaradBartender`,
  `tradeHaradFarmer`, `tradeBazaarTrader`; mini-quests; the Gulf house's lore
  books [D9k] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] Rhûn: ~~the warlord's warhorn (`LOTRInvasions.RHUN`, D12)~~; the Rhûn shield
  (`ALIGNMENT_RHUN`); `killEasterling`, `tradeRhunCaptain`,
  `tradeRhunBlacksmith`, `tradeRhunBartender`, `tradeRhunMarketTrader`,
  `hireRhunFarmer`; ~~the pull of the Rhûn lands and the y > 62 top-block spawn
  rule (D10)~~; mini-quests; the Easterling house's lore books [D9l] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] The Moredain: ~~the chieftain's warhorn (`LOTRInvasions.MOREDAIN`, D12)~~;
  the Moredain shield (`ALIGNMENT_MOREDAIN`) on warriors and mercenaries;
  `killMoredain`, `tradeMoredainChieftain`, `tradeMoredainVillager`,
  `hireMoredainMercenary`; ~~the pull of Far Harad and the y > 62 grass/sand
  spawn rule (D10)~~; mini-quests; the hut's lore books; bosses
  among the non-civilians of `isCivilianNPC`, with the bosses [D9m] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] The Tauredain: ~~the chieftain's warhorn (`LOTRInvasions.TAUREDAIN`, D12)~~; the Taurethrim shield
  (`ALIGNMENT_TAUREDAIN`); `killTauredain`, `tradeTauredainChieftain`,
  `tradeTauredainShaman`, `tradeTauredainSmith`, `tradeTauredainFarmer`,
  `hireTauredainFarmer`; ~~the pull of Far Harad and the y > 62 top-block
  spawn rule (D10)~~; mini-quests; the house's lore books [D9m] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] The half-trolls: ~~the warlord's warhorn (`LOTRInvasions.HALF_TROLL`, D12)~~;
  the half-troll shield (`ALIGNMENT_HALF_TROLL`); `killHalfTroll`,
  `tradeHalfTrollWarlord`, `tradeHalfTrollScavenger`; mini-quests [D9m] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] ~~The trolls: conquest spawning's exemption from the dark, with conquest [D9n]~~ — D17a (`LOTRTrollEntity.conquestSpawnIgnoresDarkness`, now that conquest spawns come) (the biomes where hostiles walk by day: D10j)
- [x] ~~Ents and huorns (their achievements: D7c): the pull of Fangorn (the Old Forest for Dark Huorns) and the y > 62
  grass-or-dirt spawn rule (D10) [D9o]~~ -- D10j (`LOTRTreeEntity`, `LOTRDarkHuornEntity.isTreeHomeBiome`)
- [x] Wraiths and wights: the marsh wraiths rising in the Dead Marshes for
  whoever wades there (`LOTREventHandler.spawnMarshWraithIfConditionsMet`,
  with `wraith.spawn`) and the wight's y > 62 top-block spawn rule, with
  the biomes (D10); the darkening of the screen of a wight's quarry and the
  barrows' ambience (`LOTRTickHandlerClient`, `wight.ambience`, with the
  HUD) (`killBarrowWight`, `killMarshWraith`: D7c) [D9p] -- done: the marsh wraiths rising (`LOTRBiomeEffects`), the wight's spawn rule (D10j), the darkening and the barrows' ambience (D10g)
- [x] The nomads: ~~the chieftain's warhorn (`NEAR_HARAD_NOMAD`, D12)~~;
  `tradeNomadWarlord`, `tradeNomadArmourer`, `tradeNomadMerchant`,
  `tradeBazaarTrader`; ~~ImmuneToHeat (D10)~~; mini-quests; the nomad tent's lore
  books [D9k] -- done: every achievement and shield here is earned (checked against the code, 2026-10-10)
- [x] ~~The dwarf commanders' warhorns (`LOTRInvasions.DWARF`,
  `BLUE_MOUNTAINS`), with D12 [D9h]~~ -- D12 (`getWarhorn`, the hire screen's reward slot)
- [x] Dwarves' natural spawning (underground on lit rock below y 60, or one
  time in 200 anywhere; miners never above ground; wicked dwarves above
  y 62 on the biome's top block) and the dwarven mountains' pull on their
  wandering (`getBlockPathWeight`), with the biomes (D10) [D9h] -- D10j
- [x] ~~The LOTR anvil's free mithril repair at a dwarf trader [D9h]~~ — G1
- [x] ~~The dwarven lore books in `DWARVEN_TOWER`, `BLUE_MOUNTAINS_STRONGHOLD`
  and `DWARVEN_MINE_CORRIDOR`, with lore books [D9h]~~ — with lore books
- [x] ~~Ruffians keeping clear of the Rangers of the North (12 blocks), with
  the Rangers [D9d]~~ — D9s
- [x] ~~Ruffian spy's bounty help (paid off with coins, gold, silver, a gem or
  a ring), with the bounty help [D9d] (the ruffian mini-quests: D14b; the
  thief cancelling the victim's fast travel: D13a)~~ -- bounty help, after D13d
- [x] ~~`LOTREntityBandit`, `LOTREntityBanditHarad` and their target goal [D9d]~~ — after B16a
- [x] ~~The branding iron in the Bree farmer's buy pool [D9d]~~ — after B16a
- [x] ~~Pickpocketing Bree-men and Bree-hobbits (`IPickpocketable`,
  `BREE_PICKPOCKET`), with the pickpocket mini-quest (D14) [D9d]~~ — D14b
- [x] ~~The branding iron in the Hobbit farmer's buy pool [D9b]~~ — after B16a
- [x] ~~Hired units hunting bandits [D9b]~~ — after B16a
- [x] ~~Bandits in the world (`LOTREventSpawner`: each biome's bandit kind),
  and the Harad bandit's turban ornament (with the ornament) [after B16a]~~ — found ported (`LOTREventSpawner.spawnBandits`, the Harad biomes' `BANDIT_HARAD`, `LOTRBanditHaradEntity`'s turban)
- [x] ~~Faction trade and hire counters (`LOTRFactionData.addTrade`/`addHire`)
  [D9b]~~ — G1/G2
- [x] ~~Refusing pickpocketed coins and trade items (`IPickpocketable`), with
  the pickpocket mini-quest (D14) [D9b]~~ — D14b
- [x] ~~Bounders hunt Bree ruffians (`LOTREntityAIHobbitTargetRuffian`) --
  only inside the Shire biome, so it waits for the biomes (D10); the
  ruffians themselves are ported [D9a]~~ -- D10j (`LOTRHobbitTargetRuffianGoal`)
- [x] ~~`LOTRRandomSkinsCombinatorial`, NPC capes, `LOTRArmorModels` on NPCs,
  the elf's bowing pose [D9a]~~ — after B16a: capes on the 30 NPCs that wear
  them (and the elven smiths and vintner); the special armour models reach
  NPCs through Fabric's ArmorRenderer like players'; the bowing pose was
  already in `LOTRBipedModel`; the combinatorial skins were never used by the
  original (`getCombinatorialSkins` has no caller)
- [x] ~~NPC shields (`renderNPCShield`, `npcShield`), with the alignment
  shields (D7) [D9a]~~ — D7b
- [x] ~~Other mods' NPCs given a faction by config (`LOTREntityRegistry`),
  which `getNPCFaction` and the attack rules also read [D9a]~~ — with the D6
  entry above
- [x] ~~Conquest spawning's exemptions for NPCs, with conquest [B16a]~~ — D17a (`LOTRNPCEntity.checkSpawnRules`, now that conquest spawns come) (`InvasionID`, the spawn count multiplier: D12)
- [x] ~~Utumno NPCs' drops (`LOTREntityNPC.dropFewItems`): key parts on the ice
  and obsidian levels (1 in 12), Chill of Daedelos from chilly NPCs on the
  ice level, the Utumno pickaxe on the fire level, mithril nuggets (1 in
  20), with Utumno (D15) [B16a]~~ — D15b (`LOTRNPCEntity.dropUtumnoItems`)
- [x] ~~Utumno's creatures, with Utumno (D15c): the wargs (plain, ice, obsidian,
  fire; their rugs are already in) [D9c], orc and orc archer [D9j], troll
  and snow troll [D9n], ice spider [D9i], the Balrog and the tormented elf
  [D9r]~~ — D15c. (`LOTREntitySauron` is never registered in the original, so it is
  not ported.)
- [x] ~~Utumno return portal sacrifice kill hook
  (`LOTRUtumnoReturnPortalBaseBlock`), with D15 [B4]~~ — D15b (`LOTRUtumno.onServantKilled`)

### D10 — dimension and world gen
- [x] Villages in the world: `LOTRVillageGen.isVillageCentre` (the grid,
  spawn chance, `LOTRVillagePositionCache`, the road/mountain/fixed-structure
  checks, `areBiomesViable`/`areVariantsSuitableVillage`), `generateInChunk`
  from the biome decorators, the fixed settlements at waypoints
  (`addFixedLocation`, e.g. Bree, with `hasFixedSettlements` and
  "Generate fixed settlements"), each village's spawn biome list, and the
  roads and bridges themselves (`LOTRRoads`, `LOTRRoadType.BridgeType`) [D11] -- D10h
- [x] ~~Hobbits' wandering drawn to the Shire biomes (`getBlockPathWeight`
  +20) and their natural spawn check (above y 62 on the biome's top block,
  `getCanSpawnHere`), with the biomes and D12 spawning [D9a]~~ -- D10j (`homeBiomePull`, `isAboveSeaOnTopBlock`, `canElfSpawnHere`)
- [x] `LOTREntityFishHook`: swapped in for vanilla's hook in Middle-earth
  (LOTREventHandler), for the Middle-earth fishing loot (with its treasure's
  pouches, weights 20/10/5 small/medium/large) [D3] -- after D10g (`LOTRFishing`, `LOTRFishingHookMixin`)
- [x] Marsh lights over the Dead Marshes' water (the block exists, D1d) [D1] -- D10f
- [x] The biomes' water effects (`LOTRTickHandlerClient`'s environment FX):
  Mirkwood's corrupted water bubbling (`mirkwoodWater`, a particle not yet
  ported), the Morgul Vale's (`morgul_water`, ported), and the faces rising
  in the Dead Marshes' water (`LOTREntityDeadMarshFace`, one in 800 water
  blocks sampled), with the biomes (D10) [B16i] -- D10g (`LOTRAmbienceClient`, `LOTRDeadMarshFaceParticle`)
- [x] Fallen leaves scattered under trees (the blocks exist, D1b) [D1] -- D10f
- [x] Stalactites and stalagmites in caves (stone; ice and obsidian in their
  biomes) -- the blocks exist (D1) [D1] -- D10f
- [x] ~~Bree-men's and Bree-hobbits' wandering drawn to Bree-land
  (`getBlockPathWeight` +20) and the Bree-men's natural spawn check (above
  y 62 on the biome's top block), with the biomes and D12 [D9d]~~ -- D10j (`homeBiomePull`, `isAboveSeaOnTopBlock`, `canElfSpawnHere`)
- [x] ~~Dorwinion's natural spawn check and pull towards Dorwinion, with the
  biomes and D12 [D9g]~~ -- D10j (`homeBiomePull`, `isAboveSeaOnTopBlock`, `canElfSpawnHere`)
- [x] ~~Elves' natural spawn check (`canElfSpawnHere`; High Elves above y 62
  on grass) and each people's pull towards Lothlórien, Lindon or Rivendell, with the biomes and D12 [D9g]~~ -- D10j (`homeBiomePull`, `isAboveSeaOnTopBlock`, `canElfSpawnHere`)
- [x] ~~Gondorians' wandering drawn to Gondor (`getBlockPathWeight` +20) and
  their natural spawn check, with the biomes and D12 [D9f]~~ -- D10j (`homeBiomePull`, `isAboveSeaOnTopBlock`, `canElfSpawnHere`)
- [x] ~~Rohirrim wandering drawn to Rohan (`getBlockPathWeight` +20) and their
  natural spawn check, with the biomes and D12 [D9e]~~ -- D10j (`homeBiomePull`, `isAboveSeaOnTopBlock`, `canElfSpawnHere`)
- [x] ~~The `RUFFIANS` spawn list (spy 10, brute 5, groups of 1–4), with the
  biomes and D12 spawning [D9d]~~ -- D10f/D12
- [x] ~~`LOTRFaction.isFactionDimension` returns true until the dimension
  exists [B12a]~~ -- D10j
- [x] ~~Sapling tree growers are placeholders~~ (D10d: `LOTRSaplingGrowth`);
  grapes' ×1.6 Dorwinion bonus; ent jar herb brewing needs the Fangorn
  biome; wild yam (the generator is D10d's `LOTRWorldGenYams`, placed by
  the biomes' decorate, D10f) [B3, B5d] -- done: the grapes' Dorwinion bonus and the ent jar's Fangorn brewing (after D13d), the yams (D10f; the wild state that lets them
  stay on grass, 2026-10-18)

### D11 — structures
- [x] ~~The `LOTRChestContents` pools only biome decoration uses:
  `TROLL_HOARD_ETTENMOORS` (`LOTRWorldGenTrollHoard`) and
  `GONDOR_RUINS_BONES` / `GONDOR_RUINS_TREASURE` (`LOTRWorldGenGondorRuins`),
  with those generators (D10). Every pool a spawnable structure uses is
  ported and matches the original entry for entry (B17a).~~ -- D10d, D10f
- [x] ~~The mod's logs with bark all round (metadata 12-15 of `wood`..`wood9`,
  `LOTRBlockWoodBase`): the port has no such blocks, so they place as
  upright logs. Only the extreme mallorn tree (D10) uses one.~~ — `lotr:mallorn_wood`
  (no item; drops the mallorn log; logs, logs_that_burn and axe tags; fire info), and
  `LOTRLegacyBlocks` turns a log at metadata 12-15 into its `_wood` block where one exists.
  The other logs' bark forms, which nothing generates, are not added.

### D13/D14 — map, quests, conquest
- [x] ~~Mini-quest lore rewards: 1 in 10 completed quests of a group with lore
  categories give a rewardable book (`LOTRLore.getMultiRandomLore(..., true)`,
  `LOTRMiniQuestFactory.setLore`); the books themselves are ported [B13b]~~ — D14b
- [x] ~~Bree mini-quests (`LOTRMiniQuestFactory.BREE`) [D9d]~~ — D14b (its
  bounty help speech waits with the bounty help, D10/D13)
- [x] ~~Dorwinion mini-quests (`DORWINION`, `DORWINION_ELF`) [D9g]~~ — D14b
- [x] ~~Galadhrim, Lindon, Rivendell and Wood-elf mini-quests (`GALADHRIM`,
  `HIGH_ELF`, `RIVENDELL`, `WOOD_ELF`) [D9g]~~ — D14b
- [x] ~~The jazz elf's music notes (the "music" particle) and its jazz
  (`LOTRAmbience`, `music.jazzelf`), and the saxophone drawn in its hands
  (`LOTRItemRing.saxIcon`) [D9g]~~ — `LOTRMusicParticle`, `LOTRJazzMusic`
  (all other sound stopped, no music over it, the now-playing line), the
  saxophone through `LOTRItemIn2D` (renderItemIn2D's extruded sprite)
- [x] ~~Gondor mini-quests (`GONDOR`, the soldier's 1-in-8
  `GONDOR_KILL_RENEGADE`, the renegade's `GONDOR_RENEGADE` at +50, 1 in 4000)
  [D9f]~~ — D14b
- [x] ~~Rohan mini-quests (`ROHAN`, and `ROHAN_SHIELDMAIDEN` offered at +150,
  1 in 4000) [D9e]~~ — D14b
- [x] ~~NPC mini-quests: `createMiniQuest` (the Hobbit factory) and the quest
  book and offer icons over NPCs
  (`LOTRNPCRendering.renderQuestBook`/`renderQuestOffer`) [D9a]~~ — D14b
- [x] ~~Bounty help: an NPC telling a player hunting a bounty where its target
  was last seen (`getBountyHelpSpeechDir`, `BountyHelp`, the biome or
  waypoint last known), with the biomes and waypoints (D10, D13) [D14b]~~ -- after D13d (`LOTRLastKnownLocation`)
- [x] ~~The welcome quest's fifth stage, opening the map (`VIEW_MAP`), and the
  menu key opening the map for it (D13) [D14b]~~ -- D13d
- [x] ~~A mini-quest's biome given (`biomeGiven`, in the red book's diary), and
  the Shire calendar's daily advance (`LOTRDate.update`), with D10 [D14b]~~ -- D10j (`biomeGiven`, `LOTRDate.update` on Middle-earth's own clock)
- [x] ~~Mini-quests paused during a siege (`isSiegeActive`), with invasions
  (D12) [D14b]~~ -- not ported: a siege was only ever begun by other mods' messages (LOTRInterModComms), so it is never on
- [x] ~~Table of command map and squadron screens [B4, B5e]~~ — D17b/D17c
- [x] ~~The Table of Command's map on its inventory item (`LOTRRenderCommandTable.renderInvTable`) → a special item model beside `LOTRTableOfCommandRenderer` [D17c]~~ — `LOTRTableOfCommandItemRenderer` (the map turned a quarter, centred on the player, at zoom 0), `items/table_of_command.json` a composite with it
- [x] ~~Conquest (`LOTRConquestGrid`, `onConquestKill`) [B12]~~ — D17a (the mini-quest
  and bounty callers of `createMiniquestBonus`: D14b; `notifyMiniQuestsNeeded`
  had no caller in the original)

### D16 — GUIs, HUD, fx (user: HUD in a later release, after entities and structures)
- [x] ~~The hire screen's alignment reward slot: a captain's warhorn for 2000
  coins at +1500 (`LOTRSlotAlignmentReward`, `getWarhorn`), with its frame,
  lock and "Requires +1500 alignment" tooltip -- with invasions (D12) [G2a]~~ -- D12 (`LOTRUnitTradeMenu.AlignmentRewardSlot`; the original's tooltip passed a float to %d and showed a format error, fixed)
- [x] ~~The custom main menu (`LOTRGuiMainMenu`, config "Custom main menu"):
  the Middle-earth map drifting along a route of waypoints behind red-book
  buttons and the title [G5]~~ (user: all the unblocked UI, the main menu
  included)
  - `LOTRMainMenuScreen` stands in for vanilla's title screen
    (`LOTRGuiSetScreenMixin`). The map follows the original's 39-waypoint
    route, zooming slowly in and out, with roads and waypoint dots, under
    two vignettes. The first menu fades in from black, zooming in. The
    buttons move down as red-book buttons, the mod's title stands under
    the logo, and there is no splash text.
  - Beyond the original (user): the road dots and waypoint icons are drawn
    smoothed to the screen's pixels, as one GUI element
    (`LOTRMapQuadsRenderState`); the Realms notification icons follow the
    Realms button; with Mod Menu installed its Mods button is always the
    right half of the Realms button, whatever Mod Menu's style
    (`LOTRModMenuCompat`).
  - For it, the waypoints and roads are ported as data
    (`common/world/map/LOTRWaypoint`, `LOTRRoads`), with their lang. The
    roads are built when first asked for, and the road lookup when world
    generation first asks for it, not at start-up as the original's were.
  - The map screen itself: D13d (the menu now draws with `LOTRMapRenderer`).
- [x] ~~The LOTR menu: its title naming the dimension the player is in (D15)
  [G3a]~~ — D15b (the map, openMenu's welcome forcing it: D13d; greyed on a classic
  world: D10k-b)
- [x] ~~Options: Conquest Kills (conquest, D14) (Show Map Location: D13d); the other
  keys (map, dismount; alignment cycling: D14b) [G3a]~~ — Conquest Kills: D17a
- [x] ~~The Utumno warning message's trigger, the Utumno portal (D10) [G3a]~~ — D15b
- [x] ~~The menu's and factions screen's dimension (always Middle-earth
  until Utumno, D15) [G3b]~~ — D15b (the factions screen's map and control-zone
  button: D13d)
- [x] ~~An operator in creative told who branded a creature (clock) [G2b]~~ — with the branding iron, after B16a
- [x] ~~The alignment popup's conquest line, with conquest [G4a]~~ — D17a (it was drawn already; conquest now earns it) (the bar moving down for a watched invasion: D12)
- [x] ~~With fellowships (D14): a fellow's alignment shown overhead even when
  they hide it, and fellow players' health bars (`fellowPlayerHealthBars`)
  [G4b]~~ — D14a
- [x] ~~The Fangorn tree penalty [G4a]~~ — with the rest of
  onBlockBreak's trees (`LOTRTreeDefence`): wood broken near Ents and Huorns
  sets them on the breaker and an Ent says so; in Fangorn it costs a point
  of Fangorn alignment. Fangorn is the biome `lotr:fangorn`, so the penalty
  applies once the biomes exist (D10).
- [x] ~~The frost overlay from Utumno's ice wargs and spiders, with D15c [G4c]~~ — D15c (the burn overlay's desert heat: D10f; the biome's name above the compass: D10j; the original's frost damage source was never dealt)
- [x] ~~Leaf particles [B4], and the entities' leaves [D9g, D9o, D9q]~~ —
  `lotr:leaf_gold`/`_red`/`_mirk`/`_green` (`LOTRLeafParticle`, its frames
  cut from misc/particles.png by the particle atlas), falling from mallorn,
  Mirk oak, red Mirk oak and green oak leaves (`LOTRLeavesBlock`), the
  Wood-elven torches and chandeliers (in place of cherry petals), the
  Galadhrim trader dying (its departure burst never showed in the
  original, so none), the Wood-elf scout vanishing, an Ent healing a
  sapling, and the Mallorn Ent and its leaf bomb.

### Whole-mod audit (2026-10-12)
Blocks, block entities, items, recipes, entities (with trades, hiring, speech, drops, spawn
lists), biomes, structures, roads and ores were compared with the original by script: no gaps.
Found in the systems and ported:
- [x] ~~Filling an empty vessel at a water cauldron (LOTREventHandler.onBlockInteract,
  fillMugFromCauldron)~~ — `LOTRCauldronWashing` (the glass bottle stays vanilla's)
- [x] ~~Bone meal on grass in the mod's biomes growing their grasses and flowers
  (LOTREventHandler.onUseBonemeal)~~ — `LOTRBiomeBoneMeal`, from `LOTRBoneMealItemMixin.growCrop`
  (dispensers too)
- [x] ~~New Year's Day fireworks (LOTRTickHandlerServer.onWorldTick)~~ — `LOTRNewYearFireworks`
- [x] ~~The squadron tooltip line and LOTRWeaponStats' tooltip lines
  (LOTRTickHandlerClient.getItemTooltip)~~ — `client/LOTRWeaponStatsTooltip`: the squadron, the
  ranged block and the poison line. Melee damage, speed, reach and knockback and the armour line
  are left to vanilla's attribute lines (modern vanilla), the spear has no ranged block (vanilla's spear).
- [x] ~~The banner repossess hint (bannerRepossessDisplayTick)~~ — `client/hud/LOTRBannerRepossessHud`
- [x] ~~The experience bar hidden in Middle-earth and Utumno with vanilla enchanting off~~ —
  `client/hud/LOTRExperienceBarHud` (the locator bar goes with it)
- [x] ~~Drink poison drawing poisoned hearts~~ — `LOTRHeartTypeMixin`
Left for the user: the bow draw stopped when hit in melee (LOTREventHandler.onLivingHurt,
LOTRPacketStopItemUse; vanilla weapon handling), the hotbar name showing modifier prefixes
(LOTRPacketCancelItemHighlight), sulfur ore's two identical smelting recipes
(`smelting/material/sulfur`, `sulfur_from_smelting`), and `LOTRAlcoholTolerance` saving a bare
int rather than under the original's `Alcohol` key. (2026-10-27: all four are settled; see the
Divergence register.)

## Suggested order

A1–A3 → B1 → (B2…B15 interleaved with the matching D1 batches) → C1 →
D2–D6 → C2/C3 → D8 → D9 → D11 → GUIs (D16's screens, HUD) → D10 → D12–D16
(user: structures and UI before world gen). Clean-up C1 early because it is cheap
and makes every later diff easier to read; C2 waits until the audit is done.

**Track E (2026-10-27)**, the whole-mod audit, runs in its own order, given at the end of the track.

**User (at D5): mobs first.** After D5, D8 (animals and mounts) and D9 (NPCs)
come before D6, D7 and the rest. GUI work still waits for its later release.

---

## Findings backlog

Append here: `- [unit] file:line — description (confirmed|suspected)`.

- ~~[A1] 43 `vanilla?` rows in `docs/parity/items_blocks.csv` need the user's
  yes/no~~ (the ledger was removed in C6; vanilla duplicates are settled in CLAUDE.md)
- [x] [A3] Elven blade glow textures (`sting_glowing`, `glamdring_glowing`,
  `ringil_glowing`, `sword*/dagger*Elven*_glowing` …) are not in the port, which
  suggests the old "glows near orcs" behaviour isn't ported. (resolved in D9i-b: `LOTRElvenBladeItemModel`)
- [x] ~~[A3] Dye/ornament overlay layers not ported~~ — the hat feather (D1c), the kaftan overlays and the turban ornament (after B16a)
- [x] [A3] Old vessel icons `drink_mug`, `drink_goblet*`, ... are not in the port.
  (resolved: every drink has its own icon per vessel, `<drink>_<vessel>.png`)
- [x] [A3] `brick5_gondorRustic_00/01/10/11`, `wasteBlock_var1–7`,
  `haradFlower_redALT`, `utumnoBrick_fireTile_side`, `utumnoBrick_iceGlowing_top`,
  crafting-table `side1/side2` faces, `birdCage_wood_base`, `boneBlock`,
  `driedReeds` are missing — random/alternate texture variants may be lost.
  (suspected; B2/B4) (resolved 2026-10-18: `wasteBlock_var*` in B3; dried reeds and the
  wooden bird cage were there under port names; the Bree and both Dwarven tables' `_side1`
  and the Utumno glowing-ice top and fire-tile side were copied and modelled, every table
  with its original bottom too; `brick5_gondorRustic_*`, `haradFlower_redALT` and the
  Dorwinion table's `side2` are unused by the original code; `boneBlock` is not wanted: the
  bone block is a hidden vanilla duplicate drawn with vanilla's textures)
- [x] [A3] Unreferenced port files: `block/dried_reeds_lower`, `block/reeds_lower`,
  `block/marzipan_chocolate`, `entity/troll/outfit_0..2` (stone troll outfits
  not rendered?), `item/{acacia,birch,dark_oak,jungle,spruce}_door` (vanilla
  duplicates — delete if the doors are confirmed vanilla). (suspected; C4) (resolved: the
  reeds and troll outfits are referenced now, the vanilla doors are gone; `marzipan_chocolate`
  is the original's unused block-folder copy of the item icon)
- ~~[A2] `tools/parity_class_overrides.csv` is empty~~ (removed in C6)

- [x] [survey] `LOTRMod.java` — `MOD_ID` is `"lord_of_the_rings - middle_earth"`
  (spaces) while fabric.mod.json id is `lord_of_the_rings_-_middle_earth` and the
  namespace is `lotr`; verify nothing uses `MOD_ID` as an identifier. (resolved: only the
  logger's name)
- [x] [survey] `fabric.mod.json` — empty `description`, `authors`, `contact`. (confirmed, cosmetic)
- [survey] No tests or CI. Consider fabric-gametest for block-entity save/load
  and recipe checks. (suggestion, left to the user)
- [B1] DONE `fabric.mod.json` — `description`, `authors`, `contact`, `icon`
  are empty. The original's `mcmod.info` says "The Lord of the Rings Mod:
  Bringing Middle-earth to Minecraft", credits Hummel009 (URL
  github.com/Hummel009), logo `assets/lotr/logo.png`. The user should decide
  what to put, since the port has its own author too. Icon later changed by
  the user to the ring image, `assets/lotr/icon.png` (the wide `logo.png`
  stays for anything that wants the banner).
- [B1] DONE `fabric.mod.json` — add `"java": ">=25"` to `depends`, so a
  wrong JVM gives a clear loader error (the build targets Java 25 and the mixin
  config says JAVA_25).
- [B1] DONE (unified on `lotr`; generated files moved, `RECIPE_NAMESPACE = LOTRMod.NAMESPACE`) recipes lived in two namespaces: datagen writes
  `data/lord_of_the_rings_-_middle_earth/recipe` + `advancement`
  (`LOTRTranscribedRecipes.RECIPE_NAMESPACE`), hand-written ones are in
  `data/lotr/recipe`. Unifying on `lotr` would change recipe IDs (recipe-book
  unlocks in existing test worlds reset). User's call.
- [x] [B1] CLEAN-UP (C4) `src/client/resources/lord_of_the_rings_-_middle_earth.client.mixins.json`
  is empty. (resolved: it lists the client mixins and `fabric.mod.json` registers it)
- [x] [B1] CLEAN-UP (C1) `LOTRMod` and `LOTRModClient` use inline fully qualified
  names (`...item.LOTRAlcoholTolerance.init()`, `...client.render.LOTRMugRenderer::new`,
  ...). Also move `LOTRMillstoneRecipes.createRecipes()` below `LOTRItems.init()`
  to mirror the original, where recipes were built after registration. (resolved
  2026-10-18: the last 72 inline names became imports; the millstone recipes already
  follow `LOTRItems.init()`)
- [B1→B2] DONE Fire info vs old `LOTRMod.load()` (confirmed by reading
  `LOTRBlockBehaviours.init`): missing entries for wood bars (5/20, e.g.
  `galadhrim_wood_bars`, `high_elf_wood_bars`), reed bars (60/20), the grass
  plants / Mordor grass / Mordor moss (60/100), grass-material slabs and stairs
  such as thatch slab/stairs (60/20 — the port only tests `isWood`), and daub
  (40/40). Double flowers need checking against `ALL_FLOWERS` (done: 60/100).
- [B1→B2] DONE Harvest levels from `LOTRMod.load()` (`setHarvestLevel`) need checking
  against `mineable/*` and `needs_*_tool` tags: e.g. silver/mithril/quendite/
  gulduril/gem ores and several storage blocks are level 2 (iron), copper/tin/
  morgul iron level 1 (stone); dirt-like blocks are shovel.
- [B2→B4] DONE `termite_mound` / `infested_termite_mound` use SAND sound; the
  original `LOTRBlockTermite` never calls setStepSound, so it had stone.
  (confirmed)
- [B2→B3] DONE `LOTRBlockWaste` picks one of `wasteBlock_var0..7` at random per
  position (`randomIcons`); the port has none of those textures. (confirmed)
- [x] [B2] `brick5_gondorRustic_00/01/10/11.png` are unused by the original code too,
  so A3's note about them can be ignored.
- [B2] ACCEPTED by the user, keep as is: composting (`LOTRBlockBehaviours.composting`) has no
  original counterpart — 1.7.10 had no composter — so its values are the port's
  own. Note that reeds, corn, grapevine and riverweed sit in `ALL_FLOWERS` and
  so compost at 0.65 like flowers.
- [B3] DONE (user: restore 3) `LOTRCornBlock.MAX_HEIGHT` is 2 with the comment "Deliberately
  2, not LOTRBlockCorn.MAX_GROW_HEIGHT's 3". The original grows 3-high corn
  (two ear-bearing stalks). No reason is recorded; keep 2 or restore 3?
- [B3] NOTE reeds were redesigned on request (rooted underwater, grow up out of
  it; the original sat on top of the water). Bone meal on reeds and the berry-
  pick sound on grape harvest are port additions. Left as they are.
- [x] [B3] Grapevine: when a vine loses its support the original dropped its
  grapes/seeds before reverting to a post; the port reverts silently
  (`updateShape` cannot drop). The vine's selection box also widened with age
  (0.1875 → 0.375 half-width). Breaking a vine uses the vanilla crop loot shape,
  not `getVineDrops`' age-scaled seed chance. (confirmed, minor) (fixed 2026-10-18: a
  scheduled tick drops the harvest and the post and leaves air, as checkCanStay did; the
  outline widens with age; the vines' loot is getVineDrops, fortune included)
- [x] [B3→D10] ~~Saplings use placeholder `TreeGrower`s and cannot grow until the
  LOTR tree features exist~~ (D10d). ~~Grapes' ×1.6 Dorwinion growth bonus~~ (ported).
  ~~Yam crop metadata 8 (wild yam on grass)~~ (2026-10-18: `LOTRYamCropBlock.WILD`, ripe,
  not growing, staying on grass; world gen placed age-0 crops that could not survive)
- [B3→D7] DONE (D7c) Achievements `harvestGrapes` and `pickBanana` fire from these blocks.
- [x] [B4] DEFERRED by the user ("leave the leaves for now") — leaf particles. (done since:
  `LOTRLeafParticleOptions`) `LOTRBlockLeaves` (gold mallorn, mirk-oak,
  red) and `LOTRBlockLeaves7` (green) drop falling-leaf particles drawn from
  cells of the sheet `old mod/.../assets/lotr/misc/particles.png`. Modern
  particles need one PNG per sprite, i.e. cropping cells of that sheet into
  new files (pixels unchanged, but new images). Allowed?
- [B4] DELIBERATE (port choices, left in place; user may review):
  Khamûl's fire-jar blast breaks no blocks and chains jars within 3 blocks
  explicitly (original's blast broke blocks and chained through that); the
  fire has an age ceiling and generations (original only had the 1-in-12
  burn-out); beacon adds campfire-style lava sparks and a steady smoke column
  (original had neither); gates and totems refuse pistons
  (original pushable); open full-block Dwarven doors let light through
  (original's lightOpacity 255 held even when open); Dwarven doors adopt the
  facing of a door they are placed against (needed to build ithildin doors by
  hand).
- [x] [B4→D] (all done: termites, the quagmire, banner protection in `LOTRKhamulsFireBlock`, the
  table's squadron and conquest screens, `KEBAB_DATA`) Needs other systems: termite mound spawning termites (mob), quagmire
  letting spiders through, Dwarven door / grape / banana / beacon achievements
  (done, D7c), banner protection smothering Khamûl's fire, the table of command's
  squadron and conquest screens, kebab stand keeping meat in its item (original
  stored it in NBT; now it drops).
- [x] [B4→B5] Block-entity behaviour itself (dart trap firing, forge smelting,
  kebab cooking, animal jar, weapon rack contents) is B5's audit.
- [B5a→D7] DONE (D7c) Unsmeltery `unsmelt` achievement on taking the output.
- [B15→B6] DONE (user: fix it) Recipe namespace: B1 is marked DONE ("unified on `lotr`"), but
  `LOTRRecipeProvider`'s mechanical recipes (planks, beams, smooth stone,
  cut blocks, and smelting) are saved without an explicit id, so Fabric files
  703 of them under `lord_of_the_rings_-_middle_earth` (in the 0.2.2 jar
  too). 49 of those share result and type with a recipe under `lotr` (e.g.
  `mud_slab`, `naurite_from_smelting`, `sulfur_from_smelting`) and may be
  duplicates. Not changed: recipe IDs are the user's call (B1). (confirmed)
  Fixed: `LOTRRecipeProvider.getRecipeIdentifier` returns the `lotr`
  namespace, so all 1,532 generated recipes are `lotr:` (703 moved, no path
  collisions, nothing else in the generated output changed, and nothing
  referred to the old ids). The duplicates were between datagen and older
  hand-written JSON under `src/main/resources/data/lotr/recipe`: 38
  hand-written recipes that datagen already produced in equivalent form were
  deleted (and removed from git). They were the cracked bricks/pillars,
  scorched stone, ore smeltings, salt, dried reeds, mud slab and three
  faction shish kebabs. The millstone's two recipes (iron and bronze) are
  both original. `parity_recipes.py`: 2,089 present, 0 missing.
- [x] [D9d] `LOTRNPCEntity` has no `getBaseExperienceReward`, so an NPC without
  its own override gives vanilla's 0 XP; the original's
  `LOTREntityNPC.getExperiencePoints` gave 4–6 to every NPC that did not
  override it. The Bree-men override it themselves; the other NPCs (wargs
  among them) are not checked. (confirmed) (resolved: `LOTRNPCEntity.getBaseExperienceReward`
  gives 4-6)
- [D9d] Traders' rabbit stew: user decision, they sell vanilla `Items.RABBIT_STEW` (Hobbit bartender and Bree innkeepers), not `lotr:rabbit_stew`. (resolved)
- [D9g] `LOTREntityHobbitOrcharder.shouldTraderRespawn()` returned false in
  the original, so an orcharder brought back by a respawner is not brought
  back again. The port's respawner now reads `shouldTraderRespawn()`, but
  `LOTRHobbitOrcharderEntity` did not override it, so it kept respawning.
  (resolved: it now returns false)
- [x] [D15] `old mod/.../LOTREventHandler.java:848` (onExplosionDetonate) — this
  fork cancels every explosion (`ExplosionEvent.Start`) in Middle-earth and
  Utumno: no creeper, TNT, orc bomb or fire pot blows up there, and the
  return portal's flash is cancelled too. Not ported; the port's orc bombs,
  fire pots and creepers explode in Middle-earth. Needs the user's call
  whether to port it. (confirmed) (ported 2026-10-23 at the user's word, "make it like the og":
  `LOTRServerLevelExplosionMixin` cancels `ServerLevel.explode`, which every overload ends in, in
  both dimensions)
- [x] [map drag fix, 2026-10-11] `LOTRFactionsScreen:642`, `LOTRShieldsScreen:150`,
  `LOTRTitlesScreen:185`, `LOTRFellowshipsScreen:779`, `LOTRAchievementsScreen:136,246`,
  `LOTRRedBookScreen:366` read `mouseHandler.isLeftPressed()`, which 26.2 only
  updates while no screen is open, so dragging their scroll bars never works
  (confirmed in `MouseHandler`; the map now reads the button from GLFW). (suspected
  in game, confirmed in code) (fixed 2026-10-18: all read the button through
  `LOTRMenuBaseScreen.isLeftButtonDown`, as the map does)
- [x] [W0, 2026-10-11] A Bree/hobbit chest's written book "Tale of the Squirrel and the
  Spring-gnomes" fails to save: 26.2 caps book titles at 32 characters (42 here),
  so the item is dropped from the chest on save. (confirmed, log) (fixed 2026-10-18:
  `LOTRLore.createLoreBook` keeps a longer title whole as the book's name and cuts the
  stored title to 32)
- [E0d] Game test `everyBlockLootTableExists` (2026-10-27): 16 blocks name a loot table that
  does not exist, so they drop nothing unless code drops for them: the eleven placed vessels
  (`mug_block`, `ceramic_mug_block`, `wooden_cup_block`, `bottle_block`, `wine_glass_block`,
  `ale_horn_block`, `golden_ale_horn_block`, `skull_cup_block`, `copper_goblet_block`,
  `silver_goblet_block`, `golden_goblet_block`), `barrel`, `kebab_stand`,
  `kebab_stand_sand`, `carved_sign`, `carved_ithildin_sign`. For each, E4/E5 check what the
  original dropped and either add the loot table or mark the block `noLootTable()` where its
  block entity drops for it. (confirmed by the test) (done E4, 2026-10-29: all sixteen are
  `noLootTable()` -- the vessels, barrel and kebab stands drop through their block entities'
  `preRemoveSideEffects`, and `LOTRBlockSignCarved.getItemDropped` returned null)
- [E0, alcohol] `LOTRPlayerData.decreaseAlcoholTolerance` (one point less every 24000 ticks
  the player is online) has no port counterpart: tolerance only ever grows. E11 (hub map).
  (confirmed: nothing but `LOTRDrinkItem` touches `LOTRAlcoholTolerance`)
- [E1] The original replaced five vanilla things at start-up, none yet checked in the port:
  the vanilla leaves (`LOTRBlockLeavesVanilla1/2`: LOTR leaf behaviour, seasonal colours,
  jungle saplings 1 in 30), the oak fence (`LOTRBlockFenceVanilla`, a `LOTRBlockFence`), the
  cake (`LOTRBlockPlaceableFood`), and the potion and glass bottle (`LOTRItemPotion`,
  `LOTRItemGlassBottle`: right-clicking a block places the vessel, `LOTRItemMug.tryPlaceMug`).
  E4 (leaves, fence) and E6b (cake, potion, bottle). (suspected; `LOTRVanillaVessels` may
  cover the bottle) (E6, 2026-10-29: the fence's joins are E3's mixin, the bottle and potion
  `LOTRVanillaVessels`; the leaves and cake are a question for the user, backlog [E6])
- [E1] `postload` multiplied every biome's water colour by the base water colour, a 1.7.10
  rendering adaptation; E28 checks D10g's water colours against it. (suspected)
- [E6] Two of the original's vanilla replacements still differ, both changing vanilla content
  -- the user's call: (1) `LOTRBlockLeavesVanilla1/2`: jungle leaves dropped a sapling one in
  30 and dark oak one in 12 (vanilla 40 and 20), and the replaced oak leaves dropped no apple
  (and no stick); their seasonal colours are E28's. (2) `LOTRBlockPlaceableFood` as the cake:
  a whole cake broken dropped itself (vanilla's never does); its six slices to today's seven
  are an inherited value. Also the command horn (register): the original's 2-second blow.
  (decided 2026-10-29, the user: "Keep the port" -- all three in the register)
- [E4b] `lotr:ivy` and `lotr:red_ivy` have no original block: the original shipped `ivy.png`
  and `ivyRed.png` but registered nothing that used them. The port made two climbable vines of
  them (in a creative tab, with loot). **Kept (user, 2026-10-30).**
- [E4a] `lotr:mordor_moss_rock` ("Mossy Mordor Rock") has no original block: the original's
  `LOTRBlockRock.getIcon` drew Mordor rock's sides with `rock_mordor_moss` whenever Withered
  Moss lay on top -- a look, not a block. The port made it a separate block, which nothing
  places. Mirroring the original means a Mordor rock state (moss above, set from the block
  above) and removing the block, which drops it from existing worlds -- the user's call.
  (done 2026-10-29, the user: "Keep the original function with the new block as well":
  `client/render/LOTRMossyMordorRockModel` draws Mordor rock's sides mossy under Withered Moss,
  as `LOTRBlockRock.getIcon` did, and the block stays; register)
- [E2] `LOTREventHandler.onItemPickup` also stripped vanilla enchantments from a picked-up
  stack when "Enchanting: Auto-remove vanilla enchants" was on; the port strips them only
  on the three-second sweep (`LOTRConfigRules`). E8. (done E8, 2026-10-29: `LOTRItemEntityMixin`)
- [E1] The six crops' own items (`lotr:flax_crop` ...; the original's registerBlock gave every
  block an ItemBlock, named by no lang key and in no tab) have no item model: `/give` shows the
  missing model, where the original drew the crop's first stage. Only commands reach them; E4.
  (done E4, 2026-10-29: `LOTRModelProvider` gives each a flat model of its `_stage0` texture)
