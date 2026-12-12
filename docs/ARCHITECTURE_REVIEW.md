# Architecture Review and Refactoring Direction

This document records the first engineering pass over the custom Shattered Pixel Dungeon fork. The intent is to preserve the upstream game loop and save format while making custom gameplay systems safer to extend.

## Current structural risks

1. **Custom combat state leaked through global flags.** The evolved enchantment bow used static mutable flags to change the chance calculation inside the base weapon class. A nested proc or an unrelated attack on the same frame could observe that state.
2. **Feature implementations were duplicated.** The three evolved spirit bows repeated the same damage scaling and could drift apart during later balance changes.
3. **String-based reflection was used for a fixed set of enchantments.** The curated pool used class-name strings and called Class.forName during gameplay. This turns simple compile-time references into runtime failure points.
4. **Summon placement had an unsafe fallback.** If no adjacent cell was available, the old implementation fell back to the victim's cell, which could already be occupied. Linear neighbour offsets could also wrap across a row boundary.
5. **A registry promised stable ordering while using HashMap.** The evolved-wand list was documented as preserving registration order, but HashMap does not guarantee it.
6. **Build verification is asynchronous.** The repository's CI compiles desktop and Android targets. A successful desktop task alone is not proof that the Android package or in-game behavior is correct.

## Changes in this pass

- Replaced the evolved bow's global forcingDuringHit / additiveDuringHit flags with a scoped weapon-proc context in Weapon. The context is restored in finally, including nested enchantment calls.
- Moved the evolved bow's chance bonus and forced-proc behavior behind overridable weapon methods. The base enchantment system no longer imports or names EndSpiritBowMight.
- Kept the additive +0.3 chance bonus in the additive chance path only, avoiding double-counting it in the generic multiplier.
- Added EndSpiritBowBase to own the shared 1.2x damage scaling for evolved bows.
- Replaced the curated enchantment string list with typed class references and changed the 5-choice selection to sampling without replacement.
- Removed temporary combat debug output from the evolved bow implementations.
- Made summon creation fail safely when no valid cell exists and prevented neighbour offsets from wrapping across map edges.
- Removed temporary summon debug output.
- Changed the evolved-wand registry to LinkedHashMap and made its lookup return type precise and null-safe.

## Armor extension boundary

- Added `Armor.ExtensionHooks` for the three custom extension concerns previously called directly by the engine armor class: armor-value multiplier, extra generated-armor curse chance, and the additional random-glyph roll.
- Added `EndArmorHooks` as the adapter for the medieval-knight challenge, reincarnation-ring armor multiplier, cursed-equipment challenge, and random-enchant challenge.
- Registered the adapter during `ShatteredPixelDungeon.create()`, alongside the weapon adapter.
- `Armor.java` now has no direct `.endcontent.` references. Its core armor formulas and the location/order of random rolls are unchanged; the optional hook fallback is neutral (multiplier 1, extra curse chance 0, no extra glyph roll).
- The armor multiplier remains applied only in the no-argument `DRMin()` / `DRMax()` methods. The level-argument overloads remain base calculations, preventing the multiplier from being applied twice through `DRMin(lvl)` calling `DRMax(lvl)`.

## Wand extension boundary

- Added `Wand.ExtensionHooks` for the three optional extension concerns previously embedded in the core wand lifecycle: chaos-wand substitution, post-cast spell-combo rolls, and recharge multipliers.
- Added `EndWandHooks` to delegate those behaviors to challenge effects, Jujutsu, ring affixes, and the evolved-wand bonus.
- Registered the adapter during `ShatteredPixelDungeon.create()`, alongside the weapon and armor adapters.
- `Wand.java` now has no direct `.endcontent.` references. The core still owns when the hooks run: chaos substitution remains immediately before the actual `onZap`, spell combo remains after that zap, and recharge modifiers remain inside the existing recharge calculation.
- The hook fallbacks are neutral (`null` chaos wand, no combo, multiplier 1). With the adapter registered at startup, current End behavior is retained.
- The evolved-wand +20% recharge check deliberately preserves the prior class-name predicate rather than broadening the set of affected wand classes.

## Character extension boundary

- Added `Char.ExtensionHooks` for optional character-name overrides.
- Added `EndCharHooks` to keep the cute-rat challenge's name substitution and its Rat localization lookup in the End adapter.
- Registered the adapter during `ShatteredPixelDungeon.create()`.
- `Char.name()` now asks the optional hook for an override and falls back to the original `Messages.get(this, "name")` path when no override is supplied. This preserves the default name path and keeps the challenge-specific rule out of the base actor class.
- This is a deliberately narrow first extraction. The remaining combat, damage, death, and status-effect integrations in `Char` are much more behavior-sensitive and are not treated as solved by this change.

## Hero progression extension boundary

- Added `Hero.ExtensionHooks` for two isolated challenge-driven progression rules: disabling talent effects and granting additional talent points per tier.
- Added `EndHeroHooks` to delegate those decisions to `ChallengeEffects`, registered during game startup.
- `pointsInTalent()` still returns zero before scanning the talent maps when the disable rule is active; `bonusTalentPoints()` still adds the challenge bonus after the existing Divine Inspiration bonus. The default fallback is neutral (talents remain enabled and no extra points are granted).
- This extraction intentionally excludes combat calculations, turn processing, damage handling, and experience/level-cap logic, whose ordering and side effects require separate review.

## Recommended target architecture

Keep the upstream engine and platform modules stable. Treat custom gameplay as feature modules inside the existing core module first; only split Gradle modules when dependency boundaries are proven and stable.

```text
core
├── upstream game loop, actors, levels, items, UI
└── endcontent
    ├── api          shared extension contracts and event context
    ├── combat       weapon/enchantment combat extensions
    ├── weapons      custom weapons, suffixes, durability
    ├── wands        evolved wands and their registry
    ├── challenges  challenge definitions and effects
    ├── items       custom items and recipes
    └── persistence save migration and namespaced extension data
```

### Next refactoring stages

1. **Extension boundary:** continue removing direct endcontent references from upstream classes. Prefer small interfaces registered once during game startup over per-feature hard-coded imports.
2. **Namespaced item data:** consolidate custom weapon fields into a versioned extension data object. Preserve existing Bundle keys during migration so old saves remain readable.
3. **Combat event contract:** standardize attack phases (before hit, after damage, after kill) and make delayed effects use explicit immutable snapshots rather than capturing mutable combat state implicitly.
4. **Typed registries:** replace string class names and scattered registration logic with typed registries that validate entries during startup.
5. **Verification:** add focused tests for pure registries, selection logic, damage calculations, and save migration; keep desktop and Android CI builds as required gates.
6. **Gameplay regression pass:** verify old saves, ranged attacks, enchantment interactions, boss exclusions, summon placement, and Android runtime behavior before merging.

## Validation status

The repository CI is the source of truth for compilation. Several earlier commits in this branch passed desktop and Android builds. The first extension-hook commits exposed an incomplete interface contract in CI; that contract has since been completed. The Wand-hook pass and its accompanying documentation passed the desktop and Android CI workflow in run `48807382405`. No claim of in-game regression testing is made by this document.


## Mob stat extension boundary

- Added `Mob.ExtensionHooks` for the two progression modifiers that only affect the final mob attack interval and movement speed.
- Added `EndMobHooks` to delegate those values to `Reincarnation`, and registered it during startup.
- `Mob.attackDelay()` still applies the modifier by dividing the base delay, while `Mob.speed()` still applies the modifier after the vanilla/Ascension speed calculation. The calculations remain at their original call sites and in their original order.
- The hooks are neutral when no adapter is registered. This is a narrow extraction only: mob spawning, HP setup, AI, targeting, attacks, damage, rewards, and visual challenge rules remain in `Mob` pending separate behavior review.


## Mob loot extension boundary

- Extended `Mob.ExtensionHooks` with the ordinary-mob drop-chance multiplier and the challenge switch that suppresses ordinary item drops.
- `EndMobHooks` delegates these decisions to `ChallengeEffects`; `Mob` no longer imports the challenge package for these two loot rules.
- The special-mob exclusion remains in `lootChance()`: champions, bosses, and minibosses do not receive the ordinary-mob drop multiplier. The multiplier is still applied after the existing Ring of Wealth, Bounty Hunter, and Shard of Oblivion contributions.
- The no-item-drops check remains at the start of `rollToDropLoot()`, before the ordinary loot and Ring of Wealth bonus-drop sections. The existing early return and downstream coin handling are not rearranged.
- No loot rolls, item generation, stolen-loot checks, Lucky procs, Soul Mark behavior, or boss-specific quest drops were moved.
- As with the other Mob hooks, an unregistered adapter means a neutral multiplier (1) and no suppression.


## Mob experience extension boundary

- Extended `Mob.ExtensionHooks` with the effective experience-level-cap and experience-override decisions.
- `EndMobHooks` delegates the level-cap exception to the challenge level-cap rule and the positive experience replacement to the crumbling challenge rule.
- `Mob.destroy()` retains ownership of the full reward sequence: vanilla level eligibility is still evaluated first, the challenge replacement still applies only when the initial experience is positive, Ascension's zero-experience fallback still runs afterward, and status display / `Hero.earnExp()` / Monk energy remain in their original order.
- The adapter-free fallback preserves the ordinary `maxLvl` check and leaves the initially calculated experience unchanged.
- No kill callbacks, loot, bounty gold, kill talents, death effects, or post-death Soul Mark behavior were moved. Those paths remain coupled to ordering-sensitive death processing and need separate review.


## Mob pre-loot death callback boundary

- Added `Mob.ExtensionHooks.onEnemyDeathBeforeLoot(Mob, Object)` and implemented it in `EndMobHooks`.
- The adapter now owns the five ordered extension callbacks previously embedded in `Mob.die()`: stolen-gold return, weapon-kill awakening progress, Grimm soul reward, necromancer wraith roll/spawn, and vengeful-soul recording.
- The call remains inside the existing `alignment == ENEMY` branch and immediately before `rollToDropLoot()`. The callback order is unchanged; the hook receives the original death cause so weapon-kill attribution remains intact.
- Bounty-gold calculation and dropping remain after `rollToDropLoot()`; kill talents remain after bounty handling; vanilla death processing and Soul Mark behavior remain after those steps. These were deliberately not folded into the new hook.
- The hook is an orchestration boundary, not a claim that the death pipeline is fully decoupled. Explosion, hazard statistics, drop generation, bounty, talent triggers, and post-death effects remain at their original call sites.


- The bounty reward amount is now queried through `Mob.ExtensionHooks.bountyGold(Mob)`; the adapter delegates to the challenge rule. The actual `Dungeon.level.drop(new Gold(...), pos)` operation remains in `Mob.die()` after ordinary loot, preserving world-drop placement and pickup behavior.


## Mob spawn-property extension boundary

- Added `Mob.ExtensionHooks.allMobsDemonic(Mob)` and implemented it in `EndMobHooks` for the challenge that marks every mob as `DEMONIC`.
- The `properties.add(Property.DEMONIC)` operation remains in `Mob.onAdd()`; only the challenge-state query moved behind the adapter. This keeps the engine responsible for mutating its own property set.
- The hook remains at the original point: inside the `firstAdded` block, after Ascension HP scaling and the crumbling-HP override, and before child-labor, invisibility, reincarnation HP, endless-scaling, and Jujutsu adjustments. No random roll or additional state mutation was introduced.
- If no adapter is registered, the optional rule is inactive; normal startup registers `EndMobHooks` before gameplay.


## Mob one-time invisibility roll boundary

- Added `Mob.ExtensionHooks.rollFlyingThiefInvisible(Mob)` and delegated the flying-thief challenge decision to `EndMobHooks`.
- `Mob.onAdd()` still owns the resulting `invisible = 1` state change. The call remains at its original location inside the `firstAdded` initialization block, so the challenge's one-time probability roll is not repeated per turn or per sprite creation.
- Boss exclusion, challenge gating, the dungeon-of-monsters probability adjustment, and the random roll remain inside the existing `ChallengeEffects` implementation. No RNG call was added or moved; only the call boundary changed.
- The optional hook fallback is false when no adapter is registered.


## Mob first-entry HP and summon extension boundaries

- Moved the challenge HP-table lookup behind `configuredHitPoints`; the actual HP/HT assignment remains in `Mob.onAdd()`.
- Moved the child-labor probability and HP multiplier lookup behind `childLaborHitPointMultiplier`. The Boss/MiniBoss guard remains in `Mob.onAdd()`, before the hook is called, so excluded enemies do not consume a random roll. HP assignment and permanent Haste/mark buffs remain core-owned.
- Moved Reincarnation's thick-hide multiplier and regional stat-ratio calculation behind hooks. The existing order and percentage-preservation math remain in `Mob.onAdd()`.
- Moved the Jujutsu health-rule predicate behind a hook; the core still performs the HP/HT scaling.
- Moved the champion-minion spawn callback behind `onMobAdded`; it remains after the first-entry block, at the original point, so its behavior on subsequent actor additions is preserved.
- These are delegation-only changes. No HP rule was reordered, no new random call was added, and all actual Mob state mutations remain in Mob.


## Additional Mob AI and presentation hooks

- Aging-sleep probability, Reincarnation howl availability, stack-spread callback, peaceful-dungeon predicate, cute-rat sprite replacement, and giant sprite scaling now route through Mob.ExtensionHooks.
- Mob retains the original buff, AI, sprite, and scaling operations. Each predicate/callback remains at its original call site, preserving timing and random-roll order.


## Mob ranged attack and damage extension boundaries

- Routed rock-throw eligibility and execution through separate hooks, preserving the distinction between AI reachability and the later attack action.
- Routed magic-mob eligibility, random wand selection, and Reincarnation mapped-depth lookup through hooks. The eligibility roll remains before the independent 13% trigger roll; wand selection still occurs only after both pass.
- Routed erosion enablement, immovable-block damage immunity and its localized status text, fly splitting, berserk marking, and death-detonation enablement through hooks.
- Mob continues to own attack timing, spell execution, damage rejection, split callback timing before super.damage, and actual death explosion execution.


## Mob sprite and diagnostic extension boundaries

- Routed the absurd-world sprite mode, its one-time sprite roll, and its diagnostic toggle through hooks. Sprite-class selection, the persisted ChallengeAbsurdMark value, reflection fallback, and actual sprite replacement remain in Mob.
- Routed Mob's optional diagnostic messages through a small debugLog hook, removing the final direct dependency on the End debug utility while preserving the same log category and message text.
- With these changes, Mob's remaining endcontent integration is intended to be exclusively through ExtensionHooks; package-name matches in comments are historical explanations, not executable dependencies.


## Mob boundary completion checkpoint

- Source scan of executable Mob.java statements found no remaining direct endcontent package references. Remaining textual matches are explanatory comments only.
- The Mob.ExtensionHooks interface contains 37 methods and EndMobHooks implements all 37; a source-level signature-name check found no missing implementations.
- Latest complete CI for this checkpoint: run 48975020810, commit 85b409ecde6930d4a91ea220a854d3ca98fc5605, success. This confirms compilation/build only; it does not replace the user's existing 20+ rounds of actual playtesting or add a new manual playtest claim.


## Char attack-hit callback boundary

- Consolidated the End challenge attack-hit callbacks into Char.ExtensionHooks.onAttackHit and implemented their existing order in EndCharHooks: bleed, peaceful-contract break, chaos buff, hero-attack charm, mob gold theft, mob attack-hit progression, hero attack progression, then Rabbit Ring free-attack marking.
- The hook remains at the original point in attackOnce, after the target's damage/death resolution and before the method returns. Core hit detection, damage math, and actor timing remain in Char.
- The peaceful-contract break still requires a Hero attacker and Mob defender. Rabbit Ring still runs after the other callbacks and only for Hero attackers.


## Char final attack damage and speed hooks

- Routed the post-defenseProc revenge-fury damage adjustment through EndCharHooks at the same point before defender.damage().
- Routed the shared challenge speed multiplier and child-labor speed multiplier through hooks. Char still owns buff checks and multiplies speed at the original positions, preserving the common Hero/Mob speed pipeline.


## Char death and revival callback boundary

- Routed the ascension-revival predicate, post-lethal revenge-spread/Jujutsu kill callbacks, and character-death ally-rage callback through EndCharHooks.
- The revive check remains before the normal death branch. Revenge spread still runs before Jujutsu onKill, and both remain before die(source). The generic death callback remains at the beginning of Char.die().
- Char retains HP clamping, the branch decision, and the actual die/destroy sequence.


## Char armor and base attack-damage boundaries

- Moved the challenge armor-table override and Reincarnation monster armor multiplier into one ordered adapter method. It is called at the original point after the vanilla/Ascension DR roll and before Hero-specific zero-armor rules.
- Moved the Heaven Fall Bow armor-ignore predicate behind a hook; it remains after Sniper and Monk unarmed armor handling, so its original priority is unchanged.
- Moved the challenge base-damage table override, Jujutsu monster damage multiplier, and Reincarnation monster stat-ratio multiplier into one adapter method. Their exact order is preserved and the method is called after the base damage roll but before headshot, affix crit, and subsequent multipliers.
- No random calls were added or moved by this batch.


## Char accuracy and evasion hooks

- Routed accuracy/evasion stat adjustments through EndCharHooks in their original location: challenge table override, Wild Dog Milk attribute reduction, then King challenge multiplier.
- The random hit rolls, infinite-accuracy/evasion checks, buffs, and champion roll multipliers remain in Char and retain their original order.


## Char elite-stat multiplier hook

- Routed the shared elite-stat multiplier through EndCharHooks at all three existing call sites: attacker accuracy roll, defender evasion roll, and ChampionEnemy melee damage scaling.
- The multiplier is still applied inside each existing loop, after the champion's own factor, preserving the original stacking order.


## Char ordered attack damage modifier stage

- Consolidated the contiguous post-bonus attack-damage stage into EndCharHooks.applyAttackDamageModifiers: holy-power target multiplier, Golden Mead, Wild Dog Milk, Reincarnation Ring, momentum tracking, additive challenge bonus, low-HP multiplier, peaceful-contract break bonus, and mob-wave output scaling.
- The hook is called at the original point after base damage multipliers and flat bonus, and before vanilla Guided Light/Berserk/Fury/Champion/Ascension/defenseProc handling. The exact modifier order and the momentum update point are preserved.
- This moves only the End-specific modifier stage; core damage calculation and all vanilla modifiers remain in Char.


## Char headshot, affix critical chance, and adaptive resistance hooks

- Routed the headshot predicate and ring-affix critical chance lookup through `Char.ExtensionHooks` / `EndCharHooks`.
- Moved the Mahoraga adaptive-resistance decision, attack classification, Yog fist-to-Yog-Dzewa owner resolution, buff acquisition, and resistance application behind one adapter method. `Char` retains the damage-pipeline insertion point and receives only the resulting damage value.
- The headshot's maximum missile-damage calculation and the actual critical-damage multiplier remain in `Char`; only extension-owned decisions moved. The critical random roll remains at its original call site and therefore preserves RNG order.
- The adaptive-resistance hook is called at the original position before non-character environmental damage adjustments. The adapter retains the existing Yog boss/fist mapping and buff creation semantics.


## Char adaptive resistance and incoming-damage modifier hooks

- Headshot eligibility, ring-affix critical chance, and the Mahoraga adaptive-resistance calculation now route through `Char.ExtensionHooks` / `EndCharHooks`. Char retains the original attack/damage insertion points and applies the returned result.
- The ordered incoming-damage challenge stages now route through hooks: King reduction, Reincarnation monster reduction, Why damage-taken multiplier; post-Champion vulnerability; final damage interception and its immune sentinel; ranged-attack immunity; and anti-magic challenge reduction.
- The core still owns the surrounding damage pipeline, status display, early returns, ChampionEnemy reduction, AntiMagic glyph roll, and actual HP subtraction. Hook boundaries preserve the prior ordering. No random call was added or moved in these calculations.
- The first CI attempt for the adaptive-resistance hook exposed a source-type mismatch (`damage(Object, int)` passed an Object source); the hook contract was corrected to accept Object. CI run 48977486265 then passed desktop distribution and Android debug APK builds.


## Char survival and post-hit side-effect hooks

- Routed the incoming damage survival chain through `Char.ExtensionHooks`: challenge fatal-blow protection, Soul Requiem, Void Armor second life, Wild Dog Milk, pay-to-survive, Reincarnation's one-use fatal protection, and the challenge's undying-mob rule.
- The core retains the ordered survival checks, HP changes, buff application, status messages, early returns, and paralysis timing. The adapter supplies predicates/effects and the configured duration; no survival priority was reordered.
- Routed Revenge Fury incoming-damage scaling, Broken Power's post-hit summon callback, and the hero-damaged burn callback through the adapter at their original positions.
- Routed Char's combat diagnostic output through the same adapter. Diagnostic messages remain in the core call sites; the extension owns the logging backend.
- Source scan now finds no executable `endcontent` package references in `Char.java` except one remaining combat diagnostic call that is scheduled for the final cleanup pass.


## Char integration boundary completion checkpoint

- The final remaining `Char.java` combat diagnostic call now routes through `Char.ExtensionHooks.debugCombat`.
- A source scan of the current `Char.java` reports no executable `endcontent` package references. Core still owns the actual combat pipeline, HP changes, buff operations, status display, and call ordering; the adapter owns optional End rules and diagnostics.
- CI for the survival-hook batch found that the configured undying paralysis duration is a float, not an int. The hook contract was corrected to preserve the original type; the corrected build is pending.


## Hero stat and damage-scaling hooks

- Routed Reincarnation's mapped-depth lookup, Hero HP multipliers/floor, Ring Affix accuracy/evasion/melee/missile multipliers, Why challenge accuracy/evasion/damage multipliers, Grimm physical damage bonus, and the ordered ancient-upgrade/deity damage-range adjustment through `Hero.ExtensionHooks` / `EndHeroHooks`.
- Core Hero retains the original stat and damage calculation locations, talent/buff calculations, and the random damage roll. The damage-range hook preserves ancient-upgrade adjustment before deity blessing scaling.
- The Char survival batch's corrected CI run 48978537846 passed desktop distribution and Android debug APK builds. The current Hero stat batch is awaiting CI.


## Hero lifecycle, turn effects, and combat follow-up

- The Hero source now has no executable `endcontent` package references by source scan.
- Routed Hero-specific turn/lifecycle callbacks through `Hero.ExtensionHooks`: Jujutsu reverse-technique upkeep, winning-attack/death/hurt audio, pending music log, 404 challenge transition decision, Void Armor regeneration, Time God bubble, Deity prayer roll/cost decision, per-turn audio/environment callbacks, Holy Light healing amount, and sheep-spawn decisions/spot selection.
- Routed Black Soul experience suppression/death handling, challenge experience multiplier, Ring Affix defense multiplier, Jujutsu damage reduction/knockback, undying interruption predicate, Rabbit Ring free-attack consumption, and Hero combat diagnostics through EndHeroHooks.
- Core Hero still owns turn consumption, scene transition, buff creation/removal, HP changes/status display, sheep construction/spawning, damage bookkeeping, and death/Ankh ordering. Random rolls and their original call sites remain behind the adapter at the same point in the turn or damage flow.
- The Hero stat hook batch CI run 48979072933 passed. Current Hero lifecycle batch run 48981464871 is in progress.


## Buff potion-duration hook

- `Buff.prolong(...)` no longer calls challenge classes directly. It consumes the one-shot potion-origin duration flag and obtains the duration multiplier through `Buff.ExtensionHooks` / `EndBuffHooks`.
- The flag is still consumed exactly once at the same point immediately before `postpone`; non-potion buff durations remain multiplied by 1.0. The original target resistance calculation and postpone call are unchanged.


## Level mob-creation hooks

- Added `Level.ExtensionHooks` / `EndLevelHooks` for the challenge-owned mob creation rules at the existing `Level.createMob()` insertion points: Crumbling Swift/Blessing, mob HP multiplier, Giant roll/application, and Mystic Revival replacement decision.
- The core still owns mob instantiation, Champion roll, HP/HT mutations, Haste/Bless application, Wraith construction/stat initialization/state, and return flow. The adapter preserves the same decision order and random-roll call sites.
- Buff potion-duration hook CI run 48982284017 passed. Level mob-creation hook CI run 48982543155 pending.


## Level generation, challenge drops, and post-generation callbacks

- Expanded `Level.ExtensionHooks` / `EndLevelHooks` to cover flooded/abandoned feeling overrides, vengeful-soul consumption and Wraith spawn callback, Legion start, Chernobyl/flower generation decisions, flower rolls, chest count/content/mimic settings, gold conversion, drop keep chance, and extra-drop-copy decisions.
- Level retains all map traversal, terrain/blob placement, plant creation, chest/mimic conversion, item/heap creation, random respawn-cell selection, and actual item duplication/drop operations. Hooks are called at the same points and do not add random calls.
- The remaining Level direct references are limited to a few specialized rules (endless scroll-copy count) and Fairy Fragment spawn/diagnostic flow; these are being reviewed separately rather than moved mechanically.


## Level source boundary checkpoint

- A source scan now finds no executable `endcontent` package references in `Level.java`.
- In addition to the earlier mob-creation and generation/drop hooks, the Fairy Fragment flow now delegates enablement, floor eligibility, drop-cell selection, missing-fragment selection and diagnostics through `EndLevelHooks`. Level retains the actual heap drop and sprite handling, including its existing null checks and exception guard.
- Endless first-cycle scroll duplication is also delegated as a decision while the original copy count and item-spawn loop remain in Level.
- CI run 48982543155 passed for the earlier Level mob-creation hooks. The expanded generation/Fairy Fragment batch is under CI run 48983151203.


## Generator item-rule hooks

- Added `Generator.ExtensionHooks` / `EndGeneratorHooks` for potion category weighting, mixed-potion replacement, Gunsmith weapon-roll enablement, and Grimm weapon-drop roll.
- The core generator retains category selection, random sampling, weapon tier selection, and final item return. The mixed-potion adapter preserves the Potion-of-Strength exclusion and only replaces generated potion-category items. No new random call was introduced.
- Level's expanded generation/Fairy Fragment hook batch passed CI run 48983151203. Generator batch CI run 48983393889 pending.


## Dungeon lifecycle hooks and initialization ordering

- Jingmi sound replacement is now encapsulated by `EndDungeonHooks.reloadJingmiSoundsIfEnabled()`. Dungeon retains the original call point after the challenge mask is loaded; the adapter retains the enabled check and the unload-then-load sequence for preloaded sound assets.
- Deity defense scaling now consistently uses `Dungeon.ExtensionHooks.deityDefenseMultiplier()`, rather than bypassing the adapter at the accuracy/evasion scaling site.
- New-run challenge-area setup was moved to after `Statistics.reset()`. The reset now clears `Statistics.challengeMask`, so a new run cannot inherit a prior run's static area selection. The adapter then derives the active area from the current challenge mask, with the legacy settings fallback preserved.
- The challenge-area selection hook must remain after statistics reset. Moving it earlier would allow reset to clear area flags and could make the prior static mask override the newly selected area.
- CI run 48989390514 passed desktop distribution and Android debug APK builds for this checkpoint.
- Remaining Dungeon coupling is substantial and intentionally unresolved: challenge progression and resource rules, challenge-area level routing, reincarnation, special level types, convenience/test grants, and challenge-mask save/preview compatibility. These paths affect generation, persistence, and RNG order; migrate them in bounded batches with explicit compatibility review rather than a broad textual replacement.


## Dungeon boss-floor policy hook

- Moved challenge-aware boss-floor policy from `Dungeon.bossLevel(int)` into `Dungeon.ExtensionHooks.bossLevel(int)` / `EndDungeonHooks`.
- The adapter preserves challenge-area boss offsets (4 and 9), reincarnation mapped-floor handling, the challenge-defined boss interval, and the maximum main-depth check in the same precedence order. No RNG is consumed by this policy.
- Dungeon retains the original vanilla fallback (every fifth floor through floor 25) when no End adapter is registered.
- CI run 48990157835 passed desktop distribution and Android debug APK builds.


## Dungeon resource, reward, and post-generation hooks

- Resource scheduling now obtains `resourceSegment`, `resourceFloorInSegment`, and the gambler challenge's upgrade-scroll suppression policy through `Dungeon.ExtensionHooks`. Random rolls in `posNeeded`, `souNeeded`, `asNeeded`, and related limited-drop decisions remain in Dungeon at their original points. This preserves the RNG call sequence for a fixed state.
- New-region policy now obtains region-start status, gold scaling, enchantment-scroll count, and purity-potion count through hooks. Localized challenge text is also resolved by the End adapter. Item collection, gold mutation, and logging stay in Dungeon.
- Post-generation challenge effects now delegate wall collapse, bonus-bomb quantity, peaceful/deity reset, auction refresh, and boss-guard policy/spawning through hooks. The ordering relative to `level.create()`, no-killing qualification, and the boss-floor check remains unchanged. Bomb-cell selection remains in Dungeon; delegated methods execute at the same call positions.
- Full-dungeon and crumbling-dungeon depth transforms now route through hooks, while the level-selection switch remains in Dungeon.
- CI run 48991928011 passed Desktop distribution and Android debug APK.
- Remaining Dungeon references are not all candidates for blind extraction: challenge-mask save/preview migration, challenge-area level construction, reincarnation state transitions, specialized level types, and convenience/test item grants need separate review of persistence, level lifecycle, and content ownership.


## Convenience challenge inventory ownership

- The large convenience-challenge starting inventory block was moved from `Dungeon.initHero` into `EndDungeonHooks.grantConvenienceChallenge(Hero)`.
- Dungeon retains the `CONVENIENCE` challenge gate and invokes the adapter at the same point after starting gear / extreme-state setup. The adapter owns all End-specific item construction, special backpack-front insertion for guaranteed visibility, random legendary-weapon selection, and catalog/discovery marking.
- The random legendary selection remains in the same startup phase and uses the same random source; the code was moved rather than redesigned. No new random rolls were added.
- Removed Dungeon's evolved-wand class imports and the stale comment referring to gem grants. This is only an ownership cleanup; the convenience challenge's current test inventory is retained, and no gem system is restored.
- CI run 48992658492 passed Desktop distribution and Android debug APK.


## Dungeon extension boundary — challenge routing and special runtime services

- Challenge-area routing now uses `Dungeon.ExtensionHooks.challengeAreaAtDepth(int)` and `createChallengeAreaLevel(int,int,int)`. `EndDungeonHooks` delegates to `ChallengeArea`; Dungeon retains the branch/depth decision tree, including the 26F reincarnation-vs-area decision and the post-26F continuation decision. The adapter returns the same area plan and calls the same area constructors, preserving area ordering and in-area offsets.
- The Alice Realm special floor is now detected and instantiated through `isAliceRealmDepth(int)` / `createAliceRealm()`. Dungeon still gives this floor its original highest priority, explicitly calls `level.create()`, and returns before ordinary branch routing.
- The Chernobyl gas keeper startup call now routes through `ensureChernobylKeeper()`. The call remains after `Actor.init()` and `level.addRespawner()`, preserving the original actor lifecycle point that prevents the keeper from being cleared or starting before the level is ready.
- Dungeon's remaining executable End package references are now limited to the ChallengeMask / ChallengeRegistry state and persistence compatibility paths. These are intentional data-schema boundaries for now, not challenge gameplay rules or level constructors. Do not remove or relocate them without reviewing old-save compatibility and the challenge-mask public API.
- The current Dungeon hook contract has 41 methods and EndDungeonHooks implements all 41. The adapter is installed in `ShatteredPixelDungeon.create()` before the superclass create call and before Dungeon initialization can run.
- ChallengeArea's stale capacity comment was corrected from three longs / 192 bits to four longs / 256 bits. No serialized field names or save layout were changed.
- CI run 48995255096 passed Desktop distribution and Android debug APK builds for commit 69f8073322adf795497e6e4f65d8429cf1cbac7d. This is build evidence only; no new in-game manual regression is claimed for this batch.


## Challenge-mask compatibility boundary and validation

- `Dungeon.restoreGame()` treats the persisted full `challenge_mask` array as canonical and rebuilds the legacy `Dungeon.challenges` projection through `setChallengeMask()`. Only saves without the full-mask key use `setChallenges(legacyInt)` as the legacy migration path. This prevents a malformed or mismatched pair of fields from leaving old and new challenge checks in different states.
- `Dungeon.preview()` similarly derives the legacy projection from the full mask when present, keeping save-list metadata aligned with the actual restore path.
- `ChallengeMask.fromLegacyInt()` and `toLegacyInt()` now delegate to `ChallengeRegistry`. The previous raw low-bit implementation incorrectly assumed that legacy bit positions matched challenge table IDs; the registry's explicit `legacyBit` mapping is the only valid conversion boundary (for example, classic challenge IDs are 109–117).
- Startup `SelfCheck.checkChallenges()` now validates that every registered ID fits the current mask capacity, legacy bits are not assigned more than once, and the complete legacy-mask conversion round-trips. These checks report to the startup diagnostic log; they do not replace in-game playtesting.
- Comments in `ChallengeMask` and `SPDSettings` were synchronized to four `long` words / IDs 0–255. No Bundle key, preference key, or serialized layout was changed.
- CI run 48997704847 passed Desktop distribution and Android debug APK for commit 34da7e963ddf2f5cf27da427bb9220c9272ee1f0.
