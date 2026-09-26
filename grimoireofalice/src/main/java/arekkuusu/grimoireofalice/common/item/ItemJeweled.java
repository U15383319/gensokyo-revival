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
package arekkuusu.grimoireofalice.common.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * An item that stores jewels, shown by its {@code jewels} model property.
 */
public class ItemJeweled extends Item {

	public static final String JEWELS = "Jewels";

	public ItemJeweled(Item.Properties properties) {
		super(properties);
	}

	public static short getJewels(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag != null ? tag.getShort(JEWELS) : 0;
	}

	public static void setJewels(ItemStack stack, short jewels) {
		stack.getOrCreateTag().putShort(JEWELS, jewels);
	}

	/** The jewels change all the time, the item should not bob each time. */
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
	}

	static void addJewels(ItemStack stack, short charge) {
		setJewels(stack, (short) (getJewels(stack) + charge));
	}
}
