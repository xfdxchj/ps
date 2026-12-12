/*
 * Shattered Pixel Dungeon: End — item generator extension adapter.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;

/** Bridges challenge-specific item generation into the core generator API. */
public final class EndGeneratorHooks implements Generator.ExtensionHooks {

	@Override public float potionSpawnMultiplier() {
		return ChallengeEffects.potionSpawnMultiplier();
	}
	@Override public Item mixedPotionReplacement(Generator.Category category, Class<?> itemClass) {
		if (category != Generator.Category.POTION || itemClass == null
				|| !ChallengeEffects.mixedPotionsEnabled()
				|| itemClass == com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength.class) {
			return null;
		}
		return new com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew();
	}
	@Override public boolean gunsmithEnabled() { return ChallengeEffects.gunsmithEnabled(); }
	@Override public MeleeWeapon rollGrimmWeaponDrop() { return ChallengeEffects.rollGrimmWeaponDrop(); }
}
