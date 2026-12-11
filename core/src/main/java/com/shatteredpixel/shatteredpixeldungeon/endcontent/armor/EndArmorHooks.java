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
 */

package com.shatteredpixel.shatteredpixeldungeon.endcontent.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.items.ReincarnationRing;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;

/**
 * Adapter for optional challenge and reincarnation effects that modify armor.
 * The core Armor class owns armor calculations and random equipment generation;
 * this adapter supplies only the game-specific modifiers.
 */
public final class EndArmorHooks implements Armor.ExtensionHooks {

	@Override
	public float armorMultiplier( Char wearer ){
		return ChallengeEffects.knightArmorMultiplier(wearer)
				* ReincarnationRing.armorMultiplier(wearer);
	}

	@Override
	public float extraCurseChance(){
		return ChallengeEffects.extraCurseChance();
	}

	@Override
	public boolean rollRandomEnchant(){
		return ChallengeEffects.rollRandomEnchant();
	}
}
