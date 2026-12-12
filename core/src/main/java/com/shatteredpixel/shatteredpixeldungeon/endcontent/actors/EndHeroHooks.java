/*
 * Shattered Pixel Dungeon: End — hero extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;

/** Bridges optional challenge progression rules into the core hero API. */
public final class EndHeroHooks implements Hero.ExtensionHooks {

	@Override
	public void onWinningAttack() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx.onWinningAttack();
	}
	@Override public void updateWinningMusic(Hero hero) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx.updateWinningMusic(hero);
	}
	@Override public void flushPendingMusicLog() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx.flushPendingMusicLog();
	}
	@Override public boolean rollError404() { return ChallengeEffects.rollError404(); }
	@Override public void onWinningDeath() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx.onWinningDeath();
	}
	@Override public boolean handleBlackSoulDeath(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.BlackSoul.handleDeath(hero);
	}
	@Override public boolean blackSoulEnabled() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.BlackSoul.enabled();
	}
	@Override public float experienceMultiplier() { return ChallengeEffects.expMultiplier(); }
	@Override public void tickVoidArmor(Hero hero) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons.VoidArmor.tickRegen(hero, 1f);
	}
	@Override public void grantTimeGodBubble(Hero hero) { ChallengeEffects.grantTimeGodBubble(hero); }
	@Override public boolean rollDeityPray() { return ChallengeEffects.rollDeityPray(); }
	@Override public boolean prayCostsTurn() { return ChallengeEffects.prayCostsTurn(); }
	@Override public boolean onHeroTurnAudio(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx.onHeroTurn(hero);
	}
	@Override public void onHeroTurnEnvironment(Hero hero) { ChallengeEffects.onHeroTurnEnvironment(hero); }
	@Override public int rollHolyLightHeal(Hero hero) { return ChallengeEffects.rollHolyLightHeal(hero); }
	@Override public int rollSheepSpawn(Hero hero) { return ChallengeEffects.rollSheepSpawn(hero); }
	@Override public int sheepRadius() { return ChallengeEffects.sheepRadius(); }
	@Override public int findSheepSpawnSpot(int position) {
		return ChallengeEffects.findSheepSpot(position, ChallengeEffects.sheepRadius());
	}
	@Override public void onWinningHurt() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx.onWinningHurt();
	}
	@Override public float ringAffixDefenseMultiplier(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.defenseMultiplier(hero);
	}
	@Override public int reduceJujutsuDamage(int damage) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu.reduceDamage(damage);
	}
	@Override public void jujutsuKnockback(Hero hero, Char attacker) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu.knockback(hero, attacker);
	}
	@Override public boolean isUndyingNoInterrupt(Hero hero) {
		return hero.buff(com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.DogMilkBuff.class) != null
				|| hero.buff(com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.SoulRequiem.SoulRequiemBuff.class) != null;
	}
	@Override public boolean consumeRabbitRingFreeAttack(Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.RabbitRing.consumeFreeAttack(hero);
	}
	@Override public void debugHeroCombat(String message) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.log(
				com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.COMBAT, message);
	}
	@Override public void ensureJujutsuReverseTechnique(Hero hero) {
		if (com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu.gojoActive()
				&& hero.buff(com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu
						.Jujutsu.ReverseTechnique.class) == null) {
			Buff.affect(hero, com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu
					.Jujutsu.ReverseTechnique.class);
		}
	}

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
