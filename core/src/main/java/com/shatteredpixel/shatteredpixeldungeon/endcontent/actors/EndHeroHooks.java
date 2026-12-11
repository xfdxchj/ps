/*
 * Shattered Pixel Dungeon: End — hero extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;

/** Bridges optional challenge progression rules into the core hero API. */
public final class EndHeroHooks implements Hero.ExtensionHooks {

	@Override
	public boolean talentsDisabled() {
		return ChallengeEffects.talentsDisabled();
	}

	@Override
	public int bonusTalentPoints(int tier) {
		return ChallengeEffects.bonusTalentPoints(tier);
	}
}
