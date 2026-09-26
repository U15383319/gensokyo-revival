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
package arekkuusu.grimoireofalice.common.core.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * How much of the Hourai elixir a player drank. Level 2 and up cures every bad effect, level 3 makes the player
 * come back from death.
 */
public class HouraiCapability implements INBTSerializable<CompoundTag> {

	public static final byte MAX_LEVEL = 3;

	private byte level;

	public byte getHouraiLevel() {
		return level;
	}

	public byte getMaxHouraiLevel() {
		return MAX_LEVEL;
	}

	public void setHouraiLevel(byte level) {
		this.level = (byte) Mth.clamp(level, 0, MAX_LEVEL);
	}

	@Override
	public CompoundTag serializeNBT() {
		CompoundTag tag = new CompoundTag();
		tag.putByte("HouraiLevel", level);
		return tag;
	}

	@Override
	public void deserializeNBT(CompoundTag tag) {
		setHouraiLevel(tag.getByte("HouraiLevel"));
	}
}
