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
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/**
 * A sword. In 1.12.2 a few swords scaled the damage or speed modifiers of their material, now they pass the
 * scaled numbers here.
 */
public class ItemBaseSword extends SwordItem {

	/** The attack speed modifier of every 1.12.2 sword. */
	public static final float SPEED = -2.4F;

	private Supplier<Ingredient> repair = () -> Ingredient.EMPTY;
	private boolean repairable = true;
	private int enchantability = -1;

	public ItemBaseSword(Tier tier, Item.Properties properties) {
		this(tier, 3, SPEED, properties);
	}

	public ItemBaseSword(Tier tier, int damage, float speed, Item.Properties properties) {
		super(tier, damage, speed, properties);
	}

	public ItemBaseSword repairWith(Supplier<Ingredient> repair) {
		this.repair = repair;
		return this;
	}

	public ItemBaseSword noRepair() {
		this.repairable = false;
		return this;
	}

	public ItemBaseSword enchantability(int enchantability) {
		this.enchantability = enchantability;
		return this;
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
		return this.repair.get().test(repair) || super.isValidRepairItem(toRepair, repair);
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return repairable && super.isRepairable(stack);
	}

	@Override
	public int getEnchantmentValue() {
		return enchantability >= 0 ? enchantability : super.getEnchantmentValue();
	}
}
