/*
 * 破碎的地牢 (End fork) — 无尽碎片体系的基础材料
 *
 * 本文件为框架新增，不属于原版 Shattered Pixel Dungeon。
 */

package com.shatteredpixel.shatteredpixeldungeon.endcontent.items;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/**
 * END(顶级装备体系): 无尽碎片 / 无尽核心 / 无尽锭。
 *
 * <h3>流程（文档所有者定稿）</h3>
 * <pre>
 *   1. 15 级以上的装备  --炼金-->  无尽核心
 *   2. 任意装备         --分解-->  无尽碎片
 *   3. 100 个无尽碎片   --合成-->  1 个无尽锭
 *   4. 2 个无尽锭 + 对应核心  --炼金-->  对应装备
 * </pre>
 *
 * <p>三个材料都做成可堆叠、不可升级的纯材料 —— 与"符石/金属碎片"
 * 这些原版材料的定位一致。
 */
public final class InfinityMaterials {

	private InfinityMaterials() {}

	//==================================================================
	//无尽碎片：炼金分解装备得到，100 个合成 1 个锭
	//==================================================================

	/** END: 无尽碎片。 */
	public static class InfinityShard extends Item {

		{
			image = ItemSpriteSheet.GRIMM_INFINITY_CATALYST;   //复用催化剂图（同为碎片状）
			stackable = true;
			bones = false;
		}

		public static final int PER_INGOT = 100;

		@Override public String name(){ return "无尽碎片"; }

		@Override
		public String info(){
			return "装备被熔尽之后剩下的东西。边缘还在轻轻发烫。\n\n" +
					"-由**炼金分解装备**获得：**阶数 + 等级**；投掷武器再 + 数量×1/2\n" +
					"-**100 个**可以合成 1 个**无尽锭**";
		}

		@Override public String desc(){ return info(); }

		@Override public boolean isUpgradable(){ return false; }
		@Override public boolean isIdentified(){ return true; }
		@Override public int value(){ return 0; }
	}

	//==================================================================
	//无尽核心：15 级以上的装备炼金得到 —— **共 4 种，用颜色区分**
	//==================================================================

	/**
	 * END: 无尽核心（4 种）。
	 *
	 * <p>文档所有者定稿："4 种核心，用颜色来区别"。
	 *
	 * <pre>
	 *   核心·剑（红） -> 寰宇支配之剑
	 *   核心·甲（紫） -> 虚空不灭之甲
	 *   核心·戒（金） -> 轮回噬灭之戒
	 *   核心·弓（青） -> 天堂陨落长弓
	 * </pre>
	 *
	 * <h3>炼出哪一种</h3>
	 * 由**被炼化的那件装备的类型**决定：
	 * <pre>
	 *   炼掉一件近战武器 -> 核心·剑
	 *   炼掉一件护甲     -> 核心·甲
	 *   炼掉一件戒指     -> 核心·戒
	 *   炼掉一件远程武器 -> 核心·弓
	 * </pre>
	 * 这样"牺牲什么就得到什么方向的核心"，与成品一一对应。
	 */
	public static class InfinityCore extends Item {

		/** 核心的种类。 */
		public enum Kind {
			SWORD("剑", ItemSpriteSheet.GRIMM_CORE_SWORD),
			ARMOR("甲", ItemSpriteSheet.GRIMM_CORE_ARMOR),
			RING ("戒", ItemSpriteSheet.GRIMM_CORE_RING),
			BOW  ("弓", ItemSpriteSheet.GRIMM_CORE_BOW);

			public final String label;
			public final int image;
			Kind(String label, int image){ this.label = label; this.image = image; }
		}

		/** 只有这个等级以上的装备才能炼出核心。 */
		public static final int MIN_LEVEL = 15;

		private Kind kind = Kind.SWORD;

		public InfinityCore(){ this(Kind.SWORD); }

		public InfinityCore(Kind kind){
			this.kind = (kind == null) ? Kind.SWORD : kind;
			image = this.kind.image;
			stackable = true;
			bones = false;
		}

		public Kind kind(){ return kind; }

		@Override public String name(){ return "无尽核心·" + kind.label; }

		@Override
		public String info(){
			return "一件装备被强化到极致之后，内部凝结出的核。\n\n" +
					"-由 **" + MIN_LEVEL + " 级以上**的装备炼金转化而来\n" +
					"-种类由**被炼化的装备类型**决定（武器->剑 / 护甲->甲 / 戒指->戒 / 远程->弓）\n" +
					"-与 **2 个无尽锭** 一起炼金 -> 对应顶级装备";
		}

		@Override public String desc(){ return info(); }

		@Override public boolean isUpgradable(){ return false; }
		@Override public boolean isIdentified(){ return true; }
		@Override public int value(){ return 0; }

		/** END: 同种核心才能堆叠。 */
		@Override
		public boolean isSimilar(Item item){
			return item instanceof InfinityCore
					&& ((InfinityCore) item).kind == this.kind;
		}

		/** END: 存档用 —— 把种类写进去，否则读档会全变成"剑"。 */
		private static final String KIND = "inf_core_kind";

		@Override
		public void storeInBundle(com.watabou.utils.Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(KIND, kind.name());
		}

		@Override
		public void restoreFromBundle(com.watabou.utils.Bundle bundle){
			super.restoreFromBundle(bundle);
			try {
				kind = Kind.valueOf(bundle.getString(KIND));
			} catch (Exception e){
				kind = Kind.SWORD;
			}
			image = kind.image;
		}
	}

	//==================================================================
	//无尽锭：100 碎片合成
	//==================================================================

	/** END: 无尽锭。 */
	public static class InfinityIngot extends Item {

		{
			image = ItemSpriteSheet.GRIMM_INFINITY_INGOT;
			stackable = true;
			bones = false;
		}

		@Override public String name(){ return "无尽锭"; }

		@Override
		public String info(){
			return "一百份碎片压成的一块，沉得不像话。\n\n" +
					"-由 **100 个无尽碎片**合成\n" +
					"-**2 个无尽锭 + 对应核心** 可以炼金合成对应的顶级装备";
		}

		@Override public String desc(){ return info(); }

		@Override public boolean isUpgradable(){ return false; }
		@Override public boolean isIdentified(){ return true; }
		@Override public int value(){ return 0; }
	}

	//==================================================================
	//分解：装备 -> 碎片数量
	//==================================================================

	/**
	 * END: 分解一件装备能得到多少碎片。
	 *
	 * <h3>文档所有者定稿</h3>
	 * "无尽碎片**按阶数**，每阶获得一个。"
	 *
	 * <p>也就是看装备的 {@code tier}（原版 1~5 阶）：
	 * <pre>
	 *   1 阶 -> 1 个碎片
	 *   3 阶 -> 3 个
	 *   5 阶 -> 5 个
	 * </pre>
	 *
	 * <p>原来我写的是"基础 10 + 每级 5"（等级越高给得越多）——
	 * 那与"按阶数"不是一回事：等级靠强化卷轴就能堆，
	 * 而阶数是装备本身的品质，无法靠堆强化改变。
	 * 用阶数计价，意味着**只能靠捡到更高阶的装备**来加快攒碎片，
	 * 这与"无尽装备是稀有品"的定位一致。
	 *
	 * <p>取不到阶数时（神器、戒指等没有 tier 的）按 1 阶算。
	 */
	public static int shardsFrom(Item item){
		if (item == null) return 0;
		//END(新配方): 产出 = 武器阶数 + 等级（每级 +1）；投掷武器再按数量倍乘。
		int n = tierOf(item) + Math.max(0, item.level());
		//投掷武器：再 + 数量 × 1/2
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon
				.missiles.MissileWeapon){
			n += Math.round(Math.max(1, item.quantity()) * 0.5f);
		}
		return Math.max(1, n);
	}

	/**
	 * END: 取一件装备的**阶数**。
	 *
	 * <p>为什么用反射：原版 {@code tier} 是**各个武器/护甲子类各自声明的**
	 * 字段（{@code Weapon} 与 {@code Armor} 本身都没有统一的访问器），
	 * 编译期拿不到统一的类型。
	 *
	 * <p>走反射虽然不优雅，但这里是**纯读取**、有兜底、且不在热路径上
	 * （只在炼金分解时调一次），可以接受。
	 *
	 * @return 阶数（1~5）；取不到时按 1 阶
	 */
	public static int tierOf(Item item){
		if (item == null) return 1;

		//护甲的 tier 是 public 字段，直接读
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor){
			return ((com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) item).tier;
		}

		//==== END(修复·巨剑分解只给 1 个碎片) ====
		//文档所有者反馈："巨剑分解获得 1 个无尽碎片，为什么。"
		//
		//**根因**：这里原来用 {@code item.getClass().getDeclaredField("tier")}。
		//{@code getDeclaredField} **只查该类自身声明的字段，不查父类** ——
		//而武器子类（Greatsword 等）只是在自己构造块里给 {@code tier} **赋值**，
		//字段本身声明在父类 {@code MeleeWeapon} 里。
		//
		//于是每一把近战武器都抛 NoSuchFieldException → 落到兜底 return 1
		//→ 巨剑（5 阶）也只按 1 阶结算，只给 1 个碎片。
		//
		//修法：**沿父类链逐层找**，直到找到声明 tier 的那一层。
		for (Class<?> c = item.getClass(); c != null; c = c.getSuperclass()){
			try {
				java.lang.reflect.Field f = c.getDeclaredField("tier");
				f.setAccessible(true);
				int v = f.getInt(item);
				if (v > 0) return v;
			} catch (NoSuchFieldException ignored){
				//这一层没有，继续往上找
			} catch (Throwable ignored){
				break;
			}
		}

		//实在取不到（神器、戒指等没有阶数概念的）-> 按 1 阶
		return 1;
	}
}
