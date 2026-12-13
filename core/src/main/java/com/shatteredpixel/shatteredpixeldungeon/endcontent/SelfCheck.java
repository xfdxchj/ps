/*
 * 破碎的地牢 (End fork) — 启动自检。
 *
 * 目的：把"只有玩到才会发现"的低级错误，在开发期就写进日志（pd_log.txt）。
 * 当前检查：
 *   1. 挑战 ID 是否重复
 *   2. 挑战关系（互斥/联动/限制/前置）是否指向不存在的 ID
 *   3. 挑战总数与分组数（基线，方便对比改动前后）
 *
 * 纯只读，不改任何游戏状态；出错也只写日志，不影响启动。
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent;

import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeDef;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeRegistry;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeRelation;

import java.util.HashSet;

public final class SelfCheck {

	private SelfCheck() {}

	public static void run(){
		int problems = 0;
		try {
			problems += checkChallenges();
		} catch (Throwable t){
			log("[自检] 挑战自检异常: " + t);
			problems++;
		}

		try {
			problems += checkRelationConsistency();
		} catch (Throwable t){
			log("[自检] 关系一致性自检异常: " + t);
			problems++;
		}

		try {
			problems += checkChallengeTexts();
		} catch (Throwable t){
			log("[自检] 挑战文案自检异常: " + t);
			problems++;
		}

		try {
			problems += checkRecipes();
		} catch (Throwable t){
			log("[自检] 配方自检异常: " + t);
			problems++;
		}

		try {
			problems += checkFrames();
		} catch (Throwable t){
			log("[自检] 贴图自检异常: " + t);
			problems++;
		}

		log("[自检] 完成，发现 " + problems + " 处问题");
	}

	private static int checkChallenges(){
		int p = 0;
		int legacyMask = 0;
		HashSet<Integer> seen = new HashSet<>();

		for (ChallengeDef d : ChallengeRegistry.ALL){
			if (!seen.add(d.id)){
				report("挑战 ID 重复: " + d.id + " (" + d.name + ")");
				p++;
			}
			if (d.id < 0 || !com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
					.ChallengeMask.empty().with(d.id).has(d.id)){
				report("挑战 ID 超出掩码容量: " + d.id + " (" + d.name + ")");
				p++;
			}
			if (d.legacyBit != 0){
				if ((legacyMask & d.legacyBit) != 0){
					report("旧挑战位重复分配: " + d.id + " (" + d.name + ")");
					p++;
				}
				legacyMask |= d.legacyBit;
			}
			if (d.relations == null) continue;
			for (ChallengeRelation r : d.relations){
				if (r == null || r.targets == null) continue;
				for (int t : r.targets){
					if (ChallengeRegistry.byId(t) == null){
						report("挑战 " + d.id + "(" + d.name + ") 的 "
								+ r.type + " 指向不存在的 ID " + t);
						p++;
					}
					if (t == d.id){
						report("挑战 " + d.id + "(" + d.name + ") 的关系指向自身");
						p++;
					}
				}
			}
		}

		com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeMask mapped =
				ChallengeRegistry.fromLegacyInt(legacyMask);
		if (ChallengeRegistry.toLegacyInt(mapped) != legacyMask
				|| !mapped.equals(
						com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeMask
								.fromLegacyInt(legacyMask))
				|| mapped.toLegacyInt() != legacyMask){
			report("新旧挑战掩码互转不一致");
			p++;
		}

		log("[自检] 挑战 " + ChallengeRegistry.ALL.size()
				+ " 条 / 分组 " + ChallengeRegistry.groups().size() + " 个");
		return p;
	}

	private static void report(String msg){
		log("[自检] " + msg);
	}

	private static void log(String msg){
		try { CrashLog.record(msg); } catch (Throwable ignored) {}
		try {
			com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg
					.log(com.shatteredpixel.shatteredpixeldungeon.endcontent.Dbg.LEVEL, msg);
		} catch (Throwable ignored) {}
	}

	/** 检查 ItemSpriteSheet 里 END 新增的帧号 / 帧序列是否越界。 */
	private static int checkFrames(){
		int p = 0;
		Class<?> c = com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.class;
		for (java.lang.reflect.Field f : c.getFields()){
			String n = f.getName();
			boolean interesting = n.startsWith("GRIMM_") || n.startsWith("END_")
					|| n.startsWith("INFINITY_") || n.startsWith("HOLLOW_")
					|| n.endsWith("_FRAMES");
			if (!interesting) continue;
			try {
				if (f.getType() == int.class){
					int v = f.getInt(null);
					if (!com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.hasFrame(v)){
						report("贴图帧越界: " + n + " = " + v);
						p++;
					}
				} else if (f.getType() == int[].class){
					int[] arr = (int[]) f.get(null);
					if (arr == null) continue;
					for (int i = 0; i < arr.length; i++){
						if (!com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.hasFrame(arr[i])){
							report("贴图帧越界: " + n + "[" + i + "] = " + arr[i]);
							p++;
						}
					}
				}
			} catch (Throwable ignored) {}
		}
		return p;
	}

	/** 检查挑战 key / 名字重复，以及"既无 effect 又无 _desc 文案"。 */
	private static int checkChallengeTexts(){
		int p = 0;
		HashSet<String> keys = new HashSet<>();
		HashSet<String> names = new HashSet<>();
		boolean messagesOk = true;

		for (ChallengeDef d : ChallengeRegistry.ALL){
			if (d.key != null && !keys.add(d.key)){
				report("挑战 key 重复: " + d.key + " (id " + d.id + ")");
				p++;
			}
			if (d.name != null && !names.add(d.name)){
				report("挑战名重复: " + d.name + " (id " + d.id + ")");
				p++;
			}

			boolean hasEffect = d.effect != null && !d.effect.isEmpty();
			if (hasEffect || !messagesOk) continue;

			try {
				if (!com.shatteredpixel.shatteredpixeldungeon.messages.Messages
						.exists(null, "challenges." + d.key + "_desc")){
					report("挑战 " + d.id + "(" + d.name
							+ ") 既无 effect 也无 challenges." + d.key + "_desc 文案");
					p++;
				}
			} catch (Throwable t){
				//离线运行（无 Gdx）时 Messages 不可用，直接跳过文案检查
				messagesOk = false;
				log("[自检] 文案检查跳过：Messages 不可用（仅离线运行时会出现）");
			}
		}
		return p;
	}

	/** 检查所有 SimpleRecipe 的产出是否正常（离线环境错误直接忽略）。 */
	private static int checkRecipes(){
		int p = 0;
		java.util.List<String> msgs;
		try {
			msgs = com.shatteredpixel.shatteredpixeldungeon.items.Recipe.selfCheck();
		} catch (Throwable t){
			log("[自检] 配方检查跳过（环境不可用）: " + t);
			return 0;
		}
		for (String msg : msgs){
			if (msg == null) continue;
			//离线运行（无 Gdx）时物品类无法初始化，这类"环境错误"不算问题
			if (msg.contains("NoClassDefFoundError") || msg.contains("ExceptionInInitializerError")
					|| msg.contains("Gdx") || msg.contains("ItemSpriteSheet")){
				continue;
			}
			report(msg);
			p++;
		}
		return p;
	}

	/** 前置成环 + 互斥不对称。 */
	private static int checkRelationConsistency(){
		int p = 0;

		//---- 前置成环 ----
		for (ChallengeDef d : ChallengeRegistry.ALL){
			if (hasPrereqCycle(d, new HashSet<Integer>())){
				report("前置成环: 挑战 " + d.id + "(" + d.name + ") 沿前置关系绕回自身");
				p++;
			}
		}

		//---- 互斥与限制必须对称 ----
		for (ChallengeDef d : ChallengeRegistry.ALL){
			if (d.relations == null) continue;
			for (ChallengeRelation r : d.relations){
				if (r == null || (r.type != ChallengeRelation.Type.EXCLUSIVE
						&& r.type != ChallengeRelation.Type.RESTRICTION)) continue;
				for (int t : r.targets){
					ChallengeDef o = ChallengeRegistry.byId(t);
					if (o == null) continue;   // 不存在的 ID 已由前一项检查报出
					if (!hasRelation(o, r.type, d.id)){
						String relationName = r.type == ChallengeRelation.Type.EXCLUSIVE ? "互斥" : "限制";
						report(relationName + "关系不对称: " + d.id + "(" + d.name + ") 与 " + t
								+ "(" + o.name + ")，但反向没有声明");
						p++;
					}
				}
			}
		}
		//---- 不能同时声明为联动与互斥/限制 ----
		for (ChallengeDef d : ChallengeRegistry.ALL){
			for (ChallengeRelation r : d.relationsOf(ChallengeRelation.Type.SYNERGY)){
				for (int t : r.targets){
					ChallengeDef other = ChallengeRegistry.byId(t);
					if (other == null) continue;
					if (hasRelation(d, ChallengeRelation.Type.EXCLUSIVE, t)
							|| hasRelation(d, ChallengeRelation.Type.RESTRICTION, t)
							|| hasRelation(other, ChallengeRelation.Type.EXCLUSIVE, d.id)
							|| hasRelation(other, ChallengeRelation.Type.RESTRICTION, d.id)){
						report("挑战关系冲突: " + d.id + "(" + d.name + ") 与 "
								+ t + "(" + other.name + ") 同时声明联动和互斥/限制");
						p++;
					}
				}
			}
		}

		//---- 关键挑战组的关系契约 ----
		p += requireRelation(222, ChallengeRelation.Type.SYNERGY, 223);
		p += requireRelation(222, ChallengeRelation.Type.SYNERGY, 224);
		p += requireRelation(223, ChallengeRelation.Type.SYNERGY, 222);
		p += requireRelation(223, ChallengeRelation.Type.SYNERGY, 224);
		p += requireRelation(224, ChallengeRelation.Type.SYNERGY, 222);
		p += requireRelation(224, ChallengeRelation.Type.SYNERGY, 223);
		p += requireRelation(225, ChallengeRelation.Type.RESTRICTION, 226);
		p += requireRelation(226, ChallengeRelation.Type.RESTRICTION, 225);
		p += requireRelation(226, ChallengeRelation.Type.PREREQUISITE, 116);

		return p;
	}

	private static int requireRelation(int sourceId, ChallengeRelation.Type type, int targetId){
		ChallengeDef source = ChallengeRegistry.byId(sourceId);
		if (source == null || !hasRelation(source, type, targetId)){
			report("关键挑战关系缺失: " + sourceId + " -> " + type + " -> " + targetId);
			return 1;
		}
		return 0;
	}

	private static boolean hasRelation(ChallengeDef d, ChallengeRelation.Type type, int targetId){
		if (d.relations == null) return false;
		for (ChallengeRelation r : d.relations){
			if (r == null || r.type != type || r.targets == null) continue;
			for (int t : r.targets) if (t == targetId) return true;
		}
		return false;
	}

	private static boolean hasPrereqCycle(ChallengeDef d, HashSet<Integer> path){
		if (d == null) return false;
		if (!path.add(d.id)) return true;
		if (d.relations != null){
			for (ChallengeRelation r : d.relations){
				if (r == null || r.type != ChallengeRelation.Type.PREREQUISITE || r.targets == null) continue;
				for (int t : r.targets){
					if (hasPrereqCycle(ChallengeRegistry.byId(t), path)) return true;
				}
			}
		}
		path.remove(d.id);
		return false;
	}
}
