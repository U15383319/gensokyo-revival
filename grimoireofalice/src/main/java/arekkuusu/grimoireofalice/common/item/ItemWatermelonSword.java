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

import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;

/**
 * Hitting with it splatters melon slices. When it breaks, the popsicle stick inside is left.
 */
public class ItemWatermelonSword extends ItemBaseSword {

	public ItemWatermelonSword(Item.Properties properties) {
		super(Tiers.DIAMOND, properties);
		noRepair().enchantability(0);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if(attacker.level().isClientSide) {
			return true;
		}
		stack.hurtAndBreak(1, attacker, e -> {
			e.broadcastBreakEvent(EquipmentSlot.MAINHAND);
			MiscHelper.giveOrDrop(e, new ItemStack(ModItems.POPSICLE_STICK.get()));
		});
		int melons = attacker.getRandom().nextInt(3);
		if(melons > 0) {
			MiscHelper.giveOrDrop(target, new ItemStack(Items.MELON_SLICE, melons));
		}
		return true;
	}
}
