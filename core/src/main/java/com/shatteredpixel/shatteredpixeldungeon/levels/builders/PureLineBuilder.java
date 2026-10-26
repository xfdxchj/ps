/*
 * 破碎的地牢 (End fork) — 挑战 240「线性地牢」。
 *
 * 直接用原版 LineBuilder，只把它配置成"直线主路"：
 * 全部多连接房进主路、方向偏差 0、无额外连接。
 *
 * 刻意**不**自己手摆房间（曾把房间摆到地图外 + 让 RegularLevel.build 死循环）。
 *
 * 注意：RegularLevel.build() 是 do { ... } while (rooms == null)，
 * 所以本类可以返回 null（外层会重试）；但**不能抛异常**。
 */
package com.shatteredpixel.shatteredpixeldungeon.levels.builders;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

import java.util.ArrayList;

public class PureLineBuilder extends LineBuilder {

	/**
	 * END(修复·线性地牢可能让建筑阶段无限重试而卡死) ====
	 *
	 * <p>{@code RegularLevel.build()} 是 {@code do { ... } while (rooms == null)}，
	 * 而 LineBuilder 在 {@code createBranches} 放不下分支房间时会返回 null。
	 * 如果参数极端（全部房间塞进主路 + 方向零偏差），失败率会很高 ——
	 * 外层就会不停重试，表现为**进层时卡死**。
	 *
	 * <p>下面用重试计数：前若干次用"标准直线"，失败多了就逐步放宽
	 * （给一点方向微扰、并把一部分房间挪出主路），保证最终一定能收敛。
	 */
	private static int attempts = 0;

	/** 之后开始放宽参数的阈值。 */
	private static final int RELAX_AFTER = 12;

	@Override
	public ArrayList<Room> build(ArrayList<Room> rooms) {

		attempts++;

		boolean relax = attempts > RELAX_AFTER;

		//主路长度：标准情况下把所有可连通房都放进主线（最"直"的形态）；
		//放宽时降到 0.6，留一部分房间做分支，显著提高一次成功率。
		if (relax){
			setPathLength(0.6f, new float[]{0, 0, 1, 0});
			//给一点方向微扰，避免所有房间都要求"正对同一条轴线"而放不下
			setPathVariance(3f);
		} else {
			setPathLength(1f, new float[]{0, 0, 0, 1});
			setPathVariance(0f);
		}

		//==== END(修复·线性地牢把怪物图标搞没、且点不到) ====
		//文档所有者反馈："线性地牢 bug：没有删除箭头，而是把靠近时的怪物图标搞没了，
		//不能点击图标打怪了。"
		//
		//**根因：隧道权重全 0 会让 LineBuilder 抛数组越界**。
		//原来这里写的是 {@code setTunnelLength(new float[]{0,0,0}, new float[]{0,0,0})}。
		//而 {@code Random.chances()} 在"权重和 <= 0"时会返回 **-1**：
		//
		//    int tunnels = Random.chances(pathTunnels);
		//    if (tunnels == -1){ pathTunnels = clone(); tunnels = Random.chances(...); }
		//    pathTunnels[tunnels]--;      // tunnels 仍是 -1 → ArrayIndexOutOfBounds
		//
		//一旦抛出，地图构建对外层而言就是"半成品"：房间缺失、地形覆盖错位，
		//怪物被放到无效格上 —— 表现出来正是"怪物的图标没了、也点不到"。
		//
		//修法：**给隧道一个确定的权重**。{0,1,0} 表示"100% 概率生成 1 段隧道"，
		//于是房间之间总有走廊相连，既保住直线布局，又不会再触发越界。
		setTunnelLength(new float[]{0, 1, 0}, new float[]{0, 1, 0});

		//不额外连接（保持纯粹的线）
		setExtraConnectionChance(0f);

		//失败就返回 null，交给 RegularLevel.build() 的 while 重试。
		//注意外层每次都传 {@code initRooms.clone()}，所以这里不会污染下一轮。
		return super.build(rooms);
	}
}
