/*
 * Shattered Pixel Dungeon: End — character extension adapter.
 *
 * Keeps optional character presentation rules outside the core Char class.
 */
package com.shatteredpixel.shatteredpixeldungeon.endcontent.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.endcontent.challenge.ChallengeEffects;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Bridges core character presentation hooks to optional End gameplay systems. */
public final class EndCharHooks implements Char.ExtensionHooks {

	@Override
	public String nameOverride(Char character) {
		return ChallengeEffects.cuteRatName(character) != null
				? Messages.get(Rat.class, "name")
				: null;
	}
}
