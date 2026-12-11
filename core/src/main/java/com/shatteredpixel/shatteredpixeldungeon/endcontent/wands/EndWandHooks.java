/*
 * Shattered Pixel Dungeon: End — wand extension adapter.
 *
 * Keeps challenge and evolved-wand behavior outside the core Wand class.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.wands;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.RingAffix;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.jujutsu.Jujutsu;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;

/** Bridges core wand lifecycle hooks to optional End gameplay systems. */
public final class EndWandHooks implements Wand.ExtensionHooks {

	@Override
	public Wand rollChaosWand(Wand current) {
		return ChallengeEffects.rollChaosWand(current);
	}

	@Override
	public boolean rollSpellCombo(Char caster) {
		return ChallengeEffects.rollSpellCombo(caster);
	}

	@Override
	public float chargeMultiplier(Wand wand, Char target) {
		float multiplier = Jujutsu.chargeMultiplier()
				* RingAffix.chargeMultiplier(target);
		// Preserve the existing +20% multiplier for evolved wand instances.
		if (wand.getClass().getName().contains(".endcontent.evolved.EvolvedWandOf")) {
			multiplier *= 1.2f;
		}
		return multiplier;
	}
}
