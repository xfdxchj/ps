# 当前项目状态（审查基线）

更新时间：2026-12-12  
审查分支：`refactor/core-architecture-pass-1`  
审查提交：以当前分支最新提交为准（见下方分支状态）  
主分支基线：`main`，提交 `badb405808ffa8161461a53e5ba6480ea2297e28`

## 1. 项目验证情况

- 项目所有者确认：游戏已经经过 **20 多轮完整或较长流程的实际游玩测试**。这是当前项目成熟度评估的重要依据。
- 仓库中另有桌面端与 Android 的 GitHub Actions 构建验证。Armor 解耦提交 `cea36c2` 对应的 CI run `48803193122` 已成功，桌面端与 Android 构建 job 均通过：[查看构建记录](https://github.com/xfdxchj/ps/actions/runs/48803193122)。Wand 钩子及对应文档更新的 CI run `48807382405` 已成功，桌面端与 Android 构建均通过：[查看构建记录](https://github.com/xfdxchj/ps/actions/runs/48807382405)。
- `tools/TestLine.java` 是线性地牢连通性的离线测试工具；`docs/SMOKE_TEST.md` 是人工冒烟测试清单。它们不等同于完整的自动化游戏测试套件。
- 人工游玩测试与自动化测试是两类不同证据。当前文档未完整归档 20 多轮测试的逐轮范围和结果，不代表这些测试没有发生。

## 2. 已删除功能与历史文档

- **装备宝石系统已从当前游戏中删除。**
- 当前代码树中不存在 `EndGem`、`EndGemProfile`、`EndGemItem` 等宝石系统类。
- 个别源文件仍残留历史注释，例如 `Armor.java` 中的 `//END gem` 注释；这些注释不能作为宝石功能仍存在的证据，后续可清理。
- `END_ROADMAP.md`、`CHANGELOG_END.md`、`ALL_CHANGES_FROM_VANILLA.md` 中的宝石章节属于历史记录，不是现行功能清单。
- `DEADCODE_REPORT.md` 是旧扫描快照，其中仍有已删除宝石类的方法记录；不可直接据此认定当前死代码。

## 3. 当前重构分支状态

- `refactor/core-architecture-pass-1` 相对 `main`：截至本次文档更新前 ahead 数量以 GitHub compare 实时结果为准，behind 0。
- 本轮架构工作主要涉及武器、护甲、法杖扩展钩子，Char 的角色名称扩展钩子，Hero 的天赋禁用/额外天赋点扩展钩子，Mob 的攻速/移速、掉落与经验结算扩展钩子，附魔调用上下文、进化灵能弓公共逻辑和进化法杖注册表。
- 当前 `Weapon.java`、`Armor.java` 与 `Wand.java` 均已不再直接引用 `endcontent`；`Char.java` 的角色名称覆盖逻辑已迁移到 `Char.ExtensionHooks` / `EndCharHooks`；`Hero.java` 的天赋禁用与额外天赋点规则已迁移到 `Hero.ExtensionHooks` / `EndHeroHooks`。
- `Armor.java` 的扩展行为已迁移到 `Armor.ExtensionHooks` / `EndArmorHooks`：护甲倍率、额外诅咒概率和随机附魔判定均由启动时注册的适配器提供。
- `Wand.java` 的扩展行为已迁移到 `Wand.ExtensionHooks` / `EndWandHooks`：混乱法杖替换、法术连击判定和充能倍率均由启动时注册的适配器提供。原有调用时机保留：混乱替换在实际 `onZap` 前，法术连击在该次 `onZap` 后，充能倍率仍在原充能计算内；进化法杖 +20% 充能条件保留原有类名判定范围。
- `Mob.java` 新增 `Mob.ExtensionHooks` / `EndMobHooks`，已迁出轮回系统提供的怪物攻速与移速倍率，以及普通怪物掉落倍率和普通物品掉落抑制开关。`attackDelay()` 仍以除法应用攻速倍率，`speed()` 仍在原版/飞升速度修正之后应用移速倍率；普通怪掉落倍率仍排除精英、Boss、小 Boss，并在财富戒指、赏金猎人、遗忘碎片加成之后应用；黄金地牢的抑制检查仍在普通掉落与财富戒指额外掉落之前。怪物生成、入场 HP 处理、AI、目标选择、攻击、伤害、爆炸、赏金金币的实际掉落操作、击杀天赋触发和死亡后效果仍留在 Mob 中，尚未整体解耦。击杀前的盗贼赃款返还、武器觉醒计数、黑之魂、亡灵法师幽灵生成与复仇之魂记账，现由 `Mob.ExtensionHooks.onEnemyDeathBeforeLoot()` 按原顺序委托给 `EndMobHooks`；赏金数额由 `Mob.ExtensionHooks.bountyGold()` 查询，实际金币掉落仍由 `Mob` 执行；该调用仍位于敌对怪物死亡分支且紧邻普通掉落之前。经验结算的挑战等级上限例外与挑战经验覆盖已迁移到钩子；原版等级资格判定、飞升模式的 10 点经验补偿、状态显示、Hero.earnExp() 和武僧能量仍由 Mob.destroy() 按原顺序处理。
- 因此，武器、护甲与法杖的第一轮解耦已经完成，`Char` 完成角色名称这一处低风险边界抽取，`Hero` 完成天赋规则这一小组边界抽取，`Mob` 完成攻速/移速两项数值边界抽取；`Char` 中大量战斗/伤害/死亡逻辑，以及 `Hero` 的其他战斗/回合/经验逻辑、`Mob` 的其他扩展依赖、`Dungeon` 的扩展依赖仍需逐项审查，不能把整个核心与扩展内容的依赖边界描述为已完成。

## 4. 后续审查优先级

1. 先清理现行文档与已删除功能之间的冲突，历史记录保留但明确标记。
2. Weapon、Armor、Wand 扩展钩子已完成；Char 名称覆盖、Hero 天赋规则、Mob 攻速/移速与掉落规则已抽取。下一步继续审查 `Mob` 的赏金与击杀天赋触发、`Char` 和 `Dungeon` 的直接扩展依赖；已抽取的击杀前回调保持原调用顺序，掉落、赏金、天赋触发和死亡后效果仍不应整体迁移，需逐项厘清时序。
3. 对重构影响到的战斗、装备生成、法杖充能和存档恢复路径做针对性回归；已有 20 多轮实际测试作为项目验证基础，不应被旧文档缺失所否定。
4. 在新的扫描结果出来前，不使用旧 `DEADCODE_REPORT.md` 作为删除代码的依据。

## 5. 评估口径

后续审查以当前分支源码、构建结果、实际游玩反馈和明确标注日期的测试记录为准。历史路线图和旧变更日志只用于追溯，不作为现行功能状态的权威来源。


- 最新 Mob 初始化审查：全怪物恶魔属性规则已通过 `Mob.ExtensionHooks.allMobsDemonic()` 委托给 `EndMobHooks`；`Property.DEMONIC` 的实际写入仍由 `Mob.onAdd()` 负责，调用位置及前后 HP/生成处理顺序不变。该次提交后的 CI 结果待回归。


- 后续 Mob 初始化审查：飞天神偷的一次性隐身判定现通过 `Mob.ExtensionHooks.rollFlyingThiefInvisible()` 委托给 `EndMobHooks`；`invisible = 1` 仍由 `Mob.onAdd()` 设置，判定仍位于原 `firstAdded` 初始化位置。Boss 排除、概率提升和随机数调用均保留在原挑战逻辑中。本轮 CI 待确认。


- Mob first-entry batch: challenge HP-table lookup, child-labor roll/multiplier, Reincarnation HP scaling and regional stat ratio, Jujutsu HP predicate, and champion-minion spawn callback now route through `Mob.ExtensionHooks`. Core HP/HT and Buff mutations remain in `Mob.onAdd()`; Boss exclusions, firstAdded ordering, and the post-firstAdded summon callback position are preserved. CI pending.


- Additional Mob hooks now cover aging sleep, howl, stack spread, peaceful-dungeon behavior, cute-rat sprite replacement, and giant sprite scaling. Core state transitions and rendering remain in Mob; CI pending.


- Mob ranged/combat batch: rock throwing, magic casting, erosion, immovable-block immunity, fly splitting, berserk marking, and detonation gate now route through EndMobHooks. Attack and damage sequencing remain in Mob. CI pending.


- Mob sprite/diagnostic batch: absurd-world sprite predicates and randomization gate now route through EndMobHooks; Mob retains sprite-class persistence and reflection fallback. Diagnostic output now uses the adapter. The goal of removing executable endcontent references from Mob is reached pending source/CI verification.


- Mob decoupling checkpoint completed: no executable endcontent references remain in Mob.java; 37/37 ExtensionHooks methods are implemented by EndMobHooks. Latest complete CI run 48975020810 for 85b409e succeeded. This is a build verification, not a new in-game playtest.


- Char first extraction: ordered attack-hit side effects (including peaceful contract and Rabbit Ring free-attack marker) now route through EndCharHooks. The hook remains at the original attackOnce position; damage calculation itself is not yet migrated. CI pending.


- Char follow-up: post-defenseProc revenge-fury damage adjustment and shared challenge/child-labor speed multipliers now route through EndCharHooks. Damage order and speed buff order remain unchanged. CI pending.


- Char death/revival batch: ascension revive, ordered revenge-spread/Jujutsu kill callbacks, and on-death ally-rage callback now route through EndCharHooks. HP/death branching and die sequence remain core-owned. CI pending.


- Char combat follow-up: challenge/Reincarnation armor adjustments, Heaven Fall Bow armor-ignore predicate, and the ordered challenge/Jujutsu/Reincarnation base attack damage adjustments now route through EndCharHooks. Their positions in the attack pipeline are unchanged. CI pending.


- Char hit-stat batch: accuracy/evasion overrides and Wild Dog Milk/King multipliers now route through EndCharHooks. Random hit rolls and buff modifiers remain in the core method. CI pending.


- Char elite-stat multiplier now uses EndCharHooks at all three original hit/defense/damage sites. No loop or multiplier ordering changed. CI pending.


- Char attack-damage stage: End-specific damage modifiers from holy power through mob-wave scaling now execute in EndCharHooks as one ordered stage at the original point. Vanilla and defenseProc stages remain in Char. CI pending.


- Char combat follow-up: headshot eligibility and ring-affix critical chance now route through EndCharHooks. Mahoraga adaptive-resistance state/classification and Yog fist ownership are handled by the adapter, while Char retains the original damage-pipeline insertion point. CI pending.


- Char incoming-damage follow-up: ordered King/Reincarnation/Why reductions, post-Champion challenge modifier, final interception sentinel, ranged immunity and anti-magic challenge reduction now use EndCharHooks. The surrounding vanilla damage flow remains core-owned. CI pending.
- Char headshot/critical/adaptive-resistance hook batch compiled successfully in CI run 48977486265 after correcting the generic damage-source type. Desktop distribution and Android debug APK both passed.


- Char survival batch: fatal-blow protections, Soul Requiem, Void Armor second life, Wild Dog Milk, pay-to-survive, Reincarnation one-use protection, undying-mob handling, Revenge Fury incoming scaling, Broken Power summon and hero-damaged burn now route through EndCharHooks. Char retains survival ordering and actual HP/buff/status mutations. CI pending.


- Char integration boundary: all executable `endcontent` references have now been removed from `Char.java` by source scan. The core retains combat sequencing and state mutation; EndCharHooks provides optional rule decisions/effects. The survival batch's CI caught and corrected a float-vs-int duration contract mismatch; final CI pending.


- Char integration boundary source scan: no executable `endcontent` references remain in `Char.java`. The corrected survival-hook build passed CI run 48978537846 (desktop + Android).
- Hero stat batch: mapped depth, HP modifiers, accuracy/evasion, melee/missile damage multipliers, Why modifiers, Grimm physical bonus and ancient/deity damage-range scaling now use EndHeroHooks. CI pending.


- Hero source boundary: no executable `endcontent` references remain in `Hero.java`. Turn, death, audio, challenge decisions and combat callbacks now route through EndHeroHooks while Hero retains gameplay sequencing and state mutations. Current lifecycle batch CI run 48981464871 pending.


- Buff integration: potion-origin duration extension now routes through EndBuffHooks; the one-shot source flag is consumed at the original `Buff.prolong` location. CI run 48982284017 pending.
- Hero lifecycle CI run 48981464871 initially failed due to missing Char/Buff imports in EndHeroHooks; imports have been added and the corrected code is in the current build.


- Buff potion-duration hook: CI run 48982284017 passed.
- Level mob creation: Crumbling Swift/Blessing, mob HP scaling, Giant roll/application and Mystic Revival decision now route through EndLevelHooks. Level retains actual spawn/substitution flow and state changes. CI run 48982543155 pending.


- Level generation/drop hooks expanded: feeling overrides, vengeful wraiths, Legion start, Chernobyl/flower rules, chest/mimic settings, gold conversion and drop-copy/drop-keep decisions now use EndLevelHooks. Level retains actual world and item mutation. CI run 48982891903 pending.


- Level source boundary: no executable `endcontent` references remain in `Level.java`. Fairy Fragment decisions/selection/diagnostics and endless upgrade-scroll duplication decision now route through EndLevelHooks; Level retains map, mob, item and heap mutation. Earlier Level mob-creation CI run 48982543155 passed; expanded Level batch run 48983151203 pending.


- Level integration boundary: no executable `endcontent` references remain in `Level.java`; expanded Level generation/Fairy Fragment CI run 48983151203 passed.
- Generator: potion weighting, mixed potion replacement, Gunsmith drop eligibility and Grimm weapon-drop roll now use EndGeneratorHooks. Remaining direct references in Generator are item class registrations for End weapons, not runtime challenge-rule calls. CI run 48983393889 pending.


## Dungeon lifecycle integration checkpoint

- Added/expanded `Dungeon.ExtensionHooks` usage for run initialization. Jingmi sound replacement now executes inside `EndDungeonHooks`; the core no longer knows the End challenge predicate or the asset unload/reload implementation. The unload-before-load order is unchanged.
- The deity defense multiplier is now read through the existing hook contract at both Hero scaling sites; Dungeon no longer reads `ChallengeBalance.DEITY_DEF_MULT` directly.
- Fixed new-run challenge-area initialization ordering: `Statistics.reset()` now clears the previous run's static challenge-area mask, and the selected area is applied after the statistics reset. This prevents a previous run's area selection from taking precedence and prevents reset-cleared area flags from being left false after initialization.
- Corrected the persisted ChallengeMask size comment to match the current four-long (256-bit) representation. No save key or serialized field format changed.
- CI run 48989390514 for commit 20bacce144865a35a6565898e9d26963c1e488b9 passed both desktop distribution and Android debug APK builds.
- Dungeon is **not yet fully decoupled**: it still contains direct End references for challenge rules/area progression, endless reincarnation, specialized level generation, convenience test equipment, and save/preview migration. These require separate semantic batches; do not remove them mechanically.
- This CI result is build verification only. It does not replace the user's previously reported 20+ complete or long-form manual playthrough tests, nor does it claim a new in-game playtest in this pass.


- Dungeon boss-floor policy now routes through `Dungeon.ExtensionHooks.bossLevel(depth)` / `EndDungeonHooks`. The adapter preserves the original challenge-area offsets, endless-reincarnation mapped-floor check, challenge boss interval, and final main-depth bound; Dungeon retains a vanilla 5-floor fallback when no adapter is installed. No random calls are involved. CI run 48990157835 passed desktop distribution and Android debug APK builds.


## Dungeon challenge policy extraction — follow-up batch

- Resource-drop policy now crosses the Dungeon boundary through hooks for resource segment/floor calculations and the gambler challenge's no-upgrade-scroll rule. The original random decisions remain in Dungeon at their original call sites; only deterministic policy values are supplied by the adapter. The fallback without an End adapter is vanilla 5-floor segmentation and no gambler restriction.
- New-region rewards now use hooks for region-start detection, gold multiplier, enchantment-scroll count, and per-floor purity-potion count. Challenge-specific localized message lookup also moved to the adapter; Dungeon still performs the actual gold adjustment, item collection, and player-facing log calls.
- Post-generation challenge effects now use hooks for wall collapse, bonus-bomb count, peaceful/deity counter resets, auction bid refresh, and boss-guard count/spawning. Dungeon retains the order of operations, bomb placement loop, and boss-floor gate. Any random work inside the delegated challenge methods remains at the same invocation point.
- Full-dungeon depth mapping and crumbling-dungeon cross mapping now route through hooks; the mapped depth values and level-selection switch remain in Dungeon.
- CI run 48991928011 passed desktop distribution and Android debug APK builds for commit e4037bf42878c3aed8559bf12905b1d2318f5731.
- Dungeon still has intentional direct coupling around ChallengeMask persistence/schema, challenge-area level class construction, reincarnation state, specialized level creation, and convenience/test item grants. These are not included in this batch because they cross save compatibility, level lifecycle, or content registration boundaries.


- Convenience challenge starting inventory is now delegated to `EndDungeonHooks.grantConvenienceChallenge(Hero)`. Dungeon retains the challenge gate and call timing; the adapter owns the test-item grants, special backpack insertion, random legendary-weapon selection, and catalog/discovery registration. The 13 evolved-wand class imports and the large test-inventory block were removed from Dungeon. The old stale comment claiming gem grants was removed; no gem feature was reintroduced.
- CI run 48992658492 passed desktop distribution and Android debug APK builds for commit 980ee0cfbba7feee613a1744dc51fa42b4bad7af.


## 6. 最新 Dungeon 解耦检查点（2026-12-12）

- 最新源代码检查提交：`69f8073322adf795497e6e4f65d8429cf1cbac7d`。分支相对 `main` ahead 228、behind 0；`main` 仍保持基线提交 `badb405808ffa8161461a53e5ba6480ea2297e28`。
- Dungeon 的挑战区域楼层归属查询与区域关卡构造已迁移到 `Dungeon.ExtensionHooks` / `EndDungeonHooks`。Dungeon 继续保留主线/挑战区/轮回的楼层分支选择和关卡生成流程，区域 ID、区内偏移及实际区域关卡构造由 End adapter 提供。
- 爱丽丝领域（特殊 999 层）的识别与关卡实例创建已迁移到 End adapter；Dungeon 保留特殊层的优先级、手动 `level.create()` 和提前返回时机。
- 切尔诺贝利毒气维持器的启动调用已迁移到 `EndDungeonHooks.ensureChernobylKeeper()`；Dungeon 保留其原来位于 `Actor.init()` 与 `level.addRespawner()` 之后的调用位置。
- 当前对 `Dungeon.java` 的可执行引用扫描，剩余 `endcontent` 依赖仅为 `ChallengeMask` / `ChallengeRegistry` 的类型、掩码同步与存档兼容代码。挑战区域路由、爱丽丝领域构造和 ChernobylKeeper 运行时调用已不再由 Dungeon 直接引用。
- `Dungeon.ExtensionHooks` 共 41 个方法，`EndDungeonHooks` 已实现全部 41 个；源代码签名检查未发现缺失实现。启动时由 `ShatteredPixelDungeon.create()` 在 `super.create()` 和任何 Dungeon 初始化流程之前注册。
- 轮回存档读写、轮回启用/结束判定与映射层准备也已通过 End adapter 执行；Dungeon 保留实际楼层生成、显示/存档深度及 `try/finally` 深度恢复。
- ChallengeArea 中关于 ChallengeMask 为 `long[3]` / 192 位的过期注释已更正为 `long[4]` / 256 位；未更改存档键或掩码序列化格式。
- CI run [48995255096](https://github.com/xfdxchj/ps/actions/runs/48995255096) 已成功：Desktop distribution 与 Android debug APK 均通过。该结果证明构建通过，不代表本轮新改动已经完成新的人工游戏内回归。
- 用户此前确认的 20 多轮完整或较长流程人工游玩测试仍是项目既有验证事实；本轮构建验证不替代这些测试，也不应被描述为项目首次系统验证。
- 本检查点之后，Dungeon 尚存的 End 依赖主要是 ChallengeMask / ChallengeRegistry 的核心状态和持久化兼容边界。后续若考虑进一步拆分，应先明确挑战掩码是否要成为核心通用接口以及旧存档读取兼容策略，不应仅为了消除包名引用而改变数据格式。


## 7. 挑战掩码兼容性审计（2026-12-13）

- `Dungeon.restoreGame()` 现在把存档中的完整 `challenge_mask` 视为权威状态，并通过 `setChallengeMask()` 重建旧 `Dungeon.challenges` int 投影；只有旧存档缺少完整掩码时，才通过 `setChallenges(legacyInt)` 走旧格式迁移。这样避免两份字段不一致时新规则和旧逻辑读到不同状态。
- `Dungeon.preview()` 的存档列表预览也在完整掩码存在时重算旧 int 投影，避免列表展示数据与实际读档后的状态分叉。
- 修正 `ChallengeMask.fromLegacyInt()` 与 `toLegacyInt()`：此前它们直接把旧 int 位号当作规则表 ID 位号，但注册表中经典挑战 ID 为 109–117，语义并不相同。现在两个便捷 API 均委托 `ChallengeRegistry` 的 `legacyBit` 映射，统一新旧格式转换规则。
- 扩展启动自检 `SelfCheck.checkChallenges()`：检查规则 ID 是否超出掩码容量、旧 int 位是否重复分配，以及完整的旧掩码往返转换是否一致。该检查会在启动自检日志中报告问题；它不替代完整游戏内回归。
- 修正 `SPDSettings` 和 `ChallengeMask` 中过期的三段/192 位说明，统一描述为四个 `long`、覆盖 ID 0–255。未改变设置键名、Dungeon 存档键名或已有存档数据布局。
- CI run [48997704847](https://github.com/xfdxchj/ps/actions/runs/48997704847) 已成功：Desktop distribution 与 Android debug APK 均通过，覆盖提交 `34da7e963ddf2f5cf27da427bb9220c9272ee1f0`。
- 本轮没有声称完成新一轮人工游戏内测试；已有 20 多轮完整或较长流程人工游玩测试仍作为项目既有验证记录保留。
