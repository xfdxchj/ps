/*
 * Shattered Pixel Dungeon: End — hero extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;

/** Bridges optional challenge progression rules into the core hero API. */
public final class EndHeroHooks implements Hero.ExtensionHooks {

	@Override
	public int mappedDepth(int depth) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.mappedDepth(depth);
	}

	@Override
	public float ringAffixHtMultiplier(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.htMultiplier(hero);
	}

	@Override
	public float challengeHtMultiplier() {
		return ChallengeEffects.heroHtMultiplier();
	}

	@Override
	public int challengeHtFloor() {
		return ChallengeEffects.heroHtFloor();
	}

	@Override
	public float ringAffixAccuracyMultiplier(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.accuracyMultiplier(hero);
	}

	@Override
	public float whyAccuracyMultiplier() {
		return ChallengeEffects.whyAccuracyMult();
	}

	@Override
	public float ringAffixEvasionMultiplier(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.evasionMultiplier(hero);
	}

	@Override
	public float whyEvasionMultiplier() {
		return ChallengeEffects.whyEvasionMult();
	}

	@Override
	public float meleeDamageMultiplier(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.meleeDamageMultiplier(hero);
	}

	@Override
	public float missileDamageMultiplier(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.missileDamageMultiplier(hero);
	}

	@Override
	public float whyDamageDealtMultiplier(Hero hero) {
		return ChallengeEffects.whyDamageDealtMult(hero);
	}

	@Override
	public int grimmPhysicalBonus(Hero hero, int damage) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.BlackSoul.grimmPhysicalBonus(hero, damage);
	}

	@Override
	public int[] adjustHeroDamageRange(Hero hero, int min, int max) {
		int[] adjusted = ChallengeEffects.ancientUpgradeRange(hero, min, max);
		min = adjusted[0];
		max = adjusted[1];
		if (ChallengeEffects.deityBlessing(hero)) {
			min = Math.round(min * com.shatteredpixel.shatteredpixeldungeon.endcontent
					.challenge.ChallengeBalance.DEITY_ATK_MULT);
			max = Math.round(max * com.shatteredpixel.shatteredpixeldungeon.endcontent
					.challenge.ChallengeBalance.DEITY_ATK_MULT);
		}
		return new int[]{min, max};
	}

	@Override
	public boolean talentsDisabled() {
		return ChallengeEffects.talentsDisabled();
	}

	@Override
	public int bonusTalentPoints(int tier) {
		return ChallengeEffects.bonusTalentPoints(tier);
	}
}
