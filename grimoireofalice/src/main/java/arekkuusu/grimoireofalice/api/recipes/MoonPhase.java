/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.api.recipes;

import java.util.Locale;

/**
 * The moon phases, in the order of {@link net.minecraft.world.level.LevelTimeAccess#getMoonPhase()}.
 */
public enum MoonPhase {
	FULL_MOON,
	WANING_GIBBOUS,
	LAST_QUARTER,
	WANING_CRESCENT,
	NEW_MOON,
	WAXING_CRESCENT,
	FIRST_QUARTER,
	WAXING_GIBBOUS;

	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static MoonPhase byName(String name) {
		return valueOf(name.toUpperCase(Locale.ROOT));
	}
}
