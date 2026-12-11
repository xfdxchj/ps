package com.shatteredpixel.shatteredpixeldungeon.endcontent.evolved;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;

/**
 * Shared base for evolved spirit bows.
 *
 * Keeps their common damage scaling in one place so individual bows only
 * implement their own mechanics and do not drift in balance over time.
 */
public abstract class EndSpiritBowBase extends SpiritBow {

	public static final float DAMAGE_MULTIPLIER = 1.2f;

	@Override
	public int damageRoll( Char owner ){
		return Math.round( super.damageRoll( owner ) * DAMAGE_MULTIPLIER );
	}
}
