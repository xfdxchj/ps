/*
 * 破碎的地牢 (End fork) — 挑战组合推荐
 *
 * 组合只负责组织已有挑战，不改变挑战规则本身。
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 以完整主题组合向玩家推荐挑战。
 *
 * <p>硬前置会自动纳入组合；联动关系只用于推荐分组，不会被误当成强制条件。
 * 组合应用前会验证挑战已实装、前置完整且不存在互斥关系。
 */
public final class ChallengePresetRegistry {

    private static final List<Preset> ALL;

    static {
        List<Preset> presets = new ArrayList<>();

        presets.add(new Preset("地图异变", "区域倒置、楼层重排与跨区入侵组成的大型地图改造。",
                1, 2, 3, 4, 5, 6));
        presets.add(new Preset("精英战争", "围绕冠军怪物、精英强化与高阶精英展开的战斗组合。",
                4, 14, 15, 30, 75, 116, 225, 226));
        presets.add(new Preset("怪物堆叠", "怪物成堆生成、共享精英词条，并强化重新生成的群体。",
                222, 223, 224));
        presets.add(new Preset("亡灵复苏", "幽灵出生、死亡留灵与跨层复仇构成亡灵生态。",
                73, 77, 86));
        presets.add(new Preset("格林完整系列", "完整启用格林系列及其后续内容，包含黑暗之魂的全部前置。",
                125, 126, 127, 128, 129, 130, 131, 132, 133, 134, 136));
        presets.add(new Preset("神明试炼", "神圣之力、神圣之光与圣明神明共同解锁神圣天使。",
                145, 151, 158, 165, 166));
        presets.add(new Preset("时间神明", "时间之力与时间加速共同构成时间之神的前置组合。",
                188, 189, 191));
        presets.add(new Preset("为何系列", "六项基础挑战共同解锁最终的为何无敌。",
                202, 203, 204, 205, 206, 207, 208));

        for (Preset preset : presets) {
            preset.validate();
        }
        ALL = Collections.unmodifiableList(presets);
    }

    private ChallengePresetRegistry() {}

    public static List<Preset> all() {
        return ALL;
    }

    public static final class Preset {
        public final String name;
        public final String description;
        private final int[] ids;

        private Preset(String name, String description, int... ids) {
            this.name = name;
            this.description = description;
            this.ids = ids.clone();
        }

        public int challengeCount() {
            return ids.length;
        }

        /**
         * 返回完整挑战掩码。前置规则递归补齐，互斥或未实装项视为注册错误。
         */
        public ChallengeMask toMask() {
            ChallengeMask mask = ChallengeMask.empty();
            for (int id : ids) {
                mask = addWithPrerequisites(mask, id, new ArrayList<Integer>());
            }
            validateMask(mask);
            return mask;
        }

        private void validate() {
            toMask();
        }

        private static ChallengeMask addWithPrerequisites(ChallengeMask mask, int id,
                                                            List<Integer> visiting) {
            if (mask.has(id)) return mask;
            if (visiting.contains(id)) {
                throw new IllegalStateException("Challenge prerequisite cycle at ID " + id);
            }
            ChallengeDef def = ChallengeRegistry.byId(id);
            if (def == null || !def.isImplemented()) {
                throw new IllegalStateException("Preset references unavailable challenge ID " + id);
            }

            visiting.add(id);
            for (ChallengeRelation relation :
                    def.relationsOf(ChallengeRelation.Type.PREREQUISITE)) {
                for (int prerequisiteId : relation.targets) {
                    mask = addWithPrerequisites(mask, prerequisiteId, visiting);
                }
            }
            visiting.remove(visiting.size() - 1);
            return mask.with(id);
        }

        private static void validateMask(ChallengeMask mask) {
            for (ChallengeDef def : ChallengeRegistry.ALL) {
                if (!mask.has(def.id)) continue;
                if (!def.isImplemented()) {
                    throw new IllegalStateException("Preset contains unimplemented challenge " + def.id);
                }
                if (!def.prerequisitesMet(mask)) {
                    throw new IllegalStateException("Preset is missing prerequisites for " + def.id);
                }
                if (!def.conflictingWith(mask).isEmpty()) {
                    throw new IllegalStateException("Preset contains exclusive challenges for " + def.id);
                }
            }
        }
    }
}
