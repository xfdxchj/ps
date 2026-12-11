package com.shatteredpixel.shatteredpixeldungeon.endcontent.weapons;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;

/** Adapter for optional weapon suffix and durability features. */
public final class EndWeaponHooks implements Weapon.ExtensionHooks {

	@Override
	public int afterProc( Weapon weapon, Char attacker, Char defender, int damage ){
		if (weapon.suffix != null && attacker instanceof Hero
				&& defender != null && defender.isAlive()){
			WeaponSuffix suffix = WeaponSuffix.byName( weapon.suffix );
			if (suffix != null && attacker.buff( WeaponSuffix.SuffixCd.class ) == null){
				damage = suffix.proc( weapon, attacker, defender, damage );
				if (suffix.cooldown > 0){
					Buff.affect( attacker, WeaponSuffix.SuffixCd.class, suffix.cooldown );
				}
			}
		}

		if (!weapon.infiniteDurability
				&& com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects.brittleEnabled()
				&& attacker == Dungeon.hero
				&& attacker instanceof Hero
				&& weapon.isEquipped( (Hero) attacker )){
			BrittleBlade.wear( weapon, (Hero) attacker );
		}
		return damage;
	}

	@Override
	public String appendInfo( Weapon weapon, String info ){
		if (weapon.suffix != null){
			WeaponSuffix suffix = WeaponSuffix.byName( weapon.suffix );
			if (suffix != null){
				info += "\n\n_后缀·" + suffix.label + "_\n" + suffix.desc
						+ "\n冷却 " + suffix.cooldown + " 回合";
			}
		}
		return info;
	}

	@Override
	public boolean isValidSuffix( String suffix ){
		return WeaponSuffix.byName( suffix ) != null;
	}
}
