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
package arekkuusu.grimoireofalice.common.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The inventory of an item, like the pouch or Marisa's hat, kept in the item's own tag. It was an item capability
 * in 1.12.2, but those are not sent to clients.
 */
public class ItemInventory extends ItemStackHandler {

	public static final String TAG = "Inventory";

	private final ItemStack container;
	private final Predicate<ItemStack> filter;
	private final int size;

	public ItemInventory(ItemStack container, int size, Predicate<ItemStack> filter) {
		super(size);
		this.size = size;
		this.container = container;
		this.filter = filter;
		CompoundTag tag = container.getTag();
		if(tag != null && tag.contains(TAG)) {
			deserializeNBT(tag.getCompound(TAG));
		}
	}

	/** The size stays the one of this kind of item, whatever the tag says. */
	@Override
	public void deserializeNBT(CompoundTag nbt) {
		super.deserializeNBT(nbt);
		if(stacks.size() != size) {
			NonNullList<ItemStack> loaded = stacks;
			stacks = NonNullList.withSize(size, ItemStack.EMPTY);
			for(int i = 0; i < Math.min(size, loaded.size()); i++) {
				stacks.set(i, loaded.get(i));
			}
		}
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return filter.test(stack);
	}

	@Override
	protected void onContentsChanged(int slot) {
		container.getOrCreateTag().put(TAG, serializeNBT());
	}

	/** Takes everything out, like when the item breaks. */
	public List<ItemStack> removeAll() {
		List<ItemStack> removed = new ArrayList<>();
		for(int i = 0; i < getSlots(); i++) {
			ItemStack stack = extractItem(i, getSlotLimit(i), false);
			if(!stack.isEmpty()) {
				removed.add(stack);
			}
		}
		return removed;
	}
}
