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
import net.minecraftforge.common.util.INBTSerializable;

/**
 * Whether the miracle mallet made a player small. While the player shrinks or grows back, {@link #getScaled()} goes
 * from 10 (full size) to 0 (small), or back.
 */
public class MalletCapability implements INBTSerializable<CompoundTag> {

	public static final int FULL_SCALE = 10;

	private boolean animate;
	private int scaled = FULL_SCALE;
	private boolean small;

	public void doAnimation(boolean animate) {
		this.animate = animate;
	}

	public boolean doAnimation() {
		return animate;
	}

	public int getScaled() {
		return scaled;
	}

	public void setScaled(int scaled) {
		this.scaled = scaled;
	}

	public boolean isSmall() {
		return small;
	}

	public void setSmall(boolean small) {
		this.small = small;
	}

	/** Starts the animation towards the current size. */
	public void markDirty() {
		scaled = small ? FULL_SCALE : 0;
		animate = true;
	}

	/** How big the player is drawn, from 0.1 when small to 1. */
	public float getRenderScale() {
		if(animate) {
			return 0.1F + 0.9F * scaled / FULL_SCALE;
		}
		return small ? 0.1F : 1F;
	}

	public void copyFrom(MalletCapability other) {
		small = other.small;
		scaled = other.scaled;
		animate = other.animate;
	}

	@Override
	public CompoundTag serializeNBT() {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("small", small);
		return tag;
	}

	@Override
	public void deserializeNBT(CompoundTag tag) {
		small = tag.getBoolean("small");
		scaled = small ? 0 : FULL_SCALE;
		animate = false;
	}
}
