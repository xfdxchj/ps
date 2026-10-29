/*
 * 破碎的地牢 (End fork) — 挑战 240「线性地牢」。
 *
 * 目标（文档所有者定稿）：
 *   · **严格一条直线** —— 所有房间沿同一方向排列，入口到出口一路走到底
 *   · **没有分支** —— 连特殊房/单连接房也塞进主线，不调用 createBranches
 *   · **不断路** —— 两个房间之间固定插 1 段走廊；实在放不下的房间跳过，不整体失败
 *
 * 为什么不再沿用 LineBuilder.build()：
 *   LineBuilder 必须调 createBranches() 才能把 multiConnections /
 *   singleConnections 放下去 —— 那一步**天然会产生分支**，
 *   而且放不下时直接 return null（外层 while 无限重试 → 进层卡死）。
 *   所以这里自己写一遍"只摆主线"的流程。
 */
package com.shatteredpixel.shatteredpixeldungeon.levels.builders;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;

import java.util.ArrayList;

public class PureLineBuilder extends RegularBuilder {

	@Override
	public ArrayList<Room> build(ArrayList<Room> rooms) {

		setupRooms(rooms);
		if (entrance == null) return null;

		//==== END(修复·线性地牢断路 / 不严格直线 / 特殊房分支) ====
		//文档所有者反馈："线性地牢有时出现断路，同时不是严格直线，
		//特殊房会出现分支。"
		//
		//根因：
		//  ① 旧实现依赖 LineBuilder.build()，它必须调 createBranches() 才能放下
		//     multiConnections / singleConnections —— 那一步天然产生分支；
		//     放不下时还会 return null，外层 while 反复重试；
		//  ② 我上一版加的"失败后放宽参数"给了方向微扰 → 不再是直线；
		//  ③ 某些房间放不下被丢弃 → 中间出现断路。
		//
		//新做法：**自己摆主线**，一个房间接一段走廊，方向固定，绝不分支。
		//放不下的房间直接跳过（宁可少一个房间，也不要断路或分支）。

		//==== END(修复·断路·真凶) ====
		//**必须把 {@code mainPathRooms} 也算进来！**
		//
		//{@code setupRooms()} 会按 {@code pathLength} / {@code pathLenJitterChances}
		//把一部分多连接房**从 multiConnections 移进 mainPathRooms**：
		//    Room r = multiConnections.remove(0);
		//    mainPathRooms.add(r);
		//
		//我上一版只取了 {@code multiConnections} 的剩余部分，于是那些被移进
		//mainPathRooms 的房间**根本没被放进 path** —— 没放就没连接，
		//它们停在 (0,0,0,0)，地图上就是"断路/空洞"。
		//（实测只有 2 个房间时也断，正是这个原因，与房间多少无关。）
		ArrayList<Room> path = new ArrayList<>();
		path.add(entrance);
		path.addAll(mainPathRooms);
		path.addAll(multiConnections);
		path.addAll(singleConnections);
		if (shop != null) path.add(shop);
		if (exit != null) path.add(exit);

		entrance.setSize();
		entrance.setPos(0, 0);

		//==== END(改版·L 形路线：先向左，再向上) ====
		//文档所有者："可以按直线左，加直线上。"
		//
		//**为什么要折一次**：地图只有 32×32，把 8~12 个房间排成一条纯横线
		//是物理上放不下的（每个 6~8 格 × 10 个 = 60+ 格），
		//放不下的房间只能跳过 —— 那正是"房间缺失"的来源。
		//
		//改成 L 形后可用路径长度翻倍（横 32 + 纵 32 ≈ 64 格），
		//  · 横向够用 -> 就是**一条纯直线**
		//  · 横向走到底 -> 从拐点开始**沿竖线继续**（仍然是一条连续的线，只折一次）
		//不会出现"每层随机拐弯"的锯齿。
		//==== END(修复·大量房间放不下（断路）) ====
		//**不能用 180f / 90f 这种轴对齐角度**。
		//
		//{@code Builder.placeRoom()} 内部用直线方程定位：
		//    double m = Math.tan(angle/A + Math.PI/2.0);
		//角度正好是 90/180/270 时 {@code m} 变成 ±Infinity，
		//于是 {@code b = y - m*x} 也是无穷，回到
		//    start.x = round((prev.bottom - b)/m)
		//就是 ∞/∞ = **NaN** -> start 点被 gate 到房间边缘 -> 可用空间算错
		//-> {@code setSizeWithLimit} 失败 -> placeRoom 返回 -1 -> 房间放不下去。
		//
		//实测：固定 180f 时 10 个房间只有 4 个能放下（5 个 rect 停在 0,0,0,0）。
		//偏离 0.1 度后 tan 是有限值，数学恢复正常，而几何上几乎无差别
		//（40 格上横向偏移约 0.07 格，肉眼完全看不出）。
		final float HORIZONTAL = 179.9f;   //基本向下（原 180f）
		final float VERTICAL   = 90.1f;    //基本向右（原 90f）
		float direction = HORIZONTAL;
		boolean turned = false;

		Room prev = entrance;
		int placed = 0;

		for (int i = 1; i < path.size(); i++){
			Room r = path.get(i);

			//记下"放这段走廊之前的锚点" —— 房间放不下要回滚到它，
			//否则 prev 会指向一个已被移除的走廊 → 后面全部接空 → 断路。
			final Room anchor = prev;

			ConnectionRoom tunnel = tryPlaceSegment(rooms, anchor, r, direction);

			//当前方向放不下，且还没折过 -> 折成竖向再试一次（只折一次）
			if (tunnel == null && !turned){
				turned = true;
				direction = VERTICAL;
				tunnel = tryPlaceSegment(rooms, anchor, r, direction);
			}

			if (tunnel == null){
				//这个方向也放不下 -> 跳过该房间；prev 保持，线依然连续
				continue;
			}

			rooms.add(tunnel);
			prev = r;
			placed++;
		}

		//一个房间都没放下去（或主线还是只有入口）-> 这轮作废，让外层重试
		if (placed < 1 || prev == entrance) return null;

		findNeighbours(rooms);

		return rooms;
	}

	/** 同一方向多次尝试放置；成功返回 true。 */
	private static boolean placeWithRetries(ArrayList<Room> rooms, Room prev, Room next, float direction){
		int tries = 6;
		while (tries-- > 0){
			float a = placeRoom(rooms, prev, next, direction);
			if (a != -1) return true;
			//==== END(修复·断路·第二版) ====
			//{@code placeRoom} 的返回值同时表示两件事：
			//  · 位置放得下（内部已经 setPos 了）
			//  · connect() 成功
			//而 connect() 会检查 {@code maxConnections()} ——
			//**单连接房**（EmptyRoom、多数特殊房）在直线中间要连"前+后"两个，
			//名额只有 1 个 → 第二次 connect 被拒 → 这里返回 -1。
			//
			//于是"位置明明贴上了，却被当成放不下"而回滚 → 地图断路。
			//
			//补救：如果两者几何上已经接触，说明位置是对的，只是名额被拒 ——
			//直接建立连接（绕过 maxConnections），门由 Room.paint 按 connected 画。
			if (touches(prev, next)){
				forceConnect(prev, next);
				return true;
			}
		}
		return false;
	}

	/** 两个房间是否在几何上边相邻（重叠区域是一条边框线）。 */
	private static boolean touches(Room a, Room b){
		com.watabou.utils.Rect i = a.intersect(b);
		return i != null
				&& (i.width() == 1 || i.height() == 1)
				&& i.width() * i.height() > 0;
	}

	/** 绕过 {@code maxConnections()} 建立双向连接。 */
	private static void forceConnect(Room a, Room b){
		if (a.connected.containsKey(b)) return;
		a.connected.put(b, null);
		b.connected.put(a, null);
		if (!a.neigbours.contains(b)) a.neigbours.add(b);
		if (!b.neigbours.contains(a)) b.neigbours.add(a);
	}

	/**
	 * END(改版·L 形路线): 沿指定方向摆「一段走廊 + 目标房间」。
	 *
	 * <p>两步都成功才返回走廊；任何一步失败都**完整回滚**（断开与锚点的连接、
	 * 清掉目标房间上的残留连接），保证失败时不会把主线弄断。
	 *
	 * @return 成功时返回已建好连接的走廊；失败返回 null
	 */
	private static ConnectionRoom tryPlaceSegment(ArrayList<Room> rooms, Room anchor,
			Room target, float direction){
		ConnectionRoom tunnel = ConnectionRoom.createRoom();
		if (!placeWithRetries(rooms, anchor, tunnel, direction)){
			tunnel.clearConnections();
			return null;
		}
		if (!placeWithRetries(rooms, tunnel, target, direction)){
			//目标房间放不下 -> 撤掉走廊（clearConnections 会从 anchor 那边也摘掉）
			target.clearConnections();
			tunnel.clearConnections();
			return null;
		}
		return tunnel;
	}
}
