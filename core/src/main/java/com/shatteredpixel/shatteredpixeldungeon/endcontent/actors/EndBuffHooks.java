/*
 * Shattered Pixel Dungeon: End — buff extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeBalance;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;

/** Bridges potion-origin buff duration rules into the core buff API. */
public final class EndBuffHooks implements Buff.ExtensionHooks {

	@Override
	public boolean consumePotionDurationFlag() {
		return ChallengeEffects.consumePotionDurationFlag();
	}

	@Override
	public float potionDurationMultiplier() {
		return ChallengeBalance.POTION_DURATION_MULT;
	}
}
