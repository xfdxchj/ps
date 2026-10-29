/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//FIXME needs a refactor, lots of weird thread interaction here.
public class AttackIndicator extends Tag {
	
	private static final float ENABLED	= 1.0f;
	private static final float DISABLED	= 0.3f;

	private static float delay;
	
	private static AttackIndicator instance;
	
	private CharSprite sprite = null;
	
	private Mob lastTarget;
	private ArrayList<Mob> candidates = new ArrayList<>();
	
	public AttackIndicator() {
		super( DangerIndicator.COLOR );

		synchronized (this) {
			instance = this;
			lastTarget = null;

			setSize(SIZE, SIZE);
			visible(false);
			enable(false);
		}
	}
	
	@Override
	public GameAction keyAction() {
		return SPDAction.TAG_ATTACK;
	}
	
	@Override
	protected void createChildren() {
		super.createChildren();
	}
	
	@Override
	protected synchronized void layout() {
		super.layout();

		if (sprite != null) {
			if (!flipped)   sprite.x = x + (SIZE - sprite.width()) / 2f + 1;
			else            sprite.x = x + width - (SIZE + sprite.width()) / 2f - 1;
			sprite.y = y + (height - sprite.height()) / 2f;
			PixelScene.align(sprite);
		}
	}
	
	@Override
	public synchronized void update() {
		super.update();

		//==== END(修复·恢复锁定怪物 UI 的正常显示) ====
		//上一版我把这里改成了"bg 恒不显示、头像独立显示" —— 那是**认错对象**了：
		//真正要删的"箭头"是 ResumeIndicator（见那个类），本类只是被误伤。
		//
		//现在恢复成原版逻辑：bg（标签底）与 sprite（怪物头像）一起按"有没有目标"显示。
		if (!bg.visible){
			if (sprite != null) sprite.visible = false;
			enable(false);
			if (delay > 0f) delay -= Game.elapsed;
			if (delay <= 0f) active = false;
		} else {
			delay = 0.75f;
			active = true;
			if (bg.width > 0 && sprite != null) sprite.visible = true;

			if (Dungeon.hero.isAlive()) {
				enable(Dungeon.hero.ready);
			} else {
				visible( false );
				enable( false );
			}
		}
	}
	
	private synchronized void checkEnemies() {

		candidates.clear();
		int v = Dungeon.hero.visibleEnemies();
		for (int i=0; i < v; i++) {
			Mob mob = Dungeon.hero.visibleEnemy( i );
			if ( Dungeon.hero.canAttack( mob) ) {
				candidates.add( mob );
			}
		}
		
		if (lastTarget == null || !candidates.contains( lastTarget )) {
			if (candidates.isEmpty()) {
				lastTarget = null;
			} else {
				active = true;
				lastTarget = Random.element( candidates );
				updateImage();
				flash();
			}
		} else {
			active = true;
			if (!bg.visible) {
				flash();
			}
		}
		
		visible( lastTarget != null );
		//END(修复·恢复锁定怪物 UI): 原版就是 enable(bg.visible)，现在 bg 已恢复正常，改回去。
		enable( bg.visible );
	}
	
	private synchronized void updateImage() {
		
		if (sprite != null) {
			sprite.killAndErase();
			sprite = null;
		}
		
		//==== END(挑战 63 鼠鼠可爱 / 138 荒诞世界): 攻击按钮图标要跟随场上贴图 ====
		//文档所有者报告："近战时它显示贴图还是怪物本身，没有变化。"
		//
		//根因：本方法原先**直接用 lastTarget.spriteClass**，
		//绕过了 Mob.sprite() —— 所以 63/138 的换贴图在场上有，
		//但这个按钮显示的还是原怪物。
		//
		//修法（END 修订）：**不能直接调 mob.sprite()** —— 那有副作用
		//（挂 buff、触碰 ch.sprite），在 UI 的 update 路径里会与正在进行的
		//渲染打架，实测导致 CharHealthIndicator 的 target.sprite NPE 闪退。
		//
		//所以改用**只读**的 spriteClassFor()：它只判断"该用哪个类"，
		//由我们自己在安全的位置 new 出来。
		Class<? extends CharSprite> want = null;
		if (lastTarget instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs
				.Mob) {
			want = com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge
					.ChallengeEffects.spriteClassFor(
							(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob)
									lastTarget);
		}

		if (want != null) {
			sprite = Reflection.newInstance(want);
		} else {
			sprite = Reflection.newInstance(lastTarget.spriteClass);
		}
		active = true;
		sprite.linkVisuals(lastTarget);
		sprite.idle();
		sprite.paused = true;
		//END(修复·恢复锁定怪物 UI): 原版是 sprite.visible = bg.visible，改回去。
		sprite.visible = bg.visible;

		if (sprite.width() > 20 || sprite.height() > 20){
			sprite.scale.set(PixelScene.align(20f/Math.max(sprite.width(), sprite.height())));
		}

		add( sprite );

		layout();
	}
	
	private boolean enabled = true;
	private synchronized void enable( boolean value ) {
		enabled = value;
		if (sprite != null) {
			sprite.alpha( value ? ENABLED : DISABLED );
		}
	}
	
	private synchronized void visible( boolean value ) {
		//==== END(修复·恢复锁定怪物 UI) ====
		//上一版误把这里写成恒 false（以为是删"箭头"），实际是本类被误伤。
		//真正要删的箭头在 ResumeIndicator 里。现在恢复原版。
		bg.visible = value;
	}
	
	@Override
	protected void onClick() {
		super.onClick();
		//==== END(修复·点击不能打怪) ====
		//文档所有者反馈："战斗 UI 彻底失效，点击不能打怪。"
		//
		//根因：这里曾被清成空实现（提交 be4a665，当时以为是"点击后随机移动"）。
		//但那个"点了就乱走"的箭头其实是 **ResumeIndicator**（Icons.ARROW +
		//hero.resume()），不是本类。本类的点击是**正常的攻击/接近**动作：
		//点一下锁定目标 = 走到它旁边并开打。
		//
		//现在恢复原版：点击 -> 对当前锁定目标执行 handle（相邻就攻击，不相邻就走过去）。
		if (lastTarget != null){
			Dungeon.hero.handle(lastTarget.pos);
		}
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(Messages.get(WndKeyBindings.class, "tag_attack"));
	}

	public static void target(Char target ) {
		if (target == null) return;
		synchronized (instance) {
			instance.lastTarget = (Mob) target;
			instance.updateImage();

			QuickSlotButton.target(target);
		}
	}
	
	public static void updateState() {
		instance.checkEnemies();
	}
}
