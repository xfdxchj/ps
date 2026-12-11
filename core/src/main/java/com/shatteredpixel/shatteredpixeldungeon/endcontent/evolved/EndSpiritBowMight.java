package com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.Enchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blooming;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Unstable;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * END 灵能弓· 成品 1.「附魔灵弓」（双模式）。
 *
 * 需求（最终要求）：
 *  1. 锻造时可在本弓详情里从【13 种正面向附魔候选池随机抽 5 个】选 1 个写成“本体附魔”(enchantment)。
 *  2. 双模式(背包-本弓窗口里一排按钮手动来回切、可存档)：
 *      - 模式 A「稳固」：触发【本体附魔】，并给这把弓一个“+50% 奥术戒”等价加成
 *        (只在本弓自身的附魔结算期间加法叠加 +0.3)，
 *        触发率超过 100% 时保留原附魔自身的溢出强化机制。
 *      - 模式 B「随机」：放弃本体、改为每击必触发一个候选池中的随机附魔。
 */
public class EndSpiritBowMight extends EndSpiritBowBase implements EndModeWand {

	public static final String AC_SELECT = "END_MIGHT_SELECT";   // 在本弓窗口里弹 5选1(本体附魔)

	private static final String MODE_KEY      = "might_mode";
	private static final String INIT_CHOSEN   = "might_body_chosen"; //是否已完成过本体选择(按钮文案提示用)

	private int mode = 0;                 //0=稳固本体(A),1=随机(B)
	private boolean bodyChosen = false;   //锻造后是否已选定过本体(未定每次点击选本体都再弹)

	/** Steady mode adds +0.3 chance; random mode guarantees the selected proc. */
	@Override
	protected float enchantmentProcChanceBonus(){
		return mode == 0 ? 0.3f : 0f;
	}

	@Override
	protected boolean forceEnchantmentProc(){
		return mode == 1;
	}

	/* ---------------- 元信息 / EndModeWand ---------------- */
	@Override public String name() { return "附魔灵弓"; }

	@Override
	public String desc() {
		return "进化·附魔灵弓：“随机附魔工匠”。先在锻造/背包中从 13 种候选正向附魔里 5 选 1 定出【本体附魔】，随后在背包-弓窗口可切两种用法：\n\n-稳固本体：每击按本体附魔本身正常强度触发；\n-随机附魔：每击从 13 种候选附魔中随机触发一个并弹出名称，包含稀有附魔。\n\n伤害比原版灵能弓高 20%，随角色等级成长；无法用升级卷轴强化。";
	}


	@Override public int modeCount()          { return 2; }
	@Override public int modeIndex()          { return mode; }
	@Override
	public void setModeIndex( int index ){
		if (index < 0 || index >= modeCount()) index = 0;
		mode = index;
	}
	@Override
	public String modeName( int index ){
		switch (index){
			case 0:  return "稳固本体";
			case 1:  return "随机附魔";
			default: return "";
		}
	}

	/* ---------------- 动作 (供 WndUseItem 生成“选本体”按钮) ---------------- */
	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		//仅未定过本体的第一回提供“选本体(5选1)”，选定后按钮消失，避免反复刷本体附魔
		if (!bodyChosen){
			actions.add( AC_SELECT );
		}
		actions.remove( AC_EQUIP );      //神弓本来就不走 AC_EQUIP
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (action.equals( AC_SELECT )) return "选本体(5选项 1)";
		return super.actionName( action, hero );
	}

	@Override
	public void execute( Hero hero, String action ){
		if (action.equals( AC_SELECT )){
			chooseBodyEnchantment();
			return;
		}
		super.execute( hero, action );
	}

	/** 弹出 5 个候选(全池正向随机、可含稀有)，由玩家挑 1 写成本弓本体附魔。 */
	private void chooseBodyEnchantment(){
		final Enchantment[] sample = samplePositiveEnchantments( 5 );
		if (sample.length == 0){
			bodyChosen = true;     //极端空池就保持未定义，交由模式B随机
			return;
		}
		ArrayList<String> opts = new ArrayList<>();
		for (Enchantment e : sample){
			opts.add( cnEnchantName( e ) );   //汉化：显示中文附魔名而非英文类名
		}
		GameScene.show( new WndOptions(
				Messages.titleCase( name() ),
				"请为本弓挑一个本体附魔(候选含 13 种正面，含恒动 Kinetic 等)：\n(模式<稳固本体>会让本体触发的当次判机 +0.3(加法、不乘)；切到<随机附魔>则每击掷 13 中 1 个)。",
				opts.toArray( new String[0] ) ) {
			@Override
			protected void onSelect( int index ){
				if (index >= 0 && index < sample.length){
					enchantment = sample[index];            //写为本体附魔（随本弓 bundle 自动持久化）
					bodyChosen = true;
					Item.updateQuickslot();
				}
			}
		});
	}

	/** 附魔英文类名 -> 原版官方汉化前缀名(对齐 items_zh enchantments.*.name，不自造词)。 */
	private static String cnEnchantName( Enchantment e ){
		if (e == null) return "？";
		String sn = e.getClass().getSimpleName();
		switch (sn){
			case "Blazing":      return "烈焰";  //items.weapon.enchantments.blazing.name=烈焰%s
			case "Shocking":     return "电击";
			case "Chilling":     return "寒霜";
			case "Kinetic":      return "恒动";
			case "Blocking":     return "招架";
			case "Blooming":     return "繁茂";
			case "Elastic":      return "弹性";
			case "Lucky":        return "幸运";
			case "Projecting":   return "索敌";
			case "Unstable":     return "紊乱";
			case "Corrupting":   return "腐化";
			case "Grim":         return "死神";
			case "Vampiric":     return "血饮";
			default:             return sn; //未收录则退回类名
		}
	}

	/** 在目标头上弹出“本次触发哪个附魔”的小字，像伤害字带提示。 */
	private void popEnchantTrigger( Char defender, Enchantment roll ){
		if (defender == null || defender.sprite == null) return;
		try {
			defender.sprite.showStatus(
					com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.WARNING,
					cnEnchantName( roll ) );
		} catch (Exception ignore){ /* 显示失败忽略 */ }
	}

	/** 本弓可选/随机掷的候选(共 13 种，含恒动 Kinetic、索敌 Projecting、紊乱 Unstable 等；
	 *  不再额外做数值加成——只有带真实触发判定的正面才在稳固命中吃到 activeAdd(=0.3)，非乘)。 */
	@SuppressWarnings("unchecked")
	private static final Class<? extends Enchantment>[] CURATED_ENCHANTS = new Class[]{
			Blazing.class, Chilling.class, Shocking.class,
			Blocking.class, Blooming.class, Corrupting.class, Elastic.class, Lucky.class,
			Vampiric.class, Grim.class, Unstable.class, Kinetic.class, Projecting.class
	};

	private Enchantment curatedEnchantRoll(){
		return Reflection.newInstance( CURATED_ENCHANTS[Random.Int( CURATED_ENCHANTS.length )] );
	}

	/** 从候选正向附魔中无放回抽样，确保选项不重复且数量不超过候选池大小。 */
	private Enchantment[] samplePositiveEnchantments( int n ){
		ArrayList<Class<? extends Enchantment>> pool = new ArrayList<>( java.util.Arrays.asList( CURATED_ENCHANTS ) );
		ArrayList<Enchantment> selected = new ArrayList<>();
		int count = Math.min( Math.max( 0, n ), pool.size() );
		for (int i = 0; i < count; i++){
			Class<? extends Enchantment> type = pool.remove( Random.Int( pool.size() ) );
			selected.add( Reflection.newInstance( type ) );
		}
		return selected.toArray( new Enchantment[0] );
	}

	/* ---------------- 命中行为（双模式分流） ---------------- */
	@Override
	public int proc( Char attacker, Char defender, int damage ){

		if ( mode == 1 ){
			//模式 B(随机)：每击都掷一个 13 种可感随机附魔并(force)保证该发成功，弹出名字。
			Enchantment carried = enchantment;
			if (carried != null) enchantment = null;
			try {
				damage = super.proc( attacker, defender, damage );
			} finally {
				if (carried != null) enchantment = carried;
			}

			if (defender != null && defender.isAlive()){
				Enchantment roll = null;
				try { roll = curatedEnchantRoll(); } catch (Exception ignore){}
				if (roll != null){
					damage = procEnchantment( roll, attacker, defender, damage );
					popEnchantTrigger( defender, roll );
				}
			}
		} else {
			//模式 A(稳固)：仅给本体触发概率+0.3(加法、不乘、不加幅)后走本体正常一次。
			damage = super.proc( attacker, defender, damage );
		}
		return damage;
	}

	/* ---------------- 持久化 mode / bodyChosen ---------------- */
	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( MODE_KEY, mode );
		bundle.put( INIT_CHOSEN, bodyChosen );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		if (bundle.contains( MODE_KEY ))   setModeIndex( bundle.getInt( MODE_KEY ) );
		if (bundle.contains( INIT_CHOSEN )) bodyChosen = bundle.getBoolean( INIT_CHOSEN );
	}
}
