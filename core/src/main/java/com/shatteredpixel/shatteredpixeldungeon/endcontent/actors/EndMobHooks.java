/*
 * Shattered Pixel Dungeon: End — mob extension adapter.
 *
 * Keeps optional progression-based mob stat modifiers outside the core Mob class.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation;

/** Bridges core mob stat hooks to the End progression systems. */
public final class EndMobHooks implements Mob.ExtensionHooks {

	@Override
	public float attackSpeedMultiplier(Mob mob) {
		return Reincarnation.mobAttackSpeedMultiplier();
	}

	@Override
	public float movementSpeedMultiplier(Mob mob) {
		return Reincarnation.mobSpeedMultiplier();
	}

	@Override
	public float monsterDropMultiplier(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.monsterDropMultiplier();
	}

	@Override
	public boolean suppressItemDrops(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.goldenNoDrops();
	}
}
