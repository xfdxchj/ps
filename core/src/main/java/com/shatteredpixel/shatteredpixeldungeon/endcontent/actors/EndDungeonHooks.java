/*
 * Shattered Pixel Dungeon: End — dungeon lifecycle adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeArea;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeSfx;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;

/** Bridges End run initialization and per-run state resets into Dungeon.init(). */
public final class EndDungeonHooks implements Dungeon.ExtensionHooks {

	@Override public void resetAndApplyJingmiAssets() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.JingmiAssets.reset();
		com.shatteredpixel.shatteredpixeldungeon.endcontent.JingmiAssets.apply();
	}
	@Override public void reloadJingmiSoundsIfEnabled() {
		if (!ChallengeEffects.jingmiEnabled()) return;
		// Sounds may already have been preloaded before the challenge mask is read.
		// Unload before loading so the replacement assets actually take effect.
		for (String sound : com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.all) {
			com.watabou.noosa.audio.Sample.INSTANCE.unload(sound);
			com.watabou.noosa.audio.Sample.INSTANCE.load(sound);
		}
	}
	@Override public void initializeChallengeAudio() { ChallengeSfx.init(); }
	@Override public void resetJujutsuRun() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu.resetRun();
	}
	@Override public void applyChallengeAreaSelection() {
		ChallengeArea.applySelection(ChallengeArea.areasFromChallengeMask(
				Statistics.challengeMask != 0 ? Statistics.challengeMask
						: (Dungeon.challengeMask != null ? Dungeon.challengeMask.areaBits() : 0),
				SPDSettings.challengeAreas()));
	}
	@Override public void resetReincarnation() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.reset();
	}
	@Override public void resetTimelyRain() { ChallengeEffects.resetTimelyRain(); }
	@Override public boolean deityBlessing(Hero hero) { return ChallengeEffects.deityBlessing(hero); }
	@Override public float deityDefenseMultiplier() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeBalance.DEITY_DEF_MULT;
	}
	@Override public void applyExtremeState(Hero hero) { ChallengeEffects.applyExtremeState(hero); }
	@Override public java.util.ArrayList<Item> startingGear() { return ChallengeEffects.startingGear(); }

	@Override public int resourceSegment(int depth) { return ChallengeEffects.resourceSegment(depth); }
	@Override public int resourceFloorInSegment(int depth) { return ChallengeEffects.resourceFloorInSegment(depth); }
	@Override public boolean gamblerNoUpgradeScrolls() { return ChallengeEffects.gamblerNoUpgradeScrolls(); }
	@Override public boolean isRegionStart(int depth) { return ChallengeEffects.isRegionStart(depth); }
	@Override public float goldOnNewRegionMultiplier() { return ChallengeEffects.goldOnNewRegionMultiplier(); }
	@Override public int enchantScrollsOnNewRegion() { return ChallengeEffects.enchantScrollsOnNewRegion(); }
	@Override public int chernobylPurifyPerFloor() { return ChallengeEffects.chernobylPurifyPerFloor(); }
	@Override public String destituteLostMessage(int lost) {
		return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
				ChallengeEffects.class, "destitute_lost", lost);
	}
	@Override public String enchantRegionGainMessage(int count) {
		return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
				ChallengeEffects.class, "enchant_region_gain", count);
	}

	@Override public void collapseChallengeWalls(com.shatteredpixel.shatteredpixeldungeon.levels.Level level) { ChallengeEffects.collapseWalls(level); }
	@Override public int bonusBombsPerLevel() { return ChallengeEffects.bonusBombsPerLevel(); }
	@Override public void resetPeacefulChallenge() { ChallengeEffects.resetPeaceful(); }
	@Override public void resetDeityPrayerChallenge() { ChallengeEffects.resetDeityPrays(); }
	@Override public void rollAuctionChallengeBid() { ChallengeEffects.rollAuctionBidUp(); }
	@Override public int bossGuardCount() { return ChallengeEffects.bossGuardCount(); }
	@Override public void spawnBossGuards(com.shatteredpixel.shatteredpixeldungeon.levels.Level level, int count) {
		ChallengeEffects.spawnBossGuards(level, count);
	}

	@Override public int fullDungeonMappedDepth(int depth) { return ChallengeEffects.fullDungeonMappedDepth(depth); }
	@Override public int crumblingCrossDepth(int depth) { return ChallengeEffects.crumblingCrossDepth(depth); }

	@Override public boolean bossLevel(int depth) {
		if (depth >= 26) {
			int[] info = ChallengeArea.areaAtDepth(depth);
			if (info != null && (info[1] == 4 || info[1] == 9)) return true;
		}
		if (depth > ChallengeEffects.maxMainDepth()
				&& com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.enabled()) {
			int mappedBoss = com.shatteredpixel.shatteredpixeldungeon.endcontent
					.Reincarnation.mappedDepth(depth);
			if (mappedBoss > 0) {
				return mappedBoss % ChallengeEffects.bossInterval() == 0;
			}
		}
		return depth > 0 && depth <= ChallengeEffects.maxMainDepth()
				&& depth % ChallengeEffects.bossInterval() == 0;
	}
}
