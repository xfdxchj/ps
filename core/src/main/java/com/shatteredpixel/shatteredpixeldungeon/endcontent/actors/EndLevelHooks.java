/*
 * Shattered Pixel Dungeon: End — level extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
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
}
