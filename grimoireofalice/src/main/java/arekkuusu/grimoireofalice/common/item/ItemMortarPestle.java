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

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Stays in the crafting grid, losing one durability per craft.
 */
public class ItemMortarPestle extends Item {

	public ItemMortarPestle(Item.Properties properties) {
		super(properties);
	}

	@Override
	public boolean hasCraftingRemainingItem(ItemStack stack) {
		return true;
	}

	@Override
	public ItemStack getCraftingRemainingItem(ItemStack stack) {
		int damage = stack.getDamageValue() + 1;
		if(damage >= stack.getMaxDamage()) {
			return ItemStack.EMPTY;
		}
		ItemStack copy = stack.copyWithCount(1);
		copy.setDamageValue(damage);
		return copy;
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}
}
