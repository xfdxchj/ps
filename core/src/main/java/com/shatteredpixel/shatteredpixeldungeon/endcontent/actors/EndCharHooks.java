/*
 * Shattered Pixel Dungeon: End — character extension adapter.
 *
 * Keeps optional character presentation rules outside the core Char class.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Bridges core character presentation hooks to optional End gameplay systems. */
public final class EndCharHooks implements Char.ExtensionHooks {

	@Override
	public int absorbVoidArmor(Char target, int damage) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons.VoidArmor.absorb(target, damage);
	}

	@Override
	public boolean survivesFatalBlow(Char target, int damage) {
		return ChallengeEffects.survivingFatalBlow(target, damage);
	}

	@Override
	public boolean surviveSoulRequiem(Char target, int damage) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.SoulRequiem.surviveFatal(target, damage);
	}

	@Override
	public boolean triggerVoidArmorSecondLife(Char target, int damage) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons.VoidArmor.secondLife(target, damage);
	}

	@Override
	public boolean surviveWildDogMilk(Char target, int damage) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.surviveFatal(target, damage);
	}

	@Override
	public boolean payToSurvive(Char target, int damage) {
		return ChallengeEffects.payToSurvive(target, damage);
	}

	@Override
	public boolean mobCanSurviveFatal() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.mobCanSurviveFatal();
	}

	@Override
	public boolean shouldMobSurviveDeath(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob) {
		return ChallengeEffects.shouldSurviveDeath(mob);
	}

	@Override
	public float undyingParalysisDuration() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeBalance.UNDYING_PARALYSIS;
	}

	@Override
	public int revengeFuryTakenDamage(Char target, int damage) {
		return ChallengeEffects.revengeFuryTakenDamage(target, damage);
	}

	@Override
	public void tryBrokenPowerSummon(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob) {
		ChallengeEffects.tryBrokenPowerSummon(mob);
	}

	@Override
	public void onHeroDamagedBurn(Char target) {
		ChallengeEffects.onHeroDamagedBurn(target);
	}

	@Override
	public void debugCombat(String message) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.log(
				com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.COMBAT, message);
	}

	@Override
	public int applyPreInterceptDamageModifiers(Char target, int damage) {
		if (ChallengeEffects.kingDamageReduction(target)) {
			damage = Math.max(1, Math.round(damage
					* (1f - com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
							.ChallengeBalance.KING_DAMAGE_REDUCTION)));
		}
		if (target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) {
			float reduction = com.shatteredpixel.shatteredpixeldungeon.endcontent
					.Reincarnation.mobDamageReduction();
			if (reduction > 0f) damage = Math.max(1, Math.round(damage * (1f - reduction)));
		}
		return Math.round(damage * ChallengeEffects.whyDamageTakenMult(target));
	}

	@Override
	public int applyPostChampionDamageModifier(Char target, int damage) {
		return ChallengeEffects.damageTaken(target, damage);
	}

	@Override
	public int finalDamageIntercept(Char target, int damage) {
		return ChallengeEffects.finalIntercept(target, damage);
	}

	@Override
	public boolean isImmuneDamageResult(int damage) {
		return damage == ChallengeEffects.IMMUNE;
	}

	@Override
	public boolean rollRangedDamageImmunity(Char target, Object source) {
		return ChallengeEffects.rollRangedImmunity(target, source);
	}

	@Override
	public String rangedDamageImmunityMessage() {
		return Messages.get(ChallengeEffects.class, "no_lower_limit_immune");
	}

	@Override
	public int magicDamageTaken(int damage) {
		return ChallengeEffects.magicDamageTaken(damage);
	}

	@Override
	public boolean isHeadshot(Char attacker, Char defender) {
		return ChallengeEffects.isHeadshot(attacker, defender);
	}

	@Override
	public float affixCritChance(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix.critChance(hero);
	}

	@Override
	public float applyAdaptiveResistance(Char target, Object source, float damage) {
		if (!ChallengeEffects.mahoragaEnabled()
				|| !com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
						.AdaptiveResistance.isAdaptiveTarget(target)) {
			return damage;
		}
		int attackType = com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.AdaptiveResistance.classify(source);
		if (attackType < 0) return damage;

		// Yog fists contribute to Yog-Dzewa's shared adaptation record.
		Char adaptOwner = target;
		if (target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist
				&& com.shatteredpixel.shatteredpixeldungeon.Dungeon.level != null) {
			for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob
					: com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.mobs) {
				if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa
						&& mob.isAlive()) {
					adaptOwner = mob;
					break;
				}
			}
		}
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.AdaptiveResistance resistance =
				adaptOwner.buff(com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
						.AdaptiveResistance.class);
		if (resistance == null) {
			resistance = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(
					adaptOwner,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
							.AdaptiveResistance.class);
		}
		return resistance.apply(attackType, damage);
	}

	@Override
	public String nameOverride(Char character) {
		return ChallengeEffects.cuteRatName(character) != null
				? Messages.get(Rat.class, "name")
				: null;
	}
	@Override
	public void onAttackHit(Char attacker, Char defender) {
		ChallengeEffects.onAttackHitBleed(defender);
		if (attacker instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero
				&& defender instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) {
			ChallengeEffects.breakPeace();
		}
		ChallengeEffects.rollChaosBuff(defender);
		ChallengeEffects.onHeroAttackCharm(attacker, defender);
		ChallengeEffects.onMobStealGold(attacker, defender);
		ChallengeEffects.onMobAttackHit(attacker);
		ChallengeEffects.onHeroAttack(attacker, defender);
		if (attacker instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) {
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero =
					(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) attacker;
			if (com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.RabbitRing.shouldRefundTurn(hero)) {
				com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.RabbitRing.markFreeAttack(hero);
			}
		}
	}

	@Override
	public int adjustFinalAttackDamage(Char attacker, int damage) {
		return ChallengeEffects.revengeFuryAttackDamage(attacker, damage);
	}

	@Override
	public float challengeSpeedMultiplier(Char character) {
		return ChallengeEffects.speedModifier(character);
	}

	@Override
	public float childLaborSpeedMultiplier(Char character) {
		return ChallengeEffects.childLaborSpeedMultiplier();
	}

	@Override
	public boolean tryAscensionRevive(Char character) {
		return ChallengeEffects.tryAscensionRevive(character);
	}

	@Override
	public void onCharacterKilled(Char character, Object source, int overkillDamage) {
		ChallengeEffects.revengeSpread(character, overkillDamage, source);
		com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu.onKill(character, source);
	}

	@Override
	public void onCharacterDeath(Char character) {
		ChallengeEffects.onMobDeath(character);
	}

	@Override
	public int modifyArmorReduction(Char attacker, Char defender, int armor) {
		int result = ChallengeEffects.crumblingArmor(defender, armor);
		if (defender instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) {
			float multiplier = com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.mobArmorMultiplier();
			if (multiplier != 1f) result = Math.round(result * multiplier);
		}
		return result;
	}

	@Override
	public boolean ignoresArmor(Char attacker) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons.HeavenFallBow.isIgnoringArmor();
	}

	@Override
	public float modifyBaseAttackDamage(Char attacker, float damage) {
		float result = ChallengeEffects.crumblingDamage(attacker, damage);
		if (attacker instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) {
			if (com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu.kaisenActive()) {
				result *= 2f;
			}
			result *= com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.mobStatRatio(
					com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth,
					(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) attacker);
		}
		return result;
	}

	@Override
	public float adjustAccuracyStat(Char attacker, float accuracy) {
		float result = ChallengeEffects.crumblingAccuracy(attacker, accuracy);
		if (com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.isActive(attacker)) {
			result *= com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.STAT_MULT;
		}
		return result * ChallengeEffects.kingStatMultiplier(attacker)
				* ChallengeEffects.extremeAccuracyMultiplier(attacker);
	}

	@Override
	public float adjustEvasionStat(Char defender, float evasion) {
		float result = ChallengeEffects.crumblingEvasion(defender, evasion);
		if (com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.isActive(defender)) {
			result *= com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.STAT_MULT;
		}
		return result * ChallengeEffects.kingStatMultiplier(defender);
	}

	@Override
	public float eliteStatMultiplier() { return ChallengeEffects.eliteStatMultiplier(); }

	@Override
	public float applyAttackDamageModifiers(Char attacker, Char defender, float damage) {
		damage *= ChallengeEffects.holyPowerDamageMultiplier(defender);
		damage *= com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.GoldenMead.madnessAttackMultiplier(attacker);
		if (com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.isActive(attacker)) {
			damage *= com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.WildDogMilk.STAT_MULT;
		}
		damage *= com.shatteredpixel.shatteredpixeldungeon.endcontent.items.ReincarnationRing.damageMultiplier(attacker);
		damage = ChallengeEffects.applyMomentumDamage(attacker, defender, damage);
		float bonus = ChallengeEffects.additiveBonus(attacker);
		if (bonus != 0f) damage *= 1f + bonus;
		float lowHp = ChallengeEffects.lowHpMultiplier(attacker);
		if (lowHp != 1f) damage *= lowHp;
		if (ChallengeEffects.isPeaceBroken(attacker)) {
			damage *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PeaceBrokenMark.DMG_MULT;
		}
		damage *= ChallengeEffects.extremeAttackMultiplier(attacker);
		if (!(attacker instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero)
				&& attacker instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) {
			float wave = ChallengeEffects.mobStatMultiplier(
					(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) attacker);
			if (wave != 1f) damage *= wave;
		}
		return damage;
	}

}
