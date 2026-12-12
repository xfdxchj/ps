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
	@Override public void restoreChallengeAreaSelection(boolean hasSavedAreaMask) {
		if (hasSavedAreaMask) {
			ChallengeArea.applySelection(Statistics.challengeMask);
		} else {
			// Older saves stored Hollow_Holiday separately and had no area mask.
			// Preserve that legacy flag while clearing process-local Ark branch flags.
			Dungeon.extrastage_Sea = false;
			Dungeon.extrastage_Gavial = false;
		}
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
	@Override public void storeReincarnation(com.watabou.utils.Bundle bundle) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.storeInBundle(bundle);
	}
	@Override public void restoreReincarnation(com.watabou.utils.Bundle bundle) {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.restoreFromBundle(bundle);
	}

	@Override public boolean reincarnationEnabled() {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.enabled();
	}
	@Override public boolean reincarnationShouldEnd(int depth) {
		return com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.shouldEnd(depth);
	}
	@Override public void ensureChernobylKeeper() {
		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChernobylKeeper.ensureRunning();
	}
	@Override public boolean isAliceRealmDepth(int depth) {
		return depth == com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.AliceRealm.DEPTH;
	}
	@Override public com.shatteredpixel.shatteredpixeldungeon.levels.Level createAliceRealm() {
		return new com.shatteredpixel.shatteredpixeldungeon.endcontent.grimm.AliceRealm();
	}
	@Override public int[] challengeAreaAtDepth(int depth) {
		return ChallengeArea.areaAtDepth(depth);
	}
	@Override public com.shatteredpixel.shatteredpixeldungeon.levels.Level createChallengeAreaLevel(int areaId, int floorInArea, int depth) {
		return ChallengeArea.createAreaLevel(areaId, floorInArea, depth);
	}

	@Override public int prepareReincarnatedLevel(int depth) {
		int mapped = com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.mappedDepth(depth);
		int cycle = com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.cycleOf(depth);
		if (cycle > com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.cycles()) {
			com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.setCycles(cycle);
			com.shatteredpixel.shatteredpixeldungeon.endcontent.ReincarnationCurse curse =
					com.shatteredpixel.shatteredpixeldungeon.endcontent.ReincarnationCurse.forCycle(cycle - 1);
			if (curse != null) {
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.newLine();
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("【轮回 " + cycle + "·" + curse.title + "】" + curse.flavor);
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("  " + curse.effect);
			}
		}
		com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.log(
				com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.LEVEL,
				"轮回层：显示=" + depth + "  映射=" + mapped
						+ "  轮回=" + com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.cycles()
						+ "  " + com.shatteredpixel.shatteredpixeldungeon.endcontent.Reincarnation.summary());
		return mapped;
	}

	@Override public void grantConvenienceChallenge(Hero hero) {
		if (hero == null) return;
			// Convenience challenge: provide a broad test inventory for rapid content validation.
			//同时把它们登记为“本局已见/图鉴已记录”(日志直接可见)。不影响未勾选的普通对局。
				Dungeon.gold += 300; //测试资金
	
	
				//END 便利：先给几只储物(子包)容器——它们能收纳对应物、相当于把背包“扩大”，
				//后面那堆法杖/卷轴/药水/种子自然不会散到找不见。
				for (com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag b : new com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag[]{
						new com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster(),   //装法杖
						new com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder(),    //装卷轴/符石
						new com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier(), //装药水/合剂
						new com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch()}){   //装种子/植物
					b.collect();
				}
	
				for (Class<?> e : new Class<?>[]{com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfMagicMissile.class, com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfFireblast.class, com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfLightning.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfBlastWave.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfCorrosion.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfCorruption.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfDisintegration.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfFrost.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfLivingEarth.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfPrismaticLight.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfRegrowth.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfTransfusion.class,com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfWarding.class}){
					try {
						Item w = (Item)(e.getDeclaredConstructor().newInstance());
						w.identify();
						w.collect();
					} catch (Exception ex){ /*忽略单件失败*/ }
				}
	
				//END 便利：同堆(而非几十个散件)，屏幕少图标、不易埋在别物后
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade su = new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade(); su.quantity(15); su.identify(); su.collect();
				com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation stz = new com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation(); stz.quantity(6); stz.identify(); stz.collect();
	
				//END 便利：为灵能弓改造准备料——灵能核心现由「强化符石 + 驱邪卷轴」合成(见 SpiritBowCoreRecipe)，
				//故额外给若干驱邪卷轴(强化符石上面已给 6)，并保留液金/核心备用。
				com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal lm = new com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal(); lm.quantity(150); lm.identify(); lm.collect();
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse rc = new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse(); rc.quantity(6); rc.identify(); rc.collect();
				com.shatteredpixel.shatteredpixeldungeon.endcontent.items.SpiritBowCore coreSt = new com.shatteredpixel.shatteredpixeldungeon.endcontent.items.SpiritBowCore(); coreSt.quantity(3); coreSt.identify(); coreSt.collect();
	
				//END 便利：进阶弓三选一配齐“特殊料” 雷鸣魔药 / 唤魔晶柱（随上面升级卷轴即可锻三把），并配一把原版灵能弓当合成基底
				com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew sbS = new com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew(); sbS.quantity(3); sbS.identify(); sbS.collect();
				com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental seS = new com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental(); seS.quantity(3); seS.identify(); seS.collect();
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow bow0 = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow(); bow0.identify(); bow0.collect(); //作铁匠炉基底
	
				//END 便利：三把进化/进阶弓各送一把(identified)，方便直接试用
				com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EndSpiritBowMight   mBow = new com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EndSpiritBowMight();   mBow.identify(); mBow.collect();
				com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EndSpiritBowStorm   sBow = new com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EndSpiritBowStorm();   sBow.identify(); sBow.collect();
				com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EndSpiritBowSummon  uBow = new com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EndSpiritBowSummon();  uBow.identify(); uBow.collect();
	
				//END 便利：破印进阶(随破印贴护甲获得)与刺杀匕首玩法的基础件与素材
				com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard shardN = new com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard();
				shardN.quantity(6); shardN.identify(); shardN.collect();
				try {
					com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons.AssassinDagger dag = new com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons.AssassinDagger();
					dag.identify(); dag.collect();
				} catch (Exception ignore){ /*单件失败忽略*/ }
				try {
					com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit tk = new com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit();
					tk.identify(); tk.collect();      //原版炼金工具箱,便于炼金
				} catch (Exception ignore){ /*单件失败忽略*/ }
				//END 便利：给原料级 破印(炼金基底)与破印进阶三成品各一,便于直接试贴护甲
				try {
					com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal bs = new com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal();
					bs.identify(); bs.collect();
				} catch (Exception ignore){ /*单件失败忽略*/ }
				for (Class<?> c : new Class<?>[]{
						com.shatteredpixel.shatteredpixeldungeon.endcontent.armor.BladeShieldSeal.class,
						com.shatteredpixel.shatteredpixeldungeon.endcontent.armor.BloodRageSeal.class,
						com.shatteredpixel.shatteredpixeldungeon.endcontent.armor.FlyWeaponSeal.class}){
					try {
						com.shatteredpixel.shatteredpixeldungeon.items.Item it =
								(com.shatteredpixel.shatteredpixeldungeon.items.Item)c.getDeclaredConstructor().newInstance();
						it.identify(); it.collect();
					} catch (Exception ignore){ /*单件失败忽略*/ }
				}
	
				//END 便利：跳关测试道具 + 板甲 + 传说武器
				//★ 注意：背包容量仅 20 格，而本便利块会发放 22+ 组物品 → 后面发的会挤出行外看不见。
				//   因此传送符必须**插到 items 列表最前面**（第 0 位），保证一定可见。
				//深渊传送符：多次使用可逐站前进（25F→26F→31F→32F→33F→38F）。
				try {
					com.shatteredpixel.shatteredpixeldungeon.endcontent.items.EndFloorSkip skip =
							new com.shatteredpixel.shatteredpixeldungeon.endcontent.items.EndFloorSkip();
					skip.identify();
					//直接插到最前，绕过容量检查（测试道具，必须拿到）
					hero.belongings.backpack.items.add(0, skip);
					com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(
							"[便利] 已发放：深渊传送符（背包第 1 格，使用可逐站跳层）");
				} catch (Exception e){
					com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("[便利] 传送符异常: " + e);
				}
	
				//END(便利): 完整手记 —— 直接给，省去收集 9 张残页的过程。
				//（正式流程是：9 张残页 --3合1--> 3 章节 --3合1--> 完整手记）
				try {
					com.shatteredpixel.shatteredpixeldungeon.items.notes.CompleteNote note =
							new com.shatteredpixel.shatteredpixeldungeon.items.notes.CompleteNote();
					note.identify();
					hero.belongings.backpack.items.add(0, note);
					com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(
							"[便利] 已发放：完整手记（可直接阅读六人的往事）");
				} catch (Exception e){
					com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("[便利] 完整手记异常: " + e);
				}
	
				//END(用户要求): 枪械已全部删除，不再发放。
				//END(便利): 9 张笔记残页各一份（用于测试 3 合 1）
				try {
					for (int i = 1; i <= 9; i++) {
						com.shatteredpixel.shatteredpixeldungeon.items.notes.NoteFragment frag =
								new com.shatteredpixel.shatteredpixeldungeon.items.notes.NoteFragment(i);
						frag.identify();
						if (!frag.collect()) {
							hero.belongings.backpack.items.add( frag );
						}
					}
					com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(
							"[便利] 已发放：笔记残页 ×9（可合成 3 章节）");
				} catch (Exception e){
					com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("[便利] 残页异常: " + e);
				}
	
				//板甲(原版 PlateArmor)，已鉴定
				try {
					com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor plate =
							new com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor();
					plate.identify(); plate.collect();
				} catch (Exception ignore){ /*单件失败忽略*/ }
	
				//传说武器一把(随机从 9 把里取，已鉴定)。若想固定某把，把下行的类替换即可。
				try {
					Class<?>[] legend = new Class<?>[]{
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.DiedCrossBow.class,
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.ForestBow.class,
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.GoldLongGun.class,
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.KingAxe.class,
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.MoonDao.class,
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.RiceSword.class,
							com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.SaiPlus.class};
					Class<?> pick = legend[com.watabou.utils.Random.Int(legend.length)];
					com.shatteredpixel.shatteredpixeldungeon.items.Item lw =
							(com.shatteredpixel.shatteredpixeldungeon.items.Item)pick.getDeclaredConstructor().newInstance();
					lw.identify(); lw.collect();
				} catch (Exception ignore){ /*单件失败忽略*/ }
	
				//END 便利：把终焉新造物标记“已见”(Catalog) + 记入本局 discovered(日志)
			markEndContentSeen();
	}

	private static void markEndContentSeen() {
			//END: 全解锁——遍历所有 Generator 类别,每个类的实体都标记已见过(方便日志/图鉴直接看全)
			for (com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category c : com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.values()){
				if (c.classes == null) continue;
				for (Class<?> k : c.classes){
					if (k != null) com.shatteredpixel.shatteredpixeldungeon.journal.Catalog.setSeen(k);
				}
			}
			for (Class<?> clz : new Class<?>[]{
					//进化法杖(13)
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfMagicMissile.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfFireblast.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfLightning.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfBlastWave.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfCorrosion.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfCorruption.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfDisintegration.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfFrost.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfLivingEarth.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfPrismaticLight.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfRegrowth.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfTransfusion.class,
					com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved.EvolvedWandOfWarding.class
			}){
				com.shatteredpixel.shatteredpixeldungeon.journal.Catalog.setSeen(clz);
			}
	}

}
