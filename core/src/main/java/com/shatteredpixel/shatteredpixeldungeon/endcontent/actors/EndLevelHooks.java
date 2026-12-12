/*
 * Shattered Pixel Dungeon: End — level extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

/** Bridges challenge-specific mob creation rules into the core level API. */
public final class EndLevelHooks implements Level.ExtensionHooks {

	@Override public boolean crumblingSwiftBlessed(Mob mob) {
		return ChallengeEffects.crumblingSwiftBlessed(mob);
	}
	@Override public float mobHpMultiplier(Mob mob) {
		return ChallengeEffects.mobHPMultiplier(mob);
	}
	@Override public boolean rollGiant(Mob mob) {
		return ChallengeEffects.rollGiant(mob);
	}
	@Override public void applyGiant(Mob mob) {
		ChallengeEffects.applyGiant(mob);
	}
	@Override public boolean rollMysticRevival(Mob mob) {
		return ChallengeEffects.rollMysticRevival(mob);
	}

	@Override public Level.Feeling overrideFeeling(Level.Feeling current) {
		if (ChallengeEffects.floodedEnabled()) return Level.Feeling.WATER;
		if (ChallengeEffects.abandonedEnabled()) return Level.Feeling.GRASS;
		return current;
	}
	@Override public int consumeVengefulSouls() {
		return ChallengeEffects.consumeVengefulSouls();
	}
	@Override public void spawnVengefulWraith(int cell) {
		ChallengeEffects.spawnWraithAt(cell);
	}
	@Override public void startLegionIfEnabled() {
		ChallengeEffects.startLegionIfEnabled();
	}
	@Override public boolean chernobylEnabled() { return ChallengeEffects.chernobylEnabled(); }
	@Override public boolean flowerEnabled() { return ChallengeEffects.flowerEnabled(); }
	@Override public boolean rollFlower() { return ChallengeEffects.rollFlower(); }
	@Override public float chestCountMultiplier() { return ChallengeEffects.chestCountMultiplier(); }
	@Override public int chestContentBonus() { return ChallengeEffects.chestContentBonus(); }
	@Override public boolean mimicsEnabled() { return ChallengeEffects.mimicsEnabled(); }
	@Override public boolean shouldConvertDropToGold(Item item) {
		return ChallengeEffects.shouldConvertDropToGold(item);
	}
	@Override public float dropKeepChance(Item item) { return ChallengeEffects.dropKeepChance(item); }
	@Override public boolean extraDropCopy(Item item) { return ChallengeEffects.extraDropCopy(item); }

	@Override public boolean endlessUpgradeScrollCopiesEnabled() {
		return ChallengeEffects.endlessEnabled()
				&& com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.cycles() >= 1;
	}
	@Override public boolean belovedGirlEnabled() { return ChallengeEffects.belovedGirlEnabled(); }
	@Override public boolean shouldSpawnFairyFragment(int depth) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.FairyFragment.shouldSpawnOnFloor(depth);
	}
	@Override public int pickFairyFragmentCell(Level level) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.FairyFragment.pickDropCell(level);
	}
	@Override public Item rollMissingFairyFragmentKind() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.FairyFragment.rollMissingKind();
	}
	@Override public void debugChallenge(String message) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.log(
				com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.CHALLENGE, message);
	}
	@Override public void debugChallengeError(String message, Throwable error) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.err(
				com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.CHALLENGE, message, error);
	}
}
