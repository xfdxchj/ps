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

	@Override
	public boolean allMobsDemonic(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.demonsEnabled();
	}

	@Override
	public boolean rollFlyingThiefInvisible(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.rollFlyingThiefInvisible(mob);
	}

	@Override
	public int configuredHitPoints(Mob mob, int currentHitPoints) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.crumblingHP(mob, currentHitPoints);
	}

	@Override
	public float childLaborHitPointMultiplier(Mob mob) {
		if (!com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.rollChildLabor()) return 0f;
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.childLaborHpMultiplier();
	}

	@Override
	public float reincarnationHitPointMultiplier(Mob mob) {
		return Reincarnation.mobMaxHpMultiplier();
	}

	@Override
	public int applyMobStatRatio(Mob mob, int currentHitPoints, int depth) {
		return Reincarnation.applyStatRatio(currentHitPoints, depth, mob);
	}

	@Override
	public boolean doubleHitPointsForJujutsu(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu
				.kaisenActive();
	}

	@Override
	public void onMobAdded(Mob mob) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.spawnChampionMinions(mob);
	}

	@Override
	public boolean rollAgingSleep(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.rollAgingSleep(mob);
	}

	@Override
	public boolean canHowl(Mob mob) { return Reincarnation.mobCanHowl(); }

	@Override
	public void spreadStack(Mob mob) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.spreadStack(mob);
	}

	@Override
	public boolean monstersPassive() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.monstersPassive();
	}

	@Override
	public boolean cuteRatsEnabled(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.cuteRatsEnabled(mob);
	}

	@Override
	public boolean isGiant(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.isGiant(mob);
	}

	@Override
	public boolean canThrowRock(Mob mob, com.shatteredpixel.shatteredpixeldungeon.actors.Char enemy) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.canThrowRock(mob, enemy); }
	@Override
	public boolean throwRockAt(Mob mob, com.shatteredpixel.shatteredpixeldungeon.actors.Char enemy) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeRockFall.throwRockAt(mob, enemy); }
	@Override
	public boolean rollMagicMob(Mob mob) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.rollMagicMob(mob); }
	@Override
	public com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand rollMobMagic(Mob mob) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.rollMobMagic(); }
	@Override
	public int mappedDepth(int depth) { return Reincarnation.mappedDepth(depth); }
	@Override
	public boolean canErode(Mob mob) { return Reincarnation.mobCanErode(); }
	@Override
	public boolean immovableBlocks(Mob mob) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.immovableBlocks(mob); }
	@Override
	public String immovableBlockMessage() { return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.class, "immovable_block"); }
	@Override
	public void trySplit(Mob mob, int damage) { com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.FlySplit.trySplit(mob, damage); }
	@Override
	public void markBerserk(Mob mob) { com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.markBerserk(mob); }
	@Override
	public boolean canDetonate(Mob mob) { return Reincarnation.mobCanDetonate(); }

	@Override
	public boolean absurdSpriteDebugEnabled() { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.ABSURD_SPRITE_DEBUG; }
	@Override
	public boolean onAbsurdWorld(Mob mob) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.onAbsurdWorld(mob); }
	@Override
	public boolean rollAbsurdSprite(Mob mob) { return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.rollAbsurdSprite(); }
	@Override
	public void debugLog(String message) { com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.log(com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.MOB, message); }

	@Override
	public int effectiveExperienceMaxLevel(Mob mob, int maxLevel) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.heroLevelCap() > com.shatteredpixel.shatteredpixeldungeon
						.actors.hero.Hero.MAX_LEVEL ? Integer.MAX_VALUE : maxLevel;
	}

	@Override
	public int overrideExperience(Mob mob, int experience) {
		int challengeExperience = com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.crumblingExp(mob);
		return challengeExperience > 0 ? challengeExperience : experience;
	}

	@Override
	public int bountyGold(Mob mob) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.bountyGoldFor(mob);
	}

	@Override
	public void onEnemyDeathBeforeLoot(Mob mob, Object cause) {
		// Keep the original Mob.die() order: stolen-gold return, weapon-kill
		// progression, Grimm souls, necromancer spawn, then vengeful-soul record.
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.onThiefKilled(mob);
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.onMobKilledForAwakening(mob, cause);
		com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm
				.BlackSoul.onMobKilled(mob);
		if (com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.rollNecromancer(mob)) {
			com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
					.ChallengeEffects.spawnWraithAt(mob.pos);
		}
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
				.ChallengeEffects.rollVengefulSoul(mob);
	}
}
